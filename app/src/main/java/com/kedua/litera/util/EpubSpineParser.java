package com.kedua.litera.util;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class EpubSpineParser {

    private static final String TAG = "EpubSpineParser";

    public static List<String> parseOrderedChapters(File epubFile) {
        List<String> chapterHtmls = new ArrayList<>();
        if (epubFile == null || !epubFile.exists() || epubFile.length() == 0) {
            return chapterHtmls;
        }

        try (ZipFile zipFile = new ZipFile(epubFile)) {
            // 1. Locate root OPF file path from META-INF/container.xml
            String opfPath = getOpfFilePath(zipFile);
            Log.d(TAG, "Found OPF file path: " + opfPath);

            String baseFolder = "";
            if (opfPath.contains("/")) {
                baseFolder = opfPath.substring(0, opfPath.lastIndexOf('/') + 1);
            }

            // 2. Read OPF file content
            ZipEntry opfEntry = zipFile.getEntry(opfPath);
            if (opfEntry == null) {
                opfEntry = findAnyOpfEntry(zipFile);
            }

            if (opfEntry != null) {
                String opfXml = readZipEntryText(zipFile, opfEntry);
                Map<String, String> manifestMap = parseManifestWithRegex(opfXml);
                List<String> spineIdRefs = parseSpineWithRegex(opfXml);

                for (String idRef : spineIdRefs) {
                    String href = manifestMap.get(idRef);
                    if (href != null && !href.isEmpty()) {
                        String fullHref = baseFolder + href;
                        ZipEntry chapterEntry = zipFile.getEntry(fullHref);
                        if (chapterEntry == null) {
                            chapterEntry = zipFile.getEntry(href);
                        }

                        if (chapterEntry != null) {
                            String chapterRawHtml = readZipEntryText(zipFile, chapterEntry);
                            String cleanBody = extractBodyContent(chapterRawHtml);
                            if (!cleanBody.trim().isEmpty()) {
                                chapterHtmls.add(cleanBody);
                            }
                        }
                    }
                }
            }

            // 3. Fallback: if OPF parsing yielded no chapters, scan all .html/.xhtml entries
            if (chapterHtmls.isEmpty()) {
                chapterHtmls.addAll(fallbackScanHtmlEntries(zipFile));
            }

        } catch (Exception e) {
            Log.e(TAG, "Error parsing EPUB file", e);
        }

        return chapterHtmls;
    }

    private static String getOpfFilePath(ZipFile zipFile) {
        try {
            ZipEntry containerEntry = zipFile.getEntry("META-INF/container.xml");
            if (containerEntry != null) {
                String xml = readZipEntryText(zipFile, containerEntry);
                Pattern pattern = Pattern.compile("full-path=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
                Matcher matcher = pattern.matcher(xml);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading container.xml", e);
        }
        return "OEBPS/content.opf";
    }

    private static ZipEntry findAnyOpfEntry(ZipFile zipFile) {
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            if (entry.getName().toLowerCase().endsWith(".opf")) {
                return entry;
            }
        }
        return null;
    }

    private static Map<String, String> parseManifestWithRegex(String opfXml) {
        Map<String, String> manifestMap = new HashMap<>();
        if (opfXml == null) return manifestMap;

        Pattern itemPattern = Pattern.compile("<item\\s+[^>]*>", Pattern.CASE_INSENSITIVE);
        Pattern idPattern = Pattern.compile("id=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);
        Pattern hrefPattern = Pattern.compile("href=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

        Matcher itemMatcher = itemPattern.matcher(opfXml);
        while (itemMatcher.find()) {
            String itemTag = itemMatcher.group();
            Matcher idMatcher = idPattern.matcher(itemTag);
            Matcher hrefMatcher = hrefPattern.matcher(itemTag);

            if (idMatcher.find() && hrefMatcher.find()) {
                manifestMap.put(idMatcher.group(1), hrefMatcher.group(1));
            }
        }

        return manifestMap;
    }

    private static List<String> parseSpineWithRegex(String opfXml) {
        List<String> idRefs = new ArrayList<>();
        if (opfXml == null) return idRefs;

        Pattern itemRefPattern = Pattern.compile("<itemref\\s+[^>]*>", Pattern.CASE_INSENSITIVE);
        Pattern idRefPattern = Pattern.compile("idref=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

        Matcher itemRefMatcher = itemRefPattern.matcher(opfXml);
        while (itemRefMatcher.find()) {
            String itemRefTag = itemRefMatcher.group();
            Matcher idRefMatcher = idRefPattern.matcher(itemRefTag);
            if (idRefMatcher.find()) {
                idRefs.add(idRefMatcher.group(1));
            }
        }

        return idRefs;
    }

    private static List<String> fallbackScanHtmlEntries(ZipFile zipFile) {
        List<String> htmls = new ArrayList<>();
        Enumeration<? extends ZipEntry> entries = zipFile.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String name = entry.getName().toLowerCase();
            if ((name.endsWith(".html") || name.endsWith(".xhtml") || name.endsWith(".htm"))
                    && !name.contains("toc") && !name.contains("nav")) {
                try {
                    String raw = readZipEntryText(zipFile, entry);
                    String body = extractBodyContent(raw);
                    if (!body.trim().isEmpty()) {
                        htmls.add(body);
                    }
                } catch (Exception ignored) {}
            }
        }
        return htmls;
    }

    private static String extractBodyContent(String rawHtml) {
        if (rawHtml == null) return "";
        try {
            Pattern bodyPattern = Pattern.compile("<body[^>]*>(.*?)</body>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
            Matcher matcher = bodyPattern.matcher(rawHtml);
            if (matcher.find() && matcher.group(1) != null) {
                return matcher.group(1).trim();
            }
        } catch (Exception ignored) {}

        // Fallback if no <body> tag is present
        return rawHtml.replaceAll("<\\?xml[^>]*\\?>", "")
                      .replaceAll("<!DOCTYPE[^>]*>", "")
                      .replaceAll("(?s)<head>.*?</head>", "")
                      .trim();
    }

    private static String readZipEntryText(ZipFile zipFile, ZipEntry entry) throws Exception {
        try (InputStream is = zipFile.getInputStream(entry);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        }
    }
}

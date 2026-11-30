package com.kedua.litera.ui.reader;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.webkit.WebSettings;

import androidx.appcompat.app.AppCompatActivity;

import com.kedua.litera.R;
import com.kedua.litera.data.local.AppDatabase;
import com.kedua.litera.data.local.BookEntity;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.data.storage.InternalFileManager;
import com.kedua.litera.databinding.ActivityReaderBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.util.NetworkUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReaderActivity extends AppCompatActivity {

    private ActivityReaderBinding binding;
    private long bookId;
    private String bookTitle;
    private String fileType;
    private int currentPage = 1;
    private int totalPages = 100;
    private boolean isRedownloading = false;

    // PDF Native Renderer
    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPdfPage;

    // EPUB Extracted HTML Content List
    private final List<String> epubHtmlPages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReaderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        bookId = getIntent().getLongExtra("BOOK_ID", 1);
        bookTitle = getIntent().getStringExtra("BOOK_TITLE");
        if (bookTitle == null) bookTitle = "Litera E-Book";
        fileType = getIntent().getStringExtra("BOOK_FILE_TYPE");
        if (fileType == null) fileType = "pdf";
        currentPage = getIntent().getIntExtra("LAST_PAGE", 1);
        if (currentPage < 1) currentPage = 1;

        setupUI();
        loadLastSavedPageFromRoom();
        initBookContentAndRender();
    }

    private void setupUI() {
        binding.toolbar.setTitle(bookTitle);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.tvBookTitle.setText(bookTitle);
        binding.tvFormatBadge.setText("FORMAT: " + fileType.toUpperCase());

        // Configure WebView Settings for EPUB Rendering
        WebSettings webSettings = binding.webViewEpub.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        webSettings.setDefaultTextEncodingName("utf-8");

        binding.btnPrev.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                renderCurrentPage();
                saveProgress();
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            if (currentPage < totalPages) {
                currentPage++;
                renderCurrentPage();
                saveProgress();
            }
        });

        binding.pageSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                currentPage = (int) value;
                renderCurrentPage();
                saveProgress();
            }
        });
    }

    private void initBookContentAndRender() {
        String fileName = "book_" + bookId + "." + fileType;
        File file = InternalFileManager.getEbookFile(this, fileName);

        if (file != null && file.exists() && file.length() > 0) {
            loadAndRenderLocalFile(file);
        } else if (NetworkUtils.isInternetAvailable(this)) {
            downloadAndRenderFile(fileName);
        } else {
            renderFallbackText("File e-book belum diunduh dan tidak ada koneksi internet untuk mengunduh.");
        }
    }

    private void downloadAndRenderFile(String fileName) {
        binding.progressBarLoading.setVisibility(View.VISIBLE);

        ApiClient.getApiService(this).downloadBookFile(bookId).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        InputStream inputStream = response.body().byteStream();
                        File savedFile = InternalFileManager.saveEbookFile(ReaderActivity.this, fileName, inputStream);
                        AppDatabase.getInstance(ReaderActivity.this).bookDao().updateDownloadState(bookId, fileName);

                        runOnUiThread(() -> {
                            binding.progressBarLoading.setVisibility(View.GONE);
                            if (savedFile != null && savedFile.exists()) {
                                loadAndRenderLocalFile(savedFile);
                            } else {
                                renderFallbackText("Gagal menyimpan file e-book yang diunduh.");
                            }
                        });
                    });
                } else {
                    binding.progressBarLoading.setVisibility(View.GONE);
                    renderFallbackText("Gagal mengunduh file e-book dari server (Kode: " + response.code() + ").");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                binding.progressBarLoading.setVisibility(View.GONE);
                renderFallbackText("Gagal terhubung ke server untuk mengunduh e-book.");
            }
        });
    }

    private boolean isZipOrEpubFile(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[2];
            int read = fis.read(header);
            return read == 2 && header[0] == 'P' && header[1] == 'K';
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isPdfFile(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[4];
            int read = fis.read(header);
            return read == 4 && header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
        } catch (Exception e) {
            return false;
        }
    }

    private void loadAndRenderLocalFile(File file) {
        if (isZipOrEpubFile(file) || "epub".equalsIgnoreCase(fileType)) {
            parseEpubAndRender(file);
        } else if (isPdfFile(file) || "pdf".equalsIgnoreCase(fileType)) {
            openPdfAndRender(file);
        } else {
            readPlainTextAndRender(file);
        }
    }

    private void openPdfAndRender(File file) {
        try {
            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            pdfRenderer = new PdfRenderer(pfd);
            totalPages = Math.max(1, pdfRenderer.getPageCount());

            updateSliderAndIndicator();
            renderCurrentPage();
        } catch (Exception e) {
            e.printStackTrace();
            if (!isRedownloading && NetworkUtils.isInternetAvailable(this)) {
                isRedownloading = true;
                file.delete();
                downloadAndRenderFile("book_" + bookId + "." + fileType);
                return;
            }

            if (isZipOrEpubFile(file)) {
                parseEpubAndRender(file);
            } else {
                readPlainTextAndRender(file);
            }
        }
    }

    private String extractBodyContent(String rawHtml) {
        if (rawHtml == null) return "";
        try {
            int bodyStart = rawHtml.toLowerCase().indexOf("<body");
            if (bodyStart != -1) {
                int contentStart = rawHtml.indexOf(">", bodyStart) + 1;
                int bodyEnd = rawHtml.toLowerCase().indexOf("</body>", contentStart);
                if (contentStart > 0 && bodyEnd > contentStart) {
                    return rawHtml.substring(contentStart, bodyEnd);
                }
            }
        } catch (Exception ignored) {}

        return rawHtml.replaceAll("<\\?xml[^>]*\\?>", "")
                      .replaceAll("<!DOCTYPE[^>]*>", "")
                      .trim();
    }

    private void parseEpubAndRender(File file) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                ZipFile zipFile = new ZipFile(file);
                Enumeration<? extends ZipEntry> entries = zipFile.entries();
                List<String> htmlList = new ArrayList<>();

                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    String name = entry.getName().toLowerCase();

                    // Skip navigation/TOC/cover metadata files that don't contain chapter body text
                    if (name.contains("toc") || name.contains("nav") || name.contains("cover") || name.contains("title")) {
                        continue;
                    }

                    if (name.endsWith(".html") || name.endsWith(".xhtml") || name.endsWith(".htm")) {
                        InputStream is = zipFile.getInputStream(entry);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = is.read(buffer)) != -1) {
                            baos.write(buffer, 0, read);
                        }
                        is.close();

                        String rawHtml = baos.toString(StandardCharsets.UTF_8.name());
                        String bodyHtml = extractBodyContent(rawHtml);
                        if (!bodyHtml.trim().isEmpty()) {
                            htmlList.add(bodyHtml);
                        }
                    }
                }
                zipFile.close();

                runOnUiThread(() -> {
                    if (!htmlList.isEmpty()) {
                        epubHtmlPages.clear();
                        epubHtmlPages.addAll(htmlList);
                        totalPages = Math.max(1, epubHtmlPages.size());
                        updateSliderAndIndicator();
                        renderCurrentPage();
                    } else {
                        readPlainTextAndRender(file);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (!isRedownloading && NetworkUtils.isInternetAvailable(this)) {
                        isRedownloading = true;
                        file.delete();
                        downloadAndRenderFile("book_" + bookId + "." + fileType);
                    } else {
                        readPlainTextAndRender(file);
                    }
                });
            }
        });
    }

    private void readPlainTextAndRender(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) Math.min(file.length(), 8192)];
            int read = fis.read(bytes);
            if (read > 0) {
                boolean isPrintableText = true;
                for (int i = 0; i < Math.min(read, 200); i++) {
                    byte b = bytes[i];
                    if (b < 9 || (b > 13 && b < 32 && b != 27)) {
                        isPrintableText = false;
                        break;
                    }
                }
                if (isPrintableText) {
                    String content = new String(bytes, 0, read, StandardCharsets.UTF_8);
                    renderFallbackText("Teks Dokumen E-Book:\n\n" + content);
                    return;
                }
            }
        } catch (Exception ignored) {}

        renderFallbackText("Dokumen e-book (" + bookTitle + ") sedang memuat atau dalam format biner.");
    }

    private void renderCurrentPage() {
        updateSliderAndIndicator();

        if ("epub".equalsIgnoreCase(fileType) && !epubHtmlPages.isEmpty()) {
            int index = Math.min(Math.max(0, currentPage - 1), epubHtmlPages.size() - 1);
            String bodyHtml = epubHtmlPages.get(index);
            String styledHtml = "<html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\"><style>body { color: #212121 !important; background-color: #FAF8F5 !important; font-size: 16px; line-height: 1.7; padding: 16px; font-family: sans-serif; word-wrap: break-word; } img { max-width: 100% !important; height: auto !important; }</style></head><body>" + bodyHtml + "</body></html>";

            binding.webViewEpub.loadDataWithBaseURL("file:///android_asset/", styledHtml, "text/html", "utf-8", null);
            binding.webViewEpub.setVisibility(View.VISIBLE);
            binding.scrollPdf.setVisibility(View.GONE);
            binding.scrollText.setVisibility(View.GONE);
        } else if (pdfRenderer != null && pdfRenderer.getPageCount() > 0) {
            int pageIndex = Math.min(Math.max(0, currentPage - 1), pdfRenderer.getPageCount() - 1);
            try {
                if (currentPdfPage != null) {
                    currentPdfPage.close();
                }
                currentPdfPage = pdfRenderer.openPage(pageIndex);

                int screenWidth = getResources().getDisplayMetrics().widthPixels;
                int pageWidth = Math.max(1, currentPdfPage.getWidth());
                int pageHeight = Math.max(1, currentPdfPage.getHeight());
                int targetHeight = (int) (((float) pageHeight / pageWidth) * screenWidth);

                Bitmap bitmap = Bitmap.createBitmap(screenWidth, Math.max(400, targetHeight), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                canvas.drawColor(Color.WHITE); // Solid white paper background

                currentPdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

                binding.ivPdfPage.setImageBitmap(bitmap);
                binding.ivPdfPage.setMinimumHeight(targetHeight);
                binding.scrollPdf.setVisibility(View.VISIBLE);
                binding.webViewEpub.setVisibility(View.GONE);
                binding.scrollText.setVisibility(View.GONE);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void renderFallbackText(String message) {
        binding.scrollText.setVisibility(View.VISIBLE);
        binding.scrollPdf.setVisibility(View.GONE);
        binding.webViewEpub.setVisibility(View.GONE);

        String text = "— Halaman " + currentPage + " —\n\n" + message;
        binding.tvPageContent.setText(text);
    }

    private void updateSliderAndIndicator() {
        binding.tvPageIndicator.setText(getString(R.string.page_indicator, currentPage, totalPages));
        binding.pageSlider.setValueFrom(1f);
        binding.pageSlider.setValueTo(Math.max(1f, (float) totalPages));
        binding.pageSlider.setValue(Math.min((float) currentPage, (float) totalPages));
    }

    private void loadLastSavedPageFromRoom() {
        Executors.newSingleThreadExecutor().execute(() -> {
            BookEntity entity = AppDatabase.getInstance(this).bookDao().getBookById(bookId);
            if (entity != null && entity.getLastPageRead() > 0) {
                runOnUiThread(() -> {
                    currentPage = entity.getLastPageRead();
                    if (entity.getTotalPages() > 0) totalPages = entity.getTotalPages();
                    updateSliderAndIndicator();
                });
            }
        });
    }

    private void saveProgress() {
        String status = (currentPage >= totalPages) ? "finished" : "reading";

        // Save to Room DB first (Offline-first)
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getInstance(this).bookDao().updateReadingProgress(
                    bookId, currentPage, status, System.currentTimeMillis());
        });

        int percentage = totalPages > 0 ? Math.min(100, (int) (((float) currentPage / totalPages) * 100)) : 0;

        // Sync to remote API background (pass lowercase status for Laravel validation)
        ApiClient.getApiService(this).syncReadingProgress(bookId, currentPage, percentage, status)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                        if (!response.isSuccessful() && response.code() == 422) {
                            // Retry with uppercase status if backend validation requires uppercase "READING"
                            retrySyncWithUppercaseStatus(percentage);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
                });
    }

    private void retrySyncWithUppercaseStatus(int percentage) {
        String upperStatus = (currentPage >= totalPages) ? "FINISHED" : "READING";
        ApiClient.getApiService(this).syncReadingProgress(bookId, currentPage, percentage, upperStatus)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {}

                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (currentPdfPage != null) {
                currentPdfPage.close();
            }
            if (pdfRenderer != null) {
                pdfRenderer.close();
            }
        } catch (Exception ignored) {}
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveProgress();
    }
}

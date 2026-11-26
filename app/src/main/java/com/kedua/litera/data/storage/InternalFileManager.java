package com.kedua.litera.data.storage;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class InternalFileManager {
    private static final String TAG = "InternalFileManager";
    private static final String EBOOKS_DIR_NAME = "ebooks";

    public static File getEbooksDir(Context context) {
        File ebooksDir = new File(context.getFilesDir(), EBOOKS_DIR_NAME);
        if (!ebooksDir.exists()) {
            boolean created = ebooksDir.mkdirs();
            Log.d(TAG, "Ebooks directory created: " + created);
        }
        return ebooksDir;
    }

    public static File saveEbookFile(Context context, String fileName, InputStream inputStream) {
        File file = new File(getEbooksDir(context), fileName);
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, read);
            }
            fos.flush();
            Log.d(TAG, "Successfully saved e-book to internal storage: " + file.getAbsolutePath());
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Error saving e-book file", e);
            return null;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException ignored) {}
            }
        }
    }

    public static boolean isEbookDownloaded(Context context, String fileName) {
        if (fileName == null || fileName.isEmpty()) return false;
        File file = new File(getEbooksDir(context), fileName);
        return file.exists() && file.length() > 0;
    }

    public static File getEbookFile(Context context, String fileName) {
        if (fileName == null) return null;
        File file = new File(getEbooksDir(context), fileName);
        return file.exists() ? file : null;
    }

    public static boolean deleteEbookFile(Context context, String fileName) {
        File file = getEbookFile(context, fileName);
        return file != null && file.delete();
    }
}

package com.kedua.litera.ui.reader;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.Toast;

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

    private void loadAndRenderLocalFile(File file) {
        if ("epub".equalsIgnoreCase(fileType)) {
            parseEpubAndRender(file);
        } else {
            openPdfAndRender(file);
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
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] bytes = new byte[(int) Math.min(file.length(), 4096)];
                int read = fis.read(bytes);
                if (read > 0) {
                    String content = new String(bytes, 0, read, StandardCharsets.UTF_8);
                    if (!content.isEmpty()) {
                        renderFallbackText("Konten Dokumen (" + file.getName() + "):\n\n" + content);
                        return;
                    }
                }
            } catch (Exception ignored) {}
            renderFallbackText("Format file PDF tidak valid atau dalam proses pengunduhan.");
        }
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
                    if (name.endsWith(".html") || name.endsWith(".xhtml") || name.endsWith(".htm")) {
                        InputStream is = zipFile.getInputStream(entry);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = is.read(buffer)) != -1) {
                            baos.write(buffer, 0, read);
                        }
                        is.close();
                        htmlList.add(baos.toString(StandardCharsets.UTF_8.name()));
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
                        renderFallbackText("Dokumen EPUB tidak berisi file HTML/XHTML yang dapat dibaca.");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> renderFallbackText("Gagal membaca struktur file EPUB."));
            }
        });
    }

    private void renderCurrentPage() {
        updateSliderAndIndicator();

        if ("epub".equalsIgnoreCase(fileType) && !epubHtmlPages.isEmpty()) {
            int index = Math.min(Math.max(0, currentPage - 1), epubHtmlPages.size() - 1);
            String html = epubHtmlPages.get(index);
            binding.webViewEpub.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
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
                int screenHeight = (int) (((float) currentPdfPage.getHeight() / currentPdfPage.getWidth()) * screenWidth);

                Bitmap bitmap = Bitmap.createBitmap(screenWidth, Math.max(200, screenHeight), Bitmap.Config.ARGB_8888);
                currentPdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

                binding.ivPdfPage.setImageBitmap(bitmap);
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
        String status = (currentPage >= totalPages) ? "FINISHED" : "READING";

        // Save to Room DB first (Offline-first)
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getInstance(this).bookDao().updateReadingProgress(
                    bookId, currentPage, status, System.currentTimeMillis());
        });

        int percentage = totalPages > 0 ? Math.min(100, (int) (((float) currentPage / totalPages) * 100)) : 0;

        // Sync to remote API background (pass lowercase status for Laravel validation)
        ApiClient.getApiService(this).syncReadingProgress(bookId, currentPage, percentage, status.toLowerCase())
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

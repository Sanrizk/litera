package com.kedua.litera.ui.reader;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.slider.Slider;
import com.kedua.litera.R;
import com.kedua.litera.data.local.AppDatabase;
import com.kedua.litera.data.local.BookEntity;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.ActivityReaderBinding;
import com.kedua.litera.model.ApiResponse;

import java.util.concurrent.Executors;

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
        totalPages = getIntent().getIntExtra("TOTAL_PAGES", 100);

        setupUI();
        loadLastSavedPageFromRoom();
    }

    private void setupUI() {
        binding.toolbar.setTitle(bookTitle);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.tvBookTitle.setText(bookTitle);
        binding.tvFormatBadge.setText("FORMAT: " + fileType.toUpperCase());

        binding.pageSlider.setValueFrom(1f);
        binding.pageSlider.setValueTo(Math.max(100f, (float) totalPages));
        binding.pageSlider.setValue((float) currentPage);

        binding.btnPrev.setOnClickListener(v -> {
            if (currentPage > 1) {
                currentPage--;
                updatePageDisplay();
                saveProgress();
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            if (currentPage < totalPages) {
                currentPage++;
                updatePageDisplay();
                saveProgress();
            }
        });

        binding.pageSlider.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                currentPage = (int) value;
                updatePageDisplay();
                saveProgress();
            }
        });

        updatePageDisplay();
    }

    private void updatePageDisplay() {
        binding.tvPageIndicator.setText(getString(R.string.page_indicator, currentPage, totalPages));
        binding.pageSlider.setValue((float) currentPage);

        String sampleContent = "— Halaman " + currentPage + " —\n\n" +
                "Ini adalah simulasi pembacaan e-book " + bookTitle + " dalam format ." + fileType.toUpperCase() + ".\n\n" +
                "Fitur Auto-Resume membaca posisi halaman terakhir secara otomatis dan menyinkronkannya ke database Room lokal dan server Laravel API.\n\n" +
                "Halaman ini menyajikan teks yang dapat digulir dengan bersih dan aksen warna membaca yang nyaman untuk mata.";
        binding.tvPageContent.setText(sampleContent);
    }

    private void loadLastSavedPageFromRoom() {
        Executors.newSingleThreadExecutor().execute(() -> {
            BookEntity entity = AppDatabase.getInstance(this).bookDao().getBookById(bookId);
            if (entity != null && entity.getLastPageRead() > 0) {
                runOnUiThread(() -> {
                    currentPage = entity.getLastPageRead();
                    if (entity.getTotalPages() > 0) totalPages = entity.getTotalPages();
                    updatePageDisplay();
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

        // Sync to remote API background
        ApiClient.getApiService(this).syncReadingProgress(bookId, currentPage, percentage, status)
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {}

                    @Override
                    public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveProgress();
    }
}

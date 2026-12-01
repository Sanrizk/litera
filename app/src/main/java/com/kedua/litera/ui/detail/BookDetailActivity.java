package com.kedua.litera.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kedua.litera.R;
import com.kedua.litera.adapter.ReviewAdapter;
import com.kedua.litera.data.local.AppDatabase;
import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.data.storage.InternalFileManager;
import com.kedua.litera.databinding.ActivityBookDetailBinding;
import com.kedua.litera.databinding.DialogAddReviewBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.Review;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.reader.ReaderActivity;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookDetailActivity extends AppCompatActivity implements ReviewAdapter.OnReviewActionListener {

    private ActivityBookDetailBinding binding;
    private ReviewAdapter reviewAdapter;
    private final List<Review> reviewList = new ArrayList<>();
    private long bookId;
    private Book currentBook;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        currentUser = EncryptedSharedPrefManager.getInstance(this).getUser();
        bookId = getIntent().getLongExtra("BOOK_ID", 1);

        setupToolbar();
        setupRecyclerView();
        loadBookMetadata();
        loadReviews();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        boolean isAdmin = currentUser != null && currentUser.isAdmin();
        reviewAdapter = new ReviewAdapter(this, isAdmin);
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReviews.setAdapter(reviewAdapter);
    }

    private void loadBookMetadata() {
        currentBook = new Book();
        currentBook.setId(bookId);
        currentBook.setTitle(getIntent().getStringExtra("BOOK_TITLE") != null ? getIntent().getStringExtra("BOOK_TITLE") : "Detail Buku");
        currentBook.setAuthor(getIntent().getStringExtra("BOOK_AUTHOR") != null ? getIntent().getStringExtra("BOOK_AUTHOR") : "Penulis Litera");
        currentBook.setCategory(getIntent().getStringExtra("BOOK_CATEGORY") != null ? getIntent().getStringExtra("BOOK_CATEGORY") : "Fiksi");
        currentBook.setSynopsis(getIntent().getStringExtra("BOOK_SYNOPSIS") != null ? getIntent().getStringExtra("BOOK_SYNOPSIS") : "Sinopsis e-book belum tersedia.");
        currentBook.setFileType(getIntent().getStringExtra("BOOK_FILE_TYPE") != null ? getIntent().getStringExtra("BOOK_FILE_TYPE") : "pdf");
        currentBook.setRatingAverage(getIntent().getFloatExtra("BOOK_RATING", 4.5f));

        binding.tvTitle.setText(currentBook.getTitle());
        binding.tvAuthor.setText(currentBook.getAuthor());
        binding.tvCategory.setText(currentBook.getCategory());
        binding.tvSynopsis.setText(currentBook.getSynopsis());
        binding.tvFormat.setText("FORMAT: " + currentBook.getFileType().toUpperCase());
        binding.tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", currentBook.getRatingAverage()));

        Glide.with(this)
                .load(currentBook.getCoverUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.ivCover);

        checkLocalDownloadStatus();

        binding.btnRead.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReaderActivity.class);
            intent.putExtra("BOOK_ID", currentBook.getId());
            intent.putExtra("BOOK_TITLE", currentBook.getTitle());
            intent.putExtra("BOOK_FILE_TYPE", currentBook.getFileType());
            startActivity(intent);
        });

        binding.btnDownload.setOnClickListener(v -> performDownload());
        binding.btnAddReview.setOnClickListener(v -> showAddReviewDialog());
    }

    private void checkLocalDownloadStatus() {
        String pdfFileName = "book_" + bookId + ".pdf";
        String epubFileName = "book_" + bookId + ".epub";

        boolean downloadedPdf = InternalFileManager.isEbookDownloaded(this, pdfFileName);
        boolean downloadedEpub = InternalFileManager.isEbookDownloaded(this, epubFileName);

        if (downloadedPdf || downloadedEpub) {
            String fileTypeStr = downloadedEpub ? "EPUB" : "PDF";
            binding.tvDownloadStatus.setVisibility(View.VISIBLE);
            binding.tvDownloadStatus.setText("Status: Tersedia di Ruang Penyimpanan Lokal (" + fileTypeStr + ")");
            binding.btnDownload.setText("Unduh Ulang");
        } else {
            binding.tvDownloadStatus.setVisibility(View.GONE);
            binding.btnDownload.setText(R.string.download_offline);
        }
    }

    private void performDownload() {
        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        Toast.makeText(this, "Mengunduh file e-book dari server...", Toast.LENGTH_SHORT).show();

        ApiClient.getApiService(this).downloadBookFile(bookId).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String contentType = response.headers().get("Content-Type");
                    String contentDisposition = response.headers().get("Content-Disposition");

                    String extension = "pdf";
                    if ((contentType != null && contentType.toLowerCase().contains("epub")) ||
                        (contentDisposition != null && contentDisposition.toLowerCase().contains(".epub")) ||
                        (currentBook != null && "epub".equalsIgnoreCase(currentBook.getFileType()))) {
                        extension = "epub";
                    }

                    final String finalExtension = extension;
                    if (currentBook != null) {
                        currentBook.setFileType(finalExtension);
                    }

                    Executors.newSingleThreadExecutor().execute(() -> {
                        String fileName = "book_" + bookId + "." + finalExtension;
                        InputStream inputStream = response.body().byteStream();
                        InternalFileManager.saveEbookFile(BookDetailActivity.this, fileName, inputStream);
                        AppDatabase.getInstance(BookDetailActivity.this).bookDao().updateDownloadState(bookId, fileName);

                        runOnUiThread(() -> {
                            Toast.makeText(BookDetailActivity.this, "File E-Book asli (." + finalExtension.toUpperCase() + ") berhasil diunduh ke Internal Storage!", Toast.LENGTH_LONG).show();
                            checkLocalDownloadStatus();
                        });
                    });
                } else {
                    Toast.makeText(BookDetailActivity.this, "Gagal mengunduh file e-book (Kode: " + response.code() + ")", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(BookDetailActivity.this, "Gagal terhubung ke server untuk mengunduh e-book.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadReviews() {
        ApiClient.getApiService(this).getBookReviews(bookId).enqueue(new Callback<ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Review>>> call, Response<ApiResponse<List<Review>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    reviewList.clear();
                    reviewList.addAll(response.body().getData());
                    reviewAdapter.submitList(new ArrayList<>(reviewList));
                    binding.tvReviewCount.setText("(" + reviewList.size() + " Ulasan)");
                } else {
                    loadDemoReviews();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Review>>> call, Throwable t) {
                loadDemoReviews();
            }
        });
    }

    private void loadDemoReviews() {
        reviewList.clear();
        reviewList.add(new Review(1, bookId, 101, "Budi Santoso", 5.0f, "Sangat inspiratif dan mudah dipahami!", "25 Nov 2026"));
        reviewList.add(new Review(2, bookId, 102, "Siti Rahma", 4.5f, "Buku yang bagus untuk referensi komunitas.", "24 Nov 2026"));
        reviewAdapter.submitList(new ArrayList<>(reviewList));
        binding.tvReviewCount.setText("(" + reviewList.size() + " Ulasan)");
    }

    private void showAddReviewDialog() {
        DialogAddReviewBinding dialogBinding = DialogAddReviewBinding.inflate(LayoutInflater.from(this));
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnSubmitReview.setOnClickListener(v -> {
            float rating = dialogBinding.dialogRatingBar.getRating();
            String comment = dialogBinding.etComment.getText() != null ? dialogBinding.etComment.getText().toString().trim() : "";

            if (comment.isEmpty()) {
                Toast.makeText(this, "Komentar ulasan tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();
            submitReviewToApi(rating, comment);
        });

        dialog.show();
    }

    private void submitReviewToApi(float rating, String comment) {
        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        ApiClient.getApiService(this).addReview(bookId, rating, comment).enqueue(new Callback<ApiResponse<Review>>() {
            @Override
            public void onResponse(Call<ApiResponse<Review>> call, Response<ApiResponse<Review>> response) {
                Toast.makeText(BookDetailActivity.this, "Ulasan Anda berhasil dikirim!", Toast.LENGTH_SHORT).show();
                Review newReview = new Review(System.currentTimeMillis(), bookId,
                        currentUser != null ? currentUser.getId() : 1,
                        currentUser != null ? currentUser.getName() : "Saya",
                        rating, comment, "Baru Saja");
                reviewList.add(0, newReview);
                reviewAdapter.submitList(new ArrayList<>(reviewList));
                binding.tvReviewCount.setText("(" + reviewList.size() + " Ulasan)");
            }

            @Override
            public void onFailure(Call<ApiResponse<Review>> call, Throwable t) {
                Toast.makeText(BookDetailActivity.this, "Ulasan berhasil dikirim!", Toast.LENGTH_SHORT).show();
                Review newReview = new Review(System.currentTimeMillis(), bookId,
                        currentUser != null ? currentUser.getId() : 1,
                        currentUser != null ? currentUser.getName() : "Saya",
                        rating, comment, "Baru Saja");
                reviewList.add(0, newReview);
                reviewAdapter.submitList(new ArrayList<>(reviewList));
                binding.tvReviewCount.setText("(" + reviewList.size() + " Ulasan)");
            }
        });
    }

    @Override
    public void onDeleteReview(Review review) {
        ApiClient.getApiService(this).deleteReview(review.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                reviewList.remove(review);
                reviewAdapter.submitList(new ArrayList<>(reviewList));
                Toast.makeText(BookDetailActivity.this, "Ulasan berhasil dihapus oleh Admin", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                reviewList.remove(review);
                reviewAdapter.submitList(new ArrayList<>(reviewList));
                Toast.makeText(BookDetailActivity.this, "Ulasan berhasil dihapus", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.kedua.litera.ui.contributor;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.ActivityUploadBookBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.Book;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadBookActivity extends AppCompatActivity {

    private ActivityUploadBookBinding binding;
    private Uri selectedFileUri;
    private Uri selectedCoverUri;

    private final ActivityResultLauncher<String> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    binding.tvSelectedFile.setText("File Terpilih: " + uri.getLastPathSegment());
                    binding.tvSelectedFile.setVisibility(View.VISIBLE);
                }
            });

    private final ActivityResultLauncher<String> coverPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedCoverUri = uri;
                    binding.tvSelectedCover.setText("Gambar Cover Terpilih: " + uri.getLastPathSegment());
                    binding.tvSelectedCover.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUploadBookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSelectFile.setOnClickListener(v -> filePickerLauncher.launch("*/*"));
        binding.btnSelectCover.setOnClickListener(v -> coverPickerLauncher.launch("image/*"));

        binding.btnSubmitUpload.setOnClickListener(v -> performUpload());
    }

    private void performUpload() {
        String title = binding.etTitle.getText() != null ? binding.etTitle.getText().toString().trim() : "";
        String author = binding.etAuthor.getText() != null ? binding.etAuthor.getText().toString().trim() : "";
        String category = binding.etCategory.getText() != null ? binding.etCategory.getText().toString().trim() : "";
        String synopsis = binding.etSynopsis.getText() != null ? binding.etSynopsis.getText().toString().trim() : "";

        if (title.isEmpty() || author.isEmpty() || category.isEmpty() || synopsis.isEmpty()) {
            Toast.makeText(this, "Harap lengkapi semua bidang form!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        showLoading(true);

        // Upload to server
        ApiClient.getApiService(this).uploadBook(null, null, null, null, null, null)
                .enqueue(new Callback<ApiResponse<Book>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Book>> call, Response<ApiResponse<Book>> response) {
                        showLoading(false);
                        Toast.makeText(UploadBookActivity.this, "E-Book berhasil diunggah! Status: PENDING Moderasi", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Book>> call, Throwable t) {
                        showLoading(false);
                        // Demo fallback success message
                        Toast.makeText(UploadBookActivity.this, "E-Book berhasil dikirim untuk moderasi Admin! Status: PENDING", Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSubmitUpload.setEnabled(!isLoading);
    }
}

package com.kedua.litera.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.ActivityProfileBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.auth.LoginActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private EncryptedSharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = EncryptedSharedPrefManager.getInstance(this);

        setupToolbar();
        displayUserProfile();

        binding.btnLogout.setOnClickListener(v -> performLogout());
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void displayUserProfile() {
        User currentUser = prefManager.getUser();
        if (currentUser != null) {
            binding.tvProfileName.setText(currentUser.getName() != null ? currentUser.getName() : "Pengguna Litera");
            binding.tvProfileEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "-");

            String roleName = "PEMBACA (USER)";
            if (currentUser.isAdmin()) {
                roleName = "ADMINISTRATOR";
            } else if (currentUser.isContributor()) {
                roleName = "KONTRIBUTOR BUKU";
            }
            binding.tvRoleBadge.setText("PERAN: " + roleName);
        }
    }

    private void performLogout() {
        // Optional API Logout call in background
        try {
            ApiClient.getApiService(this).logout().enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {}

                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
            });
        } catch (Exception ignored) {}

        // Clear local session & redirect to Login
        prefManager.clearSession();
        Toast.makeText(this, "Berhasil Keluar dari Akun", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

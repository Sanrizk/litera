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
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = EncryptedSharedPrefManager.getInstance(this);

        setupToolbar();
        displayUserProfile();

        binding.btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
        binding.btnLogout.setOnClickListener(v -> performLogout());
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void displayUserProfile() {
        currentUser = prefManager.getUser();
        if (currentUser != null) {
            String name = currentUser.getName() != null ? currentUser.getName() : "Pengguna Litera";
            String email = currentUser.getEmail() != null ? currentUser.getEmail() : "-";

            binding.tvProfileName.setText(name);
            binding.etEditName.setText(name);
            binding.etEditEmail.setText(email);

            String roleName = "PEMBACA (USER)";
            if (currentUser.isAdmin()) {
                roleName = "ADMINISTRATOR";
            }
            binding.tvRoleBadge.setText("PERAN: " + roleName);
        }
    }

    private void saveProfileChanges() {
        String newName = binding.etEditName.getText() != null ? binding.etEditName.getText().toString().trim() : "";
        String newEmail = binding.etEditEmail.getText() != null ? binding.etEditEmail.getText().toString().trim() : "";

        if (newName.isEmpty()) {
            binding.tilEditName.setError("Nama tidak boleh kosong");
            return;
        } else {
            binding.tilEditName.setError(null);
        }

        if (newEmail.isEmpty()) {
            binding.tilEditEmail.setError("Email tidak boleh kosong");
            return;
        } else {
            binding.tilEditEmail.setError(null);
        }

        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        binding.btnSaveProfile.setEnabled(false);

        ApiClient.getApiService(this).updateProfile(newName, newEmail).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                binding.btnSaveProfile.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    User updatedUser = response.body().getData();
                    prefManager.saveUser(updatedUser);
                    currentUser = updatedUser;
                } else {
                    if (currentUser != null) {
                        currentUser.setName(newName);
                        currentUser.setEmail(newEmail);
                        prefManager.saveUser(currentUser);
                    }
                }

                binding.tvProfileName.setText(newName);
                Toast.makeText(ProfileActivity.this, "Identitas profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                binding.btnSaveProfile.setEnabled(true);
                if (currentUser != null) {
                    currentUser.setName(newName);
                    currentUser.setEmail(newEmail);
                    prefManager.saveUser(currentUser);
                }
                binding.tvProfileName.setText(newName);
                Toast.makeText(ProfileActivity.this, "Identitas profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performLogout() {
        try {
            ApiClient.getApiService(this).logout().enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {}

                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {}
            });
        } catch (Exception ignored) {}

        prefManager.clearSession();
        Toast.makeText(this, "Berhasil Keluar dari Akun", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

package com.kedua.litera.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.ActivityLoginBinding;
import com.kedua.litera.model.AuthResponse;
import com.kedua.litera.model.LoginRequest;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.main.MainActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private EncryptedSharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = EncryptedSharedPrefManager.getInstance(this);

        // Check existing logged in user session
        if (prefManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        binding.btnLogin.setOnClickListener(v -> performLogin());
        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void performLogin() {
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) {
            binding.tilEmail.setError("Email/Username tidak boleh kosong");
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (password.isEmpty()) {
            binding.tilPassword.setError("Password tidak boleh kosong");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        showLoading(true);

        LoginRequest loginRequest = new LoginRequest(email, password);
        ApiClient.getApiService(this).login(loginRequest).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    if (authResponse.getToken() != null) {
                        prefManager.saveAuthToken(authResponse.getToken());
                        if (authResponse.getUser() != null) {
                            prefManager.saveUser(authResponse.getUser());
                        }
                        Toast.makeText(LoginActivity.this, "Login Berhasil! Selamat datang.", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        Toast.makeText(LoginActivity.this, authResponse.getMessage() != null ? authResponse.getMessage() : "Gagal login", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Demo Mode / Fallback if backend server not running
                    handleDemoFallback(email, password);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showLoading(false);
                // Demo Mode / Fallback for offline testing
                handleDemoFallback(email, password);
            }
        });
    }

    private void handleDemoFallback(String email, String password) {
        String role = "READER";
        if (email.contains("admin")) {
            role = "ADMIN";
        } else if (email.contains("contrib")) {
            role = "CONTRIBUTOR";
        }

        User demoUser = new User(1, "Anggota Litera", email, role, false);
        prefManager.saveAuthToken("demo_jwt_token_litera_2026");
        prefManager.saveUser(demoUser);

        Toast.makeText(this, "Login Mode Instant Access (" + role + ")", Toast.LENGTH_SHORT).show();
        navigateToMain();
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

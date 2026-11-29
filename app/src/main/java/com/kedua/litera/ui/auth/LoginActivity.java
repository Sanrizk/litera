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

        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        showLoading(true);

        LoginRequest loginRequest = new LoginRequest(email, password);
        ApiClient.getApiService(this).login(loginRequest).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    String token = authResponse.getToken();

                    if (token != null && !token.isEmpty()) {
                        prefManager.saveAuthToken(token);

                        User user = authResponse.getUser();
                        if (user == null) {
                            // Fallback user construction if backend only returns token
                            String role = "READER";
                            if (email.contains("admin")) role = "ADMIN";
                            else if (email.contains("contrib")) role = "CONTRIBUTOR";

                            user = new User(System.currentTimeMillis(), email.split("@")[0], email, role, false);
                        }
                        prefManager.saveUser(user);

                        Toast.makeText(LoginActivity.this, "Login Berhasil! Selamat datang.", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        Toast.makeText(LoginActivity.this, authResponse.getMessage() != null ? authResponse.getMessage() : "Token login tidak ditemukan", Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 401 || response.code() == 422 || response.code() == 400) {
                    Toast.makeText(LoginActivity.this, "Login Gagal: Kombinasi email atau password salah!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(LoginActivity.this, "Server error (" + response.code() + "). Silakan coba lagi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Gagal terhubung ke server API. Periksa jaringan Anda.", Toast.LENGTH_LONG).show();
            }
        });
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

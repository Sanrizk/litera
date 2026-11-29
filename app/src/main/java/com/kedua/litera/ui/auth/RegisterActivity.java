package com.kedua.litera.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.ActivityRegisterBinding;
import com.kedua.litera.model.AuthResponse;
import com.kedua.litera.model.RegisterRequest;
import com.kedua.litera.ui.main.MainActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private EncryptedSharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = EncryptedSharedPrefManager.getInstance(this);

        binding.btnRegister.setOnClickListener(v -> performRegister());
        binding.tvLoginPrompt.setOnClickListener(v -> finish());
    }

    private void performRegister() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        String role = binding.rbContributor.isChecked() ? "CONTRIBUTOR" : "READER";

        if (name.isEmpty()) {
            binding.tilName.setError("Nama tidak boleh kosong");
            return;
        } else {
            binding.tilName.setError(null);
        }

        if (email.isEmpty()) {
            binding.tilEmail.setError("Email tidak boleh kosong");
            return;
        } else {
            binding.tilEmail.setError(null);
        }

        if (password.length() < 6) {
            binding.tilPassword.setError("Password minimal 6 karakter");
            return;
        } else {
            binding.tilPassword.setError(null);
        }

        if (!com.kedua.litera.util.NetworkUtils.isInternetAvailable(this)) {
            com.kedua.litera.util.NetworkDialogHelper.showNoInternetDialog(this, null);
            return;
        }

        showLoading(true);

        RegisterRequest request = new RegisterRequest(name, email, password, role);
        ApiClient.getApiService(this).register(request).enqueue(new Callback<AuthResponse>() {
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
                        Toast.makeText(RegisterActivity.this, "Pendaftaran Berhasil!", Toast.LENGTH_SHORT).show();
                        navigateToMain();
                    } else {
                        Toast.makeText(RegisterActivity.this, authResponse.getMessage() != null ? authResponse.getMessage() : "Gagal mendaftar", Toast.LENGTH_SHORT).show();
                    }
                } else if (response.code() == 422 || response.code() == 400) {
                    Toast.makeText(RegisterActivity.this, "Registrasi Gagal: Email sudah terdaftar atau input tidak valid!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(RegisterActivity.this, "Gagal mendaftar. Kode: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(RegisterActivity.this, "Gagal terhubung ke server API. Periksa jaringan Anda.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!isLoading);
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

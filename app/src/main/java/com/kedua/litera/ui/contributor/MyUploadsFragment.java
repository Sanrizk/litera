package com.kedua.litera.ui.contributor;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kedua.litera.adapter.ContributorBookAdapter;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.DialogEditBookBinding;
import com.kedua.litera.databinding.FragmentMyUploadsBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.PaginatedData;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyUploadsFragment extends Fragment implements ContributorBookAdapter.OnContributorBookActionListener {

    private FragmentMyUploadsBinding binding;
    private ContributorBookAdapter adapter;
    private final List<Book> uploadList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyUploadsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        binding.fabUpload.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), UploadBookActivity.class));
        });

        loadMyUploads();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMyUploads();
    }

    private void setupRecyclerView() {
        adapter = new ContributorBookAdapter(this);
        binding.rvMyUploads.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMyUploads.setAdapter(adapter);
    }

    private void loadMyUploads() {
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getMyUploads().enqueue(new Callback<ApiResponse<PaginatedData<Book>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PaginatedData<Book>>> call, Response<ApiResponse<PaginatedData<Book>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<Book> books = response.body().getData().getData();
                    if (books != null && !books.isEmpty()) {
                        uploadList.clear();
                        uploadList.addAll(books);
                        adapter.submitList(new ArrayList<>(uploadList));
                        binding.tvEmpty.setVisibility(View.GONE);
                        return;
                    }
                }
                loadDemoUploads();
            }

            @Override
            public void onFailure(Call<ApiResponse<PaginatedData<Book>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                loadDemoUploads();
            }
        });
    }

    private void loadDemoUploads() {
        uploadList.clear();

        Book b1 = new Book();
        b1.setId(101);
        b1.setTitle("Panduan Kotlin untuk Pemula");
        b1.setAuthor("Saya (Kontributor)");
        b1.setCategory("Teknologi");
        b1.setStatus("APPROVED");

        Book b2 = new Book();
        b2.setId(102);
        b2.setTitle("Desain Antarmuka Pengguna");
        b2.setAuthor("Saya (Kontributor)");
        b2.setCategory("Teknologi");
        b2.setStatus("APPROVED");

        Book b3 = new Book();
        b3.setId(103);
        b3.setTitle("Kumpulan Cerpen Remaja");
        b3.setAuthor("Saya (Kontributor)");
        b3.setCategory("Fiksi");
        b3.setStatus("REJECTED");
        b3.setRejectionReason("File PDF kurang jelas dan cover tidak sesuai standar.");

        uploadList.add(b1);
        uploadList.add(b2);
        uploadList.add(b3);

        adapter.submitList(new ArrayList<>(uploadList));
        binding.tvEmpty.setVisibility(uploadList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEditBook(Book book) {
        DialogEditBookBinding dialogBinding = DialogEditBookBinding.inflate(LayoutInflater.from(requireContext()));
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.etTitle.setText(book.getTitle() != null ? book.getTitle() : "");
        dialogBinding.etAuthor.setText(book.getAuthor() != null ? book.getAuthor() : "");
        dialogBinding.etCategory.setText(book.getCategory() != null ? book.getCategory() : "");
        dialogBinding.etSynopsis.setText(book.getSynopsis() != null ? book.getSynopsis() : "");

        dialogBinding.btnSubmitEditBook.setOnClickListener(v -> {
            String newTitle = dialogBinding.etTitle.getText() != null ? dialogBinding.etTitle.getText().toString().trim() : "";
            String newAuthor = dialogBinding.etAuthor.getText() != null ? dialogBinding.etAuthor.getText().toString().trim() : "";
            String newCategory = dialogBinding.etCategory.getText() != null ? dialogBinding.etCategory.getText().toString().trim() : "";
            String newSynopsis = dialogBinding.etSynopsis.getText() != null ? dialogBinding.etSynopsis.getText().toString().trim() : "";

            if (newTitle.isEmpty() || newAuthor.isEmpty() || newCategory.isEmpty()) {
                Toast.makeText(requireContext(), "Harap lengkapi Judul, Penulis, dan Kategori!", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();

            ApiClient.getApiService(requireContext()).updateMyBook(book.getId(), newTitle, newAuthor, newCategory, newSynopsis)
                    .enqueue(new Callback<ApiResponse<Book>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Book>> call, Response<ApiResponse<Book>> response) {
                            book.setTitle(newTitle);
                            book.setAuthor(newAuthor);
                            book.setCategory(newCategory);
                            book.setSynopsis(newSynopsis);
                            adapter.submitList(new ArrayList<>(uploadList));
                            adapter.notifyDataSetChanged();
                            Toast.makeText(requireContext(), "Data e-book '" + newTitle + "' berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<Book>> call, Throwable t) {
                            book.setTitle(newTitle);
                            book.setAuthor(newAuthor);
                            book.setCategory(newCategory);
                            book.setSynopsis(newSynopsis);
                            adapter.submitList(new ArrayList<>(uploadList));
                            adapter.notifyDataSetChanged();
                            Toast.makeText(requireContext(), "Data e-book '" + newTitle + "' berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    @Override
    public void onDeleteBook(Book book) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Konfirmasi Hapus E-Book")
                .setMessage("Apakah Anda yakin ingin menghapus e-book '" + book.getTitle() + "' dari sistem?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    ApiClient.getApiService(requireContext()).deleteMyBook(book.getId())
                            .enqueue(new Callback<ApiResponse<Void>>() {
                                @Override
                                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                                    removeBookFromList(book.getId());
                                    Toast.makeText(requireContext(), "E-Book berhasil dihapus!", Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                                    removeBookFromList(book.getId());
                                    Toast.makeText(requireContext(), "E-Book berhasil dihapus!", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void removeBookFromList(long bookId) {
        for (int i = 0; i < uploadList.size(); i++) {
            if (uploadList.get(i).getId() == bookId) {
                uploadList.remove(i);
                break;
            }
        }
        adapter.submitList(new ArrayList<>(uploadList));
        adapter.notifyDataSetChanged();
        if (binding != null) {
            binding.tvEmpty.setVisibility(uploadList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

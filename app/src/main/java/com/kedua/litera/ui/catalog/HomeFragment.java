package com.kedua.litera.ui.catalog;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.kedua.litera.adapter.BookAdapter;
import com.kedua.litera.data.local.AppDatabase;
import com.kedua.litera.data.local.BookEntity;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.data.storage.InternalFileManager;
import com.kedua.litera.databinding.FragmentHomeBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.PaginatedData;
import com.kedua.litera.ui.detail.BookDetailActivity;
import com.kedua.litera.ui.main.MainActivity;
import com.kedua.litera.ui.reader.ReaderActivity;
import com.kedua.litera.util.NetworkDialogHelper;
import com.kedua.litera.util.NetworkUtils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment implements BookAdapter.OnBookActionListener {

    private FragmentHomeBinding binding;
    private BookAdapter bookAdapter;
    private final List<Book> allBooksList = new ArrayList<>();
    private String selectedCategory = "Semua";
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        setupSearchAndFilter();
        loadBooksData();
    }

    private void setupRecyclerView() {
        bookAdapter = new BookAdapter(this);
        binding.rvBooks.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvBooks.setAdapter(bookAdapter);
    }

    private void setupSearchAndFilter() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterBooks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == binding.chipAll.getId()) selectedCategory = "Semua";
            else if (checkedId == binding.chipFiction.getId()) selectedCategory = "Fiksi";
            else if (checkedId == binding.chipNonFiction.getId()) selectedCategory = "Non-Fiksi";
            else if (checkedId == binding.chipScience.getId()) selectedCategory = "Sains";
            else if (checkedId == binding.chipTech.getId()) selectedCategory = "Teknologi";
            else if (checkedId == binding.chipHistory.getId()) selectedCategory = "Sejarah";

            filterBooks();
        });
    }

    private void loadBooksData() {
        if (!NetworkUtils.isInternetAvailable(requireContext())) {
            loadFromRoomCache();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getBooks(null, null).enqueue(new Callback<ApiResponse<PaginatedData<Book>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PaginatedData<Book>>> call, Response<ApiResponse<PaginatedData<Book>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<Book> books = response.body().getData().getData();
                    if (books != null && !books.isEmpty()) {
                        allBooksList.clear();
                        allBooksList.addAll(books);
                        cacheBooksToRoom(allBooksList);
                        filterBooks();
                        return;
                    }
                }
                loadFromRoomCache();
            }

            @Override
            public void onFailure(Call<ApiResponse<PaginatedData<Book>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                loadFromRoomCache();
            }
        });
    }

    private void loadFromRoomCache() {
        AppDatabase.getInstance(requireContext()).bookDao().getAllApprovedBooks().observe(getViewLifecycleOwner(), entities -> {
            if (entities != null && !entities.isEmpty()) {
                allBooksList.clear();
                for (BookEntity entity : entities) {
                    allBooksList.add(entity.toModel());
                }
                filterBooks();
            } else {
                // Populate initial demo books if database is empty
                populateDemoBooks();
            }
        });
    }

    private void populateDemoBooks() {
        allBooksList.clear();

        Book b1 = new Book();
        b1.setId(1);
        b1.setTitle("Pemrograman Java Modern");
        b1.setAuthor("Budi Santoso");
        b1.setCategory("Teknologi");
        b1.setSynopsis("Panduan lengkap pemrograman Java modern dengan arsitektur bersih.");
        b1.setCoverUrl("https://via.placeholder.com/150");
        b1.setFileType("pdf");
        b1.setStatus("APPROVED");
        b1.setRatingAverage(4.8f);
        b1.setReviewCount(15);
        b1.setTotalPages(120);

        Book b2 = new Book();
        b2.setId(2);
        b2.setTitle("Petualangan di Nusantara");
        b2.setAuthor("Siti Nurhaliza");
        b2.setCategory("Fiksi");
        b2.setSynopsis("Kisah novel fiksi sejarah perjalanan memikat di bumi nusantara.");
        b2.setCoverUrl("https://via.placeholder.com/150");
        b2.setFileType("epub");
        b2.setStatus("APPROVED");
        b2.setRatingAverage(4.5f);
        b2.setReviewCount(8);
        b2.setTotalPages(95);

        Book b3 = new Book();
        b3.setId(3);
        b3.setTitle("Sejarah Peradaban Manusia");
        b3.setAuthor("Dr. Hendra");
        b3.setCategory("Sejarah");
        b3.setSynopsis("Analisis mendalam peradaban dunia abad 20.");
        b3.setCoverUrl("https://via.placeholder.com/150");
        b3.setFileType("pdf");
        b3.setStatus("APPROVED");
        b3.setRatingAverage(4.9f);
        b3.setReviewCount(22);
        b3.setTotalPages(210);

        allBooksList.add(b1);
        allBooksList.add(b2);
        allBooksList.add(b3);

        cacheBooksToRoom(allBooksList);
        filterBooks();
    }

    private void cacheBooksToRoom(List<Book> books) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<BookEntity> entities = new ArrayList<>();
            for (Book b : books) {
                entities.add(BookEntity.fromModel(b));
            }
            AppDatabase.getInstance(requireContext()).bookDao().insertAll(entities);
        });
    }

    private void filterBooks() {
        List<Book> filtered = new ArrayList<>();
        for (Book b : allBooksList) {
            boolean matchesCategory = selectedCategory.equalsIgnoreCase("Semua") ||
                    b.getCategory() != null && b.getCategory().equalsIgnoreCase(selectedCategory);

            boolean matchesSearch = currentSearchQuery.isEmpty() ||
                    (b.getTitle() != null && b.getTitle().toLowerCase().contains(currentSearchQuery.toLowerCase())) ||
                    (b.getAuthor() != null && b.getAuthor().toLowerCase().contains(currentSearchQuery.toLowerCase()));

            if (matchesCategory && matchesSearch) {
                filtered.add(b);
            }
        }

        bookAdapter.submitList(filtered);
        binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onBookClick(Book book) {
        Intent intent = new Intent(requireContext(), BookDetailActivity.class);
        intent.putExtra("BOOK_ID", book.getId());
        intent.putExtra("BOOK_TITLE", book.getTitle());
        intent.putExtra("BOOK_AUTHOR", book.getAuthor());
        intent.putExtra("BOOK_CATEGORY", book.getCategory());
        intent.putExtra("BOOK_SYNOPSIS", book.getSynopsis());
        intent.putExtra("BOOK_FILE_TYPE", book.getFileType());
        intent.putExtra("BOOK_RATING", book.getRatingAverage());
        startActivity(intent);
    }

    @Override
    public void onInstantReadClick(Book book) {
        Intent intent = new Intent(requireContext(), ReaderActivity.class);
        intent.putExtra("BOOK_ID", book.getId());
        intent.putExtra("BOOK_TITLE", book.getTitle());
        intent.putExtra("BOOK_FILE_TYPE", book.getFileType() != null ? book.getFileType() : "pdf");
        intent.putExtra("LAST_PAGE", book.getLastPageRead());
        intent.putExtra("TOTAL_PAGES", book.getTotalPages() > 0 ? book.getTotalPages() : 100);
        startActivity(intent);
    }

    @Override
    public void onDownloadClick(Book book) {
        String fileName = "book_" + book.getId() + "." + (book.getFileType() != null ? book.getFileType() : "pdf");
        String sampleContent = "Sample content for e-book " + book.getTitle() + "\nAuthor: " + book.getAuthor();
        InputStream is = new ByteArrayInputStream(sampleContent.getBytes(StandardCharsets.UTF_8));

        Executors.newSingleThreadExecutor().execute(() -> {
            InternalFileManager.saveEbookFile(requireContext(), fileName, is);
            AppDatabase.getInstance(requireContext()).bookDao().updateDownloadState(book.getId(), fileName);

            requireActivity().runOnUiThread(() -> {
                book.setDownloaded(true);
                bookAdapter.notifyDataSetChanged();
                Toast.makeText(requireContext(), "Buku '" + book.getTitle() + "' berhasil diunduh ke Internal Storage!", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

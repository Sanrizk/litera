package com.kedua.litera.ui.library;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kedua.litera.adapter.LibraryBookAdapter;
import com.kedua.litera.data.local.AppDatabase;
import com.kedua.litera.data.local.BookEntity;
import com.kedua.litera.databinding.FragmentLibraryBinding;
import com.kedua.litera.model.Book;
import com.kedua.litera.ui.reader.ReaderActivity;

import java.util.ArrayList;
import java.util.List;

public class LibraryFragment extends Fragment implements LibraryBookAdapter.OnLibraryActionListener {

    private FragmentLibraryBinding binding;
    private LibraryBookAdapter libraryAdapter;
    private String selectedStatus = "READING";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        setupTabs();
        observeLibraryData();
    }

    private void setupRecyclerView() {
        libraryAdapter = new LibraryBookAdapter(this);
        binding.rvLibrary.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLibrary.setAdapter(libraryAdapter);
    }

    private void setupTabs() {
        binding.chipGroupShelf.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == binding.chipReading.getId()) {
                selectedStatus = "READING";
            } else if (checkedId == binding.chipFinished.getId()) {
                selectedStatus = "FINISHED";
            } else if (checkedId == binding.chipOnHold.getId()) {
                selectedStatus = "ON_HOLD";
            }
            observeLibraryData();
        });
    }

    private void observeLibraryData() {
        AppDatabase.getInstance(requireContext()).bookDao().getAllLibraryBooks().observe(getViewLifecycleOwner(), entities -> {
            List<Book> filtered = new ArrayList<>();
            if (entities != null) {
                for (BookEntity entity : entities) {
                    Book model = entity.toModel();
                    String status = model.getReadingStatus() != null ? model.getReadingStatus() : "READING";
                    if (selectedStatus.equalsIgnoreCase(status)) {
                        filtered.add(model);
                    }
                }
            }

            libraryAdapter.submitList(filtered);
            binding.tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onResumeReading(Book book) {
        Intent intent = new Intent(requireContext(), ReaderActivity.class);
        intent.putExtra("BOOK_ID", book.getId());
        intent.putExtra("BOOK_TITLE", book.getTitle());
        intent.putExtra("BOOK_FILE_TYPE", book.getFileType() != null ? book.getFileType() : "pdf");
        intent.putExtra("LAST_PAGE", book.getLastPageRead());
        intent.putExtra("TOTAL_PAGES", book.getTotalPages() > 0 ? book.getTotalPages() : 100);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

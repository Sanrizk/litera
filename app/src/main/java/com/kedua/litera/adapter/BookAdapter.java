package com.kedua.litera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kedua.litera.R;
import com.kedua.litera.data.storage.InternalFileManager;
import com.kedua.litera.databinding.ItemBookCatalogBinding;
import com.kedua.litera.model.Book;

import java.util.Locale;

public class BookAdapter extends ListAdapter<Book, BookAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onBookClick(Book book);
        void onInstantReadClick(Book book);
        void onDownloadClick(Book book);
    }

    private final OnBookActionListener listener;

    public BookAdapter(OnBookActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Book> DIFF_CALLBACK = new DiffUtil.ItemCallback<Book>() {
        @Override
        public boolean areItemsTheSame(@NonNull Book oldItem, @NonNull Book newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Book oldItem, @NonNull Book newItem) {
            return oldItem.getTitle().equals(newItem.getTitle()) &&
                    oldItem.isDownloaded() == newItem.isDownloaded() &&
                    oldItem.getRatingAverage() == newItem.getRatingAverage();
        }
    };

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookCatalogBinding binding = ItemBookCatalogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new BookViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class BookViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookCatalogBinding binding;

        BookViewHolder(ItemBookCatalogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Book book) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(book.getTitle());
            binding.tvAuthor.setText(book.getAuthor());
            binding.tvCategory.setText(book.getCategory());
            binding.tvRating.setText(String.format(Locale.getDefault(), "★ %.1f", book.getRatingAverage()));
            binding.tvReviewCount.setText(String.format(Locale.getDefault(), "(%d)", book.getReviewCount()));

            // Cover Image
            Glide.with(context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.ivCover);

            // Offline status check
            boolean isLocalAvailable = book.isDownloaded() ||
                    InternalFileManager.isEbookDownloaded(context, "book_" + book.getId() + "." + (book.getFileType() != null ? book.getFileType() : "pdf"));
            binding.tvOfflineBadge.setVisibility(isLocalAvailable ? View.VISIBLE : View.GONE);

            // Listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onBookClick(book);
            });

            binding.btnRead.setOnClickListener(v -> {
                if (listener != null) listener.onInstantReadClick(book);
            });

            binding.btnDownload.setOnClickListener(v -> {
                if (listener != null) listener.onDownloadClick(book);
            });
        }
    }
}

package com.kedua.litera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.kedua.litera.R;
import com.kedua.litera.databinding.ItemBookLibraryBinding;
import com.kedua.litera.model.Book;

import java.util.Locale;

public class LibraryBookAdapter extends ListAdapter<Book, LibraryBookAdapter.LibraryViewHolder> {

    public interface OnLibraryActionListener {
        void onResumeReading(Book book);
    }

    private final OnLibraryActionListener listener;

    public LibraryBookAdapter(OnLibraryActionListener listener) {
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
            return oldItem.getLastPageRead() == newItem.getLastPageRead() &&
                    String.valueOf(oldItem.getReadingStatus()).equals(String.valueOf(newItem.getReadingStatus()));
        }
    };

    @NonNull
    @Override
    public LibraryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookLibraryBinding binding = ItemBookLibraryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LibraryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LibraryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class LibraryViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookLibraryBinding binding;

        LibraryViewHolder(ItemBookLibraryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Book book) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(book.getTitle());
            binding.tvAuthor.setText(book.getAuthor());

            String status = book.getReadingStatus() != null ? book.getReadingStatus() : "READING";
            if ("FINISHED".equalsIgnoreCase(status)) {
                binding.tvStatusBadge.setText(R.string.shelf_finished);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.brand_green));
            } else if ("ON_HOLD".equalsIgnoreCase(status)) {
                binding.tvStatusBadge.setText(R.string.shelf_on_hold);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.status_pending));
            } else {
                binding.tvStatusBadge.setText(R.string.shelf_reading);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.brand_red));
            }

            int totalPages = book.getTotalPages() > 0 ? book.getTotalPages() : 100;
            int percentage = book.getProgressPercentage();
            binding.tvProgressText.setText(context.getString(R.string.progress_format, book.getLastPageRead(), totalPages, percentage));
            binding.progressIndicator.setProgress(percentage);

            Glide.with(context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.ivCover);

            binding.btnResume.setOnClickListener(v -> {
                if (listener != null) listener.onResumeReading(book);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onResumeReading(book);
            });
        }
    }
}

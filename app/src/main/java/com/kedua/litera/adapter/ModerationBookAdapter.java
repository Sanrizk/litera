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
import com.kedua.litera.databinding.ItemModerationBookBinding;
import com.kedua.litera.model.Book;

public class ModerationBookAdapter extends ListAdapter<Book, ModerationBookAdapter.ModerationViewHolder> {

    public interface OnModerationActionListener {
        void onApprove(Book book);
        void onReject(Book book);
    }

    private final OnModerationActionListener listener;

    public ModerationBookAdapter(OnModerationActionListener listener) {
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
            return String.valueOf(oldItem.getStatus()).equals(String.valueOf(newItem.getStatus()));
        }
    };

    @NonNull
    @Override
    public ModerationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemModerationBookBinding binding = ItemModerationBookBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ModerationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ModerationViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ModerationViewHolder extends RecyclerView.ViewHolder {
        private final ItemModerationBookBinding binding;

        ModerationViewHolder(ItemModerationBookBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Book book) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(book.getTitle());
            binding.tvAuthor.setText(book.getAuthor());
            binding.tvUploader.setText(context.getString(R.string.full_name) + ": " + (book.getUploaderName() != null ? book.getUploaderName() : "Kontributor"));
            binding.tvCategoryAndFormat.setText("Kategori: " + book.getCategory() + " | Format: ." + (book.getFileType() != null ? book.getFileType().toUpperCase() : "PDF"));
            binding.tvSynopsis.setText(book.getSynopsis());

            Glide.with(context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.ivCover);

            binding.btnApprove.setOnClickListener(v -> {
                if (listener != null) listener.onApprove(book);
            });

            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) listener.onReject(book);
            });
        }
    }
}

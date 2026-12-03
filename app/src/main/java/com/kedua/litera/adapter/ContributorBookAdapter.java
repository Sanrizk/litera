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
import com.kedua.litera.databinding.ItemContributorBookBinding;
import com.kedua.litera.model.Book;

public class ContributorBookAdapter extends ListAdapter<Book, ContributorBookAdapter.ContributorViewHolder> {

    public interface OnContributorBookActionListener {
        void onEditBook(Book book);
        void onDeleteBook(Book book);
    }

    private final OnContributorBookActionListener listener;

    public ContributorBookAdapter(OnContributorBookActionListener listener) {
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
            return String.valueOf(oldItem.getTitle()).equals(String.valueOf(newItem.getTitle())) &&
                    String.valueOf(oldItem.getCategory()).equals(String.valueOf(newItem.getCategory()));
        }
    };

    @NonNull
    @Override
    public ContributorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemContributorBookBinding binding = ItemContributorBookBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ContributorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ContributorViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ContributorViewHolder extends RecyclerView.ViewHolder {
        private final ItemContributorBookBinding binding;

        ContributorViewHolder(ItemContributorBookBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Book book) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(book.getTitle());
            binding.tvAuthor.setText(book.getAuthor());
            binding.tvCategory.setText(book.getCategory());

            if ("REJECTED".equalsIgnoreCase(book.getStatus()) && book.getRejectionReason() != null && !book.getRejectionReason().isEmpty()) {
                binding.tvRejectionReason.setText(context.getString(R.string.rejection_reason, book.getRejectionReason()));
                binding.tvRejectionReason.setVisibility(View.VISIBLE);
            } else {
                binding.tvRejectionReason.setVisibility(View.GONE);
            }

            Glide.with(context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.ivCover);

            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEditBook(book);
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteBook(book);
            });
        }
    }
}

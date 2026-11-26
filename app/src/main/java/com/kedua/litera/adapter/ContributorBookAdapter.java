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

    public ContributorBookAdapter() {
        super(DIFF_CALLBACK);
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

            String status = book.getStatus() != null ? book.getStatus() : "PENDING";
            if ("APPROVED".equalsIgnoreCase(status)) {
                binding.tvStatusBadge.setText(R.string.status_approved);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.status_approved));
                binding.tvRejectionReason.setVisibility(View.GONE);
            } else if ("REJECTED".equalsIgnoreCase(status)) {
                binding.tvStatusBadge.setText(R.string.status_rejected);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.status_rejected));

                if (book.getRejectionReason() != null && !book.getRejectionReason().isEmpty()) {
                    binding.tvRejectionReason.setText(context.getString(R.string.rejection_reason, book.getRejectionReason()));
                    binding.tvRejectionReason.setVisibility(View.VISIBLE);
                } else {
                    binding.tvRejectionReason.setVisibility(View.GONE);
                }
            } else {
                binding.tvStatusBadge.setText(R.string.status_pending);
                binding.tvStatusBadge.setBackgroundColor(context.getColor(R.color.status_pending));
                binding.tvRejectionReason.setVisibility(View.GONE);
            }

            Glide.with(context)
                    .load(book.getCoverUrl())
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.ivCover);
        }
    }
}

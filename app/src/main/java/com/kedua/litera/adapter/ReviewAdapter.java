package com.kedua.litera.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.kedua.litera.databinding.ItemReviewBinding;
import com.kedua.litera.model.Review;

public class ReviewAdapter extends ListAdapter<Review, ReviewAdapter.ReviewViewHolder> {

    public interface OnReviewActionListener {
        void onDeleteReview(Review review);
    }

    private final OnReviewActionListener listener;
    private final boolean isAdminOrOwner;

    public ReviewAdapter(OnReviewActionListener listener, boolean isAdminOrOwner) {
        super(DIFF_CALLBACK);
        this.listener = listener;
        this.isAdminOrOwner = isAdminOrOwner;
    }

    private static final DiffUtil.ItemCallback<Review> DIFF_CALLBACK = new DiffUtil.ItemCallback<Review>() {
        @Override
        public boolean areItemsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Review oldItem, @NonNull Review newItem) {
            return oldItem.getComment().equals(newItem.getComment()) &&
                    oldItem.getRating() == newItem.getRating();
        }
    };

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewBinding binding = ItemReviewBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReviewViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final ItemReviewBinding binding;

        ReviewViewHolder(ItemReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Review review) {
            binding.tvUserName.setText(review.getUserName() != null ? review.getUserName() : "Pengguna Litera");
            binding.ratingBar.setRating(review.getRating());
            binding.tvDate.setText(review.getCreatedAt() != null ? review.getCreatedAt() : "");
            binding.tvComment.setText(review.getComment());

            binding.btnDeleteReview.setVisibility(isAdminOrOwner ? View.VISIBLE : View.GONE);
            binding.btnDeleteReview.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteReview(review);
            });
        }
    }
}

package com.kedua.litera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.kedua.litera.R;
import com.kedua.litera.databinding.ItemMemberBinding;
import com.kedua.litera.model.User;

public class MemberAdapter extends ListAdapter<User, MemberAdapter.MemberViewHolder> {

    public interface OnMemberActionListener {
        void onToggleSuspend(User user);
    }

    private final OnMemberActionListener listener;

    public MemberAdapter(OnMemberActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<User> DIFF_CALLBACK = new DiffUtil.ItemCallback<User>() {
        @Override
        public boolean areItemsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull User oldItem, @NonNull User newItem) {
            return oldItem.isSuspended() == newItem.isSuspended() &&
                    oldItem.getRole().equals(newItem.getRole());
        }
    };

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMemberBinding binding = ItemMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MemberViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private final ItemMemberBinding binding;

        MemberViewHolder(ItemMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User user) {
            Context context = itemView.getContext();
            binding.tvName.setText(user.getName());
            binding.tvEmail.setText(user.getEmail());
            binding.tvRole.setText(context.getString(R.string.role) + ": " + user.getRole());

            if (user.isSuspended()) {
                binding.btnSuspendToggle.setText(R.string.unsuspend_user);
                binding.btnSuspendToggle.setBackgroundColor(context.getColor(R.color.brand_green));
            } else {
                binding.btnSuspendToggle.setText(R.string.suspend_user);
                binding.btnSuspendToggle.setBackgroundColor(context.getColor(R.color.brand_red));
            }

            binding.btnSuspendToggle.setOnClickListener(v -> {
                if (listener != null) listener.onToggleSuspend(user);
            });
        }
    }
}

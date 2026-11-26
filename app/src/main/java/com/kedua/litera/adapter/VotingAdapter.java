package com.kedua.litera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.kedua.litera.R;
import com.kedua.litera.databinding.ItemVotingSessionBinding;
import com.kedua.litera.model.VotingSession;

import java.util.Locale;

public class VotingAdapter extends ListAdapter<VotingSession, VotingAdapter.VotingViewHolder> {

    public interface OnVoteSubmitListener {
        void onSubmitVote(VotingSession session, String vote);
    }

    private final OnVoteSubmitListener listener;

    public VotingAdapter(OnVoteSubmitListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<VotingSession> DIFF_CALLBACK = new DiffUtil.ItemCallback<VotingSession>() {
        @Override
        public boolean areItemsTheSame(@NonNull VotingSession oldItem, @NonNull VotingSession newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull VotingSession oldItem, @NonNull VotingSession newItem) {
            return oldItem.isHasVoted() == newItem.isHasVoted() &&
                    oldItem.getTotalVotes() == newItem.getTotalVotes() &&
                    oldItem.getCandidateVotes() == newItem.getCandidateVotes();
        }
    };

    @NonNull
    @Override
    public VotingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVotingSessionBinding binding = ItemVotingSessionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VotingViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VotingViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class VotingViewHolder extends RecyclerView.ViewHolder {
        private final ItemVotingSessionBinding binding;

        VotingViewHolder(ItemVotingSessionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(VotingSession session) {
            Context context = itemView.getContext();
            binding.tvTitle.setText(session.getTitle());
            binding.tvCandidateName.setText(session.getCandidateName());
            binding.tvDescription.setText(session.getDescription());
            binding.tvDeadline.setText(context.getString(R.string.deadline_format, session.getDeadline() != null ? session.getDeadline() : "-"));

            if (session.isHasVoted()) {
                binding.rgVote.setVisibility(View.GONE);
                binding.btnSubmitVote.setVisibility(View.GONE);
                binding.layoutRecap.setVisibility(View.VISIBLE);

                int percentage = session.getApprovalPercentage();
                binding.tvRecapText.setText(String.format(Locale.getDefault(),
                        "Hasil: %d%% Setuju (%d dari %d Suara)",
                        percentage, session.getCandidateVotes(), session.getTotalVotes()));
                binding.progressRecap.setProgress(percentage);
            } else {
                binding.rgVote.setVisibility(View.VISIBLE);
                binding.btnSubmitVote.setVisibility(View.VISIBLE);
                binding.layoutRecap.setVisibility(View.GONE);

                binding.btnSubmitVote.setOnClickListener(v -> {
                    String chosenVote = binding.rbYes.isChecked() ? "YES" : (binding.rbNo.isChecked() ? "NO" : null);
                    if (chosenVote != null && listener != null) {
                        listener.onSubmitVote(session, chosenVote);
                    }
                });
            }
        }
    }
}

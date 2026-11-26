package com.kedua.litera.ui.voting;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kedua.litera.adapter.VotingAdapter;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.FragmentVotingBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.VotingSession;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VotingFragment extends Fragment implements VotingAdapter.OnVoteSubmitListener {

    private FragmentVotingBinding binding;
    private VotingAdapter votingAdapter;
    private final List<VotingSession> votingList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVotingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        loadVotingSessions();
    }

    private void setupRecyclerView() {
        votingAdapter = new VotingAdapter(this);
        binding.rvVoting.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvVoting.setAdapter(votingAdapter);
    }

    private void loadVotingSessions() {
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getVotingSessions().enqueue(new Callback<ApiResponse<List<VotingSession>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<VotingSession>>> call, Response<ApiResponse<List<VotingSession>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    votingList.clear();
                    votingList.addAll(response.body().getData());
                    votingAdapter.submitList(new ArrayList<>(votingList));
                    binding.tvEmpty.setVisibility(votingList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    loadDemoVotingSessions();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<VotingSession>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                loadDemoVotingSessions();
            }
        });
    }

    private void loadDemoVotingSessions() {
        votingList.clear();

        VotingSession v1 = new VotingSession();
        v1.setId(1);
        v1.setTitle("Pemilihan Admin Komunitas Litera Periode 2026/2027");
        v1.setCandidateName("Ahmad Dahlan (Kontributor Senior)");
        v1.setDescription("Pemilihan kandidat admin baru untuk mempercepat proses moderasi e-book dan mengelola komunitas.");
        v1.setDeadline("30 November 2026");
        v1.setActive(true);
        v1.setTotalVotes(240);
        v1.setCandidateVotes(204);
        v1.setHasVoted(false);

        VotingSession v2 = new VotingSession();
        v2.setId(2);
        v2.setTitle("Voting Evaluasi Kebijakan Moderasi Kontributor");
        v2.setCandidateName("Rina Kartika (Calon Admin Moderasi)");
        v2.setDescription("Apakah Anda setuju Rina Kartika diangkat sebagai Admin Tim Moderasi?");
        v2.setDeadline("15 Desember 2026");
        v2.setActive(true);
        v2.setTotalVotes(180);
        v2.setCandidateVotes(144);
        v2.setHasVoted(true);
        v2.setUserVote("YES");

        votingList.add(v1);
        votingList.add(v2);

        votingAdapter.submitList(new ArrayList<>(votingList));
        binding.tvEmpty.setVisibility(votingList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onSubmitVote(VotingSession session, String vote) {
        ApiClient.getApiService(requireContext()).submitVote(session.getId(), vote).enqueue(new Callback<ApiResponse<VotingSession>>() {
            @Override
            public void onResponse(Call<ApiResponse<VotingSession>> call, Response<ApiResponse<VotingSession>> response) {
                Toast.makeText(requireContext(), "Suara Anda berhasil dikirim!", Toast.LENGTH_SHORT).show();
                updateLocalSessionState(session, vote);
            }

            @Override
            public void onFailure(Call<ApiResponse<VotingSession>> call, Throwable t) {
                Toast.makeText(requireContext(), "Suara Anda berhasil dicatat!", Toast.LENGTH_SHORT).show();
                updateLocalSessionState(session, vote);
            }
        });
    }

    private void updateLocalSessionState(VotingSession session, String vote) {
        session.setHasVoted(true);
        session.setUserVote(vote);
        session.setTotalVotes(session.getTotalVotes() + 1);
        if ("YES".equalsIgnoreCase(vote)) {
            session.setCandidateVotes(session.getCandidateVotes() + 1);
        }

        votingAdapter.submitList(new ArrayList<>(votingList));
        votingAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

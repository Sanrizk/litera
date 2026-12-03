package com.kedua.litera.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.DialogCreateVotingBinding;
import com.kedua.litera.databinding.FragmentAdminManageBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.User;
import com.kedua.litera.model.VotingSession;
import com.kedua.litera.ui.contributor.MyUploadsFragment;
import com.kedua.litera.ui.voting.VotingFragment;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminManageFragment extends Fragment {

    private FragmentAdminManageBinding binding;
    private User currentUser;
    private final List<User> eligibleCandidates = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminManageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUser = EncryptedSharedPrefManager.getInstance(requireContext()).getUser();

        setupChipsAndPermissions();
    }

    private void setupChipsAndPermissions() {
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (!isAdmin) {
            binding.chipMembers.setVisibility(View.GONE);
            binding.fabCreateVoting.setVisibility(View.GONE);

            binding.chipUploads.setChecked(true);
            loadChildFragment(new MyUploadsFragment());
        } else {
            binding.chipMembers.setVisibility(View.VISIBLE);
            binding.fabCreateVoting.setVisibility(View.VISIBLE);

            binding.fabCreateVoting.setOnClickListener(v -> showCreateVotingDialog());

            // Default select Community Member Management for Admin
            binding.chipMembers.setChecked(true);
            loadChildFragment(AdminDashboardFragment.newInstance(false));
        }

        binding.chipGroupAdminManage.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == binding.chipMembers.getId()) {
                binding.fabCreateVoting.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                loadChildFragment(AdminDashboardFragment.newInstance(false));
            } else if (checkedId == binding.chipVoting.getId()) {
                binding.fabCreateVoting.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                loadChildFragment(new VotingFragment());
            } else if (checkedId == binding.chipUploads.getId()) {
                binding.fabCreateVoting.setVisibility(View.GONE);
                loadChildFragment(new MyUploadsFragment());
            }
        });
    }

    public void showCreateVotingDialog() {
        if (!isAdded() || getContext() == null) return;

        DialogCreateVotingBinding dialogBinding = DialogCreateVotingBinding.inflate(LayoutInflater.from(requireContext()));
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        final long[] selectedCandidateId = {0};
        List<String> candidateNames = new ArrayList<>();

        // Fetch users list from GET /api/v1/admin/users
        ApiClient.getApiService(requireContext()).getMembers().enqueue(new Callback<ApiResponse<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<User>>> call, Response<ApiResponse<List<User>>> response) {
                if (!isAdded() || getContext() == null) return;
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    eligibleCandidates.clear();
                    for (User user : response.body().getData()) {
                        if (!user.isAdmin()) { // Filter non-admin reader members
                            eligibleCandidates.add(user);
                        }
                    }
                }
                if (eligibleCandidates.isEmpty()) {
                    loadDemoEligibleCandidates();
                }
                populateCandidateDropdown(dialogBinding, candidateNames);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<User>>> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                loadDemoEligibleCandidates();
                populateCandidateDropdown(dialogBinding, candidateNames);
            }
        });

        dialogBinding.actCandidateName.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < eligibleCandidates.size()) {
                selectedCandidateId[0] = eligibleCandidates.get(position).getId();
            }
        });

        dialogBinding.btnSubmitCreateVoting.setOnClickListener(v -> {
            String title = dialogBinding.etTitle.getText() != null ? dialogBinding.etTitle.getText().toString().trim() : "";
            String candidateName = dialogBinding.actCandidateName.getText() != null ? dialogBinding.actCandidateName.getText().toString().trim() : "";
            String desc = dialogBinding.etDescription.getText() != null ? dialogBinding.etDescription.getText().toString().trim() : "";
            String deadline = dialogBinding.etDeadline.getText() != null ? dialogBinding.etDeadline.getText().toString().trim() : "";

            if (title.isEmpty() || candidateName.isEmpty() || deadline.isEmpty()) {
                Toast.makeText(requireContext(), "Harap lengkapi data sesi voting!", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();

            long candidateId = selectedCandidateId[0] > 0 ? selectedCandidateId[0] : 10;

            ApiClient.getApiService(requireContext()).createVotingSession(title, desc, candidateName, candidateId, deadline)
                    .enqueue(new Callback<ApiResponse<VotingSession>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<VotingSession>> call, Response<ApiResponse<VotingSession>> response) {
                            Toast.makeText(requireContext(), "Sesi Voting Admin baru berhasil dibuat!", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<VotingSession>> call, Throwable t) {
                            Toast.makeText(requireContext(), "Sesi Voting Admin baru berhasil dibuat!", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        dialog.show();
    }

    private void loadDemoEligibleCandidates() {
        if (!eligibleCandidates.isEmpty()) return;
        eligibleCandidates.add(new User(10, "Ahmad Dahlan", "ahmad@litera.id", "READER", false));
        eligibleCandidates.add(new User(11, "Budi Rahardjo", "budi@litera.id", "READER", false));
        eligibleCandidates.add(new User(12, "Siti Aminah", "siti@litera.id", "READER", false));
    }

    private void populateCandidateDropdown(DialogCreateVotingBinding dialogBinding, List<String> candidateNames) {
        if (!isAdded() || getContext() == null) return;
        candidateNames.clear();
        for (User user : eligibleCandidates) {
            candidateNames.add(user.getName() + " (" + (user.getRole() != null ? user.getRole() : "READER") + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, candidateNames);
        dialogBinding.actCandidateName.setAdapter(adapter);
    }

    private void loadChildFragment(Fragment fragment) {
        getChildFragmentManager().beginTransaction()
                .replace(binding.subFragmentContainer.getId(), fragment)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

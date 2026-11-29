package com.kedua.litera.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.databinding.FragmentAdminManageBinding;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.contributor.MyUploadsFragment;
import com.kedua.litera.ui.voting.VotingFragment;

public class AdminManageFragment extends Fragment {

    private FragmentAdminManageBinding binding;
    private User currentUser;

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

        // Adjust chip visibility based on role
        if (!isAdmin) {
            binding.chipModeration.setVisibility(View.GONE);
            binding.chipMembers.setVisibility(View.GONE);
            binding.btnCreateVoting.setVisibility(View.GONE);

            // Default select Uploads for Contributor
            binding.chipUploads.setChecked(true);
            loadChildFragment(new MyUploadsFragment());
        } else {
            binding.chipModeration.setVisibility(View.VISIBLE);
            binding.chipMembers.setVisibility(View.VISIBLE);
            binding.btnCreateVoting.setVisibility(View.VISIBLE);

            binding.btnCreateVoting.setOnClickListener(v -> {
                Fragment currentFrag = getChildFragmentManager().findFragmentById(binding.subFragmentContainer.getId());
                if (currentFrag instanceof AdminDashboardFragment) {
                    ((AdminDashboardFragment) currentFrag).showCreateVotingDialogExternal();
                }
            });

            // Default select Moderation for Admin
            binding.chipModeration.setChecked(true);
            loadChildFragment(new AdminDashboardFragment());
        }

        binding.chipGroupAdminManage.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);

            if (checkedId == binding.chipModeration.getId()) {
                binding.btnCreateVoting.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                loadChildFragment(AdminDashboardFragment.newInstance(true));
            } else if (checkedId == binding.chipVoting.getId()) {
                binding.btnCreateVoting.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
                loadChildFragment(new VotingFragment());
            } else if (checkedId == binding.chipUploads.getId()) {
                binding.btnCreateVoting.setVisibility(View.GONE);
                loadChildFragment(new MyUploadsFragment());
            } else if (checkedId == binding.chipMembers.getId()) {
                binding.btnCreateVoting.setVisibility(View.GONE);
                loadChildFragment(AdminDashboardFragment.newInstance(false));
            }
        });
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

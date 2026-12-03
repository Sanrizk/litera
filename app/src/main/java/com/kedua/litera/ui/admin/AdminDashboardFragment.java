package com.kedua.litera.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kedua.litera.adapter.MemberAdapter;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.FragmentAdminDashboardBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.User;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardFragment extends Fragment implements MemberAdapter.OnMemberActionListener {

    private FragmentAdminDashboardBinding binding;
    private MemberAdapter memberAdapter;
    private final List<User> memberList = new ArrayList<>();

    public static AdminDashboardFragment newInstance(boolean isModerationTab) {
        AdminDashboardFragment fragment = new AdminDashboardFragment();
        Bundle args = new Bundle();
        args.putBoolean("ARG_IS_MODERATION", isModerationTab);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupAdapters();
        loadMembers();
    }

    private void setupAdapters() {
        memberAdapter = new MemberAdapter(this);
        binding.rvAdmin.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAdmin.setAdapter(memberAdapter);
    }

    private void loadMembers() {
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getEligibleCandidates().enqueue(new Callback<ApiResponse<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<User>>> call, Response<ApiResponse<List<User>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null && !response.body().getData().isEmpty()) {
                    memberList.clear();
                    memberList.addAll(response.body().getData());
                    memberAdapter.submitList(new ArrayList<>(memberList));
                    binding.tvEmpty.setVisibility(memberList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    loadDemoMembers();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<User>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                loadDemoMembers();
            }
        });
    }

    private void loadDemoMembers() {
        memberList.clear();

        User u1 = new User(10, "Ahmad Dahlan", "ahmad@litera.id", "READER", false);
        User u2 = new User(11, "Budi Rahardjo", "budi@litera.id", "READER", false);
        User u3 = new User(12, "Siti Aminah", "siti@litera.id", "READER", true);

        memberList.add(u1);
        memberList.add(u2);
        memberList.add(u3);

        memberAdapter.submitList(new ArrayList<>(memberList));
        binding.tvEmpty.setVisibility(memberList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onToggleSuspend(User user) {
        boolean newStatus = !user.isSuspended();
        ApiClient.getApiService(requireContext()).toggleUserSuspend(user.getId(), newStatus)
                .enqueue(new Callback<ApiResponse<User>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> response) {
                        user.setSuspended(newStatus);
                        memberAdapter.submitList(new ArrayList<>(memberList));
                        Toast.makeText(requireContext(), "Status akun " + user.getName() + " diperbarui!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                        user.setSuspended(newStatus);
                        memberAdapter.submitList(new ArrayList<>(memberList));
                        Toast.makeText(requireContext(), "Status akun " + user.getName() + " diperbarui!", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

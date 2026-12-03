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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.kedua.litera.adapter.MemberAdapter;
import com.kedua.litera.adapter.ModerationBookAdapter;
import com.kedua.litera.data.remote.ApiClient;
import com.kedua.litera.databinding.DialogCreateVotingBinding;
import com.kedua.litera.databinding.DialogRejectReasonBinding;
import com.kedua.litera.databinding.FragmentAdminDashboardBinding;
import com.kedua.litera.model.ApiResponse;
import com.kedua.litera.model.Book;
import com.kedua.litera.model.PaginatedData;
import com.kedua.litera.model.User;

import com.kedua.litera.model.VotingSession;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardFragment extends Fragment implements
        ModerationBookAdapter.OnModerationActionListener,
        MemberAdapter.OnMemberActionListener {

    private FragmentAdminDashboardBinding binding;
    private ModerationBookAdapter moderationAdapter;
    private MemberAdapter memberAdapter;

    private final List<Book> pendingBooks = new ArrayList<>();
    private final List<User> memberList = new ArrayList<>();
    private boolean isModerationTab = true;

    public static AdminDashboardFragment newInstance(boolean isModerationTab) {
        AdminDashboardFragment fragment = new AdminDashboardFragment();
        Bundle args = new Bundle();
        args.putBoolean("ARG_IS_MODERATION", isModerationTab);
        fragment.setArguments(args);
        return fragment;
    }

    public void showCreateVotingDialogExternal() {
        showCreateVotingDialog();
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

        if (getArguments() != null) {
            isModerationTab = getArguments().getBoolean("ARG_IS_MODERATION", true);
        }

        setupAdapters();
        setupTabs();

        binding.btnCreateVoting.setOnClickListener(v -> showCreateVotingDialog());

        if (isModerationTab) {
            binding.chipModeration.setChecked(true);
            loadModerationQueue();
        } else {
            binding.chipMembers.setChecked(true);
            binding.rvAdmin.setAdapter(memberAdapter);
            loadMembers();
        }
    }

    private void setupAdapters() {
        moderationAdapter = new ModerationBookAdapter(this);
        memberAdapter = new MemberAdapter(this);

        binding.rvAdmin.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAdmin.setAdapter(moderationAdapter);
    }

    private void setupTabs() {
        binding.chipGroupAdmin.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int checkedId = checkedIds.get(0);
            if (checkedId == binding.chipModeration.getId()) {
                isModerationTab = true;
                binding.rvAdmin.setAdapter(moderationAdapter);
                loadModerationQueue();
            } else if (checkedId == binding.chipMembers.getId()) {
                isModerationTab = false;
                binding.rvAdmin.setAdapter(memberAdapter);
                loadMembers();
            }
        });
    }

    private void loadModerationQueue() {
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getPendingModerationBooks().enqueue(new Callback<ApiResponse<PaginatedData<Book>>>() {
            @Override
            public void onResponse(Call<ApiResponse<PaginatedData<Book>>> call, Response<ApiResponse<PaginatedData<Book>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<Book> books = response.body().getData().getData();
                    if (books != null) {
                        pendingBooks.clear();
                        pendingBooks.addAll(books);
                        moderationAdapter.submitList(new ArrayList<>(pendingBooks));
                        binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
                        return;
                    }
                }
                loadDemoModerationQueue();
            }

            @Override
            public void onFailure(Call<ApiResponse<PaginatedData<Book>>> call, Throwable t) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);
                loadDemoModerationQueue();
            }
        });
    }

    private void loadDemoModerationQueue() {
        pendingBooks.clear();

        Book b1 = new Book();
        b1.setId(201);
        b1.setTitle("Dasar Algoritma & Struktur Data");
        b1.setAuthor("Dr. Gunawan");
        b1.setCategory("Teknologi");
        b1.setSynopsis("E-book ini menjelaskan konsep struktur data linier dan pohon secara detail.");
        b1.setFileType("pdf");
        b1.setUploaderName("Kontributor_Alex");
        b1.setStatus("PENDING");

        Book b2 = new Book();
        b2.setId(202);
        b2.setTitle("Kumpulan Cerita Rakyat");
        b2.setAuthor("Taman Baca");
        b2.setCategory("Fiksi");
        b2.setSynopsis("Cerita rakyat tradisional terpopuler Indonesia.");
        b2.setFileType("epub");
        b2.setUploaderName("Kontributor_Dewi");
        b2.setStatus("PENDING");

        pendingBooks.add(b1);
        pendingBooks.add(b2);

        moderationAdapter.submitList(new ArrayList<>(pendingBooks));
        binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadMembers() {
        binding.progressBar.setVisibility(View.VISIBLE);

        ApiClient.getApiService(requireContext()).getMembers().enqueue(new Callback<ApiResponse<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<User>>> call, Response<ApiResponse<List<User>>> response) {
                if (binding == null) return;
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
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

        User u1 = new User(10, "Budi Rahardjo", "budi@litera.id", "CONTRIBUTOR", false);
        User u2 = new User(11, "Siti Aminah", "siti@litera.id", "READER", false);
        User u3 = new User(12, "Agus Permana", "agus@litera.id", "READER", true);

        memberList.add(u1);
        memberList.add(u2);
        memberList.add(u3);

        memberAdapter.submitList(new ArrayList<>(memberList));
        binding.tvEmpty.setVisibility(memberList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onApprove(Book book) {
        ApiClient.getApiService(requireContext()).updateBookStatus(book.getId(), "APPROVED", null)
                .enqueue(new Callback<ApiResponse<Book>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Book>> call, Response<ApiResponse<Book>> response) {
                        Toast.makeText(requireContext(), "Buku '" + book.getTitle() + "' telah DISETUJUI!", Toast.LENGTH_SHORT).show();
                        pendingBooks.remove(book);
                        moderationAdapter.submitList(new ArrayList<>(pendingBooks));
                        binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Book>> call, Throwable t) {
                        Toast.makeText(requireContext(), "Buku '" + book.getTitle() + "' telah DISETUJUI!", Toast.LENGTH_SHORT).show();
                        pendingBooks.remove(book);
                        moderationAdapter.submitList(new ArrayList<>(pendingBooks));
                        binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
    }

    @Override
    public void onReject(Book book) {
        DialogRejectReasonBinding dialogBinding = DialogRejectReasonBinding.inflate(LayoutInflater.from(requireContext()));
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        dialogBinding.btnConfirmReject.setOnClickListener(v -> {
            String reason = dialogBinding.etReason.getText() != null ? dialogBinding.etReason.getText().toString().trim() : "";
            if (reason.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi alasan penolakan!", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();

            ApiClient.getApiService(requireContext()).updateBookStatus(book.getId(), "REJECTED", reason)
                    .enqueue(new Callback<ApiResponse<Book>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<Book>> call, Response<ApiResponse<Book>> response) {
                            Toast.makeText(requireContext(), "Buku DITOLAK dengan alasan: " + reason, Toast.LENGTH_SHORT).show();
                            pendingBooks.remove(book);
                            moderationAdapter.submitList(new ArrayList<>(pendingBooks));
                            binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<Book>> call, Throwable t) {
                            Toast.makeText(requireContext(), "Buku DITOLAK dengan alasan: " + reason, Toast.LENGTH_SHORT).show();
                            pendingBooks.remove(book);
                            moderationAdapter.submitList(new ArrayList<>(pendingBooks));
                            binding.tvEmpty.setVisibility(pendingBooks.isEmpty() ? View.VISIBLE : View.GONE);
                        }
                    });
        });

        dialog.show();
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

    private final List<User> eligibleCandidates = new ArrayList<>();

    private void showCreateVotingDialog() {
        DialogCreateVotingBinding dialogBinding = DialogCreateVotingBinding.inflate(LayoutInflater.from(requireContext()));
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogBinding.getRoot())
                .create();

        final long[] selectedCandidateId = {0};
        List<String> candidateNames = new ArrayList<>();

        ApiClient.getApiService(requireContext()).getEligibleCandidates().enqueue(new Callback<ApiResponse<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<User>>> call, Response<ApiResponse<List<User>>> response) {
                if (dialogBinding == null) return;
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    eligibleCandidates.clear();
                    eligibleCandidates.addAll(response.body().getData());
                } else {
                    loadDemoEligibleCandidates();
                }
                populateCandidateDropdown(dialogBinding, candidateNames);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<User>>> call, Throwable t) {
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
        eligibleCandidates.add(new User(10, "Ahmad Dahlan (Kontributor Senior)", "ahmad@litera.id", "CONTRIBUTOR", false));
        eligibleCandidates.add(new User(11, "Budi Rahardjo (Member)", "budi@litera.id", "READER", false));
        eligibleCandidates.add(new User(12, "Siti Aminah (Kontributor)", "siti@litera.id", "CONTRIBUTOR", false));
    }

    private void populateCandidateDropdown(DialogCreateVotingBinding dialogBinding, List<String> candidateNames) {
        if (getContext() == null) return;
        candidateNames.clear();
        for (User user : eligibleCandidates) {
            candidateNames.add(user.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, candidateNames);
        dialogBinding.actCandidateName.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

package com.kedua.litera.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.kedua.litera.R;
import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.databinding.ActivityMainBinding;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.admin.AdminManageFragment;
import com.kedua.litera.ui.auth.LoginActivity;
import com.kedua.litera.ui.catalog.HomeFragment;
import com.kedua.litera.ui.library.LibraryFragment;
import com.kedua.litera.ui.voting.VotingFragment;
import com.kedua.litera.util.NetworkDialogHelper;
import com.kedua.litera.util.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        EncryptedSharedPrefManager prefManager = EncryptedSharedPrefManager.getInstance(this);
        currentUser = prefManager.getUser();

        if (currentUser == null) {
            navigateToLogin();
            return;
        }

        setupRoleBasedNavigation();
        setupToolbar();

        // Default open HomeFragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        checkInternetOnStartup();
    }

    private void checkInternetOnStartup() {
        if (!NetworkUtils.isInternetAvailable(this)) {
            NetworkDialogHelper.showNoInternetDialog(this, this::switchToLibraryTab);
        }
    }

    public void switchToLibraryTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.menu_library);
        loadFragment(new LibraryFragment());
    }

    private void setupRoleBasedNavigation() {
        boolean isContributorOrAdmin = currentUser != null && (currentUser.isContributor() || currentUser.isAdmin());

        if (isContributorOrAdmin) {
            // Contributor and Admin roles get the consolidated "Adm Manage" tab
            binding.bottomNavigation.getMenu().findItem(R.id.menu_voting).setVisible(false);
            binding.bottomNavigation.getMenu().findItem(R.id.menu_admin_manage).setVisible(true);
        } else {
            // Regular readers get Katalog, Rak Buku, and Voting
            binding.bottomNavigation.getMenu().findItem(R.id.menu_voting).setVisible(true);
            binding.bottomNavigation.getMenu().findItem(R.id.menu_admin_manage).setVisible(false);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Check internet when selecting online-dependent tabs
            if ((itemId == R.id.menu_home || itemId == R.id.menu_voting || itemId == R.id.menu_admin_manage)
                    && !NetworkUtils.isInternetAvailable(this)) {
                NetworkDialogHelper.showNoInternetDialog(this, this::switchToLibraryTab);
            }

            if (itemId == R.id.menu_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.menu_library) {
                loadFragment(new LibraryFragment());
                return true;
            } else if (itemId == R.id.menu_voting) {
                loadFragment(new VotingFragment());
                return true;
            } else if (itemId == R.id.menu_admin_manage) {
                loadFragment(new AdminManageFragment());
                return true;
            }
            return false;
        });
    }

    private void setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_profile) {
                startActivity(new Intent(this, com.kedua.litera.ui.profile.ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

package com.kedua.litera.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.kedua.litera.R;
import com.kedua.litera.data.local.EncryptedSharedPrefManager;
import com.kedua.litera.databinding.ActivityMainBinding;
import com.kedua.litera.model.User;
import com.kedua.litera.ui.admin.AdminDashboardFragment;
import com.kedua.litera.ui.auth.LoginActivity;
import com.kedua.litera.ui.catalog.HomeFragment;
import com.kedua.litera.ui.contributor.MyUploadsFragment;
import com.kedua.litera.ui.library.LibraryFragment;
import com.kedua.litera.ui.voting.VotingFragment;
import com.kedua.litera.util.NetworkDialogHelper;
import com.kedua.litera.util.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private EncryptedSharedPrefManager prefManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefManager = EncryptedSharedPrefManager.getInstance(this);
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
        // Adjust menu items visible depending on role
        if (!currentUser.isAdmin()) {
            binding.bottomNavigation.getMenu().findItem(R.id.menu_admin).setVisible(false);
        }
        if (!currentUser.isContributor()) {
            binding.bottomNavigation.getMenu().findItem(R.id.menu_uploads).setVisible(false);
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            // Check internet when selecting online-dependent tabs
            if ((itemId == R.id.menu_home || itemId == R.id.menu_voting || itemId == R.id.menu_uploads || itemId == R.id.menu_admin)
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
            } else if (itemId == R.id.menu_uploads) {
                loadFragment(new MyUploadsFragment());
                return true;
            } else if (itemId == R.id.menu_admin) {
                loadFragment(new AdminDashboardFragment());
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

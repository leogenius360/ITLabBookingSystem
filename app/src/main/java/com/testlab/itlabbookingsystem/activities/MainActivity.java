package com.testlab.itlabbookingsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.fragments.LabListFragment;
import com.testlab.itlabbookingsystem.fragments.ProfileFragment;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;

import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private AuthViewModel authViewModel;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupToolbar();
        setupNavigation();
        setupViewModel();

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new LabListFragment());
            navigationView.setCheckedItem(R.id.nav_labs);
        }
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    private void setupNavigation() {
        navigationView.setNavigationItemSelectedListener(this);
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getCurrentUser().observe(this, user -> {
            currentUser = user;
            if (user == null) {
                // User not logged in, redirect to login
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                updateNavigationMenu(user);
                updateNavigationHeader(user);
            }
        });
    }

    private void updateNavigationMenu(User user) {
        // Show/hide admin menu items based on user role
        if (user.isAdmin()) {
            navigationView.getMenu().findItem(R.id.nav_admin_items).setVisible(true);
            // Make individual admin menu items visible
            navigationView.getMenu().findItem(R.id.nav_admin_dashboard).setVisible(true);
            navigationView.getMenu().findItem(R.id.nav_manage_bookings).setVisible(true);
            navigationView.getMenu().findItem(R.id.nav_manage_labs).setVisible(true);
            navigationView.getMenu().findItem(R.id.nav_manage_users).setVisible(true);
        } else {
            navigationView.getMenu().findItem(R.id.nav_admin_items).setVisible(false);
        }
    }

    private void updateNavigationHeader(User user) {
        // Update navigation header with user information
        android.view.View headerView = navigationView.getHeaderView(0);

        TextView userName = headerView.findViewById(R.id.tv_user_name);
        TextView userEmail = headerView.findViewById(R.id.tv_user_email);
        TextView userRole = headerView.findViewById(R.id.tv_user_role);
        CircleImageView profilePicture = headerView.findViewById(R.id.iv_profile_picture);

        if (userName != null) userName.setText(user.getName());
        if (userEmail != null) userEmail.setText(user.getEmail());
        if (userRole != null) {
            userRole.setText(user.isAdmin() ? "ADMIN" : "STUDENT");
        }

        // You can add profile picture loading logic here if needed
        // For now, using default avatar
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        Fragment selectedFragment = null;
        Intent intent = null;

        // Main navigation items
        if (itemId == R.id.nav_labs) {
            selectedFragment = new LabListFragment();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("IT Lab Booking");
            }
        } else if (itemId == R.id.nav_bookings) {
            // Navigate to user's personal bookings
            intent = new Intent(this, UserBookingsActivity.class);
        } else if (itemId == R.id.nav_profile) {
            selectedFragment = new ProfileFragment();
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Profile");
            }
        }
        // Admin navigation items
        else if (itemId == R.id.nav_admin_dashboard) {
            Toast.makeText(this, "Admin Dashboard coming soon!", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_manage_bookings) {
            intent = new Intent(this, AdminManageBookingsActivity.class);
        } else if (itemId == R.id.nav_manage_labs) {
//            Toast.makeText(this, "Lab Management coming soon!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LabManagementActivity.class));
        } else if (itemId == R.id.nav_manage_users) {
            Toast.makeText(this, "User Management coming soon!", Toast.LENGTH_SHORT).show();
        }
        // Other navigation items
        else if (itemId == R.id.nav_settings) {
            Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_logout) {
            logout();
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        // Handle fragment loading or activity starting
        if (selectedFragment != null) {
            loadFragment(selectedFragment);
        } else if (intent != null) {
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        authViewModel.signOut();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update the checked item when returning from activities
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (currentFragment instanceof LabListFragment) {
            navigationView.setCheckedItem(R.id.nav_labs);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("IT Lab Booking");
            }
        } else if (currentFragment instanceof ProfileFragment) {
            navigationView.setCheckedItem(R.id.nav_profile);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Profile");
            }
        }
    }
}
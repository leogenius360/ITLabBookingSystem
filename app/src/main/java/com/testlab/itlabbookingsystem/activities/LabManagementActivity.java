package com.testlab.itlabbookingsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.adapters.LabManageAdapter;
import com.testlab.itlabbookingsystem.models.Lab;
import com.testlab.itlabbookingsystem.viewmodels.LabViewModel;

public class LabManagementActivity extends AppCompatActivity
        implements LabManageAdapter.OnLabActionListener {

    private static final int REQUEST_ADD_LAB = 1001;
    private static final int REQUEST_EDIT_LAB = 1002;

    private LabViewModel labViewModel;
    private LabManageAdapter adapter;
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabAddLab;
    private View emptyView, loadingView;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_management);

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupToolbar();
        setupListeners();
        loadData();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lab Management");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recycler_view_labs);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
        fabAddLab = findViewById(R.id.fab_add_lab);
        emptyView = findViewById(R.id.empty_view);
        loadingView = findViewById(R.id.loading_view);
    }

    private void setupRecyclerView() {
        adapter = new LabManageAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
    }

    private void setupViewModel() {
        labViewModel = new ViewModelProvider(this).get(LabViewModel.class);

        // Observe all labs (active + inactive)
        labViewModel.getAllLabs().observe(this, labs -> {
            hideLoading();
            if (labs != null && !labs.isEmpty()) {
                adapter.submitList(labs);
                showRecyclerView();
            } else {
                showEmptyView();
            }
        });

        // Observe loading state
        labViewModel.getIsLoading().observe(this, isLoading -> {
            swipeRefreshLayout.setRefreshing(isLoading);
            if (isLoading) {
                showLoading();
            } else {
                hideLoading();
            }
        });

        // Observe errors
        labViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Snackbar.make(recyclerView, "Error: " + error, Snackbar.LENGTH_LONG)
                        .setAction("Retry", v -> loadData())
                        .show();
                labViewModel.clearErrorMessage();
            }
        });

        // Observe operation success
        labViewModel.getOperationSuccess().observe(this, success -> {
            if (success != null && success) {
                // Operation completed successfully
                labViewModel.resetOperationSuccess();
            }
        });
    }

    private void setupListeners() {
        fabAddLab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditLabActivity.class);
            startActivityForResult(intent, REQUEST_ADD_LAB);
        });

        swipeRefreshLayout.setOnRefreshListener(this::loadData);
    }

    private void loadData() {
        labViewModel.loadAllLabs();
    }

    private void showLoading() {
        if (adapter.getItemCount() == 0) {
            loadingView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.GONE);
        }
    }

    private void hideLoading() {
        loadingView.setVisibility(View.GONE);
    }

    private void showRecyclerView() {
        recyclerView.setVisibility(View.VISIBLE);
        emptyView.setVisibility(View.GONE);
        loadingView.setVisibility(View.GONE);
    }

    private void showEmptyView() {
        emptyView.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        loadingView.setVisibility(View.GONE);
    }

    // LabManageAdapter.OnLabActionListener implementations
    @Override
    public void onEditLab(Lab lab) {
        Intent intent = new Intent(this, AddEditLabActivity.class);
        intent.putExtra("lab_id", lab.getId());
        startActivityForResult(intent, REQUEST_EDIT_LAB);
    }

    @Override
    public void onDeleteLab(Lab lab) {
        String title = lab.isActive() ? "Delete Lab" : "Permanently Remove Lab";
        String message = lab.isActive() ?
                "This will deactivate the lab. It can be reactivated later." :
                "This will permanently remove the lab. This action cannot be undone.";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(lab.isActive() ? "Delete" : "Remove", (dialog, which) -> {
                    if (lab.isActive()) {
                        labViewModel.deleteLab(lab.getId()); // Soft delete
                    } else {
                        labViewModel.hardDeleteLab(lab.getId()); // Hard delete
                    }
                    showDeleteSuccessMessage(lab);
                })
                .setNegativeButton("Cancel", null)
                .setIcon(R.drawable.ic_warning)
                .show();
    }

    @Override
    public void onToggleLabStatus(Lab lab) {
        String action = lab.isActive() ? "deactivate" : "activate";
        String message = String.format("Are you sure you want to %s this lab?", action);

        new AlertDialog.Builder(this)
                .setTitle("Toggle Lab Status")
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    Lab updatedLab = lab;
                    updatedLab.setActive(!lab.isActive());
                    labViewModel.updateLab(updatedLab);
                    showStatusChangeMessage(updatedLab);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onViewLabDetails(Lab lab) {
        // Create and show lab details dialog or navigate to details activity
        showLabDetailsDialog(lab);
    }

    private void showLabDetailsDialog(Lab lab) {
        StringBuilder details = new StringBuilder();
        details.append("Name: ").append(lab.getName()).append("\n\n");
        details.append("Description: ").append(lab.getDescription() != null ? lab.getDescription() : "No description").append("\n\n");
        details.append("Capacity: ").append(lab.getCapacity()).append("\n");
        details.append("Available Slots: ").append(lab.getAvailableSlots()).append("\n");
        details.append("Status: ").append(lab.isActive() ? "Active" : "Inactive").append("\n\n");

        if (lab.hasResources()) {
            details.append("Resources:\n");
            for (String resource : lab.getResources()) {
                details.append("• ").append(resource).append("\n");
            }
            details.append("\n");
        }

        if (lab.hasRules()) {
            details.append("Rules:\n");
            for (String rule : lab.getRules()) {
                details.append("• ").append(rule).append("\n");
            }
            details.append("\n");
        }

        if (lab.getAvailability() != null && !lab.getAvailability().isEmpty()) {
            details.append("Availability:\n");
            for (String day : new String[]{"monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"}) {
                Lab.DaySchedule schedule = lab.getAvailability().get(day);
                if (schedule != null && schedule.isAvailable()) {
                    details.append("• ").append(day.substring(0, 1).toUpperCase()).append(day.substring(1))
                            .append(": ").append(schedule.getStartTime()).append(" - ").append(schedule.getEndTime()).append("\n");
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(lab.getName())
                .setMessage(details.toString())
                .setPositiveButton("Edit", (dialog, which) -> onEditLab(lab))
                .setNegativeButton("Close", null)
                .show();
    }

    private void showDeleteSuccessMessage(Lab lab) {
        String message = lab.isActive() ?
                "Lab has been deactivated successfully" :
                "Lab has been permanently removed";
        Snackbar.make(recyclerView, message, Snackbar.LENGTH_SHORT).show();
    }

    private void showStatusChangeMessage(Lab lab) {
        String message = lab.isActive() ?
                "Lab has been activated" :
                "Lab has been deactivated";
        Snackbar.make(recyclerView, message, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_lab_management, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_refresh) {
            loadData();
            return true;
        } else if (id == R.id.action_filter_active) {
            // Filter to show only active labs
            filterLabs(true);
            return true;
        } else if (id == R.id.action_filter_inactive) {
            // Filter to show only inactive labs
            filterLabs(false);
            return true;
        } else if (id == R.id.action_show_all) {
            // Show all labs
            loadData();
            return true;
        } else if (id == R.id.action_sort_name) {
            // Sort by name
            sortLabs("name");
            return true;
        } else if (id == R.id.action_sort_capacity) {
            // Sort by capacity
            sortLabs("capacity");
            return true;
        } else if (id == R.id.action_sort_created) {
            // Sort by creation date
            sortLabs("created");
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void filterLabs(boolean showActiveOnly) {
        labViewModel.getAllLabs().observe(this, allLabs -> {
            if (allLabs != null) {
                java.util.List<Lab> filteredLabs = new java.util.ArrayList<>();
                for (Lab lab : allLabs) {
                    if (showActiveOnly && lab.isActive()) {
                        filteredLabs.add(lab);
                    } else if (!showActiveOnly && !lab.isActive()) {
                        filteredLabs.add(lab);
                    }
                }
                adapter.submitList(filteredLabs);

                if (filteredLabs.isEmpty()) {
                    showEmptyView();
                } else {
                    showRecyclerView();
                }
            }
        });
    }

    private void sortLabs(String sortBy) {
        labViewModel.getAllLabs().observe(this, allLabs -> {
            if (allLabs != null) {
                java.util.List<Lab> sortedLabs = new java.util.ArrayList<>(allLabs);

                switch (sortBy) {
                    case "name":
                        java.util.Collections.sort(sortedLabs, (a, b) ->
                                a.getName().compareToIgnoreCase(b.getName()));
                        break;
                    case "capacity":
                        java.util.Collections.sort(sortedLabs, (a, b) ->
                                Integer.compare(b.getCapacity(), a.getCapacity()));
                        break;
                    case "created":
                        java.util.Collections.sort(sortedLabs, (a, b) ->
                                Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                        break;
                }

                adapter.submitList(sortedLabs);
                Toast.makeText(this, "Sorted by " + sortBy, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_ADD_LAB) {
                Snackbar.make(recyclerView, "Lab created successfully",
                        Snackbar.LENGTH_SHORT).show();
            } else if (requestCode == REQUEST_EDIT_LAB) {
                Snackbar.make(recyclerView, "Lab updated successfully",
                        Snackbar.LENGTH_SHORT).show();
            }
            // Refresh data to show changes
            loadData();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to this activity
        loadData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clear any observers to prevent memory leaks
        if (labViewModel != null) {
            labViewModel.clearErrorMessage();
            labViewModel.clearSelectedLab();
        }
    }
}
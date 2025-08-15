package com.testlab.itlabbookingsystem.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.activities.BookingActivity;
import com.testlab.itlabbookingsystem.adapters.LabAdapter;
import com.testlab.itlabbookingsystem.models.Lab;
import com.testlab.itlabbookingsystem.viewmodels.LabViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class LabListFragment extends Fragment implements LabAdapter.OnLabClickListener {

    private RecyclerView labsRecyclerView;
    private LabAdapter labAdapter;
    private TextInputEditText searchInput;
    private ProgressBar progressBar;
    private LinearLayout emptyView;
    private SwipeRefreshLayout swipeRefresh;
    private ChipGroup filterChipGroup;

    private LabViewModel labViewModel;

    // Filter states
    private String currentSearchQuery = "";
    private int minCapacityFilter = 0;
    private boolean showAvailableOnly = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lab_list, container, false);
        initViews(view);
        setupRecyclerView();
        setupViewModel();
        setupSearch();
        setupSwipeRefresh();
        setupFilters();
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        labViewModel.loadLabs();
    }
    private void initViews(View view) {
        labsRecyclerView = view.findViewById(R.id.labs_recycler_view);
//        searchInput = view.findViewById(R.id.search_input);
        searchInput = null;
        progressBar = view.findViewById(R.id.progress_bar);
        emptyView = view.findViewById(R.id.empty_view);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        filterChipGroup = view.findViewById(R.id.filter_chip_group);

        // Set up toolbar if available
        if (getActivity() != null && ((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
            ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("IT Labs");
        }
    }

    private void setupRecyclerView() {
        labAdapter = new LabAdapter(getContext(), this);
        labsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        labsRecyclerView.setAdapter(labAdapter);
    }

    private void setupViewModel() {
        labViewModel = new ViewModelProvider(this).get(LabViewModel.class);

        // Observe labs data
        labViewModel.getLabs().observe(getViewLifecycleOwner(), this::updateUI);

        Log.i("LABS:", labViewModel.getLabs().getValue()!= null?labViewModel.getLabs().getValue().toString(): "");

        // Observe loading state
        labViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                if (swipeRefresh != null) {
                    swipeRefresh.setRefreshing(isLoading);
                }
            }
        });

        // Observe errors
        labViewModel.getErrorMessage().observe(getViewLifecycleOwner(), errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                showError(errorMessage);
                labViewModel.clearErrorMessage();
            }
        });

        // Observe operation success
        labViewModel.getOperationSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                // Handle successful operations if needed
                labViewModel.resetOperationSuccess();
            }
        });
    }

    private void setupSearch() {
        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentSearchQuery = s.toString();
                    performSearch();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void setupSwipeRefresh() {
        if (swipeRefresh != null) {
            swipeRefresh.setOnRefreshListener(() -> {
                refreshLabs();
            });

            // Set colors for refresh indicator
            swipeRefresh.setColorSchemeResources(
                    R.color.primary,
                    R.color.primary_variant,
                    R.color.secondary
            );
        }
    }

    private void setupFilters() {
        if (filterChipGroup == null) return;

        // Available only filter
        Chip availableChip = new Chip(getContext());
        availableChip.setText("Available Only");
        availableChip.setCheckable(true);
        availableChip.setOnCheckedChangeListener((chip, isChecked) -> {
            showAvailableOnly = isChecked;
            applyFilters();
        });
        filterChipGroup.addView(availableChip);

        // Capacity filters
        int[] capacities = {10, 20, 30, 50};
        for (int capacity : capacities) {
            Chip capacityChip = new Chip(getContext());
            capacityChip.setText(capacity + "+ seats");
            capacityChip.setCheckable(true);
            capacityChip.setOnCheckedChangeListener((chip, isChecked) -> {
                if (isChecked) {
                    minCapacityFilter = capacity;
                    // Uncheck other capacity chips
                    for (int i = 0; i < filterChipGroup.getChildCount(); i++) {
                        Chip otherChip = (Chip) filterChipGroup.getChildAt(i);
                        if (otherChip != chip && otherChip.getText().toString().contains("seats")) {
                            otherChip.setChecked(false);
                        }
                    }
                } else if (minCapacityFilter == capacity) {
                    minCapacityFilter = 0;
                }
                applyFilters();
            });
            filterChipGroup.addView(capacityChip);
        }
    }

    private void performSearch() {
        if (labAdapter != null) {
            labAdapter.filter(currentSearchQuery);
        }
    }

    private void applyFilters() {
        if (labAdapter != null) {
            labAdapter.applyFilters(showAvailableOnly, minCapacityFilter);
        }
    }

    private void updateUI(List<Lab> labs) {
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }

        if (swipeRefresh != null) {
            swipeRefresh.setRefreshing(false);
        }

        if (labs != null && !labs.isEmpty()) {
            labAdapter.setLabs(labs);
            labsRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);

            // Apply current filters
            applyFilters();
            if (!currentSearchQuery.isEmpty()) {
                performSearch();
            }
        } else {
            labsRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        }
        showAvailableOnly = false;
        minCapacityFilter = 0;
        applyFilters();
    }

    private void refreshLabs() {
        if (labViewModel != null) {
            labViewModel.refreshLabs();
            labViewModel.clearErrorMessage();
        }
    }

    private void showError(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }

        // Hide loading states
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        if (swipeRefresh != null) {
            swipeRefresh.setRefreshing(false);
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.lab_list_menu, menu);

        // Setup search view in menu
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        if (searchView != null) {
            searchView.setQueryHint("Search labs...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    currentSearchQuery = newText;
                    performSearch();
                    return true;
                }
            });
        }

        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.action_refresh) {
            refreshLabs();
            return true;
        } else if (itemId == R.id.action_filter) {
            // Show filter dialog or expand filter options
            toggleFilterVisibility();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void toggleFilterVisibility() {
        if (filterChipGroup != null) {
            filterChipGroup.setVisibility(
                    filterChipGroup.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE
            );
        }
    }

    @Override
    public void onLabClick(Lab lab) {
        showLabDetailsDialog(lab);
    }

    private void showLabDetailsDialog(Lab lab) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.RoundedDialog);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View dialogView = inflater.inflate(R.layout.dialog_lab_details, null);
        builder.setView(dialogView);

        // Initialize views
        ImageView labImage = dialogView.findViewById(R.id.dialog_lab_image);
        TextView labName = dialogView.findViewById(R.id.dialog_lab_name);
        TextView labStatus = dialogView.findViewById(R.id.dialog_lab_status);
        TextView labDescription = dialogView.findViewById(R.id.dialog_lab_description);
        TextView labCapacity = dialogView.findViewById(R.id.dialog_lab_capacity);
        TextView labAvailable = dialogView.findViewById(R.id.dialog_lab_available);
        TextView labLocation = dialogView.findViewById(R.id.dialog_lab_location);
        TextView labUpdated = dialogView.findViewById(R.id.dialog_lab_updated);
        TextView sectionResources = dialogView.findViewById(R.id.section_resources);
        TextView labResources = dialogView.findViewById(R.id.dialog_lab_resources);
        TextView sectionRules = dialogView.findViewById(R.id.section_rules);
        TextView labRules = dialogView.findViewById(R.id.dialog_lab_rules);
        TextView sectionAvailability = dialogView.findViewById(R.id.section_availability);
        LinearLayout availabilityLayout = dialogView.findViewById(R.id.dialog_lab_availability);
        Button closeButton = dialogView.findViewById(R.id.dialog_button_close);
        Button bookButton = dialogView.findViewById(R.id.dialog_button_book);

        // Set lab data
        RequestOptions options = new RequestOptions()
                .placeholder(R.drawable.ic_lab_placeholder)
                .error(R.drawable.ic_lab_placeholder)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop();

        if (lab.getImageUrl() != null && !lab.getImageUrl().isEmpty()) {
            Glide.with(requireContext())
                    .load(lab.getImageUrl())
                    .apply(options)
                    .into(labImage);
        } else {
            labImage.setImageResource(R.drawable.ic_lab_placeholder);
        }

        labName.setText(lab.getName());
        labDescription.setText(lab.getDescription() != null ?
                lab.getDescription() : "No description available");

        labCapacity.setText(String.valueOf(lab.getCapacity()));
        labAvailable.setText(String.format("%d/%d", lab.getAvailableSlots(), lab.getCapacity()));
        labLocation.setText("On Campus"); // Update if your model has location

        // Set status
        labStatus.setText(lab.isActive() ? "Active" : "Inactive");
        labStatus.setBackgroundResource(lab.isActive() ?
                R.drawable.bg_status_active : R.drawable.bg_status_inactive);

        // Set last updated
        if (lab.getUpdatedAt() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            labUpdated.setText(sdf.format(new Date(lab.getUpdatedAt())));
        } else {
            labUpdated.setText("N/A");
        }

        // Resources
        if (lab.getResources() != null && !lab.getResources().isEmpty()) {
            sectionResources.setVisibility(View.VISIBLE);
            labResources.setVisibility(View.VISIBLE);
            StringBuilder resources = new StringBuilder();
            for (String resource : lab.getResources()) {
                resources.append("• ").append(resource).append("\n");
            }
            labResources.setText(resources.toString().trim());
        }

        // Rules
        if (lab.getRules() != null && !lab.getRules().isEmpty()) {
            sectionRules.setVisibility(View.VISIBLE);
            labRules.setVisibility(View.VISIBLE);
            StringBuilder rules = new StringBuilder();
            for (String rule : lab.getRules()) {
                rules.append("• ").append(rule).append("\n");
            }
            labRules.setText(rules.toString().trim());
        }

        // Availability
        if (lab.getAvailability() != null && !lab.getAvailability().isEmpty()) {
            sectionAvailability.setVisibility(View.VISIBLE);
            availabilityLayout.setVisibility(View.VISIBLE);

            // Clear existing views
            availabilityLayout.removeAllViews();

            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
            for (String day : days) {
                Lab.DaySchedule schedule = lab.getAvailability().get(day.toLowerCase());
                if (schedule != null && schedule.isAvailable()) {
                    LinearLayout dayLayout = new LinearLayout(requireContext());
                    dayLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT));
                    dayLayout.setOrientation(LinearLayout.HORIZONTAL);

                    TextView dayText = new TextView(requireContext());
                    dayText.setLayoutParams(new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1));
                    dayText.setText(day);
//                    dayText.setTextAppearance(R.style.TextAppearance_MaterialComponents_Body1);

                    TextView timeText = new TextView(requireContext());
                    timeText.setLayoutParams(new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1));
                    timeText.setText(String.format("%s - %s",
                            schedule.getStartTime(),
                            schedule.getEndTime()));
//                    timeText.setTextAppearance(R.style.TextAppearance_MaterialComponents_Body1);
                    timeText.setGravity(Gravity.END);

                    dayLayout.addView(dayText);
                    dayLayout.addView(timeText);
                    availabilityLayout.addView(dayLayout);
                }
            }
        }

        // Create dialog
        AlertDialog dialog = builder.create();
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.WHITE));

        // Button click listeners
        closeButton.setOnClickListener(v -> dialog.dismiss());

        bookButton.setOnClickListener(v -> {
            onBookClick(lab);
            dialog.dismiss();
        });

        // Disable book button if lab is not available
        boolean isAvailable = lab.getAvailableSlots() > 0 && lab.isActive();
        bookButton.setEnabled(isAvailable);
        if (!isAvailable) {
            bookButton.setText("Not Available");
        }

        dialog.show();
        // ADD THIS SECTION TO SET FULL WIDTH
        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(window.getAttributes());
            layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
            layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
            window.setAttributes(layoutParams);
        }
    }

    @Override
    public void onBookClick(Lab lab) {
        // Handle book button click
        if (lab != null && getContext() != null) {
            if (lab.getAvailableSlots() > 0) {
                // Navigate to booking activity
                 Intent intent = new Intent(getContext(), BookingActivity.class);
                 intent.putExtra("selected_lab", (Parcelable) lab);
                 startActivity(intent);
            } else {
                Toast.makeText(getContext(), "This lab is fully booked", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up resources
        if (labAdapter != null) {
            labAdapter.cleanup();
        }
    }
}
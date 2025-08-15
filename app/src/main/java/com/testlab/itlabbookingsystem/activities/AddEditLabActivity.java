package com.testlab.itlabbookingsystem.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.Lab;
import com.testlab.itlabbookingsystem.viewmodels.LabViewModel;
import com.testlab.itlabbookingsystem.views.DayScheduleView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddEditLabActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private final String[] DAYS = {
            "Monday", "Tuesday", "Wednesday", "Thursday",
            "Friday", "Saturday", "Sunday"
    };

    private final Map<String, DayScheduleView> dayScheduleViews = new HashMap<>();
    private LabViewModel labViewModel;
    private Lab currentLab;
    private boolean isEditMode = false;

    // UI Components
    private TextInputLayout tilName, tilDescription, tilCapacity, tilImageUrl;
    private TextInputEditText etName, etDescription, etCapacity, etImageUrl;
    private SwitchMaterial switchActive;
    private LinearLayout layoutResources, layoutRules;
    private MaterialButton btnAddResource, btnAddRule, btnSave;
    private final List<EditText> resourceFields = new ArrayList<>();
    private final List<EditText> ruleFields = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_lab);

        initViews();
        setupViewModel();
        setupToolbar();
        getLabData();
        setupListeners();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(isEditMode ? "Edit Lab" : "Add Lab");
        }
        toolbar.setNavigationOnClickListener(v -> showExitConfirmation());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        // Text Input Layouts for better error handling
        tilName = findViewById(R.id.til_lab_name);
        tilDescription = findViewById(R.id.til_description);
        tilCapacity = findViewById(R.id.til_capacity);
        tilImageUrl = findViewById(R.id.til_image_url);

        // Edit Texts
        etName = findViewById(R.id.et_lab_name);
        etDescription = findViewById(R.id.et_description);
        etCapacity = findViewById(R.id.et_capacity);
        etImageUrl = findViewById(R.id.et_image_url);

        // Other components
        switchActive = findViewById(R.id.switch_active);
        layoutResources = findViewById(R.id.layout_resources);
        layoutRules = findViewById(R.id.layout_rules);
        btnAddResource = findViewById(R.id.btn_add_resource);
        btnAddRule = findViewById(R.id.btn_add_rule);
        btnSave = findViewById(R.id.btn_save);

        // Initialize day schedule views
        LinearLayout availabilityLayout = findViewById(R.id.layout_availability);
        for (String day : DAYS) {
            DayScheduleView dayView = new DayScheduleView(this);
            dayView.setDayName(day);
            availabilityLayout.addView(dayView);
            dayScheduleViews.put(day.toLowerCase(), dayView);
        }
    }

    private void setupViewModel() {
        labViewModel = new ViewModelProvider(this).get(LabViewModel.class);

        // Observe loading state
        labViewModel.getIsLoading().observe(this, isLoading -> {
            btnSave.setEnabled(!isLoading);
            btnSave.setText(isLoading ? "Saving..." : "Save Lab");
        });

        // Observe error messages
        labViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Snackbar.make(btnSave, "Error: " + error, Snackbar.LENGTH_LONG).show();
                labViewModel.clearErrorMessage();
            }
        });
    }

    private void getLabData() {
        String labId = getIntent().getStringExtra("lab_id");
        if (labId != null) {
            isEditMode = true;
            labViewModel.loadLabById(labId);
            labViewModel.getSelectedLab().observe(this, lab -> {
                currentLab = lab;
                if (lab != null) {
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle("Editing Lab".replace("Lab", currentLab.getName()));
                    }
                    populateForm(lab);
                }
            });
        } else {
            // Set default values for new lab
            switchActive.setChecked(true);
        }
    }

    private void populateForm(Lab lab) {
        etName.setText(lab.getName());
        etDescription.setText(lab.getDescription());
        etCapacity.setText(String.valueOf(lab.getCapacity()));
        etImageUrl.setText(lab.getImageUrl());
        switchActive.setChecked(lab.isActive());

        // Populate resources
        if (lab.getResources() != null) {
            for (String resource : lab.getResources()) {
                addResourceField(resource);
            }
        }

        // Populate rules
        if (lab.getRules() != null) {
            for (String rule : lab.getRules()) {
                addRuleField(rule);
            }
        }

        // Populate availability
        if (lab.getAvailability() != null) {
            for (Map.Entry<String, Lab.DaySchedule> entry : lab.getAvailability().entrySet()) {
                String day = entry.getKey();
                Lab.DaySchedule schedule = entry.getValue();
                DayScheduleView dayView = dayScheduleViews.get(day.toLowerCase());
                if (dayView != null) {
                    dayView.setSchedule(schedule);
                }
            }
        }
    }

    private void setupListeners() {
        btnAddResource.setOnClickListener(v -> addResourceField(null));
        btnAddRule.setOnClickListener(v -> addRuleField(null));
        btnSave.setOnClickListener(v -> saveLab());
    }

    private void addResourceField(String value) {
        View resourceView = LayoutInflater.from(this).inflate(R.layout.item_resource, layoutResources, false);
        EditText etResource = resourceView.findViewById(R.id.et_resource);
        if (value != null) etResource.setText(value);

        resourceView.findViewById(R.id.btn_remove_resource).setOnClickListener(v -> {
            layoutResources.removeView(resourceView);
            resourceFields.remove(etResource);
        });

        layoutResources.addView(resourceView);
        resourceFields.add(etResource);
    }

    private void addRuleField(String value) {
        View ruleView = LayoutInflater.from(this).inflate(R.layout.item_rule, layoutRules, false);
        EditText etRule = ruleView.findViewById(R.id.et_rule);
        if (value != null) etRule.setText(value);

        ruleView.findViewById(R.id.btn_remove_rule).setOnClickListener(v -> {
            layoutRules.removeView(ruleView);
            ruleFields.remove(etRule);
        });

        layoutRules.addView(ruleView);
        ruleFields.add(etRule);
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // Clear previous errors
        tilName.setError(null);
        tilDescription.setError(null);
        tilCapacity.setError(null);

        // Validate lab name
        if (TextUtils.isEmpty(etName.getText())) {
            tilName.setError("Lab name is required");
            isValid = false;
        }

        // Validate description
        if (TextUtils.isEmpty(etDescription.getText())) {
            tilDescription.setError("Description is required");
            isValid = false;
        }

        // Validate capacity
        if (TextUtils.isEmpty(etCapacity.getText())) {
            tilCapacity.setError("Capacity is required");
            isValid = false;
        } else {
            try {
                int capacity = Integer.parseInt(etCapacity.getText().toString().trim());
                if (capacity <= 0) {
                    tilCapacity.setError("Capacity must be greater than 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilCapacity.setError("Invalid capacity number");
                isValid = false;
            }
        }

        // Validate day schedules
        for (DayScheduleView dayView : dayScheduleViews.values()) {
            if (!dayView.isValid()) {
                isValid = false;
            }
        }

        return isValid;
    }

    private void saveLab() {
        if (!validateInputs()) {
            Snackbar.make(btnSave, "Please fix the errors above", Snackbar.LENGTH_LONG).show();
            return;
        }

        Lab lab = currentLab != null ? currentLab : new Lab();
        lab.setName(etName.getText().toString().trim());
        lab.setDescription(etDescription.getText().toString().trim());
        lab.setCapacity(Integer.parseInt(etCapacity.getText().toString().trim()));
        lab.setImageUrl(etImageUrl.getText().toString().trim());
        lab.setActive(switchActive.isChecked());

        // Collect resources
        List<String> resources = new ArrayList<>();
        for (EditText et : resourceFields) {
            String resource = et.getText().toString().trim();
            if (!TextUtils.isEmpty(resource)) {
                resources.add(resource);
            }
        }
        lab.setResources(resources);

        // Collect rules
        List<String> rules = new ArrayList<>();
        for (EditText et : ruleFields) {
            String rule = et.getText().toString().trim();
            if (!TextUtils.isEmpty(rule)) {
                rules.add(rule);
            }
        }
        lab.setRules(rules);

        // Collect availability
        Map<String, Lab.DaySchedule> availability = new HashMap<>();
        for (Map.Entry<String, DayScheduleView> entry : dayScheduleViews.entrySet()) {
            Lab.DaySchedule schedule = entry.getValue().getSchedule();
            if (schedule != null) {
                availability.put(entry.getKey(), schedule);
            }
        }
        lab.setAvailability(availability);

        // Set available slots to capacity for new labs
        if (currentLab == null) {
            lab.setAvailableSlots(lab.getCapacity());
        }

        // Save to database
        if (isEditMode) {
            labViewModel.updateLab(lab);
        } else {
            labViewModel.createLab(lab);
        }

        // Observe the result
        labViewModel.getSelectedLab().observe(this, savedLab -> {
            if (savedLab != null) {
                Snackbar.make(btnSave,
                        isEditMode ? "Lab updated successfully" : "Lab created successfully",
                        Snackbar.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_edit_lab, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            showExitConfirmation();
            return true;
        } else if (item.getItemId() == R.id.action_save) {
            saveLab();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showExitConfirmation() {
        if (hasUnsavedChanges()) {
            new AlertDialog.Builder(this)
                    .setTitle("Unsaved Changes")
                    .setMessage("You have unsaved changes. Are you sure you want to exit?")
                    .setPositiveButton("Exit", (dialog, which) -> finish())
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            finish();
        }
    }

    private boolean hasUnsavedChanges() {
        // Simple check for unsaved changes
        return !TextUtils.isEmpty(etName.getText()) ||
                !TextUtils.isEmpty(etDescription.getText()) ||
                !TextUtils.isEmpty(etCapacity.getText()) ||
                !resourceFields.isEmpty() ||
                !ruleFields.isEmpty();
    }
}
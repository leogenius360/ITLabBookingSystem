package com.testlab.itlabbookingsystem.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.Lab;
import com.testlab.itlabbookingsystem.utils.DateTimeUtils;
import com.testlab.itlabbookingsystem.viewmodels.BookingViewModel;

import java.util.Calendar;
import java.util.Date;

public class BookingActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private Lab selectedLab;
    private TextView labName, labDescription, labCapacity, labAvailable;
    private TextInputEditText dateInput, startTimeInput, endTimeInput, purposeInput, attendeesInput;
    private MaterialButton submitButton;
    private ProgressBar progressBar;
    private BookingViewModel bookingViewModel;
    private Calendar selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        getSelectedLab();
        initViews();
        setupViewModel();
        setupToolbar();
        setupClickListeners();
        displayLabInfo();
    }

    private void getSelectedLab() {
        selectedLab = (Lab) getIntent().getSerializableExtra("selected_lab");
        if (selectedLab == null) {
            Toast.makeText(this, "Lab information not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        labName = findViewById(R.id.lab_name);
        labDescription = findViewById(R.id.lab_description);
        labCapacity = findViewById(R.id.lab_capacity);
        labAvailable = findViewById(R.id.lab_available);

        dateInput = findViewById(R.id.date_input);
        startTimeInput = findViewById(R.id.start_time_input);
        endTimeInput = findViewById(R.id.end_time_input);
        purposeInput = findViewById(R.id.purpose_input);
        attendeesInput = findViewById(R.id.attendees_input);

        submitButton = findViewById(R.id.submit_button);
        progressBar = findViewById(R.id.progress_bar);

        selectedDate = Calendar.getInstance();
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("New Booking");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);

        bookingViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                bookingViewModel.clearMessages();
            }
        });

        bookingViewModel.getSuccessMessage().observe(this, success -> {
            if (success != null) {
                Toast.makeText(this, success, Toast.LENGTH_SHORT).show();
                bookingViewModel.clearMessages();
                finish(); // Return to previous screen
            }
        });

        bookingViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            submitButton.setEnabled(!isLoading);
        });
    }

    private void setupClickListeners() {
        dateInput.setOnClickListener(v -> showDatePicker());
        startTimeInput.setOnClickListener(v -> showTimePicker(true));
        endTimeInput.setOnClickListener(v -> showTimePicker(false));
        submitButton.setOnClickListener(v -> submitBooking());
    }

    private void displayLabInfo() {
        if (selectedLab != null) {
            labName.setText(selectedLab.getName());
            labDescription.setText(selectedLab.getDescription());
            labCapacity.setText("Capacity: " + selectedLab.getCapacity());
            labAvailable.setText("Available: " + selectedLab.getAvailableSlots());
        }
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    dateInput.setText(DateTimeUtils.formatDate(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
        );

        // Don't allow past dates
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void showTimePicker(boolean isStartTime) {
        Calendar currentTime = Calendar.getInstance();
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String time = String.format("%02d:%02d", hourOfDay, minute);
                    if (isStartTime) {
                        startTimeInput.setText(time);
                    } else {
                        endTimeInput.setText(time);
                    }
                },
                currentTime.get(Calendar.HOUR_OF_DAY),
                currentTime.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void submitBooking() {
        String date = dateInput.getText().toString().trim();
        String startTime = startTimeInput.getText().toString().trim();
        String endTime = endTimeInput.getText().toString().trim();
        String purpose = purposeInput.getText().toString().trim();
        String attendeesStr = attendeesInput.getText().toString().trim();

        if (date.isEmpty() || startTime.isEmpty() || endTime.isEmpty() ||
                purpose.isEmpty() || attendeesStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int attendees;
        try {
            attendees = Integer.parseInt(attendeesStr);
            if (attendees <= 0 || attendees > selectedLab.getAvailableSlots()) {
                Toast.makeText(this, "Invalid number of attendees", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        Date bookingDate = selectedDate.getTime();

        bookingViewModel.createBooking(
                selectedLab.getId(),
                selectedLab.getName(),
                bookingDate,
                startTime,
                endTime,
                purpose,
                attendees
        );
    }
}

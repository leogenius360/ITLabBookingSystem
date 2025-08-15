package com.testlab.itlabbookingsystem.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.viewmodels.BookingViewModel;

public class AttendanceActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private BookingViewModel bookingViewModel;
    private String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        bookingId = getIntent().getStringExtra("BOOKING_ID");
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);

        initViews();
        setupObservers();
        setupButtons();
        setupToolbar();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
    }
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Attendance");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupObservers() {
        bookingViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                // Show error
            }
        });

        bookingViewModel.getSuccessMessage().observe(this, success -> {
            if (success != null) {
                // Show success
            }
        });
    }

    private void setupButtons() {
        Button btnSignIn = findViewById(R.id.btnSignIn);
        Button btnSignOut = findViewById(R.id.btnSignOut);

        btnSignIn.setOnClickListener(v ->
                bookingViewModel.signIn(bookingId));

        btnSignOut.setOnClickListener(v ->
                bookingViewModel.signOut(bookingId));
    }
}
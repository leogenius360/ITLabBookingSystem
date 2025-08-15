package com.testlab.itlabbookingsystem.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.viewmodels.UsageLogViewModel;

public class UsageLogActivity extends AppCompatActivity {

    private UsageLogViewModel usageLogViewModel;
    private String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usage_log);

        bookingId = getIntent().getStringExtra("BOOKING_ID");
        usageLogViewModel = new ViewModelProvider(this).get(UsageLogViewModel.class);

        setupObservers();
        setupLogButton();
    }

    private void setupObservers() {
        usageLogViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                // Show error
            }
        });

        usageLogViewModel.getSuccessMessage().observe(this, success -> {
            if (success != null) {
                // Show success
                ((EditText) findViewById(R.id.etResource)).setText("");
                ((EditText) findViewById(R.id.etNotes)).setText("");
            }
        });
    }

    private void setupLogButton() {
        Button btnLog = findViewById(R.id.btnLogUsage);
        btnLog.setOnClickListener(v -> {
            String resource = ((EditText) findViewById(R.id.etResource)).getText().toString();
            String notes = ((EditText) findViewById(R.id.etNotes)).getText().toString();
            String action = "RESOURCE_USAGE";

            usageLogViewModel.logUsage(bookingId, resource, action);
        });
    }
}
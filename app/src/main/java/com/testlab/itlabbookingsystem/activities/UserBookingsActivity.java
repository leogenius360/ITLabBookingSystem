package com.testlab.itlabbookingsystem.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.adapters.BookingAdapter;
import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;
import com.testlab.itlabbookingsystem.viewmodels.BookingViewModel;

import java.util.ArrayList;

public class UserBookingsActivity extends AppCompatActivity implements BookingAdapter.OnBookingActionListener {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private ProgressBar progressBar;
    private View emptyView;
    private MaterialToolbar toolbar;

    private BookingViewModel bookingViewModel;
    private AuthViewModel authViewModel;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_bookings);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupViewModels();
        observeData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        bookingsRecyclerView = findViewById(R.id.bookings_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        emptyView = findViewById(R.id.empty_view);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Bookings");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(this, null);
        bookingAdapter.setOnBookingActionListener(this);
        bookingsRecyclerView.setAdapter(bookingAdapter);
    }

    private void setupViewModels() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Observe loading state
        bookingViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Observe error messages
        bookingViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                bookingViewModel.clearMessages();
            }
        });

        // Observe success messages
        bookingViewModel.getSuccessMessage().observe(this, success -> {
            if (success != null) {
                Toast.makeText(this, success, Toast.LENGTH_SHORT).show();
                bookingViewModel.clearMessages();
            }
        });
    }

    private void observeData() {
        authViewModel.getCurrentUser().observe(this, user -> {
            if (user != null) {
                currentUser = user;
                bookingAdapter = new BookingAdapter(this, user);
                bookingAdapter.setOnBookingActionListener(this);
                bookingsRecyclerView.setAdapter(bookingAdapter);

                // Load user bookings
                bookingViewModel.getUserBookings(user.getId()).observe(this, bookings -> {
                    if (bookings != null && !bookings.isEmpty()) {
                        bookingAdapter.setBookings(bookings);
                        bookingsRecyclerView.setVisibility(View.VISIBLE);
                        emptyView.setVisibility(View.GONE);
                    } else {
                        bookingsRecyclerView.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                    }
                });
            }
        });
    }

    @Override
    public void onApprove(Booking booking) {
        // Not used in user bookings activity
    }

    @Override
    public void onReject(Booking booking) {
        // Not used in user bookings activity
    }

    @Override
    public void onCancel(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Cancel Booking", (dialog, which) -> {
                    bookingViewModel.cancelBooking(booking.getId());
                })
                .setNegativeButton("Keep Booking", null)
                .show();
    }

    @Override
    public void onSignIn(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sign In")
                .setMessage("Confirm your arrival to " + booking.getLabName() + "?")
                .setPositiveButton("Sign In", (dialog, which) -> {
                    bookingViewModel.signIn(booking.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onSignOut(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sign Out")
                .setMessage("Confirm your departure from " + booking.getLabName() + "?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    bookingViewModel.signOut(booking.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
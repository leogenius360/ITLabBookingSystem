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
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.adapters.BookingAdapter;
import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;
import com.testlab.itlabbookingsystem.viewmodels.BookingViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AdminManageBookingsActivity extends AppCompatActivity implements BookingAdapter.OnBookingActionListener {

    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private ProgressBar progressBar;
    private View emptyView;

    private BookingViewModel bookingViewModel;
    private AuthViewModel authViewModel;
    private User currentUser;
    private List<Booking> allBookings = new ArrayList<>();

    private static final int TAB_ALL = 0;
    private static final int TAB_PENDING = 1;
    private static final int TAB_APPROVED = 2;
    private static final int TAB_REJECTED = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bookings);

        initViews();
        setupToolbar();
        setupTabs();
        setupRecyclerView();
        setupViewModels();
        observeData();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        bookingsRecyclerView = findViewById(R.id.bookings_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        emptyView = findViewById(R.id.empty_view);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Manage Bookings");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("All"));
        tabLayout.addTab(tabLayout.newTab().setText("Pending"));
        tabLayout.addTab(tabLayout.newTab().setText("Approved"));
        tabLayout.addTab(tabLayout.newTab().setText("Rejected"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterBookings(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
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
            if (user != null && user.isAdmin()) {
                currentUser = user;
                bookingAdapter = new BookingAdapter(this, user);
                bookingAdapter.setOnBookingActionListener(this);
                bookingsRecyclerView.setAdapter(bookingAdapter);

                // Load all bookings
                bookingViewModel.getAllBookings().observe(this, bookings -> {
                    if (bookings != null) {
                        allBookings = bookings;
                        filterBookings(tabLayout.getSelectedTabPosition());
                    }
                });
            } else {
                // User is not admin, close activity
                Toast.makeText(this, "Access denied: Admin privileges required", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void filterBookings(int tabPosition) {
        List<Booking> filteredBookings = new ArrayList<>();

        switch (tabPosition) {
            case TAB_ALL:
                filteredBookings = allBookings;
                break;
            case TAB_PENDING:
                filteredBookings = allBookings.stream()
                        .filter(booking -> booking.getStatus() == Booking.Status.PENDING)
                        .collect(Collectors.toList());
                break;
            case TAB_APPROVED:
                filteredBookings = allBookings.stream()
                        .filter(booking -> booking.getStatus() == Booking.Status.APPROVED)
                        .collect(Collectors.toList());
                break;
            case TAB_REJECTED:
                filteredBookings = allBookings.stream()
                        .filter(booking -> booking.getStatus() == Booking.Status.REJECTED)
                        .collect(Collectors.toList());
                break;
        }

        if (filteredBookings.isEmpty()) {
            bookingsRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            TextView emptyText = emptyView.findViewById(R.id.empty_text);
            if (emptyText != null) {
                emptyText.setText(getEmptyMessage(tabPosition));
            }
        } else {
            bookingsRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            bookingAdapter.setBookings(filteredBookings);
        }
    }

    private String getEmptyMessage(int tabPosition) {
        switch (tabPosition) {
            case TAB_PENDING:
                return "No pending bookings";
            case TAB_APPROVED:
                return "No approved bookings";
            case TAB_REJECTED:
                return "No rejected bookings";
            default:
                return "No bookings found";
        }
    }

    @Override
    public void onApprove(Booking booking) {
        showApprovalDialog(booking);
    }

    @Override
    public void onReject(Booking booking) {
        showRejectionDialog(booking);
    }

    @Override
    public void onCancel(Booking booking) {
        // Admin can cancel any booking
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
        // Admin can sign in users
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sign In User")
                .setMessage("Mark " + booking.getUserName() + " as signed in to " + booking.getLabName() + "?")
                .setPositiveButton("Sign In", (dialog, which) -> {
                    bookingViewModel.signIn(booking.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onSignOut(Booking booking) {
        // Admin can sign out users
        new MaterialAlertDialogBuilder(this)
                .setTitle("Sign Out User")
                .setMessage("Mark " + booking.getUserName() + " as signed out from " + booking.getLabName() + "?")
                .setPositiveButton("Sign Out", (dialog, which) -> {
                    bookingViewModel.signOut(booking.getId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showApprovalDialog(Booking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_booking_approval, null);
        TextInputEditText notesInput = dialogView.findViewById(R.id.admin_notes_input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Approve Booking")
                .setMessage("Approve booking for " + booking.getLabName() + " by " + booking.getUserName() + "?")
                .setView(dialogView)
                .setPositiveButton("Approve", (dialog, which) -> {
                    String notes = notesInput.getText().toString().trim();
                    bookingViewModel.approveBooking(booking.getId(), notes);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRejectionDialog(Booking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_booking_rejection, null);
        TextInputEditText reasonInput = dialogView.findViewById(R.id.rejection_reason_input);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Reject Booking")
                .setMessage("Reject booking for " + booking.getLabName() + " by " + booking.getUserName() + "?")
                .setView(dialogView)
                .setPositiveButton("Reject", (dialog, which) -> {
                    String reason = reasonInput.getText().toString().trim();
                    if (reason.isEmpty()) {
                        Toast.makeText(this, "Please provide a rejection reason", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    bookingViewModel.rejectBooking(booking.getId(), reason);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
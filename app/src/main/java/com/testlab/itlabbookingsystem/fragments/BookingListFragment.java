package com.testlab.itlabbookingsystem.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.adapters.BookingAdapter;
import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;
import com.testlab.itlabbookingsystem.viewmodels.BookingViewModel;

public class BookingListFragment extends Fragment implements BookingAdapter.OnBookingActionListener {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private ProgressBar progressBar;
    private TextView emptyView;
    private BookingViewModel bookingViewModel;
    private AuthViewModel authViewModel;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking_list, container, false);
        initViews(view);
        setupRecyclerView();
        setupViewModels();
        return view;
    }

    private void initViews(View view) {
        bookingsRecyclerView = view.findViewById(R.id.bookings_recycler_view);
        progressBar = view.findViewById(R.id.progress_bar);
        emptyView = view.findViewById(R.id.empty_view);
    }

    private void setupRecyclerView() {
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupViewModels() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        authViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            currentUser = user;
            if (user != null) {
                setupBookingAdapter();
                loadBookings();
            }
        });

        bookingViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                bookingViewModel.clearMessages();
            }
        });

        bookingViewModel.getSuccessMessage().observe(getViewLifecycleOwner(), success -> {
            if (success != null) {
                Toast.makeText(getContext(), success, Toast.LENGTH_SHORT).show();
                bookingViewModel.clearMessages();
            }
        });

        bookingViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });
    }

    private void setupBookingAdapter() {
        bookingAdapter = new BookingAdapter(getContext(), currentUser);
        bookingAdapter.setOnBookingActionListener(this);
        bookingsRecyclerView.setAdapter(bookingAdapter);
    }

    private void loadBookings() {
        if (currentUser != null) {
            if (currentUser.isAdmin()) {
                // Admin sees all bookings
                bookingViewModel.getAllBookings().observe(getViewLifecycleOwner(), this::updateBookingsList);
            } else {
                // Regular users see only their bookings
                bookingViewModel.getUserBookings(currentUser.getId())
                        .observe(getViewLifecycleOwner(), this::updateBookingsList);
            }
        }
    }

    private void updateBookingsList(java.util.List<Booking> bookings) {
        progressBar.setVisibility(View.GONE);
        if (bookings != null && !bookings.isEmpty()) {
            bookingAdapter.setBookings(bookings);
            bookingsRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        } else {
            bookingsRecyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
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
        showCancellationDialog(booking);
    }

    @Override
    public void onSignIn(Booking booking) {
        bookingViewModel.signIn(booking.getId());
    }

    @Override
    public void onSignOut(Booking booking) {
        bookingViewModel.signOut(booking.getId());
    }

    private void showApprovalDialog(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Approve Booking")
                .setMessage("Are you sure you want to approve this booking for " + booking.getLabName() + "?")
                .setPositiveButton("Approve", (dialog, which) -> {
                    bookingViewModel.approveBooking(booking.getId(), "Approved by admin");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRejectionDialog(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_booking_rejection, null);

        builder.setTitle("Reject Booking")
                .setView(dialogView)
                .setPositiveButton("Reject", (dialog, which) -> {
                    // Get rejection reason from dialog
                    String reason = "Rejected by admin"; // You can get this from EditText in dialog
                    bookingViewModel.rejectBooking(booking.getId(), reason);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showCancellationDialog(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Cancel Booking", (dialog, which) -> {
                    bookingViewModel.cancelBooking(booking.getId());
                })
                .setNegativeButton("Keep Booking", null)
                .show();
    }
}


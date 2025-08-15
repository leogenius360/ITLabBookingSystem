package com.testlab.itlabbookingsystem.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textview.MaterialTextView;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.activities.AttendanceActivity;
import com.testlab.itlabbookingsystem.models.Booking;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private Context context;
    private List<Booking> bookings;
    private User currentUser;
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onApprove(Booking booking);
        void onReject(Booking booking);
        void onCancel(Booking booking);
        void onSignIn(Booking booking);
        void onSignOut(Booking booking);
    }

    public BookingAdapter(Context context, User currentUser) {
        this.context = context;
        this.bookings = new ArrayList<>();
        this.currentUser = currentUser;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
        notifyDataSetChanged();
    }

    public void setOnBookingActionListener(OnBookingActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.bind(booking);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        private TextView labName, bookingDate, bookingTime, attendeesCount, purpose;
        private Chip statusChip;
        private MaterialButton approveButton, rejectButton, cancelButton;
        private View actionButtons;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            labName = itemView.findViewById(R.id.lab_name);
            bookingDate = itemView.findViewById(R.id.booking_date);
            bookingTime = itemView.findViewById(R.id.booking_time);
            attendeesCount = itemView.findViewById(R.id.attendees_count);
            purpose = itemView.findViewById(R.id.purpose);
            statusChip = itemView.findViewById(R.id.status_chip);
            approveButton = itemView.findViewById(R.id.approve_button);
            rejectButton = itemView.findViewById(R.id.reject_button);
            cancelButton = itemView.findViewById(R.id.cancel_button);
            actionButtons = itemView.findViewById(R.id.action_buttons);
        }

        public void bind(Booking booking) {
            labName.setText(booking.getLabName());
            bookingDate.setText(DateTimeUtils.formatDate(booking.getBookingDate()));
            bookingTime.setText(booking.getStartTime() + " - " + booking.getEndTime());
            attendeesCount.setText(booking.getAttendeesCount() + " attendees");
            purpose.setText(booking.getPurpose());

            // Set status chip
            statusChip.setText(booking.getStatus().getValue().toUpperCase());
            setStatusChipColor(booking.getStatus());

            // Show/hide action buttons based on user role and booking status
            if (currentUser != null && currentUser.isAdmin() && booking.isPending()) {
                actionButtons.setVisibility(View.VISIBLE);
                cancelButton.setVisibility(View.GONE);

                approveButton.setOnClickListener(v -> {
                    if (listener != null) listener.onApprove(booking);
                });

                rejectButton.setOnClickListener(v -> {
                    if (listener != null) listener.onReject(booking);
                });
            } else if (currentUser != null &&
                    booking.getUserId().equals(currentUser.getId()) &&
                    booking.isPending()) {
                actionButtons.setVisibility(View.GONE);
                cancelButton.setVisibility(View.VISIBLE);

                cancelButton.setOnClickListener(v -> {
                    if (listener != null) listener.onCancel(booking);
                });
            } else {
                actionButtons.setVisibility(View.GONE);
                cancelButton.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (booking.isApproved()) {
                    Context context = itemView.getContext();
                    Intent intent = new Intent(context, AttendanceActivity.class);
                    intent.putExtra("BOOKING_ID", booking.getId());
                    context.startActivity(intent);
                }
            });
        }

        private void setStatusChipColor(Booking.Status status) {
            int colorRes;
            switch (status) {
                case APPROVED:
                    colorRes = R.color.green;
                    break;
                case REJECTED:
                case CANCELLED:
                    colorRes = R.color.red;
                    break;
                case COMPLETED:
                    colorRes = R.color.blue;
                    break;
                default:
                    colorRes = R.color.orange;
                    break;
            }
            statusChip.setChipBackgroundColor(ContextCompat.getColorStateList(context, colorRes));
        }
    }
}
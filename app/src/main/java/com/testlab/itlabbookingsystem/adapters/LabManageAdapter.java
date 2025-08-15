package com.testlab.itlabbookingsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.button.MaterialButton;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.Lab;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LabManageAdapter extends ListAdapter<Lab, LabManageAdapter.LabViewHolder> {

    private final OnLabActionListener actionListener;

    public interface OnLabActionListener {
        void onEditLab(Lab lab);
        void onDeleteLab(Lab lab);
        void onToggleLabStatus(Lab lab);
        void onViewLabDetails(Lab lab);
    }

    public LabManageAdapter(OnLabActionListener actionListener) {
        super(LAB_DIFF_CALLBACK);
        this.actionListener = actionListener;
    }

    private static final DiffUtil.ItemCallback<Lab> LAB_DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Lab>() {
                @Override
                public boolean areItemsTheSame(@NonNull Lab oldItem, @NonNull Lab newItem) {
                    return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Lab oldItem, @NonNull Lab newItem) {
                    return oldItem.getName().equals(newItem.getName()) &&
                            oldItem.getCapacity() == newItem.getCapacity() &&
                            oldItem.getAvailableSlots() == newItem.getAvailableSlots() &&
                            oldItem.isActive() == newItem.isActive() &&
                            // Updated to handle Long wrapper classes safely
                            ((oldItem.getUpdatedAt() == null && newItem.getUpdatedAt() == null) ||
                                    (oldItem.getUpdatedAt() != null && oldItem.getUpdatedAt().equals(newItem.getUpdatedAt())));
                }
            };

    @NonNull
    @Override
    public LabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lab_manage, parent, false);
        return new LabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LabViewHolder holder, int position) {
        Lab lab = getItem(position);
        holder.bind(lab);
    }

    class LabViewHolder extends RecyclerView.ViewHolder {
        private final ImageView labImage;
        private final TextView labName, labDescription, labCapacity, labAvailable,
                labStatus;
        private final MaterialButton btnEdit, btnDelete, btnToggleStatus;

        public LabViewHolder(@NonNull View itemView) {
            super(itemView);
            labImage = itemView.findViewById(R.id.lab_image);
            labName = itemView.findViewById(R.id.lab_name);
            labDescription = itemView.findViewById(R.id.lab_description);
            labCapacity = itemView.findViewById(R.id.lab_capacity);
            labAvailable = itemView.findViewById(R.id.lab_available);
            labStatus = itemView.findViewById(R.id.lab_status);
            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            btnToggleStatus = itemView.findViewById(R.id.status_chip);
        }

        public void bind(Lab lab) {
            // Basic lab information
            labName.setText(lab.getName());
            labDescription.setText(lab.getDescription() != null ?
                    lab.getDescription() : "No description provided");
            labCapacity.setText(String.format(Locale.getDefault(),
                    "Capacity: %d", lab.getCapacity()));
            labAvailable.setText(String.format(Locale.getDefault(),
                    "Available: %d", lab.getAvailableSlots()));

            // Status display
            labStatus.setText(lab.isActive() ? "Active" : "Inactive");
            int statusColor = lab.isActive() ?
                    R.color.success : R.color.error;
            labStatus.setTextColor(itemView.getContext().getResources().getColor(statusColor));

            // Timestamps - Updated to handle Long wrapper classes
            if (lab.getCreatedAt() != null && lab.getCreatedAt() > 0) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                // Use helper method or direct access
                long createdTime = lab.getCreatedAt(); // or lab.getCreatedAtSafe()
                // labCreated.setText("Created: " + dateFormat.format(new Date(createdTime)));
            }

            if (lab.getUpdatedAt() != null && lab.getUpdatedAt() > 0) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                long updatedTime = lab.getUpdatedAt(); // or lab.getUpdatedAtSafe()
                // labUpdated.setText("Updated: " + dateFormat.format(new Date(updatedTime)));
            }

            // Load lab image
            loadLabImage(lab);

            // Setup button actions
            setupButtonActions(lab);

            // Item click for details
            itemView.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onViewLabDetails(lab);
                }
            });
        }

        private void loadLabImage(Lab lab) {
            RequestOptions options = new RequestOptions()
                    .centerCrop()
                    .placeholder(R.drawable.ic_lab_placeholder)
                    .error(R.drawable.ic_lab_placeholder)
                    .diskCacheStrategy(DiskCacheStrategy.ALL);

            if (lab.getImageUrl() != null && !lab.getImageUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(lab.getImageUrl())
                        .apply(options)
                        .into(labImage);
            } else {
                labImage.setImageResource(R.drawable.ic_lab_placeholder);
            }
        }

        private void setupButtonActions(Lab lab) {
            // Edit button
            btnEdit.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onEditLab(lab);
                }
            });

            // Delete button
            btnDelete.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onDeleteLab(lab);
                }
            });

            // Toggle status button
            if (btnToggleStatus != null) {
                btnToggleStatus.setText(lab.isActive() ? "Deactivate" : "Activate");
                btnToggleStatus.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onToggleLabStatus(lab);
                    }
                });
            }

            // Update button states based on lab status
            updateButtonStates(lab);
        }

        private void updateButtonStates(Lab lab) {
            // Disable edit for inactive labs (optional business rule)
            btnEdit.setEnabled(true);

            // Change delete button appearance for inactive labs
            if (lab.isActive()) {
                btnDelete.setText("Delete");
                btnDelete.setIconResource(R.drawable.ic_delete);
            } else {
                btnDelete.setText("Remove");
                btnDelete.setIconResource(R.drawable.ic_delete);
            }
        }
    }

    // Helper method to get lab at position (useful for fragment/activity)
    public Lab getLabAtPosition(int position) {
        return getItem(position);
    }

    // Filter methods
    public void filterByStatus(boolean activeOnly) {
        // This would require maintaining original list and filtering
        // Implementation depends on your specific requirements
    }

    public void sortByName() {
        // Implementation for sorting - you might want to do this in ViewModel
    }

    public void sortByCapacity() {
        // Implementation for sorting - you might want to do this in ViewModel
    }
}
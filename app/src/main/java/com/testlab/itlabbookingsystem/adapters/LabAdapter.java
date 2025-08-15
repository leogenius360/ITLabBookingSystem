package com.testlab.itlabbookingsystem.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.Lab;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LabAdapter extends RecyclerView.Adapter<LabAdapter.LabViewHolder> {

    private Context context;
    private List<Lab> labs;
    private List<Lab> labsFiltered;
    private OnLabClickListener listener;

    // Filter states
    private boolean showAvailableOnly = false;
    private int minCapacityFilter = 0;
    private String searchQuery = "";

    public interface OnLabClickListener {
        void onLabClick(Lab lab);
        void onBookClick(Lab lab);
    }

    public LabAdapter(Context context, OnLabClickListener listener) {
        this.context = context;
        this.listener = listener;
        this.labs = new ArrayList<>();
        this.labsFiltered = new ArrayList<>();
    }

    public void setLabs(List<Lab> labs) {
        this.labs = labs != null ? labs : new ArrayList<>();
        applyAllFilters();
    }

    public void filter(String query) {
        this.searchQuery = query != null ? query.toLowerCase().trim() : "";
        applyAllFilters();
    }

    public void applyFilters(boolean showAvailableOnly, int minCapacity) {
        this.showAvailableOnly = showAvailableOnly;
        this.minCapacityFilter = minCapacity;
        applyAllFilters();
    }

    private void applyAllFilters() {
        labsFiltered.clear();

        for (Lab lab : labs) {
            if (passesFilters(lab)) {
                labsFiltered.add(lab);
            }
        }

        notifyDataSetChanged();
    }

    private boolean passesFilters(Lab lab) {
        if (!lab.isActive()) return false;
        // Check search query
        if (!searchQuery.isEmpty()) {
            String labName = lab.getName() != null ? lab.getName().toLowerCase() : "";
            String labDesc = lab.getDescription() != null ? lab.getDescription().toLowerCase() : "";

            if (!labName.contains(searchQuery) && !labDesc.contains(searchQuery)) {
                return false;
            }
        }

        // Check availability filter
        if (showAvailableOnly && lab.getAvailableSlots() <= 0) {
            return false;
        }

        // Check capacity filter
        if (minCapacityFilter > 0 && lab.getCapacity() < minCapacityFilter) {
            return false;
        }

        // Check if lab is active
        return lab.isActive();
    }

    @NonNull
    @Override
    public LabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_lab, parent, false);
        return new LabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LabViewHolder holder, int position) {
        Lab lab = labsFiltered.get(position);
        holder.bind(lab);
    }

    @Override
    public int getItemCount() {
        return labsFiltered.size();
    }

    public void cleanup() {
        if (context != null) {
            context = null;
        }
        if (labs != null) {
            labs.clear();
        }
        if (labsFiltered != null) {
            labsFiltered.clear();
        }
    }

    class LabViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private ImageView labImage;
        private TextView labName;
        private TextView labDescription;
        private TextView labCapacity;
        private TextView labAvailable;
        private TextView labLocation;
        private TextView labStatus;
        private Chip availabilityChip;

        public LabViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews();
            setupClickListeners();
        }

        private void initViews() {
            cardView = itemView.findViewById(R.id.card_view);
            labImage = itemView.findViewById(R.id.lab_image);
            labName = itemView.findViewById(R.id.lab_name);
            labDescription = itemView.findViewById(R.id.lab_description);
            labCapacity = itemView.findViewById(R.id.lab_capacity);
            labAvailable = itemView.findViewById(R.id.lab_available);
            labLocation = itemView.findViewById(R.id.lab_location);
            labStatus = itemView.findViewById(R.id.lab_status);
            availabilityChip = itemView.findViewById(R.id.availability_chip);
        }

        private void setupClickListeners() {
            cardView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    Lab lab = labsFiltered.get(getAdapterPosition());
                    listener.onLabClick(lab);
                }
            });
        }

        public void bind(Lab lab) {
            if (lab == null) return;

            // Set basic lab information
            setLabName(lab);
            setLabDescription(lab);
            setLabCapacity(lab);
            setLabAvailability(lab);
            setLabLocation(lab);
            setLabStatus(lab);
            setLabImage(lab);
//            setLastUpdated(lab);
            setAvailabilityChip(lab);
            setCardStyle(lab);
        }

        private void setLabName(Lab lab) {
            if (labName != null) {
                labName.setText(lab.getName() != null ? lab.getName() : "Unknown Lab");
            }
        }

        private void setLabDescription(Lab lab) {
            if (labDescription != null) {
                String description = lab.getDescription();
                if (description != null && !description.trim().isEmpty()) {
                    labDescription.setText(description);
                    labDescription.setVisibility(View.VISIBLE);
                } else {
                    labDescription.setVisibility(View.GONE);
                }
            }
        }

        private void setLabCapacity(Lab lab) {
            if (labCapacity != null) {
                labCapacity.setText(String.format(Locale.getDefault(),
                        "Capacity: %d", lab.getCapacity()));
            }
        }

        private void setLabAvailability(Lab lab) {
            if (labAvailable != null) {
                int available = lab.getAvailableSlots();
                int total = lab.getCapacity();

                labAvailable.setText(String.format(Locale.getDefault(),
                        "Available: %d/%d", available, total));

                // Color code based on availability
                if (available == 0) {
                    labAvailable.setTextColor(Color.parseColor("#F44336")); // Red
                } else if (available <= total * 0.2) {
                    labAvailable.setTextColor(Color.parseColor("#FF9800")); // Orange
                } else {
                    labAvailable.setTextColor(Color.parseColor("#4CAF50")); // Green
                }
            }
        }

        private void setLabLocation(Lab lab) {
            if (labLocation != null) {
                String location = "On Campus";
                if (location != null && !location.trim().isEmpty()) {
                    labLocation.setText(location);
                    labLocation.setVisibility(View.VISIBLE);
                } else {
                    labLocation.setVisibility(View.GONE);
                }
            }
        }

        private void setLabStatus(Lab lab) {
            if (labStatus != null) {
                labStatus.setText(lab.isActive() ? "Active" : "Inactive");
                labStatus.setTextColor(lab.isActive() ?
                        Color.parseColor("#4CAF50") : Color.parseColor("#F44336"));
            }
        }

        private void setLabImage(Lab lab) {
            if (labImage != null) {
                String imageUrl = lab.getImageUrl();

                RequestOptions options = new RequestOptions()
                        .placeholder(R.drawable.ic_lab_placeholder)
                        .error(R.drawable.ic_lab_placeholder)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop();

                if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                    Glide.with(context)
                            .load(imageUrl)
                            .apply(options)
                            .into(labImage);
                } else {
                    labImage.setImageResource(R.drawable.ic_lab_placeholder);
                }
            }
        }

//        private void setLastUpdated(Lab lab) {
//            if (lastUpdated != null) {
//                long updatedAt = lab.getUpdatedAt();
//                if (updatedAt > 0) {
//                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
//                    String dateStr = sdf.format(new Date(updatedAt));
//                    lastUpdated.setText(String.format("Updated: %s", dateStr));
//                    lastUpdated.setVisibility(View.VISIBLE);
//                } else {
//                    lastUpdated.setVisibility(View.GONE);
//                }
//            }
//        }

        private void setAvailabilityChip(Lab lab) {
            if (availabilityChip != null) {
                int available = lab.getAvailableSlots();

                if (available > 0) {
                    availabilityChip.setText("Available");
                    availabilityChip.setChipBackgroundColorResource(R.color.success_light);
                    availabilityChip.setTextColor(Color.parseColor("#2E7D32"));
                } else {
                    availabilityChip.setText("Full");
                    availabilityChip.setChipBackgroundColorResource(R.color.error_light);
                    availabilityChip.setTextColor(Color.parseColor("#C62828"));
                }

                availabilityChip.setVisibility(View.VISIBLE);
            }
        }

        private void setCardStyle(Lab lab) {
            if (cardView != null) {
                // Highlight cards with low availability
                int available = lab.getAvailableSlots();
                int total = lab.getCapacity();

                if (!lab.isActive()) {
                    cardView.setCardBackgroundColor(Color.parseColor("#FAFAFA"));
                    cardView.setAlpha(0.7f);
                } else if (available == 0) {
                    cardView.setStrokeColor(Color.parseColor("#F44336"));
                    cardView.setStrokeWidth(2);
                } else if (available <= total * 0.2) {
                    cardView.setStrokeColor(Color.parseColor("#FF9800"));
                    cardView.setStrokeWidth(1);
                } else {
                    cardView.setStrokeWidth(0);
                    cardView.setAlpha(1.0f);
                }
            }
        }
    }
}
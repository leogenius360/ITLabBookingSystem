package com.testlab.itlabbookingsystem.views;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.Lab;

import java.util.Locale;

public class DayScheduleView extends LinearLayout {

    private TextView tvDayName;
    private SwitchMaterial switchAvailable;
    private TextInputLayout tilStartTime, tilEndTime;
    private TextInputEditText etStartTime, etEndTime;
    private LinearLayout layoutTimeInputs;

    private String dayName;

    public DayScheduleView(Context context) {
        super(context);
        init();
    }

    public DayScheduleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DayScheduleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOrientation(VERTICAL);
        LayoutInflater.from(getContext()).inflate(R.layout.view_day_schedule, this, true);

        tvDayName = findViewById(R.id.tv_day_name);
        switchAvailable = findViewById(R.id.switch_available);
        layoutTimeInputs = findViewById(R.id.layout_time_inputs);
        tilStartTime = findViewById(R.id.til_start_time);
        tilEndTime = findViewById(R.id.til_end_time);
        etStartTime = findViewById(R.id.et_start_time);
        etEndTime = findViewById(R.id.et_end_time);

        setupListeners();
    }

    private void setupListeners() {
        switchAvailable.setOnCheckedChangeListener((buttonView, isChecked) -> {
            layoutTimeInputs.setVisibility(isChecked ? VISIBLE : GONE);
            if (!isChecked) {
                etStartTime.setText("");
                etEndTime.setText("");
            }
        });

        etStartTime.setOnClickListener(v -> showTimePicker(true));
        etEndTime.setOnClickListener(v -> showTimePicker(false));

        // Make EditTexts non-focusable to prevent keyboard from showing
        etStartTime.setFocusable(false);
        etEndTime.setFocusable(false);
    }

    private void showTimePicker(boolean isStartTime) {
        MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(isStartTime ? 8 : 17) // Default to 8 AM for start, 5 PM for end
                .setMinute(0)
                .setTitleText(isStartTime ? "Select start time" : "Select end time")
                .build();

        timePicker.addOnPositiveButtonClickListener(v -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d %s",
                    timePicker.getHour() > 12 ? timePicker.getHour() - 12 :
                            (timePicker.getHour() == 0 ? 12 : timePicker.getHour()),
                    timePicker.getMinute(),
                    timePicker.getHour() >= 12 ? "PM" : "AM");

            if (isStartTime) {
                etStartTime.setText(time);
            } else {
                etEndTime.setText(time);
            }
        });

        // Show the time picker - you'll need to pass FragmentManager from the Activity
        if (getContext() instanceof androidx.fragment.app.FragmentActivity) {
            androidx.fragment.app.FragmentActivity activity =
                    (androidx.fragment.app.FragmentActivity) getContext();
            timePicker.show(activity.getSupportFragmentManager(), "TIME_PICKER");
        }
    }

    public void setDayName(String dayName) {
        this.dayName = dayName;
        tvDayName.setText(dayName);
    }

    public String getDayName() {
        return dayName;
    }

    public void setSchedule(Lab.DaySchedule schedule) {
        if (schedule != null) {
            switchAvailable.setChecked(schedule.isAvailable());
            if (schedule.isAvailable()) {
                etStartTime.setText(schedule.getStartTime());
                etEndTime.setText(schedule.getEndTime());
                layoutTimeInputs.setVisibility(VISIBLE);
            } else {
                layoutTimeInputs.setVisibility(GONE);
            }
        } else {
            switchAvailable.setChecked(false);
            layoutTimeInputs.setVisibility(GONE);
            etStartTime.setText("");
            etEndTime.setText("");
        }
    }

    public Lab.DaySchedule getSchedule() {
        if (!switchAvailable.isChecked()) {
            return new Lab.DaySchedule(false, null, null);
        }

        String startTime = etStartTime.getText() != null ? etStartTime.getText().toString().trim() : "";
        String endTime = etEndTime.getText() != null ? etEndTime.getText().toString().trim() : "";

        if (startTime.isEmpty() || endTime.isEmpty()) {
            return new Lab.DaySchedule(false, null, null);
        }

        return new Lab.DaySchedule(true, startTime, endTime);
    }

    public boolean isValid() {
        if (!switchAvailable.isChecked()) {
            return true; // Not available is valid
        }

        String startTime = etStartTime.getText() != null ? etStartTime.getText().toString().trim() : "";
        String endTime = etEndTime.getText() != null ? etEndTime.getText().toString().trim() : "";

        if (startTime.isEmpty()) {
            tilStartTime.setError("Start time is required");
            return false;
        }

        if (endTime.isEmpty()) {
            tilEndTime.setError("End time is required");
            return false;
        }

        // Clear previous errors
        tilStartTime.setError(null);
        tilEndTime.setError(null);

        return true;
    }
}
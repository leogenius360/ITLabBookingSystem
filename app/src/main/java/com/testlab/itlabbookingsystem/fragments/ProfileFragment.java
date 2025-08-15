package com.testlab.itlabbookingsystem.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.activities.LoginActivity;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.utils.DateTimeUtils;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;

public class ProfileFragment extends Fragment {

    private TextView userName, userEmail, userRole, userCreatedAt;
    private MaterialButton editProfileButton, logoutButton;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        initViews(view);
        setupViewModel();
        setupClickListeners();
        return view;
    }

    private void initViews(View view) {
        userName = view.findViewById(R.id.user_name);
        userEmail = view.findViewById(R.id.user_email);
        userRole = view.findViewById(R.id.user_role);
        userCreatedAt = view.findViewById(R.id.user_created_at);
        editProfileButton = view.findViewById(R.id.edit_profile_button);
        logoutButton = view.findViewById(R.id.logout_button);
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        authViewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                displayUserInfo(user);
            } else {
                navigateToLogin();
            }
        });
    }

    private void setupClickListeners() {
        editProfileButton.setOnClickListener(v -> {
            // TODO: Navigate to edit profile screen
        });

        logoutButton.setOnClickListener(v -> {
            authViewModel.signOut();
        });
    }

    private void displayUserInfo(User user) {
        userName.setText(user.getName());
        userEmail.setText(user.getEmail());
        userRole.setText(user.getRole().toUpperCase());

        if (user.getCreatedAt() != null) {
            userCreatedAt.setText("Member since " + DateTimeUtils.formatDateForDisplay(user.getCreatedAt()));
        }
    }

    private void navigateToLogin() {
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}

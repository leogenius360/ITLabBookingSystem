package com.testlab.itlabbookingsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.User;
import com.testlab.itlabbookingsystem.utils.Constants;
import com.testlab.itlabbookingsystem.utils.SharedPreferencesManager;
import com.testlab.itlabbookingsystem.utils.ValidationUtils;
import com.testlab.itlabbookingsystem.viewmodels.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword, etStudentId, etStaffId;
    private Spinner spinnerRole;
    private Button btnRegister;
    private TextView tvLogin, tvStudentIdLabel, tvStaffIdLabel;
    private ProgressBar progressBar;

    private AuthViewModel authViewModel;
    private SharedPreferencesManager prefsManager;
    private String selectedRole = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupViewModel();
        setupRoleSpinner();
        setupClickListeners();
        observeViewModel();
    }

    private void initViews() {
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        etStudentId = findViewById(R.id.et_student_id);
        etStaffId = findViewById(R.id.et_staff_id);
        spinnerRole = findViewById(R.id.spinner_role);
        btnRegister = findViewById(R.id.btn_register);
        tvLogin = findViewById(R.id.tv_login);
        tvStudentIdLabel = findViewById(R.id.tv_student_id_label);
        tvStaffIdLabel = findViewById(R.id.tv_staff_id_label);
        progressBar = findViewById(R.id.progress_bar);

        prefsManager = SharedPreferencesManager.getInstance(this);
    }

    private void setupViewModel() {
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
    }

    private void setupRoleSpinner() {
        String[] roles = {"Select Role", "Student", "Faculty", "Staff", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1:
                        selectedRole = Constants.ROLE_STUDENT;
                        showStudentFields();
                        break;
                    case 2:
                        selectedRole = Constants.ROLE_FACULTY;
                        showStaffFields();
                        break;
                    case 3:
                        selectedRole = Constants.ROLE_STAFF;
                        showStaffFields();
                        break;
                    case 4:
                        selectedRole = Constants.ROLE_ADMIN;
                        hideIdFields();
                        break;
                    default:
                        selectedRole = "";
                        hideIdFields();
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRole = "";
                hideIdFields();
            }
        });
    }

    private void showStudentFields() {
        tvStudentIdLabel.setVisibility(View.VISIBLE);
        etStudentId.setVisibility(View.VISIBLE);
        tvStaffIdLabel.setVisibility(View.GONE);
        etStaffId.setVisibility(View.GONE);
    }

    private void showStaffFields() {
        tvStudentIdLabel.setVisibility(View.GONE);
        etStudentId.setVisibility(View.GONE);
        tvStaffIdLabel.setVisibility(View.VISIBLE);
        etStaffId.setVisibility(View.VISIBLE);
    }

    private void hideIdFields() {
        tvStudentIdLabel.setVisibility(View.GONE);
        etStudentId.setVisibility(View.GONE);
        tvStaffIdLabel.setVisibility(View.GONE);
        etStaffId.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegistration());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String studentId = etStudentId.getText().toString().trim();
        String staffId = etStaffId.getText().toString().trim();

        // Clear previous error states
        clearErrors();

        // Validate inputs
        if (!validateInputs(name, email, password, confirmPassword, studentId, staffId)) {
            return;
        }

        // Proceed with registration
        authViewModel.signUp(email, password, name, selectedRole, studentId, staffId);
    }

    private boolean validateInputs(String name, String email, String password,
                                   String confirmPassword, String studentId, String staffId) {
        boolean isValid = true;

        // Validate name
        if (!ValidationUtils.isValidName(name)) {
            etName.setError(ValidationUtils.getNameRequirements());
            isValid = false;
        }

        // Validate email
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        // Validate password
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError(ValidationUtils.getPasswordRequirements());
            isValid = false;
        }

        // Validate confirm password
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }

        // Validate role
        if (!ValidationUtils.isValidRole(selectedRole)) {
            Toast.makeText(this, "Please select a valid role", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        // Validate student ID if role is student
        if (Constants.ROLE_STUDENT.equals(selectedRole)) {
            if (!ValidationUtils.isValidStudentId(studentId)) {
                etStudentId.setError(ValidationUtils.getStudentIdRequirements());
                isValid = false;
            }
        }

        // Validate staff ID if role is faculty or staff
        if (Constants.ROLE_FACULTY.equals(selectedRole) || Constants.ROLE_STAFF.equals(selectedRole)) {
            if (!ValidationUtils.isValidStaffId(staffId)) {
                etStaffId.setError(ValidationUtils.getStaffIdRequirements());
                isValid = false;
            }
        }

        return isValid;
    }

    private void clearErrors() {
        etName.setError(null);
        etEmail.setError(null);
        etPassword.setError(null);
        etConfirmPassword.setError(null);
        etStudentId.setError(null);
        etStaffId.setError(null);
    }

    private void observeViewModel() {
        authViewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                btnRegister.setEnabled(!isLoading);
            }
        });

        authViewModel.getErrorMessage().observe(this, errorMessage -> {
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                authViewModel.clearErrorMessage();
            }
        });

        authViewModel.getCurrentUser().observe(this, user -> {
            if (user != null) {
                // Save user info to SharedPreferences
                prefsManager.saveUserId(user.getId());
                prefsManager.saveUserRole(user.getRole());

                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

                // Navigate to main activity or dashboard
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        finish();
    }
}
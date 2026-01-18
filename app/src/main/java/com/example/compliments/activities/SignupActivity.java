package com.example.compliments.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.compliments.R;
import com.example.compliments.database.DatabaseHelper;
import com.example.compliments.models.User;
import com.example.compliments.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * SignupActivity - User registration screen
 * Creates new user account with role selection
 */
public class SignupActivity extends AppCompatActivity {
    
    private TextInputEditText etFullName, etEmail, etPassword, etPhone, etAddress, etDepartment;
    private TextInputLayout layoutDepartment;
    private Spinner spinnerRole;
    private MaterialButton btnSignup;
    private TextView tvLogin;
    
    private DatabaseHelper dbHelper;
    private User.Role selectedRole = User.Role.CITIZEN;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        
        initializeViews();
        initializeDatabase();
        setupRoleSpinner();
        setupListeners();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        etDepartment = findViewById(R.id.etDepartment);
        layoutDepartment = findViewById(R.id.layoutDepartment);
        spinnerRole = findViewById(R.id.spinnerRole);
        btnSignup = findViewById(R.id.btnSignup);
        tvLogin = findViewById(R.id.tvLogin);
    }
    
    /**
     * Initialize database helper
     */
    private void initializeDatabase() {
        dbHelper = DatabaseHelper.getInstance(this);
    }
    
    /**
     * Setup role spinner with options
     */
    private void setupRoleSpinner() {
        String[] roles = {"Citizen", "Official"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, roles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);
        
        spinnerRole.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    selectedRole = User.Role.CITIZEN;
                    layoutDepartment.setVisibility(View.GONE);
                } else {
                    selectedRole = User.Role.OFFICIAL;
                    layoutDepartment.setVisibility(View.VISIBLE);
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedRole = User.Role.CITIZEN;
            }
        });
    }
    
    /**
     * Setup click listeners
     */
    private void setupListeners() {
        btnSignup.setOnClickListener(v -> attemptSignup());
        
        tvLogin.setOnClickListener(v -> {
            finish(); // Go back to login
        });
    }
    
    /**
     * Validate inputs and create new user
     */
    private void attemptSignup() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String department = etDepartment.getText().toString().trim();
        
        // Validate inputs
        if (!ValidationUtils.isNotEmpty(fullName)) {
            etFullName.setError(getString(R.string.error_empty_field));
            etFullName.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError(getString(R.string.error_invalid_email));
            etEmail.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isValidPassword(password)) {
            etPassword.setError(getString(R.string.error_weak_password));
            etPassword.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isNotEmpty(phone)) {
            etPhone.setError(getString(R.string.error_empty_field));
            etPhone.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isNotEmpty(address)) {
            etAddress.setError(getString(R.string.error_empty_field));
            etAddress.requestFocus();
            return;
        }
        
        // Check if official requires department
        if (selectedRole == User.Role.OFFICIAL && !ValidationUtils.isNotEmpty(department)) {
            etDepartment.setError(getString(R.string.error_empty_field));
            etDepartment.requestFocus();
            return;
        }
        
        // Check if email already exists
        if (dbHelper.isEmailExists(email)) {
            etEmail.setError(getString(R.string.email_exists));
            etEmail.requestFocus();
            return;
        }
        
        // Create new user
        User newUser = new User(fullName, email, password, phone, address, 
                               selectedRole, department);
        
        long result = dbHelper.registerUser(newUser);
        
        if (result > 0) {
            Toast.makeText(this, getString(R.string.signup_success), Toast.LENGTH_SHORT).show();
            finish(); // Go back to login
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}

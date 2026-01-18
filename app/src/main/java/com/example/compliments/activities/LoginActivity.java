package com.example.compliments.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.compliments.R;
import com.example.compliments.database.DatabaseHelper;
import com.example.compliments.models.User;
import com.example.compliments.utils.SessionManager;
import com.example.compliments.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * LoginActivity - User authentication screen
 * Validates credentials and creates session
 */
public class LoginActivity extends AppCompatActivity {
    
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvSignup;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        initializeViews();
        initializeDatabase();
        setupListeners();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignup = findViewById(R.id.tvSignup);
    }
    
    /**
     * Initialize database and session manager
     */
    private void initializeDatabase() {
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
    }
    
    /**
     * Setup click listeners
     */
    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
        
        tvSignup.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }
    
    /**
     * Validate inputs and attempt login
     */
    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        // Validate inputs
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
        
        // Attempt login
        User user = dbHelper.loginUser(email, password);
        
        if (user != null) {
            // Login successful
            sessionManager.createLoginSession(user);
            Toast.makeText(this, getString(R.string.login_success), Toast.LENGTH_SHORT).show();
            
            // Navigate to Dashboard
            Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            // Login failed
            Toast.makeText(this, getString(R.string.login_failed), Toast.LENGTH_SHORT).show();
        }
    }
}

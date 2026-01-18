package com.example.compliments.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.compliments.R;
import com.example.compliments.utils.SessionManager;

/**
 * SplashActivity - Entry point of the application
 * Shows splash screen and redirects to Login or Dashboard based on session
 */
public class SplashActivity extends AppCompatActivity {
    
    private static final int SPLASH_DELAY = 2000; // 2 seconds
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        sessionManager = new SessionManager(this);
        
        // Delay and check session
        new Handler(Looper.getMainLooper()).postDelayed(this::checkSession, SPLASH_DELAY);
    }
    
    /**
     * Check if user is logged in and redirect accordingly
     */
    private void checkSession() {
        Intent intent;
        
        if (sessionManager.isLoggedIn()) {
            // User is logged in, go to Dashboard
            intent = new Intent(SplashActivity.this, DashboardActivity.class);
        } else {
            // User not logged in, go to Login
            intent = new Intent(SplashActivity.this, LoginActivity.class);
        }
        
        startActivity(intent);
        finish();
    }
}

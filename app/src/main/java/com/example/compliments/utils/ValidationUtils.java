package com.example.compliments.utils;

import android.util.Patterns;

/**
 * ValidationUtils - Input validation helper class
 * Provides validation methods for email, password, phone, etc.
 */
public class ValidationUtils {
    
    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() 
               && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    
    /**
     * Validate password strength
     * Minimum 6 characters
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    
    /**
     * Validate phone number
     * Should be 10 digits
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }
    
    /**
     * Validate if string is not empty
     */
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }
    
    /**
     * Get password strength message
     */
    public static String getPasswordStrengthMessage(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters";
        }
        if (password.length() < 8) {
            return "Weak password";
        }
        if (password.matches(".*[A-Z].*") && password.matches(".*[0-9].*")) {
            return "Strong password";
        }
        return "Medium password";
    }
}

package com.example.compliments.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.compliments.models.User;

/**
 * SessionManager - Manages user session using SharedPreferences
 * Handles login/logout and session persistence
 */
public class SessionManager {
    
    private static final String PREF_NAME = "ComplaintAppSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_USER_ROLE = "userRole";
    
    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;
    
    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }
    
    /**
     * Create login session
     */
    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getFullName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_ROLE, user.getRole().name());
        editor.apply();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Get logged in user ID
     */
    public String getUserId() {
        return pref.getString(KEY_USER_ID, null);
    }
    
    /**
     * Get logged in user name
     */
    public String getUserName() {
        return pref.getString(KEY_USER_NAME, null);
    }
    
    /**
     * Get logged in user email
     */
    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, null);
    }
    
    /**
     * Get logged in user role
     */
    public User.Role getUserRole() {
        String role = pref.getString(KEY_USER_ROLE, "CITIZEN");
        return User.Role.valueOf(role);
    }
    
    /**
     * Logout user - clear session
     */
    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
}

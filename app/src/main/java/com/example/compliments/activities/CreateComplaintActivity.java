package com.example.compliments.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.compliments.R;
import com.example.compliments.database.DatabaseHelper;
import com.example.compliments.models.Category;
import com.example.compliments.models.Complaint;
import com.example.compliments.utils.SessionManager;
import com.example.compliments.utils.ValidationUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * CreateComplaintActivity - Form to submit new complaints
 * Citizens use this to report issues
 */
public class CreateComplaintActivity extends AppCompatActivity {
    
    private MaterialToolbar toolbar;
    private TextInputEditText etTitle, etDescription, etLocation;
    private Spinner spinnerCategory, spinnerPriority;
    private MaterialButton btnSubmit;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    
    private List<Category> categories;
    private String selectedCategoryId;
    private Complaint.Priority selectedPriority = Complaint.Priority.MEDIUM;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_complaint);
        
        initializeViews();
        initializeDatabase();
        setupToolbar();
        loadCategories();
        setupPrioritySpinner();
        setupListeners();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPriority = findViewById(R.id.spinnerPriority);
        btnSubmit = findViewById(R.id.btnSubmit);
    }
    
    /**
     * Initialize database and session
     */
    private void initializeDatabase() {
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
    }
    
    /**
     * Setup toolbar with back navigation
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    /**
     * Load categories from database
     */
    private void loadCategories() {
        categories = dbHelper.getAllCategories();
        
        List<String> categoryNames = new ArrayList<>();
        for (Category category : categories) {
            categoryNames.add(category.getName());
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
        
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategoryId = categories.get(position).getId();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (!categories.isEmpty()) {
                    selectedCategoryId = categories.get(0).getId();
                }
            }
        });
        
        // Set default selection
        if (!categories.isEmpty()) {
            selectedCategoryId = categories.get(0).getId();
        }
    }
    
    /**
     * Setup priority spinner
     */
    private void setupPrioritySpinner() {
        String[] priorities = {"LOW", "MEDIUM", "HIGH", "URGENT"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, priorities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(adapter);
        
        // Set default to MEDIUM (index 1)
        spinnerPriority.setSelection(1);
        
        spinnerPriority.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPriority = Complaint.Priority.values()[position];
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedPriority = Complaint.Priority.MEDIUM;
            }
        });
    }
    
    /**
     * Setup click listeners
     */
    private void setupListeners() {
        btnSubmit.setOnClickListener(v -> submitComplaint());
    }
    
    /**
     * Validate and submit complaint
     */
    private void submitComplaint() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        
        // Validate inputs
        if (!ValidationUtils.isNotEmpty(title)) {
            etTitle.setError(getString(R.string.error_empty_field));
            etTitle.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isNotEmpty(description)) {
            etDescription.setError(getString(R.string.error_empty_field));
            etDescription.requestFocus();
            return;
        }
        
        if (!ValidationUtils.isNotEmpty(location)) {
            etLocation.setError(getString(R.string.error_empty_field));
            etLocation.requestFocus();
            return;
        }
        
        if (selectedCategoryId == null) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create complaint object
        String userId = sessionManager.getUserId();
        Complaint complaint = new Complaint(title, description, location, 
                                           selectedCategoryId, userId, selectedPriority);
        
        // Save to database
        long result = dbHelper.createComplaint(complaint);
        
        if (result > 0) {
            Toast.makeText(this, getString(R.string.complaint_created), Toast.LENGTH_LONG).show();
            Toast.makeText(this, "Reference: " + complaint.getReferenceNumber(), 
                          Toast.LENGTH_LONG).show();
            finish(); // Go back to dashboard
        } else {
            Toast.makeText(this, "Failed to submit complaint. Please try again.", 
                          Toast.LENGTH_SHORT).show();
        }
    }
}

package com.example.compliments.activities;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.compliments.R;
import com.example.compliments.database.DatabaseHelper;
import com.example.compliments.models.Category;
import com.example.compliments.models.Complaint;
import com.example.compliments.models.User;
import com.example.compliments.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ComplaintDetailsActivity - Detailed view of a complaint
 * Shows all information and allows status updates for officials
 */
public class ComplaintDetailsActivity extends AppCompatActivity {
    
    private MaterialToolbar toolbar;
    private TextView tvTitle, tvReferenceNumber, tvStatus, tvPriority, tvCategory,
                     tvDescription, tvLocation, tvSubmittedBy, tvAssignedTo, 
                     tvCreatedAt, labelAssignedTo;
    private LinearLayout layoutActions;
    private MaterialButton btnUpdateStatus, btnAssign, btnAddComment;
    private RecyclerView rvComments;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    
    private String complaintId;
    private Complaint complaint;
    private User.Role userRole;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_details);
        
        initializeViews();
        initializeDatabase();
        setupToolbar();
        loadComplaintData();
        setupListeners();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tvTitle);
        tvReferenceNumber = findViewById(R.id.tvReferenceNumber);
        tvStatus = findViewById(R.id.tvStatus);
        tvPriority = findViewById(R.id.tvPriority);
        tvCategory = findViewById(R.id.tvCategory);
        tvDescription = findViewById(R.id.tvDescription);
        tvLocation = findViewById(R.id.tvLocation);
        tvSubmittedBy = findViewById(R.id.tvSubmittedBy);
        tvAssignedTo = findViewById(R.id.tvAssignedTo);
        labelAssignedTo = findViewById(R.id.labelAssignedTo);
        tvCreatedAt = findViewById(R.id.tvCreatedAt);
        layoutActions = findViewById(R.id.layoutActions);
        btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        btnAssign = findViewById(R.id.btnAssign);
        btnAddComment = findViewById(R.id.btnAddComment);
        rvComments = findViewById(R.id.rvComments);
    }
    
    /**
     * Initialize database and session
     */
    private void initializeDatabase() {
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
        userRole = sessionManager.getUserRole();
    }
    
    /**
     * Setup toolbar
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    /**
     * Load complaint data
     */
    private void loadComplaintData() {
        complaintId = getIntent().getStringExtra("COMPLAINT_ID");
        
        if (complaintId == null) {
            Toast.makeText(this, "Invalid complaint", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        complaint = dbHelper.getComplaintById(complaintId);
        
        if (complaint == null) {
            Toast.makeText(this, "Complaint not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        displayComplaintData();
        setupRoleBasedUI();
    }
    
    /**
     * Display complaint data in UI
     */
    private void displayComplaintData() {
        tvTitle.setText(complaint.getTitle());
        tvReferenceNumber.setText(complaint.getReferenceNumber());
        tvStatus.setText(complaint.getStatus().name());
        tvPriority.setText(complaint.getPriority().name());
        tvDescription.setText(complaint.getDescription());
        tvLocation.setText(complaint.getLocation());
        
        // Set status color
        tvStatus.setTextColor(getStatusColor(complaint.getStatus()));
        
        // Set priority color
        tvPriority.setTextColor(getPriorityColor(complaint.getPriority()));
        
        // Load category
        if (complaint.getCategoryId() != null) {
            Category category = dbHelper.getCategoryById(complaint.getCategoryId());
            if (category != null) {
                tvCategory.setText(category.getName());
            }
        }
        
        // Load submitted by user
        if (complaint.getSubmittedById() != null) {
            User submitter = dbHelper.getUserById(complaint.getSubmittedById());
            if (submitter != null) {
                tvSubmittedBy.setText(submitter.getFullName());
            }
        }
        
        // Load assigned to user
        if (complaint.getAssignedToId() != null) {
            labelAssignedTo.setVisibility(View.VISIBLE);
            tvAssignedTo.setVisibility(View.VISIBLE);
            User assignee = dbHelper.getUserById(complaint.getAssignedToId());
            if (assignee != null) {
                tvAssignedTo.setText(assignee.getFullName());
            }
        }
        
        // Format date
        String formattedDate = formatTimestamp(complaint.getCreatedAt());
        tvCreatedAt.setText("Created: " + formattedDate);
    }
    
    /**
     * Setup UI based on user role
     */
    private void setupRoleBasedUI() {
        if (userRole == User.Role.OFFICIAL || userRole == User.Role.ADMIN) {
            // Show action buttons for officials and admins
            layoutActions.setVisibility(View.VISIBLE);
            labelAssignedTo.setVisibility(View.VISIBLE);
            tvAssignedTo.setVisibility(View.VISIBLE);
        } else {
            // Hide action buttons for citizens
            layoutActions.setVisibility(View.GONE);
        }
    }
    
    /**
     * Setup click listeners
     */
    private void setupListeners() {
        btnUpdateStatus.setOnClickListener(v -> showStatusUpdateDialog());
        btnAssign.setOnClickListener(v -> showAssignDialog());
        btnAddComment.setOnClickListener(v -> {
            Toast.makeText(this, "Comment feature coming soon", Toast.LENGTH_SHORT).show();
        });
    }
    
    /**
     * Show dialog to update complaint status
     */
    private void showStatusUpdateDialog() {
        String[] statuses = {"SUBMITTED", "UNDER_REVIEW", "IN_PROGRESS", "RESOLVED", "CLOSED", "REJECTED"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Update Status");
        builder.setItems(statuses, (dialog, which) -> {
            Complaint.Status newStatus = Complaint.Status.values()[which];
            updateComplaintStatus(newStatus);
        });
        builder.show();
    }
    
    /**
     * Update complaint status
     */
    private void updateComplaintStatus(Complaint.Status newStatus) {
        int result = dbHelper.updateComplaintStatus(complaintId, newStatus);
        
        if (result > 0) {
            Toast.makeText(this, "Status updated successfully", Toast.LENGTH_SHORT).show();
            complaint.setStatus(newStatus);
            tvStatus.setText(newStatus.name());
            tvStatus.setTextColor(getStatusColor(newStatus));
        } else {
            Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Show dialog to assign complaint to official
     */
    private void showAssignDialog() {
        List<User> officials = dbHelper.getAllOfficials();
        
        if (officials.isEmpty()) {
            Toast.makeText(this, "No officials available", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String[] officialNames = new String[officials.size()];
        for (int i = 0; i < officials.size(); i++) {
            officialNames[i] = officials.get(i).getFullName() + " (" + officials.get(i).getDepartment() + ")";
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Assign to Official");
        builder.setItems(officialNames, (dialog, which) -> {
            User selectedOfficial = officials.get(which);
            assignComplaint(selectedOfficial.getId(), selectedOfficial.getFullName());
        });
        builder.show();
    }
    
    /**
     * Assign complaint to official
     */
    private void assignComplaint(String officialId, String officialName) {
        int result = dbHelper.assignComplaint(complaintId, officialId);
        
        if (result > 0) {
            Toast.makeText(this, "Complaint assigned successfully", Toast.LENGTH_SHORT).show();
            complaint.setAssignedToId(officialId);
            tvAssignedTo.setText(officialName);
            tvAssignedTo.setVisibility(View.VISIBLE);
            labelAssignedTo.setVisibility(View.VISIBLE);
            
            // Update status to UNDER_REVIEW
            tvStatus.setText(Complaint.Status.UNDER_REVIEW.name());
            tvStatus.setTextColor(getStatusColor(Complaint.Status.UNDER_REVIEW));
        } else {
            Toast.makeText(this, "Failed to assign complaint", Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Format timestamp to readable date
     */
    private String formatTimestamp(String timestamp) {
        try {
            long time = Long.parseLong(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());
            return sdf.format(new Date(time));
        } catch (Exception e) {
            return "Unknown date";
        }
    }
    
    /**
     * Get color for status
     */
    private int getStatusColor(Complaint.Status status) {
        switch (status) {
            case SUBMITTED:
                return Color.parseColor("#2196F3");
            case UNDER_REVIEW:
                return Color.parseColor("#FF9800");
            case IN_PROGRESS:
                return Color.parseColor("#FFC107");
            case RESOLVED:
                return Color.parseColor("#4CAF50");
            case CLOSED:
                return Color.parseColor("#9E9E9E");
            case REJECTED:
                return Color.parseColor("#F44336");
            default:
                return Color.parseColor("#757575");
        }
    }
    
    /**
     * Get color for priority
     */
    private int getPriorityColor(Complaint.Priority priority) {
        switch (priority) {
            case LOW:
                return Color.parseColor("#4CAF50");
            case MEDIUM:
                return Color.parseColor("#FFC107");
            case HIGH:
                return Color.parseColor("#FF9800");
            case URGENT:
                return Color.parseColor("#F44336");
            default:
                return Color.parseColor("#757575");
        }
    }
}

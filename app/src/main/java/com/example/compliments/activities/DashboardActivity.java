package com.example.compliments.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.compliments.R;
import com.example.compliments.adapters.ComplaintAdapter;
import com.example.compliments.database.DatabaseHelper;
import com.example.compliments.models.Category;
import com.example.compliments.models.Complaint;
import com.example.compliments.models.User;
import com.example.compliments.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * DashboardActivity - Main screen after login
 * Shows statistics and recent complaints based on user role
 */
public class DashboardActivity extends AppCompatActivity {
    
    private MaterialToolbar toolbar;
    private TextView tvWelcome, tvRole, tvTotalCount, tvPendingCount, 
                     tvResolvedCount, tvInProgressCount;
    private RecyclerView rvComplaints;
    private FloatingActionButton fabCreateComplaint;
    
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ComplaintAdapter adapter;
    
    private String userId;
    private User.Role userRole;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        
        initializeViews();
        initializeDatabase();
        loadUserData();
        setupRecyclerView();
        setupListeners();
        loadDashboardData();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data when returning to dashboard
        loadDashboardData();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvRole = findViewById(R.id.tvRole);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvResolvedCount = findViewById(R.id.tvResolvedCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);
        rvComplaints = findViewById(R.id.rvComplaints);
        fabCreateComplaint = findViewById(R.id.fabCreateComplaint);
        
        setSupportActionBar(toolbar);
    }
    
    /**
     * Initialize database and session
     */
    private void initializeDatabase() {
        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);
    }
    
    /**
     * Load current user data from session
     */
    private void loadUserData() {
        userId = sessionManager.getUserId();
        userRole = sessionManager.getUserRole();
        String userName = sessionManager.getUserName();
        
        tvWelcome.setText("Welcome, " + userName);
        tvRole.setText(userRole.name());
        
        // Hide FAB for officials (they don't create complaints)
        if (userRole == User.Role.OFFICIAL || userRole == User.Role.ADMIN) {
            fabCreateComplaint.hide();
        }
    }
    
    /**
     * Setup RecyclerView
     */
    private void setupRecyclerView() {
        rvComplaints.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ComplaintAdapter(this, new ArrayList<>());
        rvComplaints.setAdapter(adapter);
    }
    
    /**
     * Setup click listeners
     */
    private void setupListeners() {
        fabCreateComplaint.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, CreateComplaintActivity.class));
        });
    }
    
    /**
     * Load dashboard data based on user role
     */
    private void loadDashboardData() {
        List<Complaint> complaints;
        
        if (userRole == User.Role.CITIZEN) {
            // Load citizen's complaints
            complaints = dbHelper.getComplaintsByUserId(userId);
            loadCitizenStatistics();
        } else if (userRole == User.Role.OFFICIAL) {
            // Load assigned complaints
            complaints = dbHelper.getComplaintsByAssignedTo(userId);
            loadOfficialStatistics();
        } else {
            // Admin - load all complaints
            complaints = dbHelper.getAllComplaints();
            loadAdminStatistics();
        }
        
        // Enrich complaints with category names
        enrichComplaintsWithCategoryNames(complaints);
        
        // Update RecyclerView
        adapter.updateData(complaints);
    }
    
    /**
     * Load statistics for citizen
     */
    private void loadCitizenStatistics() {
        List<Complaint> allComplaints = dbHelper.getComplaintsByUserId(userId);
        
        int total = allComplaints.size();
        int pending = 0;
        int resolved = 0;
        int inProgress = 0;
        
        for (Complaint complaint : allComplaints) {
            if (complaint.getStatus() == Complaint.Status.SUBMITTED || 
                complaint.getStatus() == Complaint.Status.UNDER_REVIEW) {
                pending++;
            } else if (complaint.getStatus() == Complaint.Status.RESOLVED || 
                       complaint.getStatus() == Complaint.Status.CLOSED) {
                resolved++;
            } else if (complaint.getStatus() == Complaint.Status.IN_PROGRESS) {
                inProgress++;
            }
        }
        
        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvResolvedCount.setText(String.valueOf(resolved));
        tvInProgressCount.setText(String.valueOf(inProgress));
    }
    
    /**
     * Load statistics for official
     */
    private void loadOfficialStatistics() {
        List<Complaint> assignedComplaints = dbHelper.getComplaintsByAssignedTo(userId);
        
        int total = assignedComplaints.size();
        int pending = 0;
        int resolved = 0;
        int inProgress = 0;
        
        for (Complaint complaint : assignedComplaints) {
            if (complaint.getStatus() == Complaint.Status.SUBMITTED || 
                complaint.getStatus() == Complaint.Status.UNDER_REVIEW) {
                pending++;
            } else if (complaint.getStatus() == Complaint.Status.RESOLVED || 
                       complaint.getStatus() == Complaint.Status.CLOSED) {
                resolved++;
            } else if (complaint.getStatus() == Complaint.Status.IN_PROGRESS) {
                inProgress++;
            }
        }
        
        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvResolvedCount.setText(String.valueOf(resolved));
        tvInProgressCount.setText(String.valueOf(inProgress));
    }
    
    /**
     * Load statistics for admin
     */
    private void loadAdminStatistics() {
        List<Complaint> allComplaints = dbHelper.getAllComplaints();
        
        int total = allComplaints.size();
        int pending = 0;
        int resolved = 0;
        int inProgress = 0;
        
        for (Complaint complaint : allComplaints) {
            if (complaint.getStatus() == Complaint.Status.SUBMITTED || 
                complaint.getStatus() == Complaint.Status.UNDER_REVIEW) {
                pending++;
            } else if (complaint.getStatus() == Complaint.Status.RESOLVED || 
                       complaint.getStatus() == Complaint.Status.CLOSED) {
                resolved++;
            } else if (complaint.getStatus() == Complaint.Status.IN_PROGRESS) {
                inProgress++;
            }
        }
        
        tvTotalCount.setText(String.valueOf(total));
        tvPendingCount.setText(String.valueOf(pending));
        tvResolvedCount.setText(String.valueOf(resolved));
        tvInProgressCount.setText(String.valueOf(inProgress));
    }
    
    /**
     * Enrich complaints with category names
     */
    private void enrichComplaintsWithCategoryNames(List<Complaint> complaints) {
        for (Complaint complaint : complaints) {
            if (complaint.getCategoryId() != null) {
                Category category = dbHelper.getCategoryById(complaint.getCategoryId());
                if (category != null) {
                    complaint.setCategoryName(category.getName());
                }
            }
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    /**
     * Logout user and clear session
     */
    private void logout() {
        sessionManager.logoutUser();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

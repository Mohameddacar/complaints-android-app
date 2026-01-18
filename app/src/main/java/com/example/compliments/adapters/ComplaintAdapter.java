package com.example.compliments.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.compliments.R;
import com.example.compliments.activities.ComplaintDetailsActivity;
import com.example.compliments.models.Complaint;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ComplaintAdapter - RecyclerView adapter for displaying complaints
 * Handles complaint list display with click navigation
 */
public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {
    
    private Context context;
    private List<Complaint> complaints;
    
    public ComplaintAdapter(Context context, List<Complaint> complaints) {
        this.context = context;
        this.complaints = complaints;
    }
    
    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_complaint, parent, false);
        return new ComplaintViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        Complaint complaint = complaints.get(position);
        
        // Set data
        holder.tvTitle.setText(complaint.getTitle());
        holder.tvReferenceNumber.setText(complaint.getReferenceNumber());
        holder.tvDescription.setText(complaint.getDescription());
        holder.tvStatus.setText(complaint.getStatus().name());
        holder.tvPriority.setText("Priority: " + complaint.getPriority().name());
        
        // Set category if available
        if (complaint.getCategoryName() != null) {
            holder.tvCategory.setText("Category: " + complaint.getCategoryName());
        }
        
        // Format and set date
        String formattedDate = formatTimestamp(complaint.getCreatedAt());
        holder.tvDate.setText(formattedDate);
        
        // Set status badge color
        int statusColor = getStatusColor(complaint.getStatus());
        holder.tvStatus.setBackgroundColor(statusColor);
        
        // Set priority color
        int priorityColor = getPriorityColor(complaint.getPriority());
        holder.tvPriority.setTextColor(priorityColor);
        
        // Click listener to open details
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ComplaintDetailsActivity.class);
            intent.putExtra("COMPLAINT_ID", complaint.getId());
            context.startActivity(intent);
        });
    }
    
    @Override
    public int getItemCount() {
        return complaints.size();
    }
    
    /**
     * Update adapter data
     */
    public void updateData(List<Complaint> newComplaints) {
        this.complaints = newComplaints;
        notifyDataSetChanged();
    }
    
    /**
     * Format timestamp to readable date
     */
    private String formatTimestamp(String timestamp) {
        try {
            long time = Long.parseLong(timestamp);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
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
                return Color.parseColor("#2196F3"); // Blue
            case UNDER_REVIEW:
                return Color.parseColor("#FF9800"); // Orange
            case IN_PROGRESS:
                return Color.parseColor("#FFC107"); // Amber
            case RESOLVED:
                return Color.parseColor("#4CAF50"); // Green
            case CLOSED:
                return Color.parseColor("#9E9E9E"); // Grey
            case REJECTED:
                return Color.parseColor("#F44336"); // Red
            default:
                return Color.parseColor("#757575"); // Default Grey
        }
    }
    
    /**
     * Get color for priority
     */
    private int getPriorityColor(Complaint.Priority priority) {
        switch (priority) {
            case LOW:
                return Color.parseColor("#4CAF50"); // Green
            case MEDIUM:
                return Color.parseColor("#FFC107"); // Amber
            case HIGH:
                return Color.parseColor("#FF9800"); // Orange
            case URGENT:
                return Color.parseColor("#F44336"); // Red
            default:
                return Color.parseColor("#757575"); // Default Grey
        }
    }
    
    /**
     * ViewHolder class
     */
    static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvReferenceNumber, tvDescription, tvCategory, 
                 tvPriority, tvStatus, tvDate;
        
        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvReferenceNumber = itemView.findViewById(R.id.tvReferenceNumber);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}

package com.example.compliments.models;

import java.util.UUID;

/**
 * Complaint Model Class
 * Represents a citizen's complaint with status tracking
 * Aligned with SQLite 'complaints' table schema
 */
public class Complaint {
    
    // Status Enum
    public enum Status {
        SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, CLOSED, REJECTED
    }
    
    // Priority Enum
    public enum Priority {
        LOW, MEDIUM, HIGH, URGENT
    }
    
    // Fields
    private String id;
    private String title;
    private String description;
    private String location;
    private Double latitude;
    private Double longitude;
    private Status status;
    private Priority priority;
    private String imageUrl;
    private String referenceNumber;
    private String submittedById;
    private String categoryId;
    private String assignedToId;
    private String createdAt;
    private String updatedAt;
    
    // Additional fields for display (not in DB)
    private String categoryName;
    private String submittedByName;
    private String assignedToName;
    
    // Constructors
    public Complaint() {
        this.id = UUID.randomUUID().toString();
        this.status = Status.SUBMITTED;
        this.priority = Priority.MEDIUM;
        this.referenceNumber = generateReferenceNumber();
    }
    
    public Complaint(String title, String description, String location, 
                     String categoryId, String submittedById, Priority priority) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.description = description;
        this.location = location;
        this.categoryId = categoryId;
        this.submittedById = submittedById;
        this.priority = priority;
        this.status = Status.SUBMITTED;
        this.referenceNumber = generateReferenceNumber();
        this.createdAt = getCurrentTimestamp();
        this.updatedAt = getCurrentTimestamp();
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getReferenceNumber() {
        return referenceNumber;
    }
    
    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }
    
    public String getSubmittedById() {
        return submittedById;
    }
    
    public void setSubmittedById(String submittedById) {
        this.submittedById = submittedById;
    }
    
    public String getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
    
    public String getAssignedToId() {
        return assignedToId;
    }
    
    public void setAssignedToId(String assignedToId) {
        this.assignedToId = assignedToId;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public String getCategoryName() {
        return categoryName;
    }
    
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    public String getSubmittedByName() {
        return submittedByName;
    }
    
    public void setSubmittedByName(String submittedByName) {
        this.submittedByName = submittedByName;
    }
    
    public String getAssignedToName() {
        return assignedToName;
    }
    
    public void setAssignedToName(String assignedToName) {
        this.assignedToName = assignedToName;
    }
    
    // Utility Methods
    private String getCurrentTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }
    
    /**
     * Generates a unique reference number for the complaint
     * Format: CMP-YYYYMMDD-XXXX
     */
    private String generateReferenceNumber() {
        long timestamp = System.currentTimeMillis();
        String dateStr = new java.text.SimpleDateFormat("yyyyMMdd").format(new java.util.Date(timestamp));
        String randomStr = String.format("%04d", (int)(Math.random() * 10000));
        return "CMP-" + dateStr + "-" + randomStr;
    }
    
    /**
     * Get status color for UI display
     */
    public int getStatusColor() {
        switch (status) {
            case SUBMITTED:
                return 0xFF2196F3; // Blue
            case UNDER_REVIEW:
                return 0xFFFF9800; // Orange
            case IN_PROGRESS:
                return 0xFFFFC107; // Amber
            case RESOLVED:
                return 0xFF4CAF50; // Green
            case CLOSED:
                return 0xFF9E9E9E; // Grey
            case REJECTED:
                return 0xFFF44336; // Red
            default:
                return 0xFF757575; // Default Grey
        }
    }
    
    /**
     * Get priority color for UI display
     */
    public int getPriorityColor() {
        switch (priority) {
            case LOW:
                return 0xFF4CAF50; // Green
            case MEDIUM:
                return 0xFFFFC107; // Amber
            case HIGH:
                return 0xFFFF9800; // Orange
            case URGENT:
                return 0xFFF44336; // Red
            default:
                return 0xFF757575; // Default Grey
        }
    }
    
    @Override
    public String toString() {
        return "Complaint{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                ", referenceNumber='" + referenceNumber + '\'' +
                '}';
    }
}

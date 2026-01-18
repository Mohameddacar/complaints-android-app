package com.example.compliments.models;

import java.util.UUID;

/**
 * Comment Model Class
 * Represents comments on complaints (public or internal)
 * Aligned with SQLite 'comments' table schema
 */
public class Comment {
    
    // Fields
    private String id;
    private String content;
    private boolean isInternal; // Internal comments visible only to officials
    private String complaintId;
    private String authorId;
    private String createdAt;
    private String updatedAt;
    
    // Additional fields for display (not in DB)
    private String authorName;
    
    // Constructors
    public Comment() {
        this.id = UUID.randomUUID().toString();
        this.isInternal = false;
    }
    
    public Comment(String content, boolean isInternal, String complaintId, String authorId) {
        this.id = UUID.randomUUID().toString();
        this.content = content;
        this.isInternal = isInternal;
        this.complaintId = complaintId;
        this.authorId = authorId;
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
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public boolean isInternal() {
        return isInternal;
    }
    
    public void setInternal(boolean internal) {
        isInternal = internal;
    }
    
    public String getComplaintId() {
        return complaintId;
    }
    
    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }
    
    public String getAuthorId() {
        return authorId;
    }
    
    public void setAuthorId(String authorId) {
        this.authorId = authorId;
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
    
    public String getAuthorName() {
        return authorName;
    }
    
    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }
    
    // Utility Methods
    private String getCurrentTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }
    
    @Override
    public String toString() {
        return "Comment{" +
                "id='" + id + '\'' +
                ", content='" + content + '\'' +
                ", isInternal=" + isInternal +
                ", authorName='" + authorName + '\'' +
                '}';
    }
}

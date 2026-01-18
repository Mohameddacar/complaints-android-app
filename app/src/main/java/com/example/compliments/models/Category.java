package com.example.compliments.models;

import java.util.UUID;

/**
 * Category Model Class
 * Represents complaint categories (e.g., Road, Water, Electricity)
 * Aligned with SQLite 'categories' table schema
 */
public class Category {
    
    // Fields
    private String id;
    private String name;
    private String description;
    private String createdAt;
    private String updatedAt;
    
    // Constructors
    public Category() {
        this.id = UUID.randomUUID().toString();
    }
    
    public Category(String name, String description) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    // Utility Methods
    private String getCurrentTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }
    
    @Override
    public String toString() {
        return name; // For Spinner display
    }
}

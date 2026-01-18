package com.example.compliments.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.compliments.models.Category;
import com.example.compliments.models.Comment;
import com.example.compliments.models.Complaint;
import com.example.compliments.models.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - SQLite Database Management
 * Handles all CRUD operations for Users, Categories, Complaints, and Comments
 * Implements password hashing and data validation
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    
    private static final String TAG = "DatabaseHelper";
    
    // Database Info
    private static final String DATABASE_NAME = "complaint_system.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_COMPLAINTS = "complaints";
    private static final String TABLE_COMMENTS = "comments";
    
    // Common Column Names
    private static final String KEY_ID = "id";
    private static final String KEY_CREATED_AT = "created_at";
    private static final String KEY_UPDATED_AT = "updated_at";
    
    // Users Table Columns
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_PHONE_NUMBER = "phone_number";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_ROLE = "role";
    private static final String KEY_DEPARTMENT = "department";
    
    // Categories Table Columns
    private static final String KEY_NAME = "name";
    private static final String KEY_DESCRIPTION = "description";
    
    // Complaints Table Columns
    private static final String KEY_TITLE = "title";
    private static final String KEY_LOCATION = "location";
    private static final String KEY_LATITUDE = "latitude";
    private static final String KEY_LONGITUDE = "longitude";
    private static final String KEY_STATUS = "status";
    private static final String KEY_PRIORITY = "priority";
    private static final String KEY_IMAGE_URL = "image_url";
    private static final String KEY_REFERENCE_NUMBER = "reference_number";
    private static final String KEY_SUBMITTED_BY_ID = "submitted_by_id";
    private static final String KEY_CATEGORY_ID = "category_id";
    private static final String KEY_ASSIGNED_TO_ID = "assigned_to_id";
    
    // Comments Table Columns
    private static final String KEY_CONTENT = "content";
    private static final String KEY_IS_INTERNAL = "is_internal";
    private static final String KEY_COMPLAINT_ID = "complaint_id";
    private static final String KEY_AUTHOR_ID = "author_id";
    
    // Singleton Instance
    private static DatabaseHelper instance;
    
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }
    
    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_FULL_NAME + " TEXT NOT NULL,"
                + KEY_EMAIL + " TEXT UNIQUE NOT NULL,"
                + KEY_PASSWORD + " TEXT NOT NULL,"
                + KEY_PHONE_NUMBER + " TEXT,"
                + KEY_ADDRESS + " TEXT,"
                + KEY_ROLE + " TEXT CHECK(" + KEY_ROLE + " IN ('CITIZEN','OFFICIAL','ADMIN')) DEFAULT 'CITIZEN',"
                + KEY_DEPARTMENT + " TEXT,"
                + KEY_CREATED_AT + " TEXT,"
                + KEY_UPDATED_AT + " TEXT"
                + ")";
        
        // Create Categories Table
        String CREATE_CATEGORIES_TABLE = "CREATE TABLE " + TABLE_CATEGORIES + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_NAME + " TEXT UNIQUE NOT NULL,"
                + KEY_DESCRIPTION + " TEXT,"
                + KEY_CREATED_AT + " TEXT,"
                + KEY_UPDATED_AT + " TEXT"
                + ")";
        
        // Create Complaints Table
        String CREATE_COMPLAINTS_TABLE = "CREATE TABLE " + TABLE_COMPLAINTS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_TITLE + " TEXT NOT NULL,"
                + KEY_DESCRIPTION + " TEXT NOT NULL,"
                + KEY_LOCATION + " TEXT,"
                + KEY_LATITUDE + " REAL,"
                + KEY_LONGITUDE + " REAL,"
                + KEY_STATUS + " TEXT CHECK(" + KEY_STATUS + " IN ('SUBMITTED','UNDER_REVIEW','IN_PROGRESS','RESOLVED','CLOSED','REJECTED')) DEFAULT 'SUBMITTED',"
                + KEY_PRIORITY + " TEXT CHECK(" + KEY_PRIORITY + " IN ('LOW','MEDIUM','HIGH','URGENT')) DEFAULT 'MEDIUM',"
                + KEY_IMAGE_URL + " TEXT,"
                + KEY_REFERENCE_NUMBER + " TEXT UNIQUE,"
                + KEY_SUBMITTED_BY_ID + " TEXT,"
                + KEY_CATEGORY_ID + " TEXT,"
                + KEY_ASSIGNED_TO_ID + " TEXT,"
                + KEY_CREATED_AT + " TEXT,"
                + KEY_UPDATED_AT + " TEXT,"
                + "FOREIGN KEY(" + KEY_SUBMITTED_BY_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_ASSIGNED_TO_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + ")"
                + ")";
        
        // Create Comments Table
        String CREATE_COMMENTS_TABLE = "CREATE TABLE " + TABLE_COMMENTS + "("
                + KEY_ID + " TEXT PRIMARY KEY,"
                + KEY_CONTENT + " TEXT NOT NULL,"
                + KEY_IS_INTERNAL + " INTEGER DEFAULT 0,"
                + KEY_COMPLAINT_ID + " TEXT,"
                + KEY_AUTHOR_ID + " TEXT,"
                + KEY_CREATED_AT + " TEXT,"
                + KEY_UPDATED_AT + " TEXT,"
                + "FOREIGN KEY(" + KEY_COMPLAINT_ID + ") REFERENCES " + TABLE_COMPLAINTS + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_AUTHOR_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_ID + ")"
                + ")";
        
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_CATEGORIES_TABLE);
        db.execSQL(CREATE_COMPLAINTS_TABLE);
        db.execSQL(CREATE_COMMENTS_TABLE);
        
        Log.d(TAG, "Database tables created successfully");
        
        // Insert default data
        insertDefaultData(db);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMPLAINTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
    
    /**
     * Insert default categories and admin user
     */
    private void insertDefaultData(SQLiteDatabase db) {
        // Default Categories
        String[] categories = {
            "Road & Infrastructure", "Water Supply", "Electricity", 
            "Sanitation", "Street Lighting", "Drainage", 
            "Public Transport", "Waste Management", "Parks & Recreation", "Other"
        };
        
        for (String categoryName : categories) {
            Category category = new Category(categoryName, "Default category for " + categoryName);
            ContentValues values = new ContentValues();
            values.put(KEY_ID, category.getId());
            values.put(KEY_NAME, category.getName());
            values.put(KEY_DESCRIPTION, category.getDescription());
            values.put(KEY_CREATED_AT, category.getCreatedAt());
            values.put(KEY_UPDATED_AT, category.getUpdatedAt());
            db.insert(TABLE_CATEGORIES, null, values);
        }
        
        // Default Admin User
        User admin = new User("System Admin", "admin@complaint.gov", 
                             hashPassword("admin123"), "1234567890", 
                             "Government Office", User.Role.ADMIN, "Administration");
        ContentValues adminValues = new ContentValues();
        adminValues.put(KEY_ID, admin.getId());
        adminValues.put(KEY_FULL_NAME, admin.getFullName());
        adminValues.put(KEY_EMAIL, admin.getEmail());
        adminValues.put(KEY_PASSWORD, admin.getPassword());
        adminValues.put(KEY_PHONE_NUMBER, admin.getPhoneNumber());
        adminValues.put(KEY_ADDRESS, admin.getAddress());
        adminValues.put(KEY_ROLE, admin.getRole().name());
        adminValues.put(KEY_DEPARTMENT, admin.getDepartment());
        adminValues.put(KEY_CREATED_AT, admin.getCreatedAt());
        adminValues.put(KEY_UPDATED_AT, admin.getUpdatedAt());
        db.insert(TABLE_USERS, null, adminValues);
        
        // Default Official User
        User official = new User("John Official", "official@complaint.gov", 
                                hashPassword("official123"), "9876543210", 
                                "City Hall", User.Role.OFFICIAL, "Public Works");
        ContentValues officialValues = new ContentValues();
        officialValues.put(KEY_ID, official.getId());
        officialValues.put(KEY_FULL_NAME, official.getFullName());
        officialValues.put(KEY_EMAIL, official.getEmail());
        officialValues.put(KEY_PASSWORD, official.getPassword());
        officialValues.put(KEY_PHONE_NUMBER, official.getPhoneNumber());
        officialValues.put(KEY_ADDRESS, official.getAddress());
        officialValues.put(KEY_ROLE, official.getRole().name());
        officialValues.put(KEY_DEPARTMENT, official.getDepartment());
        officialValues.put(KEY_CREATED_AT, official.getCreatedAt());
        officialValues.put(KEY_UPDATED_AT, official.getUpdatedAt());
        db.insert(TABLE_USERS, null, officialValues);
        
        Log.d(TAG, "Default data inserted successfully");
    }
    
    // ==================== USER CRUD OPERATIONS ====================
    
    /**
     * Register a new user
     */
    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_ID, user.getId());
        values.put(KEY_FULL_NAME, user.getFullName());
        values.put(KEY_EMAIL, user.getEmail());
        values.put(KEY_PASSWORD, hashPassword(user.getPassword())); // Hash password
        values.put(KEY_PHONE_NUMBER, user.getPhoneNumber());
        values.put(KEY_ADDRESS, user.getAddress());
        values.put(KEY_ROLE, user.getRole().name());
        values.put(KEY_DEPARTMENT, user.getDepartment());
        values.put(KEY_CREATED_AT, user.getCreatedAt());
        values.put(KEY_UPDATED_AT, user.getUpdatedAt());
        
        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        
        Log.d(TAG, "User registered: " + user.getEmail());
        return result;
    }
    
    /**
     * Login user - validate credentials
     */
    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        String hashedPassword = hashPassword(password);
        
        Cursor cursor = db.query(TABLE_USERS,
                null,
                KEY_EMAIL + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{email, hashedPassword},
                null, null, null);
        
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
            cursor.close();
        }
        
        db.close();
        
        if (user != null) {
            Log.d(TAG, "User logged in: " + email);
        } else {
            Log.d(TAG, "Login failed for: " + email);
        }
        
        return user;
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(String userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_USERS,
                null,
                KEY_ID + "=?",
                new String[]{userId},
                null, null, null);
        
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = cursorToUser(cursor);
            cursor.close();
        }
        
        db.close();
        return user;
    }
    
    /**
     * Get all officials for assignment
     */
    public List<User> getAllOfficials() {
        List<User> officials = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_USERS,
                null,
                KEY_ROLE + "=?",
                new String[]{"OFFICIAL"},
                null, null, KEY_FULL_NAME + " ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                officials.add(cursorToUser(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return officials;
    }
    
    /**
     * Check if email already exists
     */
    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID},
                KEY_EMAIL + "=?",
                new String[]{email},
                null, null, null);
        
        boolean exists = cursor != null && cursor.getCount() > 0;
        
        if (cursor != null) {
            cursor.close();
        }
        
        db.close();
        return exists;
    }
    
    // ==================== CATEGORY CRUD OPERATIONS ====================
    
    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_CATEGORIES,
                null, null, null, null, null,
                KEY_NAME + " ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                categories.add(cursorToCategory(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return categories;
    }
    
    /**
     * Get category by ID
     */
    public Category getCategoryById(String categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_CATEGORIES,
                null,
                KEY_ID + "=?",
                new String[]{categoryId},
                null, null, null);
        
        Category category = null;
        if (cursor != null && cursor.moveToFirst()) {
            category = cursorToCategory(cursor);
            cursor.close();
        }
        
        db.close();
        return category;
    }
    
    // ==================== COMPLAINT CRUD OPERATIONS ====================
    
    /**
     * Create a new complaint
     */
    public long createComplaint(Complaint complaint) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_ID, complaint.getId());
        values.put(KEY_TITLE, complaint.getTitle());
        values.put(KEY_DESCRIPTION, complaint.getDescription());
        values.put(KEY_LOCATION, complaint.getLocation());
        values.put(KEY_LATITUDE, complaint.getLatitude());
        values.put(KEY_LONGITUDE, complaint.getLongitude());
        values.put(KEY_STATUS, complaint.getStatus().name());
        values.put(KEY_PRIORITY, complaint.getPriority().name());
        values.put(KEY_IMAGE_URL, complaint.getImageUrl());
        values.put(KEY_REFERENCE_NUMBER, complaint.getReferenceNumber());
        values.put(KEY_SUBMITTED_BY_ID, complaint.getSubmittedById());
        values.put(KEY_CATEGORY_ID, complaint.getCategoryId());
        values.put(KEY_ASSIGNED_TO_ID, complaint.getAssignedToId());
        values.put(KEY_CREATED_AT, complaint.getCreatedAt());
        values.put(KEY_UPDATED_AT, complaint.getUpdatedAt());
        
        long result = db.insert(TABLE_COMPLAINTS, null, values);
        db.close();
        
        Log.d(TAG, "Complaint created: " + complaint.getReferenceNumber());
        return result;
    }
    
    /**
     * Get all complaints by user ID
     */
    public List<Complaint> getComplaintsByUserId(String userId) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                KEY_SUBMITTED_BY_ID + "=?",
                new String[]{userId},
                null, null,
                KEY_CREATED_AT + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return complaints;
    }
    
    /**
     * Get all complaints assigned to an official
     */
    public List<Complaint> getComplaintsByAssignedTo(String officialId) {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                KEY_ASSIGNED_TO_ID + "=?",
                new String[]{officialId},
                null, null,
                KEY_CREATED_AT + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return complaints;
    }
    
    /**
     * Get all complaints (for admin)
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null, null, null, null, null,
                KEY_CREATED_AT + " DESC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                complaints.add(cursorToComplaint(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return complaints;
    }
    
    /**
     * Get complaint by ID
     */
    public Complaint getComplaintById(String complaintId) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                null,
                KEY_ID + "=?",
                new String[]{complaintId},
                null, null, null);
        
        Complaint complaint = null;
        if (cursor != null && cursor.moveToFirst()) {
            complaint = cursorToComplaint(cursor);
            cursor.close();
        }
        
        db.close();
        return complaint;
    }
    
    /**
     * Update complaint status
     */
    public int updateComplaintStatus(String complaintId, Complaint.Status status) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_STATUS, status.name());
        values.put(KEY_UPDATED_AT, String.valueOf(System.currentTimeMillis()));
        
        int result = db.update(TABLE_COMPLAINTS, values,
                KEY_ID + "=?",
                new String[]{complaintId});
        
        db.close();
        
        Log.d(TAG, "Complaint status updated: " + complaintId + " -> " + status);
        return result;
    }
    
    /**
     * Assign complaint to official
     */
    public int assignComplaint(String complaintId, String officialId) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_ASSIGNED_TO_ID, officialId);
        values.put(KEY_STATUS, Complaint.Status.UNDER_REVIEW.name());
        values.put(KEY_UPDATED_AT, String.valueOf(System.currentTimeMillis()));
        
        int result = db.update(TABLE_COMPLAINTS, values,
                KEY_ID + "=?",
                new String[]{complaintId});
        
        db.close();
        
        Log.d(TAG, "Complaint assigned: " + complaintId + " -> " + officialId);
        return result;
    }
    
    /**
     * Get complaint count by status for a user
     */
    public int getComplaintCountByStatus(String userId, Complaint.Status status) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_COMPLAINTS,
                new String[]{KEY_ID},
                KEY_SUBMITTED_BY_ID + "=? AND " + KEY_STATUS + "=?",
                new String[]{userId, status.name()},
                null, null, null);
        
        int count = cursor != null ? cursor.getCount() : 0;
        
        if (cursor != null) {
            cursor.close();
        }
        
        db.close();
        return count;
    }
    
    // ==================== COMMENT CRUD OPERATIONS ====================
    
    /**
     * Add a comment to a complaint
     */
    public long addComment(Comment comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_ID, comment.getId());
        values.put(KEY_CONTENT, comment.getContent());
        values.put(KEY_IS_INTERNAL, comment.isInternal() ? 1 : 0);
        values.put(KEY_COMPLAINT_ID, comment.getComplaintId());
        values.put(KEY_AUTHOR_ID, comment.getAuthorId());
        values.put(KEY_CREATED_AT, comment.getCreatedAt());
        values.put(KEY_UPDATED_AT, comment.getUpdatedAt());
        
        long result = db.insert(TABLE_COMMENTS, null, values);
        db.close();
        
        Log.d(TAG, "Comment added to complaint: " + comment.getComplaintId());
        return result;
    }
    
    /**
     * Get all comments for a complaint
     */
    public List<Comment> getCommentsByComplaintId(String complaintId, boolean includeInternal) {
        List<Comment> comments = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String selection = KEY_COMPLAINT_ID + "=?";
        if (!includeInternal) {
            selection += " AND " + KEY_IS_INTERNAL + "=0";
        }
        
        Cursor cursor = db.query(TABLE_COMMENTS,
                null,
                selection,
                new String[]{complaintId},
                null, null,
                KEY_CREATED_AT + " ASC");
        
        if (cursor != null && cursor.moveToFirst()) {
            do {
                comments.add(cursorToComment(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        
        db.close();
        return comments;
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Hash password using SHA-256
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return password; // Fallback (not recommended in production)
        }
    }
    
    /**
     * Convert Cursor to User object
     */
    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)));
        user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_FULL_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD)));
        user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE_NUMBER)));
        user.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ADDRESS)));
        user.setRole(User.Role.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ROLE))));
        user.setDepartment(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DEPARTMENT)));
        user.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
        user.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_UPDATED_AT)));
        return user;
    }
    
    /**
     * Convert Cursor to Category object
     */
    private Category cursorToCategory(Cursor cursor) {
        Category category = new Category();
        category.setId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)));
        category.setName(cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)));
        category.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
        category.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
        category.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_UPDATED_AT)));
        return category;
    }
    
    /**
     * Convert Cursor to Complaint object
     */
    private Complaint cursorToComplaint(Cursor cursor) {
        Complaint complaint = new Complaint();
        complaint.setId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)));
        complaint.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
        complaint.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
        complaint.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(KEY_LOCATION)));
        
        int latIndex = cursor.getColumnIndexOrThrow(KEY_LATITUDE);
        if (!cursor.isNull(latIndex)) {
            complaint.setLatitude(cursor.getDouble(latIndex));
        }
        
        int lngIndex = cursor.getColumnIndexOrThrow(KEY_LONGITUDE);
        if (!cursor.isNull(lngIndex)) {
            complaint.setLongitude(cursor.getDouble(lngIndex));
        }
        
        complaint.setStatus(Complaint.Status.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(KEY_STATUS))));
        complaint.setPriority(Complaint.Priority.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PRIORITY))));
        complaint.setImageUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_URL)));
        complaint.setReferenceNumber(cursor.getString(cursor.getColumnIndexOrThrow(KEY_REFERENCE_NUMBER)));
        complaint.setSubmittedById(cursor.getString(cursor.getColumnIndexOrThrow(KEY_SUBMITTED_BY_ID)));
        complaint.setCategoryId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CATEGORY_ID)));
        complaint.setAssignedToId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ASSIGNED_TO_ID)));
        complaint.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
        complaint.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_UPDATED_AT)));
        
        return complaint;
    }
    
    /**
     * Convert Cursor to Comment object
     */
    private Comment cursorToComment(Cursor cursor) {
        Comment comment = new Comment();
        comment.setId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_ID)));
        comment.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
        comment.setInternal(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_IS_INTERNAL)) == 1);
        comment.setComplaintId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_COMPLAINT_ID)));
        comment.setAuthorId(cursor.getString(cursor.getColumnIndexOrThrow(KEY_AUTHOR_ID)));
        comment.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
        comment.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_UPDATED_AT)));
        return comment;
    }
}

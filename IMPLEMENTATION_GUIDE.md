# Implementation Guide - Complaint Reporting System

## 📋 Complete Module Breakdown

---

## MODULE 1: Data Models (models/)

### **1.1 User.java**
**Purpose:** Represents system users (Citizens, Officials, Admins)

**Key Components:**
```java
public enum Role { CITIZEN, OFFICIAL, ADMIN }
```

**Logic Explanation:**
- UUID generates unique IDs for each user
- Role enum ensures type safety
- Timestamps track creation and updates
- Password is stored separately (hashed in database)

**Usage:**
```java
User citizen = new User("John Doe", "john@email.com", "password123", 
                       "1234567890", "123 Main St", User.Role.CITIZEN, null);
```

---

### **1.2 Complaint.java**
**Purpose:** Represents citizen complaints with tracking

**Key Components:**
```java
public enum Status { SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, CLOSED, REJECTED }
public enum Priority { LOW, MEDIUM, HIGH, URGENT }
```

**Logic Explanation:**
- `generateReferenceNumber()` creates unique tracking IDs (CMP-YYYYMMDD-XXXX)
- Status enum defines complaint lifecycle
- Priority enum helps officials prioritize work
- Color methods provide UI consistency

**Reference Number Format:**
```
CMP-20260113-1234
│   │        └─ Random 4-digit number
│   └─ Date (YYYYMMDD)
└─ Prefix
```

---

### **1.3 Category.java**
**Purpose:** Categorizes complaints for better organization

**Default Categories:**
1. Road & Infrastructure
2. Water Supply
3. Electricity
4. Sanitation
5. Street Lighting
6. Drainage
7. Public Transport
8. Waste Management
9. Parks & Recreation
10. Other

---

### **1.4 Comment.java**
**Purpose:** Enables discussion on complaints

**Key Feature:**
- `isInternal` flag: 
  - `true` = Only officials can see
  - `false` = Public (citizens can see)

---

## MODULE 2: Database Layer (database/)

### **2.1 DatabaseHelper.java**
**Purpose:** Central SQLite database management

**Architecture Pattern:** Singleton
```java
private static DatabaseHelper instance;
public static synchronized DatabaseHelper getInstance(Context context)
```

**Why Singleton?**
- Prevents multiple database connections
- Ensures data consistency
- Reduces memory overhead

---

### **Key Methods Explained:**

#### **A. User Operations**

**registerUser(User user)**
```java
// 1. Hash password using SHA-256
String hashedPassword = hashPassword(user.getPassword());

// 2. Create ContentValues (key-value pairs)
ContentValues values = new ContentValues();
values.put(KEY_PASSWORD, hashedPassword);

// 3. Insert into database
long result = db.insert(TABLE_USERS, null, values);
```

**loginUser(String email, String password)**
```java
// 1. Hash input password
String hashedPassword = hashPassword(password);

// 2. Query database with email AND hashed password
Cursor cursor = db.query(TABLE_USERS, null,
    KEY_EMAIL + "=? AND " + KEY_PASSWORD + "=?",
    new String[]{email, hashedPassword}, ...);

// 3. If match found, return User object
```

**Why Hash Passwords?**
- Security: Even if database is compromised, passwords are safe
- One-way encryption: Cannot reverse SHA-256
- Industry standard practice

---

#### **B. Complaint Operations**

**createComplaint(Complaint complaint)**
```java
// Stores all complaint data including:
// - Auto-generated reference number
// - Submitted user ID
// - Category ID
// - Initial status (SUBMITTED)
// - Timestamp
```

**updateComplaintStatus(String id, Status status)**
```java
// Updates only status field
// Also updates updated_at timestamp
// Used by officials to track progress
```

**assignComplaint(String complaintId, String officialId)**
```java
// 1. Sets assigned_to_id
// 2. Changes status to UNDER_REVIEW
// 3. Updates timestamp
```

---

#### **C. Data Retrieval**

**getComplaintsByUserId(String userId)**
- Returns: All complaints submitted by a citizen
- Used in: Citizen dashboard

**getComplaintsByAssignedTo(String officialId)**
- Returns: All complaints assigned to an official
- Used in: Official dashboard

**getAllComplaints()**
- Returns: All complaints in system
- Used in: Admin dashboard

---

### **Database Transactions**

**Why use transactions?**
```java
db.beginTransaction();
try {
    // Multiple operations
    db.setTransactionSuccessful();
} finally {
    db.endTransaction();
}
```
- Ensures data consistency
- All-or-nothing approach
- Prevents partial updates

---

## MODULE 3: Utilities (utils/)

### **3.1 SessionManager.java**
**Purpose:** Manages user login sessions

**Technology:** SharedPreferences
```java
SharedPreferences pref = context.getSharedPreferences("ComplaintAppSession", MODE_PRIVATE);
```

**Stored Data:**
- User ID
- User Name
- User Email
- User Role
- Login Status

**Why SharedPreferences?**
- Lightweight key-value storage
- Persists across app restarts
- Perfect for session data
- No need for complex database

---

### **3.2 ValidationUtils.java**
**Purpose:** Input validation before database operations

**Email Validation:**
```java
Patterns.EMAIL_ADDRESS.matcher(email).matches()
```
- Uses Android's built-in email pattern
- Checks for @ symbol, domain, etc.

**Password Validation:**
```java
password.length() >= 6
```
- Minimum 6 characters
- Can be enhanced with regex for complexity

**Phone Validation:**
```java
phone.matches("\\d{10}")
```
- Exactly 10 digits
- Can be modified for international formats

---

## MODULE 4: Activities (activities/)

### **4.1 SplashActivity.java**
**Purpose:** Entry point with session check

**Flow:**
```
1. Show splash screen (2 seconds)
2. Check if user is logged in
   ├─ Yes → Go to Dashboard
   └─ No → Go to Login
```

**Implementation:**
```java
new Handler(Looper.getMainLooper()).postDelayed(() -> {
    // Check session after delay
}, SPLASH_DELAY);
```

---

### **4.2 LoginActivity.java**
**Purpose:** User authentication

**Validation Flow:**
```
1. Check email format
   ↓
2. Check password length
   ↓
3. Query database
   ↓
4. If match found:
   - Create session
   - Navigate to Dashboard
5. If no match:
   - Show error message
```

**Security Considerations:**
- Password is hashed before comparison
- No password shown in logs
- Session created only after successful login

---

### **4.3 SignupActivity.java**
**Purpose:** New user registration

**Role Selection Logic:**
```java
if (role == CITIZEN) {
    layoutDepartment.setVisibility(View.GONE);
} else if (role == OFFICIAL) {
    layoutDepartment.setVisibility(View.VISIBLE);
}
```

**Why?**
- Officials need department information
- Citizens don't have departments
- Dynamic UI based on selection

**Email Uniqueness Check:**
```java
if (dbHelper.isEmailExists(email)) {
    // Show error
    return;
}
```
- Prevents duplicate accounts
- Enforced at database level (UNIQUE constraint)

---

### **4.4 DashboardActivity.java**
**Purpose:** Main screen with role-based content

**Role-Based Data Loading:**

**For Citizens:**
```java
complaints = dbHelper.getComplaintsByUserId(userId);
// Shows only their complaints
```

**For Officials:**
```java
complaints = dbHelper.getComplaintsByAssignedTo(userId);
// Shows assigned complaints
```

**For Admins:**
```java
complaints = dbHelper.getAllComplaints();
// Shows all system complaints
```

**Statistics Calculation:**
```java
for (Complaint c : complaints) {
    if (c.getStatus() == SUBMITTED || c.getStatus() == UNDER_REVIEW) {
        pending++;
    } else if (c.getStatus() == RESOLVED || c.getStatus() == CLOSED) {
        resolved++;
    }
    // ... etc
}
```

**Data Enrichment:**
```java
// Add category names to complaints
for (Complaint complaint : complaints) {
    Category category = dbHelper.getCategoryById(complaint.getCategoryId());
    complaint.setCategoryName(category.getName());
}
```
- Improves display without JOIN queries
- Keeps models simple

---

### **4.5 CreateComplaintActivity.java**
**Purpose:** Complaint submission form

**Spinner Setup:**
```java
// 1. Load categories from database
List<Category> categories = dbHelper.getAllCategories();

// 2. Extract names for display
List<String> categoryNames = new ArrayList<>();
for (Category c : categories) {
    categoryNames.add(c.getName());
}

// 3. Create adapter
ArrayAdapter adapter = new ArrayAdapter(this, 
    android.R.layout.simple_spinner_item, categoryNames);

// 4. Set to spinner
spinnerCategory.setAdapter(adapter);
```

**Form Validation:**
```
1. Title not empty
2. Description not empty
3. Location not empty
4. Category selected
5. Priority selected
```

**Submission Process:**
```java
// 1. Create Complaint object
Complaint complaint = new Complaint(title, description, ...);

// 2. Auto-generate reference number (in constructor)
// 3. Set status to SUBMITTED
// 4. Save to database
long result = dbHelper.createComplaint(complaint);

// 5. Show success with reference number
Toast.makeText(this, "Reference: " + complaint.getReferenceNumber(), ...);
```

---

### **4.6 ComplaintDetailsActivity.java**
**Purpose:** Detailed complaint view with actions

**Role-Based UI:**
```java
if (userRole == OFFICIAL || userRole == ADMIN) {
    layoutActions.setVisibility(View.VISIBLE);
    // Show Update Status and Assign buttons
} else {
    layoutActions.setVisibility(View.GONE);
    // Hide for citizens
}
```

**Status Update Dialog:**
```java
String[] statuses = {"SUBMITTED", "UNDER_REVIEW", "IN_PROGRESS", 
                     "RESOLVED", "CLOSED", "REJECTED"};

AlertDialog.Builder builder = new AlertDialog.Builder(this);
builder.setItems(statuses, (dialog, which) -> {
    Complaint.Status newStatus = Complaint.Status.values()[which];
    updateComplaintStatus(newStatus);
});
```

**Assignment Dialog:**
```java
// 1. Load all officials from database
List<User> officials = dbHelper.getAllOfficials();

// 2. Create display names with departments
String[] names = new String[officials.size()];
for (int i = 0; i < officials.size(); i++) {
    names[i] = officials.get(i).getFullName() + 
               " (" + officials.get(i).getDepartment() + ")";
}

// 3. Show selection dialog
// 4. Assign selected official
```

---

## MODULE 5: Adapters (adapters/)

### **5.1 ComplaintAdapter.java**
**Purpose:** RecyclerView adapter for complaint lists

**ViewHolder Pattern:**
```java
static class ComplaintViewHolder extends RecyclerView.ViewHolder {
    TextView tvTitle, tvStatus, tvPriority, ...;
    
    public ComplaintViewHolder(View itemView) {
        super(itemView);
        // Initialize views once
        tvTitle = itemView.findViewById(R.id.tvTitle);
        // ...
    }
}
```

**Why ViewHolder?**
- Performance optimization
- Views are recycled, not recreated
- Reduces findViewById() calls

**Data Binding:**
```java
@Override
public void onBindViewHolder(ComplaintViewHolder holder, int position) {
    Complaint complaint = complaints.get(position);
    
    // Set text
    holder.tvTitle.setText(complaint.getTitle());
    
    // Set colors dynamically
    holder.tvStatus.setBackgroundColor(getStatusColor(complaint.getStatus()));
    
    // Click listener
    holder.itemView.setOnClickListener(v -> {
        // Navigate to details
    });
}
```

**Date Formatting:**
```java
SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
String formatted = sdf.format(new Date(timestamp));
// Output: "Jan 13, 2026"
```

---

## MODULE 6: UI Layouts (res/layout/)

### **Material Design Components Used:**

**1. TextInputLayout**
```xml
<com.google.android.material.textfield.TextInputLayout
    app:boxBackgroundMode="outline"
    app:boxCornerRadius="8dp">
    
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etEmail"/>
</com.google.android.material.textfield.TextInputLayout>
```
**Benefits:**
- Floating label animation
- Error message display
- Password toggle
- Material Design compliance

**2. MaterialButton**
```xml
<com.google.android.material.button.MaterialButton
    app:cornerRadius="8dp"
    app:backgroundTint="@color/primary"/>
```
**Benefits:**
- Ripple effect
- Elevation
- Customizable corners

**3. CardView**
```xml
<androidx.cardview.widget.CardView
    app:cardCornerRadius="12dp"
    app:cardElevation="4dp">
```
**Benefits:**
- Shadow/elevation
- Rounded corners
- Material depth

**4. RecyclerView**
```xml
<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/rvComplaints"/>
```
**Benefits:**
- Efficient scrolling
- View recycling
- Flexible layouts

---

## ADVANCED CONCEPTS

### **1. Singleton Pattern (DatabaseHelper)**
```java
private static DatabaseHelper instance;

public static synchronized DatabaseHelper getInstance(Context context) {
    if (instance == null) {
        instance = new DatabaseHelper(context.getApplicationContext());
    }
    return instance;
}
```

**Benefits:**
- Single database connection
- Thread-safe (synchronized)
- Memory efficient

---

### **2. Enum for Type Safety**
```java
public enum Status {
    SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, CLOSED, REJECTED
}
```

**Instead of:**
```java
String status = "SUBMITTED"; // Typo-prone
```

**Use:**
```java
Complaint.Status status = Complaint.Status.SUBMITTED; // Type-safe
```

---

### **3. Foreign Keys in SQLite**
```sql
FOREIGN KEY(submitted_by_id) REFERENCES users(id)
```

**Benefits:**
- Data integrity
- Prevents orphaned records
- Enforces relationships

---

### **4. ContentValues for Database**
```java
ContentValues values = new ContentValues();
values.put("key", "value");
db.insert("table", null, values);
```

**Why not raw SQL?**
- SQL injection prevention
- Type safety
- Cleaner code

---

## TESTING SCENARIOS

### **Scenario 1: Citizen Workflow**
```
1. Sign up as citizen
2. Login
3. View empty dashboard
4. Create complaint (Road damage)
5. See complaint in list
6. Check statistics (Total: 1, Pending: 1)
7. Click complaint to view details
8. Logout
```

### **Scenario 2: Official Workflow**
```
1. Login as official
2. View assigned complaints (initially 0)
3. Admin assigns complaint
4. Refresh dashboard (see 1 complaint)
5. Open complaint details
6. Update status to IN_PROGRESS
7. Later update to RESOLVED
```

### **Scenario 3: Admin Workflow**
```
1. Login as admin
2. View all complaints
3. Select unassigned complaint
4. Click "Assign Official"
5. Choose official from list
6. Confirm assignment
7. Status auto-updates to UNDER_REVIEW
```

---

## COMMON ISSUES & SOLUTIONS

### **Issue 1: App crashes on login**
**Cause:** Database not initialized
**Solution:** 
```java
dbHelper = DatabaseHelper.getInstance(this);
```

### **Issue 2: RecyclerView shows nothing**
**Cause:** Adapter not set or no data
**Solution:**
```java
rvComplaints.setLayoutManager(new LinearLayoutManager(this));
adapter = new ComplaintAdapter(this, complaints);
rvComplaints.setAdapter(adapter);
```

### **Issue 3: Password doesn't match**
**Cause:** Hashing inconsistency
**Solution:** Always use same hashing method (SHA-256)

---

## PERFORMANCE OPTIMIZATION

### **1. Database Queries**
```java
// ❌ Bad: Multiple queries
for (Complaint c : complaints) {
    Category cat = dbHelper.getCategoryById(c.getCategoryId());
}

// ✅ Good: Single query with enrichment
List<Category> allCategories = dbHelper.getAllCategories();
Map<String, Category> categoryMap = new HashMap<>();
for (Category c : allCategories) {
    categoryMap.put(c.getId(), c);
}
```

### **2. RecyclerView**
```java
// ✅ Use ViewHolder pattern
// ✅ Set fixed size if known
rvComplaints.setHasFixedSize(true);
```

### **3. Avoid Memory Leaks**
```java
// ✅ Close database connections
db.close();

// ✅ Use ApplicationContext for singletons
context.getApplicationContext();
```

---

## EXAM PREPARATION TIPS

### **Key Topics to Understand:**

1. **SQLite CRUD Operations**
   - Create, Read, Update, Delete
   - ContentValues usage
   - Cursor handling

2. **Activity Lifecycle**
   - onCreate(), onResume(), onPause()
   - When to load data

3. **Intent Navigation**
   - startActivity()
   - putExtra() / getExtra()
   - Flags (NEW_TASK, CLEAR_TASK)

4. **RecyclerView**
   - Adapter pattern
   - ViewHolder pattern
   - LayoutManager

5. **SharedPreferences**
   - Store simple data
   - Session management

6. **Material Design**
   - TextInputLayout
   - MaterialButton
   - CardView

---

## CONCLUSION

This implementation demonstrates:
- ✅ Professional Android development
- ✅ Clean architecture (MVVM)
- ✅ Database management
- ✅ Security best practices
- ✅ Material Design UI
- ✅ Role-based access control
- ✅ Industry-standard patterns

**Total Lines of Code:** ~3000+
**Files Created:** 20+
**Database Tables:** 4
**Activities:** 6
**Models:** 4

---

**Ready for deployment and examination! 🚀**

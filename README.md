# Complaint Reporting System - Android Application

## 📱 Project Overview

The **Complaint Reporting System** is a professional Android mobile application built with **Java**, **XML**, and **SQLite**. It enables citizens to report public service issues directly to government authorities, supporting **SDG 16: Peace, Justice, and Strong Institutions**.

---

## 🎯 Key Features

### **For Citizens:**
- ✅ Register and login with email/password
- ✅ Submit complaints with title, description, category, priority, and location
- ✅ Track complaint status in real-time
- ✅ View complaint history with reference numbers
- ✅ Dashboard with statistics (Total, Pending, Resolved complaints)

### **For Government Officials:**
- ✅ Login to view assigned complaints
- ✅ Update complaint status (Submitted → Under Review → In Progress → Resolved)
- ✅ View detailed complaint information
- ✅ Dashboard showing assigned complaints statistics

### **For Admins:**
- ✅ View all complaints system-wide
- ✅ Assign complaints to officials
- ✅ Manage users and categories
- ✅ Full system oversight

---

## 🏗️ Architecture

**Pattern:** MVVM (Model-View-ViewModel)

```
com.example.compliments/
├── activities/           # UI Controllers
│   ├── SplashActivity.java
│   ├── LoginActivity.java
│   ├── SignupActivity.java
│   ├── DashboardActivity.java
│   ├── CreateComplaintActivity.java
│   └── ComplaintDetailsActivity.java
├── adapters/            # RecyclerView Adapters
│   └── ComplaintAdapter.java
├── database/            # SQLite Database Layer
│   └── DatabaseHelper.java
├── models/              # Data Models
│   ├── User.java
│   ├── Complaint.java
│   ├── Category.java
│   └── Comment.java
└── utils/               # Utility Classes
    ├── SessionManager.java
    └── ValidationUtils.java
```

---

## 🗄️ Database Schema

### **1. Users Table**
```sql
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,  -- SHA-256 hashed
    phone_number TEXT,
    address TEXT,
    role TEXT CHECK(role IN ('CITIZEN','OFFICIAL','ADMIN')) DEFAULT 'CITIZEN',
    department TEXT,
    created_at TEXT,
    updated_at TEXT
);
```

### **2. Categories Table**
```sql
CREATE TABLE categories (
    id TEXT PRIMARY KEY,
    name TEXT UNIQUE NOT NULL,
    description TEXT,
    created_at TEXT,
    updated_at TEXT
);
```

**Default Categories:**
- Road & Infrastructure
- Water Supply
- Electricity
- Sanitation
- Street Lighting
- Drainage
- Public Transport
- Waste Management
- Parks & Recreation
- Other

### **3. Complaints Table**
```sql
CREATE TABLE complaints (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    location TEXT,
    latitude REAL,
    longitude REAL,
    status TEXT CHECK(status IN ('SUBMITTED','UNDER_REVIEW','IN_PROGRESS','RESOLVED','CLOSED','REJECTED')) DEFAULT 'SUBMITTED',
    priority TEXT CHECK(priority IN ('LOW','MEDIUM','HIGH','URGENT')) DEFAULT 'MEDIUM',
    image_url TEXT,
    reference_number TEXT UNIQUE,  -- Format: CMP-YYYYMMDD-XXXX
    submitted_by_id TEXT,
    category_id TEXT,
    assigned_to_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY(submitted_by_id) REFERENCES users(id),
    FOREIGN KEY(category_id) REFERENCES categories(id),
    FOREIGN KEY(assigned_to_id) REFERENCES users(id)
);
```

### **4. Comments Table**
```sql
CREATE TABLE comments (
    id TEXT PRIMARY KEY,
    content TEXT NOT NULL,
    is_internal INTEGER DEFAULT 0,  -- 0=public, 1=internal
    complaint_id TEXT,
    author_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY(complaint_id) REFERENCES complaints(id),
    FOREIGN KEY(author_id) REFERENCES users(id)
);
```

---

## 🔐 Security Features

1. **Password Hashing:** SHA-256 encryption for all passwords
2. **Role-Based Access Control (RBAC):** 
   - Citizens can only view their own complaints
   - Officials see assigned complaints
   - Admins have full access
3. **Input Validation:** Email, password strength, phone number validation
4. **Session Management:** Secure SharedPreferences-based sessions

---

## 🎨 UI/UX Design

### **Material Design 3 Components:**
- ✅ MaterialToolbar with elevation
- ✅ TextInputLayout with outline boxes
- ✅ MaterialButton with rounded corners
- ✅ CardView with elevation and rounded corners
- ✅ FloatingActionButton for primary actions
- ✅ RecyclerView for efficient list display

### **Color Scheme:**
- **Primary:** #1976D2 (Blue)
- **Accent:** #FF5722 (Deep Orange)
- **Success:** #4CAF50 (Green)
- **Warning:** #FF9800 (Orange)
- **Error:** #F44336 (Red)

### **Status Color Coding:**
- 🔵 SUBMITTED - Blue
- 🟠 UNDER_REVIEW - Orange
- 🟡 IN_PROGRESS - Amber
- 🟢 RESOLVED - Green
- ⚫ CLOSED - Grey
- 🔴 REJECTED - Red

---

## 📊 Key Functionalities

### **1. Authentication Flow**
```
SplashActivity → Check Session
    ├─ Logged In → DashboardActivity
    └─ Not Logged In → LoginActivity
```

### **2. Complaint Lifecycle**
```
SUBMITTED → UNDER_REVIEW → IN_PROGRESS → RESOLVED → CLOSED
                                      ↓
                                  REJECTED
```

### **3. Dashboard Statistics**
- **Total Complaints:** All complaints for the user
- **Pending:** SUBMITTED + UNDER_REVIEW
- **In Progress:** IN_PROGRESS
- **Resolved:** RESOLVED + CLOSED

---

## 🚀 How to Run

### **Prerequisites:**
- Android Studio (Latest version)
- Java 11+
- Android SDK 24+

### **Steps:**
1. **Clone/Open Project:**
   ```bash
   cd "d:\All_Projects Android\compliments"
   ```

2. **Sync Gradle:**
   - Open in Android Studio
   - Wait for Gradle sync to complete

3. **Run on Emulator/Device:**
   - Click "Run" (Shift + F10)
   - Select emulator or connected device

### **Default Test Accounts:**

| Role     | Email                    | Password    |
|----------|--------------------------|-------------|
| Admin    | admin@complaint.gov      | admin123    |
| Official | official@complaint.gov   | official123 |

---

## 📝 Usage Guide

### **For Citizens:**

1. **Sign Up:**
   - Open app → Click "Sign up"
   - Fill in details (Name, Email, Password, Phone, Address)
   - Select Role: "Citizen"
   - Click "Sign Up"

2. **Login:**
   - Enter email and password
   - Click "Login"

3. **Create Complaint:**
   - Click FAB (+) button on dashboard
   - Fill in:
     - Title (e.g., "Pothole on Main Street")
     - Description (detailed explanation)
     - Category (select from dropdown)
     - Priority (LOW, MEDIUM, HIGH, URGENT)
     - Location (address)
   - Click "Submit"
   - Note the reference number (e.g., CMP-20260113-1234)

4. **Track Complaint:**
   - View on dashboard
   - Click complaint card to see details
   - Check status updates

### **For Officials:**

1. **Login:**
   - Use official credentials

2. **View Assigned Complaints:**
   - Dashboard shows assigned complaints
   - Click to view details

3. **Update Status:**
   - Open complaint details
   - Click "Update Status"
   - Select new status
   - Confirm

4. **Assign Complaint (Admin only):**
   - Click "Assign Official"
   - Select official from list
   - Confirm assignment

---

## 🧪 Testing Checklist

### **Authentication:**
- [ ] User can sign up with valid credentials
- [ ] Email validation works
- [ ] Password strength validation works
- [ ] User can login with correct credentials
- [ ] Login fails with wrong credentials
- [ ] Session persists after app restart
- [ ] Logout clears session

### **Complaint Management:**
- [ ] Citizen can create complaint
- [ ] Reference number is generated
- [ ] Complaint appears in dashboard
- [ ] Statistics update correctly
- [ ] Complaint details display correctly
- [ ] Official can update status
- [ ] Admin can assign complaints

### **UI/UX:**
- [ ] All screens load without errors
- [ ] Navigation works smoothly
- [ ] Colors display correctly
- [ ] RecyclerView scrolls smoothly
- [ ] Forms validate inputs

---

## 🔧 Customization

### **Add New Category:**
```java
// In DatabaseHelper.insertDefaultData()
Category newCategory = new Category("Healthcare", "Medical facilities issues");
// Insert into database
```

### **Change Color Scheme:**
```xml
<!-- In res/values/colors.xml -->
<color name="primary">#YOUR_COLOR</color>
```

### **Add New Status:**
```java
// In Complaint.java
public enum Status {
    SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, CLOSED, REJECTED, YOUR_NEW_STATUS
}
```

---

## 📚 Code Documentation

### **DatabaseHelper.java**
- **Purpose:** Manages all SQLite operations
- **Key Methods:**
  - `registerUser()` - Create new user
  - `loginUser()` - Authenticate user
  - `createComplaint()` - Submit new complaint
  - `updateComplaintStatus()` - Change status
  - `assignComplaint()` - Assign to official

### **SessionManager.java**
- **Purpose:** Manages user sessions
- **Key Methods:**
  - `createLoginSession()` - Store user data
  - `isLoggedIn()` - Check session status
  - `getUserId()` - Get current user ID
  - `logoutUser()` - Clear session

### **ValidationUtils.java**
- **Purpose:** Input validation
- **Key Methods:**
  - `isValidEmail()` - Email format check
  - `isValidPassword()` - Password strength check
  - `isValidPhone()` - Phone number validation

---

## 🎓 Learning Outcomes

By studying this project, you will learn:

1. ✅ **Android MVVM Architecture**
2. ✅ **SQLite Database Management**
3. ✅ **Material Design Implementation**
4. ✅ **RecyclerView with Adapters**
5. ✅ **SharedPreferences for Session Management**
6. ✅ **Role-Based Access Control**
7. ✅ **Input Validation**
8. ✅ **Password Hashing (SHA-256)**
9. ✅ **Intent Navigation**
10. ✅ **Professional UI/UX Design**

---

## 🌍 SDG Alignment

This application supports **SDG 16: Peace, Justice, and Strong Institutions** by:

- **Promoting Transparency:** Citizens can track complaint status
- **Ensuring Accountability:** Officials must update complaint progress
- **Improving Public Services:** Direct communication channel
- **Building Trust:** Reference numbers and status tracking

---

## 📄 License

This project is created for educational purposes.

---

## 👨‍💻 Developer Notes

### **Best Practices Implemented:**
- ✅ Singleton pattern for DatabaseHelper
- ✅ ViewHolder pattern in RecyclerView
- ✅ Proper resource management (closing database connections)
- ✅ Clean code with comments
- ✅ Separation of concerns (MVVM)
- ✅ Consistent naming conventions
- ✅ Error handling with try-catch
- ✅ User feedback with Toast messages

### **Future Enhancements:**
- 📸 Image upload for complaints
- 🗺️ Google Maps integration for location
- 📊 MPAndroidChart for statistics visualization
- 🔔 Push notifications for status updates
- 💬 Comments section implementation
- 📱 Dark mode support
- 🌐 Multi-language support

---

## 🆘 Troubleshooting

### **App Crashes on Startup:**
- Check if all activities are registered in AndroidManifest.xml
- Verify database initialization

### **Login Not Working:**
- Check if default users are created in `insertDefaultData()`
- Verify password hashing is consistent

### **RecyclerView Not Showing Data:**
- Check if adapter is set correctly
- Verify database queries return data
- Check LayoutManager is set

### **Build Errors:**
- Sync Gradle files
- Clean and rebuild project
- Check Java version compatibility

---

## 📞 Support

For questions or issues, please review the code comments and documentation.

---

**Built with ❤️ for SDG 16**

*Empowering citizens, strengthening institutions*

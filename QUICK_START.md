# 🚀 Quick Start Guide - Complaint Reporting System

## ⚡ Get Started in 5 Minutes

---

## 📋 Prerequisites Checklist

Before you begin, ensure you have:

- [ ] **Android Studio** (Latest version recommended)
- [ ] **Java JDK 11** or higher
- [ ] **Android SDK** (API Level 24+)
- [ ] **Emulator** or **Physical Android Device**
- [ ] **Stable Internet Connection** (for Gradle sync)

---

## 🎯 Step-by-Step Setup

### **STEP 1: Open the Project** (1 minute)

```bash
# Method 1: Command Line
cd "d:\All_Projects Android\compliments"

# Method 2: Android Studio
# File → Open → Navigate to project folder → Select "compliments" → OK
```

**Expected Result:** Android Studio opens the project

---

### **STEP 2: Sync Gradle** (2-3 minutes)

1. Wait for Android Studio to load
2. Click **"Sync Project with Gradle Files"** (if prompted)
3. Wait for sync to complete (progress bar at bottom)

**Expected Result:** 
```
BUILD SUCCESSFUL in Xs
```

**If Errors Occur:**
- Click "Try Again"
- File → Invalidate Caches → Restart
- Check internet connection

---

### **STEP 3: Run the App** (1-2 minutes)

#### **Option A: Using Emulator**

1. Click **Device Manager** (phone icon in toolbar)
2. Create new device if needed:
   - Click **"Create Device"**
   - Select **Pixel 5** (recommended)
   - Select **API 30** or higher
   - Click **Finish**
3. Click **Run** (▶️ green play button)
4. Select your emulator
5. Click **OK**

#### **Option B: Using Physical Device**

1. Enable **Developer Options** on your phone:
   - Settings → About Phone → Tap "Build Number" 7 times
2. Enable **USB Debugging**:
   - Settings → Developer Options → USB Debugging → ON
3. Connect phone via USB
4. Click **Run** (▶️)
5. Select your device
6. Click **OK**

**Expected Result:** App installs and launches automatically

---

## 🎮 First-Time Usage

### **Test Account Login**

Use these pre-configured accounts:

| Role | Email | Password |
|------|-------|----------|
| **Admin** | admin@complaint.gov | admin123 |
| **Official** | official@complaint.gov | official123 |

---

### **Quick Test Scenario (5 minutes)**

#### **1. Create a Citizen Account**

```
1. Launch app → Wait for splash screen
2. Click "Don't have an account? Sign up"
3. Fill in:
   - Full Name: John Doe
   - Email: john@example.com
   - Password: password123
   - Phone: 1234567890
   - Address: 123 Main Street
   - Role: Citizen
4. Click "Sign Up"
5. Success message appears
```

#### **2. Login as Citizen**

```
1. Enter email: john@example.com
2. Enter password: password123
3. Click "Login"
4. Dashboard loads with statistics (all zeros)
```

#### **3. Create Your First Complaint**

```
1. Click FAB (+) button (bottom right)
2. Fill in:
   - Title: "Pothole on Main Street"
   - Description: "Large pothole causing traffic issues"
   - Category: Select "Road & Infrastructure"
   - Priority: Select "HIGH"
   - Location: "Main St & 5th Ave"
3. Click "Submit"
4. Note the reference number (e.g., CMP-20260113-1234)
5. Success message appears
```

#### **4. View Complaint Details**

```
1. Dashboard shows your complaint
2. Click on the complaint card
3. View full details:
   - Status: SUBMITTED (Blue)
   - Priority: HIGH (Orange)
   - Reference number
   - All information you entered
```

#### **5. Test Official Features**

```
1. Logout (Menu → Logout)
2. Login as official:
   - Email: official@complaint.gov
   - Password: official123
3. Dashboard shows assigned complaints (initially 0)
```

#### **6. Test Admin Features**

```
1. Logout
2. Login as admin:
   - Email: admin@complaint.gov
   - Password: admin123
3. Dashboard shows ALL complaints
4. Click on citizen's complaint
5. Click "Assign Official"
6. Select "John Official (Public Works)"
7. Confirm assignment
8. Status changes to UNDER_REVIEW
```

#### **7. Update Complaint Status**

```
1. As official, view assigned complaint
2. Click "Update Status"
3. Select "IN_PROGRESS"
4. Status updates with color change
5. Later, update to "RESOLVED"
```

---

## 🎯 Feature Testing Checklist

### **Authentication** ✅
- [ ] Sign up with new account
- [ ] Login with correct credentials
- [ ] Login fails with wrong password
- [ ] Email validation works
- [ ] Password validation works
- [ ] Session persists after app restart
- [ ] Logout works

### **Citizen Features** ✅
- [ ] Create complaint
- [ ] View own complaints
- [ ] See statistics update
- [ ] View complaint details
- [ ] Reference number generated
- [ ] FAB button visible

### **Official Features** ✅
- [ ] View assigned complaints
- [ ] Update complaint status
- [ ] Status colors change
- [ ] Statistics accurate
- [ ] FAB button hidden

### **Admin Features** ✅
- [ ] View all complaints
- [ ] Assign to official
- [ ] Assignment updates status
- [ ] Can update any complaint

### **UI/UX** ✅
- [ ] Splash screen displays
- [ ] Colors look correct
- [ ] Cards have elevation
- [ ] RecyclerView scrolls smoothly
- [ ] Navigation works
- [ ] Error messages show
- [ ] Success toasts appear

---

## 🐛 Troubleshooting

### **Problem: App won't build**

**Solution:**
```
1. File → Invalidate Caches → Restart
2. Build → Clean Project
3. Build → Rebuild Project
4. Sync Gradle again
```

### **Problem: Emulator won't start**

**Solution:**
```
1. Tools → Device Manager
2. Delete existing emulator
3. Create new emulator
4. Use Pixel 5 with API 30+
```

### **Problem: App crashes on launch**

**Solution:**
```
1. Check Logcat for errors
2. Verify AndroidManifest.xml
3. Clean and rebuild
4. Uninstall app from device/emulator
5. Run again
```

### **Problem: Database errors**

**Solution:**
```
1. Uninstall app completely
2. Clear app data
3. Reinstall
4. Database will recreate with default data
```

### **Problem: Login not working**

**Solution:**
```
1. Verify you're using correct credentials
2. Check if default users were created
3. Try creating new account
4. Check database logs in Logcat
```

---

## 📱 Device Requirements

### **Minimum:**
- Android 7.0 (API 24)
- 2GB RAM
- 100MB storage

### **Recommended:**
- Android 10.0+ (API 29+)
- 4GB RAM
- 500MB storage

---

## 🔍 Verification Steps

After setup, verify everything works:

### **1. Check Database**
```
Logcat should show:
"Database tables created successfully"
"Default data inserted successfully"
```

### **2. Check Activities**
```
All 6 activities should be registered:
✅ SplashActivity
✅ LoginActivity
✅ SignupActivity
✅ DashboardActivity
✅ CreateComplaintActivity
✅ ComplaintDetailsActivity
```

### **3. Check Resources**
```
✅ Colors defined
✅ Strings loaded
✅ Layouts render
✅ Drawables available
```

---

## 📊 Expected App Behavior

### **First Launch:**
```
Splash Screen (2 sec) → Login Screen
```

### **After Signup:**
```
Signup Success → Login Screen
```

### **After Login:**
```
Login Success → Dashboard (role-based)
```

### **Creating Complaint:**
```
Fill Form → Submit → Success Toast → Back to Dashboard
```

### **Viewing Details:**
```
Click Card → Details Screen → Full Information
```

---

## 🎓 Learning Path

### **Beginner (Day 1):**
1. Run the app
2. Create account
3. Submit complaint
4. View details

### **Intermediate (Day 2):**
1. Test all roles
2. Update statuses
3. Assign complaints
4. Explore UI

### **Advanced (Day 3+):**
1. Read source code
2. Understand database
3. Modify features
4. Add enhancements

---

## 📚 Documentation Quick Links

| Document | Purpose |
|----------|---------|
| **README.md** | Project overview |
| **IMPLEMENTATION_GUIDE.md** | Detailed code explanation |
| **FLOW_DIAGRAMS.md** | Visual flows |
| **PROJECT_SUMMARY.md** | Complete summary |
| **database_schema.sql** | SQL reference |

---

## ⚡ Quick Commands

### **Build Project:**
```bash
./gradlew build
```

### **Clean Project:**
```bash
./gradlew clean
```

### **Install on Device:**
```bash
./gradlew installDebug
```

### **Run Tests:**
```bash
./gradlew test
```

---

## 🎯 Success Indicators

You'll know setup is successful when:

✅ App launches without crashes  
✅ Splash screen appears  
✅ Login screen loads  
✅ Default accounts work  
✅ Database creates successfully  
✅ UI looks professional  
✅ Navigation is smooth  
✅ All features work  

---

## 🆘 Getting Help

### **Check These First:**
1. **Logcat** - View runtime errors
2. **Build Output** - Check compilation errors
3. **Documentation** - Read guides
4. **Code Comments** - Inline explanations

### **Common Error Messages:**

**"Cannot resolve symbol"**
- Solution: Sync Gradle

**"No such table"**
- Solution: Reinstall app

**"Activity not found"**
- Solution: Check AndroidManifest.xml

**"Null pointer exception"**
- Solution: Check initialization

---

## 🎉 You're Ready!

If you've completed all steps:

✅ **Project is set up**  
✅ **App is running**  
✅ **Features are working**  
✅ **You can start testing**  

---

## 🚀 Next Steps

1. **Explore Features** - Test all functionality
2. **Read Code** - Understand implementation
3. **Modify** - Try small changes
4. **Enhance** - Add new features
5. **Deploy** - Share with others

---

## 📞 Quick Reference

### **Default Credentials:**
```
Admin:    admin@complaint.gov / admin123
Official: official@complaint.gov / official123
```

### **App Package:**
```
com.example.compliments
```

### **Database Name:**
```
complaint_system.db
```

### **Min SDK:**
```
24 (Android 7.0)
```

---

**🎊 Congratulations! You're all set to use the Complaint Reporting System!**

**Happy Testing! 🚀**

---

**END OF QUICK START GUIDE**

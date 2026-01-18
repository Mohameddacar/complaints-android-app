# Application Flow Diagram - Complaint Reporting System

## 📱 Complete Application Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                        APP LAUNCH                                │
│                     SplashActivity                               │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  • Display app logo                                       │  │
│  │  • Show SDG 16 tagline                                    │  │
│  │  • Check session status                                   │  │
│  │  • Wait 2 seconds                                         │  │
│  └──────────────────────────────────────────────────────────┘  │
│                           │                                      │
│                           ▼                                      │
│                  Is User Logged In?                              │
│                           │                                      │
│              ┌────────────┴────────────┐                        │
│              │                         │                         │
│             YES                       NO                         │
│              │                         │                         │
└──────────────┼─────────────────────────┼─────────────────────────┘
               │                         │
               ▼                         ▼
    ┌──────────────────┐      ┌──────────────────┐
    │  DashboardActivity│      │  LoginActivity   │
    │  (Role-Based)    │      │                  │
    └──────────────────┘      └──────────────────┘
               │                         │
               │                         │
               │                ┌────────┴────────┐
               │                │                 │
               │         Login Success    Sign Up Link
               │                │                 │
               │                │                 ▼
               │                │      ┌──────────────────┐
               │                │      │ SignupActivity   │
               │                │      │                  │
               │                │      │ • Enter details  │
               │                │      │ • Select role    │
               │                │      │ • Create account │
               │                │      └──────────────────┘
               │                │                 │
               │                └─────────────────┘
               │                         │
               ▼                         ▼
    ┌─────────────────────────────────────────────────────┐
    │              DASHBOARD (Role-Based)                  │
    │                                                       │
    │  ┌────────────┬────────────┬────────────┐          │
    │  │  CITIZEN   │  OFFICIAL  │   ADMIN    │          │
    │  └────────────┴────────────┴────────────┘          │
    │                                                       │
    │  Common Elements:                                    │
    │  • Welcome card (name + role)                       │
    │  • Statistics cards (Total, Pending, Resolved)      │
    │  • Recent complaints list (RecyclerView)            │
    │  • Logout menu option                               │
    │                                                       │
    │  Role-Specific:                                      │
    │  • Citizen: FAB to create complaint                 │
    │  • Official: Assigned complaints only               │
    │  • Admin: All complaints + assign feature           │
    └─────────────────────────────────────────────────────┘
               │
               │
    ┌──────────┴──────────┐
    │                     │
    ▼                     ▼
┌──────────────┐   ┌──────────────────┐
│Create        │   │Complaint Details │
│Complaint     │   │Activity          │
│Activity      │   │                  │
│(Citizen Only)│   │(All Roles)       │
└──────────────┘   └──────────────────┘
    │                     │
    │                     │
    ▼                     ▼
┌──────────────┐   ┌──────────────────┐
│Form:         │   │View:             │
│• Title       │   │• Full details    │
│• Description │   │• Status badge    │
│• Category    │   │• Priority        │
│• Priority    │   │• Category        │
│• Location    │   │• Location        │
│              │   │• Timestamps      │
│Submit ───────┼──▶│                  │
└──────────────┘   │Role-Based Actions│
                   │• Update status   │
                   │• Assign official │
                   │• Add comment     │
                   └──────────────────┘
```

---

## 🔄 Complaint Lifecycle Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    COMPLAINT LIFECYCLE                       │
└─────────────────────────────────────────────────────────────┘

    Citizen Creates Complaint
            │
            ▼
    ┌───────────────┐
    │  SUBMITTED    │ ◄── Initial status
    │   (Blue)      │     Auto-assigned
    └───────────────┘
            │
            │ Admin assigns to Official
            ▼
    ┌───────────────┐
    │ UNDER_REVIEW  │ ◄── Official receives
    │  (Orange)     │     notification
    └───────────────┘
            │
            │ Official starts work
            ▼
    ┌───────────────┐
    │ IN_PROGRESS   │ ◄── Work in progress
    │   (Amber)     │     
    └───────────────┘
            │
            ├──────────────┬──────────────┐
            │              │              │
            ▼              ▼              ▼
    ┌───────────┐  ┌───────────┐  ┌───────────┐
    │ RESOLVED  │  │  CLOSED   │  │ REJECTED  │
    │  (Green)  │  │  (Grey)   │  │   (Red)   │
    └───────────┘  └───────────┘  └───────────┘
         │              │              │
         └──────────────┴──────────────┘
                    │
                    ▼
            Citizen Notified
```

---

## 🗄️ Database Relationship Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                    DATABASE SCHEMA                            │
└──────────────────────────────────────────────────────────────┘

    ┌─────────────────┐
    │     USERS       │
    ├─────────────────┤
    │ id (PK)         │
    │ full_name       │
    │ email (UNIQUE)  │
    │ password (HASH) │
    │ phone_number    │
    │ address         │
    │ role (ENUM)     │◄─────────┐
    │ department      │          │
    │ created_at      │          │
    │ updated_at      │          │
    └─────────────────┘          │
            │                    │
            │ submitted_by_id    │ assigned_to_id
            │                    │
            ▼                    │
    ┌─────────────────┐          │
    │   COMPLAINTS    │          │
    ├─────────────────┤          │
    │ id (PK)         │          │
    │ title           │          │
    │ description     │          │
    │ location        │          │
    │ latitude        │          │
    │ longitude       │          │
    │ status (ENUM)   │          │
    │ priority (ENUM) │          │
    │ image_url       │          │
    │ reference_number│          │
    │ submitted_by_id │──────────┘
    │ category_id     │────┐
    │ assigned_to_id  │────┼──────────┐
    │ created_at      │    │          │
    │ updated_at      │    │          │
    └─────────────────┘    │          │
            │              │          │
            │              ▼          │
            │      ┌─────────────┐   │
            │      │ CATEGORIES  │   │
            │      ├─────────────┤   │
            │      │ id (PK)     │   │
            │      │ name        │   │
            │      │ description │   │
            │      │ created_at  │   │
            │      │ updated_at  │   │
            │      └─────────────┘   │
            │                        │
            │ complaint_id           │ author_id
            │                        │
            ▼                        │
    ┌─────────────────┐              │
    │    COMMENTS     │              │
    ├─────────────────┤              │
    │ id (PK)         │              │
    │ content         │              │
    │ is_internal     │              │
    │ complaint_id    │──────────────┘
    │ author_id       │
    │ created_at      │
    │ updated_at      │
    └─────────────────┘
```

---

## 👥 User Role Permissions

```
┌──────────────────────────────────────────────────────────────┐
│                    ROLE-BASED ACCESS CONTROL                  │
└──────────────────────────────────────────────────────────────┘

┌─────────────┬──────────────┬──────────────┬──────────────┐
│  FEATURE    │   CITIZEN    │   OFFICIAL   │    ADMIN     │
├─────────────┼──────────────┼──────────────┼──────────────┤
│ Sign Up     │      ✅      │      ✅      │      ❌      │
│ Login       │      ✅      │      ✅      │      ✅      │
│ Dashboard   │   Own Data   │  Assigned    │  All Data    │
│ Create      │      ✅      │      ❌      │      ❌      │
│ View Own    │      ✅      │      ❌      │      ✅      │
│ View All    │      ❌      │      ❌      │      ✅      │
│ Update      │      ❌      │      ✅      │      ✅      │
│ Assign      │      ❌      │      ❌      │      ✅      │
│ Delete      │      ❌      │      ❌      │      ✅      │
│ Comment     │      ✅      │      ✅      │      ✅      │
│ Internal    │      ❌      │      ✅      │      ✅      │
└─────────────┴──────────────┴──────────────┴──────────────┘
```

---

## 📊 Data Flow Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                      DATA FLOW                                │
└──────────────────────────────────────────────────────────────┘

USER INPUT
    │
    ▼
┌─────────────┐
│  Activity   │ ◄── UI Layer
│ (View)      │     • Displays data
└─────────────┘     • Captures input
    │               • Handles events
    ▼
┌─────────────┐
│ Validation  │ ◄── Utils Layer
│  Utils      │     • Email check
└─────────────┘     • Password strength
    │               • Required fields
    ▼
┌─────────────┐
│  Database   │ ◄── Data Layer
│  Helper     │     • CRUD operations
└─────────────┘     • Transactions
    │               • Queries
    ▼
┌─────────────┐
│   SQLite    │ ◄── Storage Layer
│  Database   │     • Persistent storage
└─────────────┘     • Relationships
    │               • Constraints
    ▼
┌─────────────┐
│   Model     │ ◄── Domain Layer
│  Objects    │     • User
└─────────────┘     • Complaint
    │               • Category
    ▼               • Comment
┌─────────────┐
│  Adapter    │ ◄── Presentation Layer
│ (RecyclerV) │     • List display
└─────────────┘     • View binding
    │               • Click handling
    ▼
┌─────────────┐
│  Activity   │ ◄── Back to UI
│  (Updated)  │     • Shows result
└─────────────┘     • User feedback
```

---

## 🔐 Authentication Flow

```
┌──────────────────────────────────────────────────────────────┐
│                   AUTHENTICATION FLOW                         │
└──────────────────────────────────────────────────────────────┘

SIGNUP FLOW:
    User Input
        │
        ▼
    Validate Email ──────┐
        │                │
        ▼                │
    Validate Password    │
        │                │
        ▼                │
    Check Email Exists   │
        │                │
        ▼                │
    Hash Password        │
        │                │
        ▼                │
    Insert to DB         │
        │                │
        ▼                │
    Success ─────────────┘
        │
        ▼
    Redirect to Login


LOGIN FLOW:
    User Input
        │
        ▼
    Validate Format
        │
        ▼
    Hash Password
        │
        ▼
    Query Database
        │
        ├─── Match Found ──┐
        │                  │
        │                  ▼
        │         Create Session
        │                  │
        │                  ▼
        │         Store User Data
        │                  │
        │                  ▼
        │         Redirect to Dashboard
        │
        └─── No Match ────▶ Show Error


LOGOUT FLOW:
    User Clicks Logout
        │
        ▼
    Clear Session
        │
        ▼
    Clear SharedPreferences
        │
        ▼
    Redirect to Login
```

---

## 🎨 UI Component Hierarchy

```
┌──────────────────────────────────────────────────────────────┐
│                    UI COMPONENT TREE                          │
└──────────────────────────────────────────────────────────────┘

Activity
    │
    ├── MaterialToolbar
    │   ├── Title
    │   └── Menu Items
    │
    ├── ScrollView
    │   └── LinearLayout
    │       │
    │       ├── CardView (Welcome)
    │       │   └── LinearLayout
    │       │       ├── TextView (Name)
    │       │       └── TextView (Role)
    │       │
    │       ├── GridLayout (Statistics)
    │       │   ├── CardView (Total)
    │       │   ├── CardView (Pending)
    │       │   ├── CardView (Resolved)
    │       │   └── CardView (In Progress)
    │       │
    │       └── RecyclerView (Complaints)
    │           └── CardView (Item)
    │               └── LinearLayout
    │                   ├── TextView (Title)
    │                   ├── TextView (Status)
    │                   ├── TextView (Description)
    │                   ├── TextView (Category)
    │                   ├── TextView (Priority)
    │                   └── TextView (Date)
    │
    └── FloatingActionButton
```

---

**END OF FLOW DIAGRAMS**

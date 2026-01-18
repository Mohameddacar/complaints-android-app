context.md — Complaint Reporting System (Android App)
1. Project Title

Complaint Reporting System – Android Mobile Application

2. Project Overview

The Complaint Reporting System is an Android mobile application that enables citizens to report public service and infrastructure issues directly to government authorities. Officials can review, manage, assign, and resolve complaints efficiently.

The system supports SDG 16 – Peace, Justice, and Strong Institutions by promoting:

Transparency

Accountability

Efficient public service delivery

The application is developed using:

Java (Business Logic)

XML (UI Design)

SQLite (Local Database)

3. Technology Stack
Layer	Technology
Platform	Android
Language	Java
UI	XML (Material Design)
Database	SQLite
Architecture	MVVM (Recommended)
Charts	MPAndroidChart
Authentication	Local SQLite
Location	Google Maps API (Optional)
4. User Roles
4.1 Citizen

Register & Login

Submit complaints

Track complaint status

View complaint history

Add comments (public)

4.2 Government Official

Login

View assigned complaints

Update complaint status

Add internal comments

Prioritize complaints

4.3 Admin (Optional)

Manage users

Manage categories

Assign officials

5. Application Screens (UI Flow)
5.1 Splash Screen

App logo

SDG 16 tagline

Auto redirect to Login

5.2 Login Screen

Professional UI Elements

Email input

Password input

Role-based login

Login button

“Create Account” link

5.3 Signup Screen

Fields

Full Name

Email

Password

Phone Number

Address

Role (Citizen / Official)

Signup button

5.4 Dashboard Screen
Citizen Dashboard

Cards:

Total Complaints

Pending Complaints

Resolved Complaints

Chart:

Complaint status pie chart

Button:

“Create New Complaint”

Recent complaints list

Official Dashboard

Assigned complaints count

Priority complaints chart

Status overview

5.5 Create Complaint Screen

Fields

Title

Description

Category (Dropdown)

Location (Text / Map)

Priority

Image upload (optional)

Submit button

5.6 Complaint List Screen

RecyclerView

Status color badges

Filter by:

Status

Category

Priority

5.7 Complaint Details Screen

Complaint information

Timeline

Status update (official)

Comments section

5.8 Add Comment Screen

Comment text

Internal / Public checkbox

Submit button

6. SQLite Database Design (Converted from PostgreSQL)
7. SQLite Tables
7.1 users Table
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    phone_number TEXT,
    address TEXT,
    role TEXT CHECK(role IN ('CITIZEN','OFFICIAL','ADMIN')) DEFAULT 'CITIZEN',
    department TEXT,
    created_at TEXT,
    updated_at TEXT
);

7.2 categories Table
CREATE TABLE categories (
    id TEXT PRIMARY KEY,
    name TEXT UNIQUE NOT NULL,
    description TEXT,
    created_at TEXT,
    updated_at TEXT
);

7.3 complaints Table
CREATE TABLE complaints (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    location TEXT,
    latitude REAL,
    longitude REAL,
    status TEXT CHECK(status IN 
        ('SUBMITTED','UNDER_REVIEW','IN_PROGRESS','RESOLVED','CLOSED','REJECTED')) DEFAULT 'SUBMITTED',
    priority TEXT CHECK(priority IN ('LOW','MEDIUM','HIGH','URGENT')) DEFAULT 'MEDIUM',
    image_url TEXT,
    reference_number TEXT UNIQUE,
    submitted_by_id TEXT,
    category_id TEXT,
    assigned_to_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY(submitted_by_id) REFERENCES users(id),
    FOREIGN KEY(category_id) REFERENCES categories(id),
    FOREIGN KEY(assigned_to_id) REFERENCES users(id)
);

7.4 comments Table
CREATE TABLE comments (
    id TEXT PRIMARY KEY,
    content TEXT NOT NULL,
    is_internal INTEGER DEFAULT 0,
    complaint_id TEXT,
    author_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY(complaint_id) REFERENCES complaints(id),
    FOREIGN KEY(author_id) REFERENCES users(id)
);

8. CRUD Operations Required
User

Insert user

Login validation

Update profile

Delete user (admin)

Complaint

Insert complaint

Update status

Assign official

Delete complaint

Category

Insert category

Update category

Delete category

Comment

Insert comment

Fetch by complaint

Delete comment

9. Java Package Structure
com.example.complaintapp
│
├── activities
│   ├── LoginActivity.java
│   ├── SignupActivity.java
│   ├── DashboardActivity.java
│   ├── CreateComplaintActivity.java
│   ├── ComplaintDetailsActivity.java
│
├── adapters
│   ├── ComplaintAdapter.java
│
├── database
│   ├── DatabaseHelper.java
│
├── models
│   ├── User.java
│   ├── Complaint.java
│   ├── Category.java
│   ├── Comment.java
│
├── utils
│   ├── SessionManager.java
│
└── xml
    ├── activity_login.xml
    ├── activity_signup.xml
    ├── activity_dashboard.xml
    ├── activity_create_complaint.xml

10. Security & Best Practices

Password hashing

Role-based access

Input validation

SQLite transactions

Clean MVVM separation

11. Expected Learning Outcomes

Full Android CRUD app

SQLite mastery

Role-based authentication

Professional UI/UX

SDG-aligned system design
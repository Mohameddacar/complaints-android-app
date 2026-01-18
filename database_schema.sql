-- ============================================
-- Complaint Reporting System - SQL Schema
-- Database: SQLite
-- ============================================

-- ============================================
-- TABLE 1: USERS
-- Stores citizen, official, and admin accounts
-- ============================================
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL, -- SHA-256 hashed
    phone_number TEXT,
    address TEXT,
    role TEXT CHECK (
        role IN (
            'CITIZEN',
            'OFFICIAL',
            'ADMIN'
        )
    ) DEFAULT 'CITIZEN',
    department TEXT,
    created_at TEXT,
    updated_at TEXT
);

-- Sample Data
INSERT INTO
    users
VALUES (
        'uuid-admin-001',
        'System Admin',
        'admin@complaint.gov',
        'hashed_password_here',
        '1234567890',
        'Government Office',
        'ADMIN',
        'Administration',
        '1705171200000',
        '1705171200000'
    );

INSERT INTO
    users
VALUES (
        'uuid-official-001',
        'John Official',
        'official@complaint.gov',
        'hashed_password_here',
        '9876543210',
        'City Hall',
        'OFFICIAL',
        'Public Works',
        '1705171200000',
        '1705171200000'
    );

-- ============================================
-- TABLE 2: CATEGORIES
-- Complaint categories for classification
-- ============================================
CREATE TABLE categories (
    id TEXT PRIMARY KEY,
    name TEXT UNIQUE NOT NULL,
    description TEXT,
    created_at TEXT,
    updated_at TEXT
);

-- Default Categories
INSERT INTO
    categories
VALUES (
        'cat-001',
        'Road & Infrastructure',
        'Issues related to roads, bridges, and infrastructure',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-002',
        'Water Supply',
        'Water supply and quality issues',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-003',
        'Electricity',
        'Power supply and electrical issues',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-004',
        'Sanitation',
        'Cleanliness and sanitation concerns',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-005',
        'Street Lighting',
        'Street light maintenance and installation',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-006',
        'Drainage',
        'Drainage and sewage issues',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-007',
        'Public Transport',
        'Public transportation concerns',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-008',
        'Waste Management',
        'Garbage collection and disposal',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-009',
        'Parks & Recreation',
        'Parks, playgrounds, and recreational facilities',
        '1705171200000',
        '1705171200000'
    ),
    (
        'cat-010',
        'Other',
        'Other public service issues',
        '1705171200000',
        '1705171200000'
    );

-- ============================================
-- TABLE 3: COMPLAINTS
-- Main complaint records
-- ============================================
CREATE TABLE complaints (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    location TEXT,
    latitude REAL,
    longitude REAL,
    status TEXT CHECK (
        status IN (
            'SUBMITTED',
            'UNDER_REVIEW',
            'IN_PROGRESS',
            'RESOLVED',
            'CLOSED',
            'REJECTED'
        )
    ) DEFAULT 'SUBMITTED',
    priority TEXT CHECK (
        priority IN (
            'LOW',
            'MEDIUM',
            'HIGH',
            'URGENT'
        )
    ) DEFAULT 'MEDIUM',
    image_url TEXT,
    reference_number TEXT UNIQUE,
    submitted_by_id TEXT,
    category_id TEXT,
    assigned_to_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY (submitted_by_id) REFERENCES users (id),
    FOREIGN KEY (category_id) REFERENCES categories (id),
    FOREIGN KEY (assigned_to_id) REFERENCES users (id)
);

-- Sample Complaint
INSERT INTO
    complaints
VALUES (
        'complaint-001',
        'Pothole on Main Street',
        'Large pothole causing traffic issues near the intersection of Main St and 5th Ave',
        'Main Street, Intersection with 5th Avenue',
        NULL,
        NULL,
        'SUBMITTED',
        'HIGH',
        NULL,
        'CMP-20260113-0001',
        'uuid-citizen-001',
        'cat-001',
        NULL,
        '1705171200000',
        '1705171200000'
    );

-- ============================================
-- TABLE 4: COMMENTS
-- Comments on complaints (public or internal)
-- ============================================
CREATE TABLE comments (
    id TEXT PRIMARY KEY,
    content TEXT NOT NULL,
    is_internal INTEGER DEFAULT 0, -- 0 = public, 1 = internal
    complaint_id TEXT,
    author_id TEXT,
    created_at TEXT,
    updated_at TEXT,
    FOREIGN KEY (complaint_id) REFERENCES complaints (id),
    FOREIGN KEY (author_id) REFERENCES users (id)
);

-- Sample Comment
INSERT INTO
    comments
VALUES (
        'comment-001',
        'We have received your complaint and will investigate shortly.',
        0, -- Public comment
        'complaint-001',
        'uuid-official-001',
        '1705171200000',
        '1705171200000'
    );

-- ============================================
-- USEFUL QUERIES
-- ============================================

-- Get all complaints for a citizen
SELECT *
FROM complaints
WHERE
    submitted_by_id = 'user_id_here'
ORDER BY created_at DESC;

-- Get all complaints assigned to an official
SELECT *
FROM complaints
WHERE
    assigned_to_id = 'official_id_here'
ORDER BY created_at DESC;

-- Get complaint count by status
SELECT status, COUNT(*) as count FROM complaints GROUP BY status;

-- Get complaints with category names (JOIN)
SELECT
    c.id,
    c.title,
    c.status,
    c.priority,
    cat.name as category_name,
    u.full_name as submitted_by
FROM
    complaints c
    LEFT JOIN categories cat ON c.category_id = cat.id
    LEFT JOIN users u ON c.submitted_by_id = u.id
ORDER BY c.created_at DESC;

-- Get all unassigned complaints
SELECT *
FROM complaints
WHERE
    assigned_to_id IS NULL
    AND status = 'SUBMITTED'
ORDER BY priority DESC, created_at ASC;

-- Get statistics for dashboard
SELECT
    COUNT(*) as total,
    SUM(
        CASE
            WHEN status IN ('SUBMITTED', 'UNDER_REVIEW') THEN 1
            ELSE 0
        END
    ) as pending,
    SUM(
        CASE
            WHEN status = 'IN_PROGRESS' THEN 1
            ELSE 0
        END
    ) as in_progress,
    SUM(
        CASE
            WHEN status IN ('RESOLVED', 'CLOSED') THEN 1
            ELSE 0
        END
    ) as resolved
FROM complaints
WHERE
    submitted_by_id = 'user_id_here';

-- Get all officials for assignment
SELECT id, full_name, department
FROM users
WHERE
    role = 'OFFICIAL'
ORDER BY full_name ASC;

-- Get comments for a complaint (public only for citizens)
SELECT c.content, c.created_at, u.full_name as author_name
FROM comments c
    LEFT JOIN users u ON c.author_id = u.id
WHERE
    c.complaint_id = 'complaint_id_here'
    AND c.is_internal = 0
ORDER BY c.created_at ASC;

-- Get comments for a complaint (all for officials)
SELECT c.content, c.is_internal, c.created_at, u.full_name as author_name
FROM comments c
    LEFT JOIN users u ON c.author_id = u.id
WHERE
    c.complaint_id = 'complaint_id_here'
ORDER BY c.created_at ASC;

-- ============================================
-- UPDATE OPERATIONS
-- ============================================

-- Update complaint status
UPDATE complaints
SET
    status = 'IN_PROGRESS',
    updated_at = '1705171200000'
WHERE
    id = 'complaint_id_here';

-- Assign complaint to official
UPDATE complaints
SET
    assigned_to_id = 'official_id_here',
    status = 'UNDER_REVIEW',
    updated_at = '1705171200000'
WHERE
    id = 'complaint_id_here';

-- ============================================
-- DELETE OPERATIONS (Admin only)
-- ============================================

-- Delete a complaint (cascades to comments)
DELETE FROM comments WHERE complaint_id = 'complaint_id_here';

DELETE FROM complaints WHERE id = 'complaint_id_here';

-- Delete a user (check for dependencies first)
DELETE FROM users WHERE id = 'user_id_here';

-- ============================================
-- INDEXES for Performance
-- ============================================

CREATE INDEX idx_complaints_submitted_by ON complaints (submitted_by_id);

CREATE INDEX idx_complaints_assigned_to ON complaints (assigned_to_id);

CREATE INDEX idx_complaints_status ON complaints (status);

CREATE INDEX idx_complaints_category ON complaints (category_id);

CREATE INDEX idx_comments_complaint ON comments (complaint_id);

-- ============================================
-- CONSTRAINTS & VALIDATION
-- ============================================

-- Email uniqueness is enforced by UNIQUE constraint
-- Role validation is enforced by CHECK constraint
-- Status validation is enforced by CHECK constraint
-- Priority validation is enforced by CHECK constraint
-- Foreign keys ensure referential integrity

-- ============================================
-- NOTES
-- ============================================

-- 1. All IDs are TEXT (UUID format)
-- 2. Timestamps are stored as TEXT (milliseconds since epoch)
-- 3. Passwords are SHA-256 hashed before storage
-- 4. Foreign keys maintain data integrity
-- 5. CHECK constraints ensure valid enum values
-- 6. UNIQUE constraints prevent duplicates

-- ============================================
-- END OF SQL SCHEMA
-- ============================================
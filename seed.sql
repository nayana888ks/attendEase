USE attendease_db;

-- 1. Department
INSERT INTO departments (department_name) VALUES ('CSE');

-- 2. Section (linked to CSE, semester 6)
INSERT INTO sections (section_name, semester, department_id) VALUES ('A', 6, 1);

-- 3. Subjects (linked to CSE)
INSERT INTO subjects (subject_name, subject_code, semester, department_id) VALUES
('Machine Learning', 'CS601', 6, 1),
('Cloud Computing', 'CS602', 6, 1);

-- 4. Users (all passwords = "password123", hashed with BCrypt)
-- LECTURER
INSERT INTO users (name, email, password, role) VALUES
('Prof. Anjali', 'anjali@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER');

-- HOD
INSERT INTO users (name, email, password, role) VALUES
('Dr. Suresh', 'suresh.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD');

-- DEAN
INSERT INTO users (name, email, password, role) VALUES
('Dr. Mehta', 'mehta.dean@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'DEAN');

-- 5. Lecturer profile (linked to user_id=1, department_id=1)
INSERT INTO lecturers (name, user_id, department_id) VALUES
('Prof. Anjali', 1, 1);

-- HOD also needs a lecturer-style profile since HodController looks it up via lecturer table
INSERT INTO lecturers (name, user_id, department_id) VALUES
('Dr. Suresh', 2, 1);

-- 6. Teaching Assignment: Prof. Anjali teaches Machine Learning to CSE Section A, 2026
INSERT INTO teaching_assignments (lecturer_id, subject_id, section_id, academic_year) VALUES
(1, 1, 1, '2026');

-- 7. Students in Section A
INSERT INTO students (name, usn, semester, section_id) VALUES
('kavana', '1XX22CS001', 6, 1),
('Rahul', '1XX22CS002', 6, 1),
('Aishwarya', '1XX22CS003', 6, 1),
('Akash', '1XX22CS004', 6, 1);
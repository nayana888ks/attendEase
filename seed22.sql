USE attendease_db;

SET FOREIGN_KEY_CHECKS=0;
TRUNCATE TABLE attendance_records;
TRUNCATE TABLE attendance_sessions;
TRUNCATE TABLE teaching_assignments;
TRUNCATE TABLE students;
TRUNCATE TABLE subjects;
TRUNCATE TABLE lecturers;
TRUNCATE TABLE sections;
TRUNCATE TABLE users;
TRUNCATE TABLE departments;
SET FOREIGN_KEY_CHECKS=1;

-- Departments
INSERT INTO departments (department_name) VALUES ('CSE'), ('ECE'), ('ISE');

-- Sections (3 per department)
INSERT INTO sections (section_name, semester, department_id) VALUES
('A', 6, 1), ('B', 6, 1), ('C', 6, 1),
('A', 6, 2), ('B', 6, 2), ('C', 6, 2),
('A', 6, 3), ('B', 6, 3), ('C', 6, 3);

-- Subjects
INSERT INTO subjects (subject_name, subject_code, semester, department_id) VALUES
('Machine Learning', 'CS601', 6, 1),
('Cloud Computing', 'CS602', 6, 1),
('Web Technology', 'CS603', 6, 1),
('Digital Signal Processing', 'EC601', 6, 2),
('VLSI Design', 'EC602', 6, 2),
('Data Science', 'IS601', 6, 3),
('Cyber Security', 'IS602', 6, 3);

-- Users (all passwords = "password123")
INSERT INTO users (name, email, password, role) VALUES
('Prof. Anjali', 'anjali@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER'),
('Dr. Suresh', 'suresh.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD'),
('Dr. Mehta', 'mehta.dean@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'DEAN'),
('Prof. Kiran', 'kiran@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER'),
('Dr. Lakshmi', 'lakshmi.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD'),
('Prof. Ramesh', 'ramesh@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER'),
('Prof. Divya', 'divya@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER'),
('Dr. Naveen', 'naveen.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD'),
('Prof. Pooja', 'pooja@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER'),
('Prof. Arjun', 'arjun@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER');

-- Lecturer profiles (HODs also get one, per our design)
INSERT INTO lecturers (name, user_id, department_id) VALUES
('Prof. Anjali', 1, 1),
('Dr. Suresh', 2, 1),
('Prof. Kiran', 4, 1),
('Dr. Lakshmi', 5, 2),
('Prof. Ramesh', 6, 2),
('Prof. Divya', 7, 2),
('Dr. Naveen', 8, 3),
('Prof. Pooja', 9, 3),
('Prof. Arjun', 10, 3);

-- Teaching Assignments
INSERT INTO teaching_assignments (lecturer_id, subject_id, section_id, academic_year) VALUES
(1, 1, 1, '2026'),
(1, 2, 2, '2026'),
(3, 3, 1, '2026'),
(5, 4, 4, '2026'),
(6, 5, 5, '2026'),
(8, 6, 7, '2026'),
(9, 7, 8, '2026');

-- Students (40 total across 9 sections)
INSERT INTO students (name, usn, semester, section_id) VALUES
('Kavana', '1XX22CS001', 6, 1), ('Rahul', '1XX22CS002', 6, 1), ('Aishwarya', '1XX22CS003', 6, 1), ('Akash', '1XX22CS004', 6, 1), ('Sneha', '1XX22CS005', 6, 1),
('Manoj', '1XX22CS006', 6, 2), ('Priya', '1XX22CS007', 6, 2), ('Vikram', '1XX22CS008', 6, 2), ('Deepa', '1XX22CS009', 6, 2), ('Suhas', '1XX22CS010', 6, 2),
('Anitha', '1XX22CS011', 6, 3), ('Ganesh', '1XX22CS012', 6, 3), ('Meera', '1XX22CS013', 6, 3), ('Rakesh', '1XX22CS014', 6, 3),
('Varun', '1XX22EC001', 6, 4), ('Shalini', '1XX22EC002', 6, 4), ('Kiran', '1XX22EC003', 6, 4), ('Nikhil', '1XX22EC004', 6, 4), ('Pallavi', '1XX22EC005', 6, 4),
('Yashas', '1XX22EC006', 6, 5), ('Chaitra', '1XX22EC007', 6, 5), ('Harish', '1XX22EC008', 6, 5), ('Divya', '1XX22EC009', 6, 5), ('Sandeep', '1XX22EC010', 6, 5),
('Nisha', '1XX22EC011', 6, 6), ('Girish', '1XX22EC012', 6, 6), ('Swathi', '1XX22EC013', 6, 6), ('Prajwal', '1XX22EC014', 6, 6),
('Tejas', '1XX22IS001', 6, 7), ('Roopa', '1XX22IS002', 6, 7), ('Abhishek', '1XX22IS003', 6, 7), ('Lavanya', '1XX22IS004', 6, 7), ('Sachin', '1XX22IS005', 6, 7),
('Bhavya', '1XX22IS006', 6, 8), ('Naveen', '1XX22IS007', 6, 8), ('Sindhu', '1XX22IS008', 6, 8), ('Karthik', '1XX22IS009', 6, 8),
('Ramya', '1XX22IS010', 6, 9), ('Vinay', '1XX22IS011', 6, 9), ('Poornima', '1XX22IS012', 6, 9);
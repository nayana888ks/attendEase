# AttendEase

**Role-Based College Attendance Management System**

AttendEase is a centralized attendance management system built for colleges, where access to data is strictly controlled by academic role. Lecturers can only see and manage their assigned subjects and sections, HODs get a full view of their department, and the Dean has institution-wide visibility across all departments.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17+, Spring Boot 3.3 |
| Security | Spring Security (BCrypt password hashing) |
| Database | MySQL (via XAMPP) |
| ORM | Spring Data JPA, Hibernate |
| Frontend | Thymeleaf, HTML, CSS (custom Academic Navy theme), Vanilla JS |
| Build Tool | Maven |
| IDE | VS Code (Extension Pack for Java + Spring Boot Extension Pack) |

---

## Features

- Role-based login with role-selector cards (Lecturer / HOD / Dean)
- Lecturer dashboard — manage multiple subjects, take attendance, view history
- **+ Add Subject** — lecturers can create new teaching assignments on the fly
- **+ Add Student** — lecturers and HODs can add students to any section in their department
- Automatic attendance percentage calculation with low-attendance (<75%) flagging
- HOD dashboard — department-wide lecturer/student overview, student search by USN, session unlock
- Dean dashboard — all departments listed, click into any department for a full drill-down (sections, lecturers, students, subjects, teaching assignments)
- **+ Add Department** — Dean can create new departments directly from the UI
- 24-hour attendance lock with HOD override/unlock via Session ID
- Backend-enforced authorization — a lecturer cannot access another lecturer's data even by guessing URLs (returns 403)

---

## Prerequisites — Install These First

### 1. Java Development Kit (JDK 17 or newer)
1. Go to **https://adoptium.net/temurin/releases/**
2. Select: OS = Windows, Architecture = x64, Version = 17 (LTS) or newer, Package = JDK
3. Download and run the `.msi` installer
4. On the **Custom Setup** screen, make sure **"Set JAVA_HOME variable"** and **"Add to PATH"** are both enabled
5. Finish installation, then restart your terminal/VS Code
6. Verify by running:

java -version

### 2. XAMPP (for MySQL + phpMyAdmin)
1. Go to **https://www.apachefriends.org/download.html**
2. Download and install the Windows version (MySQL component is required; others like FileZilla/Mercury/Tomcat are optional and not used by this project)
3. Open **XAMPP Control Panel**
4. Click **Start** next to both **MySQL** and **Apache** (Apache is only needed so phpMyAdmin's web page works)

### 3. VS Code + Extensions
1. Install [VS Code](https://code.visualstudio.com/)
2. Install these two extensions from the Extensions Marketplace:
   - **Extension Pack for Java** (by Microsoft)
   - **Spring Boot Extension Pack** (by VMware)
3. Restart VS Code after installing

---

## Setup & Run

1. **Clone the repository**

1783917270090_image.png

Thought for 4s
Thought for 4s
The error confirms it: @civil_dept_id came back NULL — meaning no department matched 'Civil%' in your departments table. This likely means the department name you typed when adding it via the Dean dashboard wasn't exactly "Civil" (maybe different spelling/spacing, or the add didn't fully save).

Let's check first
Run just this single line in the SQL tab to see your actual department names:

sql
SELECT department_id, department_name FROM departments;
Click Go. Send me a screenshot of the result — it'll show exactly how "Civil" (or whatever you typed) is stored, character for character.

Once I see the exact spelling, I'll adjust the seed script's WHERE department_name LIKE 'Civil%' line to match precisely, and it'll work on the next try.

1783917408955_image.png
for that 1 line i am getting like this.

Simple fix — you ran the query from the server-level SQL tab (notice the left sidebar shows no database selected/highlighted), so MySQL doesn't know which database to look in.

Fix
In the left sidebar, click on attendease_db first (single click, to select/enter that database)
Then click the SQL tab at the top
Now run:
sql
   SELECT department_id, department_name FROM departments;
Click Go
This time it'll run inside the correct database. Send me the result screenshot.

1783917704038_image.png
this is i am getting

Found it — you named the department "cv" (lowercase, department_id 4), not "Civil". That's why LIKE 'Civil%' matched nothing. Let's use the exact name this time.

Corrected seed script
sql
USE attendease_db;

SET @civil_dept_id = 4;

-- Hard cleanup by unique identifiers (safe even with leftover duplicates)
DELETE FROM teaching_assignments WHERE subject_id IN (SELECT subject_id FROM subjects WHERE subject_code IN ('CV601','CV602'));
DELETE FROM students WHERE usn LIKE '1XX22CV%';
DELETE FROM subjects WHERE subject_code IN ('CV601','CV602');
DELETE FROM lecturers WHERE user_id IN (SELECT id FROM users WHERE email IN ('farhan@attendease.com','geeta.hod@attendease.com'));
DELETE FROM users WHERE email IN ('farhan@attendease.com','geeta.hod@attendease.com');
DELETE FROM sections WHERE department_id = @civil_dept_id;

-- Sections
INSERT INTO sections (section_name, semester, department_id) VALUES
('A', 6, @civil_dept_id), ('B', 6, @civil_dept_id), ('C', 6, @civil_dept_id);

SET @civil_sec_a = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='A' LIMIT 1);
SET @civil_sec_b = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='B' LIMIT 1);
SET @civil_sec_c = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='C' LIMIT 1);

-- Subjects
INSERT INTO subjects (subject_name, subject_code, semester, department_id) VALUES
('Structural Engineering', 'CV601', 6, @civil_dept_id),
('Geotechnical Engineering', 'CV602', 6, @civil_dept_id);

SET @subj_struct = (SELECT subject_id FROM subjects WHERE subject_code='CV601' LIMIT 1);

-- Users
INSERT INTO users (name, email, password, role) VALUES
('Prof. Farhan', 'farhan@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER');
SET @user_farhan = LAST_INSERT_ID();

INSERT INTO users (name, email, password, role) VALUES
('Dr. Geeta', 'geeta.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD');
SET @user_geeta = LAST_INSERT_ID();

-- Lecturers
INSERT INTO lecturers (name, user_id, department_id) VALUES
('Prof. Farhan', @user_farhan, @civil_dept_id);
SET @lect_farhan = LAST_INSERT_ID();

INSERT INTO lecturers (name, user_id, department_id) VALUES
('Dr. Geeta', @user_geeta, @civil_dept_id);

-- Teaching assignment
INSERT INTO teaching_assignments (lecturer_id, subject_id, section_id, academic_year) VALUES
(@lect_farhan, @subj_struct, @civil_sec_a, '2026');

-- Students
INSERT INTO students (name, usn, semester, section_id) VALUES
('Farah', '1XX22CV001', 6, @civil_sec_a),
('Om', '1XX22CV002', 6, @civil_sec_a),
('Rutuja', '1XX22CV003', 6, @civil_sec_a),
('Imran', '1XX22CV004', 6, @civil_sec_a),
('Netra', '1XX22CV005', 6, @civil_sec_b),
('Ajay', '1XX22CV006', 6, @civil_sec_b),
('Fiza', '1XX22CV007', 6, @civil_sec_b),
('Yash', '1XX22CV008', 6, @civil_sec_c),
('Riya', '1XX22CV009', 6, @civil_sec_c);
Important: make sure you click on attendease_db in the left sidebar first (like last time), then go to the SQL tab, then paste and run this — otherwise you'll get the "No database selected" error again.

This should finally work cleanly since we're using the exact confirmed department_id = 4.

After this succeeds, log in as the new Civil HOD (geeta.hod@attendease.com / password123) or Civil lecturer (farhan@attendease.com / password123) to see the data. Also — you may want to rename "cv" to "Civil" for a cleaner look on the Dean dashboard; if so, just run:

sql
UPDATE departments SET department_name = 'Civil' WHERE department_id = 4;
ok now ,this is good ,see i want to push this in github, so give me perfect all details included readme, first see we have to install java, and XAAMP controls, include how to install these and how to run and local 8080 link insert everything ,and also insert all details of lectures and hod and students.in read me.and help me push this to github


Orchestrated comprehensive documentation encompassing installation, configuration, credentials, and deployment procedures
Orchestrated comprehensive documentation encompassing installation, configuration, credentials, and deployment procedures
Let's build a complete, polished README and then walk through pushing to GitHub.

Replace README.md entirely with this:
markdown
# AttendEase

**Role-Based College Attendance Management System**

AttendEase is a centralized attendance management system built for colleges, where access to data is strictly controlled by academic role. Lecturers can only see and manage their assigned subjects and sections, HODs get a full view of their department, and the Dean has institution-wide visibility across all departments.

---

## Tech Stack

|
 Layer 
|
 Technology 
|
|
---
|
---
|
|
 Backend 
|
 Java 17+, Spring Boot 3.3 
|
|
 Security 
|
 Spring Security (BCrypt password hashing) 
|
|
 Database 
|
 MySQL (via XAMPP) 
|
|
 ORM 
|
 Spring Data JPA, Hibernate 
|
|
 Frontend 
|
 Thymeleaf, HTML, CSS (custom Academic Navy theme), Vanilla JS 
|
|
 Build Tool 
|
 Maven 
|
|
 IDE 
|
 VS Code (Extension Pack for Java + Spring Boot Extension Pack) 
|

---

## Features

- Role-based login with role-selector cards (Lecturer / HOD / Dean)
- Lecturer dashboard — manage multiple subjects, take attendance, view history
- **+ Add Subject** — lecturers can create new teaching assignments on the fly
- **+ Add Student** — lecturers and HODs can add students to any section in their department
- Automatic attendance percentage calculation with low-attendance (<75%) flagging
- HOD dashboard — department-wide lecturer/student overview, student search by USN, session unlock
- Dean dashboard — all departments listed, click into any department for a full drill-down (sections, lecturers, students, subjects, teaching assignments)
- **+ Add Department** — Dean can create new departments directly from the UI
- 24-hour attendance lock with HOD override/unlock via Session ID
- Backend-enforced authorization — a lecturer cannot access another lecturer's data even by guessing URLs (returns 403)

---

## Prerequisites — Install These First

### 1. Java Development Kit (JDK 17 or newer)
1. Go to **https://adoptium.net/temurin/releases/**
2. Select: OS = Windows, Architecture = x64, Version = 17 (LTS) or newer, Package = JDK
3. Download and run the `.msi` installer
4. On the **Custom Setup** screen, make sure **"Set JAVA_HOME variable"** and **"Add to PATH"** are both enabled
5. Finish installation, then restart your terminal/VS Code
6. Verify by running:
java -version


### 2. XAMPP (for MySQL + phpMyAdmin)
1. Go to **https://www.apachefriends.org/download.html**
2. Download and install the Windows version (MySQL component is required; others like FileZilla/Mercury/Tomcat are optional and not used by this project)
3. Open **XAMPP Control Panel**
4. Click **Start** next to both **MySQL** and **Apache** (Apache is only needed so phpMyAdmin's web page works)

### 3. VS Code + Extensions
1. Install [VS Code](https://code.visualstudio.com/)
2. Install these two extensions from the Extensions Marketplace:
   - **Extension Pack for Java** (by Microsoft)
   - **Spring Boot Extension Pack** (by VMware)
3. Restart VS Code after installing

---

## Setup & Run

1. **Clone the repository**

git clone <your-repo-url>
cd attendance-management-system

2. **Open the folder in VS Code**

code .

3. **Confirm MySQL is running** in XAMPP Control Panel (green status)

4. **Run the app for the first time** — open `src/main/java/com/attendance/AttendanceManagementSystemApplication.java`, click the **Run** link above `public static void main`. Wait for:

1783917270090_image.png

Thought for 4s
Thought for 4s
The error confirms it: @civil_dept_id came back NULL — meaning no department matched 'Civil%' in your departments table. This likely means the department name you typed when adding it via the Dean dashboard wasn't exactly "Civil" (maybe different spelling/spacing, or the add didn't fully save).

Let's check first
Run just this single line in the SQL tab to see your actual department names:

sql
SELECT department_id, department_name FROM departments;
Click Go. Send me a screenshot of the result — it'll show exactly how "Civil" (or whatever you typed) is stored, character for character.

Once I see the exact spelling, I'll adjust the seed script's WHERE department_name LIKE 'Civil%' line to match precisely, and it'll work on the next try.

1783917408955_image.png
for that 1 line i am getting like this.

Simple fix — you ran the query from the server-level SQL tab (notice the left sidebar shows no database selected/highlighted), so MySQL doesn't know which database to look in.

Fix
In the left sidebar, click on attendease_db first (single click, to select/enter that database)
Then click the SQL tab at the top
Now run:
sql
   SELECT department_id, department_name FROM departments;
Click Go
This time it'll run inside the correct database. Send me the result screenshot.

1783917704038_image.png
this is i am getting

Found it — you named the department "cv" (lowercase, department_id 4), not "Civil". That's why LIKE 'Civil%' matched nothing. Let's use the exact name this time.

Corrected seed script
sql
USE attendease_db;

SET @civil_dept_id = 4;

-- Hard cleanup by unique identifiers (safe even with leftover duplicates)
DELETE FROM teaching_assignments WHERE subject_id IN (SELECT subject_id FROM subjects WHERE subject_code IN ('CV601','CV602'));
DELETE FROM students WHERE usn LIKE '1XX22CV%';
DELETE FROM subjects WHERE subject_code IN ('CV601','CV602');
DELETE FROM lecturers WHERE user_id IN (SELECT id FROM users WHERE email IN ('farhan@attendease.com','geeta.hod@attendease.com'));
DELETE FROM users WHERE email IN ('farhan@attendease.com','geeta.hod@attendease.com');
DELETE FROM sections WHERE department_id = @civil_dept_id;

-- Sections
INSERT INTO sections (section_name, semester, department_id) VALUES
('A', 6, @civil_dept_id), ('B', 6, @civil_dept_id), ('C', 6, @civil_dept_id);

SET @civil_sec_a = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='A' LIMIT 1);
SET @civil_sec_b = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='B' LIMIT 1);
SET @civil_sec_c = (SELECT section_id FROM sections WHERE department_id=@civil_dept_id AND section_name='C' LIMIT 1);

-- Subjects
INSERT INTO subjects (subject_name, subject_code, semester, department_id) VALUES
('Structural Engineering', 'CV601', 6, @civil_dept_id),
('Geotechnical Engineering', 'CV602', 6, @civil_dept_id);

SET @subj_struct = (SELECT subject_id FROM subjects WHERE subject_code='CV601' LIMIT 1);

-- Users
INSERT INTO users (name, email, password, role) VALUES
('Prof. Farhan', 'farhan@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'LECTURER');
SET @user_farhan = LAST_INSERT_ID();

INSERT INTO users (name, email, password, role) VALUES
('Dr. Geeta', 'geeta.hod@attendease.com', '$2b$10$fgli9ZOI8LbPKcpPLnxReeO6aHxPvuGSaEH.3VVNKvcxFNB7nVIZK', 'HOD');
SET @user_geeta = LAST_INSERT_ID();

-- Lecturers
INSERT INTO lecturers (name, user_id, department_id) VALUES
('Prof. Farhan', @user_farhan, @civil_dept_id);
SET @lect_farhan = LAST_INSERT_ID();

INSERT INTO lecturers (name, user_id, department_id) VALUES
('Dr. Geeta', @user_geeta, @civil_dept_id);

-- Teaching assignment
INSERT INTO teaching_assignments (lecturer_id, subject_id, section_id, academic_year) VALUES
(@lect_farhan, @subj_struct, @civil_sec_a, '2026');

-- Students
INSERT INTO students (name, usn, semester, section_id) VALUES
('Farah', '1XX22CV001', 6, @civil_sec_a),
('Om', '1XX22CV002', 6, @civil_sec_a),
('Rutuja', '1XX22CV003', 6, @civil_sec_a),
('Imran', '1XX22CV004', 6, @civil_sec_a),
('Netra', '1XX22CV005', 6, @civil_sec_b),
('Ajay', '1XX22CV006', 6, @civil_sec_b),
('Fiza', '1XX22CV007', 6, @civil_sec_b),
('Yash', '1XX22CV008', 6, @civil_sec_c),
('Riya', '1XX22CV009', 6, @civil_sec_c);
Important: make sure you click on attendease_db in the left sidebar first (like last time), then go to the SQL tab, then paste and run this — otherwise you'll get the "No database selected" error again.

This should finally work cleanly since we're using the exact confirmed department_id = 4.

After this succeeds, log in as the new Civil HOD (geeta.hod@attendease.com / password123) or Civil lecturer (farhan@attendease.com / password123) to see the data. Also — you may want to rename "cv" to "Civil" for a cleaner look on the Dean dashboard; if so, just run:

sql
UPDATE departments SET department_name = 'Civil' WHERE department_id = 4;
ok now ,this is good ,see i want to push this in github, so give me perfect all details included readme, first see we have to install java, and XAAMP controls, include how to install these and how to run and local 8080 link insert everything ,and also insert all details of lectures and hod and students.in read me.and help me push this to github


Orchestrated comprehensive documentation encompassing installation, configuration, credentials, and deployment procedures
Orchestrated comprehensive documentation encompassing installation, configuration, credentials, and deployment procedures
Let's build a complete, polished README and then walk through pushing to GitHub.

Replace README.md entirely with this:
markdown
# AttendEase

**Role-Based College Attendance Management System**

AttendEase is a centralized attendance management system built for colleges, where access to data is strictly controlled by academic role. Lecturers can only see and manage their assigned subjects and sections, HODs get a full view of their department, and the Dean has institution-wide visibility across all departments.

---

## Tech Stack

|
 Layer 
|
 Technology 
|
|
---
|
---
|
|
 Backend 
|
 Java 17+, Spring Boot 3.3 
|
|
 Security 
|
 Spring Security (BCrypt password hashing) 
|
|
 Database 
|
 MySQL (via XAMPP) 
|
|
 ORM 
|
 Spring Data JPA, Hibernate 
|
|
 Frontend 
|
 Thymeleaf, HTML, CSS (custom Academic Navy theme), Vanilla JS 
|
|
 Build Tool 
|
 Maven 
|
|
 IDE 
|
 VS Code (Extension Pack for Java + Spring Boot Extension Pack) 
|

---

## Features

- Role-based login with role-selector cards (Lecturer / HOD / Dean)
- Lecturer dashboard — manage multiple subjects, take attendance, view history
- **+ Add Subject** — lecturers can create new teaching assignments on the fly
- **+ Add Student** — lecturers and HODs can add students to any section in their department
- Automatic attendance percentage calculation with low-attendance (<75%) flagging
- HOD dashboard — department-wide lecturer/student overview, student search by USN, session unlock
- Dean dashboard — all departments listed, click into any department for a full drill-down (sections, lecturers, students, subjects, teaching assignments)
- **+ Add Department** — Dean can create new departments directly from the UI
- 24-hour attendance lock with HOD override/unlock via Session ID
- Backend-enforced authorization — a lecturer cannot access another lecturer's data even by guessing URLs (returns 403)

---

## Prerequisites — Install These First

### 1. Java Development Kit (JDK 17 or newer)
1. Go to **https://adoptium.net/temurin/releases/**
2. Select: OS = Windows, Architecture = x64, Version = 17 (LTS) or newer, Package = JDK
3. Download and run the `.msi` installer
4. On the **Custom Setup** screen, make sure **"Set JAVA_HOME variable"** and **"Add to PATH"** are both enabled
5. Finish installation, then restart your terminal/VS Code
6. Verify by running:
java -version


### 2. XAMPP (for MySQL + phpMyAdmin)
1. Go to **https://www.apachefriends.org/download.html**
2. Download and install the Windows version (MySQL component is required; others like FileZilla/Mercury/Tomcat are optional and not used by this project)
3. Open **XAMPP Control Panel**
4. Click **Start** next to both **MySQL** and **Apache** (Apache is only needed so phpMyAdmin's web page works)

### 3. VS Code + Extensions
1. Install [VS Code](https://code.visualstudio.com/)
2. Install these two extensions from the Extensions Marketplace:
   - **Extension Pack for Java** (by Microsoft)
   - **Spring Boot Extension Pack** (by VMware)
3. Restart VS Code after installing

---

## Setup & Run

1. **Clone the repository**
git clone <your-repo-url>
cd attendance-management-system


2. **Open the folder in VS Code**
code .


3. **Confirm MySQL is running** in XAMPP Control Panel (green status)

4. **Run the app for the first time** — open `src/main/java/com/attendance/AttendanceManagementSystemApplication.java`, click the **Run** link above `public static void main`. Wait for:

Started AttendanceManagementSystemApplication

This auto-creates the `attendease_db` database and all tables (no manual database creation needed).

5. **Stop the app** (`Ctrl+C` in the terminal, or the red Stop button)

6. **Seed the database** — open `http://localhost/phpmyadmin` in your browser:
   - Click **`attendease_db`** in the left sidebar
   - Click the **SQL** tab
   - Open `seed.sql` from this project, copy its full contents, paste into the SQL box, click **Go**

7. **Run the app again** (Run button, same as step 4)

8. **Open the app**

http://localhost:8080/login

---

## Test Login Credentials

All accounts use the password: **`password123`**

| Role | Department | Email |
|---|---|---|
| Dean | All | `mehta.dean@attendease.com` |
| HOD | CSE | `suresh.hod@attendease.com` |
| HOD | ECE | `lakshmi.hod@attendease.com` |
| HOD | ISE | `naveen.hod@attendease.com` |
| HOD | Civil | `geeta.hod@attendease.com` |
| Lecturer | CSE | `anjali@attendease.com` |
| Lecturer | CSE | `kiran@attendease.com` |
| Lecturer | ECE | `ramesh@attendease.com` |
| Lecturer | ECE | `divya@attendease.com` |
| Lecturer | ISE | `pooja@attendease.com` |
| Lecturer | ISE | `arjun@attendease.com` |
| Lecturer | Civil | `farhan@attendease.com` |

---

## Project Structure

attendance-management-system/
├── src/main/java/com/attendance/
│   ├── controller/       # AuthController, LecturerController, HodController, DeanController, AttendanceController
│   ├── service/          # AttendanceService, StudentService, LecturerService, AuthorizationService
│   ├── repository/       # Spring Data JPA repositories
│   ├── model/             # JPA entities (User, Student, Lecturer, Department, Subject, Section, TeachingAssignment, AttendanceSession, AttendanceRecord)
│   ├── dto/               # LoginRequest, AttendanceMarkRequest, StudentAttendanceDTO
│   └── security/          # SecurityConfig, CustomUserDetailsService
├── src/main/resources/
│   ├── static/css/        # theme.css, dashboard.css
│   ├── static/js/         # attendance.js, search.js
│   ├── templates/         # Thymeleaf HTML views
│   └── application.properties
├── seed.sql                # Base seed data (CSE, ECE, ISE)
├── pom.xml
└── README.md

---

## Database Design

Core tables: `users`, `departments`, `lecturers`, `students`, `subjects`, `sections`, `teaching_assignments`, `attendance_sessions`, `attendance_records`

Attendance marking is tied to a `teaching_assignment` (lecturer + subject + section + academic year), so the same subject can be taught by different lecturers to different sections without ambiguity.

## Attendance Percentage Logic

Attendance % = (Classes Attended / Total Classes) × 100

Below 75% → `LOW ATTENDANCE`, otherwise → `GOOD`.

## Validation Rules

- A lecturer can only access their own assigned teaching assignments
- Only one attendance session per teaching assignment per date
- Attendance sessions auto-lock 24 hours after submission; only HOD can unlock (via Session ID, found on the lecturer's attendance history page)
- Passwords are stored as BCrypt hashes, never plain text
- HOD access is restricted to their own department; Dean access covers all departments

---

## Known Limitations (Mini Project Scope)

- CSRF protection is disabled for simplicity (fine for local/demo use, not recommended as-is for production)
- No face recognition, biometric, QR, or GPS-based attendance
- No email notifications or PDF/Excel export (listed as future improvements)

## Author

Developed as a college mini project — Java + Spring Boot + MySQL.
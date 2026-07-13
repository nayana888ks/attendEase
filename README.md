# AttendEase

**Role-Based College Attendance Management System**

AttendEase is a centralized attendance management system for colleges, where access to data is strictly controlled by academic role. Lecturers see only their assigned subjects and sections, HODs get a full department view, and the Dean has institution-wide visibility.

![AttendEase Login](<img width="1873" height="897" alt="Screenshot 2026-07-13 143031" src="https://github.com/user-attachments/assets/4190b822-361b-419a-9a57-7277965948b3" />
/login.png)
![AttendEase Dashboard](<img width="1886" height="910" alt="Screenshot 2026-07-13 143215" src="https://github.com/user-attachments/assets/2a84e82d-72c7-4f8e-ac05-47072b44e6bc" />
/dashboard.png)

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

---

## Features

- Role-based login with role-selector cards (Lecturer / HOD / Dean)
- Lecturer dashboard — manage multiple subjects, take attendance, view history
- Add Subject — lecturers can create new teaching assignments
- Add Student — lecturers and HODs can add students to any section in their department
- Automatic attendance percentage calculation with low-attendance (<75%) flagging
- HOD dashboard — department-wide lecturer/student overview, student search by USN, session unlock
- Dean dashboard — all departments listed, click into any department for a full drill-down
- Add Department — Dean can create new departments directly from the UI
- 24-hour attendance lock with HOD override/unlock via Session ID
- Backend-enforced authorization — a lecturer cannot access another lecturer's data even by guessing URLs

---

## Prerequisites — Install These First

### 1. Java Development Kit (JDK 17+)
1. Go to https://adoptium.net/temurin/releases/
2. Select: OS = Windows, Architecture = x64, Version = 17 (LTS) or newer, Package = JDK
3. Download and run the `.msi` installer
4. On the **Custom Setup** screen, enable **"Set JAVA_HOME variable"** and **"Add to PATH"**
5. Finish installation, restart your terminal/VS Code
6. Verify:

java version

### 2. XAMPP (for MySQL + phpMyAdmin)
1. Go to https://www.apachefriends.org/download.html
2. Download and install the Windows version (only the MySQL component is required)
3. Open **XAMPP Control Panel**
4. Click **Start** next to both **MySQL** and **Apache** (Apache is only needed so phpMyAdmin's web page loads)

### 3. VS Code + Extensions
1. Install [VS Code](https://code.visualstudio.com/)
2. Install these extensions:
   - **Extension Pack for Java** (Microsoft)
   - **Spring Boot Extension Pack** (VMware)
3. Restart VS Code

---

## Setup & Run

1. **Clone the repository**

git clone https://github.com/nayana888ks/attendEase.git
cd attendEase

2. **Open in VS Code**

code .

3. **Confirm MySQL is running** in XAMPP Control Panel (green status)

4. **Run the app the first time** — open `src/main/java/com/attendance/AttendanceManagementSystemApplication.java`, click **Run** above `public static void main`. Wait for:

Started AttendanceManagementSystemApplication

This auto-creates the `attendease_db` database and all tables.

5. **Stop the app** (`Ctrl+C`)

6. **Seed the database**
   - Open `http://localhost/phpmyadmin`
   - Click `attendease_db` in the left sidebar
   - Click the **SQL** tab
   - Paste the contents of `seed.sql`, click **Go**

7. **Run the app again**

8. **Open the app in your browser**

http://localhost:8080/login

---

## Test Login Credentials

All accounts use the password: **`password123`**

**Dean** (institution-wide access)
- `mehta.dean@attendease.com`

**HODs** (one per department)
- CSE: `suresh.hod@attendease.com`
- ECE: `lakshmi.hod@attendease.com`
- ISE: `naveen.hod@attendease.com`
- Civil: `geeta.hod@attendease.com`

**Lecturers** (assigned subjects/sections only)
- CSE: `anjali@attendease.com`, `kiran@attendease.com`
- ECE: `ramesh@attendease.com`, `divya@attendease.com`
- ISE: `pooja@attendease.com`, `arjun@attendease.com`
- Civil: `farhan@attendease.com`

---

## Project Structure

attendEase/
├── src/main/java/com/attendance/
│   ├── controller/    # AuthController, LecturerController, HodController, DeanController, AttendanceController
│   ├── service/       # AttendanceService, StudentService, LecturerService, AuthorizationService
│   ├── repository/    # Spring Data JPA repositories
│   ├── model/          # JPA entities
│   ├── dto/            # Request/response objects
│   └── security/       # SecurityConfig, CustomUserDetailsService
├── src/main/resources/
│   ├── static/css/     # theme.css, dashboard.css
│   ├── static/js/      # attendance.js, search.js
│   ├── templates/      # Thymeleaf HTML views
│   └── application.properties
├── seed.sql
├── pom.xml
└── README.md

---

## Database Design

Core tables: `users`, `departments`, `lecturers`, `students`, `subjects`, `sections`, `teaching_assignments`, `attendance_sessions`, `attendance_records`

Attendance marking is tied to a `teaching_assignment` (lecturer + subject + section + academic year), so the same subject can be taught to multiple sections without ambiguity.

## Attendance Percentage Logic

Attendance % = (Classes Attended / Total Classes) × 100

Below 75% → `LOW ATTENDANCE`, otherwise → `GOOD`.

## Validation Rules

- A lecturer can only access their own assigned teaching assignments
- Only one attendance session per teaching assignment per date
- Sessions auto-lock 24 hours after submission; only HOD can unlock (via Session ID from the lecturer's history page)
- Passwords stored as BCrypt hashes, never plain text
- HOD access is restricted to their own department; Dean access covers all departments

## Known Limitations (Mini Project Scope)

- CSRF protection is disabled for simplicity (fine for local/demo use, not production-grade)
- No face recognition, biometric, QR, or GPS-based attendance
- No email notifications or PDF/Excel export

## Author

Developed as a college mini project — Java + Spring Boot + MySQL.

package com.attendance.controller;

import com.attendance.dto.AttendanceMarkRequest;
import com.attendance.model.*;
import com.attendance.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/lecturer")
public class LecturerController {

    private final LecturerService lecturerService;
    private final AttendanceService attendanceService;
    private final AuthorizationService authorizationService;
    private final StudentService studentService;

    public LecturerController(LecturerService lecturerService,
                               AttendanceService attendanceService,
                               AuthorizationService authorizationService,
                               StudentService studentService) {
        this.lecturerService = lecturerService;
        this.attendanceService = attendanceService;
        this.authorizationService = authorizationService;
        this.studentService = studentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Lecturer lecturer = lecturerService.getLecturerByEmail(auth.getName());
        List<TeachingAssignment> assignments = lecturerService.getAssignmentsForLecturer(lecturer.getLecturerId());
        List<Section> sections = lecturerService.getSectionsInLecturerDepartment(lecturer.getDepartment().getDepartmentId());

        model.addAttribute("lecturer", lecturer);
        model.addAttribute("assignments", assignments);
        model.addAttribute("sections", sections);
        return "lecturer-dashboard";
    }

    @PostMapping("/assignments/add")
    public String addSubject(@RequestParam String subjectName,
                              @RequestParam String subjectCode,
                              @RequestParam int semester,
                              @RequestParam Long sectionId,
                              @RequestParam String academicYear,
                              Authentication auth) {
        try {
            Lecturer lecturer = lecturerService.getLecturerByEmail(auth.getName());
            lecturerService.addSubjectAndAssignment(lecturer, subjectName, subjectCode, semester, sectionId, academicYear);
            return "redirect:/lecturer/dashboard?success=subject";
        } catch (Exception e) {
            return "redirect:/lecturer/dashboard?error=" + encode(friendlyMessage(e));
        }
    }

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                              @RequestParam String usn,
                              @RequestParam int semester,
                              @RequestParam Long sectionId) {
        try {
            studentService.addStudent(name, usn, semester, sectionId);
            return "redirect:/lecturer/dashboard?success=student";
        } catch (Exception e) {
            return "redirect:/lecturer/dashboard?error=" + encode(friendlyMessage(e));
        }
    }

    @GetMapping("/take-attendance")
    public String takeAttendancePage(@RequestParam Long assignmentId, Authentication auth, Model model) {
        Lecturer lecturer = lecturerService.getLecturerByEmail(auth.getName());
        TeachingAssignment assignment = authorizationService.verifyLecturerOwnsAssignment(lecturer.getLecturerId(), assignmentId);

        List<Student> students = attendanceService.getEligibleStudents(assignmentId);
        model.addAttribute("assignment", assignment);
        model.addAttribute("students", students);
        model.addAttribute("today", LocalDate.now());
        return "take-attendance";
    }

    @PostMapping("/submit-attendance")
    @ResponseBody
    public ResponseEntity<String> submitAttendance(@RequestBody AttendanceMarkRequest request, Authentication auth) {
        try {
            Lecturer lecturer = lecturerService.getLecturerByEmail(auth.getName());
            TeachingAssignment assignment = authorizationService.verifyLecturerOwnsAssignment(
                    lecturer.getLecturerId(), request.getTeachingAssignmentId());

            attendanceService.submitAttendance(request, assignment);
            return ResponseEntity.ok("Attendance submitted successfully.");
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/history")
    public String history(@RequestParam Long assignmentId, Authentication auth, Model model) {
        Lecturer lecturer = lecturerService.getLecturerByEmail(auth.getName());
        TeachingAssignment assignment = authorizationService.verifyLecturerOwnsAssignment(lecturer.getLecturerId(), assignmentId);

        List<AttendanceSession> sessions = attendanceService.getHistory(assignmentId);
        model.addAttribute("assignment", assignment);
        model.addAttribute("sessions", sessions);
        return "attendance-history";
    }

    private String encode(String s) {
        return UriUtils.encode(s, StandardCharsets.UTF_8);
    }

    private String friendlyMessage(Exception e) {
        Throwable t = e;
        while (t.getCause() != null) t = t.getCause();
        String m = t.getMessage();
        if (m != null && m.contains("Duplicate entry")) return "That USN or subject code already exists. Try a different one.";
        return m != null ? m : "Something went wrong.";
    }
}
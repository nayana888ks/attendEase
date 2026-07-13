package com.attendance.controller;

import com.attendance.model.Lecturer;
import com.attendance.model.Student;
import com.attendance.repository.LecturerRepository;
import com.attendance.repository.SectionRepository;
import com.attendance.service.AttendanceService;
import com.attendance.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/hod")
public class HodController {

    private final LecturerRepository lecturerRepository;
    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final SectionRepository sectionRepository;

    public HodController(LecturerRepository lecturerRepository,
                          StudentService studentService,
                          AttendanceService attendanceService,
                          SectionRepository sectionRepository) {
        this.lecturerRepository = lecturerRepository;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.sectionRepository = sectionRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Lecturer hodProfile = lecturerRepository.findByUser_Email(auth.getName())
                .orElseThrow(() -> new SecurityException("HOD profile not found"));
        Long deptId = hodProfile.getDepartment().getDepartmentId();

        List<Student> students = studentService.getStudentsInDepartment(deptId);
        List<Lecturer> lecturers = lecturerRepository.findByDepartment_DepartmentId(deptId);

        model.addAttribute("department", hodProfile.getDepartment());
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("sections", sectionRepository.findByDepartment_DepartmentId(deptId));
        return "hod-dashboard";
    }

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                              @RequestParam String usn,
                              @RequestParam int semester,
                              @RequestParam Long sectionId) {
        try {
            studentService.addStudent(name, usn, semester, sectionId);
            return "redirect:/hod/dashboard?success=student";
        } catch (Exception e) {
            Throwable t = e;
            while (t.getCause() != null) t = t.getCause();
            String m = (t.getMessage() != null && t.getMessage().contains("Duplicate entry"))
                    ? "That USN already exists. Try a different one."
                    : "Something went wrong.";
            return "redirect:/hod/dashboard?error=" + UriUtils.encode(m, StandardCharsets.UTF_8);
        }
    }

    @GetMapping("/students/search")
    public String searchStudent(@RequestParam String usn, Model model) {
        Student student = studentService.findByUsn(usn);
        Map<String, Double> subjectWise = studentService.getSubjectWiseAttendance(student.getStudentId());

        model.addAttribute("student", student);
        model.addAttribute("subjectWise", subjectWise);
        return "student-search";
    }

    @PostMapping("/unlock/{sessionId}")
    @ResponseBody
    public String unlock(@PathVariable Long sessionId, Authentication auth) {
        attendanceService.unlockSession(sessionId, auth.getName());
        return "unlocked";
    }
}
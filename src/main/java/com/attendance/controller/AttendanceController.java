package com.attendance.controller;

import com.attendance.model.Student;
import com.attendance.service.StudentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final StudentService studentService;

    public AttendanceController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students-in-section")
    public List<Student> getStudents(@RequestParam Long sectionId) {
        return studentService.getStudentsInSection(sectionId);
    }
}
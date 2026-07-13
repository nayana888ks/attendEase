package com.attendance.controller;

import com.attendance.model.*;
import com.attendance.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dean")
public class DeanController {

    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final LecturerRepository lecturerRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;

    public DeanController(DepartmentRepository departmentRepository,
                           SectionRepository sectionRepository,
                           LecturerRepository lecturerRepository,
                           StudentRepository studentRepository,
                           SubjectRepository subjectRepository,
                           TeachingAssignmentRepository teachingAssignmentRepository) {
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.lecturerRepository = lecturerRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Department> departments = departmentRepository.findAll();

        Map<Long, Integer> studentCounts = new HashMap<>();
        Map<Long, Integer> lecturerCounts = new HashMap<>();
        for (Department d : departments) {
            studentCounts.put(d.getDepartmentId(),
                    studentRepository.findBySection_Department_DepartmentId(d.getDepartmentId()).size());
            lecturerCounts.put(d.getDepartmentId(),
                    lecturerRepository.findByDepartment_DepartmentId(d.getDepartmentId()).size());
        }

        model.addAttribute("departments", departments);
        model.addAttribute("studentCounts", studentCounts);
        model.addAttribute("lecturerCounts", lecturerCounts);
        return "dean-dashboard";
    }

    @PostMapping("/departments/add")
    public String addDepartment(@RequestParam String departmentName) {
        Department d = new Department();
        d.setDepartmentName(departmentName);
        departmentRepository.save(d);
        return "redirect:/dean/dashboard";
    }

    @GetMapping("/department/{id}")
    public String departmentDetail(@PathVariable Long id, Model model) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        model.addAttribute("department", department);
        model.addAttribute("sections", sectionRepository.findByDepartment_DepartmentId(id));
        model.addAttribute("lecturers", lecturerRepository.findByDepartment_DepartmentId(id));
        model.addAttribute("students", studentRepository.findBySection_Department_DepartmentId(id));
        model.addAttribute("subjects", subjectRepository.findByDepartment_DepartmentId(id));
        model.addAttribute("assignments", teachingAssignmentRepository.findByLecturer_Department_DepartmentId(id));
        return "department-detail";
    }
}
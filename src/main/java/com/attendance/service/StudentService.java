package com.attendance.service;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.AttendanceStatus;
import com.attendance.model.Section;
import com.attendance.model.Student;
import com.attendance.repository.AttendanceRecordRepository;
import com.attendance.repository.SectionRepository;
import com.attendance.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final SectionRepository sectionRepository;

    public StudentService(StudentRepository studentRepository,
                           AttendanceRecordRepository attendanceRecordRepository,
                           SectionRepository sectionRepository) {
        this.studentRepository = studentRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.sectionRepository = sectionRepository;
    }

    public Student findByUsn(String usn) {
        return studentRepository.findByUsn(usn)
                .orElseThrow(() -> new IllegalArgumentException("No student found with USN: " + usn));
    }

    public List<Student> getStudentsInSection(Long sectionId) {
        return studentRepository.findBySection_SectionId(sectionId);
    }

    public List<Student> getStudentsInDepartment(Long departmentId) {
        return studentRepository.findBySection_Department_DepartmentId(departmentId);
    }

    /** Adds a new student to a section. Used by the HOD "Add Student" form. */
    public Student addStudent(String name, String usn, int semester, Long sectionId) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid section"));

        Student student = new Student();
        student.setName(name);
        student.setUsn(usn);
        student.setSemester(semester);
        student.setSection(section);
        return studentRepository.save(student);
    }

    public Map<String, Double> getSubjectWiseAttendance(Long studentId) {
        List<AttendanceRecord> records = attendanceRecordRepository.findByStudent_StudentId(studentId);

        Map<String, List<AttendanceRecord>> bySubject = records.stream()
                .collect(Collectors.groupingBy(r ->
                        r.getSession().getTeachingAssignment().getSubject().getSubjectName()));

        return bySubject.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> calculatePercentage(e.getValue())
        ));
    }

    public double calculatePercentage(List<AttendanceRecord> records) {
        if (records.isEmpty()) return 0.0;
        long attended = records.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
        return Math.round((attended * 10000.0) / records.size()) / 100.0;
    }
}
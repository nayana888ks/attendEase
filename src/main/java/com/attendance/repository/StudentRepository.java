package com.attendance.repository;

import com.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUsn(String usn);
    List<Student> findBySection_SectionId(Long sectionId);
    List<Student> findBySection_Department_DepartmentId(Long departmentId);
}
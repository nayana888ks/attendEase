package com.attendance.repository;

import com.attendance.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByDepartment_DepartmentId(Long departmentId);
}
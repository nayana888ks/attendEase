package com.attendance.repository;

import com.attendance.model.Lecturer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LecturerRepository extends JpaRepository<Lecturer, Long> {
    Optional<Lecturer> findByUser_Email(String email);
    List<Lecturer> findByDepartment_DepartmentId(Long departmentId);
}
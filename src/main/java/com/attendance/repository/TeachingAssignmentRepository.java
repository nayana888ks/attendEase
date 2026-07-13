package com.attendance.repository;

import com.attendance.model.TeachingAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeachingAssignmentRepository extends JpaRepository<TeachingAssignment, Long> {
    List<TeachingAssignment> findByLecturer_LecturerId(Long lecturerId);
    Optional<TeachingAssignment> findByAssignmentIdAndLecturer_LecturerId(Long assignmentId, Long lecturerId);
    List<TeachingAssignment> findByLecturer_Department_DepartmentId(Long departmentId);
}
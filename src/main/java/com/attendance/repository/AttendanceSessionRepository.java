package com.attendance.repository;

import com.attendance.model.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    List<AttendanceSession> findByTeachingAssignment_AssignmentIdOrderByAttendanceDateDesc(Long assignmentId);
    Optional<AttendanceSession> findByTeachingAssignment_AssignmentIdAndAttendanceDate(Long assignmentId, LocalDate date);
}
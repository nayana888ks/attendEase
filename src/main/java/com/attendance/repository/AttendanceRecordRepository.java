package com.attendance.repository;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findBySession_SessionId(Long sessionId);
    List<AttendanceRecord> findByStudent_StudentId(Long studentId);
    List<AttendanceRecord> findByStudent_StudentIdAndStatus(Long studentId, AttendanceStatus status);
    List<AttendanceRecord> findByStudent_StudentIdAndSession_TeachingAssignment_Subject_SubjectId(Long studentId, Long subjectId);
}
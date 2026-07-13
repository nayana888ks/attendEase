package com.attendance.service;

import com.attendance.dto.AttendanceMarkRequest;
import com.attendance.dto.StudentAttendanceDTO;
import com.attendance.model.*;
import com.attendance.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final StudentRepository studentRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private static final double LOW_ATTENDANCE_THRESHOLD = 75.0;

    public AttendanceService(AttendanceSessionRepository sessionRepository,
                              AttendanceRecordRepository recordRepository,
                              StudentRepository studentRepository,
                              TeachingAssignmentRepository teachingAssignmentRepository) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.studentRepository = studentRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
    }

    public List<Student> getEligibleStudents(Long assignmentId) {
        TeachingAssignment assignment = teachingAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Teaching assignment not found"));
        return studentRepository.findBySection_SectionId(assignment.getSection().getSectionId());
    }

    public AttendanceSession submitAttendance(AttendanceMarkRequest request, TeachingAssignment assignment) {
        // Prevent duplicate session for same assignment + date
        Optional<AttendanceSession> existing = sessionRepository
                .findByTeachingAssignment_AssignmentIdAndAttendanceDate(assignment.getAssignmentId(), request.getAttendanceDate());
        if (existing.isPresent()) {
            throw new IllegalStateException("Attendance for this date already submitted.");
        }

        AttendanceSession session = new AttendanceSession();
        session.setTeachingAssignment(assignment);
        session.setAttendanceDate(request.getAttendanceDate());
        session.setSubmittedAt(LocalDateTime.now());
        session.setLocked(false);
        session = sessionRepository.save(session);

        for (StudentAttendanceDTO dto : request.getStudents()) {
            Student student = studentRepository.findById(dto.getStudentId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid student ID: " + dto.getStudentId()));

            AttendanceRecord record = new AttendanceRecord();
            record.setSession(session);
            record.setStudent(student);
            record.setStatus(AttendanceStatus.valueOf(dto.getStatus()));
            recordRepository.save(record);
        }

        return session;
    }

    public List<AttendanceSession> getHistory(Long assignmentId) {
        return sessionRepository.findByTeachingAssignment_AssignmentIdOrderByAttendanceDateDesc(assignmentId);
    }

    /** A session locks automatically 24 hours after submission. */
    public boolean isLocked(AttendanceSession session) {
        if (session.isLocked()) return true;
        long hoursSinceSubmit = ChronoUnit.HOURS.between(session.getSubmittedAt(), LocalDateTime.now());
        return hoursSinceSubmit >= 24;
    }

    public AttendanceSession unlockSession(Long sessionId, String unlockedByName) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));
        session.setLocked(false);
        session.setUnlockedBy(unlockedByName);
        return sessionRepository.save(session);
    }

    public boolean isLowAttendance(double percentage) {
        return percentage < LOW_ATTENDANCE_THRESHOLD;
    }
}
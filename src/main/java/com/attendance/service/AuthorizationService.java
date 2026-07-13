package com.attendance.service;

import com.attendance.model.TeachingAssignment;
import com.attendance.repository.TeachingAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthorizationService {

    private final TeachingAssignmentRepository teachingAssignmentRepository;

    public AuthorizationService(TeachingAssignmentRepository teachingAssignmentRepository) {
        this.teachingAssignmentRepository = teachingAssignmentRepository;
    }

    /**
     * Confirms the given teaching assignment actually belongs to the given lecturer.
     * Used before returning or modifying any attendance data.
     */
    public TeachingAssignment verifyLecturerOwnsAssignment(Long lecturerId, Long assignmentId) {
        Optional<TeachingAssignment> assignment =
                teachingAssignmentRepository.findByAssignmentIdAndLecturer_LecturerId(assignmentId, lecturerId);

        if (assignment.isEmpty()) {
            throw new SecurityException("Access Denied: assignment does not belong to this lecturer");
        }
        return assignment.get();
    }
}
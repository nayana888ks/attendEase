package com.attendance.service;

import com.attendance.model.*;
import com.attendance.repository.LecturerRepository;
import com.attendance.repository.SectionRepository;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.TeachingAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LecturerService {

    private final LecturerRepository lecturerRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;

    public LecturerService(LecturerRepository lecturerRepository,
                            TeachingAssignmentRepository teachingAssignmentRepository,
                            SubjectRepository subjectRepository,
                            SectionRepository sectionRepository) {
        this.lecturerRepository = lecturerRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.subjectRepository = subjectRepository;
        this.sectionRepository = sectionRepository;
    }

    public Lecturer getLecturerByEmail(String email) {
        return lecturerRepository.findByUser_Email(email)
                .orElseThrow(() -> new SecurityException("Lecturer profile not found"));
    }

    public List<TeachingAssignment> getAssignmentsForLecturer(Long lecturerId) {
        return teachingAssignmentRepository.findByLecturer_LecturerId(lecturerId);
    }

    public List<Section> getSectionsInLecturerDepartment(Long departmentId) {
        return sectionRepository.findByDepartment_DepartmentId(departmentId);
    }

    /** Creates a new subject in the lecturer's department AND assigns it to the lecturer for a section. */
    public TeachingAssignment addSubjectAndAssignment(Lecturer lecturer, String subjectName, String subjectCode,
                                                        int semester, Long sectionId, String academicYear) {
        Subject subject = new Subject();
        subject.setSubjectName(subjectName);
        subject.setSubjectCode(subjectCode);
        subject.setSemester(semester);
        subject.setDepartment(lecturer.getDepartment());
        subject = subjectRepository.save(subject);

        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid section"));

        TeachingAssignment assignment = new TeachingAssignment();
        assignment.setLecturer(lecturer);
        assignment.setSubject(subject);
        assignment.setSection(section);
        assignment.setAcademicYear(academicYear);
        return teachingAssignmentRepository.save(assignment);
    }
}
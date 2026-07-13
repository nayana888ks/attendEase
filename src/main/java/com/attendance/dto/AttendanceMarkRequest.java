package com.attendance.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AttendanceMarkRequest {
    private Long teachingAssignmentId;
    private LocalDate attendanceDate;
    private List<StudentAttendanceDTO> students;
}
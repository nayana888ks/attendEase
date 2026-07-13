package com.attendance.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentAttendanceDTO {
    private Long studentId;
    private String name;
    private String usn;
    private String status; // "PRESENT" or "ABSENT"
}
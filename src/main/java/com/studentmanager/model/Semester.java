package com.studentmanager.model;

import java.time.LocalDate;

/** Học kỳ (bảng semesters). */
public record Semester(String semesterId, String semesterName, LocalDate startDate, LocalDate endDate) {

    @Override
    public String toString() {
        return semesterName;
    }
}

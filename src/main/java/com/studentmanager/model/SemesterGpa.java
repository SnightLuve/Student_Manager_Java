package com.studentmanager.model;

import java.math.BigDecimal;

/** Điểm trung bình học kỳ thang 4 của một sinh viên (view vw_semester_gpa). */
public record SemesterGpa(String studentId, String fullName, String classId, String semesterName,
                          int totalCredits, int failedCredits, BigDecimal gpa) {
}

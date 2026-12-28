package com.studentmanager.model;

import java.math.BigDecimal;

/**
 * Một dòng điểm (view vw_score_details).
 * Ba điểm thành phần, totalScore và letterGrade là null khi chưa có đủ dữ liệu.
 */
public record Score(String studentId, String fullName, String classId,
                    String subjectId, String subjectName, int credits,
                    String semesterId, String semesterName,
                    BigDecimal attendanceScore, BigDecimal midtermScore, BigDecimal finalScore,
                    BigDecimal totalScore, String letterGrade) {
}

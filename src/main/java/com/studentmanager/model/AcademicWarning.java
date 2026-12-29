package com.studentmanager.model;

import java.math.BigDecimal;

/**
 * Một lần cảnh báo học tập: sinh viên có điểm trung bình học kỳ thấp hơn ngưỡng.
 *
 * @param threshold ngưỡng áp dụng, học kỳ đầu thấp hơn các học kỳ sau
 * @param warningNumber đây là lần thứ mấy sinh viên bị cảnh báo, tính từ khi nhập học
 */
public record AcademicWarning(String studentId, String fullName, String classId, String semesterName,
                              BigDecimal gpa, BigDecimal threshold, int failedCredits, int warningNumber) {
}

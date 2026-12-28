package com.studentmanager.model;

import java.math.BigDecimal;

/**
 * Số liệu tổng quan của màn hình Thống kê.
 *
 * @param studying số sinh viên đang học
 * @param students số sinh viên ở mọi trạng thái
 * @param results số kết quả môn đã đủ điểm thành phần
 * @param passed số kết quả đạt, tức là từ điểm D trở lên
 * @param averageScore điểm tổng kết trung bình thang 10, null nếu chưa có kết quả nào
 */
public record StatisticsSummary(int studying, int students, int classes, int faculties,
                                int results, int passed, BigDecimal averageScore) {
}

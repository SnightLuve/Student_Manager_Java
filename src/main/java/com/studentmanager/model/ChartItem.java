package com.studentmanager.model;

import java.math.BigDecimal;

/**
 * Một cột của biểu đồ.
 *
 * @param label chữ ngắn dưới chân cột, thường là mã
 * @param description tên đầy đủ, hiện cùng giá trị khi đưa chuột vào cột
 */
public record ChartItem(String label, String description, BigDecimal value) {
}

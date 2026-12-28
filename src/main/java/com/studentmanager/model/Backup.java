package com.studentmanager.model;

import java.time.LocalDateTime;

/**
 * Một bản sao lưu CSDL, đọc từ lịch sử của SQL Server.
 *
 * @param id mã do SQL Server đặt cho từng bản, vì một file .bak có thể chứa nhiều bản
 * @param path đường dẫn file .bak trên máy chạy SQL Server
 * @param size dung lượng, tính bằng byte
 */
public record Backup(String id, LocalDateTime createdAt, String path, long size, String note) {

    public String fileName() {
        return path.substring(Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/')) + 1);
    }
}

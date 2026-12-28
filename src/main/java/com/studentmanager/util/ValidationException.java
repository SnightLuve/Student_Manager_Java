package com.studentmanager.util;

import javax.swing.JComponent;

/** Lỗi dữ liệu nhập không hợp lệ; mang theo ô nhập bị lỗi để đặt focus vào. */
public class ValidationException extends Exception {

    private final transient JComponent field;

    public ValidationException(String message, JComponent field) {
        super(message);
        this.field = field;
    }

    public JComponent getField() {
        return field;
    }
}

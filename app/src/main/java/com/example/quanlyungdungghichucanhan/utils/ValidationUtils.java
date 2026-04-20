package com.example.quanlyungdungghichucanhan.utils;

// Utility class chứa các hàm kiểm tra dữ liệu đầu vào cơ bản.
public final class ValidationUtils {
    // Constructor private để ngăn việc tạo instance của utility class.
    private ValidationUtils() {
    }

    // Trả về true nếu chuỗi null hoặc chỉ gồm khoảng trắng.
    public static boolean isBlank(String value) {
        // Kiểm tra null trước, sau đó loại khoảng trắng và kiểm tra rỗng.
        return value == null || value.trim().isEmpty();
    }
}


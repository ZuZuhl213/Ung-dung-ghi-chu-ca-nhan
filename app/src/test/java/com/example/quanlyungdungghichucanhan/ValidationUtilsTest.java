package com.example.quanlyungdungghichucanhan;

import com.example.quanlyungdungghichucanhan.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// Unit test xác nhận hành vi của ValidationUtils.isBlank.
public class ValidationUtilsTest {

    // Kiểm tra các giá trị null/rỗng/toàn khoảng trắng phải trả về true.
    @Test
    public void isBlank_withNullAndWhitespace_returnsTrue() {
        // Trường hợp null.
        assertTrue(ValidationUtils.isBlank(null));
        // Trường hợp chuỗi rỗng.
        assertTrue(ValidationUtils.isBlank(""));
        // Trường hợp chỉ chứa khoảng trắng.
        assertTrue(ValidationUtils.isBlank("   "));
    }

    // Kiểm tra chuỗi có nội dung thực tế phải trả về false.
    @Test
    public void isBlank_withText_returnsFalse() {
        // Trường hợp có ký tự hợp lệ.
        assertFalse(ValidationUtils.isBlank("Ghi chu hop le"));
    }
}


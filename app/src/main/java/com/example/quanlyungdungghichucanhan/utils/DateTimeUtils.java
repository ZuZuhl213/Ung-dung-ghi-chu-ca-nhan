package com.example.quanlyungdungghichucanhan.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Utility class xử lý định dạng thời gian và tính mốc tuần hiện tại.
public final class DateTimeUtils {
    // Constructor private để tránh khởi tạo class tiện ích.
    private DateTimeUtils() {
    }

    // Định dạng millis thành chuỗi ngày giờ dễ đọc.
    public static String formatDate(long millis) {
        // Sử dụng locale của thiết bị để hiển thị đúng theo người dùng.
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        // Chuyển millis sang Date rồi format ra chuỗi.
        return dateFormat.format(new Date(millis));
    }

    // Lấy thời điểm bắt đầu tuần hiện tại (00:00:00.000 của ngày đầu tuần).
    public static long startOfWeek() {
        // Tạo Calendar tại thời điểm hiện tại.
        Calendar calendar = Calendar.getInstance();
        // Đưa về ngày đầu tuần theo cấu hình locale.
        calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek());
        // Reset phần giờ để ra đúng mốc đầu ngày.
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        // Reset phút.
        calendar.set(Calendar.MINUTE, 0);
        // Reset giây.
        calendar.set(Calendar.SECOND, 0);
        // Reset mili giây.
        calendar.set(Calendar.MILLISECOND, 0);
        // Trả về timestamp millis đã chuẩn hóa.
        return calendar.getTimeInMillis();
    }

    // Lấy thời điểm kết thúc tuần hiện tại (23:59:59.999 của ngày cuối tuần).
    public static long endOfWeek() {
        // Tạo Calendar để tính mốc cuối tuần.
        Calendar calendar = Calendar.getInstance();
        // Bắt đầu từ mốc đầu tuần để tránh sai lệch.
        calendar.setTimeInMillis(startOfWeek());
        // Cộng 7 ngày để tới đầu tuần kế tiếp.
        calendar.add(Calendar.DAY_OF_YEAR, 7);
        // Lùi 1 mili giây để thành cuối tuần hiện tại.
        calendar.add(Calendar.MILLISECOND, -1);
        // Trả về timestamp millis của cuối tuần.
        return calendar.getTimeInMillis();
    }
}

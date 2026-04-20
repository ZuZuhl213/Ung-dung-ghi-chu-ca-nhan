package com.example.quanlyungdungghichucanhan.model;

// Model đại diện cho một ghi chú trong ứng dụng.
public class Note {
    // Khóa chính của ghi chú.
    private long id;
    // Tiêu đề ghi chú.
    private String title;
    // Nội dung chi tiết ghi chú.
    private String content;
    // Thời điểm tạo ghi chú (millis).
    private long createdAt;
    // Khóa ngoại trỏ tới nhãn của ghi chú.
    private long labelId;
    // Tên nhãn (lấy từ join để hiển thị UI).
    private String labelName;

    // Lấy id ghi chú.
    public long getId() {
        // Trả về id hiện tại.
        return id;
    }

    // Cập nhật id ghi chú.
    public void setId(long id) {
        // Gán id mới.
        this.id = id;
    }

    // Lấy tiêu đề ghi chú.
    public String getTitle() {
        // Trả về tiêu đề hiện tại.
        return title;
    }

    // Cập nhật tiêu đề ghi chú.
    public void setTitle(String title) {
        // Gán tiêu đề mới.
        this.title = title;
    }

    // Lấy nội dung ghi chú.
    public String getContent() {
        // Trả về nội dung hiện tại.
        return content;
    }

    // Cập nhật nội dung ghi chú.
    public void setContent(String content) {
        // Gán nội dung mới.
        this.content = content;
    }

    // Lấy thời điểm tạo ghi chú.
    public long getCreatedAt() {
        // Trả về timestamp millis.
        return createdAt;
    }

    // Cập nhật thời điểm tạo ghi chú.
    public void setCreatedAt(long createdAt) {
        // Gán timestamp mới.
        this.createdAt = createdAt;
    }

    // Lấy id nhãn gán cho ghi chú.
    public long getLabelId() {
        // Trả về khóa ngoại label.
        return labelId;
    }

    // Cập nhật id nhãn cho ghi chú.
    public void setLabelId(long labelId) {
        // Gán khóa ngoại label mới.
        this.labelId = labelId;
    }

    // Lấy tên nhãn để hiển thị.
    public String getLabelName() {
        // Trả về tên nhãn đã map.
        return labelName;
    }

    // Cập nhật tên nhãn hiển thị.
    public void setLabelName(String labelName) {
        // Gán tên nhãn mới.
        this.labelName = labelName;
    }
}

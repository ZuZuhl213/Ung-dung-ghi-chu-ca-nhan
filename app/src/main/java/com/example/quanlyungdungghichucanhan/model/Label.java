package com.example.quanlyungdungghichucanhan.model;

// Model đại diện cho nhãn của ghi chú.
public class Label {
    // Khóa chính của nhãn trong bảng labels.
    private long id;
    // Tên hiển thị của nhãn.
    private String name;

    // Constructor rỗng phục vụ mapping dữ liệu.
    public Label() {
    }

    // Constructor đầy đủ giúp tạo nhanh object Label.
    public Label(long id, String name) {
        // Gán id cho đối tượng nhãn.
        this.id = id;
        // Gán tên cho đối tượng nhãn.
        this.name = name;
    }

    // Lấy id của nhãn.
    public long getId() {
        // Trả về id hiện tại.
        return id;
    }

    // Cập nhật id của nhãn.
    public void setId(long id) {
        // Gán id mới.
        this.id = id;
    }

    // Lấy tên nhãn.
    public String getName() {
        // Trả về tên hiện tại.
        return name;
    }

    // Cập nhật tên nhãn.
    public void setName(String name) {
        // Gán tên mới.
        this.name = name;
    }

    // Trả về chuỗi hiển thị của nhãn, dùng tốt cho Spinner/Adapter.
    @Override
    public String toString() {
        // Hiển thị trực tiếp tên nhãn.
        return name;
    }
}

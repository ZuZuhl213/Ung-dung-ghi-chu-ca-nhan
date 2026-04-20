package com.example.quanlyungdungghichucanhan.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlyungdungghichucanhan.db.AppDatabaseHelper;
import com.example.quanlyungdungghichucanhan.model.Label;

import java.util.ArrayList;
import java.util.List;

// Repository chịu trách nhiệm thao tác dữ liệu bảng labels.
public class LabelRepository {

    // Helper dùng để mở DB đọc/ghi.
    private final AppDatabaseHelper dbHelper;

    // Khởi tạo repository với application context để tránh leak Activity.
    public LabelRepository(Context context) {
        // Tạo helper SQLite chung cho các thao tác labels.
        this.dbHelper = new AppDatabaseHelper(context.getApplicationContext());
    }

    // Lấy toàn bộ nhãn, sắp xếp theo tên không phân biệt hoa thường.
    public List<Label> getAllLabels() {
        // Danh sách kết quả trả về cho UI.
        List<Label> labels = new ArrayList<>();
        // Mở DB ở chế độ đọc.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Query toàn bộ cột, không filter, sắp xếp theo tên.
        Cursor cursor = db.query(AppDatabaseHelper.TABLE_LABELS, null, null, null, null, null,
                AppDatabaseHelper.COLUMN_LABEL_NAME + " COLLATE NOCASE ASC");
        // Duyệt từng dòng và map sang object Label.
        while (cursor.moveToNext()) {
            // Tạo object label cho từng record.
            Label label = new Label();
            // Gán id từ cột id.
            label.setId(cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_LABEL_ID)));
            // Gán tên từ cột name.
            label.setName(cursor.getString(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_LABEL_NAME)));
            // Thêm vào danh sách kết quả.
            labels.add(label);
        }
        // Đóng cursor để giải phóng tài nguyên.
        cursor.close();
        // Trả danh sách nhãn.
        return labels;
    }

    // Kiểm tra tên nhãn đã tồn tại chưa, hỗ trợ bỏ qua một id khi edit.
    public boolean isLabelNameExists(String name, Long excludeId) {
        // Mở DB đọc.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // So sánh tên không phân biệt hoa thường.
        String selection = "LOWER(" + AppDatabaseHelper.COLUMN_LABEL_NAME + ") = LOWER(?)";
        // Dùng list để build tham số linh hoạt.
        List<String> args = new ArrayList<>();
        // Thêm tên nhãn đã trim.
        args.add(name.trim());
        // Nếu đang sửa thì loại trừ chính bản ghi hiện tại.
        if (excludeId != null) {
            // Bổ sung điều kiện loại trừ id.
            selection += " AND " + AppDatabaseHelper.COLUMN_LABEL_ID + " <> ?";
            // Thêm giá trị id loại trừ.
            args.add(String.valueOf(excludeId));
        }
        // Query tối thiểu 1 cột id để kiểm tra tồn tại.
        Cursor cursor = db.query(AppDatabaseHelper.TABLE_LABELS,
                new String[]{AppDatabaseHelper.COLUMN_LABEL_ID},
                selection,
                args.toArray(new String[0]),
                null,
                null,
                null,
                "1");
        // Có dữ liệu nghĩa là tên nhãn đã tồn tại.
        boolean exists = cursor.moveToFirst();
        // Đóng cursor sau khi dùng.
        cursor.close();
        // Trả kết quả kiểm tra trùng tên.
        return exists;
    }

    // Thêm mới nhãn và trả về id dòng vừa thêm.
    public long addLabel(String name) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Gói dữ liệu trước khi insert.
        ContentValues values = new ContentValues();
        // Lưu tên nhãn đã trim.
        values.put(AppDatabaseHelper.COLUMN_LABEL_NAME, name.trim());
        // Insert vào bảng labels.
        return db.insert(AppDatabaseHelper.TABLE_LABELS, null, values);
    }

    // Cập nhật tên nhãn theo id.
    public int updateLabel(long id, String name) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Chuẩn bị dữ liệu cập nhật.
        ContentValues values = new ContentValues();
        // Gán tên mới đã trim.
        values.put(AppDatabaseHelper.COLUMN_LABEL_NAME, name.trim());
        // Update dòng có id tương ứng, trả về số dòng bị ảnh hưởng.
        return db.update(AppDatabaseHelper.TABLE_LABELS, values,
                AppDatabaseHelper.COLUMN_LABEL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // Xóa nhãn theo id; trả -1 nếu bị ràng buộc foreign key.
    public int deleteLabel(long id) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Bọc try-catch để xử lý trường hợp nhãn đang được note sử dụng.
        try {
            // Thực hiện xóa theo id.
            return db.delete(AppDatabaseHelper.TABLE_LABELS,
                    AppDatabaseHelper.COLUMN_LABEL_ID + " = ?", new String[]{String.valueOf(id)});
        } catch (SQLiteConstraintException ex) {
            // Trả mã đặc biệt để UI hiển thị thông báo phù hợp.
            return -1;
        }
    }
}


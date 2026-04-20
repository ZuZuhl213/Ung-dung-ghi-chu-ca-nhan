package com.example.quanlyungdungghichucanhan.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlyungdungghichucanhan.db.AppDatabaseHelper;
import com.example.quanlyungdungghichucanhan.model.Note;

import java.util.ArrayList;
import java.util.List;

// Repository thao tác dữ liệu bảng notes và các truy vấn báo cáo.
public class NoteRepository {

    // Helper mở kết nối SQLite.
    private final AppDatabaseHelper dbHelper;

    // Khởi tạo repository với application context.
    public NoteRepository(Context context) {
        // Tạo helper DB để dùng lại cho các thao tác note.
        this.dbHelper = new AppDatabaseHelper(context.getApplicationContext());
    }

    // Lấy danh sách note theo từ khóa, nhãn và thứ tự ngày tạo.
    public List<Note> getNotes(String keyword, long labelId, boolean newestFirst) {
        // Mở DB đọc.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Dùng StringBuilder để ghép câu SQL động.
        StringBuilder query = new StringBuilder();
        // Danh sách tham số bind an toàn cho rawQuery.
        List<String> args = new ArrayList<>();

        // Chọn các cột note và tên nhãn bằng join.
        query.append("SELECT n.").append(AppDatabaseHelper.COLUMN_NOTE_ID).append(", n.")
                .append(AppDatabaseHelper.COLUMN_NOTE_TITLE).append(", n.")
                .append(AppDatabaseHelper.COLUMN_NOTE_CONTENT).append(", n.")
                .append(AppDatabaseHelper.COLUMN_NOTE_CREATED_AT).append(", n.")
                .append(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID).append(", l.")
                .append(AppDatabaseHelper.COLUMN_LABEL_NAME)
                .append(" FROM ").append(AppDatabaseHelper.TABLE_NOTES).append(" n")
                .append(" INNER JOIN ").append(AppDatabaseHelper.TABLE_LABELS).append(" l")
                .append(" ON n.").append(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID)
                .append(" = l.").append(AppDatabaseHelper.COLUMN_LABEL_ID)
                .append(" WHERE 1 = 1");

        // Nếu có từ khóa thì tìm trong cả title và content.
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.append(" AND (n.").append(AppDatabaseHelper.COLUMN_NOTE_TITLE).append(" LIKE ?")
                    .append(" OR n.").append(AppDatabaseHelper.COLUMN_NOTE_CONTENT).append(" LIKE ?)");
            // Tạo pattern LIKE với wildcard.
            String key = "%" + keyword.trim() + "%";
            // Bind cho title LIKE.
            args.add(key);
            // Bind cho content LIKE.
            args.add(key);
        }

        // Nếu chọn nhãn cụ thể thì thêm điều kiện label_id.
        if (labelId > 0) {
            query.append(" AND n.").append(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID).append(" = ?");
            // Bind id nhãn được chọn.
            args.add(String.valueOf(labelId));
        }

        // Sắp xếp theo thời gian tạo mới nhất/cũ nhất.
        query.append(" ORDER BY n.").append(AppDatabaseHelper.COLUMN_NOTE_CREATED_AT)
                .append(newestFirst ? " DESC" : " ASC");

        // Chạy rawQuery với câu SQL đã ghép và tham số bind.
        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));
        // Map toàn bộ cursor thành danh sách Note.
        List<Note> notes = mapNotes(cursor);
        // Đóng cursor để tránh rò rỉ tài nguyên.
        cursor.close();
        // Trả danh sách cho tầng UI.
        return notes;
    }

    // Lấy chi tiết một note theo id.
    public Note getNoteById(long noteId) {
        // Mở DB đọc.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Query join để lấy cả tên nhãn cho màn detail.
        String query = "SELECT n." + AppDatabaseHelper.COLUMN_NOTE_ID + ", n." + AppDatabaseHelper.COLUMN_NOTE_TITLE
                + ", n." + AppDatabaseHelper.COLUMN_NOTE_CONTENT + ", n." + AppDatabaseHelper.COLUMN_NOTE_CREATED_AT
                + ", n." + AppDatabaseHelper.COLUMN_NOTE_LABEL_ID + ", l." + AppDatabaseHelper.COLUMN_LABEL_NAME
                + " FROM " + AppDatabaseHelper.TABLE_NOTES + " n INNER JOIN " + AppDatabaseHelper.TABLE_LABELS + " l"
                + " ON n." + AppDatabaseHelper.COLUMN_NOTE_LABEL_ID + " = l." + AppDatabaseHelper.COLUMN_LABEL_ID
                + " WHERE n." + AppDatabaseHelper.COLUMN_NOTE_ID + " = ?";
        // Thực thi query với noteId.
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(noteId)});
        // Khởi tạo null để xử lý trường hợp không tìm thấy.
        Note note = null;
        // Nếu có dòng đầu tiên thì map sang object.
        if (cursor.moveToFirst()) {
            note = mapNote(cursor);
        }
        // Đóng cursor sau khi đọc.
        cursor.close();
        // Trả về note hoặc null nếu không tồn tại.
        return note;
    }

    // Thêm mới ghi chú và trả về id dòng vừa tạo.
    public long addNote(Note note) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Đóng gói dữ liệu trước khi insert.
        ContentValues values = new ContentValues();
        // Lưu title đã loại khoảng trắng dư ở đầu/cuối.
        values.put(AppDatabaseHelper.COLUMN_NOTE_TITLE, note.getTitle().trim());
        // Lưu content đã trim.
        values.put(AppDatabaseHelper.COLUMN_NOTE_CONTENT, note.getContent().trim());
        // Lưu thời điểm tạo.
        values.put(AppDatabaseHelper.COLUMN_NOTE_CREATED_AT, note.getCreatedAt());
        // Lưu id nhãn.
        values.put(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID, note.getLabelId());
        // Insert vào bảng notes.
        return db.insert(AppDatabaseHelper.TABLE_NOTES, null, values);
    }

    // Cập nhật nội dung ghi chú hiện có theo id.
    public int updateNote(Note note) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Chuẩn bị dữ liệu cần cập nhật.
        ContentValues values = new ContentValues();
        // Cập nhật title.
        values.put(AppDatabaseHelper.COLUMN_NOTE_TITLE, note.getTitle().trim());
        // Cập nhật content.
        values.put(AppDatabaseHelper.COLUMN_NOTE_CONTENT, note.getContent().trim());
        // Cập nhật nhãn.
        values.put(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID, note.getLabelId());
        // Thực thi update theo id và trả số dòng ảnh hưởng.
        return db.update(AppDatabaseHelper.TABLE_NOTES, values,
                AppDatabaseHelper.COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(note.getId())});
    }

    // Xóa ghi chú theo id.
    public int deleteNote(long noteId) {
        // Mở DB ghi.
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Xóa dòng theo id và trả số dòng đã xóa.
        return db.delete(AppDatabaseHelper.TABLE_NOTES,
                AppDatabaseHelper.COLUMN_NOTE_ID + " = ?", new String[]{String.valueOf(noteId)});
    }

    // Lấy nhanh danh sách note theo label id.
    public List<Note> getNotesByLabel(long labelId) {
        // Reuse hàm getNotes với keyword rỗng và sort mới nhất trước.
        return getNotes(null, labelId, true);
    }

    // Truy vấn ghi chú chứa từ khóa "họp" trong tuần hiện tại.
    public List<Note> getMeetingNotesThisWeek() {
        // Mở DB đọc.
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Tính mốc đầu tuần.
        long startOfWeek = com.example.quanlyungdungghichucanhan.utils.DateTimeUtils.startOfWeek();
        // Tính mốc cuối tuần.
        long endOfWeek = com.example.quanlyungdungghichucanhan.utils.DateTimeUtils.endOfWeek();
        // SQL lọc theo từ khóa và khoảng thời gian.
        String query = "SELECT n." + AppDatabaseHelper.COLUMN_NOTE_ID + ", n." + AppDatabaseHelper.COLUMN_NOTE_TITLE
                + ", n." + AppDatabaseHelper.COLUMN_NOTE_CONTENT + ", n." + AppDatabaseHelper.COLUMN_NOTE_CREATED_AT
                + ", n." + AppDatabaseHelper.COLUMN_NOTE_LABEL_ID + ", l." + AppDatabaseHelper.COLUMN_LABEL_NAME
                + " FROM " + AppDatabaseHelper.TABLE_NOTES + " n INNER JOIN " + AppDatabaseHelper.TABLE_LABELS + " l"
                + " ON n." + AppDatabaseHelper.COLUMN_NOTE_LABEL_ID + " = l." + AppDatabaseHelper.COLUMN_LABEL_ID
                + " WHERE (n." + AppDatabaseHelper.COLUMN_NOTE_TITLE + " LIKE ? OR n." + AppDatabaseHelper.COLUMN_NOTE_CONTENT + " LIKE ?)"
                + " AND n." + AppDatabaseHelper.COLUMN_NOTE_CREATED_AT + " BETWEEN ? AND ?"
                + " ORDER BY n." + AppDatabaseHelper.COLUMN_NOTE_CREATED_AT + " DESC";
        // Bind từ khóa và khoảng tuần để chạy query.
        Cursor cursor = db.rawQuery(query, new String[]{"%họp%", "%họp%", String.valueOf(startOfWeek), String.valueOf(endOfWeek)});
        // Map kết quả thành list Note.
        List<Note> notes = mapNotes(cursor);
        // Đóng cursor.
        cursor.close();
        // Trả kết quả report.
        return notes;
    }

    // Map toàn bộ dòng trong cursor sang danh sách Note.
    private List<Note> mapNotes(Cursor cursor) {
        // Danh sách kết quả.
        List<Note> notes = new ArrayList<>();
        // Duyệt từng dòng cursor.
        while (cursor.moveToNext()) {
            // Map từng dòng và thêm vào list.
            notes.add(mapNote(cursor));
        }
        // Trả list đã map.
        return notes;
    }

    // Map một dòng cursor thành object Note.
    private Note mapNote(Cursor cursor) {
        // Tạo object note rỗng.
        Note note = new Note();
        // Gán id.
        note.setId(cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_NOTE_ID)));
        // Gán title.
        note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_NOTE_TITLE)));
        // Gán content.
        note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_NOTE_CONTENT)));
        // Gán createdAt.
        note.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_NOTE_CREATED_AT)));
        // Gán labelId.
        note.setLabelId(cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_NOTE_LABEL_ID)));
        // Gán labelName lấy từ bảng labels.
        note.setLabelName(cursor.getString(cursor.getColumnIndexOrThrow(AppDatabaseHelper.COLUMN_LABEL_NAME)));
        // Trả object đã map.
        return note;
    }
}


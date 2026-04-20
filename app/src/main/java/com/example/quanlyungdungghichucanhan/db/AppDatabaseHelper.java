package com.example.quanlyungdungghichucanhan.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

// SQLiteOpenHelper quản lý tạo mới/nâng cấp database cho ứng dụng ghi chú.
public class AppDatabaseHelper extends SQLiteOpenHelper {

    // Tên file database vật lý được lưu trong thư mục databases của app.
    public static final String DATABASE_NAME = "notes_app.db";
    // Phiên bản schema hiện tại; tăng số này khi thay đổi cấu trúc bảng.
    public static final int DATABASE_VERSION = 1;

    // Tên bảng nhãn.
    public static final String TABLE_LABELS = "labels";
    // Cột id của bảng nhãn.
    public static final String COLUMN_LABEL_ID = "id";
    // Cột tên nhãn.
    public static final String COLUMN_LABEL_NAME = "name";

    // Tên bảng ghi chú.
    public static final String TABLE_NOTES = "notes";
    // Cột id của bảng ghi chú.
    public static final String COLUMN_NOTE_ID = "id";
    // Cột tiêu đề ghi chú.
    public static final String COLUMN_NOTE_TITLE = "title";
    // Cột nội dung ghi chú.
    public static final String COLUMN_NOTE_CONTENT = "content";
    // Cột thời gian tạo ghi chú dạng millis.
    public static final String COLUMN_NOTE_CREATED_AT = "created_at";
    // Cột khóa ngoại trỏ tới bảng labels.
    public static final String COLUMN_NOTE_LABEL_ID = "label_id";

    // Khởi tạo helper với context ứng dụng.
    public AppDatabaseHelper(@Nullable Context context) {
        // Truyền tên DB, không dùng custom cursor factory, và version schema.
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Bật các cấu hình DB trước khi mở DB chính thức.
    @Override
    public void onConfigure(SQLiteDatabase db) {
        // Gọi hành vi mặc định của lớp cha.
        super.onConfigure(db);
        // Bật kiểm tra foreign key để đảm bảo toàn vẹn dữ liệu.
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Tạo schema lần đầu khi DB chưa tồn tại.
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng labels với tên nhãn duy nhất.
        db.execSQL("CREATE TABLE " + TABLE_LABELS + " ("
                + COLUMN_LABEL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_LABEL_NAME + " TEXT NOT NULL UNIQUE)");

        // Tạo bảng notes có foreign key tới bảng labels.
        db.execSQL("CREATE TABLE " + TABLE_NOTES + " ("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NOTE_TITLE + " TEXT NOT NULL, "
                + COLUMN_NOTE_CONTENT + " TEXT NOT NULL, "
                + COLUMN_NOTE_CREATED_AT + " INTEGER NOT NULL, "
                + COLUMN_NOTE_LABEL_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COLUMN_NOTE_LABEL_ID + ") REFERENCES "
                + TABLE_LABELS + "(" + COLUMN_LABEL_ID + ") ON UPDATE CASCADE ON DELETE RESTRICT)");

        // Seed nhãn mặc định: Công việc.
        db.execSQL("INSERT INTO " + TABLE_LABELS + "(" + COLUMN_LABEL_NAME + ") VALUES ('Công việc')");
        // Seed nhãn mặc định: Học tập.
        db.execSQL("INSERT INTO " + TABLE_LABELS + "(" + COLUMN_LABEL_NAME + ") VALUES ('Học tập')");
        // Seed nhãn mặc định: Cá nhân.
        db.execSQL("INSERT INTO " + TABLE_LABELS + "(" + COLUMN_LABEL_NAME + ") VALUES ('Cá nhân')");

        // Lấy thời điểm hiện tại để seed dữ liệu ghi chú mẫu.
        long now = System.currentTimeMillis();
        // Seed một ghi chú liên quan họp để demo report tuần.
        db.execSQL("INSERT INTO " + TABLE_NOTES + "(" + COLUMN_NOTE_TITLE + ", " + COLUMN_NOTE_CONTENT + ", " + COLUMN_NOTE_CREATED_AT + ", " + COLUMN_NOTE_LABEL_ID + ") "
                + "VALUES ('Họp sprint', 'Chuẩn bị báo cáo và backlog cho cuộc họp team.', " + now + ", 1)");
        // Seed một ghi chú học tập để demo dữ liệu đa dạng.
        db.execSQL("INSERT INTO " + TABLE_NOTES + "(" + COLUMN_NOTE_TITLE + ", " + COLUMN_NOTE_CONTENT + ", " + COLUMN_NOTE_CREATED_AT + ", " + COLUMN_NOTE_LABEL_ID + ") "
                + "VALUES ('Luyện SQL', 'Ôn tập join, subquery và transaction cho bài kiểm tra.', " + now + ", 2)");
    }

    // Nâng cấp schema khi DATABASE_VERSION tăng.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xóa bảng notes cũ trước để tránh lỗi phụ thuộc foreign key.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        // Xóa bảng labels cũ.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LABELS);
        // Tạo lại schema mới và seed dữ liệu mặc định.
        onCreate(db);
    }
}


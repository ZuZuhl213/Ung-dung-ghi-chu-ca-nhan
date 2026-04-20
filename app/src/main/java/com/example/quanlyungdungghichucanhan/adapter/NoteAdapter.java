package com.example.quanlyungdungghichucanhan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.model.Note;
import com.example.quanlyungdungghichucanhan.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

// Adapter hiển thị danh sách ghi chú trên RecyclerView của Home/Report.
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    // Callback gửi sự kiện click item note về Fragment/Activity.
    public interface NoteActionListener {
        // Được gọi khi người dùng chọn một ghi chú.
        void onNoteClick(Note note);
    }

    // Listener nhận sự kiện từ item.
    private final NoteActionListener listener;
    // Danh sách dữ liệu hiện tại của adapter.
    private final List<Note> notes = new ArrayList<>();

    // Khởi tạo adapter với listener bắt sự kiện click.
    public NoteAdapter(NoteActionListener listener) {
        // Lưu callback để dùng khi bind item.
        this.listener = listener;
    }

    // Cập nhật dữ liệu mới cho RecyclerView.
    public void submitList(List<Note> newNotes) {
        // Xóa dữ liệu cũ.
        notes.clear();
        // Thêm toàn bộ dữ liệu mới.
        notes.addAll(newNotes);
        // Thông báo adapter refresh danh sách.
        notifyDataSetChanged();
    }

    // Tạo ViewHolder mới khi RecyclerView cần item view.
    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout item_note.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        // Trả về holder chứa các view con của item.
        return new NoteViewHolder(view);
    }

    // Bind dữ liệu note tại vị trí position lên UI item.
    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        // Lấy note tương ứng vị trí hiện tại.
        Note note = notes.get(position);
        // Gán tiêu đề lên TextView.
        holder.titleText.setText(note.getTitle());
        // Gán nội dung preview lên TextView.
        holder.previewText.setText(note.getContent());
        // Gán tên nhãn lên chip/text.
        holder.labelText.setText(note.getLabelName());
        // Gán ngày tạo đã format.
        holder.dateText.setText(DateTimeUtils.formatDate(note.getCreatedAt()));
        // Bắt sự kiện click toàn bộ item.
        holder.itemView.setOnClickListener(v -> listener.onNoteClick(note));
    }

    // Trả số lượng item hiện có.
    @Override
    public int getItemCount() {
        // Số phần tử trong danh sách notes.
        return notes.size();
    }

    // ViewHolder giữ reference tới view con để bind nhanh hơn.
    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        // Text hiển thị tiêu đề ghi chú.
        TextView titleText;
        // Text hiển thị preview nội dung.
        TextView previewText;
        // Text/Chip hiển thị nhãn.
        TextView labelText;
        // Text hiển thị ngày tạo.
        TextView dateText;

        // Khởi tạo holder và tìm các view con theo id.
        public NoteViewHolder(@NonNull View itemView) {
            // Gọi constructor cha với root view của item.
            super(itemView);
            // Ánh xạ view tiêu đề.
            titleText = itemView.findViewById(R.id.noteTitleText);
            // Ánh xạ view preview.
            previewText = itemView.findViewById(R.id.notePreviewText);
            // Ánh xạ view nhãn.
            labelText = itemView.findViewById(R.id.noteLabelChip);
            // Ánh xạ view ngày.
            dateText = itemView.findViewById(R.id.noteDateText);
        }
    }
}


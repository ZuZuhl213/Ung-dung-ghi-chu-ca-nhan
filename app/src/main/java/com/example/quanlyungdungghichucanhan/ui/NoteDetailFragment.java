package com.example.quanlyungdungghichucanhan.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.data.NoteRepository;
import com.example.quanlyungdungghichucanhan.model.Note;
import com.example.quanlyungdungghichucanhan.utils.DateTimeUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

// Fragment hiển thị chi tiết một ghi chú và hỗ trợ sửa/xóa.
public class NoteDetailFragment extends Fragment {

    // Contract callback để yêu cầu Activity điều hướng sang màn sửa.
    public interface NoteDetailNavigator {
        // Được gọi khi user bấm nút sửa ghi chú.
        void onEditNoteRequested(long noteId);
    }

    // Key truyền note id qua arguments.
    private static final String ARG_NOTE_ID = "arg_note_id";

    // Id ghi chú cần hiển thị chi tiết.
    private long noteId;
    // Repository truy cập dữ liệu note.
    private NoteRepository noteRepository;
    // Navigator callback về Activity host.
    private NoteDetailNavigator navigator;

    // Factory method tạo fragment mới kèm noteId.
    public static NoteDetailFragment newInstance(long noteId) {
        // Tạo instance fragment.
        NoteDetailFragment fragment = new NoteDetailFragment();
        // Tạo bundle chứa tham số đầu vào.
        Bundle args = new Bundle();
        // Đưa note id vào bundle.
        args.putLong(ARG_NOTE_ID, noteId);
        // Gắn arguments vào fragment.
        fragment.setArguments(args);
        // Trả về fragment đã cấu hình.
        return fragment;
    }

    // Lấy navigator khi fragment attach vào context.
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Chỉ gán navigator nếu Activity có implement interface.
        if (context instanceof NoteDetailNavigator) {
            navigator = (NoteDetailNavigator) context;
        }
    }

    // Inflate layout chi tiết ghi chú.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_detail, container, false);
    }

    // Khởi tạo UI, nạp dữ liệu note và bắt sự kiện nút bấm.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Khởi tạo repository.
        noteRepository = new NoteRepository(requireContext());
        // Đọc noteId từ arguments, mặc định 0 nếu thiếu.
        noteId = getArguments() != null ? getArguments().getLong(ARG_NOTE_ID, 0) : 0;

        // Ánh xạ các view hiển thị dữ liệu.
        TextView title = view.findViewById(R.id.detailTitleText);
        TextView content = view.findViewById(R.id.detailContentText);
        TextView label = view.findViewById(R.id.detailLabelText);
        TextView date = view.findViewById(R.id.detailDateText);
        // Ánh xạ các nút thao tác.
        Button editButton = view.findViewById(R.id.editNoteButton);
        Button deleteButton = view.findViewById(R.id.deleteNoteButton);

        // Lấy note theo id để hiển thị.
        Note note = noteRepository.getNoteById(noteId);
        // Nếu không tìm thấy note thì thông báo và quay lại.
        if (note == null) {
            Snackbar.make(view, R.string.message_note_not_found, Snackbar.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
            return;
        }

        // Gán dữ liệu note lên các view.
        title.setText(note.getTitle());
        content.setText(note.getContent());
        label.setText(note.getLabelName());
        date.setText(DateTimeUtils.formatDate(note.getCreatedAt()));

        // Xử lý bấm sửa: callback về Activity để điều hướng.
        editButton.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.onEditNoteRequested(noteId);
            }
        });

        // Xử lý bấm xóa: hiển thị dialog xác nhận trước khi xóa thật.
        deleteButton.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_note_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    // Xóa note khỏi DB.
                    noteRepository.deleteNote(noteId);
                    // Hiển thị snackbar phản hồi thành công.
                    Snackbar.make(requireView(), R.string.message_note_deleted, Snackbar.LENGTH_SHORT).show();
                    // Quay lại màn trước sau khi xóa.
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .show());
    }
}


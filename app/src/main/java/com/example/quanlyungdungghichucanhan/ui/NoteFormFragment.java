package com.example.quanlyungdungghichucanhan.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.data.LabelRepository;
import com.example.quanlyungdungghichucanhan.data.NoteRepository;
import com.example.quanlyungdungghichucanhan.model.Label;
import com.example.quanlyungdungghichucanhan.model.Note;
import com.example.quanlyungdungghichucanhan.utils.ValidationUtils;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

// Fragment form thêm/sửa ghi chú, có validate dữ liệu trước khi lưu DB.
public class NoteFormFragment extends Fragment {

    // Key truyền id note vào arguments; id = 0 nghĩa là thêm mới.
    private static final String ARG_NOTE_ID = "arg_note_id";

    // Id note đang chỉnh sửa (0 nếu thêm mới).
    private long noteId;
    // Repository thao tác note.
    private NoteRepository noteRepository;
    // Repository lấy danh sách nhãn cho spinner.
    private LabelRepository labelRepository;
    // Layout chứa lỗi cho title.
    private TextInputLayout titleLayout;
    // Layout chứa lỗi cho content.
    private TextInputLayout contentLayout;
    // Ô nhập tiêu đề.
    private TextInputEditText titleEditText;
    // Ô nhập nội dung.
    private TextInputEditText contentEditText;
    // Spinner chọn nhãn.
    private Spinner labelSpinner;
    // Danh sách nhãn đang bind vào spinner.
    private final List<Label> labels = new ArrayList<>();

    // Factory method tạo instance NoteFormFragment với noteId.
    public static NoteFormFragment newInstance(long noteId) {
        // Tạo fragment mới.
        NoteFormFragment fragment = new NoteFormFragment();
        // Tạo bundle arguments.
        Bundle args = new Bundle();
        // Đưa noteId vào arguments.
        args.putLong(ARG_NOTE_ID, noteId);
        // Gắn arguments vào fragment.
        fragment.setArguments(args);
        // Trả fragment đã cấu hình.
        return fragment;
    }

    // Inflate layout form note.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_form, container, false);
    }

    // Khởi tạo view, load nhãn và bind dữ liệu cũ nếu là chế độ sửa.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Khởi tạo repository note.
        noteRepository = new NoteRepository(requireContext());
        // Khởi tạo repository label.
        labelRepository = new LabelRepository(requireContext());
        // Đọc noteId từ arguments.
        noteId = getArguments() != null ? getArguments().getLong(ARG_NOTE_ID, 0) : 0;

        // Ánh xạ các view nhập liệu và nút lưu.
        titleLayout = view.findViewById(R.id.noteTitleLayout);
        contentLayout = view.findViewById(R.id.noteContentLayout);
        titleEditText = view.findViewById(R.id.noteTitleEditText);
        contentEditText = view.findViewById(R.id.noteContentEditText);
        labelSpinner = view.findViewById(R.id.noteLabelSpinner);
        Button saveButton = view.findViewById(R.id.saveNoteButton);

        // Tải danh sách nhãn cho spinner.
        loadLabels();

        // Nếu có noteId thì chuyển sang chế độ edit và bind dữ liệu cũ.
        if (noteId > 0) {
            bindNote(noteId);
        }

        // Lưu note khi người dùng bấm nút Save.
        saveButton.setOnClickListener(v -> saveNote());
    }

    // Lấy labels từ DB và bind vào spinner.
    private void loadLabels() {
        // Xóa danh sách cũ để tránh trùng.
        labels.clear();
        // Thêm dữ liệu nhãn mới từ DB.
        labels.addAll(labelRepository.getAllLabels());
        // Tạo spinner adapter dùng list labels.
        ArrayAdapter<Label> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels);
        // Gắn adapter vào spinner.
        labelSpinner.setAdapter(adapter);
    }

    // Nạp dữ liệu note cũ lên form khi ở chế độ sửa.
    private void bindNote(long id) {
        // Lấy note theo id.
        Note note = noteRepository.getNoteById(id);
        // Nếu không tìm thấy thì thoát sớm.
        if (note == null) {
            return;
        }
        // Đổ title lên input.
        titleEditText.setText(note.getTitle());
        // Đổ content lên input.
        contentEditText.setText(note.getContent());
        // Duyệt danh sách label để chọn đúng item trong spinner.
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i).getId() == note.getLabelId()) {
                labelSpinner.setSelection(i);
                break;
            }
        }
    }

    // Validate dữ liệu form và thực hiện insert/update note.
    private void saveNote() {
        // Reset lỗi cũ trước khi validate lại.
        titleLayout.setError(null);
        contentLayout.setError(null);

        // Lấy title người dùng nhập, fallback rỗng nếu null.
        String title = titleEditText.getText() != null ? titleEditText.getText().toString() : "";
        // Lấy content người dùng nhập, fallback rỗng nếu null.
        String content = contentEditText.getText() != null ? contentEditText.getText().toString() : "";
        // Lấy nhãn đang chọn từ spinner.
        Label selectedLabel = (Label) labelSpinner.getSelectedItem();

        // Cờ kết quả validate tổng.
        boolean isValid = true;
        // Validate title bắt buộc không rỗng.
        if (ValidationUtils.isBlank(title)) {
            titleLayout.setError(getString(R.string.error_title_required));
            isValid = false;
        }
        // Validate content bắt buộc không rỗng.
        if (ValidationUtils.isBlank(content)) {
            contentLayout.setError(getString(R.string.error_content_required));
            isValid = false;
        }
        // Validate phải chọn nhãn hợp lệ.
        if (selectedLabel == null) {
            Snackbar.make(requireView(), R.string.error_select_label, Snackbar.LENGTH_SHORT).show();
            isValid = false;
        }
        // Nếu có lỗi validate thì dừng lưu.
        if (!isValid) {
            return;
        }

        // Tạo object note từ dữ liệu form.
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setLabelId(selectedLabel.getId());

        // Nếu có noteId thì update, ngược lại insert mới.
        if (noteId > 0) {
            // Gán id cho object để update đúng bản ghi.
            note.setId(noteId);
            noteRepository.updateNote(note);
            Snackbar.make(requireView(), R.string.message_note_updated, Snackbar.LENGTH_SHORT).show();
        } else {
            // Gán thời điểm tạo cho note mới.
            note.setCreatedAt(System.currentTimeMillis());
            noteRepository.addNote(note);
            Snackbar.make(requireView(), R.string.message_note_added, Snackbar.LENGTH_SHORT).show();
        }
        // Quay lại màn trước sau khi lưu thành công.
        requireActivity().getSupportFragmentManager().popBackStack();
    }
}


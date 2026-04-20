package com.example.quanlyungdungghichucanhan.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.adapter.NoteAdapter;
import com.example.quanlyungdungghichucanhan.data.LabelRepository;
import com.example.quanlyungdungghichucanhan.data.NoteRepository;
import com.example.quanlyungdungghichucanhan.model.Label;

import java.util.ArrayList;
import java.util.List;

// Fragment báo cáo: hiển thị note theo nhãn và note chứa từ khóa "họp" trong tuần.
public class ReportFragment extends Fragment {

    // Repository truy vấn notes phục vụ report.
    private NoteRepository noteRepository;
    // Repository lấy danh sách labels để lọc report theo nhãn.
    private LabelRepository labelRepository;
    // Cache labels cho spinner.
    private final List<Label> labels = new ArrayList<>();

    // Spinner chọn nhãn cho report theo nhãn.
    private Spinner reportLabelSpinner;
    // Adapter list note theo nhãn.
    private NoteAdapter byLabelAdapter;
    // Adapter list note chứa "họp" trong tuần.
    private NoteAdapter meetingAdapter;
    // Empty state cho danh sách theo nhãn.
    private TextView byLabelEmpty;
    // Empty state cho danh sách họp tuần.
    private TextView meetingEmpty;

    // Inflate layout report.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    // Khởi tạo adapter, recycler view, spinner và nạp dữ liệu report.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Tạo repository note.
        noteRepository = new NoteRepository(requireContext());
        // Tạo repository label.
        labelRepository = new LabelRepository(requireContext());

        // Ánh xạ spinner chọn label.
        reportLabelSpinner = view.findViewById(R.id.reportLabelSpinner);
        // Ánh xạ recycler theo nhãn.
        RecyclerView byLabelRecycler = view.findViewById(R.id.reportByLabelRecyclerView);
        // Ánh xạ recycler theo từ khóa họp trong tuần.
        RecyclerView meetingRecycler = view.findViewById(R.id.reportMeetingRecyclerView);
        // Ánh xạ empty state theo nhãn.
        byLabelEmpty = view.findViewById(R.id.reportByLabelEmptyText);
        // Ánh xạ empty state họp tuần.
        meetingEmpty = view.findViewById(R.id.reportMeetingEmptyText);

        // Adapter chỉ hiển thị, không cần xử lý click trong màn report.
        byLabelAdapter = new NoteAdapter(note -> { });
        // Adapter cho danh sách meeting notes.
        meetingAdapter = new NoteAdapter(note -> { });

        // Cấu hình recycler theo nhãn dạng list dọc.
        byLabelRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        byLabelRecycler.setAdapter(byLabelAdapter);

        // Cấu hình recycler meeting dạng list dọc.
        meetingRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        meetingRecycler.setAdapter(meetingAdapter);

        // Setup spinner lọc theo nhãn.
        setupLabelSpinner();
        // Tải dữ liệu report họp theo tuần.
        loadMeetingNotes();
    }

    // Hàm public để Activity gọi khi labels thay đổi.
    public void reloadData() {
        // Chỉ reload khi fragment đang attach hợp lệ.
        if (isAdded()) {
            setupLabelSpinner();
            loadMeetingNotes();
        }
    }

    // Nạp labels vào spinner và bắt sự kiện đổi nhãn.
    private void setupLabelSpinner() {
        // Xóa dữ liệu labels cũ.
        labels.clear();
        // Thêm labels mới từ DB.
        labels.addAll(labelRepository.getAllLabels());
        // Tạo adapter cho spinner.
        ArrayAdapter<Label> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels);
        // Gắn adapter vào spinner.
        reportLabelSpinner.setAdapter(adapter);
        // Khi chọn label thì tải lại báo cáo theo nhãn.
        reportLabelSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                loadByLabel();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        // Tải ngay dữ liệu theo nhãn hiện tại.
        loadByLabel();
    }

    // Tải danh sách note theo nhãn đang chọn trên spinner.
    private void loadByLabel() {
        // Lấy label hiện tại.
        Label selected = (Label) reportLabelSpinner.getSelectedItem();
        // Nếu chưa có label thì clear list và hiện empty state.
        if (selected == null) {
            byLabelAdapter.submitList(new ArrayList<>());
            byLabelEmpty.setVisibility(View.VISIBLE);
            return;
        }
        // Query notes theo label id.
        List<com.example.quanlyungdungghichucanhan.model.Note> notes = noteRepository.getNotesByLabel(selected.getId());
        // Đẩy dữ liệu lên adapter.
        byLabelAdapter.submitList(notes);
        // Hiển thị/ẩn empty state tương ứng.
        byLabelEmpty.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Tải danh sách ghi chú có từ khóa họp trong tuần này.
    private void loadMeetingNotes() {
        // Query report meeting notes tuần hiện tại.
        List<com.example.quanlyungdungghichucanhan.model.Note> meetingNotes = noteRepository.getMeetingNotesThisWeek();
        // Cập nhật adapter.
        meetingAdapter.submitList(meetingNotes);
        // Hiển thị/ẩn empty state theo dữ liệu.
        meetingEmpty.setVisibility(meetingNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }
}


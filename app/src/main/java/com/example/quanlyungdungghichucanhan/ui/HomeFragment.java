package com.example.quanlyungdungghichucanhan.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;

import java.util.ArrayList;
import java.util.List;

// Fragment màn hình chính: hiển thị danh sách note, tìm kiếm, lọc nhãn và sắp xếp.
public class HomeFragment extends Fragment {

    // Contract để fragment gửi sự kiện điều hướng về Activity host.
    public interface HomeNavigator {
        // Yêu cầu mở màn thêm mới note.
        void onAddNoteRequested();

        // Yêu cầu mở màn chi tiết note đã chọn.
        void onNoteSelected(long noteId);
    }

    // Repository thao tác dữ liệu note.
    private NoteRepository noteRepository;
    // Repository thao tác dữ liệu nhãn để đổ filter.
    private LabelRepository labelRepository;
    // Adapter RecyclerView của danh sách note.
    private NoteAdapter noteAdapter;
    // Biến navigator để callback sang Activity.
    private HomeNavigator navigator;

    // SearchBar hiển thị keyword đã nhập.
    private SearchBar searchBar;
    // SearchView popup nhập từ khóa tìm kiếm.
    private SearchView searchView;
    // Spinner lọc ghi chú theo nhãn.
    private Spinner labelFilterSpinner;
    // Nút đổi thứ tự sort tăng/giảm theo thời gian.
    private ImageButton sortButton;
    // Text empty state khi danh sách rỗng.
    private TextView emptyText;

    // Danh sách nhãn dùng cho spinner (bao gồm mục "Tất cả").
    private final List<Label> labels = new ArrayList<>();
    // Cờ trạng thái sort: true = mới nhất trước.
    private boolean newestFirst = true;
    // Từ khóa tìm kiếm hiện tại.
    private String keyword = "";

    // Gắn fragment vào context và lấy navigator nếu Activity có implement.
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof HomeNavigator) {
            navigator = (HomeNavigator) context;
        }
    }

    // Tạo view của fragment từ XML.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate layout màn Home.
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    // Khởi tạo UI, adapter, listener và tải dữ liệu ban đầu.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Tạo repository note.
        noteRepository = new NoteRepository(requireContext());
        // Tạo repository label.
        labelRepository = new LabelRepository(requireContext());

        // Ánh xạ SearchBar.
        searchBar = view.findViewById(R.id.homeSearchBar);
        // Ánh xạ SearchView.
        searchView = view.findViewById(R.id.homeSearchView);
        // Ánh xạ spinner lọc nhãn.
        labelFilterSpinner = view.findViewById(R.id.labelFilterSpinner);
        // Ánh xạ nút sort.
        sortButton = view.findViewById(R.id.sortButton);
        // Ánh xạ text empty state.
        emptyText = view.findViewById(R.id.emptyStateText);
        // Ánh xạ FAB thêm note.
        FloatingActionButton addFab = view.findViewById(R.id.addNoteFab);
        // Ánh xạ RecyclerView danh sách note.
        RecyclerView noteRecycler = view.findViewById(R.id.noteRecyclerView);

        // Tạo adapter và xử lý click item note.
        noteAdapter = new NoteAdapter(note -> {
            if (navigator != null) {
                navigator.onNoteSelected(note.getId());
            }
        });
        // Thiết lập layout manager dạng list dọc.
        noteRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Gắn adapter vào RecyclerView.
        noteRecycler.setAdapter(noteAdapter);

        // Xử lý bấm FAB thêm note.
        addFab.setOnClickListener(v -> {
            if (navigator != null) {
                navigator.onAddNoteRequested();
            }
        });

        // Đổi trạng thái sort khi bấm nút sort.
        sortButton.setOnClickListener(v -> {
            // Đảo chiều sort.
            newestFirst = !newestFirst;
            // Đổi icon tương ứng trạng thái hiện tại.
            sortButton.setImageResource(newestFirst ? R.drawable.ic_sort_desc : R.drawable.ic_sort_asc);
            // Tải lại dữ liệu theo sort mới.
            loadNotes();
        });

        // Khi bấm search bar thì mở search view.
        searchBar.setOnClickListener(v -> searchView.show());
        // Khi user submit keyword từ bàn phím.
        searchView.getEditText().setOnEditorActionListener((textView, i, keyEvent) -> {
            // Lấy từ khóa user nhập.
            keyword = textView.getText().toString();
            // Đồng bộ text hiển thị trên search bar.
            searchBar.setText(keyword);
            // Ẩn search view sau khi submit.
            searchView.hide();
            // Tải lại danh sách theo keyword mới.
            loadNotes();
            // Báo đã xử lý sự kiện editor action.
            return true;
        });

        // Đổ dữ liệu cho spinner filter nhãn.
        setupLabelFilter();
        // Tải danh sách note lần đầu.
        loadNotes();
    }

    // Hàm public để Activity gọi khi label thay đổi.
    public void reloadData() {
        // Chỉ reload khi fragment đã attach vào activity.
        if (isAdded()) {
            setupLabelFilter();
            loadNotes();
        }
    }

    // Thiết lập dữ liệu và listener cho spinner lọc nhãn.
    private void setupLabelFilter() {
        // Xóa dữ liệu cũ trong list labels.
        labels.clear();
        // Thêm lựa chọn mặc định "Tất cả nhãn" với id = 0.
        labels.add(new Label(0, getString(R.string.filter_all_labels)));
        // Thêm các nhãn thực tế từ DB.
        labels.addAll(labelRepository.getAllLabels());

        // Tạo adapter hiển thị cho spinner.
        ArrayAdapter<Label> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels);
        // Gắn adapter vào spinner.
        labelFilterSpinner.setAdapter(adapter);
        // Khi user đổi nhãn filter thì tải lại danh sách.
        labelFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                loadNotes();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    // Query dữ liệu theo keyword, nhãn và sort rồi cập nhật UI.
    private void loadNotes() {
        // Mặc định không lọc nhãn.
        long labelId = 0;
        // Nếu spinner trả về Label thì lấy id để lọc.
        if (labelFilterSpinner.getSelectedItem() instanceof Label) {
            labelId = ((Label) labelFilterSpinner.getSelectedItem()).getId();
        }
        // Lấy danh sách note theo điều kiện hiện tại.
        List<com.example.quanlyungdungghichucanhan.model.Note> notes =
                noteRepository.getNotes(keyword, labelId, newestFirst);
        // Đẩy dữ liệu vào adapter để render.
        noteAdapter.submitList(notes);
        // Hiển thị/ẩn empty state theo số lượng dữ liệu.
        emptyText.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Reload danh sách mỗi khi quay lại màn Home.
    @Override
    public void onResume() {
        // Gọi vòng đời mặc định.
        super.onResume();
        // Đồng bộ lại dữ liệu từ DB.
        loadNotes();
    }
}



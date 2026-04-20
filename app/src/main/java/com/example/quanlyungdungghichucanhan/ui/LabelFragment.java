package com.example.quanlyungdungghichucanhan.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.adapter.LabelAdapter;
import com.example.quanlyungdungghichucanhan.data.LabelRepository;
import com.example.quanlyungdungghichucanhan.model.Label;
import com.example.quanlyungdungghichucanhan.utils.ValidationUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

// Fragment quản lý nhãn: hiển thị list, thêm, sửa, xóa nhãn.
public class LabelFragment extends Fragment implements LabelAdapter.LabelActionListener {

    // Contract callback để báo Activity khi nhãn thay đổi.
    public interface LabelNavigator {
        // Được gọi sau khi thêm/sửa/xóa nhãn thành công.
        void onLabelChanged();
    }

    // Repository truy cập dữ liệu labels.
    private LabelRepository labelRepository;
    // Adapter hiển thị danh sách nhãn.
    private LabelAdapter labelAdapter;
    // Empty state khi chưa có nhãn.
    private TextView emptyText;
    // Navigator callback tới Activity host.
    private LabelNavigator navigator;

    // Lấy navigator từ context nếu Activity implement interface.
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof LabelNavigator) {
            navigator = (LabelNavigator) context;
        }
    }

    // Inflate layout màn hình nhãn.
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_labels, container, false);
    }

    // Khởi tạo view, adapter và listener.
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Tạo repository thao tác labels.
        labelRepository = new LabelRepository(requireContext());

        // Ánh xạ text empty state.
        emptyText = view.findViewById(R.id.emptyLabelText);
        // Ánh xạ RecyclerView danh sách nhãn.
        RecyclerView labelRecycler = view.findViewById(R.id.labelRecyclerView);
        // Ánh xạ FAB thêm nhãn.
        FloatingActionButton addLabelFab = view.findViewById(R.id.addLabelFab);

        // Tạo adapter và truyền listener xử lý edit/delete.
        labelAdapter = new LabelAdapter(this);
        // Thiết lập list dọc cho RecyclerView.
        labelRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        // Gắn adapter vào RecyclerView.
        labelRecycler.setAdapter(labelAdapter);

        // Mở dialog thêm nhãn khi bấm FAB.
        addLabelFab.setOnClickListener(v -> showLabelDialog(null));

        // Tải dữ liệu nhãn ban đầu.
        loadLabels();
    }

    // Lấy danh sách nhãn từ DB và cập nhật UI.
    private void loadLabels() {
        // Query toàn bộ labels.
        List<Label> labels = labelRepository.getAllLabels();
        // Cập nhật adapter.
        labelAdapter.submitList(labels);
        // Hiện/ẩn empty state theo dữ liệu.
        emptyText.setVisibility(labels.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // Callback khi user chọn sửa một nhãn trong list.
    @Override
    public void onEditLabel(Label label) {
        // Mở dialog ở chế độ edit.
        showLabelDialog(label);
    }

    // Callback khi user chọn xóa một nhãn.
    @Override
    public void onDeleteLabel(Label label) {
        // Hiển thị dialog xác nhận trước khi xóa.
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_label_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    // Thực hiện xóa nhãn theo id.
                    int rows = labelRepository.deleteLabel(label.getId());
                    // Nếu xóa thành công thì reload và thông báo.
                    if (rows > 0) {
                        Snackbar.make(requireView(), R.string.message_label_deleted, Snackbar.LENGTH_SHORT).show();
                        loadLabels();
                        notifyLabelChanged();
                    } else {
                        // Nếu nhãn đang được sử dụng thì báo lỗi rõ ràng.
                        Snackbar.make(requireView(), R.string.error_label_in_use, Snackbar.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    // Hiển thị dialog thêm mới hoặc chỉnh sửa nhãn.
    private void showLabelDialog(@Nullable Label label) {
        // Inflate layout dùng chung cho dialog nhập liệu.
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null, false);
        // Lấy EditText nhập tên nhãn.
        EditText input = dialogView.findViewById(R.id.dialogInputEditText);
        // Đặt hint phù hợp với ngữ cảnh nhãn.
        input.setHint(R.string.hint_label_name);

        // Nếu là edit thì đổ sẵn tên nhãn cũ.
        if (label != null) {
            input.setText(label.getName());
        }

        // Tạo Material dialog với nút Save/Cancel.
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(label == null ? R.string.title_add_label : R.string.title_edit_label)
                .setView(dialogView)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    // Lấy tên nhập từ EditText.
                    String name = input.getText() != null ? input.getText().toString() : "";
                    // Validate bắt buộc không để trống.
                    if (ValidationUtils.isBlank(name)) {
                        Snackbar.make(requireView(), R.string.error_label_required, Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    // Nếu edit thì loại trừ chính id hiện tại khỏi check trùng.
                    Long excludeId = label == null ? null : label.getId();
                    // Validate không trùng tên nhãn.
                    if (labelRepository.isLabelNameExists(name, excludeId)) {
                        Snackbar.make(requireView(), R.string.error_label_duplicated, Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    // Nếu label null thì tạo mới.
                    if (label == null) {
                        labelRepository.addLabel(name);
                        Snackbar.make(requireView(), R.string.message_label_added, Snackbar.LENGTH_SHORT).show();
                    } else {
                        // Ngược lại cập nhật label hiện có.
                        labelRepository.updateLabel(label.getId(), name);
                        Snackbar.make(requireView(), R.string.message_label_updated, Snackbar.LENGTH_SHORT).show();
                    }
                    // Reload danh sách và báo các màn khác cập nhật dữ liệu.
                    loadLabels();
                    notifyLabelChanged();
                })
                .show();
    }

    // Gửi callback cho Activity khi label thay đổi.
    private void notifyLabelChanged() {
        if (navigator != null) {
            navigator.onLabelChanged();
        }
    }
}


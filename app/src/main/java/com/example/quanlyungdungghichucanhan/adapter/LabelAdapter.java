package com.example.quanlyungdungghichucanhan.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlyungdungghichucanhan.R;
import com.example.quanlyungdungghichucanhan.model.Label;

import java.util.ArrayList;
import java.util.List;

// Adapter hiển thị danh sách nhãn và action sửa/xóa.
public class LabelAdapter extends RecyclerView.Adapter<LabelAdapter.LabelViewHolder> {

    // Callback chuyển sự kiện thao tác nhãn ra Fragment.
    public interface LabelActionListener {
        // Sự kiện sửa nhãn.
        void onEditLabel(Label label);

        // Sự kiện xóa nhãn.
        void onDeleteLabel(Label label);
    }

    // Listener nhận callback thao tác.
    private final LabelActionListener listener;
    // Danh sách dữ liệu nhãn đang hiển thị.
    private final List<Label> labels = new ArrayList<>();

    // Constructor nhận listener từ màn hình quản lý nhãn.
    public LabelAdapter(LabelActionListener listener) {
        // Lưu callback để dùng khi click nút.
        this.listener = listener;
    }

    // Cập nhật danh sách nhãn cho adapter.
    public void submitList(List<Label> newLabels) {
        // Xóa dữ liệu hiện có.
        labels.clear();
        // Thêm dữ liệu mới.
        labels.addAll(newLabels);
        // Thông báo UI cần vẽ lại danh sách.
        notifyDataSetChanged();
    }

    // Tạo ViewHolder mới khi cần item view.
    @NonNull
    @Override
    public LabelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout item_label.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_label, parent, false);
        // Trả về holder đã tạo.
        return new LabelViewHolder(view);
    }

    // Gán dữ liệu nhãn và sự kiện cho item tại position.
    @Override
    public void onBindViewHolder(@NonNull LabelViewHolder holder, int position) {
        // Lấy label theo vị trí.
        Label label = labels.get(position);
        // Hiển thị tên nhãn.
        holder.nameText.setText(label.getName());
        // Bắt sự kiện nút sửa.
        holder.editButton.setOnClickListener(v -> listener.onEditLabel(label));
        // Bắt sự kiện nút xóa.
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteLabel(label));
    }

    // Trả về số item trong danh sách.
    @Override
    public int getItemCount() {
        // Kích thước danh sách labels.
        return labels.size();
    }

    // ViewHolder chứa các view con của một item label.
    public static class LabelViewHolder extends RecyclerView.ViewHolder {
        // Text hiển thị tên nhãn.
        TextView nameText;
        // Nút sửa nhãn.
        ImageButton editButton;
        // Nút xóa nhãn.
        ImageButton deleteButton;

        // Khởi tạo holder và ánh xạ các view theo id.
        public LabelViewHolder(@NonNull View itemView) {
            // Gọi constructor cha.
            super(itemView);
            // Ánh xạ TextView tên nhãn.
            nameText = itemView.findViewById(R.id.labelNameText);
            // Ánh xạ nút sửa.
            editButton = itemView.findViewById(R.id.editLabelButton);
            // Ánh xạ nút xóa.
            deleteButton = itemView.findViewById(R.id.deleteLabelButton);
        }
    }
}


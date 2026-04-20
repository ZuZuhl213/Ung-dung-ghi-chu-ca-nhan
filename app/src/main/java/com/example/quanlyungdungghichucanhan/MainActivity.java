package com.example.quanlyungdungghichucanhan;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.quanlyungdungghichucanhan.ui.HomeFragment;
import com.example.quanlyungdungghichucanhan.ui.LabelFragment;
import com.example.quanlyungdungghichucanhan.ui.NoteDetailFragment;
import com.example.quanlyungdungghichucanhan.ui.NoteFormFragment;
import com.example.quanlyungdungghichucanhan.ui.ReportFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

// Activity chính điều phối navigation giữa các màn Home, Label, Report và màn chi tiết/form note.
public class MainActivity extends AppCompatActivity implements HomeFragment.HomeNavigator,
        NoteDetailFragment.NoteDetailNavigator,
        LabelFragment.LabelNavigator {

    // Top app bar dùng để hiển thị tiêu đề theo màn hình hiện tại.
    private MaterialToolbar toolbar;

    // Vòng đời khởi tạo Activity.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Gọi logic khởi tạo mặc định của AppCompatActivity.
        super.onCreate(savedInstanceState);
        // Gắn layout root cho activity.
        setContentView(R.layout.activity_main);

        // Ánh xạ toolbar từ layout.
        toolbar = findViewById(R.id.topAppBar);
        // Thiết lập toolbar làm action bar chính.
        setSupportActionBar(toolbar);

        // Ánh xạ bottom navigation để chuyển tab.
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        // Xử lý sự kiện chọn item trên bottom nav.
        bottomNavigationView.setOnItemSelectedListener(item -> {
            // Lấy id menu vừa được chọn.
            int id = item.getItemId();
            // Mở Home khi chọn menu_home.
            if (id == R.id.menu_home) {
                openRootFragment(new HomeFragment(), getString(R.string.menu_home));
                return true;
            }
            // Mở màn quản lý nhãn khi chọn menu_labels.
            if (id == R.id.menu_labels) {
                openRootFragment(new LabelFragment(), getString(R.string.menu_labels));
                return true;
            }
            // Mở màn báo cáo khi chọn menu_reports.
            if (id == R.id.menu_reports) {
                openRootFragment(new ReportFragment(), getString(R.string.menu_reports));
                return true;
            }
            // Trả false nếu item không được xử lý.
            return false;
        });

        // Chỉ set tab mặc định lần đầu, tránh reset fragment khi rotate.
        if (savedInstanceState == null) {
            // Chọn tab Home làm màn mở đầu.
            bottomNavigationView.setSelectedItemId(R.id.menu_home);
        }
    }

    // Mở một root fragment (không add back stack), dùng cho chuyển tab chính.
    private void openRootFragment(@NonNull Fragment fragment, @NonNull String title) {
        // Cập nhật tiêu đề app bar theo màn hiện tại.
        toolbar.setTitle(title);
        // Thực hiện fragment transaction với animation fade nhẹ.
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // Hàm mở fragment tổng quát, hỗ trợ tùy chọn add back stack.
    public void openFragment(@NonNull Fragment fragment, @NonNull String title, boolean addToBackStack) {
        // Luôn cập nhật title trước khi điều hướng.
        toolbar.setTitle(title);
        // Nếu cần quay lại màn trước thì add vào back stack.
        if (addToBackStack) {
            getSupportFragmentManager()
                    .beginTransaction()
                    // Animation trượt tạo cảm giác điều hướng tự nhiên hơn.
                    .setCustomAnimations(
                            R.anim.slide_in_right,
                            R.anim.slide_out_left,
                            R.anim.slide_in_left,
                            R.anim.slide_out_right
                    )
                    .replace(R.id.fragmentContainer, fragment)
                    .addToBackStack(title)
                    .commit();
        } else {
            // Nếu không cần back stack thì coi như root screen.
            openRootFragment(fragment, title);
        }
    }

    // Callback từ Home khi người dùng bấm thêm ghi chú.
    @Override
    public void onAddNoteRequested() {
        // Mở form tạo mới note (noteId = 0).
        openFragment(NoteFormFragment.newInstance(0), getString(R.string.title_add_note), true);
    }

    // Callback từ Home khi chọn một ghi chú.
    @Override
    public void onNoteSelected(long noteId) {
        // Mở màn chi tiết của note được chọn.
        openFragment(NoteDetailFragment.newInstance(noteId), getString(R.string.title_note_detail), true);
    }

    // Callback từ màn chi tiết khi bấm sửa.
    @Override
    public void onEditNoteRequested(long noteId) {
        // Mở form chỉnh sửa note theo id.
        openFragment(NoteFormFragment.newInstance(noteId), getString(R.string.title_edit_note), true);
    }

    // Callback khi danh sách nhãn thay đổi để các màn liên quan tự reload dữ liệu.
    @Override
    public void onLabelChanged() {
        // Lấy fragment hiện đang hiển thị trong container.
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        // Nếu đang ở Home thì reload để cập nhật filter/label.
        if (current instanceof HomeFragment) {
            ((HomeFragment) current).reloadData();
        }
        // Nếu đang ở Report thì reload để cập nhật truy vấn theo nhãn.
        if (current instanceof ReportFragment) {
            ((ReportFragment) current).reloadData();
        }
    }
}

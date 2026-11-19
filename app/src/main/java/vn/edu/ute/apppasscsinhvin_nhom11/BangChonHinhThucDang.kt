package vn.edu.ute.apppasscsinhvin_nhom11

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BangChonHinhThucDangBinding

// Lớp hiển thị bảng trượt từ dưới lên cho phép chọn hình thức đăng tin
class BangChonHinhThucDang(
    // Hàm gọi lại (callback) truyền loại hình thức mà người dùng đã chọn ra màn hình chính
    private val khiChonHinhThuc: (LoaiHinhThucDang) -> Unit
) : BottomSheetDialogFragment() {

    // Biến liên kết giao diện (ViewBinding)
    private var _lienKetGiaoDien: BangChonHinhThucDangBinding? = null
    private val lienKetGiaoDien get() = _lienKetGiaoDien!!

    // Danh sách 3 lựa chọn đăng tin cố định
    enum class LoaiHinhThucDang {
        DANG_MOT_MON,
        TAO_COMBO,
        DANG_NHU_CAU_MUA
    }

    // Áp dụng giao diện bo tròn 2 góc trên đã cấu hình trong themes.xml
    override fun getTheme(): Int = R.style.GiaoDienBangChonBoGoc

    // Nạp tệp giao diện XML vào bảng chọn
    override fun onCreateView(
        boNapGiaoDien: LayoutInflater,
        khungChua: ViewGroup?,
        trangThaiDaLuu: Bundle?
    ): View {
        _lienKetGiaoDien = BangChonHinhThucDangBinding.inflate(boNapGiaoDien, khungChua, false)
        return lienKetGiaoDien.root
    }

    // Bắt sự kiện bấm nút sau khi giao diện đã tạo xong
    override fun onViewCreated(giaoDien: View, trangThaiDaLuu: Bundle?) {
        super.onViewCreated(giaoDien, trangThaiDaLuu)

        // Bấm nút X hoặc nút Hủy thì đóng bảng chọn
        lienKetGiaoDien.nutDongBang.setOnClickListener { dismiss() }
        lienKetGiaoDien.nutHuy.setOnClickListener { dismiss() }

        // Bấm chọn thẻ "Đăng một món"
        lienKetGiaoDien.theDangMotMon.setOnClickListener {
            khiChonHinhThuc(LoaiHinhThucDang.DANG_MOT_MON)
            dismiss()
        }

        // Bấm chọn thẻ "Tạo combo"
        lienKetGiaoDien.theTaoCombo.setOnClickListener {
            khiChonHinhThuc(LoaiHinhThucDang.TAO_COMBO)
            dismiss()
        }

        // Bấm chọn thẻ "Đăng nhu cầu cần mua"
        lienKetGiaoDien.theDangNhuCauMua.setOnClickListener {
            khiChonHinhThuc(LoaiHinhThucDang.DANG_NHU_CAU_MUA)
            dismiss()
        }
    }

    // Giải phóng bộ nhớ khi bảng chọn bị đóng
    override fun onDestroyView() {
        super.onDestroyView()
        _lienKetGiaoDien = null
    }

    companion object {
        const val NHAN_DINH_DANH = "BangChonHinhThucDang"
    }
}
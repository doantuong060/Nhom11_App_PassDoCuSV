package vn.edu.ute.apppasscsinhvin_nhom11

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityTaoComboBuoc2Binding
import java.text.NumberFormat
import java.util.Locale

class TaoComboBuoc2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityTaoComboBuoc2Binding

    // Lưu danh sách tên các điểm giao dịch an toàn đang được chọn
    private val cacDiemGiaoDichDaChon = mutableSetOf("Căng tin KTX", "Thư viện trung tâm")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTaoComboBuoc2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.manHinhTaoComboBuoc2) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        nhanDuLieuTuBuoc1()
        thietLapTinhTienTietKiem()
        thietLapDemKyTuMoTa()
        thietLapChonTruongVaDiemGiaoDich()
        thietLapNutDieuHuong()
    }

    // Nhận tóm tắt danh sách món nếu được truyền từ Bước 1 sang
    private fun nhanDuLieuTuBuoc1() {
        val soLuongMon = intent.getIntExtra("SO_LUONG_MON", 3)
        val tomTatCacMon = intent.getStringExtra("TOM_TAT_CAC_MON")

        binding.txtBadgeSoMon.text = "Combo $soLuongMon món"
        binding.txtChuThichGiaCombo.text =
            "Giá trọn gói cho toàn bộ $soLuongMon món trong combo, không hiển thị giá lẻ từng món"

        if (!tomTatCacMon.isNullOrEmpty()) {
            binding.txtTomTatTenCacMon.text = tomTatCacMon
        }
    }

    // Tự động định dạng số tiền (250.000) và tính phần trăm tiết kiệm
    private fun thietLapTinhTienTietKiem() {
        val dinhDangSo = NumberFormat.getInstance(Locale("vi", "VN"))
        var dangCapNhatChu = false

        fun tinhToanTietKiem() {
            val chuoiGiaCombo = binding.edtGiaCombo.text.toString().replace(".", "").trim()
            val chuoiGiaMuaLe = binding.edtGiaMuaLeUocTinh.text.toString().replace(".", "").trim()

            val giaCombo = chuoiGiaCombo.toLongOrNull() ?: 0L
            val giaMuaLe = chuoiGiaMuaLe.toLongOrNull() ?: 0L

            if (giaMuaLe > giaCombo && giaCombo > 0) {
                val tienTietKiem = giaMuaLe - giaCombo
                val phanTram = ((tienTietKiem.toDouble() / giaMuaLe.toDouble()) * 100).toInt()
                val chuoiTietKiem = dinhDangSo.format(tienTietKiem)

                binding.khungHienThiTietKiem.visibility = View.VISIBLE
                binding.txtKetQuaTietKiem.text =
                    "Người mua sẽ thấy: Tiết kiệm $chuoiTietKiem đ ($phanTram%)"
            } else {
                binding.khungHienThiTietKiem.visibility = View.GONE
            }
        }

        binding.edtGiaCombo.doAfterTextChanged { editable ->
            if (dangCapNhatChu) return@doAfterTextChanged
            dangCapNhatChu = true
            val soTho = editable.toString().replace(".", "")
            if (soTho.isNotEmpty()) {
                val soDaDinhDang = dinhDangSo.format(soTho.toLong())
                binding.edtGiaCombo.setText(soDaDinhDang)
                binding.edtGiaCombo.setSelection(soDaDinhDang.length)
            }
            dangCapNhatChu = false
            tinhToanTietKiem()
        }

        binding.edtGiaMuaLeUocTinh.doAfterTextChanged { editable ->
            if (dangCapNhatChu) return@doAfterTextChanged
            dangCapNhatChu = true
            val soTho = editable.toString().replace(".", "")
            if (soTho.isNotEmpty()) {
                val soDaDinhDang = dinhDangSo.format(soTho.toLong())
                binding.edtGiaMuaLeUocTinh.setText(soDaDinhDang)
                binding.edtGiaMuaLeUocTinh.setSelection(soDaDinhDang.length)
            }
            dangCapNhatChu = false
            tinhToanTietKiem()
        }

        tinhToanTietKiem()
    }

    // Cập nhật bộ đếm ký tự mô tả theo thời gian thực
    private fun thietLapDemKyTuMoTa() {
        val doDaiBanDau = binding.edtMoTaCombo.text.length
        binding.txtDemKyTuMoTa.text = "$doDaiBanDau/500 ký tự"

        binding.edtMoTaCombo.doAfterTextChanged { noiDung ->
            val doDai = noiDung?.length ?: 0
            binding.txtDemKyTuMoTa.text = "$doDai/500 ký tự"
        }
    }

    // Chọn trường, khuôn viên và bật/tắt nhiều điểm giao dịch an toàn
    private fun thietLapChonTruongVaDiemGiaoDich() {
        val danhSachTruong = arrayOf(
            "Đại học Bách khoa – ĐH Đà Nẵng",
            "Đại học Kinh tế – ĐH Đà Nẵng",
            "Đại học Sư phạm – ĐH Đà Nẵng",
            "Đại học Sư phạm Kỹ thuật – ĐH Đà Nẵng",
            "Đại học Công nghệ Thông tin & Truyền thông Việt - Hàn"
        )
        binding.khungChonTruong.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn trường đại học")
                .setItems(danhSachTruong) { _, viTri ->
                    binding.txtTruongDaChon.text = danhSachTruong[viTri]
                }
                .show()
        }

        val danhSachKhuonVien = arrayOf(
            "Khuôn viên chính & Ký túc xá Hòa Khánh",
            "Cổng chính đường Nguyễn Lương Bằng",
            "Khu giảng đường khu F & Thư viện"
        )
        binding.khungChonKhuonVien.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn khuôn viên / chi nhánh")
                .setItems(danhSachKhuonVien) { _, viTri ->
                    binding.txtKhuonVienDaChon.text = danhSachKhuonVien[viTri]
                }
                .show()
        }

        val danhSachChipDiem = listOf(
            binding.chipDiem1 to "Căng tin KTX",
            binding.chipDiem2 to "Thư viện trung tâm",
            binding.chipDiem3 to "Cổng chính trường",
            binding.chipDiem4 to "Sảnh nhà A1"
        )

        danhSachChipDiem.forEach { (chipView, tenDiaDiem) ->
            capNhatGiaoDienChipDiem(chipView, tenDiaDiem, cacDiemGiaoDichDaChon.contains(tenDiaDiem))

            chipView.setOnClickListener {
                if (cacDiemGiaoDichDaChon.contains(tenDiaDiem)) {
                    cacDiemGiaoDichDaChon.remove(tenDiaDiem)
                    capNhatGiaoDienChipDiem(chipView, tenDiaDiem, false)
                } else {
                    cacDiemGiaoDichDaChon.add(tenDiaDiem)
                    capNhatGiaoDienChipDiem(chipView, tenDiaDiem, true)
                }
            }
        }
    }

    private fun capNhatGiaoDienChipDiem(chip: TextView, tenDiaDiem: String, dangChon: Boolean) {
        if (dangChon) {
            chip.text = "✓ $tenDiaDiem"
            chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#065F46"))
            chip.setTextColor(Color.WHITE)
        } else {
            chip.text = "+ $tenDiaDiem"
            chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EEF2FF"))
            chip.setTextColor(Color.parseColor("#1E293B"))
        }
    }

    private fun thietLapNutDieuHuong() {
        binding.nutQuayLaiTren.setOnClickListener { finish() }
        binding.nutQuayLaiDuoi.setOnClickListener { finish() }

        binding.nutLuuNhapBuoc2.setOnClickListener {
            Toast.makeText(this, "Đã lưu nháp thông tin giá & mô tả!", Toast.LENGTH_SHORT).show()
        }

        binding.nutTiepTucXemTruoc.setOnClickListener {
            val giaCombo = binding.edtGiaCombo.text.toString().replace(".", "").toLongOrNull() ?: 0L
            val moTa = binding.edtMoTaCombo.text.toString().trim()

            if (giaCombo <= 0) {
                Toast.makeText(this, "Vui lòng nhập giá combo hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (moTa.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mô tả cho combo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (cacDiemGiaoDichDaChon.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 nơi giao dịch an toàn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Chuyển sang Bước 3: Xem trước bài đăng", Toast.LENGTH_SHORT).show()
        }
    }
}
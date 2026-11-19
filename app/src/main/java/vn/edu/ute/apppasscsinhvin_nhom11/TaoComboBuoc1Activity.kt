package vn.edu.ute.apppasscsinhvin_nhom11

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityTaoComboBuoc1Binding

class TaoComboBuoc1Activity : AppCompatActivity() {

    private lateinit var binding: ActivityTaoComboBuoc1Binding
    private lateinit var adapterMon: DanhSachMonComboAdapter
    private lateinit var itemTouchHelper: ItemTouchHelper

    // Dữ liệu mẫu 3 món giống thiết kế
    private val danhSachMon = mutableListOf(
        MonTrongCombo(tenMon = "Giáo trình Giải tích 1 & 2", tinhTrang = "Như mới"),
        MonTrongCombo(tenMon = "Máy tính khoa học Casio fx-580V", tinhTrang = "Tốt"),
        MonTrongCombo(tenMon = "Đèn học tích điện chống cận", tinhTrang = "Khá")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTaoComboBuoc1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.manHinhTaoComboBuoc1) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        thietLapThanhTieuDeVaNhapLieu()
        thietLapDanhSachMonVaKeoTha()
        capNhatSoLuongMon()
    }

    private fun thietLapThanhTieuDeVaNhapLieu() {
        binding.nutQuayLai.setOnClickListener { finish() }

        binding.nutLuuNhap.setOnClickListener {
            Toast.makeText(this, "Đã lưu nháp combo!", Toast.LENGTH_SHORT).show()
        }

        // Xóa nhanh nội dung ô tên combo
        binding.imgXoaTenCombo.setOnClickListener {
            binding.edtTenBaiDangCombo.setText("")
        }

        // 3 chip gợi ý tên combo
        val danhSachChip = listOf(binding.chipGoiY1, binding.chipGoiY2, binding.chipGoiY3)
        danhSachChip.forEach { chip ->
            chip.setOnClickListener {
                binding.edtTenBaiDangCombo.setText(chip.text.toString())
                capNhatMauChipGoiY(danhSachChip, chip)
            }
        }

        // Chọn danh mục đại diện
        val danhMucMau = arrayOf(
            "Dụng cụ học tập",
            "Giáo trình & Sách",
            "Đồ dùng phòng trọ",
            "Thiết bị điện tử",
            "Phụ kiện cá nhân"
        )
        binding.khungChonDanhMuc.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn danh mục đại diện")
                .setItems(danhMucMau) { _, viTri ->
                    binding.txtDanhMucDaChon.text = danhMucMau[viTri]
                }
                .show()
        }

        // Nút Tiếp tục sang Bước 2
        binding.nutTiepTuc.setOnClickListener {
            val tenCombo = binding.edtTenBaiDangCombo.text.toString().trim()
            if (tenCombo.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên bài đăng combo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (danhSachMon.size < 2) {
                Toast.makeText(this, "Combo cần có tối thiểu 2 món", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(this, "Chuyển sang Bước 2: Giá & mô tả", Toast.LENGTH_SHORT).show()
        }
    }

    private fun capNhatMauChipGoiY(tatCaChip: List<TextView>, chipDangChon: TextView) {
        tatCaChip.forEach { chip ->
            if (chip == chipDangChon) {
                chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
                chip.setTextColor(Color.WHITE)
            } else {
                chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
                chip.setTextColor(Color.parseColor("#1E293B"))
            }
        }
    }

    private fun thietLapDanhSachMonVaKeoTha() {
        adapterMon = DanhSachMonComboAdapter(
            danhSachMon = danhSachMon,
            khiBatDauKeoTha = { viewHolder ->
                itemTouchHelper.startDrag(viewHolder)
            },
            khiXoaMon = { viTri ->
                danhSachMon.removeAt(viTri)
                adapterMon.notifyItemRemoved(viTri)
                adapterMon.notifyItemRangeChanged(0, danhSachMon.size)
                capNhatSoLuongMon()
            }
        )

        binding.rvDanhSachMonCombo.apply {
            layoutManager = LinearLayoutManager(this@TaoComboBuoc1Activity)
            adapter = adapterMon
        }

        // Cấu hình kéo thả sắp xếp thứ tự món
        val callbackKeoTha = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                adapterMon.doiChoHaiMon(viewHolder.adapterPosition, target.adapterPosition)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        }
        itemTouchHelper = ItemTouchHelper(callbackKeoTha)
        itemTouchHelper.attachToRecyclerView(binding.rvDanhSachMonCombo)

        // Nút thêm món mới (tối đa 10 món)
        binding.khungThemMonMoi.setOnClickListener {
            if (danhSachMon.size >= 10) {
                Toast.makeText(this, "Chỉ được thêm tối đa 10 món trong 1 combo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            danhSachMon.add(MonTrongCombo(tenMon = "Món đồ mới #${danhSachMon.size + 1}"))
            adapterMon.notifyItemInserted(danhSachMon.size - 1)
            capNhatSoLuongMon()
        }
    }

    private fun capNhatSoLuongMon() {
        val soLuong = danhSachMon.size
        binding.txtDemSoMon.text = "$soLuong/10 món"
        binding.txtNutThemMon.text = "+ Thêm món (Đã có $soLuong/10 món)"
    }
}
package vn.edu.ute.apppasscsinhvin_nhom11

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.RecyclerView
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemMonTrongComboBinding
import java.util.Collections

class DanhSachMonComboAdapter(
    private val danhSachMon: MutableList<MonTrongCombo>,
    private val khiBatDauKeoTha: (RecyclerView.ViewHolder) -> Unit,
    private val khiXoaMon: (Int) -> Unit
) : RecyclerView.Adapter<DanhSachMonComboAdapter.MonViewHolder>() {

    inner class MonViewHolder(val binding: ItemMonTrongComboBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonViewHolder {
        val binding = ItemMonTrongComboBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MonViewHolder, position: Int) {
        val monHienTai = danhSachMon[position]
        val b = holder.binding

        // 1. Nhãn thứ tự: Món đầu tiên tự động là Ảnh bìa
        if (position == 0) {
            b.txtNhanThuTuMon.text = "★ Ảnh bìa · Món 1"
            b.txtNhanThuTuMon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
            b.txtNhanThuTuMon.setTextColor(Color.WHITE)
        } else {
            b.txtNhanThuTuMon.text = "Món ${position + 1}"
            b.txtNhanThuTuMon.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E2E8F0"))
            b.txtNhanThuTuMon.setTextColor(Color.parseColor("#334155"))
        }

        // 2. Ảnh và tên món
        b.imgAnhMon.setImageResource(monHienTai.hinhAnhResId)
        if (b.edtTenMon.text.toString() != monHienTai.tenMon) {
            b.edtTenMon.setText(monHienTai.tenMon)
        }
        b.edtTenMon.doAfterTextChanged { noiDung ->
            val viTri = holder.adapterPosition
            if (viTri != RecyclerView.NO_POSITION) {
                danhSachMon[viTri].tenMon = noiDung.toString()
            }
        }

        // 3. Xử lý 4 nút tình trạng
        val danhSachNutTinhTrang = listOf(
            b.btnTinhTrangNhuMoi to "Như mới",
            b.btnTinhTrangTot to "Tốt",
            b.btnTinhTrangKha to "Khá",
            b.btnTinhTrangCu to "Cũ"
        )
        capNhatMauTinhTrang(danhSachNutTinhTrang, monHienTai.tinhTrang)

        danhSachNutTinhTrang.forEach { (nutView, tenTinhTrang) ->
            nutView.setOnClickListener {
                monHienTai.tinhTrang = tenTinhTrang
                capNhatMauTinhTrang(danhSachNutTinhTrang, tenTinhTrang)
            }
        }

        // 4. Bắt sự kiện chạm nút kéo thả & nút xóa
        b.imgKeoTha.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                khiBatDauKeoTha(holder)
            }
            false
        }

        b.imgXoaMon.setOnClickListener {
            val viTri = holder.adapterPosition
            if (viTri != RecyclerView.NO_POSITION) {
                khiXoaMon(viTri)
            }
        }
    }

    private fun capNhatMauTinhTrang(
        danhSachNut: List<Pair<TextView, String>>,
        tinhTrangDangChon: String
    ) {
        danhSachNut.forEach { (nut, ten) ->
            if (ten == tinhTrangDangChon) {
                nut.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#059669"))
                nut.setTextColor(Color.WHITE)
            } else {
                nut.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EEF2FF"))
                nut.setTextColor(Color.parseColor("#334155"))
            }
        }
    }

    // Hoán đổi vị trí 2 món khi người dùng kéo thả
    fun doiChoHaiMon(tuViTri: Int, denViTri: Int) {
        Collections.swap(danhSachMon, tuViTri, denViTri)
        notifyItemMoved(tuViTri, denViTri)
        // Cập nhật lại nhãn "Ảnh bìa · Món 1" và số thứ tự
        notifyItemRangeChanged(0, danhSachMon.size)
    }

    override fun getItemCount(): Int = danhSachMon.size
}
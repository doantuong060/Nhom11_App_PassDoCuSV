package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityCreateComboStep1Binding

/**
 * Tạo combo - Bước 1/3: Các món trong combo
 * Thiết kế chuẩn 100% Figma:
 * - Stepper 3 bước (Các món -> Giá & mô tả -> Xem trước)
 * - Tên bài đăng combo + Gợi ý chip tên nhanh
 * - Danh mục đại diện combo
 * - Danh sách các món trong combo kèm chọn tình trạng (Như mới, Tốt, Khá, Cũ)
 * - Nút thêm món và nút tiếp tục Bước 2
 */
class CreateComboStep1Activity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateComboStep1Binding
    private var currentItemCount = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        enableEdgeToEdge()

        binding = ActivityCreateComboStep1Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupSuggestionChips()
        setupCategorySelector()
        setupItemActions()
        setupContinueButton()
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSaveDraft.setOnClickListener {
            Toast.makeText(this, "💾 Đã lưu nháp Combo thành công!", Toast.LENGTH_SHORT).show()
        }

        binding.btnClearTitle.setOnClickListener {
            binding.etComboTitle.text.clear()
        }
    }

    private fun setupSuggestionChips() {
        val chips = listOf(
            binding.chipSuggest1 to "Combo tân sinh viên",
            binding.chipSuggest2 to "Combo ôn thi",
            binding.chipSuggest3 to "Combo trả phòng trọ"
        )

        chips.forEach { (chipView, titleText) ->
            chipView.setOnClickListener {
                binding.etComboTitle.setText(titleText)
                binding.etComboTitle.setSelection(titleText.length)

                // Update visual styles
                chips.forEach { (c, _) ->
                    if (c == chipView) {
                        c.setBackgroundResource(R.drawable.bg_chip_selected_combo)
                        c.setTextColor(Color.WHITE)
                    } else {
                        c.setBackgroundResource(R.drawable.bg_chip_unselected_combo)
                        c.setTextColor(Color.parseColor("#334155"))
                    }
                }
            }
        }
    }

    private fun setupCategorySelector() {
        val categories = arrayOf(
            "Dụng cụ học tập",
            "Sách & Giáo trình",
            "Đồ dùng sinh hoạt KTX",
            "Thiết bị điện tử & Phụ kiện",
            "Thể thao & Giải trí"
        )

        binding.layoutCategorySelector.setOnClickListener {
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            builder.setTitle("Chọn danh mục đại diện")
            builder.setItems(categories) { _, which ->
                binding.tvSelectedCategory.text = categories[which]
                Toast.makeText(this, "Đã chọn: ${categories[which]}", Toast.LENGTH_SHORT).show()
            }
            builder.show()
        }
    }

    private fun setupItemActions() {
        // Delete Item 1
        binding.btnDeleteItem1.setOnClickListener {
            if (currentItemCount <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem1.visibility = View.GONE
                currentItemCount--
                updateItemCounts()
                Toast.makeText(this, "Đã xóa Món 1 khỏi combo", Toast.LENGTH_SHORT).show()
            }
        }

        // Delete Item 2
        binding.btnDeleteItem2.setOnClickListener {
            if (currentItemCount <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem2.visibility = View.GONE
                currentItemCount--
                updateItemCounts()
                Toast.makeText(this, "Đã xóa Món 2 khỏi combo", Toast.LENGTH_SHORT).show()
            }
        }

        // Delete Item 3
        binding.btnDeleteItem3.setOnClickListener {
            if (currentItemCount <= 2) {
                Toast.makeText(this, "⚠️ Combo phải có tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
            } else {
                binding.cardItem3.visibility = View.GONE
                currentItemCount--
                updateItemCounts()
                Toast.makeText(this, "Đã xóa Món 3 khỏi combo", Toast.LENGTH_SHORT).show()
            }
        }

        // Add Item Button
        binding.btnAddItem.setOnClickListener {
            if (currentItemCount >= 10) {
                Toast.makeText(this, "Mỗi combo chỉ tối đa 10 món!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(
                    this,
                    "📸 Mở máy ảnh hoặc thư viện để tải thêm ảnh món đồ mới...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateItemCounts() {
        binding.tvItemsCount.text = "$currentItemCount/10 món"
        binding.tvAddButtonTitle.text = "+ Thêm món (Đã có $currentItemCount/10 món)"
    }

    private fun setupContinueButton() {
        binding.btnContinueStep2.setOnClickListener {
            val comboTitle = binding.etComboTitle.text.toString().trim()
            if (comboTitle.isEmpty()) {
                binding.etComboTitle.error = "Vui lòng nhập tên bài đăng combo!"
                Toast.makeText(this, "Vui lòng nhập tên combo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (currentItemCount < 2) {
                Toast.makeText(this, "Combo cần tối thiểu 2 món đồ!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = android.content.Intent(this, CreateComboStep2Activity::class.java)
            startActivity(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
    }

    companion object {
        var instance: CreateComboStep1Activity? = null
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityCreateComboStep2Binding
import java.text.DecimalFormat

/**
 * Tạo combo - Bước 2/3: Giá và mô tả
 * Thiết kế chuẩn 100% Figma:
 * - Stepper tiến trình bước 2 (Giá & mô tả kích hoạt)
 * - Tóm tắt các món đã chọn ở Bước 1
 * - Ô nhập Giá combo lớn (250.000 đ) + Tổng giá mua lẻ ước tính (340.000 đ)
 * - Banner tính tự động số tiền tiết kiệm: Tiết kiệm 90.000 đ (26%)
 * - Ô mô tả combo có đếm ký tự (135/500)
 * - Trường & khu vực học tập (Đại học Bách khoa – ĐH Đà Nẵng)
 * - Chọn nhiều điểm giao dịch an toàn (Căng tin KTX, Thư viện, Cổng trường, Sảnh A1)
 * - Lưu ý an toàn bảo vệ quyền riêng tư
 * - Nút Quay lại và Tiếp tục sang Xem trước
 */
class CreateComboStep2Activity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateComboStep2Binding

    private val selectedMeetupSpots = mutableListOf("Căng tin KTX", "Thư viện trung tâm")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        enableEdgeToEdge()

        binding = ActivityCreateComboStep2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindDraftSummary()
        setupToolbar()
        setupPriceCalculation()
        setupDescriptionCounter()
        setupMeetupChips()
        setupNavigationButtons()
    }

    private fun bindDraftSummary() {
        val draft = ProductRepository.currentComboDraft
        val count = draft.items.size.coerceAtLeast(2)
        binding.tvComboStep2Count.text = "Combo $count món"
        if (draft.items.isNotEmpty()) {
            val first = draft.items.first()
            binding.tvComboStep2Items.text = draft.items.joinToString(" + ") { it.itemTitle }
            val coverId = DrawableResolver.resolveDrawableId(this, first.imageResName)
            DrawableResolver.bindImage(binding.ivCoverSummary, first.imageResName, first.imageUri, coverId)
        }
        if (draft.comboPrice > 0) {
            binding.etComboPrice.setText(draft.comboPrice.toString())
        }
        if (draft.estimatedRetailPrice > 0) {
            binding.etRetailPrice.setText(draft.estimatedRetailPrice.toString())
        }
        if (draft.description.isNotBlank()) {
            binding.etComboDescription.setText(draft.description)
            binding.tvDescCharCounter.text = "${draft.description.length}/500 ký tự"
        }
        calculateSavings()
    }

    private fun syncDraftStep2() {
        val comboPrice = SecurityUtils.parseVnd(binding.etComboPrice.text.toString())
        val retailPrice = SecurityUtils.parseVnd(binding.etRetailPrice.text.toString())
        val desc = binding.etComboDescription.text.toString().trim()
        ProductRepository.currentComboDraft.comboPrice = comboPrice
        ProductRepository.currentComboDraft.estimatedRetailPrice = retailPrice
        ProductRepository.currentComboDraft.description = desc
        ProductRepository.currentComboDraft.meetingSpots = selectedMeetupSpots.toList()
            .ifEmpty { listOf("Căng tin KTX", "Thư viện trung tâm") }
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSaveDraft.setOnClickListener {
            syncDraftStep2()
            lifecycleScope.launch {
                val saved = ProductRepository.submitComboDraft(
                    this@CreateComboStep2Activity,
                    ProductRepository.currentComboDraft,
                    asDraft = true
                )
                ProductRepository.currentComboDraft = ProductRepository.currentComboDraft.copy(id = saved.id)
                Toast.makeText(this@CreateComboStep2Activity, "💾 Đã lưu nháp Combo thành công!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupPriceCalculation() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateSavings()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etComboPrice.addTextChangedListener(watcher)
        binding.etRetailPrice.addTextChangedListener(watcher)
    }

    private fun calculateSavings() {
        val comboStr = binding.etComboPrice.text.toString().replace(".", "").replace(",", "").trim()
        val retailStr = binding.etRetailPrice.text.toString().replace(".", "").replace(",", "").trim()

        val comboPrice = comboStr.toLongOrNull() ?: 0L
        val retailPrice = retailStr.toLongOrNull() ?: 0L

        if (retailPrice > comboPrice && comboPrice > 0) {
            val savings = retailPrice - comboPrice
            val percentage = ((savings.toDouble() / retailPrice.toDouble()) * 100).toInt()
            val formatter = DecimalFormat("#,###")
            val formattedSavings = formatter.format(savings).replace(",", ".")
            binding.tvSavingsAmount.text = "Tiết kiệm $formattedSavings đ ($percentage%)"
        } else {
            binding.tvSavingsAmount.text = "Giá combo ưu đãi trọn gói"
        }
    }

    private fun setupDescriptionCounter() {
        binding.etComboDescription.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                binding.tvDescCharCounter.text = "$length/500 ký tự"
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupMeetupChips() {
        val chips = listOf(
            binding.chipMeetup1 to "Căng tin KTX",
            binding.chipMeetup2 to "Thư viện trung tâm",
            binding.chipMeetup3 to "Cổng chính trường",
            binding.chipMeetup4 to "Sảnh nhà A1"
        )

        val selectedStates = mutableMapOf(
            binding.chipMeetup1 to true,
            binding.chipMeetup2 to true,
            binding.chipMeetup3 to false,
            binding.chipMeetup4 to false
        )

        chips.forEach { (chipView, label) ->
            chipView.setOnClickListener {
                val isSelected = !(selectedStates[chipView] ?: false)
                selectedStates[chipView] = isSelected

                if (isSelected) {
                    chipView.text = "✓ $label"
                    chipView.setBackgroundResource(R.drawable.bg_chip_safe_selected)
                    chipView.setTextColor(Color.WHITE)
                    if (!selectedMeetupSpots.contains(label)) selectedMeetupSpots.add(label)
                } else {
                    chipView.text = "+ $label"
                    chipView.setBackgroundResource(R.drawable.bg_chip_safe_unselected)
                    chipView.setTextColor(Color.parseColor("#334155"))
                    selectedMeetupSpots.remove(label)
                }
            }
        }
    }

    private fun setupNavigationButtons() {
        binding.btnBackStep1.setOnClickListener {
            finish()
        }

        binding.btnContinueStep3.setOnClickListener {
            val comboPrice = SecurityUtils.parseVnd(binding.etComboPrice.text.toString())
            val desc = binding.etComboDescription.text.toString().trim()

            if (ProductRepository.currentComboDraft.items.size < 2) {
                Toast.makeText(this, "⚠️ Combo phải có từ 2 sản phẩm trở lên!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (comboPrice <= 0L) {
                binding.etComboPrice.error = "Vui lòng nhập giá combo hợp lệ!"
                Toast.makeText(this, "Vui lòng nhập giá cho combo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (desc.isEmpty()) {
                binding.etComboDescription.error = "Vui lòng nhập mô tả combo!"
                Toast.makeText(this, "Vui lòng nhập mô tả combo!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            syncDraftStep2()
            val intent = android.content.Intent(this, CreateComboStep3Activity::class.java)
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
        var instance: CreateComboStep2Activity? = null
    }
}

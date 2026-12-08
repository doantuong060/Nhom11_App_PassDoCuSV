package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import java.text.DecimalFormat

class PostBuyDemandActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSaveDraft: LinearLayout
    private lateinit var btnHelp: FrameLayout

    private lateinit var etItemName: EditText
    private lateinit var btnClearName: ImageView
    private lateinit var chipSuggestion1: TextView
    private lateinit var chipSuggestion2: TextView
    private lateinit var chipSuggestion3: TextView

    private lateinit var spinnerCategory: LinearLayout
    private lateinit var tvSelectedCategory: TextView

    private lateinit var btnCondLikeNew: LinearLayout
    private lateinit var btnCondGood: LinearLayout
    private lateinit var btnCondFair: LinearLayout
    private lateinit var btnCondOld: LinearLayout

    private lateinit var ivCondLikeNew: ImageView
    private lateinit var ivCondGood: ImageView
    private lateinit var ivCondFair: ImageView
    private lateinit var ivCondOld: ImageView

    private lateinit var tvCondLikeNew: TextView
    private lateinit var tvCondGood: TextView
    private lateinit var tvCondFair: TextView
    private lateinit var tvCondOld: TextView

    private lateinit var tvMaxPrice: TextView
    private lateinit var seekBarPrice: SeekBar
    private lateinit var switchAcceptCombo: SwitchCompat

    private lateinit var chipGroupSchools: ChipGroup
    private lateinit var btnDuration7: TextView
    private lateinit var btnDuration14: TextView
    private lateinit var btnDuration30: TextView

    private lateinit var cardVisibilityPublic: LinearLayout
    private lateinit var cardVisibilityPrivate: LinearLayout
    private lateinit var rbPublic: RadioButton
    private lateinit var rbPrivate: RadioButton

    private lateinit var etNotes: EditText
    private lateinit var btnManageDemands: TextView
    private lateinit var btnSubmitDemand: MaterialButton

    private var selectedCondition = 2 // 0: LikeNew, 1: Good, 2: Fair (default), 3: Old
    private var selectedDuration = 14 // 7, 14 (default), 30
    private var isPublicVisibility = true

    private val currencyFormatter = DecimalFormat("#,###")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_buy_demand)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSaveDraft = findViewById(R.id.btnSaveDraft)
        btnHelp = findViewById(R.id.btnHelp)

        etItemName = findViewById(R.id.etItemName)
        btnClearName = findViewById(R.id.btnClearName)
        chipSuggestion1 = findViewById(R.id.chipSuggestion1)
        chipSuggestion2 = findViewById(R.id.chipSuggestion2)
        chipSuggestion3 = findViewById(R.id.chipSuggestion3)

        spinnerCategory = findViewById(R.id.spinnerCategory)
        tvSelectedCategory = findViewById(R.id.tvSelectedCategory)

        btnCondLikeNew = findViewById(R.id.btnCondLikeNew)
        btnCondGood = findViewById(R.id.btnCondGood)
        btnCondFair = findViewById(R.id.btnCondFair)
        btnCondOld = findViewById(R.id.btnCondOld)

        ivCondLikeNew = findViewById(R.id.ivCondLikeNew)
        ivCondGood = findViewById(R.id.ivCondGood)
        ivCondFair = findViewById(R.id.ivCondFair)
        ivCondOld = findViewById(R.id.ivCondOld)

        tvCondLikeNew = findViewById(R.id.tvCondLikeNew)
        tvCondGood = findViewById(R.id.tvCondGood)
        tvCondFair = findViewById(R.id.tvCondFair)
        tvCondOld = findViewById(R.id.tvCondOld)

        tvMaxPrice = findViewById(R.id.tvMaxPrice)
        seekBarPrice = findViewById(R.id.seekBarPrice)
        switchAcceptCombo = findViewById(R.id.switchAcceptCombo)

        chipGroupSchools = findViewById(R.id.chipGroupSchools)
        btnDuration7 = findViewById(R.id.btnDuration7)
        btnDuration14 = findViewById(R.id.btnDuration14)
        btnDuration30 = findViewById(R.id.btnDuration30)

        cardVisibilityPublic = findViewById(R.id.cardVisibilityPublic)
        cardVisibilityPrivate = findViewById(R.id.cardVisibilityPrivate)
        rbPublic = findViewById(R.id.rbPublic)
        rbPrivate = findViewById(R.id.rbPrivate)

        etNotes = findViewById(R.id.etNotes)
        btnManageDemands = findViewById(R.id.btnManageDemands)
        btnSubmitDemand = findViewById(R.id.btnSubmitDemand)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSaveDraft.setOnClickListener {
            Toast.makeText(this, "Đã lưu bản nháp nhu cầu thành công!", Toast.LENGTH_SHORT).show()
        }

        btnHelp.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đặt chuông săn đồ cũ là gì?")
                .setMessage("UniTrade sẽ chủ động quét các tin đăng bán mới trong trường mỗi khi có bạn đăng món đồ khớp với tiêu chí và mức giá ngân sách của bạn, đồng thời gửi thông báo đẩy ngay lập tức để bạn không bỏ lỡ deal hời.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnClearName.setOnClickListener {
            etItemName.text?.clear()
        }

        chipSuggestion1.setOnClickListener {
            etItemName.setText(chipSuggestion1.text)
        }
        chipSuggestion2.setOnClickListener {
            etItemName.setText(chipSuggestion2.text)
        }
        chipSuggestion3.setOnClickListener {
            etItemName.setText(chipSuggestion3.text)
        }

        // Chọn danh mục
        spinnerCategory.setOnClickListener {
            val categories = arrayOf(
                "Giáo trình & Sách học",
                "Thiết bị điện tử & Máy tính",
                "Đồ dùng phòng trọ, KTX",
                "Xe cộ & Phụ kiện di chuyển",
                "Thời trang & Đồ dùng cá nhân",
                "Dụng cụ thể thao & Giải trí"
            )
            AlertDialog.Builder(this)
                .setTitle("Chọn danh mục")
                .setItems(categories) { _, which ->
                    tvSelectedCategory.text = categories[which]
                }
                .show()
        }

        // Tình trạng chấp nhận tối thiểu
        btnCondLikeNew.setOnClickListener { updateConditionSelection(0) }
        btnCondGood.setOnClickListener { updateConditionSelection(1) }
        btnCondFair.setOnClickListener { updateConditionSelection(2) }
        btnCondOld.setOnClickListener { updateConditionSelection(3) }

        // SeekBar chọn giá tối đa
        seekBarPrice.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val price = progress.coerceAtLeast(20) * 1000
                tvMaxPrice.text = "${currencyFormatter.format(price)} đ"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Thời hạn theo dõi
        btnDuration7.setOnClickListener { updateDurationSelection(7) }
        btnDuration14.setOnClickListener { updateDurationSelection(14) }
        btnDuration30.setOnClickListener { updateDurationSelection(30) }

        // Visibility
        cardVisibilityPublic.setOnClickListener { setVisibilityMode(true) }
        cardVisibilityPrivate.setOnClickListener { setVisibilityMode(false) }

        // Quản lý nhu cầu
        btnManageDemands.setOnClickListener {
            val intent = Intent(this@PostBuyDemandActivity, ComboAndDemandsActivity::class.java).apply {
                putExtra(ComboAndDemandsActivity.EXTRA_TARGET_TAB, 0)
            }
            startActivity(intent)
        }

        // Đăng nhu cầu -> Lưu vào Room DB và chuyển sang màn hình Thành công
        btnSubmitDemand.setOnClickListener {
            val itemName = etItemName.text.toString().trim()
            if (itemName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên món bạn cần mua!", Toast.LENGTH_SHORT).show()
                etItemName.requestFocus()
                return@setOnClickListener
            }

            val conditionText = when (selectedCondition) {
                0 -> "Như mới"
                1 -> "Tốt trở lên"
                2 -> "Khá trở lên"
                else -> "Cũ chấp nhận được"
            }
            val selectedSchools = (0 until chipGroupSchools.childCount)
                .mapNotNull { chipGroupSchools.getChildAt(it) as? Chip }
                .filter { it.isChecked }
                .joinToString(", ") { it.text.toString().trim() }
                .ifBlank { "Tất cả các trường tại Đà Nẵng" }
            val maxPriceVal = SecurityUtils.parseVnd(tvMaxPrice.text.toString()).coerceAtLeast(20000L)
            val categoryText = tvSelectedCategory.text.toString()
            val visibilityVal = if (isPublicVisibility) "PUBLIC" else "PRIVATE"
            val notesText = etNotes.text.toString().trim()

            btnSubmitDemand.isEnabled = false
            lifecycleScope.launch {
                val created = EngagementRepository.createBuyDemand(
                    context = this@PostBuyDemandActivity,
                    itemName = itemName,
                    categoryName = categoryText,
                    minCondition = conditionText,
                    maxPrice = maxPriceVal,
                    acceptCombo = switchAcceptCombo.isChecked,
                    schoolsCsv = selectedSchools,
                    durationDays = selectedDuration,
                    visibility = visibilityVal,
                    notes = notesText
                )
                val intent = Intent(this@PostBuyDemandActivity, DemandSubmittedSuccessActivity::class.java).apply {
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_DEMAND_ID, created.id)
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_ITEM_NAME, created.itemName)
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_MAX_PRICE, SecurityUtils.formatVnd(created.maxPrice))
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_CATEGORY, created.categoryName)
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_CONDITION, created.minCondition)
                    putExtra(DemandSubmittedSuccessActivity.EXTRA_SCOPE_DURATION, "${created.schoolsCsv} · ${created.durationDays} ngày")
                    putExtra(
                        DemandSubmittedSuccessActivity.EXTRA_VISIBILITY,
                        if (created.visibility == "PUBLIC") "Công khai (nhận tin nhắn trực tiếp)" else "Riêng tư (chỉ nhận thông báo)"
                    )
                }
                startActivity(intent)
                finish()
            }
        }
    }

    private fun updateConditionSelection(index: Int) {
        selectedCondition = index
        val buttons = listOf(btnCondLikeNew, btnCondGood, btnCondFair, btnCondOld)
        val texts = listOf(tvCondLikeNew, tvCondGood, tvCondFair, tvCondOld)
        val icons = listOf(ivCondLikeNew, ivCondGood, ivCondFair, ivCondOld)

        for (i in buttons.indices) {
            if (i == index) {
                buttons[i].setBackgroundResource(R.drawable.bg_demand_condition_selected)
                texts[i].setTextColor(Color.parseColor("#065F46"))
                icons[i].imageTintList = ColorStateList.valueOf(Color.parseColor("#065F46"))
            } else {
                buttons[i].setBackgroundResource(R.drawable.bg_demand_condition_unselected)
                texts[i].setTextColor(Color.parseColor("#334155"))
                icons[i].imageTintList = ColorStateList.valueOf(Color.parseColor("#64748B"))
            }
        }
    }

    private fun updateDurationSelection(days: Int) {
        selectedDuration = days
        val unselectedBg = R.drawable.bg_demand_condition_unselected
        val selectedBg = R.drawable.bg_demand_condition_selected
        val unselectedColor = Color.parseColor("#334155")
        val selectedColor = Color.parseColor("#065F46")

        btnDuration7.apply {
            setBackgroundResource(if (days == 7) selectedBg else unselectedBg)
            setTextColor(if (days == 7) selectedColor else unselectedColor)
            text = if (days == 7) "✓ 7 ngày" else "7 ngày"
        }

        btnDuration14.apply {
            setBackgroundResource(if (days == 14) selectedBg else unselectedBg)
            setTextColor(if (days == 14) selectedColor else unselectedColor)
            text = if (days == 14) "✓ 14 ngày" else "14 ngày"
        }

        btnDuration30.apply {
            setBackgroundResource(if (days == 30) selectedBg else unselectedBg)
            setTextColor(if (days == 30) selectedColor else unselectedColor)
            text = if (days == 30) "✓ 30 ngày" else "30 ngày"
        }
    }

    private fun setVisibilityMode(isPublic: Boolean) {
        isPublicVisibility = isPublic
        rbPublic.isChecked = isPublic
        rbPrivate.isChecked = !isPublic

        if (isPublic) {
            cardVisibilityPublic.setBackgroundResource(R.drawable.bg_demand_radio_card_selected)
            cardVisibilityPrivate.setBackgroundResource(R.drawable.bg_demand_condition_unselected)
        } else {
            cardVisibilityPublic.setBackgroundResource(R.drawable.bg_demand_condition_unselected)
            cardVisibilityPrivate.setBackgroundResource(R.drawable.bg_demand_radio_card_selected)
        }
    }
}

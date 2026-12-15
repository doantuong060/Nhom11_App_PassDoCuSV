package vn.edu.ute.apppasscsinhvin_nhom11.ui.listings

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.ui.common.MediaImagePickerHelper
import vn.edu.ute.apppasscsinhvin_nhom11.ui.post.SingleListingSubmittedSuccessActivity

class EditListingActivity : AppCompatActivity() {

    private lateinit var btnBackEditListing: ImageView

    // Cover photo retake
    private lateinit var ivCoverPhoto: ImageView
    private lateinit var overlayBlurWarning: View
    private lateinit var layoutBlurIndicator: LinearLayout
    private lateinit var btnRetakeCoverPhoto: LinearLayout
    private lateinit var btnAddMorePhotos: LinearLayout

    // Form inputs
    private lateinit var edtListingTitle: EditText
    private lateinit var layoutCategoryDropdown: LinearLayout
    private lateinit var tvCategoryValue: TextView

    // Condition pills
    private lateinit var pillCondLikeNew: TextView
    private lateinit var pillCondGood: TextView
    private lateinit var pillCondFair: TextView
    private lateinit var pillCondUsed: TextView

    // Price & Description
    private lateinit var edtPrice: EditText
    private lateinit var edtDescription: EditText

    // Safe meeting spots
    private lateinit var chipSpot1: TextView
    private lateinit var chipSpot2: TextView
    private lateinit var chipSpot3: TextView
    private lateinit var chipSpot4: TextView

    // Free time checkboxes
    private lateinit var cardTimeNoon: LinearLayout
    private lateinit var ivCheckNoon: ImageView
    private lateinit var cardTimeEvening: LinearLayout
    private lateinit var ivCheckEvening: ImageView

    // Bottom actions
    private lateinit var btnResubmitForReview: MaterialButton
    private lateinit var btnCancelEditListing: MaterialButton
    private lateinit var btnSaveDraftListing: MaterialButton

    private var listingId: String = ""
    private var selectedCondition: String = "Tốt"
    private var selectedCoverImageUri: String? = null
    private var isCoverPhotoRetaken = false
    private var isNoonSelected = true
    private var isEveningSelected = true
    private val imagePicker = MediaImagePickerHelper(this) { this }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_listing)

        initViews()
        setupListeners()
        bindIntentData()
    }

    private fun bindIntentData() {
        val layoutAdminWarningBanner = findViewById<LinearLayout>(R.id.layoutAdminWarningBanner)
        val tvAdminWarningDesc = findViewById<TextView>(R.id.tvAdminWarningDesc)

        listingId = intent.getStringExtra("EXTRA_LISTING_ID").orEmpty()
        val revisionNote = intent.getStringExtra("EXTRA_REVISION_NOTE")
        if (!revisionNote.isNullOrEmpty()) {
            layoutAdminWarningBanner.visibility = View.VISIBLE
            tvAdminWarningDesc.text = revisionNote
        } else {
            val titleExtra = intent.getStringExtra("EXTRA_LISTING_TITLE")
            if (titleExtra != null && !titleExtra.contains("Đèn bàn")) {
                layoutAdminWarningBanner.visibility = View.GONE
                overlayBlurWarning.visibility = View.GONE
                layoutBlurIndicator.visibility = View.GONE
            }
        }

        val titleExtra = intent.getStringExtra("EXTRA_LISTING_TITLE")
        if (!titleExtra.isNullOrEmpty()) {
            edtListingTitle.setText(titleExtra)
        }
        val priceExtra = intent.getStringExtra("EXTRA_LISTING_PRICE")
        if (!priceExtra.isNullOrEmpty()) {
            edtPrice.setText(SecurityUtils.parseVnd(priceExtra).toString())
        }

        if (listingId.isNotBlank()) {
            lifecycleScope.launch {
                val entity = ProductRepository.getListingById(this@EditListingActivity, listingId) ?: return@launch
                selectedCoverImageUri = entity.primaryImageUri
                DrawableResolver.bindImage(
                    ivCoverPhoto,
                    entity.primaryImageResName,
                    entity.primaryImageUri,
                    R.drawable.img_product_giai_tich
                )
                edtListingTitle.setText(entity.title)
                edtPrice.setText(entity.price.toString())
                edtDescription.setText(entity.description)
                tvCategoryValue.text = when (entity.categoryId) {
                    "books" -> "Sách & Giáo trình"
                    "electronics" -> "Đồ điện tử & Phụ kiện"
                    "dorm" -> "Đồ dùng phòng KTX"
                    "fashion" -> "Thời trang & Ba lô"
                    else -> "Thiết bị học tập khác"
                }
                if (!entity.revisionNote.isNullOrBlank()) {
                    layoutAdminWarningBanner.visibility = View.VISIBLE
                    tvAdminWarningDesc.text = entity.revisionNote
                    overlayBlurWarning.visibility = View.VISIBLE
                    layoutBlurIndicator.visibility = View.VISIBLE
                } else {
                    layoutAdminWarningBanner.visibility = View.GONE
                    overlayBlurWarning.visibility = View.GONE
                    layoutBlurIndicator.visibility = View.GONE
                }
                applyConditionHighlight(entity.condition)
                applyMeetingSpots(entity.meetingSpotsCsv)
                applyAvailableTimes(entity.availableTimesCsv)
            }
        }
    }

    private fun applyMeetingSpots(spotsCsv: String) {
        if (spotsCsv.isBlank()) return
        val spots = listOf(
            chipSpot1 to "📍 Sảnh KTX Khu B",
            chipSpot2 to "📍 Thư viện trung tâm",
            chipSpot3 to "📍 Cổng KTX Bách khoa",
            chipSpot4 to "Căn tin khu A"
        )
        for ((chip, baseText) in spots) {
            val cleanBase = baseText.replace("📍", "").trim()
            val isSelected = spotsCsv.contains(cleanBase, ignoreCase = true)
            applyChipState(chip, baseText, isSelected)
        }
    }

    private fun applyAvailableTimes(timesCsv: String) {
        if (timesCsv.isBlank()) return
        isNoonSelected = timesCsv.contains("trưa", ignoreCase = true)
        isEveningSelected = timesCsv.contains("tối", ignoreCase = true)
        ivCheckNoon.setImageResource(if (isNoonSelected) R.drawable.ic_check_circle else R.drawable.ic_category_shapes)
        ivCheckNoon.setColorFilter(if (isNoonSelected) Color.parseColor("#005237") else Color.parseColor("#94A3B8"))
        ivCheckEvening.setImageResource(if (isEveningSelected) R.drawable.ic_check_circle else R.drawable.ic_category_shapes)
        ivCheckEvening.setColorFilter(if (isEveningSelected) Color.parseColor("#005237") else Color.parseColor("#94A3B8"))
    }

    private fun applyConditionHighlight(cond: String) {
        val conditionPills = listOf(pillCondLikeNew, pillCondGood, pillCondFair, pillCondUsed)
        val target = when {
            cond.contains("Như mới", true) -> pillCondLikeNew
            cond.contains("Khá", true) -> pillCondFair
            cond.contains("Đã dùng", true) -> pillCondUsed
            else -> pillCondGood
        }
        selectedCondition = cond.ifBlank { "Tốt" }
        for (pill in conditionPills) {
            if (pill == target) {
                pill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#005237"))
                pill.setTextColor(Color.WHITE)
                pill.paint.isFakeBoldText = true
                if (!pill.text.startsWith("✓ ")) {
                    pill.text = "✓ ${pill.text}"
                }
            } else {
                pill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F1F5F9"))
                pill.setTextColor(Color.parseColor("#334155"))
                pill.paint.isFakeBoldText = false
                if (pill.text.startsWith("✓ ")) {
                    pill.text = pill.text.removePrefix("✓ ")
                }
            }
        }
    }

    private fun initViews() {
        btnBackEditListing = findViewById(R.id.btnBackEditListing)

        ivCoverPhoto = findViewById(R.id.ivCoverPhoto)
        overlayBlurWarning = findViewById(R.id.overlayBlurWarning)
        layoutBlurIndicator = findViewById(R.id.layoutBlurIndicator)
        btnRetakeCoverPhoto = findViewById(R.id.btnRetakeCoverPhoto)
        btnAddMorePhotos = findViewById(R.id.btnAddMorePhotos)

        edtListingTitle = findViewById(R.id.edtListingTitle)
        layoutCategoryDropdown = findViewById(R.id.layoutCategoryDropdown)
        tvCategoryValue = findViewById(R.id.tvCategoryValue)

        pillCondLikeNew = findViewById(R.id.pillCondLikeNew)
        pillCondGood = findViewById(R.id.pillCondGood)
        pillCondFair = findViewById(R.id.pillCondFair)
        pillCondUsed = findViewById(R.id.pillCondUsed)

        edtPrice = findViewById(R.id.edtPrice)
        edtDescription = findViewById(R.id.edtDescription)

        chipSpot1 = findViewById(R.id.chipSpot1)
        chipSpot2 = findViewById(R.id.chipSpot2)
        chipSpot3 = findViewById(R.id.chipSpot3)
        chipSpot4 = findViewById(R.id.chipSpot4)

        cardTimeNoon = findViewById(R.id.cardTimeNoon)
        ivCheckNoon = findViewById(R.id.ivCheckNoon)
        cardTimeEvening = findViewById(R.id.cardTimeEvening)
        ivCheckEvening = findViewById(R.id.ivCheckEvening)

        btnResubmitForReview = findViewById(R.id.btnResubmitForReview)
        btnCancelEditListing = findViewById(R.id.btnCancelEditListing)
        btnSaveDraftListing = findViewById(R.id.btnSaveDraftListing)
    }

    private fun setupListeners() {
        btnBackEditListing.setOnClickListener {
            finish()
        }

        btnCancelEditListing.setOnClickListener {
            finish()
        }

        val openCoverPicker = { title: String ->
            imagePicker.showChooserDialog(title) { uri ->
                selectedCoverImageUri = uri.toString()
                DrawableResolver.bindImage(
                    ivCoverPhoto,
                    null,
                    selectedCoverImageUri,
                    R.drawable.img_product_giai_tich
                )
                overlayBlurWarning.visibility = View.GONE
                layoutBlurIndicator.visibility = View.GONE
                btnRetakeCoverPhoto.setBackgroundColor(Color.parseColor("#00B16A"))
                val btnTv = btnRetakeCoverPhoto.getChildAt(1) as? TextView
                btnTv?.text = "✓ Đã cập nhật ảnh bìa"
                isCoverPhotoRetaken = true
                Toast.makeText(this, "✓ Đã cập nhật ảnh sản phẩm từ thiết bị!", Toast.LENGTH_SHORT).show()
            }
        }

        ivCoverPhoto.setOnClickListener { openCoverPicker("Chọn ảnh bìa sản phẩm") }
        btnRetakeCoverPhoto.setOnClickListener { openCoverPicker("Chụp lại ảnh bìa rõ nét") }
        btnAddMorePhotos.setOnClickListener { openCoverPicker("Chụp hoặc chọn thêm ảnh sản phẩm") }

        // Chọn danh mục
        layoutCategoryDropdown.setOnClickListener {
            val categories = arrayOf(
                "Đồ điện tử & Phụ kiện",
                "Sách & Giáo trình",
                "Đồ dùng phòng KTX",
                "Thời trang & Ba lô",
                "Thiết bị học tập khác"
            )
            AlertDialog.Builder(this)
                .setTitle("Chọn danh mục món đồ")
                .setItems(categories) { _, which ->
                    tvCategoryValue.text = categories[which]
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Tình trạng món đồ
        val conditionPills = listOf(pillCondLikeNew, pillCondGood, pillCondFair, pillCondUsed)
        fun selectCondition(selected: TextView) {
            for (pill in conditionPills) {
                if (pill == selected) {
                    pill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#005237"))
                    pill.setTextColor(Color.WHITE)
                    pill.paint.isFakeBoldText = true
                    if (!pill.text.startsWith("✓ ")) {
                        pill.text = "✓ ${pill.text}"
                    }
                    selectedCondition = pill.text.toString().removePrefix("✓ ").trim()
                } else {
                    pill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F1F5F9"))
                    pill.setTextColor(Color.parseColor("#334155"))
                    pill.paint.isFakeBoldText = false
                    if (pill.text.startsWith("✓ ")) {
                        pill.text = pill.text.removePrefix("✓ ")
                    }
                }
            }
        }

        pillCondLikeNew.setOnClickListener { selectCondition(pillCondLikeNew) }
        pillCondGood.setOnClickListener { selectCondition(pillCondGood) }
        pillCondFair.setOnClickListener { selectCondition(pillCondFair) }
        pillCondUsed.setOnClickListener { selectCondition(pillCondUsed) }

        // Điểm hẹn an toàn chips toggle
        setupChipToggle(chipSpot1, "📍 Sảnh KTX Khu B")
        setupChipToggle(chipSpot2, "📍 Thư viện trung tâm")
        setupChipToggle(chipSpot3, "📍 Cổng KTX Bách khoa")
        setupChipToggle(chipSpot4, "Căn tin khu A")

        // Thời gian rảnh
        cardTimeNoon.setOnClickListener {
            isNoonSelected = !isNoonSelected
            ivCheckNoon.setImageResource(if (isNoonSelected) R.drawable.ic_check_circle else R.drawable.ic_category_shapes)
            ivCheckNoon.setColorFilter(if (isNoonSelected) Color.parseColor("#005237") else Color.parseColor("#94A3B8"))
        }

        cardTimeEvening.setOnClickListener {
            isEveningSelected = !isEveningSelected
            ivCheckEvening.setImageResource(if (isEveningSelected) R.drawable.ic_check_circle else R.drawable.ic_category_shapes)
            ivCheckEvening.setColorFilter(if (isEveningSelected) Color.parseColor("#005237") else Color.parseColor("#94A3B8"))
        }

        // Lưu bản nháp
        btnSaveDraftListing.setOnClickListener {
            saveOrResubmit(asDraft = true)
        }

        // GỬI LẠI ĐỂ DUYỆT
        btnResubmitForReview.setOnClickListener {
            val title = edtListingTitle.text.toString().trim()
            val desc = edtDescription.text.toString().trim()

            if (title.isEmpty()) {
                edtListingTitle.error = "Vui lòng nhập tiêu đề"
                edtListingTitle.requestFocus()
                return@setOnClickListener
            }

            if (desc.length < 15) {
                Toast.makeText(this, "Mô tả chi tiết cần tối thiểu 15 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveOrResubmit(asDraft = false)
        }
    }

    private fun saveOrResubmit(asDraft: Boolean) {
        val title = edtListingTitle.text.toString().trim().ifBlank { "Tin đăng sinh viên" }
        val desc = edtDescription.text.toString().trim()
        val price = SecurityUtils.parseVnd(edtPrice.text.toString())
        val catLabel = tvCategoryValue.text.toString()
        val categoryId = when {
            catLabel.contains("Sách", true) -> "books"
            catLabel.contains("điện tử", true) -> "electronics"
            catLabel.contains("KTX", true) -> "dorm"
            catLabel.contains("Thời trang", true) -> "fashion"
            else -> "tools"
        }
        val spots = listOf(chipSpot1, chipSpot2, chipSpot3, chipSpot4)
            .filter { it.text.contains("✓") }
            .map { it.text.toString().replace("✓", "").replace("📍", "").trim() }
            .joinToString(", ")
            .ifBlank { "Sảnh Thư viện trung tâm" }
        val times = buildList {
            if (isNoonSelected) add("Buổi trưa (11:30–13:30)")
            if (isEveningSelected) add("Buổi tối (17:30–20:30)")
        }.joinToString(", ")

        btnResubmitForReview.isEnabled = false
        btnSaveDraftListing.isEnabled = false

        lifecycleScope.launch {
            val updated = if (listingId.isNotBlank()) {
                ProductRepository.updateListing(
                    context = this@EditListingActivity,
                    listingId = listingId,
                    title = title,
                    categoryId = categoryId,
                    condition = selectedCondition,
                    price = price,
                    description = desc,
                    meetingSpotsCsv = spots,
                    availableTimesCsv = times,
                    asDraft = asDraft,
                    imageUri = selectedCoverImageUri
                )
            } else {
                ProductRepository.createSingleListing(
                    context = this@EditListingActivity,
                    title = title,
                    categoryId = categoryId,
                    condition = selectedCondition,
                    price = price,
                    isFree = price == 0L,
                    hubName = spots.substringBefore(",").trim(),
                    description = desc,
                    imageResId = R.drawable.img_product_giai_tich,
                    imageUri = selectedCoverImageUri
                )
            }

            if (asDraft) {
                Toast.makeText(this@EditListingActivity, "💾 Đã lưu bản nháp \"$title\"!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this@EditListingActivity, "✓ Đã gửi lại tin \"$title\" tới Ban Quản trị chờ duyệt!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@EditListingActivity, SingleListingSubmittedSuccessActivity::class.java).apply {
                    putExtra("EXTRA_PRODUCT_ID", updated?.id ?: listingId)
                    putExtra("EXTRA_PRODUCT_TITLE", updated?.title ?: title)
                    putExtra("EXTRA_PRODUCT_PRICE", (updated?.price ?: price).toString())
                    putExtra("EXTRA_PRODUCT_LOCATION", spots.substringBefore(",").trim())
                }
                startActivity(intent)
                finish()
            }
        }
    }

    private fun applyChipState(chip: TextView, baseText: String, isSelected: Boolean) {
        if (isSelected) {
            chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00B16A"))
            chip.setTextColor(Color.WHITE)
            chip.text = "$baseText ✓"
        } else {
            chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EFF6FF"))
            chip.setTextColor(Color.parseColor("#3B82F6"))
            chip.text = "+ $baseText"
        }
    }

    private fun setupChipToggle(chip: TextView, baseText: String) {
        chip.setOnClickListener {
            val isSelected = !chip.text.contains("✓")
            applyChipState(chip, baseText, isSelected)
        }
    }
}

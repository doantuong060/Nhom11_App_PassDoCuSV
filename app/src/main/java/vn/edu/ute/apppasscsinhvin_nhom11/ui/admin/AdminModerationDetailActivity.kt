package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminModerationDetailBundle
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminModerationDetailBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

/**
 * Dedicated Admin Moderation Detail screen for inspecting any listing or combo
 * (photos, AI check, reports, appeals, seller profile) and executing Approve / Revision / Remove.
 */
class AdminModerationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminModerationDetailBinding
    private var listingId: String = ""
    private var currentBundle: AdminModerationDetailBundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminModerationDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminModerationDetail) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
            insets
        }

        listingId = intent.getStringExtra(EXTRA_LISTING_ID).orEmpty()
        if (listingId.isBlank()) {
            Toast.makeText(this, "Không xác định được bài đăng cần kiểm duyệt", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupListeners()
        loadDetail()
    }

    private fun loadDetail() {
        lifecycleScope.launch {
            val bundle = EngagementRepository.getModerationDetailBundle(
                this@AdminModerationDetailActivity,
                listingId
            )
            if (bundle == null) {
                Toast.makeText(
                    this@AdminModerationDetailActivity,
                    "Bài đăng không còn tồn tại trong CSDL",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
                return@launch
            }
            currentBundle = bundle
            bindBundle(bundle)
        }
    }

    private fun bindBundle(bundle: AdminModerationDetailBundle) {
        val listing = bundle.listing
        val seller = bundle.seller

        binding.tvDetailListingCode.text = "ADMIN PORTAL • ${listing.id}"
        binding.tvDetailTypeBadge.text = if (listing.listingType == "COMBO") {
            "Combo (${bundle.comboItems.size} món)"
        } else {
            "Tin lẻ • ${formatCategory(listing.categoryId)}"
        }

        when (listing.status) {
            "ACTIVE" -> {
                binding.tvDetailStatusBadge.text = "ĐANG HIỂN THỊ"
                binding.tvDetailStatusBadge.setTextColor(getColor(R.color.badge_verified_text))
                binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_count_badge_green)
            }
            "REVISION" -> {
                binding.tvDetailStatusBadge.text = "CẦN SỬA"
                binding.tvDetailStatusBadge.setTextColor(getColor(R.color.badge_pending_text))
                binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_badge_pending_amber)
            }
            "REMOVED" -> {
                binding.tvDetailStatusBadge.text = "ĐÃ GỠ"
                binding.tvDetailStatusBadge.setTextColor(getColor(R.color.error))
                binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_badge_discount)
            }
            else -> {
                binding.tvDetailStatusBadge.text = if (listing.aiFlagged) "AI GẮN CỜ" else "CHỜ DUYỆT"
                binding.tvDetailStatusBadge.setTextColor(
                    getColor(if (listing.aiFlagged) R.color.error else R.color.badge_pending_text)
                )
                binding.tvDetailStatusBadge.setBackgroundResource(
                    if (listing.aiFlagged) R.drawable.bg_badge_discount else R.drawable.bg_badge_pending_amber
                )
            }
        }

        DrawableResolver.bindImage(
            binding.ivDetailCoverImage,
            listing.primaryImageResName,
            listing.primaryImageUri,
            R.drawable.img_product_giai_tich
        )

        binding.tvDetailTitle.text = listing.title
        binding.tvDetailPrice.text = if (listing.isFree || listing.price == 0L) {
            "Miễn phí 0đ"
        } else {
            SecurityUtils.formatVnd(listing.price)
        }
        val origPrice = listing.originalPrice
        if (origPrice != null && origPrice > listing.price) {
            binding.tvDetailOriginalPrice.visibility = View.VISIBLE
            binding.tvDetailOriginalPrice.text = SecurityUtils.formatVnd(origPrice)
            binding.tvDetailOriginalPrice.paintFlags =
                binding.tvDetailOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            binding.tvDetailOriginalPrice.visibility = View.GONE
        }

        binding.tvDetailConditionHub.text = "Tình trạng: ${listing.condition} • Khu vực: ${listing.hubName}"
        val meetSpots = listing.meetingSpotsCsv.ifBlank { listing.hubName }
        val meetTime = listing.availableTimesCsv.ifBlank { "Linh hoạt trong ngày" }
        binding.tvDetailMeetingInfo.text = "Điểm hẹn: $meetSpots • Khung giờ: $meetTime"
        binding.tvDetailDescription.text = listing.description

        // Combo items list
        if (bundle.comboItems.isNotEmpty()) {
            binding.layoutDetailComboItems.visibility = View.VISIBLE
            binding.containerDetailComboItems.removeAllViews()
            bundle.comboItems.forEachIndexed { idx, item ->
                val estSuffix = if (item.estimatedPrice > 0L) {
                    " • ~${SecurityUtils.formatVndCompact(item.estimatedPrice)}"
                } else ""
                val rowTv = TextView(this).apply {
                    text = "${idx + 1}. ${item.itemTitle} (${item.itemCondition})$estSuffix"
                    textSize = 12.5f
                    setTextColor(getColor(R.color.text_primary))
                    setPadding(0, 4, 0, 4)
                }
                binding.containerDetailComboItems.addView(rowTv)
            }
        } else {
            binding.layoutDetailComboItems.visibility = View.GONE
        }

        // AI Check
        val (aiFlagged, aiSummary) = ProductRepository.buildListingAiSummary(listing)
        binding.layoutDetailAiBox.setBackgroundResource(
            if (aiFlagged) R.drawable.bg_ai_warning_box else R.drawable.bg_ai_safe_box
        )
        binding.ivDetailAiIcon.setImageResource(
            if (aiFlagged) R.drawable.ic_warning_amber else R.drawable.ic_shield_check_green
        )
        binding.tvDetailAiSummary.setTextColor(
            Color.parseColor(if (aiFlagged) "#B45309" else "#047857")
        )
        binding.tvDetailAiSummary.text = listing.aiFlagReason?.takeIf { it.isNotBlank() } ?: aiSummary

        if (!listing.revisionNote.isNullOrBlank()) {
            binding.tvDetailRevisionHistoryNote.visibility = View.VISIBLE
            binding.tvDetailRevisionHistoryNote.text = "Ghi chú BQT gần nhất: ${listing.revisionNote}"
        } else {
            binding.tvDetailRevisionHistoryNote.visibility = View.GONE
        }

        // Reports & Appeals history
        if (bundle.reports.isNotEmpty() || bundle.appeals.isNotEmpty()) {
            binding.cardDetailReportsAppeals.visibility = View.VISIBLE
            binding.containerDetailReportsAppeals.removeAllViews()
            for (r in bundle.reports) {
                binding.containerDetailReportsAppeals.addView(TextView(this).apply {
                    text = "• [${r.status}] Tố cáo (${r.reportCount} lượt): ${r.reason}"
                    textSize = 12f
                    setTextColor(getColor(R.color.error))
                    setPadding(0, 4, 0, 4)
                })
            }
            for (a in bundle.appeals) {
                binding.containerDetailReportsAppeals.addView(TextView(this).apply {
                    text = "• [${a.status}] Khiếu nại SV: ${a.message}"
                    textSize = 12f
                    setTextColor(getColor(R.color.warning))
                    setPadding(0, 4, 0, 4)
                })
            }
        } else {
            binding.cardDetailReportsAppeals.visibility = View.GONE
        }

        // Seller Info
        binding.tvDetailSellerName.text = "${seller?.fullName ?: "Sinh viên"} (MSSV: ${seller?.studentId ?: "Chưa rõ"})"
        val verifiedLabel = if (seller?.verificationStatus == "VERIFIED") "✓ Đã xác minh SV" else "Chưa xác minh SV"
        binding.tvDetailSellerMeta.text =
            "${seller?.university ?: "Campus"} • $verifiedLabel • ${bundle.sellerActiveCount} tin đang mở • Cảnh cáo: ${seller?.warningCount ?: 0}"

        // Sticky Actions adapt to state
        when (listing.status) {
            "REMOVED" -> {
                binding.btnDetailRemove.visibility = View.GONE
                binding.btnDetailRequestRevision.visibility = View.VISIBLE
                binding.btnDetailApprove.text = "Khôi phục lên sàn"
            }
            "ACTIVE" -> {
                binding.btnDetailRemove.visibility = View.VISIBLE
                binding.btnDetailRequestRevision.visibility = View.VISIBLE
                binding.btnDetailApprove.text = "Giữ hiển thị"
            }
            else -> {
                binding.btnDetailRemove.visibility = View.VISIBLE
                binding.btnDetailRequestRevision.visibility = View.VISIBLE
                binding.btnDetailApprove.text = "Duyệt lên sàn"
            }
        }
    }

    private fun setupListeners() {
        binding.btnBackDetailAdmin.setOnClickListener { finish() }

        binding.btnOpenStudentPreview.setOnClickListener {
            val listing = currentBundle?.listing ?: return@setOnClickListener
            if (listing.listingType == "COMBO") {
                startActivity(Intent(this, ComboDetailActiveActivity::class.java).apply {
                    putExtra(ComboDetailActiveActivity.EXTRA_COMBO_ID, listing.id)
                })
            } else {
                startActivity(Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, listing.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, listing.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, listing.price)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, listing.hubName)
                })
            }
        }

        binding.btnDetailInspectSeller.setOnClickListener {
            val seller = currentBundle?.seller ?: return@setOnClickListener
            startActivity(Intent(this, AdminStudentApprovalActivity::class.java).apply {
                putExtra(AdminStudentApprovalActivity.EXTRA_INITIAL_FILTER, "ALL")
            })
        }

        binding.btnDetailApprove.setOnClickListener {
            val listing = currentBundle?.listing ?: return@setOnClickListener
            executeModeration(listing, if (listing.status == "REMOVED") "RESTORE" else "APPROVE", null)
        }

        binding.btnDetailRequestRevision.setOnClickListener {
            val listing = currentBundle?.listing ?: return@setOnClickListener
            promptReason(
                title = "Yêu cầu sinh viên chỉnh sửa",
                templateCategory = "LISTING_REVISION",
                fallbackPresets = arrayOf(
                    "Ảnh chụp sản phẩm bị mờ hoặc chưa rõ chi tiết.",
                    "Mô tả còn thiếu tình trạng sử dụng & địa điểm giao dịch.",
                    "Giá đăng chưa hợp lý, vui lòng cập nhật lại."
                )
            ) { reason ->
                executeModeration(listing, "REVISION", reason)
            }
        }

        binding.btnDetailRemove.setOnClickListener {
            val listing = currentBundle?.listing ?: return@setOnClickListener
            promptReason(
                title = "Gỡ bài đăng vi phạm",
                templateCategory = "LISTING_REMOVE",
                fallbackPresets = arrayOf(
                    "Mặt hàng vi phạm quy định Campus UniTrade.",
                    "Nghi ngờ hàng giả / kém chất lượng.",
                    "Tin spam hoặc mô tả sai sự thật."
                )
            ) { reason ->
                executeModeration(listing, "REMOVE", reason)
            }
        }
    }

    private fun executeModeration(listing: ListingEntity, decision: String, note: String?) {
        lifecycleScope.launch {
            if (listing.listingType == "COMBO") {
                EngagementRepository.moderateCombo(
                    this@AdminModerationDetailActivity,
                    listing,
                    if (decision == "RESTORE") "APPROVE" else decision,
                    note
                )
            } else {
                EngagementRepository.moderateSingleListing(
                    this@AdminModerationDetailActivity,
                    listing,
                    decision,
                    note
                )
            }
            val msg = when (decision) {
                "APPROVE", "RESTORE" -> "✓ Đã duyệt bài đăng lên sàn Campus!"
                "REVISION" -> "Đã gửi yêu cầu chỉnh sửa tới sinh viên."
                else -> "Đã gỡ bài đăng vi phạm và gửi cảnh cáo."
            }
            Toast.makeText(this@AdminModerationDetailActivity, msg, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun promptReason(
        title: String,
        templateCategory: String,
        fallbackPresets: Array<String>,
        onConfirm: (String) -> Unit
    ) {
        lifecycleScope.launch {
            val dbTemplates = EngagementRepository.getReasonTemplates(
                this@AdminModerationDetailActivity,
                templateCategory
            )
            val presets = if (dbTemplates.isNotEmpty()) {
                dbTemplates.map { it.body }.toTypedArray()
            } else {
                fallbackPresets
            }
            var picked = 0
            val input = EditText(this@AdminModerationDetailActivity).apply {
                hint = "Nhập lý do chi tiết gửi sinh viên (tùy chọn)..."
                setPadding(40, 20, 40, 20)
            }
            val box = LinearLayout(this@AdminModerationDetailActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 8, 20, 0)
                addView(input)
            }
            AlertDialog.Builder(this@AdminModerationDetailActivity)
                .setTitle(title)
                .setSingleChoiceItems(presets, 0) { _, which -> picked = which }
                .setView(box)
                .setPositiveButton("Xác nhận") { _, _ ->
                    onConfirm(input.text.toString().trim().ifBlank { presets[picked] })
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun formatCategory(categoryId: String): String = when (categoryId) {
        "books" -> "Sách & Giáo trình"
        "electronics" -> "Đồ điện tử"
        "dorm" -> "Đồ phòng trọ / KTX"
        "tools" -> "Dụng cụ học tập"
        "fashion" -> "Quần áo / Đồng phục"
        "vehicles" -> "Xe đạp / Phụ kiện"
        else -> "Khác"
    }

    companion object {
        const val EXTRA_LISTING_ID = "extra_admin_moderation_listing_id"
    }
}

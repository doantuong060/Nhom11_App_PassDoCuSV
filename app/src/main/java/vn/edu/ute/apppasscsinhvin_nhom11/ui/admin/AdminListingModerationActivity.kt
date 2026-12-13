package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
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
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminDashboardStats
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminListingModerationBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemReportedListingBinding

/**
 * Admin portal screen for moderating single student listings (PENDING, AI_FLAGGED, REPORTED OPEN, REMOVED/REVISION),
 * seamlessly synced with Student UI through Room UniTradeDatabase.
 */
class AdminListingModerationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminListingModerationBinding
    private var currentTab = "PENDING" // PENDING | AI_FLAGGED | OPEN | REMOVED
    private var searchQuery = ""
    private var loadSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminListingModerationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, 0)
            insets
        }

        currentTab = intent.getStringExtra(AdminNavHelper.EXTRA_INITIAL_TAB)?.takeIf { it.isNotBlank() } ?: "PENDING"
        syncChipSelection()

        setupHeaderAndTabs()
        setupBottomNav()
        loadModerationData()
    }

    override fun onResume() {
        super.onResume()
        loadModerationData()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val requestedTab = intent.getStringExtra(AdminNavHelper.EXTRA_INITIAL_TAB)
        if (!requestedTab.isNullOrBlank()) {
            currentTab = requestedTab
            syncChipSelection()
            setupBottomNav()
        }
        loadModerationData()
    }

    private fun syncChipSelection() {
        when (currentTab) {
            "OPEN" -> binding.chipTabReported.isChecked = true
            "AI_FLAGGED" -> binding.chipTabAiFlagged.isChecked = true
            "REMOVED" -> binding.chipTabRemoved.isChecked = true
            else -> binding.chipTabPendingNew.isChecked = true
        }
    }

    private fun setupBottomNav() {
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = binding.root,
            activeTab = AdminNavHelper.TAB_MODERATION,
            onModerationTabClick = {
                currentTab = "PENDING"
                syncChipSelection()
                loadModerationData()
            },
            onRefreshRequested = { loadModerationData() }
        )
    }

    private fun loadModerationData() {
        val mySeq = ++loadSeq
        val activeTab = currentTab
        val normQuery = SecurityUtils.normalizeText(searchQuery)

        lifecycleScope.launch {
            val stats = EngagementRepository.getAdminDashboardStats(this@AdminListingModerationActivity)
            val db = UniTradeDatabase.getInstance(this@AdminListingModerationActivity)

            if (mySeq != loadSeq) return@launch
            bindStats(stats)

            val sellerCache = mutableMapOf<String, UserEntity?>()
            suspend fun findSeller(sellerId: String): UserEntity? {
                return sellerCache.getOrPut(sellerId) { db.userDao().getUserById(sellerId) }
            }

            if (activeTab == "OPEN") {
                val reports = db.engagementDao().getReportsByTypeAndStatus("LISTING", "OPEN")
                val listingMap = mutableMapOf<String, ListingEntity?>()
                for (r in reports) {
                    val listing = db.catalogDao().getListingById(r.targetId)
                    listingMap[r.targetId] = listing
                    if (listing != null) {
                        findSeller(listing.sellerId)
                    }
                }
                val filtered = if (normQuery.isEmpty()) reports else reports.filter { r ->
                    val titleMatch = SecurityUtils.normalizeText(r.targetTitle).contains(normQuery)
                    val sellerName = listingMap[r.targetId]?.let { sellerCache[it.sellerId]?.fullName } ?: r.sellerDisplay
                    titleMatch || SecurityUtils.normalizeText(sellerName).contains(normQuery)
                }
                if (mySeq != loadSeq) return@launch
                renderReportedListings(filtered, listingMap, sellerCache)
            } else {
                val listings = when (activeTab) {
                    "AI_FLAGGED" -> db.catalogDao().getAiFlaggedSingleListings()
                    "REMOVED" -> {
                        val removed = db.catalogDao().getSingleListingsByStatus("REMOVED")
                        val revision = db.catalogDao().getSingleListingsByStatus("REVISION")
                        (removed + revision).sortedByDescending { it.createdAt }
                    }
                    else -> db.catalogDao().getSingleListingsByStatus("PENDING")
                }
                for (l in listings) {
                    findSeller(l.sellerId)
                }
                val filtered = if (normQuery.isEmpty()) listings else listings.filter { l ->
                    val titleMatch = SecurityUtils.normalizeText(l.title).contains(normQuery)
                    val sellerName = sellerCache[l.sellerId]?.fullName.orEmpty()
                    titleMatch || SecurityUtils.normalizeText(sellerName).contains(normQuery)
                }
                if (mySeq != loadSeq) return@launch
                if (activeTab == "REMOVED") {
                    renderRemovedOrRevisionListings(filtered, sellerCache)
                } else {
                    renderPendingListings(filtered, sellerCache)
                }
            }
        }
    }

    private fun bindStats(stats: AdminDashboardStats) {
        binding.tvStatPendingCount.text = stats.pendingSingleListings.toString()
        binding.tvStatAiFlaggedCount.text = stats.aiFlaggedSingleListings.toString()
        binding.tvStatReportedCount.text = stats.openReports.toString()
        binding.tvStatRemovedCount.text = (stats.removedListings + stats.revisionListings).toString()

        binding.tvAdminPostCountBadge.text = (stats.pendingSingleListings + stats.openReports).toString()
        binding.tvAdminComboCountBadge.text = stats.pendingCombos.toString()
        binding.tvAdminDemandCountBadge.text = stats.pendingDemands.toString()

        binding.chipTabPendingNew.text = "Chờ duyệt mới (${stats.pendingSingleListings})"
        binding.chipTabAiFlagged.text = "AI gắn cờ (${stats.aiFlaggedSingleListings})"
        binding.chipTabReported.text = "Bị tố cáo (${stats.openReports})"
        binding.chipTabRemoved.text = "Đã gỡ / Cần sửa (${stats.removedListings + stats.revisionListings})"
    }

    private fun renderPendingListings(
        listings: List<ListingEntity>,
        sellerMap: Map<String, UserEntity?>
    ) {
        binding.containerReportedListings.removeAllViews()
        if (listings.isEmpty()) {
            addEmptyState(
                if (currentTab == "AI_FLAGGED") "Không có bài đăng nào bị AI gắn cờ."
                else "Không còn bài đăng mới nào đang chờ duyệt."
            )
            return
        }

        val inflater = LayoutInflater.from(this)
        for (listing in listings) {
            val itemBinding = ItemReportedListingBinding.inflate(inflater, binding.containerReportedListings, false)
            val seller = sellerMap[listing.sellerId]
            val aiCheck = ProductRepository.buildListingAiSummary(listing)

            itemBinding.tvViolationReason.text = if (aiCheck.first) {
                "⚠️ Cần kiểm tra kỹ • ${formatCategory(listing.categoryId)}"
            } else {
                "⏳ Tin chờ duyệt • ${formatCategory(listing.categoryId)}"
            }
            itemBinding.tvViolationReason.setTextColor(
                Color.parseColor(if (aiCheck.first) "#B45309" else "#006947")
            )
            itemBinding.tvReportCount.text = if (aiCheck.first) "AI gắn cờ" else "Mới gửi"
            itemBinding.tvReportCount.setTextColor(
                Color.parseColor(if (aiCheck.first) "#B91C1C" else "#047857")
            )
            itemBinding.tvReportCount.setBackgroundResource(
                if (aiCheck.first) R.drawable.bg_badge_discount else R.drawable.bg_count_badge_green
            )

            bindCommonListingInfo(itemBinding, listing, seller, aiCheck.first, aiCheck.second)

            itemBinding.root.setOnClickListener { openListingPreview(listing) }

            itemBinding.btnSecondaryModerationAction.visibility = View.VISIBLE
            itemBinding.btnSecondaryModerationAction.text = "Gỡ tin"
            itemBinding.btnSecondaryModerationAction.setOnClickListener {
                promptModerationNoteDialog(
                    title = "Gỡ bài đăng vi phạm",
                    presets = arrayOf(
                        "Mặt hàng bị cấm trong Campus",
                        "Nghi ngờ hàng giả / kém chất lượng",
                        "Tin spam / trùng lặp nhiều lần"
                    )
                ) { reason ->
                    lifecycleScope.launch {
                        EngagementRepository.moderateSingleListing(
                            this@AdminListingModerationActivity,
                            listing,
                            "REMOVE",
                            reason
                        )
                        Toast.makeText(this@AdminListingModerationActivity, "Đã gỡ tin \"${listing.title}\"!", Toast.LENGTH_SHORT).show()
                        loadModerationData()
                    }
                }
            }

            itemBinding.btnIgnoreReport.visibility = View.VISIBLE
            itemBinding.btnIgnoreReport.text = "Yêu cầu sửa"
            itemBinding.btnIgnoreReport.setOnClickListener {
                promptModerationNoteDialog(
                    title = "Yêu cầu sinh viên chỉnh sửa tin",
                    presets = arrayOf(
                        "Ảnh chụp chưa rõ mặt hàng, vui lòng bổ sung ảnh thật.",
                        "Mô tả còn thiếu tình trạng sử dụng & địa điểm giao dịch.",
                        "Giá đăng chưa hợp lý, vui lòng điều chỉnh lại."
                    )
                ) { note ->
                    lifecycleScope.launch {
                        EngagementRepository.moderateSingleListing(
                            this@AdminListingModerationActivity,
                            listing,
                            "REVISION",
                            note
                        )
                        Toast.makeText(
                            this@AdminListingModerationActivity,
                            "Đã gửi yêu cầu chỉnh sửa tới ${seller?.fullName ?: "sinh viên"}!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadModerationData()
                    }
                }
            }

            itemBinding.btnRemoveListing.visibility = View.VISIBLE
            itemBinding.btnRemoveListing.text = "Duyệt đăng"
            itemBinding.btnRemoveListing.setIconResource(R.drawable.ic_check_circle)
            itemBinding.btnRemoveListing.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006947"))
            itemBinding.btnRemoveListing.setOnClickListener {
                lifecycleScope.launch {
                    EngagementRepository.moderateSingleListing(
                        this@AdminListingModerationActivity,
                        listing,
                        "APPROVE",
                        null
                    )
                    Toast.makeText(
                        this@AdminListingModerationActivity,
                        "✓ Đã duyệt tin \"${listing.title}\" lên sàn!",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadModerationData()
                }
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun renderReportedListings(
        reports: List<ReportEntity>,
        listingMap: Map<String, ListingEntity?>,
        sellerMap: Map<String, UserEntity?>
    ) {
        binding.containerReportedListings.removeAllViews()
        if (reports.isEmpty()) {
            addEmptyState("Hiện không có bài đăng nào bị sinh viên tố cáo.")
            return
        }

        val inflater = LayoutInflater.from(this)
        for (report in reports) {
            val itemBinding = ItemReportedListingBinding.inflate(inflater, binding.containerReportedListings, false)
            val listing = listingMap[report.targetId]
            val seller = listing?.let { sellerMap[it.sellerId] }

            itemBinding.tvViolationReason.text = "⚠️ Tố cáo: ${report.reason}"
            itemBinding.tvViolationReason.setTextColor(Color.parseColor("#DC2626"))
            itemBinding.tvReportCount.text = "${report.reportCount} lượt tố cáo"
            itemBinding.tvReportCount.setTextColor(Color.parseColor("#B91C1C"))
            itemBinding.tvReportCount.setBackgroundResource(R.drawable.bg_badge_discount)

            itemBinding.tvReportedTitle.text = listing?.title ?: report.targetTitle
            itemBinding.tvReportedPrice.text = when {
                listing != null -> if (listing.isFree || listing.price == 0L) "Miễn phí 0đ" else SecurityUtils.formatVnd(listing.price)
                report.priceDisplay.isNotBlank() -> report.priceDisplay
                else -> "Đang kiểm tra"
            }
            itemBinding.tvReportedSeller.text = if (seller != null) {
                "Người đăng: ${seller.fullName} (${seller.faculty}) · Cảnh cáo: ${seller.warningCount}"
            } else {
                report.sellerDisplay.ifBlank { "Sinh viên Campus" }
            }
            itemBinding.tvReportedDescription.text = listing?.description?.takeIf { it.isNotBlank() }
                ?: "Tin bị sinh viên báo cáo vi phạm từ giao diện xem chi tiết."

            itemBinding.layoutAiAssessmentBox.setBackgroundResource(R.drawable.bg_ai_warning_box)
            itemBinding.ivAiAssessmentIcon.setImageResource(R.drawable.ic_warning_amber)
            itemBinding.tvAiAssessmentText.setTextColor(Color.parseColor("#B45309"))
            itemBinding.tvAiAssessmentText.text = "Lý do báo cáo (${report.reportCount} lượt): ${report.reason}"

            if (listing != null) {
                DrawableResolver.bindImage(
                    itemBinding.ivReportedThumb,
                    listing.primaryImageResName,
                    listing.primaryImageUri,
                    R.drawable.ic_eco
                )
            }

            itemBinding.root.setOnClickListener {
                listing?.let { openListingPreview(it) }
            }

            itemBinding.btnSecondaryModerationAction.visibility = if (listing != null) View.VISIBLE else View.GONE
            itemBinding.btnSecondaryModerationAction.text = "Yêu cầu sửa"
            itemBinding.btnSecondaryModerationAction.setOnClickListener {
                listing?.let { target ->
                    promptModerationNoteDialog(
                        title = "Yêu cầu sửa theo báo cáo",
                        presets = arrayOf(report.reason, "Bổ sung mô tả trung thực & ảnh rõ nét.")
                    ) { note ->
                        lifecycleScope.launch {
                            EngagementRepository.moderateSingleListing(
                                this@AdminListingModerationActivity,
                                target,
                                "REVISION",
                                note
                            )
                            Toast.makeText(this@AdminListingModerationActivity, "Đã chuyển về trạng thái Cần sửa!", Toast.LENGTH_SHORT).show()
                            loadModerationData()
                        }
                    }
                }
            }

            itemBinding.btnIgnoreReport.visibility = View.VISIBLE
            itemBinding.btnIgnoreReport.text = "Bỏ qua"
            itemBinding.btnIgnoreReport.setOnClickListener {
                lifecycleScope.launch {
                    EngagementRepository.ignoreListingReport(this@AdminListingModerationActivity, report)
                    Toast.makeText(this@AdminListingModerationActivity, "Đã bỏ qua tố cáo hợp lệ.", Toast.LENGTH_SHORT).show()
                    loadModerationData()
                }
            }

            itemBinding.btnRemoveListing.visibility = View.VISIBLE
            itemBinding.btnRemoveListing.text = "Gỡ tin"
            itemBinding.btnRemoveListing.setIconResource(R.drawable.ic_delete)
            itemBinding.btnRemoveListing.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DC2626"))
            itemBinding.btnRemoveListing.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Xác nhận gỡ bài đăng")
                    .setMessage("Bài \"${itemBinding.tvReportedTitle.text}\" sẽ bị gỡ khỏi sàn và người bán nhận thông báo cảnh cáo. Tiếp tục?")
                    .setPositiveButton("Gỡ bỏ") { _, _ ->
                        lifecycleScope.launch {
                            EngagementRepository.removeReportedListing(this@AdminListingModerationActivity, report)
                            Toast.makeText(this@AdminListingModerationActivity, "✓ Đã gỡ bỏ bài đăng vi phạm!", Toast.LENGTH_SHORT).show()
                            loadModerationData()
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun renderRemovedOrRevisionListings(
        listings: List<ListingEntity>,
        sellerMap: Map<String, UserEntity?>
    ) {
        binding.containerReportedListings.removeAllViews()
        if (listings.isEmpty()) {
            addEmptyState("Chưa có bài đăng nào bị gỡ bỏ hoặc đang chờ chỉnh sửa.")
            return
        }

        val inflater = LayoutInflater.from(this)
        for (listing in listings) {
            val itemBinding = ItemReportedListingBinding.inflate(inflater, binding.containerReportedListings, false)
            val seller = sellerMap[listing.sellerId]
            val isRemoved = listing.status == "REMOVED"

            itemBinding.tvViolationReason.text = if (isRemoved) "✕ Đã gỡ vi phạm" else "✎ Chờ sinh viên chỉnh sửa"
            itemBinding.tvViolationReason.setTextColor(Color.parseColor(if (isRemoved) "#DC2626" else "#D97706"))
            itemBinding.tvReportCount.text = if (isRemoved) "Đã gỡ" else "Cần sửa"
            itemBinding.tvReportCount.setTextColor(Color.parseColor(if (isRemoved) "#B91C1C" else "#B45309"))
            itemBinding.tvReportCount.setBackgroundResource(
                if (isRemoved) R.drawable.bg_badge_discount else R.drawable.bg_badge_pending_amber
            )

            val note = listing.revisionNote?.takeIf { it.isNotBlank() }
                ?: if (isRemoved) "Vi phạm chính sách Campus UniTrade." else "Đã gửi yêu cầu bổ sung thông tin."
            bindCommonListingInfo(itemBinding, listing, seller, true, "Ghi chú BQT: $note")

            itemBinding.btnSecondaryModerationAction.visibility = View.GONE
            itemBinding.btnRemoveListing.visibility = View.GONE
            itemBinding.btnIgnoreReport.visibility = View.VISIBLE
            itemBinding.btnIgnoreReport.text = "Khôi phục lên sàn"
            itemBinding.btnIgnoreReport.setOnClickListener {
                lifecycleScope.launch {
                    EngagementRepository.moderateSingleListing(
                        this@AdminListingModerationActivity,
                        listing,
                        "RESTORE",
                        null
                    )
                    Toast.makeText(
                        this@AdminListingModerationActivity,
                        "✓ Đã khôi phục tin \"${listing.title}\" lên sàn!",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadModerationData()
                }
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun bindCommonListingInfo(
        itemBinding: ItemReportedListingBinding,
        listing: ListingEntity,
        seller: UserEntity?,
        isWarning: Boolean,
        aiBannerText: String
    ) {
        itemBinding.tvReportedTitle.text = listing.title
        itemBinding.tvReportedPrice.text = if (listing.isFree || listing.price == 0L) {
            "Miễn phí 0đ"
        } else {
            SecurityUtils.formatVnd(listing.price)
        }
        val verifiedTag = if (seller?.verificationStatus == "VERIFIED") "✓ Đã xác minh SV" else "Chưa xác minh"
        itemBinding.tvReportedSeller.text =
            "Người đăng: ${seller?.fullName ?: "Sinh viên"} ($verifiedTag) · ${listing.hubName}"
        itemBinding.tvReportedDescription.text = listing.description

        itemBinding.layoutAiAssessmentBox.setBackgroundResource(
            if (isWarning) R.drawable.bg_ai_warning_box else R.drawable.bg_ai_safe_box
        )
        itemBinding.ivAiAssessmentIcon.setImageResource(
            if (isWarning) R.drawable.ic_warning_amber else R.drawable.ic_shield_check_green
        )
        itemBinding.tvAiAssessmentText.setTextColor(
            Color.parseColor(if (isWarning) "#B45309" else "#047857")
        )
        itemBinding.tvAiAssessmentText.text = aiBannerText

        DrawableResolver.bindImage(
            itemBinding.ivReportedThumb,
            listing.primaryImageResName,
            listing.primaryImageUri,
            R.drawable.ic_eco
        )
    }

    private fun openListingPreview(listing: ListingEntity) {
        startActivity(Intent(this, AdminModerationDetailActivity::class.java).apply {
            putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, listing.id)
        })
    }

    private fun promptModerationNoteDialog(
        title: String,
        presets: Array<String>,
        onConfirm: (String) -> Unit
    ) {
        var selectedIdx = 0
        val input = EditText(this).apply {
            hint = "Nhập ghi chú riêng cho sinh viên (tùy chọn)..."
            setPadding(40, 24, 40, 24)
        }
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 8, 20, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setSingleChoiceItems(presets, 0) { _, which -> selectedIdx = which }
            .setView(wrapper)
            .setPositiveButton("Xác nhận") { _, _ ->
                val custom = input.text.toString().trim()
                onConfirm(custom.ifBlank { presets[selectedIdx] })
            }
            .setNegativeButton("Hủy", null)
            .show()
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

    private fun addEmptyState(message: String) {
        val emptyTv = TextView(this).apply {
            text = message
            setTextColor(getColor(R.color.text_secondary))
            textSize = 14f
            setPadding(24, 48, 24, 48)
            gravity = android.view.Gravity.CENTER
        }
        binding.containerReportedListings.addView(emptyTv)
    }

    private fun setupHeaderAndTabs() {
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentModeration)

        binding.btnBackModeration.setOnClickListener {
            if (isTaskRoot) AdminNavHelper.confirmAndSwitchToStudent(this) else finish()
        }

        binding.tabAdminCombo.setOnClickListener {
            startActivity(Intent(this, AdminComboAndDemandsModerationActivity::class.java).apply {
                putExtra(AdminNavHelper.EXTRA_SECTION, "COMBO")
            })
            finish()
        }
        binding.tabAdminDemand.setOnClickListener {
            startActivity(Intent(this, AdminComboAndDemandsModerationActivity::class.java).apply {
                putExtra(AdminNavHelper.EXTRA_SECTION, "DEMAND")
            })
            finish()
        }

        binding.chipTabPendingNew.setOnClickListener {
            currentTab = "PENDING"
            AdminNavHelper.highlightActiveTab(binding.root, AdminNavHelper.TAB_MODERATION)
            loadModerationData()
        }
        binding.chipTabAiFlagged.setOnClickListener {
            currentTab = "AI_FLAGGED"
            AdminNavHelper.highlightActiveTab(binding.root, AdminNavHelper.TAB_MODERATION)
            loadModerationData()
        }
        binding.chipTabReported.setOnClickListener {
            currentTab = "OPEN"
            AdminNavHelper.highlightActiveTab(binding.root, AdminNavHelper.TAB_REPORT)
            loadModerationData()
        }
        binding.chipTabRemoved.setOnClickListener {
            currentTab = "REMOVED"
            AdminNavHelper.highlightActiveTab(binding.root, AdminNavHelper.TAB_MODERATION)
            loadModerationData()
        }

        binding.etSearchAdminListings.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString()?.trim().orEmpty()
                loadModerationData()
            }
        })
    }
}

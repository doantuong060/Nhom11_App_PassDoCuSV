package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminComboModerationDisplay
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminDemandModerationDisplay
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemAdminComboModerationBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemAdminDemandModerationBinding
import java.text.NumberFormat
import java.util.Locale

class AdminComboAndDemandsModerationActivity : AppCompatActivity() {

    private lateinit var btnAdminNotif: FrameLayout

    private lateinit var tabAdminPost: LinearLayout
    private lateinit var tabAdminCombo: LinearLayout
    private lateinit var tabAdminDemand: LinearLayout
    private lateinit var tvAdminPostCountBadge: TextView
    private lateinit var tvAdminComboCountBadge: TextView
    private lateinit var tvAdminDemandCountBadge: TextView

    private lateinit var chipAdminPending: LinearLayout
    private lateinit var chipAdminAiFlagged: LinearLayout
    private lateinit var chipAdminProcessed: LinearLayout

    private lateinit var tvAdminPendingCount: TextView

    private lateinit var containerDynamicAdminCombos: LinearLayout
    private lateinit var sectionDemandModerationHeader: View
    private lateinit var tvAdminDemandAiCount: TextView
    private lateinit var tvAdminDemandSubNote: View
    private lateinit var containerDynamicAdminDemands: LinearLayout
    private lateinit var layoutAdminEmptyState: LinearLayout

    private lateinit var cardComboReview1: LinearLayout
    private lateinit var cardComboReview2: LinearLayout
    private lateinit var cardDemandViolation: LinearLayout

    private lateinit var btnRefreshAdminList: MaterialButton

    // Bottom Nav handled by AdminNavHelper

    private var currentFilterMode: String = "PENDING" // PENDING | AI_FLAGGED | PROCESSED
    private var showCombosSection: Boolean = true
    private var loadSeq: Int = 0
    private val currencyFormat = NumberFormat.getInstance(Locale("vi", "VN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_combo_and_demands_moderation)

        initViews()
        applyInitialSection(intent)
        setupListeners()
        loadModerationQueue()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyInitialSection(intent)
        loadModerationQueue()
    }

    private fun applyInitialSection(intent: Intent?) {
        val section = intent?.getStringExtra(AdminNavHelper.EXTRA_SECTION)
        showCombosSection = section != "DEMAND"
        updateSegmentedTabs(comboSelected = showCombosSection)
    }

    override fun onResume() {
        super.onResume()
        loadModerationQueue()
    }

    private fun initViews() {
        btnAdminNotif = findViewById(R.id.btnAdminNotif)

        tabAdminPost = findViewById(R.id.tabAdminPost)
        tabAdminCombo = findViewById(R.id.tabAdminCombo)
        tabAdminDemand = findViewById(R.id.tabAdminDemand)
        tvAdminPostCountBadge = findViewById(R.id.tvAdminPostCountBadge)
        tvAdminComboCountBadge = findViewById(R.id.tvAdminComboCountBadge)
        tvAdminDemandCountBadge = findViewById(R.id.tvAdminDemandCountBadge)

        chipAdminPending = findViewById(R.id.chipAdminPending)
        chipAdminAiFlagged = findViewById(R.id.chipAdminAiFlagged)
        chipAdminProcessed = findViewById(R.id.chipAdminProcessed)

        tvAdminPendingCount = findViewById(R.id.tvAdminPendingCount)

        containerDynamicAdminCombos = findViewById(R.id.containerDynamicAdminCombos)
        sectionDemandModerationHeader = findViewById(R.id.sectionDemandModerationHeader)
        tvAdminDemandAiCount = findViewById(R.id.tvAdminDemandAiCount)
        tvAdminDemandSubNote = findViewById(R.id.tvAdminDemandSubNote)
        containerDynamicAdminDemands = findViewById(R.id.containerDynamicAdminDemands)
        layoutAdminEmptyState = findViewById(R.id.layoutAdminEmptyState)

        cardComboReview1 = findViewById(R.id.cardComboReview1)
        cardComboReview2 = findViewById(R.id.cardComboReview2)
        cardDemandViolation = findViewById(R.id.cardDemandViolation)
        cardComboReview1.visibility = View.GONE
        cardComboReview2.visibility = View.GONE
        cardDemandViolation.visibility = View.GONE

        btnRefreshAdminList = findViewById(R.id.btnRefreshAdminList)
    }

    private fun setupListeners() {
        AdminNavHelper.bindSwitchToStudentButton(this, findViewById(R.id.btnSwitchToStudentComboAdmin))
        findViewById<View>(R.id.btnBackAdmin)?.setOnClickListener {
            if (isTaskRoot) AdminNavHelper.confirmAndSwitchToStudent(this) else finish()
        }

        btnAdminNotif.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }

        // Segmented Tabs
        tabAdminPost.setOnClickListener {
            startActivity(Intent(this, AdminListingModerationActivity::class.java))
            finish()
        }

        tabAdminCombo.setOnClickListener {
            showCombosSection = true
            updateSegmentedTabs(comboSelected = true)
            loadModerationQueue()
        }

        tabAdminDemand.setOnClickListener {
            showCombosSection = false
            updateSegmentedTabs(comboSelected = false)
            loadModerationQueue()
        }

        // Filter chips
        chipAdminPending.setOnClickListener {
            currentFilterMode = "PENDING"
            selectAdminChip(chipAdminPending)
            loadModerationQueue()
        }

        chipAdminAiFlagged.setOnClickListener {
            currentFilterMode = "AI_FLAGGED"
            selectAdminChip(chipAdminAiFlagged)
            loadModerationQueue()
        }

        chipAdminProcessed.setOnClickListener {
            currentFilterMode = "PROCESSED"
            selectAdminChip(chipAdminProcessed)
            loadModerationQueue()
        }

        // Refresh List
        btnRefreshAdminList.setOnClickListener {
            loadModerationQueue()
            Toast.makeText(this, "✓ Đã làm mới danh sách hàng chờ kiểm duyệt!", Toast.LENGTH_SHORT).show()
        }

        // Admin Bottom Navigation (unified across all Admin screens)
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = findViewById(android.R.id.content),
            activeTab = AdminNavHelper.TAB_MODERATION,
            onModerationTabClick = { loadModerationQueue() },
            onRefreshRequested = { loadModerationQueue() }
        )
    }

    private fun updateSegmentedTabs(comboSelected: Boolean) {
        if (comboSelected) {
            tabAdminCombo.setBackgroundResource(R.drawable.bg_segmented_selected)
            tabAdminCombo.elevation = 1f
            tabAdminDemand.background = null
            tabAdminDemand.elevation = 0f
        } else {
            tabAdminDemand.setBackgroundResource(R.drawable.bg_segmented_selected)
            tabAdminDemand.elevation = 1f
            tabAdminCombo.background = null
            tabAdminCombo.elevation = 0f
        }
    }

    private fun loadModerationQueue() {
        val seq = ++loadSeq
        val filter = currentFilterMode

        launchInActivity(this) {
            val db = UniTradeDatabase.getInstance(this@AdminComboAndDemandsModerationActivity)
            val stats = EngagementRepository.getAdminDashboardStats(this@AdminComboAndDemandsModerationActivity)
            val (queueCombos, queueDemands) = EngagementRepository.getAdminComboAndDemandQueue(
                this@AdminComboAndDemandsModerationActivity
            )

            val combosToRender: List<AdminComboModerationDisplay>
            val demandsToRender: List<AdminDemandModerationDisplay>

            if (filter == "PROCESSED") {
                val processedListings = (
                    db.catalogDao().getListingsByStatus("ACTIVE") +
                        db.catalogDao().getListingsByStatus("REVISION") +
                        db.catalogDao().getListingsByStatus("REMOVED")
                    ).filter { it.listingType == "COMBO" }
                    .sortedByDescending { it.createdAt }

                combosToRender = processedListings.map { listing ->
                    AdminComboModerationDisplay(
                        combo = listing,
                        seller = db.userDao().getUserById(listing.sellerId),
                        items = db.catalogDao().getComboItems(listing.id)
                    )
                }
                val processedDemands = db.engagementDao().getAllDemands()
                    .filter { it.status in listOf("ACTIVE", "HIDDEN", "CLOSED", "BOUGHT") }
                demandsToRender = processedDemands.map { dem ->
                    AdminDemandModerationDisplay(
                        demand = dem,
                        buyer = db.userDao().getUserById(dem.buyerId)
                    )
                }
            } else if (filter == "AI_FLAGGED") {
                combosToRender = queueCombos.filter { it.combo.aiFlagged }
                demandsToRender = queueDemands.filter { it.demand.aiFlagged || it.demand.status == "FLAGGED" }
            } else {
                combosToRender = queueCombos
                demandsToRender = queueDemands
            }

            if (seq != loadSeq || isFinishing || isDestroyed) return@launchInActivity

            val visibleCombos = if (showCombosSection) combosToRender else emptyList()
            tvAdminPostCountBadge.text = (stats.pendingSingleListings + stats.openReports).toString()
            tvAdminComboCountBadge.text = queueCombos.size.toString()
            tvAdminDemandCountBadge.text = queueDemands.size.toString()
            tvAdminDemandAiCount.text = "Cần duyệt ${demandsToRender.size}"
            tvAdminPendingCount.text = when (filter) {
                "AI_FLAGGED" -> "${visibleCombos.size + demandsToRender.size} mục nghi ngờ AI gắn cờ"
                "PROCESSED" -> "${visibleCombos.size} combo · ${demandsToRender.size} nhu cầu đã xử lý"
                else -> "${queueCombos.size} combo chờ duyệt • ${queueDemands.size} nhu cầu"
            }

            renderComboCards(visibleCombos, isProcessedMode = (filter == "PROCESSED"))
            renderDemandCards(demandsToRender)

            val showDemandsHeader = demandsToRender.isNotEmpty() || !showCombosSection
            sectionDemandModerationHeader.visibility = if (showDemandsHeader) View.VISIBLE else View.GONE
            tvAdminDemandSubNote.visibility = if (showDemandsHeader) View.VISIBLE else View.GONE
            layoutAdminEmptyState.visibility =
                if (visibleCombos.isEmpty() && demandsToRender.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun renderComboCards(
        combos: List<AdminComboModerationDisplay>,
        isProcessedMode: Boolean
    ) {
        containerDynamicAdminCombos.removeAllViews()
        containerDynamicAdminCombos.visibility = if (combos.isEmpty()) View.GONE else View.VISIBLE

        for (entry in combos) {
            val combo = entry.combo
            val seller = entry.seller
            val items = entry.items
            val itemBinding = ItemAdminComboModerationBinding.inflate(
                LayoutInflater.from(this),
                containerDynamicAdminCombos,
                false
            )

            val sellerName = seller?.fullName ?: "Sinh viên UniTrade"
            itemBinding.tvAdminComboAvatarInitial.text =
                sellerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
            itemBinding.tvAdminComboSellerName.text = sellerName
            itemBinding.tvAdminComboSellerInfo.text = listOfNotNull(
                seller?.university?.takeIf { it.isNotBlank() },
                combo.hubName.takeIf { it.isNotBlank() }
            ).joinToString(" • ").ifBlank { "Sinh viên đã xác minh" }

            when {
                combo.aiFlagged -> {
                    itemBinding.tvAdminComboAiBadge.text = "AI gắn cờ"
                    itemBinding.tvAdminComboAiBadge.setTextColor(0xFFDC2626.toInt())
                    itemBinding.tvAdminComboAiNote.visibility = View.VISIBLE
                    itemBinding.tvAdminComboAiNote.text = combo.aiFlagReason?.takeIf { it.isNotBlank() }
                        ?: combo.revisionNote?.takeIf { it.isNotBlank() }
                        ?: "⚠ AI gắn cờ: Vui lòng rà soát danh sách món trong combo tuân thủ nội quy KTX."
                }
                combo.status == "PENDING" -> {
                    itemBinding.tvAdminComboAiBadge.text = "Chờ duyệt"
                    itemBinding.tvAdminComboAiBadge.setTextColor(0xFF065F46.toInt())
                    itemBinding.tvAdminComboAiNote.visibility = View.GONE
                }
                combo.status == "ACTIVE" -> {
                    itemBinding.tvAdminComboAiBadge.text = "Đã duyệt"
                    itemBinding.tvAdminComboAiBadge.setTextColor(0xFF065F46.toInt())
                    itemBinding.tvAdminComboAiNote.visibility = View.GONE
                }
                combo.status == "REVISION" -> {
                    itemBinding.tvAdminComboAiBadge.text = "Yêu cầu sửa"
                    itemBinding.tvAdminComboAiBadge.setTextColor(0xFFB45309.toInt())
                    itemBinding.tvAdminComboAiNote.visibility = View.VISIBLE
                    itemBinding.tvAdminComboAiNote.text = combo.revisionNote ?: "Đang chờ người bán chỉnh sửa."
                }
                else -> {
                    itemBinding.tvAdminComboAiBadge.text = "Đã gỡ"
                    itemBinding.tvAdminComboAiBadge.setTextColor(0xFFDC2626.toInt())
                    itemBinding.tvAdminComboAiNote.visibility = if (combo.revisionNote.isNullOrBlank()) View.GONE else View.VISIBLE
                    itemBinding.tvAdminComboAiNote.text = combo.revisionNote.orEmpty()
                }
            }

            DrawableResolver.bindImage(
                itemBinding.ivAdminComboThumb,
                combo.primaryImageResName,
                combo.primaryImageUri,
                R.drawable.img_combo_preview_hero
            )

            itemBinding.tvAdminComboTitle.text = combo.title
            itemBinding.tvAdminComboPrice.text = if (combo.isFree || combo.price <= 0L) {
                "0đ (MIỄN PHÍ)"
            } else {
                "${currencyFormat.format(combo.price)}đ"
            }
            val origPrice = combo.originalPrice
            if (origPrice != null && origPrice > combo.price) {
                itemBinding.tvAdminComboOldPrice.visibility = View.VISIBLE
                itemBinding.tvAdminComboOldPrice.text = "${currencyFormat.format(origPrice)}đ"
                itemBinding.tvAdminComboOldPrice.paintFlags =
                    itemBinding.tvAdminComboOldPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                itemBinding.tvAdminComboOldPrice.visibility = View.GONE
            }

            val discountPct = combo.discountPercent ?: 0
            if (discountPct > 0) {
                itemBinding.tvAdminComboSaveBadge.visibility = View.VISIBLE
                itemBinding.tvAdminComboSaveBadge.text = "Tiết kiệm $discountPct%"
            } else {
                itemBinding.tvAdminComboSaveBadge.visibility = View.GONE
            }

            itemBinding.tvAdminComboItemsPreview.text = if (items.isEmpty()) {
                "• Gói combo sinh viên (${combo.condition})"
            } else {
                items.take(3).joinToString("\n") { cItem ->
                    "• ${cItem.itemTitle} (${cItem.itemCondition})"
                }
            }

            val openComboDetail = {
                startActivity(Intent(this, AdminModerationDetailActivity::class.java).apply {
                    putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, combo.id)
                })
            }
            itemBinding.ivAdminComboThumb.setOnClickListener { openComboDetail() }
            itemBinding.tvAdminComboTitle.setOnClickListener { openComboDetail() }

            itemBinding.btnAdminInspectComboItems.setOnClickListener {
                val comboPriceText = if (combo.isFree || combo.price <= 0L) {
                    "0đ (MIỄN PHÍ)"
                } else {
                    "${currencyFormat.format(combo.price)}đ"
                }
                val dialogItems = if (items.isEmpty()) {
                    arrayOf("${combo.title} - $comboPriceText")
                } else {
                    items.mapIndexed { idx, cItem ->
                        val estText = if (cItem.estimatedPrice > 0L) {
                            " • ~${currencyFormat.format(cItem.estimatedPrice)}đ"
                        } else ""
                        "Món ${idx + 1}: ${cItem.itemTitle} (${cItem.itemCondition})$estText"
                    }.toTypedArray()
                }
                AlertDialog.Builder(this)
                    .setTitle("Kiểm tra ${items.size.coerceAtLeast(1)} món trong Combo")
                    .setItems(dialogItems, null)
                    .setPositiveButton("Đóng", null)
                    .show()
            }

            if (isProcessedMode && combo.status == "ACTIVE") {
                itemBinding.btnAdminComboEdit.visibility = View.GONE
                itemBinding.btnAdminComboApprove.visibility = View.GONE
            } else {
                itemBinding.btnAdminComboEdit.visibility = View.VISIBLE
                itemBinding.btnAdminComboApprove.visibility = View.VISIBLE
                itemBinding.btnAdminComboApprove.text = if (combo.status == "PENDING" || combo.aiFlagged) "Duyệt combo" else "Duyệt lại"
            }

            itemBinding.btnAdminComboEdit.setOnClickListener {
                val defaultNote = combo.aiFlagReason?.takeIf { it.isNotBlank() }
                    ?: "Cần bổ sung ảnh chụp rõ từng món hoặc loại bỏ vật phẩm chưa phù hợp quy chế KTX."
                showReasonDialog("Yêu cầu sửa combo: $sellerName", defaultNote) { reason ->
                    launchInActivity(this) {
                        EngagementRepository.moderateCombo(
                            this@AdminComboAndDemandsModerationActivity,
                            combo,
                            "REVISION",
                            reason
                        )
                        Toast.makeText(
                            this@AdminComboAndDemandsModerationActivity,
                            "Đã gửi yêu cầu chỉnh sửa cho $sellerName!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadModerationQueue()
                    }
                }
            }

            itemBinding.btnAdminComboApprove.setOnClickListener {
                val doApprove: () -> Unit = {
                    launchInActivity(this) {
                        EngagementRepository.moderateCombo(
                            this@AdminComboAndDemandsModerationActivity,
                            combo,
                            "APPROVE"
                        )
                        Toast.makeText(
                            this@AdminComboAndDemandsModerationActivity,
                            "✓ Đã phê duyệt combo '${combo.title}'!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadModerationQueue()
                    }
                }
                if (combo.aiFlagged) {
                    AlertDialog.Builder(this)
                        .setTitle("Cảnh báo AI")
                        .setMessage("Combo này đang có cờ kiểm tra từ AI. Bạn có chắc chắn muốn bỏ qua cảnh báo và phê duyệt?")
                        .setPositiveButton("Vẫn phê duyệt") { _, _ -> doApprove() }
                        .setNegativeButton("Hủy", null)
                        .show()
                } else {
                    doApprove()
                }
            }

            itemBinding.btnAdminComboDelete.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Từ chối & Gỡ combo")
                    .setMessage("Bạn có chắc muốn gỡ bỏ combo '${combo.title}' của $sellerName?")
                    .setPositiveButton("Gỡ bài") { _, _ ->
                        launchInActivity(this) {
                            EngagementRepository.moderateCombo(
                                this@AdminComboAndDemandsModerationActivity,
                                combo,
                                "REMOVE",
                                "Combo bị quản trị viên gỡ do không đạt quy chuẩn đăng bán."
                            )
                            Toast.makeText(
                                this@AdminComboAndDemandsModerationActivity,
                                "Đã gỡ bỏ bài đăng combo!",
                                Toast.LENGTH_SHORT
                            ).show()
                            loadModerationQueue()
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            containerDynamicAdminCombos.addView(itemBinding.root)
        }
    }

    private fun renderDemandCards(demands: List<AdminDemandModerationDisplay>) {
        containerDynamicAdminDemands.removeAllViews()
        containerDynamicAdminDemands.visibility = if (demands.isEmpty()) View.GONE else View.VISIBLE

        for (entry in demands) {
            val demand = entry.demand
            val buyer = entry.buyer
            val itemBinding = ItemAdminDemandModerationBinding.inflate(
                LayoutInflater.from(this),
                containerDynamicAdminDemands,
                false
            )

            val buyerName = buyer?.fullName ?: "Sinh viên UniTrade"
            itemBinding.tvAdminDemandAvatarInitial.text =
                buyerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
            itemBinding.tvAdminDemandBuyerName.text = buyerName
            itemBinding.tvAdminDemandBuyerInfo.text = listOfNotNull(
                buyer?.university?.takeIf { it.isNotBlank() },
                buyer?.studentId?.takeIf { it.isNotBlank() }?.let { "MSSV: $it" }
            ).joinToString(" • ").ifBlank { "Sinh viên Campus" }

            itemBinding.tvAdminDemandStatusBadge.text = when {
                demand.aiFlagged || demand.status == "FLAGGED" -> "AI gắn cờ"
                demand.status == "PENDING" -> "Chờ duyệt"
                demand.status == "ACTIVE" -> "Đang mở"
                demand.status == "HIDDEN" -> "Đã ẩn"
                else -> demand.status
            }
            itemBinding.tvAdminDemandTitle.text = demand.itemName
            val budgetDisplay = if (demand.maxPrice > 0L) "Tối đa ${currencyFormat.format(demand.maxPrice)}đ" else "Thương lượng"
            itemBinding.tvAdminDemandMeta.text =
                "Ngân sách: $budgetDisplay • ${if (demand.visibility == "PUBLIC") "Công khai" else "Riêng tư"} • ${demand.categoryName}"
            itemBinding.tvAdminDemandFlagNote.text = when {
                !demand.aiFlagReason.isNullOrBlank() -> "⚠ AI gắn cờ: ${demand.aiFlagReason}"
                demand.status == "PENDING" -> "✓ Nhu cầu mới gửi từ sinh viên: ${demand.notes.ifBlank { demand.itemName }}. Chờ BQT duyệt mở quét."
                demand.status == "ACTIVE" -> "✓ Đã duyệt: Đang tự động quét bài đăng phù hợp cho sinh viên."
                else -> "⚠ Ghi chú kiểm duyệt: Nghi ngờ nội dung cần xác minh quy chế (${demand.notes.ifBlank { demand.itemName }})."
            }

            itemBinding.btnAdminKeepDemand.setOnClickListener {
                launchInActivity(this) {
                    EngagementRepository.moderateDemand(
                        this@AdminComboAndDemandsModerationActivity,
                        demand,
                        "KEEP"
                    )
                    Toast.makeText(
                        this@AdminComboAndDemandsModerationActivity,
                        "Đã giữ lại nhu cầu và bỏ cờ cảnh báo.",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadModerationQueue()
                }
            }

            itemBinding.btnAdminHideDemand.setOnClickListener {
                launchInActivity(this) {
                    EngagementRepository.moderateDemand(
                        this@AdminComboAndDemandsModerationActivity,
                        demand,
                        "HIDE"
                    )
                    Toast.makeText(
                        this@AdminComboAndDemandsModerationActivity,
                        "Đã ẩn nhu cầu tìm mua khỏi bản tin công khai.",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadModerationQueue()
                }
            }

            itemBinding.btnAdminWarnDemand.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Gửi cảnh cáo sinh viên")
                    .setMessage("Gửi cảnh cáo vi phạm quy chế đến $buyerName và ẩn nhu cầu này?")
                    .setPositiveButton("Xác nhận cảnh cáo") { _, _ ->
                        launchInActivity(this) {
                            EngagementRepository.moderateDemand(
                                this@AdminComboAndDemandsModerationActivity,
                                demand,
                                "WARN"
                            )
                            Toast.makeText(
                                this@AdminComboAndDemandsModerationActivity,
                                "Đã gửi cảnh cáo vi phạm tới $buyerName!",
                                Toast.LENGTH_LONG
                            ).show()
                            loadModerationQueue()
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            containerDynamicAdminDemands.addView(itemBinding.root)
        }
    }

    private fun showReasonDialog(title: String, defaultReason: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(defaultReason)
            setSelection(defaultReason.length)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Nhập nội dung nhắc nhở sinh viên:")
            .setView(input)
            .setPositiveButton("Gửi yêu cầu") { _, _ ->
                onConfirm(input.text.toString().trim().ifBlank { defaultReason })
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun selectAdminChip(selected: LinearLayout) {
        val chips = listOf(chipAdminPending, chipAdminAiFlagged, chipAdminProcessed)
        chips.forEach { chip ->
            if (chip == selected) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected_combo)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView) {
                        v.setTextColor(getColor(R.color.white))
                    }
                }
            } else {
                chip.setBackgroundResource(R.drawable.bg_segmented_selected)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView) {
                        v.setTextColor(0xFF334155.toInt())
                    }
                }
            }
        }
    }
}

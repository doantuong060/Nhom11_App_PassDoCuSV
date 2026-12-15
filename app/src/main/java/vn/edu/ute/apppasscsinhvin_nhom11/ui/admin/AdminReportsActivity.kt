package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminReportFeedDisplay
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminReportsHubData
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminSupportTicketDisplay
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminReportsBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Unified Admin Reports & Appeals Hub synced live with Room UniTradeDatabase:
 * handles listing violation reports (OPEN / REMOVED / IGNORED) and student support tickets/appeals.
 */
class AdminReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminReportsBinding
    private var currentTab = "OPEN" // OPEN | TICKETS | RESOLVED | ALL
    private var searchQuery = ""
    private var loadSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminReports) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, 0)
            insets
        }

        currentTab = intent.getStringExtra(AdminNavHelper.EXTRA_INITIAL_TAB)
            ?.takeIf { it in setOf("OPEN", "TICKETS", "RESOLVED", "ALL") } ?: "OPEN"

        setupListeners()
        syncChipSelection()
        loadReportsFeed()
    }

    override fun onResume() {
        super.onResume()
        loadReportsFeed()
    }

    private fun setupListeners() {
        binding.btnBackAdminReports.setOnClickListener { finish() }
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentReports)
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = binding.root,
            activeTab = AdminNavHelper.TAB_REPORT,
            onReportTabClick = { loadReportsFeed() },
            onRefreshRequested = { loadReportsFeed() }
        )

        binding.cardKpiReportsOpen.setOnClickListener {
            currentTab = "OPEN"
            syncChipSelection()
            loadReportsFeed()
        }
        binding.cardKpiTicketsOpen.setOnClickListener {
            currentTab = "TICKETS"
            syncChipSelection()
            loadReportsFeed()
        }
        binding.cardKpiResolvedTotal.setOnClickListener {
            currentTab = "RESOLVED"
            syncChipSelection()
            loadReportsFeed()
        }

        binding.chipGroupReportTabs.setOnCheckedStateChangeListener { _, checkedIds ->
            val id = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val next = when (id) {
                R.id.chipReportOpen -> "OPEN"
                R.id.chipReportTickets -> "TICKETS"
                R.id.chipReportResolved -> "RESOLVED"
                R.id.chipReportAll -> "ALL"
                else -> "OPEN"
            }
            if (next != currentTab) {
                currentTab = next
                loadReportsFeed()
            }
        }

        binding.etSearchAdminReports.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                loadReportsFeed()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun syncChipSelection() {
        val targetChipId = when (currentTab) {
            "TICKETS" -> R.id.chipReportTickets
            "RESOLVED" -> R.id.chipReportResolved
            "ALL" -> R.id.chipReportAll
            else -> R.id.chipReportOpen
        }
        if (binding.chipGroupReportTabs.checkedChipId != targetChipId) {
            binding.chipGroupReportTabs.check(targetChipId)
        }
    }

    private fun loadReportsFeed() {
        val seq = ++loadSeq
        lifecycleScope.launch {
            val data = EngagementRepository.getAdminReportsHubData(
                context = this@AdminReportsActivity,
                tab = currentTab,
                query = searchQuery
            )
            if (seq != loadSeq) return@launch
            bindHeaderStats(data)
            renderFeed(data)
        }
    }

    private fun bindHeaderStats(data: AdminReportsHubData) {
        binding.tvKpiReportsOpen.text = data.openReportsCount.toString()
        binding.tvKpiTicketsOpen.text = data.openTicketsCount.toString()
        binding.tvKpiResolvedTotal.text = data.resolvedCount.toString()

        binding.chipReportOpen.text = "Tố cáo mở (${data.openReportsCount})"
        binding.chipReportTickets.text = "Khiếu nại & Lỗi (${data.openTicketsCount})"
        binding.chipReportResolved.text = "Đã xử lý (${data.resolvedCount})"
    }

    private fun renderFeed(data: AdminReportsHubData) {
        val container = binding.containerReportsFeed
        container.removeAllViews()

        if (data.reports.isEmpty() && data.tickets.isEmpty()) {
            container.addView(buildEmptyStateView())
            return
        }

        if (data.tickets.isNotEmpty() && currentTab == "TICKETS") {
            addSectionLabel(container, "KHIẾU NẠI & YÊU CẦU HỖ TRỢ (${data.tickets.size})")
            data.tickets.forEach { container.addView(buildTicketCard(it)) }
            return
        }

        if (data.reports.isNotEmpty()) {
            addSectionLabel(container, "TỐ CÁO VI PHẠM BÀI ĐĂNG (${data.reports.size})")
            data.reports.forEach { container.addView(buildReportCard(it)) }
        }

        if (data.tickets.isNotEmpty()) {
            addSectionLabel(container, "KHIẾU NẠI & BÁO LỖI SINH VIÊN (${data.tickets.size})")
            data.tickets.forEach { container.addView(buildTicketCard(it)) }
        }
    }

    private fun addSectionLabel(parent: LinearLayout, text: String) {
        val tv = TextView(this).apply {
            this.text = text
            setTextColor(getColor(R.color.text_tertiary))
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(2), dp(4), 0, dp(8))
        }
        parent.addView(tv)
    }

    private fun buildEmptyStateView(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_empty_state_box)
            setPadding(dp(20), dp(36), dp(20), dp(36))

            addView(ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
                setImageResource(R.drawable.ic_check_circle_green)
            })
            addView(TextView(context).apply {
                text = when (currentTab) {
                    "TICKETS" -> "Không có khiếu nại hoặc báo lỗi nào"
                    "RESOLVED" -> "Chưa có hồ sơ vi phạm nào đã xử lý"
                    else -> "Hàng đợi tố cáo đang sạch!"
                }
                setTextColor(getColor(R.color.text_primary))
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(12), 0, dp(4))
            })
            addView(TextView(context).apply {
                text = "Dữ liệu được đồng bộ trực tiếp từ báo cáo và khiếu nại bên giao diện Sinh viên."
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                textSize = 12.5f
            })
        }
    }

    private fun buildReportCard(item: AdminReportFeedDisplay): MaterialCardView {
        val report = item.report
        val listing = item.listing
        val timeFmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            setCardBackgroundColor(getColor(R.color.surface))
            radius = dp(14).toFloat()
            strokeWidth = dp(1)
            strokeColor = getColor(R.color.outline)
            cardElevation = 0f
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        // Top badge + timestamp
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val (badgeLabel, badgeTextColor, badgeBgRes) = when (report.status) {
            "OPEN" -> Triple("CHỜ XỬ LÝ • ${report.reportCount} báo cáo", getColor(R.color.error), R.drawable.bg_badge_red_warning_box)
            "REMOVED" -> Triple("ĐÃ GỠ VI PHẠM", getColor(R.color.warning), R.drawable.bg_badge_amber_soft)
            else -> Triple("ĐÃ BỎ QUA", getColor(R.color.primary), R.drawable.bg_ai_safe_box)
        }
        topRow.addView(TextView(this).apply {
            text = badgeLabel
            setTextColor(badgeTextColor)
            textSize = 10.5f
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(badgeBgRes)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        })
        topRow.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            gravity = Gravity.END
            text = timeFmt.format(Date(report.createdAt))
            setTextColor(getColor(R.color.text_tertiary))
            textSize = 11f
        })
        root.addView(topRow)

        // Listing preview row
        val bodyRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(10))
        }

        val thumbCard = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(58)).apply { marginEnd = dp(12) }
            radius = dp(10).toFloat()
            cardElevation = 0f
            setCardBackgroundColor(getColor(R.color.surface_variant))
        }
        val ivThumb = ImageView(this).apply {
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        if (listing != null) {
            DrawableResolver.bindImage(
                ivThumb,
                listing.primaryImageResName,
                listing.primaryImageUri,
                R.drawable.img_product_giai_tich
            )
        } else {
            ivThumb.setImageResource(R.drawable.ic_report_problem)
            ivThumb.setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        thumbCard.addView(ivThumb)
        bodyRow.addView(thumbCard)

        val infoCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }
        infoCol.addView(TextView(this).apply {
            text = listing?.title ?: report.targetTitle
            setTextColor(getColor(R.color.text_primary))
            textSize = 14.5f
            setTypeface(null, Typeface.BOLD)
            maxLines = 2
        })
        infoCol.addView(TextView(this).apply {
            val priceStr = listing?.let { SecurityUtils.formatVndCompact(it.price) } ?: report.priceDisplay
            val statusStr = listing?.status ?: "ĐÃ XÓA"
            text = "$priceStr • Trạng thái tin: $statusStr"
            setTextColor(getColor(R.color.primary))
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(2), 0, dp(2))
        })
        val sellerText = item.seller?.let { "${it.fullName} (${it.studentId})" } ?: report.sellerDisplay.ifBlank { "Sinh viên" }
        val reporterText = item.reporter?.fullName ?: report.reporterId
        infoCol.addView(TextView(this).apply {
            text = "Người đăng: $sellerText • Tố cáo bởi: $reporterText"
            setTextColor(getColor(R.color.text_secondary))
            textSize = 11.5f
        })
        bodyRow.addView(infoCol)
        root.addView(bodyRow)

        // Reason box
        root.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            text = "Lý do tố cáo: ${report.reason}"
            setTextColor(if (report.status == "OPEN") getColor(R.color.error) else getColor(R.color.text_secondary))
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(if (report.status == "OPEN") R.drawable.bg_notice_box_red else R.drawable.bg_bento_item)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        })

        // Actions row
        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        if (listing != null) {
            btnRow.addView(buildActionButton("Chi tiết", outlined = true, weight = 1f) {
                startActivity(
                    Intent(this, AdminModerationDetailActivity::class.java)
                        .putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, listing.id)
                )
            })
        }

        if (report.status == "OPEN") {
            btnRow.addView(buildActionButton("Bỏ qua", outlined = true, weight = 1f, marginStartDp = 8) {
                confirmIgnoreReport(report)
            })
            btnRow.addView(buildActionButton(
                label = "Gỡ & Cảnh báo",
                outlined = false,
                fillColor = getColor(R.color.error),
                weight = 1.25f,
                marginStartDp = 8
            ) {
                showRemoveReportedDialog(report)
            })
        } else if (listing != null && (listing.status == "REMOVED" || listing.status == "REVISION")) {
            btnRow.addView(buildActionButton(
                label = "Khôi phục tin",
                outlined = false,
                fillColor = getColor(R.color.primary),
                weight = 1.25f,
                marginStartDp = 8
            ) {
                lifecycleScope.launch {
                    EngagementRepository.moderateSingleListing(
                        this@AdminReportsActivity,
                        listing,
                        "RESTORE",
                        "Ban Quản trị đã xem xét lại và khôi phục tin đăng."
                    )
                    Toast.makeText(this@AdminReportsActivity, "✓ Đã khôi phục tin lên sàn", Toast.LENGTH_SHORT).show()
                    loadReportsFeed()
                }
            })
        }

        if (btnRow.childCount > 0) root.addView(btnRow)
        card.addView(root)
        return card
    }

    private fun buildTicketCard(item: AdminSupportTicketDisplay): MaterialCardView {
        val ticket = item.ticket
        val user = item.user
        val timeFmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
            setCardBackgroundColor(getColor(R.color.surface))
            radius = dp(14).toFloat()
            strokeWidth = dp(1)
            strokeColor = getColor(R.color.outline)
            cardElevation = 0f
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val typeLabel = when (ticket.type) {
            "VERIFICATION_APPEAL" -> "KHÁNG NGHỊ THẺ SV"
            "LISTING_APPEAL" -> "KHIẾU NẠI TIN ĐĂNG"
            else -> "GÓP Ý / BÁO LỖI"
        }
        val typeBg = when (ticket.type) {
            "VERIFICATION_APPEAL" -> R.drawable.bg_badge_blue_soft
            "LISTING_APPEAL" -> R.drawable.bg_badge_amber_soft
            else -> R.drawable.bg_badge_gray_soft
        }
        val typeColor = when (ticket.type) {
            "VERIFICATION_APPEAL" -> getColor(R.color.info)
            "LISTING_APPEAL" -> getColor(R.color.warning)
            else -> getColor(R.color.text_secondary)
        }

        topRow.addView(TextView(this).apply {
            text = typeLabel
            setTextColor(typeColor)
            textSize = 10.5f
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(typeBg)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        })

        topRow.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(6)
            }
            val isOpen = ticket.status == "OPEN"
            text = if (isOpen) "CHỜ PHẢN HỒI" else "ĐÃ XỬ LÝ"
            setTextColor(if (isOpen) getColor(R.color.error) else getColor(R.color.primary))
            textSize = 10.5f
            setTypeface(null, Typeface.BOLD)
            setBackgroundResource(if (isOpen) R.drawable.bg_badge_red_warning_box else R.drawable.bg_ai_safe_box)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        })

        topRow.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            gravity = Gravity.END
            text = timeFmt.format(Date(ticket.createdAt))
            setTextColor(getColor(R.color.text_tertiary))
            textSize = 11f
        })
        root.addView(topRow)

        val userSummary = if (user != null) {
            "${user.fullName} • ${user.studentId} • ${user.faculty}"
        } else {
            "Mã tài khoản: ${ticket.userId}"
        }
        root.addView(TextView(this).apply {
            text = userSummary
            setTextColor(getColor(R.color.text_primary))
            textSize = 13.5f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(10), 0, dp(6))
        })

        root.addView(TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            text = ticket.message
            setTextColor(getColor(R.color.text_secondary))
            textSize = 12.5f
            setBackgroundResource(R.drawable.bg_bento_item)
            setPadding(dp(10), dp(9), dp(10), dp(9))
        })

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        if (ticket.type == "VERIFICATION_APPEAL") {
            btnRow.addView(buildActionButton("Hồ sơ Sinh viên", outlined = true, weight = 1f) {
                startActivity(
                    Intent(this, AdminStudentApprovalActivity::class.java)
                        .putExtra(AdminStudentApprovalActivity.EXTRA_INITIAL_FILTER, "PENDING")
                )
            })
        } else if (!ticket.refId.isNullOrBlank()) {
            btnRow.addView(buildActionButton("Kiểm duyệt tin", outlined = true, weight = 1f) {
                startActivity(
                    Intent(this, AdminModerationDetailActivity::class.java)
                        .putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, ticket.refId)
                )
            })
        }

        if (ticket.status == "OPEN") {
            btnRow.addView(buildActionButton(
                label = "Đánh dấu đã xử lý",
                outlined = false,
                fillColor = getColor(R.color.primary),
                weight = 1.2f,
                marginStartDp = if (btnRow.childCount > 0) 8 else 0
            ) {
                confirmResolveTicket(ticket)
            })
        }

        if (btnRow.childCount > 0) root.addView(btnRow)
        card.addView(root)
        return card
    }

    private fun buildActionButton(
        label: String,
        outlined: Boolean,
        fillColor: Int = Color.TRANSPARENT,
        weight: Float = 1f,
        marginStartDp: Int = 0,
        onClick: () -> Unit
    ): MaterialButton {
        val styleAttr = if (outlined) {
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        } else {
            com.google.android.material.R.attr.materialButtonStyle
        }
        return MaterialButton(this, null, styleAttr).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(40), weight).apply {
                if (marginStartDp > 0) marginStart = dp(marginStartDp)
            }
            text = label
            isAllCaps = false
            textSize = 12f
            cornerRadius = dp(10)
            insetTop = 0
            insetBottom = 0
            if (outlined) {
                setTextColor(getColor(R.color.text_primary))
                strokeColor = ColorStateList.valueOf(getColor(R.color.outline))
                strokeWidth = dp(1)
                backgroundTintList = ColorStateList.valueOf(getColor(R.color.surface))
            } else {
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(fillColor)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun confirmIgnoreReport(report: ReportEntity) {
        AlertDialog.Builder(this)
            .setTitle("Bỏ qua tố cáo")
            .setMessage("Bài đăng \"${report.targetTitle}\" vẫn được giữ hiển thị và tố cáo sẽ chuyển sang Đã xử lý.")
            .setPositiveButton("Xác nhận bỏ qua") { _, _ ->
                lifecycleScope.launch {
                    EngagementRepository.ignoreListingReport(this@AdminReportsActivity, report)
                    Toast.makeText(this@AdminReportsActivity, "✓ Đã bỏ qua tố cáo", Toast.LENGTH_SHORT).show()
                    loadReportsFeed()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showRemoveReportedDialog(report: ReportEntity) {
        val input = EditText(this).apply {
            hint = "Lý do gỡ & cảnh báo gửi đến người đăng..."
            setText("Bài đăng bị phản ánh: ${report.reason}")
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        AlertDialog.Builder(this)
            .setTitle("Gỡ tin & Cảnh báo người đăng")
            .setView(input)
            .setPositiveButton("Gỡ bài & Cảnh báo") { _, _ ->
                val note = input.text?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: report.reason
                lifecycleScope.launch {
                    EngagementRepository.removeReportedListing(this@AdminReportsActivity, report, note)
                    Toast.makeText(this@AdminReportsActivity, "✓ Đã gỡ tin vi phạm & gửi cảnh báo", Toast.LENGTH_SHORT).show()
                    loadReportsFeed()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun confirmResolveTicket(ticket: SupportTicketEntity) {
        AlertDialog.Builder(this)
            .setTitle("Hoàn tất xử lý yêu cầu")
            .setMessage("Xác nhận đánh dấu đã xử lý? Hệ thống sẽ gửi thông báo phản hồi ngay tới Sinh viên.")
            .setPositiveButton("Đánh dấu đã xử lý") { _, _ ->
                lifecycleScope.launch {
                    EngagementRepository.resolveSupportTicket(this@AdminReportsActivity, ticket)
                    Toast.makeText(this@AdminReportsActivity, "✓ Đã xử lý & thông báo cho Sinh viên", Toast.LENGTH_SHORT).show()
                    loadReportsFeed()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

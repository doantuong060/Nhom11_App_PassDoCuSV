package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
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
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminChartPoint
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminDashboardOverview
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminDashboardBinding
import java.util.Calendar
import java.util.Locale

/**
 * UniTrade Admin Dashboard ("Tổng quan Quản trị") aligned with Figma node #246:1243.
 * Every KPI card, activity bar chart, student ID verification row, Eco-Campus metric,
 * and risk/moderation alert reads live from Room UniTradeDatabase.
 */
class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private var currentOverview: AdminDashboardOverview? = null
    private var showWeeklyChart: Boolean = true
    private var loadSeq: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, 0)
            insets
        }

        setupInteractions()
        setupBottomNav()
        loadDashboard()
    }

    override fun onResume() {
        super.onResume()
        loadDashboard()
    }

    private fun setupBottomNav() {
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = binding.root,
            activeTab = AdminNavHelper.TAB_DASHBOARD,
            onRefreshRequested = { loadDashboard() }
        )
    }

    private fun setupInteractions() {
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentDashboard)

        binding.btnDashboardNotif.setOnClickListener {
            val overview = currentOverview
            if ((overview?.stats?.openReports ?: 0) > 0) {
                startActivity(Intent(this, AdminReportsActivity::class.java).apply {
                    putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "OPEN")
                })
            } else {
                startActivity(Intent(this, AdminListingModerationActivity::class.java).apply {
                    putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "PENDING")
                })
            }
        }

        binding.cardKpiStudents.setOnClickListener {
            startActivity(Intent(this, AdminStudentApprovalActivity::class.java).apply {
                putExtra(AdminStudentApprovalActivity.EXTRA_INITIAL_FILTER, "ALL")
            })
        }

        binding.cardKpiActiveListings.setOnClickListener {
            startActivity(Intent(this, AdminListingModerationActivity::class.java).apply {
                putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "PENDING")
            })
        }

        binding.cardKpiPending.setOnClickListener {
            val stats = currentOverview?.stats
            if (stats != null && stats.pendingSingleListings == 0 && (stats.pendingCombos > 0 || stats.pendingDemands > 0)) {
                startActivity(Intent(this, AdminComboAndDemandsModerationActivity::class.java).apply {
                    putExtra(
                        AdminNavHelper.EXTRA_SECTION,
                        if (stats.pendingCombos > 0) "COMBO" else "DEMAND"
                    )
                })
            } else {
                startActivity(Intent(this, AdminListingModerationActivity::class.java).apply {
                    putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "PENDING")
                })
            }
        }

        binding.cardKpiReports.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java).apply {
                putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "OPEN")
            })
        }

        binding.btnChartWeekly.setOnClickListener {
            if (!showWeeklyChart) {
                showWeeklyChart = true
                updateChartToggleUi()
                currentOverview?.let { renderChart(it.weeklyPoints) }
            }
        }

        binding.btnChartMonthly.setOnClickListener {
            if (showWeeklyChart) {
                showWeeklyChart = false
                updateChartToggleUi()
                currentOverview?.let { renderChart(it.monthlyPoints) }
            }
        }

        binding.btnViewAllVerifications.setOnClickListener {
            startActivity(Intent(this, AdminStudentApprovalActivity::class.java))
        }

        binding.btnViewAllModerationAlerts.setOnClickListener {
            startActivity(Intent(this, AdminListingModerationActivity::class.java).apply {
                putExtra(AdminNavHelper.EXTRA_INITIAL_TAB, "PENDING")
            })
        }
    }

    private fun loadDashboard() {
        val seq = ++loadSeq
        lifecycleScope.launch {
            val overview = EngagementRepository.getAdminDashboardOverview(this@AdminDashboardActivity)
            if (seq != loadSeq || isFinishing || isDestroyed) return@launch
            currentOverview = overview
            bindOverview(overview)
        }
    }

    private fun bindOverview(overview: AdminDashboardOverview) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hour < 12 -> "Chào buổi sáng"
            hour < 18 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
        binding.tvDashboardGreeting.text = "$timeGreeting, Admin"

        val stats = overview.stats
        val pendingAllModeration = stats.pendingSingleListings + stats.pendingCombos + stats.pendingDemands
        val totalAttention = pendingAllModeration + stats.openReports + stats.pendingVerifications
        binding.viewDashboardNotifDot.visibility = if (totalAttention > 0) View.VISIBLE else View.GONE
        binding.tvSystemStatusPulse.text = if (totalAttention > 0) {
            "Room DB đồng bộ · Cần xử lý $totalAttention mục · 99.98% Uptime"
        } else {
            "Hệ thống ổn định · Đã duyệt sạch hàng chờ · 99.98% Uptime"
        }

        // KPI 2x2 Grid
        binding.tvKpiStudentsCount.text = stats.totalStudents.toString()
        binding.tvKpiStudentsBadge.text = "${overview.verifiedStudentsCount} đã xác minh"

        binding.tvKpiListingsCount.text = overview.activeListingsCount.toString()
        val activeRatio = if (overview.totalListingsCount > 0) {
            ((overview.activeListingsCount * 100) / overview.totalListingsCount).coerceIn(0, 100)
        } else 100
        binding.tvKpiListingsBadge.text = "$activeRatio% đang mở"

        binding.tvKpiPendingCount.text = pendingAllModeration.toString()
        binding.tvKpiPendingBadge.text = "${stats.aiFlaggedSingleListings} AI cờ"

        binding.tvKpiReportsCount.text = stats.openReports.toString()
        binding.tvKpiReportsBadge.text = if (stats.openReports > 0) "Cần xử lý" else "Ổn định"

        // Chart
        updateChartToggleUi()
        renderChart(if (showWeeklyChart) overview.weeklyPoints else overview.monthlyPoints)

        // Student Verification Queue
        binding.tvQueueVerifBadge.text = stats.pendingVerifications.toString()
        renderVerificationQueue(overview.pendingVerifications)

        // Eco-Campus Impact
        binding.tvEcoCo2Saved.text = String.format(Locale.US, "%.1f kg CO₂", overview.totalCo2SavedKg)
        binding.tvEcoItemsReused.text = "${overview.totalItemsTraded} món đồ"

        // Risk & Moderation Alerts
        renderRiskAndModerationAlerts(overview)
    }

    private fun updateChartToggleUi() {
        if (showWeeklyChart) {
            binding.btnChartWeekly.setBackgroundResource(R.drawable.bg_segmented_selected)
            binding.btnChartWeekly.setTextColor(Color.parseColor("#131B2E"))
            binding.btnChartMonthly.background = null
            binding.btnChartMonthly.setTextColor(Color.parseColor("#64748B"))
            binding.tvChartSubtitle.text = "Phân bổ theo ngày trong tuần (T2–CN)"
        } else {
            binding.btnChartMonthly.setBackgroundResource(R.drawable.bg_segmented_selected)
            binding.btnChartMonthly.setTextColor(Color.parseColor("#131B2E"))
            binding.btnChartWeekly.background = null
            binding.btnChartWeekly.setTextColor(Color.parseColor("#64748B"))
            binding.tvChartSubtitle.text = "Phân bổ 4 tuần gần nhất từ Room DB"
        }
    }

    private fun renderChart(points: List<AdminChartPoint>) {
        binding.layoutChartBarsContainer.removeAllViews()
        binding.layoutChartLabelsContainer.removeAllViews()
        if (points.isEmpty()) return

        val peakPoint = points.maxByOrNull { it.total } ?: points.first()
        val maxVal = peakPoint.total.coerceAtLeast(1)
        binding.tvChartPeakLabel.text = "Đỉnh: ${peakPoint.label} (${peakPoint.total} lượt)"

        val density = resources.displayMetrics.density
        val maxBarPx = (92 * density).toInt()
        val barWidthPx = (20 * density).toInt()

        for (pt in points) {
            val isPeak = pt == peakPoint && pt.total > 0

            val colLayout = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            }

            val countTv = TextView(this).apply {
                text = pt.total.toString()
                textSize = 10f
                setTextColor(Color.parseColor(if (isPeak) "#006C4A" else "#64748B"))
                setTypeface(null, if (isPeak) Typeface.BOLD else Typeface.NORMAL)
                gravity = Gravity.CENTER
            }
            colLayout.addView(countTv)

            val rawHeight = ((pt.total.toFloat() / maxVal.toFloat()) * maxBarPx).toInt()
            val barHeightPx = if (pt.total > 0) rawHeight.coerceAtLeast((14 * density).toInt()) else (6 * density).toInt()
            val barView = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(barWidthPx, barHeightPx).apply {
                    topMargin = (4 * density).toInt()
                }
                setBackgroundResource(if (isPeak) R.drawable.bg_bar_rounded_green else R.drawable.bg_bar_rounded_indigo)
            }
            colLayout.addView(barView)
            binding.layoutChartBarsContainer.addView(colLayout)

            val dayTv = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = pt.label
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(Color.parseColor(if (isPeak) "#006C4A" else "#3C4A42"))
                setTypeface(null, if (isPeak) Typeface.BOLD else Typeface.NORMAL)
            }
            binding.layoutChartLabelsContainer.addView(dayTv)
        }
    }

    private fun renderVerificationQueue(pending: List<StudentVerificationEntity>) {
        binding.containerDashboardVerifications.removeAllViews()
        if (pending.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "🎉 Không còn hồ sơ thẻ sinh viên nào đang chờ duyệt."
                textSize = 12.5f
                setTextColor(Color.parseColor("#64748B"))
                setPadding(24, 24, 24, 24)
                gravity = Gravity.CENTER
            }
            binding.containerDashboardVerifications.addView(emptyTv)
            return
        }

        val density = resources.displayMetrics.density
        val pad = (12 * density).toInt()
        for (req in pending.take(3)) {
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (10 * density).toInt() }
                radius = 12 * density
                cardElevation = 1 * density
                setCardBackgroundColor(Color.WHITE)
                strokeColor = Color.parseColor("#E2E8F0")
                strokeWidth = (1 * density).toInt()
            }

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad, pad, pad)
            }

            val titleTv = TextView(this).apply {
                text = "${req.submittedName} • MSSV: ${req.submittedStudentId}"
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#131B2E"))
            }
            val subTv = TextView(this).apply {
                text = "${req.university} • ${req.campusEmail}"
                textSize = 11.5f
                setTextColor(Color.parseColor("#475569"))
                setPadding(0, (2 * density).toInt(), 0, 0)
            }
            root.addView(titleTv)
            root.addView(subTv)

            if (!req.appealMessage.isNullOrBlank()) {
                val appealTv = TextView(this).apply {
                    text = "⚠ Khiếu nại: ${req.appealMessage}"
                    textSize = 11f
                    setTextColor(Color.parseColor("#B45309"))
                    setPadding(0, (4 * density).toInt(), 0, 0)
                }
                root.addView(appealTv)
            }

            val btnRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, (8 * density).toInt(), 0, 0)
            }

            val btnReject = MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "Từ chối"
                textSize = 11.5f
                setTextColor(Color.parseColor("#BA1A1A"))
                strokeColor = ColorStateList.valueOf(Color.parseColor("#FECACA"))
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (36 * density).toInt()
                ).apply { marginEnd = (8 * density).toInt() }
                setOnClickListener { promptRejectStudent(req) }
            }

            val btnApprove = MaterialButton(this).apply {
                text = "✓ Duyệt thẻ"
                textSize = 11.5f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006C4A"))
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (36 * density).toInt()
                )
                setOnClickListener {
                    lifecycleScope.launch {
                        EngagementRepository.approveStudentVerification(this@AdminDashboardActivity, req)
                        Toast.makeText(
                            this@AdminDashboardActivity,
                            "✓ Đã duyệt thẻ SV cho ${req.submittedName}",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadDashboard()
                    }
                }
            }

            btnRow.addView(btnReject)
            btnRow.addView(btnApprove)
            root.addView(btnRow)
            card.addView(root)
            binding.containerDashboardVerifications.addView(card)
        }
    }

    private fun promptRejectStudent(req: StudentVerificationEntity) {
        val reasons = arrayOf(
            "Ảnh thẻ bị mờ, không rõ họ tên & MSSV.",
            "Thông tin MSSV chưa khớp với hồ sơ trường.",
            "Thẻ sinh viên đã hết hạn sử dụng."
        )
        var picked = 0
        val noteEt = EditText(this).apply {
            hint = "Nhập lý do cụ thể (tùy chọn)..."
            setPadding(40, 20, 40, 20)
        }
        AlertDialog.Builder(this)
            .setTitle("Từ chối thẻ SV: ${req.submittedName}")
            .setSingleChoiceItems(reasons, 0) { _, which -> picked = which }
            .setView(noteEt)
            .setPositiveButton("Xác nhận từ chối") { _, _ ->
                val finalReason = noteEt.text.toString().trim().ifBlank { reasons[picked] }
                lifecycleScope.launch {
                    EngagementRepository.rejectStudentVerification(this@AdminDashboardActivity, req, finalReason)
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Đã gửi phản hồi từ chối tới ${req.submittedName}",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadDashboard()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun renderRiskAndModerationAlerts(overview: AdminDashboardOverview) {
        binding.containerDashboardRiskAlerts.removeAllViews()
        val density = resources.displayMetrics.density
        val pad = (12 * density).toInt()
        var shownCount = 0

        // 1. Open Reports (Red cards)
        for (report in overview.topOpenReports.take(2)) {
            shownCount++
            val card = buildAlertCard(bgHex = "#FFF1F0", strokeHex = "#FFDAD6", density = density)
            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad, pad, pad)
            }
            root.addView(TextView(this).apply {
                text = "⚠️ Báo cáo vi phạm: ${report.targetTitle}"
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#93000A"))
            })
            root.addView(TextView(this).apply {
                text = "Lý do (${report.reportCount} lượt): ${report.reason} • ${report.sellerDisplay}"
                textSize = 11.5f
                setTextColor(Color.parseColor("#7F1D1D"))
                setPadding(0, (3 * density).toInt(), 0, 0)
            })

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, (8 * density).toInt(), 0, 0)
            }
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "Chi tiết"
                textSize = 11f
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                ).apply { marginEnd = (6 * density).toInt() }
                setOnClickListener {
                    startActivity(Intent(this@AdminDashboardActivity, AdminModerationDetailActivity::class.java).apply {
                        putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, report.targetId)
                    })
                }
            })
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "Bỏ qua"
                textSize = 11f
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                ).apply { marginEnd = (6 * density).toInt() }
                setOnClickListener {
                    lifecycleScope.launch {
                        EngagementRepository.ignoreListingReport(this@AdminDashboardActivity, report)
                        Toast.makeText(this@AdminDashboardActivity, "Đã bỏ qua báo cáo.", Toast.LENGTH_SHORT).show()
                        loadDashboard()
                    }
                }
            })
            row.addView(MaterialButton(this).apply {
                text = "Gỡ tin"
                textSize = 11f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#BA1A1A"))
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                )
                setOnClickListener {
                    lifecycleScope.launch {
                        EngagementRepository.removeReportedListing(this@AdminDashboardActivity, report)
                        Toast.makeText(this@AdminDashboardActivity, "✓ Đã gỡ bài đăng vi phạm!", Toast.LENGTH_SHORT).show()
                        loadDashboard()
                    }
                }
            })
            root.addView(row)
            card.addView(root)
            binding.containerDashboardRiskAlerts.addView(card)
        }

        // 2. Top Pending / AI Flagged Listings (Amber or Soft Mint cards)
        for ((listing, seller) in overview.topPendingListings.take(3)) {
            shownCount++
            val (aiFlagged, summary) = ProductRepository.buildListingAiSummary(listing)
            val card = buildAlertCard(
                bgHex = if (aiFlagged) "#FFF7ED" else "#FFFFFF",
                strokeHex = if (aiFlagged) "#FED7AA" else "#E2E8F0",
                density = density
            )
            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad, pad, pad)
            }
            val typeTag = if (listing.listingType == "COMBO") "Combo" else "Tin lẻ"
            root.addView(TextView(this).apply {
                text = if (aiFlagged) "🤖 AI gắn cờ ($typeTag): ${listing.title}" else "⏳ Chờ duyệt ($typeTag): ${listing.title}"
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor(if (aiFlagged) "#855300" else "#131B2E"))
            })
            root.addView(TextView(this).apply {
                val priceStr = if (listing.isFree || listing.price == 0L) "0đ" else SecurityUtils.formatVnd(listing.price)
                text = "${seller?.fullName ?: "Sinh viên"} · $priceStr · $summary"
                textSize = 11.5f
                setTextColor(Color.parseColor("#475569"))
                setPadding(0, (3 * density).toInt(), 0, 0)
            })

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, (8 * density).toInt(), 0, 0)
            }
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "Chi tiết"
                textSize = 11f
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                ).apply { marginEnd = (6 * density).toInt() }
                setOnClickListener {
                    startActivity(Intent(this@AdminDashboardActivity, AdminModerationDetailActivity::class.java).apply {
                        putExtra(AdminModerationDetailActivity.EXTRA_LISTING_ID, listing.id)
                    })
                }
            })
            row.addView(MaterialButton(this).apply {
                text = "✓ Duyệt nhanh"
                textSize = 11f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006C4A"))
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                )
                setOnClickListener {
                    lifecycleScope.launch {
                        if (listing.listingType == "COMBO") {
                            EngagementRepository.moderateCombo(this@AdminDashboardActivity, listing, "APPROVE", null)
                        } else {
                            EngagementRepository.moderateSingleListing(this@AdminDashboardActivity, listing, "APPROVE", null)
                        }
                        Toast.makeText(
                            this@AdminDashboardActivity,
                            "✓ Đã duyệt \"${listing.title}\" lên sàn!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadDashboard()
                    }
                }
            })
            root.addView(row)
            card.addView(root)
            binding.containerDashboardRiskAlerts.addView(card)
        }

        // 3. Top Pending/Flagged Demand
        for (entry in overview.topPendingDemands.take(2)) {
            shownCount++
            val dem = entry.demand
            val card = buildAlertCard(bgHex = "#FFFBEB", strokeHex = "#FDE68A", density = density)
            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad, pad, pad)
            }
            root.addView(TextView(this).apply {
                text = if (dem.aiFlagged) "⚠ Nhu cầu bị gắn cờ: ${dem.itemName}" else "🔍 Nhu cầu chờ duyệt: ${dem.itemName}"
                textSize = 13.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#855300"))
            })
            root.addView(TextView(this).apply {
                text = "${entry.buyer?.fullName ?: "Sinh viên"} · Tối đa ${SecurityUtils.formatVnd(dem.maxPrice)}"
                textSize = 11.5f
                setTextColor(Color.parseColor("#475569"))
                setPadding(0, (3 * density).toInt(), 0, 0)
            })
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
                setPadding(0, (8 * density).toInt(), 0, 0)
            }
            row.addView(MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle).apply {
                text = "Ẩn nhu cầu"
                textSize = 11f
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                ).apply { marginEnd = (6 * density).toInt() }
                setOnClickListener {
                    lifecycleScope.launch {
                        EngagementRepository.moderateDemand(this@AdminDashboardActivity, dem, "HIDE")
                        Toast.makeText(this@AdminDashboardActivity, "Đã ẩn nhu cầu.", Toast.LENGTH_SHORT).show()
                        loadDashboard()
                    }
                }
            })
            row.addView(MaterialButton(this).apply {
                text = "✓ Duyệt"
                textSize = 11f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006C4A"))
                cornerRadius = (8 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (34 * density).toInt()
                )
                setOnClickListener {
                    lifecycleScope.launch {
                        EngagementRepository.moderateDemand(this@AdminDashboardActivity, dem, "KEEP")
                        Toast.makeText(this@AdminDashboardActivity, "✓ Đã duyệt nhu cầu!", Toast.LENGTH_SHORT).show()
                        loadDashboard()
                    }
                }
            })
            root.addView(row)
            card.addView(root)
            binding.containerDashboardRiskAlerts.addView(card)
        }

        if (shownCount == 0) {
            val cleanTv = TextView(this).apply {
                text = "✓ Không có cảnh báo rủi ro hay tin tồn đọng nào cần xử lý."
                textSize = 12.5f
                setTextColor(Color.parseColor("#006C4A"))
                setPadding(24, 24, 24, 24)
                gravity = Gravity.CENTER
            }
            binding.containerDashboardRiskAlerts.addView(cleanTv)
        }
    }

    private fun buildAlertCard(bgHex: String, strokeHex: String, density: Float): MaterialCardView {
        return MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (10 * density).toInt() }
            radius = 12 * density
            cardElevation = 1 * density
            setCardBackgroundColor(Color.parseColor(bgHex))
            strokeColor = Color.parseColor(strokeHex)
            strokeWidth = (1 * density).toInt()
        }
    }
}

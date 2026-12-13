package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminAuditLogEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminAuditLogBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Displays live chronological Admin Audit Logs persisted in Room DB for accountability
 * across moderation, verification, policy changes, and role permissions.
 */
class AdminAuditLogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAuditLogBinding
    private var filterCat = "ALL"
    private var query = ""
    private var loadSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminAuditLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminAuditLog) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
            insets
        }

        setupListeners()
        loadAuditLogs()
    }

    override fun onResume() {
        super.onResume()
        loadAuditLogs()
    }

    private fun setupListeners() {
        binding.btnBackAuditLog.setOnClickListener { finish() }
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentAudit)

        binding.chipGroupAuditFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val next = when (checkedIds.firstOrNull()) {
                R.id.chipAuditListings -> "LISTING"
                R.id.chipAuditStudents -> "STUDENT"
                R.id.chipAuditReportsPolicy -> "REPORT_POLICY"
                else -> "ALL"
            }
            if (next != filterCat) {
                filterCat = next
                loadAuditLogs()
            }
        }

        binding.etSearchAuditLog.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString()?.trim().orEmpty()
                loadAuditLogs()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun loadAuditLogs() {
        val seq = ++loadSeq
        lifecycleScope.launch {
            val allLogs = EngagementRepository.getAuditLogs(this@AdminAuditLogActivity, "ALL", "")
            val filtered = EngagementRepository.getAuditLogs(this@AdminAuditLogActivity, filterCat, query)
            if (seq != loadSeq) return@launch

            binding.tvAuditTotalCount.text = allLogs.size.toString()
            binding.tvAuditApprovedCount.text = allLogs.count {
                it.actionType in setOf("APPROVE_LISTING", "APPROVE_STUDENT", "REVISION_LISTING", "MODERATE_DEMAND")
            }.toString()
            binding.tvAuditDangerCount.text = allLogs.count {
                it.actionType in setOf("REMOVE_LISTING", "REJECT_STUDENT", "WARN_STUDENT")
            }.toString()

            renderLogs(filtered)
        }
    }

    private fun renderLogs(logs: List<AdminAuditLogEntity>) {
        val container = binding.containerAuditLogList
        container.removeAllViews()
        if (logs.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Không có nhật ký hoạt động nào khớp bộ lọc."
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setBackgroundResource(R.drawable.bg_empty_state_box)
                setPadding(dp(16), dp(28), dp(16), dp(28))
            })
            return
        }

        val timeFmt = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        logs.forEach { log ->
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
                setCardBackgroundColor(getColor(R.color.surface))
                radius = dp(14).toFloat()
                strokeWidth = dp(1)
                strokeColor = getColor(R.color.outline)
                cardElevation = 0f
            }

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
            }

            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val (label, textCol, bgRes) = formatActionBadge(log.actionType)
            top.addView(TextView(this).apply {
                text = label
                setTextColor(textCol)
                textSize = 10.5f
                setTypeface(null, Typeface.BOLD)
                setBackgroundResource(bgRes)
                setPadding(dp(8), dp(3), dp(8), dp(3))
            })
            top.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = Gravity.END
                text = timeFmt.format(Date(log.createdAt))
                setTextColor(getColor(R.color.text_tertiary))
                textSize = 11f
            })
            root.addView(top)

            root.addView(TextView(this).apply {
                text = log.targetTitle
                setTextColor(getColor(R.color.text_primary))
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(8), 0, dp(3))
            })

            root.addView(TextView(this).apply {
                text = log.detailNote
                setTextColor(getColor(R.color.text_secondary))
                textSize = 12f
            })

            root.addView(TextView(this).apply {
                text = "Thực hiện bởi: ${log.actorName} (${log.actorRole}) • Mã: ${log.targetId}"
                setTextColor(getColor(R.color.text_tertiary))
                textSize = 11f
                setPadding(0, dp(6), 0, 0)
            })

            card.addView(root)
            container.addView(card)
        }
    }

    private fun formatActionBadge(actionType: String): Triple<String, Int, Int> {
        return when (actionType) {
            "APPROVE_LISTING" -> Triple("DUYỆT TIN ĐĂNG", getColor(R.color.primary), R.drawable.bg_ai_safe_box)
            "APPROVE_STUDENT" -> Triple("DUYỆT THẺ SV", getColor(R.color.primary), R.drawable.bg_ai_safe_box)
            "REVISION_LISTING" -> Triple("YÊU CẦU SỬA", getColor(R.color.warning), R.drawable.bg_badge_amber_soft)
            "MODERATE_DEMAND" -> Triple("DUYỆT NHU CẦU", getColor(R.color.info), R.drawable.bg_badge_blue_soft)
            "REMOVE_LISTING", "REJECT_STUDENT", "WARN_STUDENT" -> Triple(
                when (actionType) {
                    "REMOVE_LISTING" -> "GỠ VI PHẠM"
                    "REJECT_STUDENT" -> "TỪ CHỐI THẺ SV"
                    else -> "CẢNH CÁO SV"
                },
                getColor(R.color.error),
                R.drawable.bg_badge_red_warning_box
            )
            "POLICY_CHANGE" -> Triple("CHÍNH SÁCH AI", getColor(R.color.info), R.drawable.bg_badge_blue_soft)
            "ROLE_UPDATE" -> Triple("PHÂN QUYỀN QTV", getColor(R.color.info), R.drawable.bg_badge_blue_soft)
            else -> Triple("XỬ LÝ BÁO CÁO", getColor(R.color.text_secondary), R.drawable.bg_badge_gray_soft)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}

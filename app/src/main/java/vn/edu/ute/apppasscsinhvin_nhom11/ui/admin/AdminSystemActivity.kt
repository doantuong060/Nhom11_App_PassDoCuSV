package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.AdminSystemPrefs
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminSystemBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity

/**
 * Dedicated Admin System screen managing AI Auto-Moderation policies synced with Student submission
 * flows, live Room DB row diagnostics, role switching, and logout.
 */
class AdminSystemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminSystemBinding
    private var isBindingToggles = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminSystemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminSystem) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, 0)
            insets
        }

        setupListeners()
        bindToggles()
        loadDbSummary(showToast = false)
    }

    override fun onResume() {
        super.onResume()
        bindToggles()
        loadDbSummary(showToast = false)
    }

    private fun setupListeners() {
        binding.btnBackAdminSystem.setOnClickListener { finish() }
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentSystem)
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = binding.root,
            activeTab = AdminNavHelper.TAB_SYSTEM,
            onRefreshRequested = { loadDbSummary(showToast = true) }
        )

        binding.btnSystemSwitchStudent.setOnClickListener {
            AdminNavHelper.confirmAndSwitchToStudent(this)
        }

        binding.switchAdminKeywordScan.setOnCheckedChangeListener { _, isChecked ->
            if (isBindingToggles) return@setOnCheckedChangeListener
            AdminSystemPrefs.setKeywordModerationEnabled(this, isChecked)
            lifecycleScope.launch {
                EngagementRepository.logPolicyChange(
                    this@AdminSystemActivity,
                    "Quét từ khóa vi phạm AI: ${if (isChecked) "BẬT" else "TẮT"}",
                    "Cập nhật công tắc lọc từ khóa cấm học vụ & hàng nhái."
                )
                loadDbSummary(showToast = false)
            }
            Toast.makeText(
                this,
                if (isChecked) "Đã bật quét từ khóa vi phạm AI" else "Đã tạm tắt quét từ khóa AI",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.switchAdminPriceAnomaly.setOnCheckedChangeListener { _, isChecked ->
            if (isBindingToggles) return@setOnCheckedChangeListener
            AdminSystemPrefs.setPriceAnomalyCheckEnabled(this, isChecked)
            lifecycleScope.launch {
                EngagementRepository.logPolicyChange(
                    this@AdminSystemActivity,
                    "Cảnh báo giá 1đ-999đ: ${if (isChecked) "BẬT" else "TẮT"}",
                    "Cập nhật kiểm tra giá bất thường khi Sinh viên đăng bài."
                )
                loadDbSummary(showToast = false)
            }
            Toast.makeText(
                this,
                if (isChecked) "Đã bật cảnh báo giá bất thường (1đ-999đ)" else "Đã tắt cảnh báo giá bất thường",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.switchAdminPreApproval.setOnCheckedChangeListener { _, isChecked ->
            if (isBindingToggles) return@setOnCheckedChangeListener
            AdminSystemPrefs.setPreApprovalRequired(this, isChecked)
            lifecycleScope.launch {
                EngagementRepository.logPolicyChange(
                    this@AdminSystemActivity,
                    "Bắt buộc Admin duyệt trước: ${if (isChecked) "BẬT" else "TẮT"}",
                    "Thay đổi chế độ tiền kiểm tin đăng & combo mới."
                )
                loadDbSummary(showToast = false)
            }
            Toast.makeText(
                this,
                if (isChecked) "Bài mới sẽ chờ Admin duyệt" else "Bài hợp lệ sẽ tự động hiển thị lên sàn",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnViewBlockedKeywords.setOnClickListener {
            val keywords = ProductRepository.getFlaggedKeywords()
            AlertDialog.Builder(this)
                .setTitle("Danh sách ${keywords.size} từ khóa kiểm duyệt AI")
                .setMessage(
                    keywords.joinToString(separator = " • ") +
                        "\n\nKhi Sinh viên đăng bài chứa các từ khóa này (lúc công tắc đang bật), bài sẽ tự động chuyển về hàng đợi AI gắn cờ để Admin xử lý."
                )
                .setPositiveButton("Đóng", null)
                .show()
        }

        binding.btnSyncCheckDb.setOnClickListener {
            loadDbSummary(showToast = true)
        }

        binding.btnOpenReportsFromSystem.setOnClickListener {
            startActivity(Intent(this, AdminReportsActivity::class.java))
        }

        binding.rowSystemAuditLog.setOnClickListener {
            startActivity(Intent(this, AdminAuditLogActivity::class.java))
        }

        binding.rowSystemReasonTemplates.setOnClickListener {
            startActivity(Intent(this, AdminReasonTemplatesActivity::class.java))
        }

        binding.rowSystemRolePermissions.setOnClickListener {
            startActivity(Intent(this, AdminRolePermissionsActivity::class.java))
        }

        binding.rowSystemCampusAnalytics.setOnClickListener {
            startActivity(Intent(this, AdminCampusAnalyticsActivity::class.java))
        }

        binding.btnAdminSystemLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất Quản trị viên")
                .setMessage("Bạn có chắc muốn kết thúc phiên đăng nhập Admin hiện tại?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    lifecycleScope.launch {
                        AuthRepository.logout(this@AdminSystemActivity)
                        val intent = Intent(this@AdminSystemActivity, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun bindToggles() {
        isBindingToggles = true
        binding.switchAdminKeywordScan.isChecked = AdminSystemPrefs.isKeywordModerationEnabled(this)
        binding.switchAdminPriceAnomaly.isChecked = AdminSystemPrefs.isPriceAnomalyCheckEnabled(this)
        binding.switchAdminPreApproval.isChecked = AdminSystemPrefs.isPreApprovalRequired(this)
        isBindingToggles = false
    }

    private fun loadDbSummary(showToast: Boolean) {
        lifecycleScope.launch {
            val summary = EngagementRepository.getAdminSystemDbSummary(this@AdminSystemActivity)
            binding.tvAdminSystemName.text = summary.adminUser.fullName
            binding.tvAdminSystemEmail.text = "${summary.adminUser.email} • ${summary.adminUser.university}"
            binding.tvDbStudentsCount.text = summary.studentCount.toString()
            binding.tvDbListingsCount.text = summary.listingCount.toString()
            binding.tvDbDemandsCount.text = summary.demandCount.toString()
            binding.tvDbVerificationsCount.text = summary.verificationCount.toString()
            binding.tvDbReportsCount.text = summary.reportCount.toString()
            binding.tvDbNotificationsCount.text = summary.notificationCount.toString()
            binding.tvSystemAuditCountBadge.text = summary.auditLogCount.toString()
            binding.tvSystemTemplateCountBadge.text = summary.reasonTemplateCount.toString()
            binding.tvSystemModeratorCountBadge.text = summary.moderatorCount.toString()
            binding.tvDbTicketsInfo.text =
                "Khiếu nại & yêu cầu hỗ trợ đã ghi nhận trong CSDL: ${summary.ticketCount}"
            binding.tvDbSyncSubtitle.text =
                "Đồng bộ Room DB hoạt động • ${summary.listingCount} tin & ${summary.studentCount} sinh viên"
            if (showToast) {
                Toast.makeText(
                    this@AdminSystemActivity,
                    "✓ Đã kiểm tra & đồng bộ dữ liệu Room DB!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}

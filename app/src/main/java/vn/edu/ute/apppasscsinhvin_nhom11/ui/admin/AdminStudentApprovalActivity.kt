package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminStudentDirectoryItem
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminStudentApprovalBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemStudentCardRequestBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity
import java.util.Locale

/**
 * Admin Student Management & ID Verification screen aligned with Figma node #23:11830 (#23:7483).
 * Supports Priority ID Verification Queue, Verified Reputable Students, and Penalized/Rejected Students
 * backed live by Room UniTradeDatabase.
 */
class AdminStudentApprovalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminStudentApprovalBinding
    private var currentStatusFilter: String = "PENDING" // PENDING | ALL | APPROVED | REJECTED
    private var currentUniversityFilter: String? = null
    private var availableUniversities: List<String> = emptyList()
    private var loadRequestSeq: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminStudentApprovalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val initialFilter = intent.getStringExtra(EXTRA_INITIAL_FILTER)
        if (!initialFilter.isNullOrBlank()) {
            currentStatusFilter = initialFilter
            syncFilterChipsUi()
        }

        setupClickEvents()
        setupBottomNav()
        setupRequestsList()
    }

    override fun onResume() {
        super.onResume()
        setupRequestsList()
    }

    private fun syncFilterChipsUi() {
        when (currentStatusFilter) {
            "ALL" -> binding.chipStatusAllStudents.isChecked = true
            "APPROVED" -> binding.chipStatusApproved.isChecked = true
            "REJECTED" -> binding.chipStatusRejected.isChecked = true
            else -> binding.chipStatusPending.isChecked = true
        }
    }

    private fun setupBottomNav() {
        AdminNavHelper.setupBottomNav(
            activity = this,
            rootView = binding.root,
            activeTab = AdminNavHelper.TAB_STUDENT,
            onRefreshRequested = { setupRequestsList() }
        )
    }

    private fun setupRequestsList() {
        val seq = ++loadRequestSeq
        val query = binding.etSearchStudentMssv.text?.toString()?.trim().orEmpty()
        val filter = currentStatusFilter
        val campusFilter = currentUniversityFilter

        launchInActivity(this) {
            val data = EngagementRepository.getAdminStudentManagementData(
                context = this@AdminStudentApprovalActivity,
                filterTab = filter,
                query = query,
                universityFilter = campusFilter
            )
            if (seq != loadRequestSeq || isFinishing || isDestroyed) return@launchInActivity

            availableUniversities = data.universities
            binding.tvPendingCountHeader.text = "${data.pendingCount} chờ duyệt"
            val scopeLabel = if (campusFilter.isNullOrBlank()) "Campus ĐHĐN" else campusFilter
            binding.tvSsoSyncStatus.text =
                "Đồng bộ SSO $scopeLabel • ${data.verifiedCount}/${data.allCount} SV đã xác minh"

            binding.chipStatusPending.text = "Chờ duyệt thẻ (${data.pendingCount})"
            binding.chipStatusAllStudents.text = "Tất cả SV (${data.allCount})"
            binding.chipStatusApproved.text = "Đã xác minh (${data.verifiedCount})"
            binding.chipStatusRejected.text = "Cảnh cáo / Từ chối (${data.flaggedOrRejectedCount})"

            renderStudentDirectory(data.items)
        }
    }

    private fun renderStudentDirectory(items: List<AdminStudentDirectoryItem>) {
        binding.containerStudentApprovalRequests.removeAllViews()

        if (items.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = when (currentStatusFilter) {
                    "PENDING" -> "🎉 Không có yêu cầu duyệt thẻ sinh viên nào đang chờ."
                    "APPROVED" -> "Chưa có sinh viên đã xác minh khớp bộ lọc."
                    "REJECTED" -> "Không có sinh viên bị cảnh cáo hoặc từ chối thẻ."
                    else -> "Không tìm thấy sinh viên phù hợp từ khóa."
                }
                setTextColor(getColor(R.color.text_secondary))
                textSize = 14f
                setPadding(24, 48, 24, 48)
                gravity = Gravity.CENTER
            }
            binding.containerStudentApprovalRequests.addView(emptyTv)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (entry in items) {
            val user = entry.user
            val verif = entry.latestVerification
            val itemBinding = ItemStudentCardRequestBinding.inflate(
                inflater,
                binding.containerStudentApprovalRequests,
                false
            )

            val isPending = verif?.status == "PENDING" || user.verificationStatus == "PENDING"
            val isPenalizedOrRejected = !isPending && (user.warningCount > 0 || user.verificationStatus == "REJECTED" || verif?.status == "REJECTED")
            val isVerified = !isPending && user.verificationStatus == "VERIFIED"

            // Apply 3 Figma Card Visual States
            when {
                isPending -> {
                    itemBinding.cardStudentItemRoot.setCardBackgroundColor(Color.WHITE)
                    itemBinding.cardStudentItemRoot.strokeColor = Color.parseColor("#FCD34D")
                    itemBinding.tvStudentStatusPill.text = "⏳ ƯU TIÊN DUYỆT THẺ"
                    itemBinding.tvStudentStatusPill.setTextColor(Color.parseColor("#B45309"))
                    itemBinding.tvStudentStatusPill.setBackgroundResource(R.drawable.bg_badge_pending_amber)
                }
                isPenalizedOrRejected -> {
                    // Figma #23:7651 soft coral penalized card fill
                    itemBinding.cardStudentItemRoot.setCardBackgroundColor(Color.parseColor("#FFF4F2"))
                    itemBinding.cardStudentItemRoot.strokeColor = Color.parseColor("#FECACA")
                    itemBinding.tvStudentStatusPill.text = if (user.warningCount > 0) {
                        "⚠ CẢNH CÁO (${user.warningCount} LẦN)"
                    } else {
                        "✕ THẺ BỊ TỪ CHỐI"
                    }
                    itemBinding.tvStudentStatusPill.setTextColor(Color.parseColor("#B91C1C"))
                    itemBinding.tvStudentStatusPill.setBackgroundResource(R.drawable.bg_badge_discount)
                }
                isVerified -> {
                    // Figma #23:7605 reputable verified student card
                    itemBinding.cardStudentItemRoot.setCardBackgroundColor(Color.WHITE)
                    itemBinding.cardStudentItemRoot.strokeColor = Color.parseColor("#A7F3D0")
                    itemBinding.tvStudentStatusPill.text = "✓ ĐÃ XÁC MINH · UY TÍN"
                    itemBinding.tvStudentStatusPill.setTextColor(Color.parseColor("#047857"))
                    itemBinding.tvStudentStatusPill.setBackgroundResource(R.drawable.bg_count_badge_green)
                }
                else -> {
                    itemBinding.cardStudentItemRoot.setCardBackgroundColor(Color.WHITE)
                    itemBinding.cardStudentItemRoot.strokeColor = Color.parseColor("#E2E8F0")
                    itemBinding.tvStudentStatusPill.text = "CHƯA XÁC MINH THẺ"
                    itemBinding.tvStudentStatusPill.setTextColor(Color.parseColor("#475569"))
                    itemBinding.tvStudentStatusPill.setBackgroundResource(R.drawable.bg_badge_gray_soft)
                }
            }

            val displayName = verif?.submittedName?.takeIf { it.isNotBlank() } ?: user.fullName
            val displayMssv = verif?.submittedStudentId?.takeIf { it.isNotBlank() } ?: user.studentId
            val displayUni = verif?.university?.takeIf { it.isNotBlank() } ?: user.university
            val displayFaculty = verif?.faculty?.takeIf { it.isNotBlank() } ?: user.faculty
            val displayEmail = verif?.campusEmail?.takeIf { it.isNotBlank() } ?: user.email

            itemBinding.tvStudentFullName.text = displayName
            itemBinding.tvStudentMssvEmail.text =
                "MSSV: $displayMssv • $displayFaculty • $displayUni\n$displayEmail"
            itemBinding.tvSubmitTime.text = formatSubmittedTime(verif?.submittedAt ?: user.createdAt)

            itemBinding.tvStudentMetricsText.text = String.format(
                Locale.US,
                "★ %.1f (%d ĐG) · %d đã bán · %d tin đang mở · Cảnh cáo: %d",
                user.ratingAvg,
                user.reviewCount,
                user.itemsTradedCount,
                entry.activeListingsCount,
                user.warningCount
            )

            // Card Preview Box: visible on verification items or when request exists & pending/rejected
            if (verif != null && (isPending || verif.status == "REJECTED")) {
                itemBinding.layoutStudentCardPreviewBox.visibility = View.VISIBLE
                DrawableResolver.bindImage(
                    itemBinding.ivStudentIdPreview,
                    verif.cardImageResName,
                    verif.cardImageUri,
                    R.drawable.ic_badge_id
                )
                itemBinding.ivStudentIdPreview.setOnClickListener { showCardPreviewDialog(verif) }
            } else {
                itemBinding.layoutStudentCardPreviewBox.visibility = View.GONE
            }

            // Appeal / Reject / Warning Note Box
            val noteToShow = when {
                !verif?.appealMessage.isNullOrBlank() -> "Khiếu nại của SV: ${verif?.appealMessage}"
                isPenalizedOrRejected && !verif?.rejectReason.isNullOrBlank() -> "Lý do từ chối thẻ: ${verif?.rejectReason}"
                user.warningCount > 0 -> "Tài khoản đang có ${user.warningCount} lượt cảnh báo vi phạm nội quy."
                else -> null
            }
            if (!noteToShow.isNullOrBlank()) {
                itemBinding.layoutStudentAppealBox.visibility = View.VISIBLE
                itemBinding.tvStudentAppealText.text = noteToShow
            } else {
                itemBinding.layoutStudentAppealBox.visibility = View.GONE
            }

            // Profile link button
            itemBinding.btnViewStudentProfile.setOnClickListener {
                startActivity(Intent(this, SellerProfileActivity::class.java).apply {
                    putExtra("extra_seller_id", user.id)
                    putExtra("EXTRA_SELLER_ID", user.id)
                    putExtra("extra_seller_name", user.fullName)
                })
            }

            // Action Buttons matching state
            when {
                isPending -> {
                    itemBinding.btnRejectStudent.visibility = View.VISIBLE
                    itemBinding.btnRejectStudent.text = "Từ chối"
                    itemBinding.btnRejectStudent.setTextColor(getColor(R.color.error))
                    itemBinding.btnRejectStudent.strokeColor = ColorStateList.valueOf(getColor(R.color.error))

                    itemBinding.btnApproveStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.text = "Duyệt thẻ SV"
                    itemBinding.btnApproveStudent.setIconResource(R.drawable.ic_verified)
                    itemBinding.btnApproveStudent.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006947"))

                    itemBinding.btnRejectStudent.setOnClickListener {
                        if (verif != null) {
                            showRejectReasonDialog(verif)
                        } else {
                            showWarnStudentDialog(user)
                        }
                    }
                    itemBinding.btnApproveStudent.setOnClickListener {
                        launchInActivity(this) {
                            if (verif != null) {
                                EngagementRepository.approveStudentVerification(this@AdminStudentApprovalActivity, verif)
                            } else {
                                EngagementRepository.approveStudentDirectByAdmin(this@AdminStudentApprovalActivity, user, null)
                            }
                            Toast.makeText(
                                this@AdminStudentApprovalActivity,
                                "✓ Đã duyệt thẻ SV cho $displayName ($displayMssv)!",
                                Toast.LENGTH_SHORT
                            ).show()
                            setupRequestsList()
                        }
                    }
                }
                isPenalizedOrRejected -> {
                    if (user.warningCount > 0) {
                        itemBinding.btnRejectStudent.visibility = View.VISIBLE
                        itemBinding.btnRejectStudent.text = "Gỡ cảnh cáo"
                        itemBinding.btnRejectStudent.setTextColor(Color.parseColor("#006947"))
                        itemBinding.btnRejectStudent.strokeColor = ColorStateList.valueOf(Color.parseColor("#006947"))
                        itemBinding.btnRejectStudent.setOnClickListener {
                            launchInActivity(this) {
                                EngagementRepository.clearStudentWarningsByAdmin(this@AdminStudentApprovalActivity, user)
                                Toast.makeText(
                                    this@AdminStudentApprovalActivity,
                                    "✓ Đã gỡ cảnh cáo cho ${user.fullName}!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                setupRequestsList()
                            }
                        }
                    } else {
                        itemBinding.btnRejectStudent.visibility = View.GONE
                    }

                    if (!isVerified) {
                        itemBinding.btnApproveStudent.visibility = View.VISIBLE
                        itemBinding.btnApproveStudent.text = "Duyệt lại thẻ"
                        itemBinding.btnApproveStudent.setIconResource(R.drawable.ic_verified)
                        itemBinding.btnApproveStudent.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006947"))
                        itemBinding.btnApproveStudent.setOnClickListener {
                            launchInActivity(this) {
                                if (verif != null) {
                                    EngagementRepository.approveStudentVerification(this@AdminStudentApprovalActivity, verif)
                                } else {
                                    EngagementRepository.approveStudentDirectByAdmin(this@AdminStudentApprovalActivity, user, null)
                                }
                                Toast.makeText(
                                    this@AdminStudentApprovalActivity,
                                    "✓ Đã khôi phục & duyệt thẻ SV cho $displayName!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                setupRequestsList()
                            }
                        }
                    } else {
                        itemBinding.btnApproveStudent.visibility = View.VISIBLE
                        itemBinding.btnApproveStudent.text = "Cảnh cáo"
                        itemBinding.btnApproveStudent.setIconResource(R.drawable.ic_warning_amber)
                        itemBinding.btnApproveStudent.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DC2626"))
                        itemBinding.btnApproveStudent.setOnClickListener { showWarnStudentDialog(user) }
                    }
                }
                isVerified -> {
                    itemBinding.btnRejectStudent.visibility = View.GONE
                    itemBinding.btnApproveStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.text = "Cảnh cáo"
                    itemBinding.btnApproveStudent.setIconResource(R.drawable.ic_warning_amber)
                    itemBinding.btnApproveStudent.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D97706"))
                    itemBinding.btnApproveStudent.setOnClickListener { showWarnStudentDialog(user) }
                }
                else -> {
                    itemBinding.btnRejectStudent.visibility = View.VISIBLE
                    itemBinding.btnRejectStudent.text = "Cảnh cáo"
                    itemBinding.btnRejectStudent.setTextColor(getColor(R.color.error))
                    itemBinding.btnRejectStudent.strokeColor = ColorStateList.valueOf(getColor(R.color.error))
                    itemBinding.btnRejectStudent.setOnClickListener { showWarnStudentDialog(user) }

                    itemBinding.btnApproveStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.text = "Xác minh SV"
                    itemBinding.btnApproveStudent.setIconResource(R.drawable.ic_verified)
                    itemBinding.btnApproveStudent.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#006947"))
                    itemBinding.btnApproveStudent.setOnClickListener {
                        launchInActivity(this) {
                            EngagementRepository.approveStudentDirectByAdmin(
                                this@AdminStudentApprovalActivity,
                                user,
                                verif
                            )
                            Toast.makeText(
                                this@AdminStudentApprovalActivity,
                                "✓ Đã cấp tick xanh xác minh cho $displayName!",
                                Toast.LENGTH_SHORT
                            ).show()
                            setupRequestsList()
                        }
                    }
                }
            }

            binding.containerStudentApprovalRequests.addView(itemBinding.root)
        }
    }

    private fun showWarnStudentDialog(user: UserEntity) {
        val presets = arrayOf(
            "Đăng bài spam hoặc sai danh mục nhiều lần.",
            "Hẹn giao dịch không phản hồi / bom hàng nhiều lần.",
            "Cố tình đăng tài liệu / mặt hàng vi phạm quy định."
        )
        var picked = 0
        val noteEt = EditText(this).apply {
            hint = "Nhập nội dung cảnh báo riêng (tùy chọn)..."
            setPadding(40, 20, 40, 20)
        }
        AlertDialog.Builder(this)
            .setTitle("Gửi cảnh báo tới ${user.fullName}")
            .setSingleChoiceItems(presets, 0) { _, which -> picked = which }
            .setView(noteEt)
            .setPositiveButton("Gửi cảnh báo") { _, _ ->
                val reason = noteEt.text.toString().trim().ifBlank { presets[picked] }
                launchInActivity(this) {
                    EngagementRepository.warnStudentByAdmin(this@AdminStudentApprovalActivity, user, reason)
                    Toast.makeText(
                        this@AdminStudentApprovalActivity,
                        "⚠ Đã tăng cảnh báo tài khoản ${user.fullName} và gửi thông báo!",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupRequestsList()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun formatSubmittedTime(timestamp: Long): String {
        val diffMin = ((System.currentTimeMillis() - timestamp).coerceAtLeast(0L)) / 60_000L
        return when {
            diffMin < 1L -> "Vừa xong"
            diffMin < 60L -> "$diffMin phút trước"
            diffMin < 1440L -> "${diffMin / 60L} giờ trước"
            else -> "${diffMin / 1440L} ngày trước"
        }
    }

    private fun showCardPreviewDialog(item: StudentVerificationEntity) {
        val density = resources.displayMetrics.density
        val previewImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            val pad = (16 * density).toInt()
            setPadding(pad, pad, pad, pad)
            minimumHeight = (220 * density).toInt()
        }
        DrawableResolver.bindImage(
            previewImage,
            item.cardImageResName,
            item.cardImageUri,
            R.drawable.ic_badge_id
        )
        AlertDialog.Builder(this)
            .setTitle("${item.submittedName} (${item.submittedStudentId})")
            .setView(previewImage)
            .setPositiveButton("Đóng", null)
            .show()
    }

    private fun showRejectReasonDialog(item: StudentVerificationEntity) {
        val defaultReason = "Ảnh thẻ sinh viên chưa rõ MSSV hoặc họ tên không trùng khớp"
        val input = EditText(this).apply {
            setText(defaultReason)
            setSelection(defaultReason.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Từ chối xác minh: ${item.submittedName}")
            .setMessage("Nhập lý do từ chối để sinh viên cập nhật lại ảnh thẻ:")
            .setView(input)
            .setPositiveButton("Xác nhận từ chối") { _, _ ->
                val reason = input.text?.toString()?.trim().orEmpty().ifBlank { defaultReason }
                launchInActivity(this) {
                    EngagementRepository.rejectStudentVerification(
                        this@AdminStudentApprovalActivity,
                        item,
                        reason
                    )
                    Toast.makeText(
                        this@AdminStudentApprovalActivity,
                        "❌ Đã từ chối thẻ sinh viên: ${item.submittedName}",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupRequestsList()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupClickEvents() {
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentApproval)

        binding.btnBackAdminApproval.setOnClickListener {
            if (isTaskRoot) AdminNavHelper.confirmAndSwitchToStudent(this) else finish()
        }

        binding.layoutSsoSyncPill.setOnClickListener {
            setupRequestsList()
            Toast.makeText(this, "✓ Đã đồng bộ mới nhất danh sách sinh viên từ Room DB!", Toast.LENGTH_SHORT).show()
        }

        binding.btnFilterStudentCampus.setOnClickListener {
            val options = arrayOf("Tất cả trường / cơ sở") + availableUniversities.toTypedArray()
            val checkedIdx = currentUniversityFilter?.let { sel ->
                val idx = availableUniversities.indexOfFirst { it.equals(sel, ignoreCase = true) }
                if (idx >= 0) idx + 1 else 0
            } ?: 0
            AlertDialog.Builder(this)
                .setTitle("Lọc sinh viên theo trường")
                .setSingleChoiceItems(options, checkedIdx) { dialog, which ->
                    currentUniversityFilter = if (which == 0) null else availableUniversities[which - 1]
                    dialog.dismiss()
                    setupRequestsList()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.chipStatusPending.setOnClickListener {
            currentStatusFilter = "PENDING"
            setupRequestsList()
        }
        binding.chipStatusAllStudents.setOnClickListener {
            currentStatusFilter = "ALL"
            setupRequestsList()
        }
        binding.chipStatusApproved.setOnClickListener {
            currentStatusFilter = "APPROVED"
            setupRequestsList()
        }
        binding.chipStatusRejected.setOnClickListener {
            currentStatusFilter = "REJECTED"
            setupRequestsList()
        }

        binding.etSearchStudentMssv.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                setupRequestsList()
            }
        })

        binding.etSearchStudentMssv.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                setupRequestsList()
                true
            } else {
                false
            }
        }
    }

    companion object {
        const val EXTRA_INITIAL_FILTER = "extra_student_initial_filter"
    }
}

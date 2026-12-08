package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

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
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminStudentApprovalBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemStudentCardRequestBinding

class AdminStudentApprovalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminStudentApprovalBinding
    private var currentStatusFilter: String = "PENDING"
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

        setupClickEvents()
        setupRequestsList()
    }

    override fun onResume() {
        super.onResume()
        setupRequestsList()
    }

    private fun setupRequestsList() {
        val seq = ++loadRequestSeq
        val query = binding.etSearchStudentMssv.text?.toString()?.trim().orEmpty()
        val filter = currentStatusFilter

        launchInActivity(this) {
            val (requests, counts) = EngagementRepository.getVerificationsForAdmin(
                this@AdminStudentApprovalActivity,
                filter,
                query
            )
            if (seq != loadRequestSeq || isFinishing || isDestroyed) return@launchInActivity

            binding.tvPendingCountHeader.text = "${counts.first} chờ duyệt"
            binding.chipStatusPending.text = "Chờ duyệt (${counts.first})"
            binding.chipStatusApproved.text = "Đã duyệt (${counts.second})"
            binding.chipStatusRejected.text = "Bị từ chối (${counts.third})"

            renderRequests(requests)
        }
    }

    private fun renderRequests(requests: List<StudentVerificationEntity>) {
        binding.containerStudentApprovalRequests.removeAllViews()

        if (requests.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = when (currentStatusFilter) {
                    "APPROVED" -> "Chưa có hồ sơ sinh viên nào đã duyệt."
                    "REJECTED" -> "Không có hồ sơ sinh viên nào bị từ chối."
                    else -> "Hiện không còn hồ sơ thẻ sinh viên chờ duyệt."
                }
                setTextColor(getColor(R.color.text_secondary))
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(24, 64, 24, 64)
            }
            binding.containerStudentApprovalRequests.addView(emptyTv)
            return
        }

        for (item in requests) {
            val itemBinding = ItemStudentCardRequestBinding.inflate(
                LayoutInflater.from(this),
                binding.containerStudentApprovalRequests,
                false
            )
            itemBinding.tvStudentFullName.text = item.submittedName
            val detailBuilder = StringBuilder("MSSV: ${item.submittedStudentId} • ${item.faculty}\n${item.campusEmail}")
            if (item.university.isNotBlank()) {
                detailBuilder.append("\n${item.university}")
            }
            if (item.status == "REJECTED" && !item.rejectReason.isNullOrBlank()) {
                detailBuilder.append("\nLý do từ chối: ${item.rejectReason}")
            }
            itemBinding.tvStudentMssvEmail.text = detailBuilder.toString()
            val timeAgoText = formatSubmittedTime(item.submittedAt)
            itemBinding.tvSubmitTime.text = when (item.status) {
                "APPROVED" -> "$timeAgoText • Đã duyệt"
                "REJECTED" -> "$timeAgoText • Từ chối"
                else -> timeAgoText
            }

            DrawableResolver.bindImage(
                itemBinding.ivStudentIdPreview,
                item.cardImageResName,
                item.cardImageUri,
                R.drawable.ic_badge_id
            )

            itemBinding.ivStudentIdPreview.setOnClickListener {
                showCardPreviewDialog(item)
            }

            when (item.status) {
                "APPROVED" -> {
                    itemBinding.btnRejectStudent.visibility = View.GONE
                    itemBinding.btnApproveStudent.visibility = View.GONE
                }
                "REJECTED" -> {
                    itemBinding.btnRejectStudent.visibility = View.GONE
                    itemBinding.btnApproveStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.text = "Duyệt lại"
                }
                else -> {
                    itemBinding.btnRejectStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.visibility = View.VISIBLE
                    itemBinding.btnApproveStudent.text = "Duyệt thẻ SV"
                }
            }

            itemBinding.btnApproveStudent.setOnClickListener {
                launchInActivity(this) {
                    EngagementRepository.approveStudentVerification(this@AdminStudentApprovalActivity, item)
                    Toast.makeText(
                        this@AdminStudentApprovalActivity,
                        "✅ Đã duyệt thẻ sinh viên: ${item.submittedName} (${item.submittedStudentId})",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupRequestsList()
                }
            }

            itemBinding.btnRejectStudent.setOnClickListener {
                showRejectReasonDialog(item)
            }

            binding.containerStudentApprovalRequests.addView(itemBinding.root)
        }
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
        binding.btnBackAdminApproval.setOnClickListener {
            finish()
        }

        binding.chipStatusPending.setOnClickListener {
            currentStatusFilter = "PENDING"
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
}

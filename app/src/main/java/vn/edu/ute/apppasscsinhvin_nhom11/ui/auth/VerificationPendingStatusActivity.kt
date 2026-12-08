package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class VerificationPendingStatusActivity : AppCompatActivity() {

    private lateinit var btnBackPending: ImageView
    private lateinit var btnHelpPending: ImageView

    private lateinit var btnZoomStudentCard: LinearLayout
    private lateinit var btnContinueExplore: MaterialButton
    private lateinit var btnCancelOrUpdatePhoto: MaterialButton

    private lateinit var cardPendingHero: LinearLayout
    private lateinit var tvStatusPendingTitle: TextView
    private lateinit var tvStatusPendingDesc: TextView
    private lateinit var tvPendingRequestCode: TextView
    private lateinit var ivPendingStudentCard: ShapeableImageView
    private lateinit var tvPendingFullName: TextView
    private lateinit var tvPendingStudentId: TextView
    private lateinit var tvPendingUniversity: TextView
    private lateinit var tvPendingEmail: TextView

    private var currentRequestCode = "#UN-241088"
    private var currentSubmittedName = "Nguyễn Thị Lan Anh"
    private var currentCardResName = "img_student_card_submitted"
    private var currentCardUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_verification_pending_status)

        val rootView = findViewById<View>(R.id.rootVerificationPending)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        loadVerificationDetails()
        setupListeners()
    }

    private fun initViews() {
        btnBackPending = findViewById(R.id.btnBackPending)
        btnHelpPending = findViewById(R.id.btnHelpPending)

        btnZoomStudentCard = findViewById(R.id.btnZoomStudentCard)
        btnContinueExplore = findViewById(R.id.btnContinueExplore)
        btnCancelOrUpdatePhoto = findViewById(R.id.btnCancelOrUpdatePhoto)

        cardPendingHero = findViewById(R.id.cardPendingHero)
        tvStatusPendingTitle = findViewById(R.id.tvStatusPendingTitle)
        tvStatusPendingDesc = findViewById(R.id.tvStatusPendingDesc)
        tvPendingRequestCode = findViewById(R.id.tvPendingRequestCode)
        ivPendingStudentCard = findViewById(R.id.ivPendingStudentCard)
        tvPendingFullName = findViewById(R.id.tvPendingFullName)
        tvPendingStudentId = findViewById(R.id.tvPendingStudentId)
        tvPendingUniversity = findViewById(R.id.tvPendingUniversity)
        tvPendingEmail = findViewById(R.id.tvPendingEmail)
    }

    private fun loadVerificationDetails() {
        lifecycleScope.launch {
            val req = AuthRepository.getLatestVerification(this@VerificationPendingStatusActivity)
            val user = AuthRepository.getCurrentUser(this@VerificationPendingStatusActivity)
            if (req != null) {
                currentRequestCode = req.id
                currentSubmittedName = req.submittedName
                currentCardResName = req.cardImageResName
                currentCardUri = req.cardImageUri
                tvPendingRequestCode.text = "Mã đơn: ${req.id}"
                tvPendingFullName.text = req.submittedName
                tvPendingStudentId.text = req.submittedStudentId
                tvPendingUniversity.text = req.university
                tvPendingEmail.text = req.campusEmail
                DrawableResolver.bindImage(ivPendingStudentCard, req.cardImageResName, req.cardImageUri, R.drawable.img_student_card_submitted)
                val timeAgo = SecurityUtils.formatRelativeTime(req.submittedAt, "18 phút trước")
                tvStatusPendingDesc.text = HtmlCompat.fromHtml(
                    "Yêu cầu đã gửi (<b>$timeAgo</b>). Ban quản trị thường xét duyệt trong vòng <font color='#047857'><b>tối đa 24 giờ</b></font>.",
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                )
            } else if (user != null) {
                tvPendingFullName.text = user.fullName
                tvPendingStudentId.text = user.studentId
                tvPendingUniversity.text = user.university
                tvPendingEmail.text = user.email
            }
        }
    }

    private fun setupListeners() {
        val openVerifiedSuccess = {
            lifecycleScope.launch {
                AuthRepository.simulateApproveLatestVerification(this@VerificationPendingStatusActivity)
                Toast.makeText(
                    this@VerificationPendingStatusActivity,
                    "Hồ sơ của bạn đã được Admin phê duyệt thành công! 🎉",
                    Toast.LENGTH_SHORT
                ).show()
                startActivity(Intent(this@VerificationPendingStatusActivity, StudentVerifiedSuccessActivity::class.java))
                finish()
            }
        }

        findViewById<LinearLayout>(R.id.stepAdminApproval)?.setOnClickListener { openVerifiedSuccess() }
        cardPendingHero.setOnClickListener { openVerifiedSuccess() }
        tvStatusPendingTitle.setOnClickListener { openVerifiedSuccess() }
        btnBackPending.setOnClickListener { finish() }

        btnHelpPending.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Quy trình phê duyệt hồ sơ")
                .setMessage("Hồ sơ thẻ sinh viên của bạn trải qua 3 giai đoạn:\n1. Tiếp nhận hồ sơ\n2. Đối soát tự động\n3. Ban kiểm duyệt xác thực và cấp Huy hiệu Verified trong vòng 24 giờ.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnZoomStudentCard.setOnClickListener {
            val zoomView = ImageView(this).apply {
                DrawableResolver.bindImage(this, currentCardResName, currentCardUri, R.drawable.img_student_card_submitted)
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                setPadding(16, 16, 16, 16)
            }
            AlertDialog.Builder(this)
                .setTitle("Bản chụp thẻ sinh viên $currentSubmittedName")
                .setView(zoomView)
                .setPositiveButton("Đóng", null)
                .show()
        }

        btnContinueExplore.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        btnCancelOrUpdatePhoto.setOnClickListener {
            val options = arrayOf(
                "Cập nhật lại ảnh chụp thẻ mới",
                "Mô phỏng hồ sơ bị từ chối",
                "Hủy yêu cầu xét duyệt hồ sơ này"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn hồ sơ")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            startActivity(Intent(this, StudentVerificationActivity::class.java))
                            finish()
                        }
                        1 -> {
                            lifecycleScope.launch {
                                AuthRepository.simulateRejectLatestVerification(
                                    this@VerificationPendingStatusActivity,
                                    "Ảnh thẻ sinh viên bị chói sáng hoặc mất nét, không đọc rõ MSSV."
                                )
                                startActivity(Intent(this@VerificationPendingStatusActivity, StudentVerificationRejectedActivity::class.java))
                                finish()
                            }
                        }
                        else -> {
                            AlertDialog.Builder(this)
                                .setTitle("Xác nhận hủy yêu cầu")
                                .setMessage("Bạn có chắc chắn muốn hủy yêu cầu xác minh $currentRequestCode?")
                                .setPositiveButton("Xác nhận hủy") { _, _ ->
                                    lifecycleScope.launch {
                                        AuthRepository.cancelLatestVerification(this@VerificationPendingStatusActivity)
                                        Toast.makeText(
                                            this@VerificationPendingStatusActivity,
                                            "Đã hủy yêu cầu xét duyệt hồ sơ thành công!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        finish()
                                    }
                                }
                                .setNegativeButton("Không", null)
                                .show()
                        }
                    }
                }
                .show()
        }
    }
}

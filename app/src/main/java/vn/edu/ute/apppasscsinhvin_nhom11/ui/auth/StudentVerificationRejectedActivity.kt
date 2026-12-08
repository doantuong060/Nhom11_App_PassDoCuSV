package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class StudentVerificationRejectedActivity : AppCompatActivity() {

    private lateinit var btnBackRejected: ImageView
    private lateinit var btnHelpRejected: ImageView
    private lateinit var btnResubmitVerification: MaterialButton
    private lateinit var btnContactSupportRejected: MaterialButton
    private lateinit var btnBackHomeRejected: TextView

    private lateinit var tvStatusRejectedDesc: TextView
    private lateinit var tvRejectReasonPrimary: TextView
    private lateinit var tvRejectedRequestCode: TextView
    private lateinit var ivRejectedCardPreview: ShapeableImageView
    private lateinit var tvRejectedName: TextView
    private lateinit var tvRejectedMssv: TextView
    private lateinit var tvRejectedUniversity: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_verification_rejected)

        val rootView = findViewById<View>(R.id.rootVerificationRejected)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        bindRejectedData()
        setupListeners()
    }

    private fun initViews() {
        btnBackRejected = findViewById(R.id.btnBackRejected)
        btnHelpRejected = findViewById(R.id.btnHelpRejected)
        btnResubmitVerification = findViewById(R.id.btnResubmitVerification)
        btnContactSupportRejected = findViewById(R.id.btnContactSupportRejected)
        btnBackHomeRejected = findViewById(R.id.btnBackHomeRejected)

        tvStatusRejectedDesc = findViewById(R.id.tvStatusRejectedDesc)
        tvRejectReasonPrimary = findViewById(R.id.tvRejectReasonPrimary)
        tvRejectedRequestCode = findViewById(R.id.tvRejectedRequestCode)
        ivRejectedCardPreview = findViewById(R.id.ivRejectedCardPreview)
        tvRejectedName = findViewById(R.id.tvRejectedName)
        tvRejectedMssv = findViewById(R.id.tvRejectedMssv)
        tvRejectedUniversity = findViewById(R.id.tvRejectedUniversity)
    }

    private fun bindRejectedData() {
        lifecycleScope.launch {
            val req = AuthRepository.getLatestVerification(this@StudentVerificationRejectedActivity)
            val user = AuthRepository.getCurrentUser(this@StudentVerificationRejectedActivity)
            if (req != null) {
                tvRejectedRequestCode.text = "Mã đơn: ${req.id}"
                tvRejectedName.text = req.submittedName
                tvRejectedMssv.text = req.submittedStudentId
                tvRejectedUniversity.text = req.university
                DrawableResolver.bindImage(ivRejectedCardPreview, req.cardImageResName, req.cardImageUri, R.drawable.img_student_card_submitted)
                if (!req.rejectReason.isNullOrBlank()) {
                    tvRejectReasonPrimary.text = req.rejectReason
                }
            } else if (user != null) {
                tvRejectedName.text = user.fullName
                tvRejectedMssv.text = user.studentId
                tvRejectedUniversity.text = user.university
            }
        }
    }

    private fun setupListeners() {
        btnBackRejected.setOnClickListener { finish() }

        btnHelpRejected.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tiêu chuẩn duyệt thẻ sinh viên")
                .setMessage(
                    "Để hồ sơ được duyệt thành công 100%:\n\n" +
                        "1. Thẻ sinh viên phải còn hạn sử dụng.\n" +
                        "2. Ảnh chụp rõ nét 4 góc, không lóa đèn flash, thấy rõ họ tên và MSSV.\n" +
                        "3. Thông tin khai báo trùng khớp với trường đang theo học."
                )
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnResubmitVerification.setOnClickListener {
            startActivity(Intent(this, StudentVerificationActivity::class.java))
            finish()
        }

        btnContactSupportRejected.setOnClickListener {
            val input = android.widget.EditText(this).apply {
                hint = "Nhập lý do khiếu nại để BQT kiểm tra lại..."
                setPadding(40, 28, 40, 28)
            }
            AlertDialog.Builder(this)
                .setTitle("Gửi khiếu nại xác minh")
                .setMessage("Mô tả chi tiết thông tin thẻ sinh viên của bạn:")
                .setView(input)
                .setPositiveButton("Gửi yêu cầu kiểm tra lại") { _, _ ->
                    val note = input.text.toString().trim().ifBlank { "Yêu cầu kiểm tra thủ công thẻ sinh viên." }
                    lifecycleScope.launch {
                        AuthRepository.submitVerificationAppeal(this@StudentVerificationRejectedActivity, note)
                        Toast.makeText(
                            this@StudentVerificationRejectedActivity,
                            "✓ Đã gửi khiếu nại xác minh đến BQT UniTrade!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        btnBackHomeRejected.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}

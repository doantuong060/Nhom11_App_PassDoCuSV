package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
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
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class StudentVerificationActivity : AppCompatActivity() {

    private lateinit var btnBackVerification: ImageView
    private lateinit var btnHelpVerification: ImageView
    private lateinit var btnSkipVerificationTop: TextView
    private lateinit var btnSkipVerificationBottom: TextView

    private lateinit var edtCampusEmail: EditText
    private lateinit var btnSendOtp: MaterialButton

    private lateinit var btnCaptureStudentCard: LinearLayout
    private lateinit var btnPickStudentCard: LinearLayout
    private lateinit var bannerNetworkError: LinearLayout

    private lateinit var edtCardFullName: EditText
    private lateinit var edtCardStudentID: EditText
    private lateinit var btnSubmitStudentCard: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_verification)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackVerification = findViewById(R.id.btnBackVerification)
        btnHelpVerification = findViewById(R.id.btnHelpVerification)
        btnSkipVerificationTop = findViewById(R.id.btnSkipVerificationTop)
        btnSkipVerificationBottom = findViewById(R.id.btnSkipVerificationBottom)

        edtCampusEmail = findViewById(R.id.edtCampusEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)

        btnCaptureStudentCard = findViewById(R.id.btnCaptureStudentCard)
        btnPickStudentCard = findViewById(R.id.btnPickStudentCard)
        bannerNetworkError = findViewById(R.id.bannerNetworkError)

        edtCardFullName = findViewById(R.id.edtCardFullName)
        edtCardStudentID = findViewById(R.id.edtCardStudentID)
        btnSubmitStudentCard = findViewById(R.id.btnSubmitStudentCard)
    }

    private fun setupListeners() {
        btnBackVerification.setOnClickListener { finish() }
        btnSkipVerificationTop.setOnClickListener { finish() }
        btnSkipVerificationBottom.setOnClickListener { finish() }

        btnHelpVerification.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Quyền lợi Xác minh Sinh viên")
                .setMessage("Sau khi xác minh, tài khoản của bạn sẽ nhận được:\n• Huy hiệu Sinh viên Verified xanh lá\n• Mở khóa quyền Đăng bán đồ cũ không giới hạn\n• Ưu tiên hiển thị bài đăng trên bản đồ KTX\n• Tham gia nhóm trao đổi riêng của trường")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Phương thức 1: OTP Email
        btnSendOtp.setOnClickListener {
            val email = edtCampusEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email trường", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val otpInput = EditText(this).apply {
                hint = "Nhập mã OTP 6 số"
                setText("123456")
            }

            AlertDialog.Builder(this)
                .setTitle("Nhập mã OTP xác thực")
                .setMessage("Hệ thống đã gửi mã xác thực 6 số đến $email. Vui lòng nhập mã để hoàn tất:")
                .setView(otpInput)
                .setPositiveButton("Xác nhận OTP") { _, _ ->
                    Toast.makeText(this, "🎉 Xác minh sinh viên thành công! Đã cấp huy hiệu Verified xanh lá.", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Phương thức 2: Chụp / Tải ảnh thẻ
        btnCaptureStudentCard.setOnClickListener {
            Toast.makeText(this, "Đang mở máy ảnh chụp thẻ sinh viên...", Toast.LENGTH_SHORT).show()
        }

        btnPickStudentCard.setOnClickListener {
            Toast.makeText(this, "Đang mở thư viện ảnh chọn thẻ sinh viên...", Toast.LENGTH_SHORT).show()
        }

        bannerNetworkError.setOnClickListener {
            Toast.makeText(this, "Đang kết nối lại máy chủ kiểm duyệt... Kết nối mạng ổn định!", Toast.LENGTH_SHORT).show()
            bannerNetworkError.visibility = LinearLayout.GONE
        }

        btnSubmitStudentCard.setOnClickListener {
            val name = edtCardFullName.text.toString().trim()
            val mssv = edtCardStudentID.text.toString().trim()

            if (name.isEmpty() || mssv.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đủ họ tên và MSSV trên thẻ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Đã gửi hồ sơ xác minh 🎉")
                .setMessage("Hồ sơ thẻ sinh viên của bạn ($name - MSSV: $mssv) đã được gửi đến Ban quản trị UniTrade. Thời gian kiểm duyệt trong vòng 24 giờ.")
                .setPositiveButton("Xem trạng thái phê duyệt") { _, _ ->
                    val intent = Intent(this, VerificationPendingStatusActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Để sau") { _, _ ->
                    finish()
                }
                .setCancelable(false)
                .show()
        }
    }
}

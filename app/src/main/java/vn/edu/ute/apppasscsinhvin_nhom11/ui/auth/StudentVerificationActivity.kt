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
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.ui.common.MediaImagePickerHelper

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

    private var pickedCardImageUri: String? = null
    private val imagePicker = MediaImagePickerHelper(this) { this }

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
        prefillCurrentUser()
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

    private fun prefillCurrentUser() {
        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@StudentVerificationActivity) ?: return@launch
            edtCampusEmail.setText(user.email)
            edtCardFullName.setText(user.fullName.uppercase())
            edtCardStudentID.setText(user.studentId)
        }
    }

    private fun setupListeners() {
        btnBackVerification.setOnClickListener { finish() }
        btnSkipVerificationTop.setOnClickListener { finish() }
        btnSkipVerificationBottom.setOnClickListener { finish() }

        btnHelpVerification.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Quyền lợi Xác minh Sinh viên")
                .setMessage("Sau khi xác minh, tài khoản của bạn sẽ nhận được:\n• Huy hiệu Sinh viên Verified xanh lá\n• Mở khóa quyền Đăng bán đồ cũ không giới hạn\n• Tự động duyệt các tin đăng hợp lệ")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Phương thức 1: OTP Email trường
        btnSendOtp.setOnClickListener {
            val email = edtCampusEmail.text.toString().trim()
            if (email.isEmpty() || !email.contains("@")) {
                Toast.makeText(this, "Vui lòng nhập email trường hợp lệ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val res = AuthRepository.requestOtp(this@StudentVerificationActivity, email, "VERIFY_STUDENT_EMAIL")
                val code = res.getOrNull() ?: "123456"
                val otpInput = EditText(this@StudentVerificationActivity).apply {
                    hint = "Nhập mã OTP 6 số"
                    setText(code)
                    setSelection(code.length)
                }

                AlertDialog.Builder(this@StudentVerificationActivity)
                    .setTitle("Nhập mã OTP xác thực")
                    .setMessage("Hệ thống đã gửi mã xác thực 6 số ($code) đến $email:")
                    .setView(otpInput)
                    .setPositiveButton("Xác nhận OTP") { _, _ ->
                        val entered = otpInput.text.toString().trim()
                        lifecycleScope.launch {
                            val ok = AuthRepository.verifyOtp(
                                this@StudentVerificationActivity, email, entered, "VERIFY_STUDENT_EMAIL"
                            )
                            if (ok) {
                                AuthRepository.verifyStudentByEmailOtp(this@StudentVerificationActivity, email)
                                Toast.makeText(
                                    this@StudentVerificationActivity,
                                    "🎉 Xác minh sinh viên thành công! Đã cấp huy hiệu Verified.",
                                    Toast.LENGTH_LONG
                                ).show()
                                startActivity(Intent(this@StudentVerificationActivity, StudentVerifiedSuccessActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this@StudentVerificationActivity, "Mã OTP không đúng hoặc đã hết hạn!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }
        }

        btnCaptureStudentCard.setOnClickListener {
            imagePicker.launchCamera { uri ->
                pickedCardImageUri = uri.toString()
                Toast.makeText(this, "✓ Đã chụp ảnh thẻ sinh viên!", Toast.LENGTH_SHORT).show()
            }
        }

        btnPickStudentCard.setOnClickListener {
            imagePicker.launchGallery { uri ->
                pickedCardImageUri = uri.toString()
                Toast.makeText(this, "✓ Đã chọn ảnh thẻ sinh viên!", Toast.LENGTH_SHORT).show()
            }
        }

        bannerNetworkError.setOnClickListener {
            Toast.makeText(this, "Kết nối máy chủ kiểm duyệt ổn định!", Toast.LENGTH_SHORT).show()
            bannerNetworkError.visibility = View.GONE
        }

        btnSubmitStudentCard.setOnClickListener {
            val name = edtCardFullName.text.toString().trim()
            val mssv = edtCardStudentID.text.toString().trim()
            val email = edtCampusEmail.text.toString().trim()

            if (name.isEmpty() || mssv.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đủ họ tên và MSSV trên thẻ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmitStudentCard.isEnabled = false
            lifecycleScope.launch {
                val req = AuthRepository.submitVerificationCard(
                    this@StudentVerificationActivity, name, mssv, email, pickedCardImageUri
                )
                btnSubmitStudentCard.isEnabled = true

                AlertDialog.Builder(this@StudentVerificationActivity)
                    .setTitle("Đã gửi hồ sơ xác minh (${req.id}) 🎉")
                    .setMessage("Hồ sơ thẻ sinh viên của bạn ($name - MSSV: $mssv) đã được lưu vào hệ thống chờ Ban quản trị duyệt.")
                    .setPositiveButton("Xem trạng thái phê duyệt") { _, _ ->
                        startActivity(Intent(this@StudentVerificationActivity, VerificationPendingStatusActivity::class.java))
                        finish()
                    }
                    .setNegativeButton("Để sau") { _, _ -> finish() }
                    .setCancelable(false)
                    .show()
            }
        }
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.os.Bundle
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var btnBackForgot: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var edtForgotEmail: EditText
    private lateinit var btnClearEmail: ImageView
    private lateinit var btnSendOtp: MaterialButton
    private lateinit var btnBackToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackForgot = findViewById(R.id.btnBackForgot)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        edtForgotEmail = findViewById(R.id.edtForgotEmail)
        btnClearEmail = findViewById(R.id.btnClearEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)
        btnBackToLogin = findViewById(R.id.btnBackToLogin)

        // Nhận email từ LoginActivity truyền sang nếu có
        val passedEmail = intent.getStringExtra("EXTRA_EMAIL")
        if (!passedEmail.isNullOrBlank()) {
            edtForgotEmail.setText(passedEmail)
            edtForgotEmail.setSelection(passedEmail.length)
        }
    }

    private fun setupListeners() {
        btnBackForgot.setOnClickListener {
            finish()
        }

        btnBackToLogin.setOnClickListener {
            finish()
        }

        btnClearEmail.setOnClickListener {
            edtForgotEmail.setText("")
            edtForgotEmail.requestFocus()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hỗ trợ tài khoản sinh viên")
                .setMessage("Nếu bạn không nhận được mã OTP qua email trường hoặc mất quyền truy cập, vui lòng liên hệ Ban quản trị UniTrade hoặc Phòng Đào tạo để được cấp lại.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnSendOtp.setOnClickListener {
            val email = edtForgotEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email sinh viên của bạn", Toast.LENGTH_SHORT).show()
                edtForgotEmail.requestFocus()
                return@setOnClickListener
            }

            if (!email.contains("@")) {
                Toast.makeText(this, "Địa chỉ email không đúng định dạng", Toast.LENGTH_SHORT).show()
                edtForgotEmail.requestFocus()
                return@setOnClickListener
            }

            // Giả lập gửi OTP thành công và hiển thị bước tiếp theo
            AlertDialog.Builder(this)
                .setTitle("Đã gửi mã xác nhận! 📩")
                .setMessage("Mã xác thực 6 chữ số (OTP) đã được gửi đến:\n$email\n\nMã có hiệu lực trong vòng 60 giây. Vui lòng kiểm tra hòm thư đến hoặc thư rác.")
                .setPositiveButton("Nhập mã OTP") { _, _ ->
                    showOtpInputDialog(email)
                }
                .setNegativeButton("Gửi lại mã") { _, _ ->
                    Toast.makeText(this, "Đã gửi lại mã OTP đến $email", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }

    private fun showOtpInputDialog(email: String) {
        val input = EditText(this).apply {
            hint = "Nhập mã 6 chữ số (VD: 852963)"
            setText("852963")
            setSelection(6)
            setPadding(40, 30, 40, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("Xác thực OTP khôi phục mật khẩu")
            .setMessage("Nhập mã OTP đã gửi đến $email:")
            .setView(input)
            .setPositiveButton("Xác nhận") { _, _ ->
                val code = input.text.toString().trim()
                if (code.length >= 6) {
                    showResetPasswordDialog()
                } else {
                    Toast.makeText(this, "Mã OTP phải gồm 6 chữ số", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showResetPasswordDialog() {
        val newPassInput = EditText(this).apply {
            hint = "Nhập mật khẩu mới"
            transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
            setPadding(40, 30, 40, 30)
        }

        AlertDialog.Builder(this)
            .setTitle("Đặt mật khẩu mới")
            .setMessage("Thiết lập mật khẩu mới cho tài khoản UniTrade của bạn:")
            .setView(newPassInput)
            .setPositiveButton("Cập nhật mật khẩu") { _, _ ->
                Toast.makeText(this, "Đã đổi mật khẩu thành công! Vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show()
                finish()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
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
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var btnBackForgot: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var edtForgotEmail: EditText
    private lateinit var btnClearEmail: ImageView
    private lateinit var btnSendOtp: MaterialButton
    private lateinit var btnBackToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_forgot_password)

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
        btnBackForgot = findViewById(R.id.btnBackForgot)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        edtForgotEmail = findViewById(R.id.edtForgotEmail)
        btnClearEmail = findViewById(R.id.btnClearEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)
        btnBackToLogin = findViewById(R.id.btnBackToLogin)

        val passedEmail = intent.getStringExtra("EXTRA_EMAIL")
        if (!passedEmail.isNullOrBlank()) {
            edtForgotEmail.setText(passedEmail)
            edtForgotEmail.setSelection(passedEmail.length)
        }
    }

    private fun setupListeners() {
        btnBackForgot.setOnClickListener { finish() }
        btnBackToLogin.setOnClickListener { finish() }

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

            btnSendOtp.isEnabled = false
            lifecycleScope.launch {
                val res = AuthRepository.requestOtp(this@ForgotPasswordActivity, email, "RESET_PASSWORD")
                btnSendOtp.isEnabled = true
                res.onSuccess { otpCode ->
                    Toast.makeText(
                        this@ForgotPasswordActivity,
                        "Đã gửi mã OTP đến $email (Mã kiểm thử: $otpCode)",
                        Toast.LENGTH_LONG
                    ).show()
                    val intent = Intent(this@ForgotPasswordActivity, VerifyOtpForgotPasswordActivity::class.java).apply {
                        putExtra("EXTRA_EMAIL", email)
                        putExtra("EXTRA_OTP_HINT", otpCode)
                    }
                    startActivity(intent)
                }.onFailure { err ->
                    Toast.makeText(this@ForgotPasswordActivity, err.message ?: "Không tìm thấy tài khoản", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}

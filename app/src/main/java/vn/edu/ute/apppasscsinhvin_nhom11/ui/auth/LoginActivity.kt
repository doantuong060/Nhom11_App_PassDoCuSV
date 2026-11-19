package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class LoginActivity : AppCompatActivity() {

    private lateinit var tabLogin: LinearLayout
    private lateinit var tabRegister: LinearLayout

    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnTogglePassword: ImageView
    private lateinit var btnForgotPassword: TextView

    private lateinit var layoutRememberDevice: LinearLayout
    private lateinit var cbRememberDevice: CheckBox

    private lateinit var btnLoginSubmit: MaterialButton
    private lateinit var btnGoogleLogin: LinearLayout
    private lateinit var btnRegisterNow: TextView

    private var isPasswordVisible: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        tabLogin = findViewById(R.id.tabLogin)
        tabRegister = findViewById(R.id.tabRegister)

        edtEmail = findViewById(R.id.edtEmail)
        edtPassword = findViewById(R.id.edtPassword)
        btnTogglePassword = findViewById(R.id.btnTogglePassword)
        btnForgotPassword = findViewById(R.id.btnForgotPassword)

        layoutRememberDevice = findViewById(R.id.layoutRememberDevice)
        cbRememberDevice = findViewById(R.id.cbRememberDevice)

        btnLoginSubmit = findViewById(R.id.btnLoginSubmit)
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin)
        btnRegisterNow = findViewById(R.id.btnRegisterNow)
    }

    private fun setupListeners() {
        tabRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnRegisterNow.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                edtPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnTogglePassword.setImageResource(R.drawable.ic_visibility)
                btnTogglePassword.setColorFilter(getColor(R.color.primary))
            } else {
                edtPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                btnTogglePassword.setImageResource(R.drawable.ic_visibility)
                btnTogglePassword.setColorFilter(0xFF64748B.toInt())
            }
            edtPassword.setSelection(edtPassword.text.length)
        }

        layoutRememberDevice.setOnClickListener {
            cbRememberDevice.isChecked = !cbRememberDevice.isChecked
        }

        btnForgotPassword.setOnClickListener {
            val emailInput = EditText(this).apply {
                setText(edtEmail.text.toString())
                hint = "Nhập email sinh viên của bạn"
            }
            AlertDialog.Builder(this)
                .setTitle("Khôi phục mật khẩu")
                .setMessage("Nhập email trường (.edu.vn / .udn.vn) để nhận mã đặt lại mật khẩu:")
                .setView(emailInput)
                .setPositiveButton("Gửi mã xác nhận") { _, _ ->
                    val email = emailInput.text.toString()
                    if (email.isNotEmpty()) {
                        Toast.makeText(this, "Đã gửi mã xác nhận 6 số đến $email", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Vui lòng nhập địa chỉ email", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Banner Huy hiệu sinh viên -> Mở màn hình Xác minh sinh viên
        findViewById<LinearLayout>(R.id.bannerVerifiedBadge)?.setOnClickListener {
            val intent = Intent(this, StudentVerificationActivity::class.java)
            startActivity(intent)
        }

        // Bấm Đăng nhập -> Chuyển sang Trang chủ (MainActivity)
        btnLoginSubmit.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty()) {
                edtEmail.error = "Vui lòng nhập email sinh viên"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                edtPassword.error = "Vui lòng nhập mật khẩu"
                return@setOnClickListener
            }

            Toast.makeText(this, "✓ Đăng nhập thành công! Chào mừng bạn trở lại UniTrade.", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Đăng nhập Google
        btnGoogleLogin.setOnClickListener {
            Toast.makeText(this, "Đang liên kết tài khoản Google sinh viên (@udn.vn)...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun showRegisterDialog() {
        AlertDialog.Builder(this)
            .setTitle("Đăng ký tài khoản sinh viên")
            .setMessage("Để đăng ký thành viên UniTrade, bạn cần chuẩn bị:\n• Email do trường cấp (@*.udn.vn)\n• Thẻ sinh viên để nhận huy hiệu Đã xác minh")
            .setPositiveButton("Tiếp tục đăng ký") { _, _ ->
                Toast.makeText(this, "Chuyển đến biểu mẫu đăng ký thành viên mới...", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }
}

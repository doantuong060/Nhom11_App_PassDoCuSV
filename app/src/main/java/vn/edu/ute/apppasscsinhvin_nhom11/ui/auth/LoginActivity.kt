package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthResult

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

    companion object {
        const val EXTRA_AFTER_LOGOUT = "extra_after_logout"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
        checkRememberedSession()
    }

    private fun checkRememberedSession() {
        cbRememberDevice.isChecked = SessionManager.isRememberDevice(this)
        if (intent.getBooleanExtra(EXTRA_AFTER_LOGOUT, false)) {
            edtEmail.setText("")
            edtPassword.setText("")
            edtEmail.requestFocus()
            return
        }
        lifecycleScope.launch {
            if (SessionManager.isLoggedIn(this@LoginActivity) && SessionManager.isRememberDevice(this@LoginActivity)) {
                val user = AuthRepository.getCurrentUser(this@LoginActivity)
                if (user != null) {
                    edtEmail.setText(user.email)
                }
            }
        }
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
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnRegisterNow.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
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
            val intent = Intent(this, ForgotPasswordActivity::class.java).apply {
                val email = edtEmail.text.toString().trim()
                if (email.isNotEmpty()) {
                    putExtra("EXTRA_EMAIL", email)
                }
            }
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.bannerVerifiedBadge)?.setOnClickListener {
            startActivity(Intent(this, StudentVerificationActivity::class.java))
        }

        btnLoginSubmit.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty()) {
                edtEmail.error = "Vui lòng nhập email hoặc tên đăng nhập"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                edtPassword.error = "Vui lòng nhập mật khẩu"
                return@setOnClickListener
            }

            btnLoginSubmit.isEnabled = false
            lifecycleScope.launch {
                val result = AuthRepository.login(this@LoginActivity, email, password, cbRememberDevice.isChecked)
                btnLoginSubmit.isEnabled = true
                when (result) {
                    is AuthResult.Success -> {
                        val user = result.user
                        UserProfileManager.syncCacheFromUser(
                            this@LoginActivity,
                            user.fullName,
                            user.nickname,
                            user.faculty,
                            user.batch,
                            user.bio,
                            user.preferredAddress
                        )
                        val welcomeText = if (user.isAdmin) {
                            "✓ Đăng nhập Quản trị viên thành công! Chào mừng ${user.fullName}."
                        } else {
                            "✓ Đăng nhập thành công! Chào mừng ${user.fullName} trở lại UniTrade."
                        }
                        Toast.makeText(
                            this@LoginActivity,
                            welcomeText,
                            Toast.LENGTH_SHORT
                        ).show()
                        val targetActivity = if (user.isAdmin) {
                            vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminDashboardActivity::class.java
                        } else {
                            MainActivity::class.java
                        }
                        startActivity(Intent(this@LoginActivity, targetActivity).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                        finish()
                    }
                    is AuthResult.Error -> {
                        Toast.makeText(this@LoginActivity, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        btnGoogleLogin.setOnClickListener {
            btnGoogleLogin.isEnabled = false
            lifecycleScope.launch {
                val result = AuthRepository.loginWithGoogle(this@LoginActivity)
                btnGoogleLogin.isEnabled = true
                when (result) {
                    is AuthResult.Success -> {
                        val user = result.user
                        UserProfileManager.syncCacheFromUser(
                            this@LoginActivity,
                            user.fullName,
                            user.nickname,
                            user.faculty,
                            user.batch,
                            user.bio,
                            user.preferredAddress
                        )
                        Toast.makeText(
                            this@LoginActivity,
                            "Đã đăng nhập Google: ${user.fullName} (${user.email})",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    }
                    is AuthResult.Error -> {
                        Toast.makeText(this@LoginActivity, result.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}

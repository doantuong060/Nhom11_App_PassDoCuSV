package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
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

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var btnBackReset: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var edtNewPassword: EditText
    private lateinit var btnToggleNewPass: ImageView

    private lateinit var edtConfirmPassword: EditText
    private lateinit var btnToggleConfirmPass: ImageView
    private lateinit var layoutMatchIndicator: LinearLayout

    private lateinit var btnSaveNewPassword: MaterialButton

    private var isNewPassVisible = false
    private var isConfirmPassVisible = false
    private var targetEmail: String = "minhanh@truong.udn.vn"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        targetEmail = intent.getStringExtra("EXTRA_EMAIL") ?: "minhanh@truong.udn.vn"

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackReset = findViewById(R.id.btnBackReset)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        edtNewPassword = findViewById(R.id.edtNewPassword)
        btnToggleNewPass = findViewById(R.id.btnToggleNewPass)

        edtConfirmPassword = findViewById(R.id.edtConfirmPassword)
        btnToggleConfirmPass = findViewById(R.id.btnToggleConfirmPass)
        layoutMatchIndicator = findViewById(R.id.layoutMatchIndicator)

        btnSaveNewPassword = findViewById(R.id.btnSaveNewPassword)
    }

    private fun setupListeners() {
        btnBackReset.setOnClickListener { finish() }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Bảo mật tài khoản sinh viên")
                .setMessage("Mật khẩu mới cần đảm bảo tối thiểu 6-8 ký tự để bảo vệ tài khoản UniTrade của bạn.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnToggleNewPass.setOnClickListener {
            isNewPassVisible = !isNewPassVisible
            if (isNewPassVisible) {
                edtNewPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleNewPass.setColorFilter(0xFF00B16A.toInt())
            } else {
                edtNewPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleNewPass.setColorFilter(0xFF64748B.toInt())
            }
            edtNewPassword.setSelection(edtNewPassword.text.length)
        }

        btnToggleConfirmPass.setOnClickListener {
            isConfirmPassVisible = !isConfirmPassVisible
            if (isConfirmPassVisible) {
                edtConfirmPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleConfirmPass.setColorFilter(0xFF00B16A.toInt())
            } else {
                edtConfirmPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleConfirmPass.setColorFilter(0xFF64748B.toInt())
            }
            edtConfirmPassword.setSelection(edtConfirmPassword.text.length)
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val pass = edtNewPassword.text.toString()
                val confirm = edtConfirmPassword.text.toString()
                layoutMatchIndicator.visibility =
                    if (pass.isNotEmpty() && pass == confirm) View.VISIBLE else View.INVISIBLE
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        edtNewPassword.addTextChangedListener(watcher)
        edtConfirmPassword.addTextChangedListener(watcher)

        btnSaveNewPassword.setOnClickListener {
            val pass = edtNewPassword.text.toString().trim()
            val confirm = edtConfirmPassword.text.toString().trim()

            if (pass.length < 6) {
                Toast.makeText(this, "Mật khẩu phải có tối thiểu 6 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pass != confirm) {
                Toast.makeText(this, "Mật khẩu xác nhận không trùng khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSaveNewPassword.isEnabled = false
            lifecycleScope.launch {
                val updated = AuthRepository.resetPassword(this@ResetPasswordActivity, targetEmail, pass)
                btnSaveNewPassword.isEnabled = true
                if (updated) {
                    Toast.makeText(this@ResetPasswordActivity, "✓ Đã cập nhật mật khẩu mới vào CSDL!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@ResetPasswordActivity, ResetPasswordSuccessActivity::class.java).apply {
                        putExtra("EXTRA_EMAIL", targetEmail)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@ResetPasswordActivity, "Không tìm thấy tài khoản $targetEmail", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

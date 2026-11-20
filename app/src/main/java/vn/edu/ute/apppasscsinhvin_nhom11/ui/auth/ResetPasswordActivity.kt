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
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R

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
        btnBackReset.setOnClickListener {
            finish()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Bảo mật tài khoản sinh viên")
                .setMessage("Mật khẩu mới cần đảm bảo tối thiểu 8 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt (@, #, $, %...) để tránh bị tấn công dò quét.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Toggle mật khẩu mới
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

        // Toggle xác nhận mật khẩu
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

        // Kiểm tra khớp mật khẩu
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val pass = edtNewPassword.text.toString()
                val confirm = edtConfirmPassword.text.toString()
                if (pass.isNotEmpty() && pass == confirm) {
                    layoutMatchIndicator.visibility = View.VISIBLE
                } else {
                    layoutMatchIndicator.visibility = View.INVISIBLE
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        edtNewPassword.addTextChangedListener(watcher)
        edtConfirmPassword.addTextChangedListener(watcher)

        // Nút Lưu mật khẩu ➔ Mở màn hình Đổi mật khẩu thành công!
        btnSaveNewPassword.setOnClickListener {
            val pass = edtNewPassword.text.toString().trim()
            val confirm = edtConfirmPassword.text.toString().trim()

            if (pass.length < 6) {
                Toast.makeText(this, "Mật khẩu phải có tối thiểu 6-8 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != confirm) {
                Toast.makeText(this, "Mật khẩu xác nhận không trùng khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Đang lưu mật khẩu mới cho tài khoản...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ResetPasswordSuccessActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}

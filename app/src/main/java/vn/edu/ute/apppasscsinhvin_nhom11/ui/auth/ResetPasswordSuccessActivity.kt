package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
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
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class ResetPasswordSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackSuccess: ImageView
    private lateinit var btnAvatarCorner: FrameLayout
    private lateinit var btnBackToLoginSuccess: MaterialButton
    private lateinit var btnGoToMainStore: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password_success)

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
        btnBackSuccess = findViewById(R.id.btnBackSuccess)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)
        btnBackToLoginSuccess = findViewById(R.id.btnBackToLoginSuccess)
        btnGoToMainStore = findViewById(R.id.btnGoToMainStore)
    }

    private fun setupListeners() {
        // Nút Back trên cùng -> Quay lại trang đăng nhập
        btnBackSuccess.setOnClickListener {
            navigateBackToLogin()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tài khoản đã bảo vệ 2 lớp")
                .setMessage("Tài khoản Lê Minh Anh (minhanh@truong.udn.vn) hiện đã được bảo vệ với phiên đăng nhập mã hóa an toàn và xác minh sinh viên chính thức.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // NÚT ĐĂNG NHẬP NGAY -> BACK VỀ LẠI TRANG ĐĂNG NHẬP
        btnBackToLoginSuccess.setOnClickListener {
            Toast.makeText(this, "Quay lại trang Đăng nhập...", Toast.LENGTH_SHORT).show()
            navigateBackToLogin()
        }

        // NÚT VỀ TRANG CHỦ UNITRADE
        btnGoToMainStore.setOnClickListener {
            Toast.makeText(this, "Về trang chủ UniTrade...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun navigateBackToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}

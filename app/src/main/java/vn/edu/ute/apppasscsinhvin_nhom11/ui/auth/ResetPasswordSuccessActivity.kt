package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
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
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class ResetPasswordSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackSuccess: ImageView
    private lateinit var btnAvatarCorner: FrameLayout
    private lateinit var btnBackToLoginSuccess: MaterialButton
    private lateinit var btnGoToMainStore: LinearLayout

    private lateinit var ivResetSuccessAvatar: ShapeableImageView
    private lateinit var tvResetSuccessName: TextView
    private lateinit var tvResetSuccessUniversity: TextView
    private lateinit var tvResetSuccessEmail: TextView
    private lateinit var tvResetSuccess2FABadge: TextView

    private var currentSummaryText = "Tài khoản sinh viên UniTrade hiện đã được bảo vệ an toàn."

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
        bindAccountInfo()
        setupListeners()
    }

    private fun initViews() {
        btnBackSuccess = findViewById(R.id.btnBackSuccess)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)
        btnBackToLoginSuccess = findViewById(R.id.btnBackToLoginSuccess)
        btnGoToMainStore = findViewById(R.id.btnGoToMainStore)

        ivResetSuccessAvatar = findViewById(R.id.ivResetSuccessAvatar)
        tvResetSuccessName = findViewById(R.id.tvResetSuccessName)
        tvResetSuccessUniversity = findViewById(R.id.tvResetSuccessUniversity)
        tvResetSuccessEmail = findViewById(R.id.tvResetSuccessEmail)
        tvResetSuccess2FABadge = findViewById(R.id.tvResetSuccess2FABadge)
    }

    private fun bindAccountInfo() {
        val emailExtra = intent.getStringExtra("EXTRA_EMAIL")
        lifecycleScope.launch {
            val user = if (!emailExtra.isNullOrBlank()) {
                AuthRepository.getUserByEmail(this@ResetPasswordSuccessActivity, emailExtra)
            } else {
                AuthRepository.getCurrentUser(this@ResetPasswordSuccessActivity)
            }
            if (user != null) {
                DrawableResolver.bindImage(ivResetSuccessAvatar, user.avatarResName, user.avatarUri, R.drawable.img_avatar_le_minh_anh)
                tvResetSuccessName.text = user.fullName
                tvResetSuccessUniversity.text = "🎓 ${user.university}"
                tvResetSuccessEmail.text = "@ ${user.email}"
                tvResetSuccess2FABadge.text = if (user.isTwoFactorEnabled) "🛡 Đã bảo vệ 2 lớp" else "✓ Đã cập nhật"
                currentSummaryText = "Tài khoản ${user.fullName} (${user.email}) hiện đã được cập nhật mật khẩu an toàn."
            }
        }
    }

    private fun setupListeners() {
        btnBackSuccess.setOnClickListener { navigateBackToLogin() }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Bảo mật tài khoản")
                .setMessage(currentSummaryText)
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnBackToLoginSuccess.setOnClickListener {
            Toast.makeText(this, "Quay lại trang Đăng nhập...", Toast.LENGTH_SHORT).show()
            navigateBackToLogin()
        }

        btnGoToMainStore.setOnClickListener {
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

package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.ForgotPasswordActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.ResetPasswordSuccessActivity

class AccountSecurityActivity : AppCompatActivity() {

    private lateinit var btnBackSecurity: ImageView
    private lateinit var btnForgotPasswordLink: TextView
    private lateinit var edtCurrentPassword: EditText
    private lateinit var btnToggleCurrentPass: ImageView
    private lateinit var edtNewPass: EditText
    private lateinit var btnToggleNewPassSec: ImageView
    private lateinit var edtConfirmPass: EditText
    private lateinit var btnUpdatePassword: MaterialButton

    private lateinit var switch2FA: SwitchCompat
    private lateinit var tv2FAStatus: TextView

    private lateinit var tvDeviceCountSubtitle: TextView
    private lateinit var tvCurrentDeviceName: TextView
    private lateinit var tvCurrentDeviceLocation: TextView
    private lateinit var layoutChromeSession: LinearLayout
    private lateinit var btnLogoutChrome: TextView
    private lateinit var btnLogoutAllOtherDevices: LinearLayout

    private lateinit var tvGoogleLinkedBadge: TextView
    private lateinit var tvGoogleLinkedEmail: TextView
    private lateinit var btnUnlinkGoogle: TextView
    private lateinit var btnDeleteAccount: MaterialButton

    private var isCurrentPassVisible = false
    private var isNewPassVisible = false
    private var currentEmail: String = "minhanh@truong.udn.vn"
    private var chromeSessionId: String? = null
    private var suppress2faListener = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account_security)

        val rootView = findViewById<View>(R.id.rootAccountSecurity)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        loadSecurityState()
        setupListeners()
    }

    private fun initViews() {
        btnBackSecurity = findViewById(R.id.btnBackSecurity)
        btnForgotPasswordLink = findViewById(R.id.btnForgotPasswordLink)
        edtCurrentPassword = findViewById(R.id.edtCurrentPassword)
        btnToggleCurrentPass = findViewById(R.id.btnToggleCurrentPass)
        edtNewPass = findViewById(R.id.edtNewPass)
        btnToggleNewPassSec = findViewById(R.id.btnToggleNewPassSec)
        edtConfirmPass = findViewById(R.id.edtConfirmPass)
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword)

        switch2FA = findViewById(R.id.switch2FA)
        tv2FAStatus = findViewById(R.id.tv2FAStatus)

        tvDeviceCountSubtitle = findViewById(R.id.tvDeviceCountSubtitle)
        tvCurrentDeviceName = findViewById(R.id.tvCurrentDeviceName)
        tvCurrentDeviceLocation = findViewById(R.id.tvCurrentDeviceLocation)
        layoutChromeSession = findViewById(R.id.layoutChromeSession)
        btnLogoutChrome = findViewById(R.id.btnLogoutChrome)
        btnLogoutAllOtherDevices = findViewById(R.id.btnLogoutAllOtherDevices)

        tvGoogleLinkedBadge = findViewById(R.id.tvGoogleLinkedBadge)
        tvGoogleLinkedEmail = findViewById(R.id.tvGoogleLinkedEmail)
        btnUnlinkGoogle = findViewById(R.id.btnUnlinkGoogle)
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount)
    }

    private fun loadSecurityState() {
        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@AccountSecurityActivity) ?: return@launch
            currentEmail = user.email
            suppress2faListener = true
            switch2FA.isChecked = user.isTwoFactorEnabled
            update2faUi(user.isTwoFactorEnabled)
            suppress2faListener = false

            if (user.googleLinkedEmail.isNullOrBlank()) {
                tvGoogleLinkedBadge.text = "Chưa liên kết"
                tvGoogleLinkedEmail.text = "Chưa gắn tài khoản Google"
                btnUnlinkGoogle.visibility = View.GONE
            } else {
                tvGoogleLinkedBadge.text = "Đã liên kết"
                tvGoogleLinkedEmail.text = user.googleLinkedEmail
                btnUnlinkGoogle.visibility = View.VISIBLE
            }

            val sessions = AuthRepository.getActiveSessions(this@AccountSecurityActivity)
            tvDeviceCountSubtitle.text = "${sessions.size} thiết bị có quyền truy cập phiên này"
            val currentSess = sessions.firstOrNull { it.isCurrentDevice } ?: sessions.firstOrNull()
            if (currentSess != null) {
                tvCurrentDeviceName.text = currentSess.deviceName
                tvCurrentDeviceLocation.text = "● ${currentSess.locationHint}"
            }
            val otherSess = sessions.firstOrNull { !it.isCurrentDevice }
            if (otherSess == null) {
                layoutChromeSession.visibility = View.GONE
                chromeSessionId = null
            } else {
                layoutChromeSession.visibility = View.VISIBLE
                chromeSessionId = otherSess.id
            }
        }
    }

    private fun update2faUi(enabled: Boolean) {
        if (enabled) {
            tv2FAStatus.text = "Đã kích hoạt bảo vệ 2 lớp ✔"
            tv2FAStatus.setTextColor(0xFF00B16A.toInt())
        } else {
            tv2FAStatus.text = "Hiện đang tắt"
            tv2FAStatus.setTextColor(0xFF64748B.toInt())
        }
    }

    private fun setupListeners() {
        btnBackSecurity.setOnClickListener { finish() }

        btnForgotPasswordLink.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java).apply {
                putExtra("EXTRA_EMAIL", currentEmail)
            })
        }

        btnToggleCurrentPass.setOnClickListener {
            isCurrentPassVisible = !isCurrentPassVisible
            if (isCurrentPassVisible) {
                edtCurrentPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleCurrentPass.setColorFilter(0xFF00B16A.toInt())
            } else {
                edtCurrentPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleCurrentPass.setColorFilter(0xFF64748B.toInt())
            }
            edtCurrentPassword.setSelection(edtCurrentPassword.text.length)
        }

        btnToggleNewPassSec.setOnClickListener {
            isNewPassVisible = !isNewPassVisible
            if (isNewPassVisible) {
                edtNewPass.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnToggleNewPassSec.setColorFilter(0xFF00B16A.toInt())
            } else {
                edtNewPass.transformationMethod = PasswordTransformationMethod.getInstance()
                btnToggleNewPassSec.setColorFilter(0xFF64748B.toInt())
            }
            edtNewPass.setSelection(edtNewPass.text.length)
        }

        btnUpdatePassword.setOnClickListener {
            val current = edtCurrentPassword.text.toString().trim()
            val newPass = edtNewPass.text.toString().trim()
            val confirm = edtConfirmPass.text.toString().trim()

            if (current.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPass.length < 6) {
                Toast.makeText(this, "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPass != confirm) {
                Toast.makeText(this, "Xác nhận mật khẩu mới không khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnUpdatePassword.isEnabled = false
            lifecycleScope.launch {
                val res = AuthRepository.changePassword(this@AccountSecurityActivity, current, newPass)
                btnUpdatePassword.isEnabled = true
                res.onSuccess {
                    Toast.makeText(this@AccountSecurityActivity, "✓ Đã cập nhật mật khẩu vào CSDL!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@AccountSecurityActivity, ResetPasswordSuccessActivity::class.java).apply {
                        putExtra("EXTRA_EMAIL", currentEmail)
                    })
                    finish()
                }.onFailure { err ->
                    Toast.makeText(this@AccountSecurityActivity, err.message ?: "Mật khẩu hiện tại không đúng", Toast.LENGTH_LONG).show()
                }
            }
        }

        switch2FA.setOnCheckedChangeListener { _, isChecked ->
            if (suppress2faListener) return@setOnCheckedChangeListener
            update2faUi(isChecked)
            lifecycleScope.launch {
                AuthRepository.setTwoFactorEnabled(this@AccountSecurityActivity, isChecked)
                Toast.makeText(
                    this@AccountSecurityActivity,
                    if (isChecked) "Đã bật xác thực 2 lớp!" else "Đã tắt xác thực 2 lớp",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnLogoutChrome.setOnClickListener {
            val targetId = chromeSessionId ?: return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất thiết bị")
                .setMessage("Bạn có chắc muốn thu hồi phiên đăng nhập của thiết bị này?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    lifecycleScope.launch {
                        AuthRepository.revokeSession(this@AccountSecurityActivity, targetId)
                        Toast.makeText(this@AccountSecurityActivity, "✓ Đã đăng xuất thiết bị thành công!", Toast.LENGTH_SHORT).show()
                        loadSecurityState()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnLogoutAllOtherDevices.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất tất cả thiết bị khác")
                .setMessage("Hệ thống sẽ thu hồi toàn bộ các phiên đăng nhập khác, chỉ giữ lại thiết bị hiện tại.")
                .setPositiveButton("Xác nhận đăng xuất") { _, _ ->
                    lifecycleScope.launch {
                        AuthRepository.revokeOtherSessions(this@AccountSecurityActivity)
                        Toast.makeText(this@AccountSecurityActivity, "✓ Đã đăng xuất tất cả thiết bị khác!", Toast.LENGTH_SHORT).show()
                        loadSecurityState()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnUnlinkGoogle.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hủy liên kết tài khoản Google")
                .setMessage("Bạn có chắc muốn hủy liên kết với ${tvGoogleLinkedEmail.text}?")
                .setPositiveButton("Hủy liên kết") { _, _ ->
                    lifecycleScope.launch {
                        AuthRepository.unlinkGoogleAccount(this@AccountSecurityActivity)
                        Toast.makeText(this@AccountSecurityActivity, "✓ Đã hủy liên kết Google thành công", Toast.LENGTH_SHORT).show()
                        loadSecurityState()
                    }
                }
                .setNegativeButton("Không", null)
                .show()
        }

        btnDeleteAccount.setOnClickListener {
            val passInput = EditText(this).apply {
                hint = "Nhập mật khẩu hiện tại để xác nhận"
                transformationMethod = PasswordTransformationMethod.getInstance()
                setPadding(40, 30, 40, 30)
            }
            AlertDialog.Builder(this)
                .setTitle("⚠️ Xác nhận xóa tài khoản UniTrade")
                .setMessage("Hành động này sẽ xóa vĩnh viễn tài khoản và toàn bộ bài đăng của bạn khỏi CSDL. Nhập mật khẩu để xác nhận:")
                .setView(passInput)
                .setPositiveButton("Xóa vĩnh viễn") { _, _ ->
                    val pwd = passInput.text.toString().trim()
                    lifecycleScope.launch {
                        val res = AuthRepository.deleteAccount(this@AccountSecurityActivity, pwd)
                        res.onSuccess {
                            Toast.makeText(this@AccountSecurityActivity, "Đã xóa tài khoản khỏi hệ thống.", Toast.LENGTH_LONG).show()
                            val intent = Intent(this@AccountSecurityActivity, LoginActivity::class.java).apply {
                                putExtra(LoginActivity.EXTRA_AFTER_LOGOUT, true)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                        }.onFailure { err ->
                            Toast.makeText(this@AccountSecurityActivity, err.message ?: "Mật khẩu không đúng", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }
}

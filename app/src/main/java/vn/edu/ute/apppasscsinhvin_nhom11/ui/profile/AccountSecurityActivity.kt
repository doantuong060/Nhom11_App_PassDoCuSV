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
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.ForgotPasswordActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.ResetPasswordSuccessActivity

class AccountSecurityActivity : AppCompatActivity() {

    private lateinit var btnBackSecurity: ImageView

    // Form Đổi mật khẩu
    private lateinit var btnForgotPasswordLink: TextView
    private lateinit var edtCurrentPassword: EditText
    private lateinit var btnToggleCurrentPass: ImageView

    private lateinit var edtNewPass: EditText
    private lateinit var btnToggleNewPassSec: ImageView

    private lateinit var edtConfirmPass: EditText
    private lateinit var btnUpdatePassword: MaterialButton

    // Bảo mật nâng cao
    private lateinit var switch2FA: SwitchCompat
    private lateinit var tv2FAStatus: TextView

    // Thiết bị
    private lateinit var btnLogoutChrome: TextView
    private lateinit var btnLogoutAllOtherDevices: LinearLayout

    // Google & Xóa tài khoản
    private lateinit var btnUnlinkGoogle: TextView
    private lateinit var btnDeleteAccount: MaterialButton

    private var isCurrentPassVisible = false
    private var isNewPassVisible = false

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

        btnLogoutChrome = findViewById(R.id.btnLogoutChrome)
        btnLogoutAllOtherDevices = findViewById(R.id.btnLogoutAllOtherDevices)

        btnUnlinkGoogle = findViewById(R.id.btnUnlinkGoogle)
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount)
    }

    private fun setupListeners() {
        btnBackSecurity.setOnClickListener {
            finish()
        }

        btnForgotPasswordLink.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java).apply {
                putExtra("EXTRA_EMAIL", "minhanh@truong.udn.vn")
            }
            startActivity(intent)
        }

        // Toggle ẩn/hiện mật khẩu hiện tại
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

        // Toggle ẩn/hiện mật khẩu mới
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

        // NÚT CẬP NHẬT MẬT KHẨU -> MỞ GIAO DIỆN ĐỔI MK THÀNH CÔNG NHƯ ẢNH 3
        btnUpdatePassword.setOnClickListener {
            val current = edtCurrentPassword.text.toString().trim()
            val newPass = edtNewPass.text.toString().trim()
            val confirm = edtConfirmPass.text.toString().trim()

            if (current.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass.length < 8) {
                Toast.makeText(this, "Mật khẩu mới phải có ít nhất 8 ký tự", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPass != confirm) {
                Toast.makeText(this, "Xác nhận mật khẩu mới không khớp", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(this, "Đã cập nhật mật khẩu thành công! 🎉", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ResetPasswordSuccessActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Switch 2FA
        switch2FA.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                tv2FAStatus.text = "Đã kích hoạt bảo vệ 2 lớp ✔"
                tv2FAStatus.setTextColor(0xFF00B16A.toInt())
                Toast.makeText(this, "Đã kích hoạt xác thực 2 lớp qua email sinh viên!", Toast.LENGTH_SHORT).show()
            } else {
                tv2FAStatus.text = "Hiện đang tắt"
                tv2FAStatus.setTextColor(0xFF64748B.toInt())
                Toast.makeText(this, "Đã tắt xác thực 2 lớp", Toast.LENGTH_SHORT).show()
            }
        }

        // Đăng xuất Chrome Laptop
        btnLogoutChrome.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất thiết bị")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi Chrome trên Windows (KTX Khu A)?")
                .setPositiveButton("Đăng xuất") { _, _ ->
                    btnLogoutChrome.isEnabled = false
                    btnLogoutChrome.text = "Đã đăng xuất"
                    btnLogoutChrome.setBackgroundColor(0xFFE2E8F0.toInt())
                    btnLogoutChrome.setTextColor(0xFF64748B.toInt())
                    Toast.makeText(this, "Đã đăng xuất phiên Chrome thành công!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Đăng xuất tất cả thiết bị khác
        btnLogoutAllOtherDevices.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng xuất tất cả thiết bị khác")
                .setMessage("Hệ thống sẽ đăng xuất toàn bộ các phiên đăng nhập khác, chỉ giữ lại phiên trên Xiaomi Redmi Note 12 hiện tại.")
                .setPositiveButton("Xác nhận đăng xuất") { _, _ ->
                    Toast.makeText(this, "Đã đăng xuất tất cả các thiết bị khác thành công!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Hủy liên kết Google
        btnUnlinkGoogle.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hủy liên kết tài khoản Google")
                .setMessage("Bạn có chắc muốn hủy liên kết với email minhanh.le@gmail.com? Bạn vẫn có thể đăng nhập bằng email trường và mật khẩu.")
                .setPositiveButton("Hủy liên kết") { _, _ ->
                    Toast.makeText(this, "Đã hủy liên kết Google thành công", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Không", null)
                .show()
        }

        // Xóa tài khoản
        btnDeleteAccount.setOnClickListener {
            val passInput = EditText(this).apply {
                hint = "Nhập mật khẩu hiện tại để xác nhận"
                transformationMethod = PasswordTransformationMethod.getInstance()
                setPadding(40, 30, 40, 30)
            }
            AlertDialog.Builder(this)
                .setTitle("⚠️ Xác nhận xóa tài khoản UniTrade")
                .setMessage("Hành động này sẽ xóa vĩnh viễn dữ liệu bài đăng, tin nhắn và huy hiệu sinh viên của bạn. Vui lòng nhập mật khẩu để tiếp tục:")
                .setView(passInput)
                .setPositiveButton("Xóa vĩnh viễn") { _, _ ->
                    Toast.makeText(this, "Yêu cầu xóa tài khoản đã được ghi nhận và đưa vào hàng đợi bảo lưu 30 ngày.", Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }
}

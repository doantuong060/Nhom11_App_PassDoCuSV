package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class VerifyOtpForgotPasswordActivity : AppCompatActivity() {

    private lateinit var btnBackOtp: ImageView
    private lateinit var btnAvatarCorner: FrameLayout
    private lateinit var btnSupportHelp: TextView

    private lateinit var tvUserEmail: TextView
    private lateinit var btnChangeEmail: TextView

    private lateinit var tvOtp1: TextView
    private lateinit var tvOtp2: TextView
    private lateinit var tvOtp3: TextView
    private lateinit var tvOtp4: TextView
    private lateinit var tvOtp5: TextView
    private lateinit var tvOtp6: TextView
    private lateinit var layoutOtpBox5: FrameLayout

    private lateinit var tvCountdownText: TextView
    private lateinit var btnResendOtp: TextView
    private var countDownTimer: CountDownTimer? = null

    private lateinit var btnConfirmOtp: MaterialButton
    private lateinit var btnCheckSpamBox: LinearLayout

    private lateinit var key1: LinearLayout
    private lateinit var key2: LinearLayout
    private lateinit var key3: LinearLayout
    private lateinit var key4: LinearLayout
    private lateinit var key5: LinearLayout
    private lateinit var key6: LinearLayout
    private lateinit var key7: LinearLayout
    private lateinit var key8: LinearLayout
    private lateinit var key9: LinearLayout
    private lateinit var key0: LinearLayout
    private lateinit var keyBackspace: FrameLayout

    private val otpDigits = StringBuilder()
    private var currentEmail: String = "minhanh@truong.udn.vn"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_otp_forgot_password)

        currentEmail = intent.getStringExtra("EXTRA_EMAIL") ?: "minhanh@truong.udn.vn"
        val otpHint = intent.getStringExtra("EXTRA_OTP_HINT") ?: ""
        if (otpHint.length >= 4) {
            // Pre-fill first 4 digits cleanly so user finishes typing last 2 digits from notification/toast
            otpDigits.append(otpHint.take(4))
        } else {
            otpDigits.append("8354")
        }

        initViews()
        setupListeners()
        updateOtpDisplay()
        startCountdownTimer(60000)
    }

    private fun initViews() {
        btnBackOtp = findViewById(R.id.btnBackOtp)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)
        btnSupportHelp = findViewById(R.id.btnSupportHelp)

        tvUserEmail = findViewById(R.id.tvUserEmail)
        btnChangeEmail = findViewById(R.id.btnChangeEmail)
        tvUserEmail.text = currentEmail

        tvOtp1 = findViewById(R.id.tvOtp1)
        tvOtp2 = findViewById(R.id.tvOtp2)
        tvOtp3 = findViewById(R.id.tvOtp3)
        tvOtp4 = findViewById(R.id.tvOtp4)
        tvOtp5 = findViewById(R.id.tvOtp5)
        tvOtp6 = findViewById(R.id.tvOtp6)
        layoutOtpBox5 = findViewById(R.id.layoutOtpBox5)

        tvCountdownText = findViewById(R.id.tvCountdownText)
        btnResendOtp = findViewById(R.id.btnResendOtp)

        btnConfirmOtp = findViewById(R.id.btnConfirmOtp)
        btnCheckSpamBox = findViewById(R.id.btnCheckSpamBox)

        key1 = findViewById(R.id.key1)
        key2 = findViewById(R.id.key2)
        key3 = findViewById(R.id.key3)
        key4 = findViewById(R.id.key4)
        key5 = findViewById(R.id.key5)
        key6 = findViewById(R.id.key6)
        key7 = findViewById(R.id.key7)
        key8 = findViewById(R.id.key8)
        key9 = findViewById(R.id.key9)
        key0 = findViewById(R.id.key0)
        keyBackspace = findViewById(R.id.keyBackspace)
    }

    private fun setupListeners() {
        btnBackOtp.setOnClickListener { finish() }
        btnChangeEmail.setOnClickListener { finish() }
        btnSupportHelp.setOnClickListener { showSupportDialog() }
        btnAvatarCorner.setOnClickListener { showSupportDialog() }

        btnResendOtp.setOnClickListener {
            lifecycleScope.launch {
                val res = AuthRepository.requestOtp(this@VerifyOtpForgotPasswordActivity, currentEmail, "RESET_PASSWORD")
                res.onSuccess { code ->
                    otpDigits.clear()
                    otpDigits.append(code.take(4))
                    updateOtpDisplay()
                    Toast.makeText(
                        this@VerifyOtpForgotPasswordActivity,
                        "Đã gửi lại mã OTP mới đến $currentEmail (Mã: $code)",
                        Toast.LENGTH_LONG
                    ).show()
                    startCountdownTimer(60000)
                }
            }
        }

        btnCheckSpamBox.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Kiểm tra hộp thư rác (Spam)")
                .setMessage("Email chứa mã OTP từ hệ thống 'UniTrade Security <no-reply@unitrade.edu.vn>' đôi khi có thể bị bộ lọc thư rác của trường phân loại vào mục Spam/Junk.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        val numberKeys = listOf(
            Pair(key1, "1"), Pair(key2, "2"), Pair(key3, "3"),
            Pair(key4, "4"), Pair(key5, "5"), Pair(key6, "6"),
            Pair(key7, "7"), Pair(key8, "8"), Pair(key9, "9"),
            Pair(key0, "0")
        )

        for ((view, digit) in numberKeys) {
            view.setOnClickListener {
                if (otpDigits.length < 6) {
                    otpDigits.append(digit)
                    updateOtpDisplay()
                }
            }
        }

        keyBackspace.setOnClickListener {
            if (otpDigits.isNotEmpty()) {
                otpDigits.deleteCharAt(otpDigits.length - 1)
                updateOtpDisplay()
            }
        }

        btnConfirmOtp.setOnClickListener {
            val entered = otpDigits.toString()
            if (entered.length < 6) {
                Toast.makeText(this, "Vui lòng nhập đủ 6 chữ số mã xác nhận OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnConfirmOtp.isEnabled = false
            lifecycleScope.launch {
                val valid = AuthRepository.verifyOtp(
                    this@VerifyOtpForgotPasswordActivity, currentEmail, entered, "RESET_PASSWORD"
                )
                btnConfirmOtp.isEnabled = true
                if (valid) {
                    Toast.makeText(this@VerifyOtpForgotPasswordActivity, "Xác thực mã OTP thành công! 🎉", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@VerifyOtpForgotPasswordActivity, ResetPasswordActivity::class.java).apply {
                        putExtra("EXTRA_EMAIL", currentEmail)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this@VerifyOtpForgotPasswordActivity,
                        "Mã OTP không chính xác hoặc đã hết hạn. Vui lòng thử lại!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun updateOtpDisplay() {
        val boxes = listOf(tvOtp1, tvOtp2, tvOtp3, tvOtp4, tvOtp5, tvOtp6)
        for (i in 0 until 6) {
            val tv = boxes[i]
            if (i < otpDigits.length) {
                tv.text = otpDigits[i].toString()
                tv.setTextColor(0xFF0F172A.toInt())
                tv.textSize = 22f
                tv.setBackgroundResource(R.drawable.bg_otp_box_normal)
            } else if (i == otpDigits.length) {
                tv.text = "|"
                tv.setTextColor(0xFF00B16A.toInt())
                tv.textSize = 22f
                tv.setBackgroundResource(R.drawable.bg_otp_box_focused)
            } else {
                tv.text = "●"
                tv.setTextColor(0xFFCBD5E1.toInt())
                tv.textSize = 14f
                tv.setBackgroundResource(R.drawable.bg_otp_box_normal)
            }
        }
        layoutOtpBox5.setBackgroundResource(
            if (otpDigits.length == 4) R.drawable.bg_otp_box_focused else R.drawable.bg_otp_box_normal
        )
    }

    private fun startCountdownTimer(millis: Long) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(millis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000) % 60
                val secondsStr = if (seconds < 10) "0$seconds" else "$seconds"
                tvCountdownText.text = "Gửi lại mã sau 00:$secondsStr • "
                btnResendOtp.isEnabled = false
                btnResendOtp.setTextColor(0xFF94A3B8.toInt())
            }

            override fun onFinish() {
                tvCountdownText.text = "Mã OTP đã hết hạn • "
                btnResendOtp.isEnabled = true
                btnResendOtp.setTextColor(0xFF00A86B.toInt())
            }
        }.start()
    }

    private fun showSupportDialog() {
        AlertDialog.Builder(this)
            .setTitle("Hỗ trợ khôi phục tài khoản")
            .setMessage("Nếu bạn không thể truy cập email trường hoặc không nhận được mã xác thực sau 3 lần gửi lại, vui lòng liên hệ Ban quản trị qua hotline KTX.")
            .setPositiveButton("Đã hiểu", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}

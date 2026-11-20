package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class StudentVerificationRejectedActivity : AppCompatActivity() {

    private lateinit var btnBackRejected: ImageView
    private lateinit var btnHelpRejected: ImageView
    private lateinit var btnResubmitVerification: MaterialButton
    private lateinit var btnContactSupportRejected: MaterialButton
    private lateinit var btnBackHomeRejected: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_verification_rejected)

        val rootView = findViewById<View>(R.id.rootVerificationRejected)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackRejected = findViewById(R.id.btnBackRejected)
        btnHelpRejected = findViewById(R.id.btnHelpRejected)
        btnResubmitVerification = findViewById(R.id.btnResubmitVerification)
        btnContactSupportRejected = findViewById(R.id.btnContactSupportRejected)
        btnBackHomeRejected = findViewById(R.id.btnBackHomeRejected)
    }

    private fun setupListeners() {
        btnBackRejected.setOnClickListener {
            finish()
        }

        btnHelpRejected.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Tiêu chuẩn duyệt thẻ sinh viên")
                .setMessage("Để hồ sơ được duyệt thành công 100%:\n\n" +
                        "1. Thẻ sinh viên phải còn hạn sử dụng.\n" +
                        "2. Ảnh chụp rõ nét 4 góc, không lóa đèn flash, thấy rõ họ tên, mã số sinh viên và hình ảnh thẻ.\n" +
                        "3. Thông tin khai báo phải trùng khớp với trường Đại học bạn đang theo học.\n\n" +
                        "Mọi thắc mắc vui lòng gửi tin nhắn đến BQT UniTrade để được hỗ trợ kiểm tra thủ công.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Chụp lại và gửi lại hồ sơ -> Mở màn hình xác minh để tải lại ảnh mới
        btnResubmitVerification.setOnClickListener {
            val intent = Intent(this, StudentVerificationActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Liên hệ hỗ trợ sinh viên
        btnContactSupportRejected.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hỗ trợ sinh viên UniTrade")
                .setMessage("Bạn có thể liên hệ trực tiếp với Ban Quản Trị qua kênh hỗ trợ trực tuyến hoặc gửi email đến hotro@unitrade.edu.vn.")
                .setPositiveButton("Gửi yêu cầu kiểm tra lại") { _, _ ->
                    Toast.makeText(this, "Yêu cầu khiếu nại đã được gửi đến BQT UniTrade!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Quay về trang chủ
        btnBackHomeRejected.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class VerificationPendingStatusActivity : AppCompatActivity() {

    private lateinit var btnBackPending: ImageView
    private lateinit var btnHelpPending: ImageView

    private lateinit var btnZoomStudentCard: LinearLayout
    private lateinit var btnContinueExplore: MaterialButton
    private lateinit var btnCancelOrUpdatePhoto: MaterialButton

    private lateinit var cardPendingHero: LinearLayout
    private lateinit var tvStatusPendingTitle: android.widget.TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_verification_pending_status)

        val rootView = findViewById<View>(R.id.rootVerificationPending)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackPending = findViewById(R.id.btnBackPending)
        btnHelpPending = findViewById(R.id.btnHelpPending)

        btnZoomStudentCard = findViewById(R.id.btnZoomStudentCard)
        btnContinueExplore = findViewById(R.id.btnContinueExplore)
        btnCancelOrUpdatePhoto = findViewById(R.id.btnCancelOrUpdatePhoto)

        cardPendingHero = findViewById(R.id.cardPendingHero)
        tvStatusPendingTitle = findViewById(R.id.tvStatusPendingTitle)
        val tvStatusPendingDesc = findViewById<TextView>(R.id.tvStatusPendingDesc)
        tvStatusPendingDesc?.text = HtmlCompat.fromHtml(
            "Yêu cầu đã gửi lúc <b>14:32 hôm nay</b> (18 phút trước). Ban quản trị thường xét duyệt trong vòng <font color='#047857'><b>tối đa 24 giờ</b></font>.",
            HtmlCompat.FROM_HTML_MODE_LEGACY
        )

        val stepAdminApproval = findViewById<LinearLayout>(R.id.stepAdminApproval)
        stepAdminApproval?.setOnClickListener {
            Toast.makeText(this, "Hồ sơ của bạn đã được Admin phê duyệt thành công! 🎉", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, StudentVerifiedSuccessActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupListeners() {
        // Bấm vào chữ "Hồ sơ đang chờ phê duyệt" hoặc thẻ Hero trạng thái -> Chuyển sang màn hình Đã xác minh thành công!
        val openVerifiedSuccess = {
            Toast.makeText(this, "Hồ sơ của bạn đã được Admin phê duyệt thành công! 🎉", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, StudentVerifiedSuccessActivity::class.java)
            startActivity(intent)
        }
        cardPendingHero.setOnClickListener { openVerifiedSuccess() }
        tvStatusPendingTitle.setOnClickListener { openVerifiedSuccess() }
        btnBackPending.setOnClickListener {
            finish()
        }

        btnHelpPending.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Quy trình phê duyệt hồ sơ")
                .setMessage("Hồ sơ thẻ sinh viên của bạn trải qua 3 giai đoạn:\n1. Tiếp nhận hồ sơ: Tải ảnh thẻ sinh viên lên hệ thống.\n2. Đối soát tự động: Quét OCR nhận diện MSSV và trường ĐH KHXH&NV (ĐHQG-HCM).\n3. Ban kiểm duyệt xác thực: Kiểm tra niên khóa K2020-2024 và cấp Huy hiệu Verified xanh lá trong vòng 24 giờ.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnZoomStudentCard.setOnClickListener {
            val zoomView = ImageView(this).apply {
                setImageResource(R.drawable.img_student_card_submitted)
                scaleType = ImageView.ScaleType.FIT_CENTER
                adjustViewBounds = true
                setPadding(16, 16, 16, 16)
            }
            AlertDialog.Builder(this)
                .setTitle("Bản chụp thẻ sinh viên Nguyễn Thị Lan Anh")
                .setView(zoomView)
                .setPositiveButton("Đóng", null)
                .show()
        }

        // Bấm tiếp tục khám phá chợ sinh viên -> Về Trang chủ (MainActivity)
        btnContinueExplore.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        // Hủy yêu cầu hoặc cập nhật ảnh mới
        btnCancelOrUpdatePhoto.setOnClickListener {
            val options = arrayOf(
                "Cập nhật lại ảnh chụp thẻ mới",
                "Xem trạng thái hồ sơ bị từ chối (Mô phỏng)",
                "Hủy yêu cầu xét duyệt hồ sơ này"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn hồ sơ")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            Toast.makeText(this, "Quay lại màn hình chụp lại thẻ sinh viên...", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this, StudentVerificationActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                        1 -> {
                            val intent = Intent(this, StudentVerificationRejectedActivity::class.java)
                            startActivity(intent)
                        }
                        else -> {
                            AlertDialog.Builder(this)
                                .setTitle("Xác nhận hủy yêu cầu")
                                .setMessage("Bạn có chắc chắn muốn hủy yêu cầu xác minh sinh viên #UN-241088?")
                                .setPositiveButton("Xác nhận hủy") { _, _ ->
                                    Toast.makeText(this, "Đã hủy yêu cầu xét duyệt hồ sơ thành công!", Toast.LENGTH_SHORT).show()
                                    finish()
                                }
                                .setNegativeButton("Không", null)
                                .show()
                        }
                    }
                }
                .show()
        }
    }
}

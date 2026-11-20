package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityComboSubmittedSuccessBinding

/**
 * Đã gửi duyệt combo
 * - Minh họa thành công dấu check xanh
 * - Trạng thái: Chờ duyệt (5 - 15 phút)
 * - Tóm tắt thông tin combo (Giá 250k, tiết kiệm 90k, trường ĐHBK Đà Nẵng)
 * - Nút 1 / Thẻ combo: Mở màn hình Chi tiết combo (ComboDetailActiveActivity)
 * - Nút 2: Về trang chủ (MainActivity)
 */
class ComboSubmittedSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComboSubmittedSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityComboSubmittedSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupButtons()
    }

    private fun setupButtons() {
        val openComboDetailAction = {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        // Chạm vào thẻ tóm tắt thông tin combo -> Mở xem Chi tiết combo
        binding.cardComboSummary.setOnClickListener {
            openComboDetailAction()
        }

        // Nút 1: Xem combo của tôi -> Mở Chi tiết combo
        binding.btnViewMyCombo.setOnClickListener {
            openComboDetailAction()
        }

        // Nút 2: Về trang chủ
        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        // Xử lý nút back cử chỉ / vật lý -> Về trang chủ
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@ComboSubmittedSuccessActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
                finish()
            }
        })
    }
}

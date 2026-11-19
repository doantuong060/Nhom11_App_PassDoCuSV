package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityComboSubmittedSuccessBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

/**
 * Đã gửi duyệt combo (Figma Frame "Đã gửi duyệt combo")
 * - Minh họa thành công dấu check xanh
 * - Trạng thái: Chờ duyệt (5 - 15 phút)
 * - Tóm tắt thông tin combo (Giá 250k, tiết kiệm 90k, trường ĐHBK Đà Nẵng)
 * - Lưu ý hướng dẫn hiển thị bài đăng
 * - Nút 1: Xem combo của tôi -> Chuyển đến Quản lý bài đăng (MyListingsActivity)
 * - Nút 2: Về trang chủ -> Trở về MainActivity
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
        // Nút 1: Xem combo của tôi
        binding.btnViewMyCombo.setOnClickListener {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity::class.java).apply {
                putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity.EXTRA_TARGET_TAB, 1)
            }
            startActivity(intent)
            finish()
        }

        // Nút 2: Về trang chủ
        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }
}

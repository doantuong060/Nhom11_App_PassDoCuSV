package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityCreateComboStep3Binding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

/**
 * Tạo combo - Bước 3/3: Xem trước
 * Thiết kế chuẩn 100% Figma (Chế độ xem trước của người mua):
 * - Stepper tiến trình hoàn thành cả 3 bước
 * - Banner thông báo kiểm duyệt bài đăng bởi AI hoặc BQT sinh viên
 * - Card Hero lớn với ảnh thật, giá ưu đãi 250k (gốc 340k), huy hiệu tiết kiệm 90k
 * - Danh sách chi tiết 3 món trong gói (kèm tag tình trạng và ghi chú Không bán lẻ)
 * - Mô tả thực tế từ người bán
 * - Điểm hẹn an toàn đã chọn (Căng tin KTX, Thư viện) + Lưu ý không cọc
 * - Card thông tin người bán kèm uy tín 4.9 sao
 * - 2 Nút thao tác Prototype: Sửa thông tin & Gửi duyệt combo
 */
class CreateComboStep3Activity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateComboStep3Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCreateComboStep3Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupHeroInteractions()
        setupBottomActions()
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSaveDraft.setOnClickListener {
            Toast.makeText(this, "💾 Đã lưu nháp Combo vào tài khoản!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHeroInteractions() {
        binding.cardComboHero.setOnClickListener {
            Toast.makeText(this, "🔍 Chế độ xem trước ảnh bìa combo", Toast.LENGTH_SHORT).show()
        }

        binding.layoutSellerAvatar.setOnClickListener {
            Toast.makeText(this, "👤 Hồ sơ sinh viên: Lê Minh Anh (4.9 ★)", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBottomActions() {
        // Nút Sửa thông tin: quay lại Bước 2
        binding.btnEditInfo.setOnClickListener {
            finish()
        }

        // Nút Gửi duyệt combo: Chuyển sang màn hình Đã gửi duyệt combo
        binding.btnSubmitCombo.setOnClickListener {
            CreateComboStep1Activity.instance?.finish()
            CreateComboStep2Activity.instance?.finish()
            val intent = Intent(this, ComboSubmittedSuccessActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun showSubmissionSuccessDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("🎉 Đã gửi duyệt combo!")
        builder.setMessage(
            "Bài đăng '${binding.tvComboHeroTitle.text}' đã được gửi đến ban quản trị.\n\n" +
            "Hệ thống sẽ phê duyệt tự động trong 5-10 phút. Bạn có thể theo dõi trong Quản lý bài đăng."
        )
        builder.setCancelable(false)

        builder.setPositiveButton("Về trang chủ") { dialog, _ ->
            dialog.dismiss()
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }

        builder.setNegativeButton("Quản lý bài đăng") { dialog, _ ->
            dialog.dismiss()
            val intent = Intent(this, MyListingsActivity::class.java)
            startActivity(intent)
            finish()
        }

        builder.show()
    }
}

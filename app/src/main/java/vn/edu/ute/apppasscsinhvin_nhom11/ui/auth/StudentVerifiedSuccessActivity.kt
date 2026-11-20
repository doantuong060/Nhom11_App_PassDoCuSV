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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

class StudentVerifiedSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackVerified: ImageView
    private lateinit var btnHelpVerified: ImageView
    private lateinit var btnTopProfileAvatar: FrameLayout
    private lateinit var cardStudentMembership: LinearLayout

    private lateinit var btnPostFirstItem: MaterialButton
    private lateinit var btnViewMyProfile: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_student_verified_success)

        val rootView = findViewById<View>(R.id.rootStudentVerifiedSuccess)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackVerified = findViewById(R.id.btnBackVerified)
        btnHelpVerified = findViewById(R.id.btnHelpVerified)
        btnTopProfileAvatar = findViewById(R.id.btnTopProfileAvatar)
        cardStudentMembership = findViewById(R.id.cardStudentMembership)

        btnPostFirstItem = findViewById(R.id.btnPostFirstItem)
        btnViewMyProfile = findViewById(R.id.btnViewMyProfile)
    }

    private fun setupListeners() {
        btnBackVerified.setOnClickListener {
            finish()
        }

        btnHelpVerified.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đặc quyền sinh viên chính thức 🎓")
                .setMessage("Tài khoản của bạn đã được kiểm duyệt bởi Ban quản trị UniTrade và Nhà trường.\n\n" +
                        "• Đăng bán tự do đồ dùng, sách vở, thiết bị học tập.\n" +
                        "• Huy hiệu Verified giúp người mua tin tưởng và giao dịch nhanh chóng.\n" +
                        "• Hệ thống gợi ý điểm hẹn an toàn tại khuôn viên ĐH Bách khoa ĐN.")
                .setPositiveButton("Tuyệt vời!", null)
                .show()
        }

        // Bấm vào avatar hoặc thẻ kỹ thuật số để xem thẻ chi tiết
        val openCardDialog = {
            AlertDialog.Builder(this)
                .setTitle("Thẻ sinh viên kỹ thuật số")
                .setMessage("Thành viên UniTrade: Lê Minh Anh\nMã định danh: DUT-2113456\nKhoa Công nghệ Thông tin\nĐại học Bách khoa – ĐH Đà Nẵng\n\nTrạng thái: ĐÃ XÁC MINH CHÍNH THỨC ✔")
                .setPositiveButton("Đóng", null)
                .show()
        }
        btnTopProfileAvatar.setOnClickListener { openCardDialog() }
        cardStudentMembership.setOnClickListener { openCardDialog() }

        // Bấm nút Đăng bán món đồ đầu tiên -> Mở Bảng chọn hình thức đăng tin (Đã xác minh)
        btnPostFirstItem.setOnClickListener {
            val bottomSheet = vn.edu.ute.apppasscsinhvin_nhom11.ui.post.ChoosePostTypeBottomSheetFragment.newInstance(isVerified = true)
            bottomSheet.onPostSingleSelected = {
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("EXTRA_TARGET_TAB", R.id.nav_sell)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
            }
            bottomSheet.onPostComboSelected = {
                val intent = Intent(this, CreateComboStep1Activity::class.java)
                startActivity(intent)
            }
            bottomSheet.onPostBuyerRequestSelected = {
                val intent = Intent(this, PostBuyDemandActivity::class.java)
                startActivity(intent)
            }
            bottomSheet.show(supportFragmentManager, vn.edu.ute.apppasscsinhvin_nhom11.ui.post.ChoosePostTypeBottomSheetFragment.TAG)
        }

        // Bấm nút Xem hồ sơ của tôi -> Mở thẳng màn hình Hồ sơ cá nhân (Profile)
        btnViewMyProfile.setOnClickListener {
            Toast.makeText(this, "Đang mở Hồ sơ cá nhân của Lê Minh Anh...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("EXTRA_TARGET_TAB", R.id.nav_profile)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}

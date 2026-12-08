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
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.post.ChoosePostTypeBottomSheetFragment

class StudentVerifiedSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackVerified: ImageView
    private lateinit var btnHelpVerified: ImageView
    private lateinit var btnTopProfileAvatar: FrameLayout
    private lateinit var cardStudentMembership: LinearLayout

    private lateinit var btnPostFirstItem: MaterialButton
    private lateinit var btnViewMyProfile: MaterialButton

    private lateinit var tvVerifiedSchoolTag: TextView
    private lateinit var ivVerifiedCardAvatar: ShapeableImageView
    private lateinit var tvVerifiedMemberName: TextView
    private lateinit var tvVerifiedFacultySchool: TextView
    private lateinit var tvVerifiedUniTradeCode: TextView

    private var memberSummaryMsg = ""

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
        bindMemberCard()
        setupListeners()
    }

    private fun initViews() {
        btnBackVerified = findViewById(R.id.btnBackVerified)
        btnHelpVerified = findViewById(R.id.btnHelpVerified)
        btnTopProfileAvatar = findViewById(R.id.btnTopProfileAvatar)
        cardStudentMembership = findViewById(R.id.cardStudentMembership)

        btnPostFirstItem = findViewById(R.id.btnPostFirstItem)
        btnViewMyProfile = findViewById(R.id.btnViewMyProfile)

        tvVerifiedSchoolTag = findViewById(R.id.tvVerifiedSchoolTag)
        ivVerifiedCardAvatar = findViewById(R.id.ivVerifiedCardAvatar)
        tvVerifiedMemberName = findViewById(R.id.tvVerifiedMemberName)
        tvVerifiedFacultySchool = findViewById(R.id.tvVerifiedFacultySchool)
        tvVerifiedUniTradeCode = findViewById(R.id.tvVerifiedUniTradeCode)
    }

    private fun bindMemberCard() {
        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@StudentVerifiedSuccessActivity) ?: return@launch
            tvVerifiedSchoolTag.text = user.university
            DrawableResolver.bindImage(ivVerifiedCardAvatar, user.avatarResName, user.avatarUri, R.drawable.img_avatar_le_minh_anh)
            tvVerifiedMemberName.text = user.fullName
            tvVerifiedFacultySchool.text = "${user.faculty}\n${user.university}"
            val prefix = when (user.campusId) {
                "campus_ute" -> "UTE"
                "campus_due" -> "DUE"
                "campus_vku" -> "VKU"
                else -> "DUT"
            }
            val code = "$prefix-${user.studentId}"
            tvVerifiedUniTradeCode.text = code
            memberSummaryMsg =
                "Thành viên UniTrade: ${user.fullName}\nMã định danh: $code\n${user.faculty}\n${user.university}\n\nTrạng thái: ĐÃ XÁC MINH CHÍNH THỨC ✔"
        }
    }

    private fun setupListeners() {
        btnBackVerified.setOnClickListener { finish() }

        btnHelpVerified.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đặc quyền sinh viên chính thức 🎓")
                .setMessage(
                    "Tài khoản của bạn đã được kiểm duyệt bởi Ban quản trị UniTrade.\n\n" +
                        "• Đăng bán tự do đồ dùng, sách vở, thiết bị học tập.\n" +
                        "• Huy hiệu Verified giúp người mua tin tưởng và giao dịch nhanh chóng."
                )
                .setPositiveButton("Tuyệt vời!", null)
                .show()
        }

        val openCardDialog = {
            AlertDialog.Builder(this)
                .setTitle("Thẻ sinh viên kỹ thuật số")
                .setMessage(memberSummaryMsg.ifBlank { "Thẻ thành viên đã xác minh UniTrade ✔" })
                .setPositiveButton("Đóng", null)
                .show()
        }
        btnTopProfileAvatar.setOnClickListener { openCardDialog() }
        cardStudentMembership.setOnClickListener { openCardDialog() }

        btnPostFirstItem.setOnClickListener {
            val bottomSheet = ChoosePostTypeBottomSheetFragment.newInstance(isVerified = true)
            bottomSheet.onPostSingleSelected = {
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("EXTRA_TARGET_TAB", R.id.nav_sell)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
            }
            bottomSheet.onPostComboSelected = {
                startActivity(Intent(this, CreateComboStep1Activity::class.java))
            }
            bottomSheet.onPostBuyerRequestSelected = {
                startActivity(Intent(this, PostBuyDemandActivity::class.java))
            }
            bottomSheet.show(supportFragmentManager, ChoosePostTypeBottomSheetFragment.TAG)
        }

        btnViewMyProfile.setOnClickListener {
            Toast.makeText(this, "Đang mở Hồ sơ cá nhân...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("EXTRA_TARGET_TAB", R.id.nav_profile)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}

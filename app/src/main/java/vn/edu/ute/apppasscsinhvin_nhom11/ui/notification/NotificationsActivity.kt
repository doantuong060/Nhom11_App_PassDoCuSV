package vn.edu.ute.apppasscsinhvin_nhom11.ui.notification

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerifiedSuccessActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class NotificationsActivity : AppCompatActivity() {

    private lateinit var btnBackNotify: ImageView
    private lateinit var btnMarkAllRead: TextView
    private lateinit var btnSettings: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    // Filter Chips
    private lateinit var chipFilterAll: TextView
    private lateinit var chipFilterTrade: TextView
    private lateinit var chipFilterListings: TextView
    private lateinit var chipFilterSystem: TextView
    private lateinit var chipFilterAlerts: TextView

    private lateinit var tvTodayCount: TextView

    // 8 Thẻ thông báo
    private lateinit var cardNotify1: LinearLayout
    private lateinit var dotUnread1: View
    private lateinit var btnConfirmAppointment: MaterialButton
    private lateinit var btnViewAppointmentDetail: MaterialButton

    private lateinit var cardNotify2: LinearLayout
    private lateinit var dotUnread2: View

    private lateinit var cardNotify3: LinearLayout

    private lateinit var cardNotify4: LinearLayout
    private lateinit var btnFixListingNow: TextView

    private lateinit var cardNotify5: LinearLayout

    private lateinit var cardNotify6: LinearLayout
    private lateinit var tvOldPrice6: TextView

    private lateinit var cardNotify7: LinearLayout
    private lateinit var btnViewCampusRules: TextView

    private lateinit var cardNotify8: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        val rootView = findViewById<View>(R.id.rootNotifications)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackNotify = findViewById(R.id.btnBackNotify)
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead)
        btnSettings = findViewById(R.id.btnSettings)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        chipFilterAll = findViewById(R.id.chipFilterAll)
        chipFilterTrade = findViewById(R.id.chipFilterTrade)
        chipFilterListings = findViewById(R.id.chipFilterListings)
        chipFilterSystem = findViewById(R.id.chipFilterSystem)
        chipFilterAlerts = findViewById(R.id.chipFilterAlerts)

        tvTodayCount = findViewById(R.id.tvTodayCount)

        cardNotify1 = findViewById(R.id.cardNotify1)
        dotUnread1 = findViewById(R.id.dotUnread1)
        btnConfirmAppointment = findViewById(R.id.btnConfirmAppointment)
        btnViewAppointmentDetail = findViewById(R.id.btnViewAppointmentDetail)

        cardNotify2 = findViewById(R.id.cardNotify2)
        dotUnread2 = findViewById(R.id.dotUnread2)

        cardNotify3 = findViewById(R.id.cardNotify3)

        cardNotify4 = findViewById(R.id.cardNotify4)
        btnFixListingNow = findViewById(R.id.btnFixListingNow)

        cardNotify5 = findViewById(R.id.cardNotify5)

        cardNotify6 = findViewById(R.id.cardNotify6)
        tvOldPrice6 = findViewById(R.id.tvOldPrice6)
        tvOldPrice6.paintFlags = tvOldPrice6.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        cardNotify7 = findViewById(R.id.cardNotify7)
        btnViewCampusRules = findViewById(R.id.btnViewCampusRules)

        cardNotify8 = findViewById(R.id.cardNotify8)
    }

    private fun setupListeners() {
        btnBackNotify.setOnClickListener {
            finish()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hồ sơ tài khoản")
                .setMessage("Lê Minh Anh - Đại học Bách khoa ĐN\nBạn hiện có 8 thông báo trong hệ thống.")
                .setPositiveButton("Đóng", null)
                .show()
        }

        // Đánh dấu đã đọc tất cả
        btnMarkAllRead.setOnClickListener {
            dotUnread1.visibility = View.GONE
            dotUnread2.visibility = View.GONE
            tvTodayCount.text = "0 tin mới"
            Toast.makeText(this, "Đã đánh dấu tất cả thông báo là đã đọc ✔", Toast.LENGTH_SHORT).show()
        }

        // Cài đặt thông báo & cảnh báo
        btnSettings.setOnClickListener {
            showNotificationSettingsBottomSheet()
        }

        // Lọc thông báo
        setupFilterChips()

        // Thẻ 1: Lịch hẹn giao dịch
        btnConfirmAppointment.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xác nhận lịch hẹn giao dịch 📅")
                .setMessage("Bạn đồng ý hẹn gặp Trần Hoàng Nam lúc 16:00 hôm nay tại Sảnh KTX Khu A để trao đổi Giáo trình Giải tích 1 & 2?")
                .setPositiveButton("Đồng ý hẹn") { _, _ ->
                    btnConfirmAppointment.isEnabled = false
                    btnConfirmAppointment.text = "Đã xác nhận hẹn ✔"
                    btnConfirmAppointment.setBackgroundColor(Color.parseColor("#047857"))
                    Toast.makeText(this, "Đã xác nhận cuộc hẹn lúc 16:00 thành công!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hẹn giờ khác", null)
                .show()
        }

        btnViewAppointmentDetail.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_TITLE", "Giáo trình Giải tích 1 & 2 (Bách Khoa)")
                putExtra("PRODUCT_PRICE", "45.000 đ")
            }
            startActivity(intent)
        }

        // Thẻ 2: Tin nhắn mới -> Mở chat với Trần Hoàng Nam
        cardNotify2.setOnClickListener {
            dotUnread2.visibility = View.GONE
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra(DirectChatActivity.EXTRA_SELLER_NAME, "Trần Hoàng Nam")
                putExtra(DirectChatActivity.EXTRA_SELLER_AVATAR, R.drawable.img_detail_seller_avatar)
                putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, "Giáo trình Giải tích 1 & 2 (Bách Khoa)")
                putExtra("EXTRA_LATEST_MESSAGE", "Ok bạn nhé, mình đang soạn sách mang xuống đây.")
                putExtra("EXTRA_LOCATION", "Sảnh KTX Khu A, ĐH Bách Khoa")
            }
            startActivity(intent)
        }

        // Thẻ 3: Tin đăng đã lên sàn Campus
        cardNotify3.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_TITLE", "Giáo trình Giải tích 1 & 2")
                putExtra("PRODUCT_PRICE", "100.000 đ")
            }
            startActivity(intent)
        }

        // Thẻ 4: Yêu cầu sửa tin đăng -> Mở màn hình Sửa tin đăng
        val openFixListing = {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.EditListingActivity::class.java)
            startActivity(intent)
        }
        cardNotify4.setOnClickListener { openFixListing() }
        btnFixListingNow.setOnClickListener { openFixListing() }

        // Thẻ 5: Xác minh sinh viên thành công -> Mở màn hình Thẻ sinh viên đã xác minh
        cardNotify5.setOnClickListener {
            val intent = Intent(this, StudentVerifiedSuccessActivity::class.java)
            startActivity(intent)
        }
        cardNotify5.setOnLongClickListener {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationRejectedActivity::class.java)
            startActivity(intent)
            true
        }

        // Thẻ 6: Sản phẩm yêu thích giảm giá -> Xem Casio fx-580
        cardNotify6.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_TITLE", "Máy tính Casio fx-580VN X")
                putExtra("PRODUCT_PRICE", "380.000 đ")
            }
            startActivity(intent)
        }

        // Thẻ 7: Cảnh báo vi phạm quy chế KTX
        val openRules = {
            AlertDialog.Builder(this)
                .setTitle("Quy chế kiểm duyệt Campus & KTX")
                .setMessage("Nội quy cộng đồng UniTrade:\n\n1. Nghiêm cấm mua bán đề thi, tài liệu mật hoặc tài liệu vi phạm bản quyền.\n2. Cấm giao dịch vật sắc nhọn, thiết bị điện quá công suất quy định KTX.\n3. Các tài khoản vi phạm lần đầu sẽ bị nhắc nhở, tái phạm sẽ tạm khóa 7 ngày.")
                .setPositiveButton("Đã hiểu và cam kết tuân thủ", null)
                .show()
        }
        cardNotify7.setOnClickListener { openRules() }
        btnViewCampusRules.setOnClickListener { openRules() }

        // Thẻ 8: Đánh giá 5 sao từ bạn học
        cardNotify8.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đánh giá uy tín từ bạn học ⭐")
                .setMessage("Người đánh giá: Lê Minh Thảo (K66 - ĐH Bách khoa)\nNội dung: 'Giao dịch nhanh, sách Giải tích và Đại số còn rất mới, bạn rất nhiệt tình! 5 sao.'\n\nĐiểm uy tín Campus của bạn: 98/100 (+10 điểm).")
                .setPositiveButton("Đóng", null)
                .show()
        }
    }

    private fun setupFilterChips() {
        val chips = listOf(chipFilterAll, chipFilterTrade, chipFilterListings, chipFilterSystem, chipFilterAlerts)

        fun selectChip(selected: TextView) {
            for (chip in chips) {
                if (chip == selected) {
                    chip.setBackgroundResource(R.drawable.bg_badge_gift_pill)
                    chip.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#00B16A"))
                    chip.setTextColor(Color.WHITE)
                    chip.setTypeface(null, android.graphics.Typeface.BOLD)
                } else {
                    chip.setBackgroundResource(R.drawable.bg_badge_gift_pill)
                    chip.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EFF6FF"))
                    chip.setTextColor(Color.parseColor("#334155"))
                    chip.setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            }
        }

        chipFilterAll.setOnClickListener {
            selectChip(chipFilterAll)
            showAllCards(true)
        }

        chipFilterTrade.setOnClickListener {
            selectChip(chipFilterTrade)
            cardNotify1.visibility = View.VISIBLE
            cardNotify2.visibility = View.VISIBLE
            cardNotify3.visibility = View.GONE
            cardNotify4.visibility = View.GONE
            cardNotify5.visibility = View.GONE
            cardNotify6.visibility = View.GONE
            cardNotify7.visibility = View.GONE
            cardNotify8.visibility = View.GONE
        }

        chipFilterListings.setOnClickListener {
            selectChip(chipFilterListings)
            cardNotify1.visibility = View.GONE
            cardNotify2.visibility = View.GONE
            cardNotify3.visibility = View.VISIBLE
            cardNotify4.visibility = View.VISIBLE
            cardNotify5.visibility = View.GONE
            cardNotify6.visibility = View.GONE
            cardNotify7.visibility = View.GONE
            cardNotify8.visibility = View.GONE
        }

        chipFilterSystem.setOnClickListener {
            selectChip(chipFilterSystem)
            cardNotify1.visibility = View.GONE
            cardNotify2.visibility = View.GONE
            cardNotify3.visibility = View.GONE
            cardNotify4.visibility = View.GONE
            cardNotify5.visibility = View.VISIBLE
            cardNotify6.visibility = View.GONE
            cardNotify7.visibility = View.GONE
            cardNotify8.visibility = View.VISIBLE
        }

        chipFilterAlerts.setOnClickListener {
            selectChip(chipFilterAlerts)
            cardNotify1.visibility = View.GONE
            cardNotify2.visibility = View.GONE
            cardNotify3.visibility = View.GONE
            cardNotify4.visibility = View.VISIBLE
            cardNotify5.visibility = View.GONE
            cardNotify6.visibility = View.GONE
            cardNotify7.visibility = View.VISIBLE
            cardNotify8.visibility = View.GONE
        }
    }

    private fun showAllCards(visible: Boolean) {
        val vis = if (visible) View.VISIBLE else View.GONE
        cardNotify1.visibility = vis
        cardNotify2.visibility = vis
        cardNotify3.visibility = vis
        cardNotify4.visibility = vis
        cardNotify5.visibility = vis
        cardNotify6.visibility = vis
        cardNotify7.visibility = vis
        cardNotify8.visibility = vis
    }

    private fun showNotificationSettingsBottomSheet() {
        val bottomSheet = layoutInflater.inflate(R.layout.bottom_sheet_notification_settings, null)
        val dialog = BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme)
        dialog.setContentView(bottomSheet)

        bottomSheet.findViewById<ImageView>(R.id.btnCloseSettings)?.setOnClickListener {
            dialog.dismiss()
        }

        bottomSheet.findViewById<MaterialButton>(R.id.btnSaveConfig)?.setOnClickListener {
            Toast.makeText(this, "Đã lưu cài đặt thông báo & cảnh báo KTX thành công!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }
}

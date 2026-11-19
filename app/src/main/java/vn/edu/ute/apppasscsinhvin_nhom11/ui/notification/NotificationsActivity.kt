package vn.edu.ute.apppasscsinhvin_nhom11.ui.notification

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchActivity

class NotificationsActivity : AppCompatActivity() {

    private lateinit var btnSearch: ImageView
    private lateinit var btnProfile: ImageView

    private lateinit var btnTabChat: LinearLayout
    private lateinit var btnTabNotifications: LinearLayout
    private lateinit var tvUnreadCountBadge: TextView

    private lateinit var btnCampusSelector: TextView
    private lateinit var btnMarkAllRead: LinearLayout
    private lateinit var btnSettings: ImageView

    private lateinit var chipFilterAll: LinearLayout
    private lateinit var chipFilterMatching: LinearLayout
    private lateinit var chipFilterDiscount: LinearLayout
    private lateinit var chipFilterApproval: LinearLayout

    private lateinit var tvTodayNewCount: TextView
    private lateinit var cardNotifyItem1: LinearLayout
    private lateinit var dotUnreadItem1: View
    private lateinit var btnItem1View: TextView
    private lateinit var btnItem1Chat: MaterialButton

    private lateinit var cardNotifyItem2: LinearLayout
    private lateinit var dotUnreadItem2: View
    private lateinit var btnItem2View: TextView
    private lateinit var btnItem2Chat: MaterialButton

    private lateinit var cardNotifyItem3: LinearLayout
    private lateinit var tvOldPriceItem3: TextView
    private lateinit var btnItem3View: TextView

    private lateinit var cardNotifyItem4: LinearLayout
    private lateinit var cardNotifyItem5: LinearLayout
    private lateinit var btnItem5Fix: TextView

    private lateinit var cardNotifyItem6: LinearLayout
    private lateinit var btnItem6Renew: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnSearch = findViewById(R.id.btnSearch)
        btnProfile = findViewById(R.id.btnProfile)

        btnTabChat = findViewById(R.id.btnTabChat)
        btnTabNotifications = findViewById(R.id.btnTabNotifications)
        tvUnreadCountBadge = findViewById(R.id.tvUnreadCountBadge)

        btnCampusSelector = findViewById(R.id.btnCampusSelector)
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead)
        btnSettings = findViewById(R.id.btnSettings)

        chipFilterAll = findViewById(R.id.chipFilterAll)
        chipFilterMatching = findViewById(R.id.chipFilterMatching)
        chipFilterDiscount = findViewById(R.id.chipFilterDiscount)
        chipFilterApproval = findViewById(R.id.chipFilterApproval)

        tvTodayNewCount = findViewById(R.id.tvTodayNewCount)
        cardNotifyItem1 = findViewById(R.id.cardNotifyItem1)
        dotUnreadItem1 = findViewById(R.id.dotUnreadItem1)
        btnItem1View = findViewById(R.id.btnItem1View)
        btnItem1Chat = findViewById(R.id.btnItem1Chat)

        cardNotifyItem2 = findViewById(R.id.cardNotifyItem2)
        dotUnreadItem2 = findViewById(R.id.dotUnreadItem2)
        btnItem2View = findViewById(R.id.btnItem2View)
        btnItem2Chat = findViewById(R.id.btnItem2Chat)

        cardNotifyItem3 = findViewById(R.id.cardNotifyItem3)
        tvOldPriceItem3 = findViewById(R.id.tvOldPriceItem3)
        tvOldPriceItem3.paintFlags = tvOldPriceItem3.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        btnItem3View = findViewById(R.id.btnItem3View)

        cardNotifyItem4 = findViewById(R.id.cardNotifyItem4)
        cardNotifyItem5 = findViewById(R.id.cardNotifyItem5)
        btnItem5Fix = findViewById(R.id.btnItem5Fix)

        cardNotifyItem6 = findViewById(R.id.cardNotifyItem6)
        btnItem6Renew = findViewById(R.id.btnItem6Renew)
    }

    private fun setupListeners() {
        btnSearch.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        btnProfile.setOnClickListener {
            Toast.makeText(this, "Mở trang hồ sơ sinh viên...", Toast.LENGTH_SHORT).show()
        }

        btnTabChat.setOnClickListener {
            Toast.makeText(this, "Chuyển sang tab Tin nhắn", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnCampusSelector.setOnClickListener {
            val campuses = arrayOf("ĐH Đà Nẵng (Tất cả)", "ĐH Bách Khoa", "ĐH Sư Phạm", "ĐH Kinh Tế", "ĐH Ngoại Ngữ", "ĐH CNTT & TT Việt - Hàn")
            AlertDialog.Builder(this)
                .setTitle("Chọn khu vực / trường đại học")
                .setItems(campuses) { _, which ->
                    btnCampusSelector.text = campuses[which]
                    Toast.makeText(this, "Đã lọc thông báo theo: ${campuses[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        btnMarkAllRead.setOnClickListener {
            dotUnreadItem1.visibility = View.GONE
            dotUnreadItem2.visibility = View.GONE
            tvUnreadCountBadge.visibility = View.GONE
            tvTodayNewCount.text = "0 thông báo mới"
            Toast.makeText(this, "✓ Đã đánh dấu tất cả thông báo là đã đọc!", Toast.LENGTH_SHORT).show()
        }

        btnSettings.setOnClickListener {
            val settingsSheet = NotificationSettingsBottomSheetFragment.newInstance()
            settingsSheet.show(supportFragmentManager, NotificationSettingsBottomSheetFragment.TAG)
        }

        // Setup filter chips
        setupFilterChips()

        // ITEM 1: Có món phù hợp
        btnItem1View.setOnClickListener {
            dotUnreadItem1.visibility = View.GONE
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_TITLE, "Giáo trình Giải tích 1")
                putExtra(ProductDetailActivity.EXTRA_PRICE, 70000L)
            }
            startActivity(intent)
        }

        btnItem1Chat.setOnClickListener {
            dotUnreadItem1.visibility = View.GONE
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("extra_seller_name", "Trần Hoàng Nam")
                putExtra("extra_product_title", "Giáo trình Giải tích 1")
            }
            startActivity(intent)
        }

        // ITEM 2: Combo phù hợp
        btnItem2View.setOnClickListener {
            dotUnreadItem2.visibility = View.GONE
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        btnItem2Chat.setOnClickListener {
            dotUnreadItem2.visibility = View.GONE
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("extra_seller_name", "Lê Đức Trọng")
                putExtra("extra_product_title", "Combo 3 món phù hợp nhu cầu Ghế gấp")
            }
            startActivity(intent)
        }

        // ITEM 3: Giảm giá
        btnItem3View.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_TITLE, "Máy tính Casio fx-580VN X")
                putExtra(ProductDetailActivity.EXTRA_PRICE, 290000L)
                putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, 350000L)
            }
            startActivity(intent)
        }

        // ITEM 4: Combo đã được duyệt
        cardNotifyItem4.setOnClickListener {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        // ITEM 5: Cần sửa bài
        btnItem5Fix.setOnClickListener {
            val intent = Intent(this, CreateComboStep1Activity::class.java)
            startActivity(intent)
        }

        // ITEM 6: Gia hạn nhu cầu
        btnItem6Renew.setOnClickListener {
            btnItem6Renew.text = "✓ Đã gia hạn 14 ngày"
            btnItem6Renew.isEnabled = false
            btnItem6Renew.alpha = 0.7f
            Toast.makeText(this, "✓ Đã gia hạn thêm 14 ngày cho nhu cầu \"Giáo trình Đại số tuyến tính\"!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupFilterChips() {
        chipFilterAll.setOnClickListener {
            updateChipSelection(chipFilterAll)
            showAllCards()
        }

        chipFilterMatching.setOnClickListener {
            updateChipSelection(chipFilterMatching)
            cardNotifyItem1.visibility = View.VISIBLE
            cardNotifyItem2.visibility = View.VISIBLE
            cardNotifyItem3.visibility = View.GONE
            cardNotifyItem4.visibility = View.GONE
            cardNotifyItem5.visibility = View.GONE
            cardNotifyItem6.visibility = View.GONE
        }

        chipFilterDiscount.setOnClickListener {
            updateChipSelection(chipFilterDiscount)
            cardNotifyItem1.visibility = View.GONE
            cardNotifyItem2.visibility = View.GONE
            cardNotifyItem3.visibility = View.VISIBLE
            cardNotifyItem4.visibility = View.GONE
            cardNotifyItem5.visibility = View.GONE
            cardNotifyItem6.visibility = View.GONE
        }

        chipFilterApproval.setOnClickListener {
            updateChipSelection(chipFilterApproval)
            cardNotifyItem1.visibility = View.GONE
            cardNotifyItem2.visibility = View.GONE
            cardNotifyItem3.visibility = View.GONE
            cardNotifyItem4.visibility = View.VISIBLE
            cardNotifyItem5.visibility = View.VISIBLE
            cardNotifyItem6.visibility = View.GONE
        }
    }

    private fun showAllCards() {
        cardNotifyItem1.visibility = View.VISIBLE
        cardNotifyItem2.visibility = View.VISIBLE
        cardNotifyItem3.visibility = View.VISIBLE
        cardNotifyItem4.visibility = View.VISIBLE
        cardNotifyItem5.visibility = View.VISIBLE
        cardNotifyItem6.visibility = View.VISIBLE
    }

    private fun updateChipSelection(selected: LinearLayout) {
        val chips = listOf(chipFilterAll, chipFilterMatching, chipFilterDiscount, chipFilterApproval)
        chips.forEach { chip ->
            if (chip == selected) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected_combo)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView && v != tvUnreadCountBadge) {
                        v.setTextColor(getColor(R.color.white))
                    }
                }
            } else {
                chip.setBackgroundResource(R.drawable.bg_segmented_selected)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView && v.id != R.id.tvUnreadCountBadge && v.text != "2") {
                        v.setTextColor(0xFF334155.toInt())
                    }
                }
            }
        }
    }
}

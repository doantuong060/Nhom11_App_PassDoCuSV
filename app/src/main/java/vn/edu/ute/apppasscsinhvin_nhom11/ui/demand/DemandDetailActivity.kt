package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class DemandDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnMenuTop: ImageView
    private lateinit var switchDemandNotice: SwitchCompat

    private lateinit var tvDemandTitle: TextView
    private lateinit var tvDemandTagVisibility: TextView
    private lateinit var tvDemandTagDuration: TextView
    private lateinit var tvDemandCategory: TextView
    private lateinit var tvDemandCondition: TextView
    private lateinit var tvDemandMaxPrice: TextView
    private lateinit var tvDemandLocation: TextView

    private lateinit var btnSortSuggestions: TextView

    private lateinit var cardSuggestion1: LinearLayout
    private lateinit var cardSuggestion2: LinearLayout
    private lateinit var cardSuggestion3: LinearLayout

    private lateinit var btnDismissSug1: TextView
    private lateinit var btnDismissSug2: TextView
    private lateinit var btnDismissSug3: TextView

    private lateinit var btnViewProduct1: TextView
    private lateinit var btnChatProduct1: MaterialButton
    private lateinit var btnViewProduct2: TextView
    private lateinit var btnChatProduct2: MaterialButton
    private lateinit var btnViewProduct3: TextView
    private lateinit var btnChatProduct3: MaterialButton

    private lateinit var itemChatSeller1: LinearLayout
    private lateinit var itemChatSeller2: LinearLayout
    private lateinit var btnOpenAllChat: TextView

    private lateinit var btnCloseDemand: TextView
    private lateinit var btnMarkBought: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demand_detail)

        initViews()
        setupData()
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnMenuTop = findViewById(R.id.btnMenuTop)
        switchDemandNotice = findViewById(R.id.switchDemandNotice)

        tvDemandTitle = findViewById(R.id.tvDemandTitle)
        tvDemandTagVisibility = findViewById(R.id.tvDemandTagVisibility)
        tvDemandTagDuration = findViewById(R.id.tvDemandTagDuration)
        tvDemandCategory = findViewById(R.id.tvDemandCategory)
        tvDemandCondition = findViewById(R.id.tvDemandCondition)
        tvDemandMaxPrice = findViewById(R.id.tvDemandMaxPrice)
        tvDemandLocation = findViewById(R.id.tvDemandLocation)

        btnSortSuggestions = findViewById(R.id.btnSortSuggestions)

        cardSuggestion1 = findViewById(R.id.cardSuggestion1)
        cardSuggestion2 = findViewById(R.id.cardSuggestion2)
        cardSuggestion3 = findViewById(R.id.cardSuggestion3)

        btnDismissSug1 = findViewById(R.id.btnDismissSug1)
        btnDismissSug2 = findViewById(R.id.btnDismissSug2)
        btnDismissSug3 = findViewById(R.id.btnDismissSug3)

        btnViewProduct1 = findViewById(R.id.btnViewProduct1)
        btnChatProduct1 = findViewById(R.id.btnChatProduct1)
        btnViewProduct2 = findViewById(R.id.btnViewProduct2)
        btnChatProduct2 = findViewById(R.id.btnChatProduct2)
        btnViewProduct3 = findViewById(R.id.btnViewProduct3)
        btnChatProduct3 = findViewById(R.id.btnChatProduct3)

        itemChatSeller1 = findViewById(R.id.itemChatSeller1)
        itemChatSeller2 = findViewById(R.id.itemChatSeller2)
        btnOpenAllChat = findViewById(R.id.btnOpenAllChat)

        btnCloseDemand = findViewById(R.id.btnCloseDemand)
        btnMarkBought = findViewById(R.id.btnMarkBought)
    }

    private fun setupData() {
        val itemName = intent.getStringExtra(EXTRA_ITEM_NAME)
        val maxPrice = intent.getStringExtra(EXTRA_MAX_PRICE)
        val category = intent.getStringExtra(EXTRA_CATEGORY)
        val condition = intent.getStringExtra(EXTRA_CONDITION)
        val scopeDuration = intent.getStringExtra(EXTRA_SCOPE_DURATION)
        val visibility = intent.getStringExtra(EXTRA_VISIBILITY)

        if (!itemName.isNullOrEmpty()) {
            tvDemandTitle.text = itemName
        }
        if (!maxPrice.isNullOrEmpty()) {
            tvDemandMaxPrice.text = if (maxPrice.startsWith("Dưới")) maxPrice else "Dưới $maxPrice"
        }
        if (!category.isNullOrEmpty()) {
            tvDemandCategory.text = category
        }
        if (!condition.isNullOrEmpty()) {
            tvDemandCondition.text = condition
        }
        if (!scopeDuration.isNullOrEmpty()) {
            tvDemandLocation.text = scopeDuration
            val parts = scopeDuration.split("·")
            if (parts.size > 1) {
                tvDemandTagDuration.text = "⏳ Còn ${parts[1].trim()}"
            }
        }
        if (!visibility.isNullOrEmpty()) {
            tvDemandTagVisibility.text = if (visibility.contains("Công khai", ignoreCase = true)) "🌐 Công khai" else "🔒 Riêng tư"
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnMenuTop.setOnClickListener {
            val options = arrayOf(
                "Xem tất cả nhu cầu & combo",
                "Chỉnh sửa tiêu chí tìm kiếm",
                "Tạm dừng quét thông báo",
                "Chia sẻ nhu cầu",
                "Xóa nhu cầu này"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn nhu cầu")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, ComboAndDemandsActivity::class.java).apply {
                                putExtra(ComboAndDemandsActivity.EXTRA_TARGET_TAB, 0)
                            }
                            startActivity(intent)
                        }
                        else -> {
                            Toast.makeText(this, "${options[which]} thành công!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .show()
        }

        switchDemandNotice.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Đã bật thông báo khi có sinh viên đăng bán phù hợp!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Đã tắt thông báo cho nhu cầu này.", Toast.LENGTH_SHORT).show()
            }
        }

        btnSortSuggestions.setOnClickListener {
            val sortOptions = arrayOf("Giá từ thấp đến cao", "Độ mới ưu tiên", "Khoảng cách gần nhất (Campus)", "Thời gian đăng gần nhất")
            AlertDialog.Builder(this)
                .setTitle("Sắp xếp gợi ý")
                .setItems(sortOptions) { _, which ->
                    Toast.makeText(this, "Đã sắp xếp theo: ${sortOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Bỏ qua gợi ý
        val dismissAction = { card: LinearLayout, title: String ->
            card.visibility = View.GONE
            Toast.makeText(this, "Đã ẩn gợi ý: $title", Toast.LENGTH_SHORT).show()
        }
        btnDismissSug1.setOnClickListener { dismissAction(cardSuggestion1, "Giáo trình Giải tích 1 (Bách Khoa)") }
        btnDismissSug2.setOnClickListener { dismissAction(cardSuggestion2, "Sách Giải tích 1 + Bộ đề thi cuối kỳ") }
        btnDismissSug3.setOnClickListener { dismissAction(cardSuggestion3, "Combo Giải tích 1 và 2 (Bìa mới)") }

        // Mở xem chi tiết sản phẩm từ gợi ý
        val openProduct = { title: String, price: String ->
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_TITLE", title)
                putExtra("PRODUCT_PRICE", price)
            }
            startActivity(intent)
        }
        btnViewProduct1.setOnClickListener { openProduct("Giáo trình Giải tích 1 (Bách Khoa)", "50.000 đ") }
        btnViewProduct2.setOnClickListener { openProduct("Sách Giải tích 1 + Bộ đề thi cuối kỳ", "70.000 đ") }
        btnViewProduct3.setOnClickListener { openProduct("Combo Giải tích 1 và 2 (Bìa mới)", "80.000 đ") }

        // Nhắn tin trực tiếp với người bán gợi ý
        val openChat = { sellerName: String ->
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("SELLER_NAME", sellerName)
                putExtra("PRODUCT_TITLE", tvDemandTitle.text.toString())
            }
            startActivity(intent)
        }
        btnChatProduct1.setOnClickListener { openChat("Nguyễn Văn Hùng (K66 CNTT)") }
        btnChatProduct2.setOnClickListener { openChat("Phạm Thảo Vy (K67 Kinh tế)") }
        btnChatProduct3.setOnClickListener { openChat("Lê Quốc Tuấn (K65 Cơ khí)") }

        itemChatSeller1.setOnClickListener { openChat("Nguyễn Văn Hùng") }
        itemChatSeller2.setOnClickListener { openChat("Phạm Thảo Vy") }

        btnOpenAllChat.setOnClickListener {
            Toast.makeText(this, "Mở toàn bộ 3 cuộc trò chuyện...", Toast.LENGTH_SHORT).show()
        }

        // Đóng nhu cầu
        btnCloseDemand.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đóng nhu cầu")
                .setMessage("Bạn có chắc muốn đóng nhu cầu này? Hệ thống sẽ ngừng quét và gửi thông báo mới.")
                .setPositiveButton("Đóng nhu cầu") { _, _ ->
                    Toast.makeText(this, "Đã đóng nhu cầu tìm kiếm!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Giữ lại", null)
                .show()
        }

        // Đánh dấu đã mua được rồi
        btnMarkBought.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đã mua được món này?")
                .setMessage("Chúc mừng bạn! UniTrade sẽ chuyển nhu cầu sang trạng thái 'Đã mua' và chúc bạn học tốt.")
                .setPositiveButton("Xác nhận đã mua") { _, _ ->
                    Toast.makeText(this, "Đã chuyển sang mục 'Đã mua được'!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    companion object {
        const val EXTRA_ITEM_NAME = "extra_item_name"
        const val EXTRA_MAX_PRICE = "extra_max_price"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_SCOPE_DURATION = "extra_scope_duration"
        const val EXTRA_VISIBILITY = "extra_visibility"
    }
}

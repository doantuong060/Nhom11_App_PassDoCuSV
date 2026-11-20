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
        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnMenuTop = findViewById(R.id.btnMenuTop)
        switchDemandNotice = findViewById(R.id.switchDemandNotice)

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

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnMenuTop.setOnClickListener {
            val options = arrayOf("Chỉnh sửa tiêu chí tìm kiếm", "Tạm dừng quét thông báo", "Chia sẻ nhu cầu", "Xóa nhu cầu này")
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn nhu cầu")
                .setItems(options) { _, which ->
                    Toast.makeText(this, "${options[which]} thành công!", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        switchDemandNotice.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                Toast.makeText(this, "Đã bật nhận thông báo khi có món mới!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Đã tắt thông báo cho nhu cầu này.", Toast.LENGTH_SHORT).show()
            }
        }

        btnSortSuggestions.setOnClickListener {
            val sortOptions = arrayOf("Khoảng cách gần nhất (Cùng KTX)", "Giá thấp nhất trước", "Đăng mới nhất", "Mức độ khớp từ khóa cao nhất")
            AlertDialog.Builder(this)
                .setTitle("Sắp xếp gợi ý")
                .setItems(sortOptions) { _, which ->
                    Toast.makeText(this, "Đang lọc: ${sortOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Bỏ qua gợi ý không phù hợp
        btnDismissSug1.setOnClickListener {
            cardSuggestion1.visibility = View.GONE
            Toast.makeText(this, "Đã ẩn gợi ý Giáo trình Giải tích 1 & 2", Toast.LENGTH_SHORT).show()
        }
        btnDismissSug2.setOnClickListener {
            cardSuggestion2.visibility = View.GONE
            Toast.makeText(this, "Đã ẩn gợi ý Combo đề cương ôn thi", Toast.LENGTH_SHORT).show()
        }
        btnDismissSug3.setOnClickListener {
            cardSuggestion3.visibility = View.GONE
            Toast.makeText(this, "Đã ẩn gợi ý Tái bản chuẩn bìa gập", Toast.LENGTH_SHORT).show()
        }

        // Xem chi tiết từng món gợi ý
        btnViewProduct1.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_TITLE, "Giáo trình Giải tích 1 (Tập 1 & 2) – NXB Giáo Dục")
                putExtra(ProductDetailActivity.EXTRA_PRICE, 65000L)
                putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, 80000L)
            }
            startActivity(intent)
        }
        btnViewProduct2.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_TITLE, "Combo Giáo trình Giải tích 1 + Bộ đề cương ôn thi K66")
                putExtra(ProductDetailActivity.EXTRA_PRICE, 75000L)
            }
            startActivity(intent)
        }
        btnViewProduct3.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_TITLE, "Giáo trình Giải tích 1 tái bản chuẩn – Bìa gập")
                putExtra(ProductDetailActivity.EXTRA_PRICE, 50000L)
            }
            startActivity(intent)
        }

        // Nhắn tin cho người bán từng món gợi ý
        btnChatProduct1.setOnClickListener {
            openChatWithSeller("Trần Hoàng Nam", "Giáo trình Giải tích 1 (Tập 1 & 2)")
        }
        btnChatProduct2.setOnClickListener {
            openChatWithSeller("Nguyễn Văn Hải", "Combo Giáo trình Giải tích 1 + Đề cương K66")
        }
        btnChatProduct3.setOnClickListener {
            openChatWithSeller("Phạm Thị Mai", "Giáo trình Giải tích 1 tái bản chuẩn")
        }

        // Nhắn tin với người bán đã chủ động nhắn cho bạn
        itemChatSeller1.setOnClickListener {
            openChatWithSeller("Trần Hoàng Nam", "Giáo trình Giải tích 1")
        }
        itemChatSeller2.setOnClickListener {
            openChatWithSeller("Lê Minh Thảo", "Giáo trình Giải tích 1")
        }
        btnOpenAllChat.setOnClickListener {
            openChatWithSeller("Trần Hoàng Nam", "Giáo trình Giải tích 1")
        }

        // Fixed Bottom Bar Actions
        btnCloseDemand.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đóng nhu cầu")
                .setMessage("Bạn có chắc muốn đóng nhu cầu này? Hệ thống sẽ ngừng quét và gửi thông báo mới.")
                .setPositiveButton("Đóng nhu cầu") { _, _ ->
                    Toast.makeText(this, "Đã đóng nhu cầu tìm kiếm!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnMarkBought.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đã mua được rồi 🎉")
                .setMessage("Chúc mừng bạn đã tìm được sách phù hợp! Nhu cầu sẽ được chuyển vào mục Đã mua.")
                .setPositiveButton("Xác nhận") { _, _ ->
                    Toast.makeText(this, "Đã cập nhật trạng thái: Đã mua thành công!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun openChatWithSeller(sellerName: String, productTitle: String) {
        val avatar = when (sellerName) {
            "Lê Minh Anh" -> R.drawable.img_avatar_le_minh_anh
            "Nguyễn Văn Hùng" -> R.drawable.img_avatar_nguyen_van_hung
            "Phạm Thảo Vy" -> R.drawable.img_avatar_pham_thao_vy
            else -> R.drawable.img_detail_seller_avatar
        }
        val intent = Intent(this, DirectChatActivity::class.java).apply {
            putExtra(DirectChatActivity.EXTRA_SELLER_NAME, sellerName)
            putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, productTitle)
            putExtra(DirectChatActivity.EXTRA_SELLER_AVATAR, avatar)
        }
        startActivity(intent)
    }
}

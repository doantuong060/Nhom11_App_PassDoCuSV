package vn.edu.ute.apppasscsinhvin_nhom11.ui.post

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
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SingleListingSubmittedSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackListing: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var cardPreviewListing: LinearLayout
    private lateinit var tvProductTitle: TextView
    private lateinit var tvProductPrice: TextView
    private lateinit var tvProductLocation: TextView

    private lateinit var btnViewMyListings: MaterialButton
    private lateinit var btnPostAnotherListing: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_single_listing_submitted_success)

        val rootView = findViewById<View>(R.id.rootSingleListingSuccess)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackListing = findViewById(R.id.btnBackListing)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        cardPreviewListing = findViewById(R.id.cardPreviewListing)
        tvProductTitle = findViewById(R.id.tvProductTitle)
        tvProductPrice = findViewById(R.id.tvProductPrice)
        tvProductLocation = findViewById(R.id.tvProductLocation)

        btnViewMyListings = findViewById(R.id.btnViewMyListings)
        btnPostAnotherListing = findViewById(R.id.btnPostAnotherListing)

        // Nhận dữ liệu truyền từ PostProductFragment nếu có
        val title = intent.getStringExtra("EXTRA_PRODUCT_TITLE")
        val price = intent.getStringExtra("EXTRA_PRODUCT_PRICE")
        if (!title.isNullOrBlank()) {
            tvProductTitle.text = title
        }
        if (!price.isNullOrBlank()) {
            tvProductPrice.text = if (price == "0") "Tặng miễn phí 0đ" else "$price đ"
        }
    }

    private fun setupListeners() {
        btnBackListing.setOnClickListener {
            finish()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hồ sơ người bán")
                .setMessage("Tài khoản: Lê Minh Anh\nĐại học Bách khoa – ĐH Đà Nẵng\nTrạng thái tin đăng: Đang trong hàng đợi kiểm duyệt AI (Ước tính 10 phút).")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Bấm vào card bài đăng -> Xem chi tiết sản phẩm
        cardPreviewListing.setOnClickListener {
            Toast.makeText(this, "Mở trang xem trước chi tiết bài đăng...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_ID", 1)
                putExtra("PRODUCT_TITLE", tvProductTitle.text.toString())
                putExtra("PRODUCT_PRICE", tvProductPrice.text.toString())
            }
            startActivity(intent)
        }

        // Nút 1: Xem tin của tôi -> Mở màn hình quản lý tin đăng
        btnViewMyListings.setOnClickListener {
            Toast.makeText(this, "Đang mở danh sách tin đăng của bạn...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MyListingsActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Nút 2: Đăng thêm tin khác -> Quay lại trang đăng bán
        btnPostAnotherListing.setOnClickListener {
            Toast.makeText(this, "Mở giao diện đăng tin tiếp theo...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("EXTRA_TARGET_TAB", R.id.nav_sell)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}

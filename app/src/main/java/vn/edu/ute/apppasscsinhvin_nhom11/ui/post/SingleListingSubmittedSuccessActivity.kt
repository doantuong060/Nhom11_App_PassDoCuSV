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
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SingleListingSubmittedSuccessActivity : AppCompatActivity() {

    private lateinit var btnBackListing: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var cardPreviewListing: LinearLayout
    private lateinit var ivProductThumb: ImageView
    private lateinit var tvProductTitle: TextView
    private lateinit var tvProductPrice: TextView
    private lateinit var tvProductLocation: TextView

    private lateinit var btnViewMyListings: MaterialButton
    private lateinit var btnPostAnotherListing: MaterialButton

    private var productId: String = ""
    private var numericPrice: Long = 0L
    private var sellerDisplayName: String = "Lê Minh Anh"
    private var sellerUniversity: String = "Đại học Bách khoa – ĐH Đà Nẵng"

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
        ivProductThumb = findViewById(R.id.ivProductThumb)
        tvProductTitle = findViewById(R.id.tvProductTitle)
        tvProductPrice = findViewById(R.id.tvProductPrice)
        tvProductLocation = findViewById(R.id.tvProductLocation)

        btnViewMyListings = findViewById(R.id.btnViewMyListings)
        btnPostAnotherListing = findViewById(R.id.btnPostAnotherListing)

        productId = intent.getStringExtra("EXTRA_PRODUCT_ID").orEmpty()
        val title = intent.getStringExtra("EXTRA_PRODUCT_TITLE") ?: intent.getStringExtra("PRODUCT_TITLE")
        val price = intent.getStringExtra("EXTRA_PRODUCT_PRICE") ?: intent.getStringExtra("PRODUCT_PRICE")
        val location = intent.getStringExtra("EXTRA_PRODUCT_LOCATION") ?: intent.getStringExtra("PRODUCT_LOCATION")

        if (!title.isNullOrBlank()) {
            tvProductTitle.text = title
        }
        if (!price.isNullOrBlank()) {
            numericPrice = SecurityUtils.parseVnd(price)
            tvProductPrice.text = if (numericPrice == 0L) "Tặng miễn phí 0đ" else SecurityUtils.formatVnd(numericPrice)
        }
        if (!location.isNullOrBlank()) {
            tvProductLocation.text = location
        }

        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@SingleListingSubmittedSuccessActivity)
            if (user != null) {
                sellerDisplayName = user.fullName
                sellerUniversity = user.university
            }
            if (productId.isNotBlank()) {
                val listing = ProductRepository.getListingById(this@SingleListingSubmittedSuccessActivity, productId)
                if (listing != null) {
                    tvProductTitle.text = listing.title
                    numericPrice = listing.price
                    tvProductPrice.text = if (listing.isFree || listing.price == 0L) {
                        "Tặng miễn phí 0đ"
                    } else {
                        SecurityUtils.formatVnd(listing.price)
                    }
                    tvProductLocation.text = listing.hubName
                    DrawableResolver.bindImage(
                        this@SingleListingSubmittedSuccessActivity,
                        ivProductThumb,
                        listing.primaryImageResName,
                        listing.primaryImageUri,
                        R.drawable.img_product_giai_tich
                    )
                }
            }
        }
    }

    private fun setupListeners() {
        btnBackListing.setOnClickListener {
            finish()
        }

        btnAvatarCorner.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hồ sơ người bán")
                .setMessage("Tài khoản: $sellerDisplayName\n$sellerUniversity\nTrạng thái tin đăng: Đã ghi nhận vào hệ thống UniTrade.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Bấm vào card bài đăng -> Xem chi tiết sản phẩm
        cardPreviewListing.setOnClickListener {
            Toast.makeText(this, "Mở trang xem trước chi tiết bài đăng...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                if (productId.isNotBlank()) {
                    putExtra(ProductDetailActivity.EXTRA_ID, productId)
                }
                putExtra(ProductDetailActivity.EXTRA_TITLE, tvProductTitle.text.toString())
                putExtra(ProductDetailActivity.EXTRA_PRICE, numericPrice)
                putExtra(ProductDetailActivity.EXTRA_LOCATION, tvProductLocation.text.toString())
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

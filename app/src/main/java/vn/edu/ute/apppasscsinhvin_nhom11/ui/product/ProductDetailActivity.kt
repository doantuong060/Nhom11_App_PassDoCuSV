package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.graphics.Paint
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityProductDetailBinding
import java.text.DecimalFormat

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDataFromIntent()
        setupClickEvents()
    }

    private fun setupDataFromIntent() {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Giáo trình Giải tích 1 & 2"
        val price = intent.getLongExtra(EXTRA_PRICE, 100000L)
        val originalPrice = intent.getLongExtra(EXTRA_ORIGINAL_PRICE, 180000L)
        val discount = intent.getIntExtra(EXTRA_DISCOUNT, 44)
        val condition = intent.getStringExtra(EXTRA_CONDITION) ?: "Tốt"
        val location = intent.getStringExtra(EXTRA_LOCATION) ?: "Thư viện ĐH Bách khoa"
        val imageRes = intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.img_product_giai_tich)

        binding.ivDetailHeroImage.setImageResource(imageRes)
        binding.tvDetailTitle.text = title
        binding.tvDetailConditionTag.text = condition
        binding.tvDetailLocationTime.text = "$location • Đăng 2h trước"

        val df = DecimalFormat("#,###")
        if (price == 0L) {
            binding.tvDetailPrice.text = "0đ (MIỄN PHÍ)"
        } else {
            binding.tvDetailPrice.text = "${df.format(price)}đ"
        }

        if (originalPrice > price) {
            binding.tvDetailOriginalPrice.text = "${df.format(originalPrice)}đ"
            binding.tvDetailOriginalPrice.paintFlags = binding.tvDetailOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            binding.tvDetailDiscount.text = "-$discount%"
        }
    }

    private fun setupClickEvents() {
        binding.btnBackDetail.setOnClickListener {
            finish()
        }

        binding.btnShareProduct.setOnClickListener {
            Toast.makeText(this, "Chia sẻ liên kết món đồ cho bạn cùng lớp", Toast.LENGTH_SHORT).show()
        }

        binding.btnFavoriteDetail.setOnClickListener {
            isFavorite = !isFavorite
            val icon = if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_heart_outline
            binding.btnFavoriteDetail.setImageResource(icon)
            val msg = if (isFavorite) "Đã lưu vào danh sách Yêu thích" else "Đã gỡ khỏi Yêu thích"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnViewSellerProfile.setOnClickListener {
            Toast.makeText(this, "Mở Hồ sơ người bán: Trần Hoàng Nam (K20)", Toast.LENGTH_SHORT).show()
        }

        binding.btnChatWithSeller.setOnClickListener {
            Toast.makeText(this, "Mở khung Chat 1-1 với người bán", Toast.LENGTH_SHORT).show()
        }

        binding.btnScheduleDeal.setOnClickListener {
            Toast.makeText(this, "Mở form Đặt lịch hẹn giao dịch tại campus", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_PRICE = "extra_price"
        const val EXTRA_ORIGINAL_PRICE = "extra_original_price"
        const val EXTRA_DISCOUNT = "extra_discount"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_LOCATION = "extra_location"
        const val EXTRA_IMAGE_RES = "extra_image_res"
    }
}

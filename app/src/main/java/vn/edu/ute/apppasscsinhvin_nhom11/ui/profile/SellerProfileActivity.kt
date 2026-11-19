package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySellerProfileBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SellerProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySellerProfileBinding
    private var isSellerSaved = false
    private var isSellingTabActive = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySellerProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupBentoStats()
        setupActionButtons()
        setupSegmentedTabs()
        setupProductCards()
    }

    private fun setupTopBar() {
        binding.btnBackSellerProfile.setOnClickListener {
            finish()
        }

        binding.btnSellerProfileMore.setOnClickListener {
            val options = arrayOf(
                "Chia sẻ hồ sơ sinh viên",
                "Báo cáo người dùng vi phạm",
                "Sao chép liên kết hồ sơ"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn hồ sơ")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> Toast.makeText(this, "Đã mở hộp thoại chia sẻ hồ sơ", Toast.LENGTH_SHORT).show()
                        1 -> Toast.makeText(this, "Đã gửi báo cáo đến Ban quản trị KTX", Toast.LENGTH_SHORT).show()
                        2 -> Toast.makeText(this, "Đã sao chép link hồ sơ vào bộ nhớ tạm", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnSellerHeaderAvatar.setOnClickListener {
            Toast.makeText(this, "Hồ sơ xác minh: Trần Hoàng Nam - MSSV 2113456", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBentoStats() {
        binding.bentoSellerRating.setOnClickListener {
            selectReviewsTab()
            Toast.makeText(this, "⭐ 4.8 / 5.0 (28 lượt đánh giá uy tín từ sinh viên)", Toast.LENGTH_SHORT).show()
        }

        binding.bentoSellerSelling.setOnClickListener {
            selectSellingTab()
            Toast.makeText(this, "📦 12 sản phẩm đang mở bán trên Campus", Toast.LENGTH_SHORT).show()
        }

        binding.bentoSellerSold.setOnClickListener {
            Toast.makeText(this, "✅ 34 giao dịch thành công tại KTX & Giảng đường", Toast.LENGTH_SHORT).show()
        }

        binding.bentoSellerResponse.setOnClickListener {
            Toast.makeText(this, "⚡ Tỷ lệ phản hồi 98% • Trả lời trung bình trong ~5 phút", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupActionButtons() {
        // Nút Nhắn tin -> Chuyển sang DirectChatActivity theo đúng yêu cầu user
        binding.btnMessageSeller.setOnClickListener {
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra(DirectChatActivity.EXTRA_SELLER_NAME, "Trần Hoàng Nam")
                putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, "Combo Sách Giải tích 1 & 2")
                putExtra("CHAT_USER_NAME", "Trần Hoàng Nam")
                putExtra("CHAT_ITEM_TITLE", "Combo Sách Giải tích 1 & 2")
            }
            startActivity(intent)
        }

        // Nút Gọi điện / Liên hệ
        binding.btnCallSeller.setOnClickListener {
            val phoneOptions = arrayOf("Gọi số điện thoại (0912 345 678)", "Nhắn Zalo", "Sao chép số")
            AlertDialog.Builder(this)
                .setTitle("Liên hệ Trần Hoàng Nam")
                .setItems(phoneOptions) { _, which ->
                    when (which) {
                        0 -> {
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:0912345678"))
                            startActivity(dialIntent)
                        }
                        1 -> Toast.makeText(this, "Đang mở ứng dụng Zalo...", Toast.LENGTH_SHORT).show()
                        2 -> Toast.makeText(this, "Đã sao chép: 0912345678", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Nút Lưu người bán
        binding.btnSaveSeller.setOnClickListener {
            isSellerSaved = !isSellerSaved
            if (isSellerSaved) {
                binding.ivSaveSellerIcon.setColorFilter(Color.parseColor("#005237"))
                binding.btnSaveSeller.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
                Toast.makeText(this, "Đã lưu Trần Hoàng Nam vào danh sách người bán yêu thích", Toast.LENGTH_SHORT).show()
            } else {
                binding.ivSaveSellerIcon.setColorFilter(Color.parseColor("#1E293B"))
                binding.btnSaveSeller.setBackgroundResource(R.drawable.bg_profile_input)
                Toast.makeText(this, "Đã hủy lưu người bán", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSegmentedTabs() {
        binding.cardTabSellerSelling.setOnClickListener {
            selectSellingTab()
        }

        binding.cardTabSellerReviews.setOnClickListener {
            selectReviewsTab()
        }
    }

    private fun selectSellingTab() {
        isSellingTabActive = true
        binding.cardTabSellerSelling.setCardBackgroundColor(Color.WHITE)
        binding.cardTabSellerSelling.cardElevation = 4f
        binding.tvTabSellerSelling.setTextColor(Color.parseColor("#005237"))
        binding.ivIconSellerSelling.setColorFilter(Color.parseColor("#005237"))

        binding.cardTabSellerReviews.setCardBackgroundColor(Color.TRANSPARENT)
        binding.cardTabSellerReviews.cardElevation = 0f
        binding.tvTabSellerReviews.setTextColor(Color.parseColor("#64748B"))
        binding.ivIconSellerReviews.setColorFilter(Color.parseColor("#64748B"))

        binding.gridSellerProducts.visibility = View.VISIBLE
        binding.scrollSellerProfile.smoothScrollTo(0, binding.cardTabSellerSelling.top)
    }

    private fun selectReviewsTab() {
        isSellingTabActive = false
        binding.cardTabSellerReviews.setCardBackgroundColor(Color.WHITE)
        binding.cardTabSellerReviews.cardElevation = 4f
        binding.tvTabSellerReviews.setTextColor(Color.parseColor("#005237"))
        binding.ivIconSellerReviews.setColorFilter(Color.parseColor("#005237"))

        binding.cardTabSellerSelling.setCardBackgroundColor(Color.TRANSPARENT)
        binding.cardTabSellerSelling.cardElevation = 0f
        binding.tvTabSellerSelling.setTextColor(Color.parseColor("#64748B"))
        binding.ivIconSellerSelling.setColorFilter(Color.parseColor("#64748B"))

        binding.scrollSellerProfile.smoothScrollTo(0, binding.layoutSellerReviewsHeader.top - 20)
    }

    private fun setupProductCards() {
        val openDetail = View.OnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java)
            startActivity(intent)
        }

        binding.cardProduct1.setOnClickListener(openDetail)
        binding.cardProduct2.setOnClickListener(openDetail)
        binding.cardProduct3.setOnClickListener(openDetail)
        binding.cardProduct4.setOnClickListener(openDetail)
    }
}

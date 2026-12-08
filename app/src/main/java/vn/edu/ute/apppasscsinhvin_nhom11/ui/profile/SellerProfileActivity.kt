package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.adapter.ProductAdapter
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySellerProfileBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemSellerReviewCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class SellerProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySellerProfileBinding
    private var sellerId: String = "u_hoangnam"
    private var sellerUser: UserEntity? = null
    private var isSellerSaved = false
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySellerProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sellerId = intent.getStringExtra(EXTRA_SELLER_ID)?.takeIf { it.isNotBlank() } ?: "u_hoangnam"

        setupRecycler()
        setupTopBar()
        setupActionButtons()
        setupSegmentedTabs()
        loadSellerData()
    }

    private fun setupRecycler() {
        productAdapter = ProductAdapter(
            mutableListOf(),
            onProductClick = { product ->
                val detailIntent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, product.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, product.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, product.price)
                    product.originalPrice?.let { putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, it) }
                    product.discountPercent?.let { putExtra(ProductDetailActivity.EXTRA_DISCOUNT, it) }
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, product.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, product.location)
                    putExtra(ProductDetailActivity.EXTRA_IS_FAVORITE, product.isFavorite)
                    product.imageResId?.let { putExtra(ProductDetailActivity.EXTRA_IMAGE_RES, it) }
                }
                startActivity(detailIntent)
            },
            onFavoriteToggle = { product, isFav ->
                Toast.makeText(
                    this,
                    if (isFav) "Đã lưu \"${product.title}\"" else "Đã bỏ lưu \"${product.title}\"",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        binding.rvSellerProducts.layoutManager = GridLayoutManager(this, 2)
        binding.rvSellerProducts.adapter = productAdapter
    }

    private fun loadSellerData() {
        val nameFallback = intent.getStringExtra(EXTRA_SELLER_NAME)
        lifecycleScope.launch {
            var user = AuthRepository.getUserById(this@SellerProfileActivity, sellerId)
            if (user == null && !nameFallback.isNullOrBlank()) {
                user = AuthRepository.getPotentialBuyers(this@SellerProfileActivity)
                    .firstOrNull { it.fullName.equals(nameFallback, true) }
            }
            if (user == null) {
                user = AuthRepository.getUserById(this@SellerProfileActivity, "u_hoangnam")
            }
            val seller = user ?: return@launch
            sellerId = seller.id
            sellerUser = seller

            isSellerSaved = AuthRepository.isSellerSaved(this@SellerProfileActivity, seller.id)
            updateSaveSellerUi()

            val activeProducts = ProductRepository.getSellerActiveProducts(this@SellerProfileActivity, seller.id)
            val reviews = EngagementRepository.getSellerReviews(this@SellerProfileActivity, seller.id)

            DrawableResolver.bindImage(
                binding.ivSellerProfileAvatar,
                seller.avatarResName,
                seller.avatarUri,
                R.drawable.img_detail_seller_avatar
            )
            val isVerified = seller.verificationStatus == "VERIFIED"
            binding.ivSellerHeaderVerifiedTick.visibility = if (isVerified) View.VISIBLE else View.GONE
            binding.layoutSellerVerifiedBadge.visibility = if (isVerified) View.VISIBLE else View.GONE

            binding.tvSellerProfileName.text = seller.fullName
            val shortBatch = seller.batch.split(" ").firstOrNull() ?: seller.batch
            binding.tvSellerFacultyUniv.text = "🏛️ $shortBatch ${seller.faculty} • ${seller.university}"
            binding.tvSellerJoinedDate.text = "📅 Tham gia từ ${seller.joinedDateText}"
            binding.tvSellerBio.text = seller.bio.ifBlank { "Sinh viên trao đổi đồ dùng học tập trên UniTrade." }

            val ratingStr = String.format("%.1f", seller.ratingAvg)
            val reviewCount = reviews.size.coerceAtLeast(seller.reviewCount)
            binding.tvBentoSellerRating.text = "★ $ratingStr"
            binding.tvBentoSellerRatingCount.text = "$reviewCount đánh giá"
            binding.tvBentoSellerSellingCount.text = "${activeProducts.size}"
            binding.tvBentoSellerSoldCount.text = "✓ ${seller.itemsTradedCount}"
            binding.tvBentoSellerResponseTime.text = "⚡ ${seller.responseSpeedText}"

            binding.tvTabSellerSelling.text = "Đang bán (${activeProducts.size})"
            binding.tvTabSellerReviews.text = "Đánh giá (${reviews.size})"
            binding.tvReviewsHeaderRatingBadge.text = "$ratingStr ★"
            binding.tvReviewsHeaderCount.text = "${reviews.size} đánh giá gần đây"

            productAdapter.updateData(activeProducts)

            // Render real reviews dynamically
            binding.containerSellerReviews.removeAllViews()
            val inflater = LayoutInflater.from(this@SellerProfileActivity)
            for (revDisplay in reviews) {
                val r = revDisplay.review
                val reviewer = revDisplay.partner
                val row = ItemSellerReviewCardBinding.inflate(inflater, binding.containerSellerReviews, false)
                val reviewerName = reviewer?.fullName ?: "Sinh viên UniTrade"
                row.tvSellerReviewAvatarLetter.text = reviewerName.trim().substringAfterLast(" ").firstOrNull()?.uppercase() ?: "S"
                row.tvSellerReviewAuthorName.text = reviewerName
                row.tvSellerReviewAuthorMeta.text = "${reviewer?.faculty ?: "ĐH Bách khoa"} • ${r.timeAgoLabel}"
                row.tvSellerReviewComment.text = r.comment
                row.tvSellerReviewProduct.text = "Đã mua: ${r.listingTitle}"
                val stars = listOf(row.ivSStar1, row.ivSStar2, row.ivSStar3, row.ivSStar4, row.ivSStar5)
                stars.forEachIndexed { idx, iv ->
                    iv.setColorFilter(if (idx < r.rating) 0xFFF59E0B.toInt() else 0xFFCBD5E1.toInt())
                }
                binding.containerSellerReviews.addView(row.root)
            }
        }
    }

    private fun setupTopBar() {
        binding.btnBackSellerProfile.setOnClickListener { finish() }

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
                        0 -> {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Xem hồ sơ ${sellerUser?.fullName ?: "sinh viên"} trên UniTrade!")
                            }
                            startActivity(Intent.createChooser(sendIntent, "Chia sẻ hồ sơ"))
                        }
                        1 -> {
                            lifecycleScope.launch {
                                EngagementRepository.submitBugReport(this@SellerProfileActivity, "Báo cáo người dùng ${sellerUser?.fullName} ($sellerId)")
                                Toast.makeText(this@SellerProfileActivity, "✓ Đã gửi báo cáo đến Ban quản trị", Toast.LENGTH_SHORT).show()
                            }
                        }
                        2 -> Toast.makeText(this, "Đã sao chép liên kết hồ sơ", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnSellerHeaderAvatar.setOnClickListener {
            val s = sellerUser
            Toast.makeText(
                this,
                "Hồ sơ xác minh: ${s?.fullName ?: "Sinh viên"} - MSSV ${s?.studentId ?: ""}",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.bentoSellerRating.setOnClickListener { selectReviewsTab() }
        binding.bentoSellerSelling.setOnClickListener { selectSellingTab() }
        binding.bentoSellerSold.setOnClickListener {
            Toast.makeText(this, "✅ ${sellerUser?.itemsTradedCount ?: 0} giao dịch thành công", Toast.LENGTH_SHORT).show()
        }
        binding.bentoSellerResponse.setOnClickListener {
            Toast.makeText(this, "⚡ Tốc độ phản hồi: ${sellerUser?.responseSpeedText ?: "~5 phút"}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupActionButtons() {
        binding.btnMessageSeller.setOnClickListener {
            val s = sellerUser
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra(DirectChatActivity.EXTRA_SELLER_ID, sellerId)
                putExtra(DirectChatActivity.EXTRA_SELLER_NAME, s?.fullName ?: "Trần Hoàng Nam")
                putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, "Trao đổi sản phẩm của ${s?.nickname ?: "bạn"}")
            }
            startActivity(intent)
        }

        binding.btnCallSeller.setOnClickListener {
            val phone = sellerUser?.phone?.ifBlank { "0912345678" } ?: "0912345678"
            val name = sellerUser?.fullName ?: "Người bán"
            val phoneOptions = arrayOf("Gọi số điện thoại ($phone)", "Nhắn Zalo", "Sao chép số")
            AlertDialog.Builder(this)
                .setTitle("Liên hệ $name")
                .setItems(phoneOptions) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        1 -> Toast.makeText(this, "Đang mở Zalo cho số $phone...", Toast.LENGTH_SHORT).show()
                        2 -> Toast.makeText(this, "Đã sao chép: $phone", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        binding.btnSaveSeller.setOnClickListener {
            lifecycleScope.launch {
                isSellerSaved = AuthRepository.toggleSaveSeller(this@SellerProfileActivity, sellerId)
                updateSaveSellerUi()
                Toast.makeText(
                    this@SellerProfileActivity,
                    if (isSellerSaved) "✓ Đã lưu ${sellerUser?.fullName ?: "người bán"} vào yêu thích" else "Đã bỏ lưu người bán",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateSaveSellerUi() {
        if (isSellerSaved) {
            binding.ivSaveSellerIcon.setColorFilter(Color.parseColor("#005237"))
            binding.btnSaveSeller.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
        } else {
            binding.ivSaveSellerIcon.setColorFilter(Color.parseColor("#1E293B"))
            binding.btnSaveSeller.setBackgroundResource(R.drawable.bg_profile_input)
        }
    }

    private fun setupSegmentedTabs() {
        binding.cardTabSellerSelling.setOnClickListener { selectSellingTab() }
        binding.cardTabSellerReviews.setOnClickListener { selectReviewsTab() }
    }

    private fun selectSellingTab() {
        binding.cardTabSellerSelling.setCardBackgroundColor(Color.WHITE)
        binding.cardTabSellerSelling.cardElevation = 4f
        binding.tvTabSellerSelling.setTextColor(Color.parseColor("#005237"))
        binding.ivIconSellerSelling.setColorFilter(Color.parseColor("#005237"))

        binding.cardTabSellerReviews.setCardBackgroundColor(Color.TRANSPARENT)
        binding.cardTabSellerReviews.cardElevation = 0f
        binding.tvTabSellerReviews.setTextColor(Color.parseColor("#64748B"))
        binding.ivIconSellerReviews.setColorFilter(Color.parseColor("#64748B"))

        binding.scrollSellerProfile.smoothScrollTo(0, binding.layoutSellerSellingHeader.top - 20)
    }

    private fun selectReviewsTab() {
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

    companion object {
        const val EXTRA_SELLER_ID = "extra_seller_id"
        const val EXTRA_SELLER_NAME = "extra_seller_name"
    }
}

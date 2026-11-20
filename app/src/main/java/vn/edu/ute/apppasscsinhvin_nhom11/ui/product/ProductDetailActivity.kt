package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityProductDetailBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemDetailGalleryImageBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.appointment.ScheduleAppointmentBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity
import java.text.DecimalFormat

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var isFavorite = false
    private var favoriteCount = 12
    private var productId: String = ""
    private var productTitle: String = ""
    private var isDescriptionExpanded = true

    private val galleryImages = listOf(
        R.drawable.img_detail_giai_tich_1,
        R.drawable.img_detail_giai_tich_2,
        R.drawable.img_detail_giai_tich_3,
        R.drawable.img_detail_giai_tich_4
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val params = binding.layoutTopFloatingBar.layoutParams as? ViewGroup.MarginLayoutParams
            if (params != null) {
                params.topMargin = statusBarHeight + (12 * resources.displayMetrics.density).toInt()
                binding.layoutTopFloatingBar.layoutParams = params
            }
            insets
        }

        setupGallery()
        setupDataFromIntent()
        setupClickEvents()
    }

    private fun setupGallery() {
        binding.vpDetailGallery.adapter = object : RecyclerView.Adapter<GalleryViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
                val itemBinding = ItemDetailGalleryImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return GalleryViewHolder(itemBinding)
            }

            override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
                holder.binding.ivGalleryImage.setImageResource(galleryImages[position])
            }

            override fun getItemCount() = galleryImages.size
        }

        binding.vpDetailGallery.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.tvImageCounter.text = "${position + 1} / ${galleryImages.size}"
            }
        })
    }

    class GalleryViewHolder(val binding: ItemDetailGalleryImageBinding) : RecyclerView.ViewHolder(binding.root)

    private fun setupDataFromIntent() {
        productId = intent.getStringExtra(EXTRA_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Giáo trình Giải tích (Tập 1 & 2) - NXB Giáo Dục"
        productTitle = title
        val price = intent.getLongExtra(EXTRA_PRICE, 100000L)
        val originalPrice = intent.getLongExtra(EXTRA_ORIGINAL_PRICE, 240000L)
        val condition = intent.getStringExtra(EXTRA_CONDITION) ?: "Tốt"
        val location = intent.getStringExtra(EXTRA_LOCATION) ?: "Ký túc xá A"

        isFavorite = if (intent.hasExtra(EXTRA_IS_FAVORITE)) {
            intent.getBooleanExtra(EXTRA_IS_FAVORITE, false)
        } else {
            vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(productId, productTitle)
        }
        updateFavoriteUI(isFavorite)

        binding.tvDetailTitle.text = title
        binding.tvDetailConditionTag.text = "Tình trạng: $condition"
        binding.tvDetailLocationTime.text = "Đăng 2 giờ trước"

        val df = DecimalFormat("#,###")
        if (price == 0L) {
            binding.tvDetailPrice.text = "0đ (MIỄN PHÍ)"
        } else {
            binding.tvDetailPrice.text = "${df.format(price)}đ"
        }

        if (originalPrice > price) {
            binding.tvDetailOriginalPrice.text = "${df.format(originalPrice)}đ"
            binding.tvDetailOriginalPrice.paintFlags = binding.tvDetailOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            binding.tvDetailOriginalPrice.text = ""
        }
    }

    private fun updateFavoriteUI(isFav: Boolean) {
        if (isFav) {
            binding.btnFavoriteDetail.setImageResource(R.drawable.ic_favorite_filled)
            binding.ivFavoriteBottomIcon.setImageResource(R.drawable.ic_favorite_filled)
            binding.ivFavoriteBottomIcon.setColorFilter(Color.parseColor("#BA1A1A"))
        } else {
            binding.btnFavoriteDetail.setImageResource(R.drawable.ic_favorite_border)
            binding.ivFavoriteBottomIcon.setImageResource(R.drawable.ic_favorite_border)
            binding.ivFavoriteBottomIcon.setColorFilter(Color.parseColor("#3D4A42"))
        }
        binding.tvFavoriteCount.text = (if (isFav) favoriteCount + 1 else favoriteCount).toString()
    }

    private fun setupClickEvents() {
        binding.btnBackDetail.setOnClickListener {
            finish()
        }

        binding.btnShareProduct.setOnClickListener {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Xem bài đăng pass đồ sinh viên: ${binding.tvDetailTitle.text} trên UniTrade!")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Chia sẻ bài đăng"))
        }

        val toggleFavoriteAction = {
            isFavorite = !isFavorite
            val currentProduct = vn.edu.ute.apppasscsinhvin_nhom11.model.Product(
                id = productId.ifEmpty { "prod_${productTitle.hashCode()}" },
                title = productTitle,
                price = intent.getLongExtra(EXTRA_PRICE, 100000L),
                originalPrice = intent.getLongExtra(EXTRA_ORIGINAL_PRICE, 0L).takeIf { it > 0 },
                discountPercent = intent.getIntExtra(EXTRA_DISCOUNT, 0).takeIf { it > 0 },
                condition = intent.getStringExtra(EXTRA_CONDITION) ?: "Tốt",
                location = intent.getStringExtra(EXTRA_LOCATION) ?: "Ký túc xá",
                timeAgo = "Vừa xong",
                imageResId = intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.img_product_giai_tich),
                isFavorite = isFavorite
            )
            vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.setFavorite(currentProduct, isFavorite)
            updateFavoriteUI(isFavorite)
            val msg = if (isFavorite) "Đã lưu vào danh sách Yêu thích" else "Đã gỡ khỏi danh sách Yêu thích"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnFavoriteDetail.setOnClickListener { toggleFavoriteAction() }
        binding.btnFavoriteBottom.setOnClickListener { toggleFavoriteAction() }

        // Description expand / collapse
        binding.btnReadMoreDesc.setOnClickListener {
            isDescriptionExpanded = !isDescriptionExpanded
            if (isDescriptionExpanded) {
                binding.tvDetailDescription.maxLines = Int.MAX_VALUE
                binding.btnReadMoreDesc.text = "Thu gọn"
            } else {
                binding.tvDetailDescription.maxLines = 3
                binding.btnReadMoreDesc.text = "Xem thêm..."
            }
        }

        // Seller profile
        binding.btnViewSellerProfile.setOnClickListener {
            val intent = Intent(this, SellerProfileActivity::class.java)
            startActivity(intent)
        }

        // Contact Seller
        binding.btnContactSeller.setOnClickListener {
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("extra_seller_name", "Trần Hoàng Nam")
                putExtra("extra_product_title", binding.tvDetailTitle.text.toString())
            }
            startActivity(intent)
        }

        binding.btnContactSeller.setOnLongClickListener {
            val sheet = ScheduleAppointmentBottomSheetFragment.newInstance()
            sheet.show(supportFragmentManager, ScheduleAppointmentBottomSheetFragment.TAG)
            true
        }

        binding.btnMoreMenu.setOnClickListener {
            val trackBottomSheet = TrackItemBottomSheetFragment.newInstance()
            trackBottomSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
        }

        // Related Items
        binding.btnViewAllRelated.setOnClickListener {
            Toast.makeText(this, "Xem tất cả tin cùng khu vực campus", Toast.LENGTH_SHORT).show()
        }

        binding.cardRel1.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_TITLE, "Giáo trình Đại số tuyến tính")
                putExtra(EXTRA_PRICE, 45000L)
                putExtra(EXTRA_ORIGINAL_PRICE, 90000L)
                putExtra(EXTRA_CONDITION, "Mới 90%")
                putExtra(EXTRA_LOCATION, "KTX Khu A")
                putExtra(EXTRA_IMAGE_RES, R.drawable.img_search_res_1)
            }
            startActivity(intent)
        }
        binding.cardRel2.setOnClickListener {
            val trackBottomSheet = TrackItemBottomSheetFragment.newInstance()
            trackBottomSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
        }
        binding.cardRel3.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_TITLE, "Vở bài tập Vật lý đại cương 1")
                putExtra(EXTRA_PRICE, 0L)
                putExtra(EXTRA_CONDITION, "Tặng 0đ")
                putExtra(EXTRA_LOCATION, "Cổng KTX")
                putExtra(EXTRA_IMAGE_RES, R.drawable.img_product_tai_lieu_triet)
            }
            startActivity(intent)
        }
        binding.cardRel4.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(EXTRA_TITLE, "Combo Đề thi & Đáp án Giải tích")
                putExtra(EXTRA_PRICE, 35000L)
                putExtra(EXTRA_CONDITION, "Tốt")
                putExtra(EXTRA_LOCATION, "Thư viện trung tâm")
                putExtra(EXTRA_IMAGE_RES, R.drawable.img_search_res_5)
            }
            startActivity(intent)
        }
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_IS_FAVORITE = "extra_is_favorite"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_PRICE = "extra_price"
        const val EXTRA_ORIGINAL_PRICE = "extra_original_price"
        const val EXTRA_DISCOUNT = "extra_discount"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_LOCATION = "extra_location"
        const val EXTRA_IMAGE_RES = "extra_image_res"
    }
}

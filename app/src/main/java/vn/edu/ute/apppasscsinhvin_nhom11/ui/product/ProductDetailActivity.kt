package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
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
import vn.edu.ute.apppasscsinhvin_nhom11.ui.search.SearchResultsActivity
import java.text.DecimalFormat

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private var isFavorite = false
    private var favoriteCount = 12
    private var productId: String = ""
    private var productTitle: String = ""
    private var isDescriptionExpanded = true

    private val galleryImages = mutableListOf<Int>()
    private var galleryAdapter: RecyclerView.Adapter<GalleryViewHolder>? = null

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
        galleryAdapter = object : RecyclerView.Adapter<GalleryViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
                val itemBinding = ItemDetailGalleryImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return GalleryViewHolder(itemBinding)
            }

            override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
                holder.binding.ivGalleryImage.setImageResource(galleryImages[position])
            }

            override fun getItemCount() = galleryImages.size
        }

        binding.vpDetailGallery.adapter = galleryAdapter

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
        val primaryImage = intent.getIntExtra(EXTRA_IMAGE_RES, 0)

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

        // Setup gallery images, description and specifications according to the product
        galleryImages.clear()
        when {
            title.contains("casio", ignoreCase = true) || title.contains("máy tính", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_detail_rel_2,
                    R.drawable.img_search_res_2,
                    R.drawable.img_detail_rel_2
                ))
                binding.tvDetailDescription.text = "Máy tính Casio fx-580VN X chính hãng Bitex tem chống giả đầy đủ. Dùng tốt qua các kỳ thi đại cương, phím nảy êm, màn hình hiển thị số rõ nét, tặng kèm nắp trượt bảo vệ và pin sơ cua chưa bóc tem."
                binding.tvSpecKey1.text = "Thương hiệu"
                binding.tvSpecVal1.text = "Casio Nhật Bản"
                binding.tvSpecKey2.text = "Bảo hành"
                binding.tvSpecVal2.text = "Bitex 12 tháng"
                binding.tvSpecKey3.text = "Dòng máy"
                binding.tvSpecVal3.text = "fx-580VN X"
                binding.tvSpecKey4.text = "Phụ kiện"
                binding.tvSpecVal4.text = "Nắp trượt + Pin"
            }
            title.contains("đại số", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_detail_rel_1,
                    R.drawable.img_search_res_1,
                    R.drawable.img_detail_giai_tich_1
                ))
                binding.tvDetailDescription.text = "Pass lại giáo trình Đại số tuyến tính dùng cho sinh viên năm nhất khối kỹ thuật và kinh tế. Sách được bọc bìa cẩn thận, không quăn góc, chữ in rõ nét, có ghi chú bài tập tự luyện và dạng đề thi qua các năm."
                binding.tvSpecKey1.text = "Số trang"
                binding.tvSpecVal1.text = "260 trang"
                binding.tvSpecKey2.text = "Năm xuất bản"
                binding.tvSpecVal2.text = "2023"
                binding.tvSpecKey3.text = "Nhà xuất bản"
                binding.tvSpecVal3.text = "NXB Bách Khoa"
                binding.tvSpecKey4.text = "Môn học"
                binding.tvSpecVal4.text = "Đại số tuyến tính"
            }
            title.contains("vật lý", ignoreCase = true) || title.contains("vở bài tập", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_detail_rel_3,
                    R.drawable.img_product_tai_lieu_triet,
                    R.drawable.img_detail_rel_3
                ))
                binding.tvDetailDescription.text = "Tặng miễn phí vở bài tập và giải đề Vật lý đại cương 1 cho các bạn tân sinh viên. Tài liệu ghi chép cẩn thận công thức trọng tâm và lời giải mẫu các bài toán nhiệt học, cơ học."
                binding.tvSpecKey1.text = "Hình thức"
                binding.tvSpecVal1.text = "Tặng 0đ"
                binding.tvSpecKey2.text = "Nội dung"
                binding.tvSpecVal2.text = "Cơ & Nhiệt học"
                binding.tvSpecKey3.text = "Tài liệu"
                binding.tvSpecVal3.text = "Vở chép + Đề thi"
                binding.tvSpecKey4.text = "Đối tượng"
                binding.tvSpecVal4.text = "Sinh viên năm 1"
            }
            title.contains("combo", ignoreCase = true) || title.contains("đề thi", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_detail_rel_4,
                    R.drawable.img_search_res_5,
                    R.drawable.img_detail_giai_tich_2
                ))
                binding.tvDetailDescription.text = "Tổng hợp bộ đề thi giữa kỳ, cuối kỳ môn Toán cao cấp và Giải tích có đáp án chi tiết và hướng dẫn giải nhanh bấm máy. Giúp ôn thi cấp tốc đạt kết quả cao."
                binding.tvSpecKey1.text = "Số lượng đề"
                binding.tvSpecVal1.text = "25 đề thi thử"
                binding.tvSpecKey2.text = "Có đáp án"
                binding.tvSpecVal2.text = "100% chi tiết"
                binding.tvSpecKey3.text = "Định dạng"
                binding.tvSpecVal3.text = "Gáy xoắn A4"
                binding.tvSpecKey4.text = "Môn học"
                binding.tvSpecVal4.text = "Toán & Giải tích"
            }
            title.contains("bình", ignoreCase = true) || title.contains("lock", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_binh_giu_nhiet,
                    R.drawable.img_listing_binh_giu_nhiet
                ))
                binding.tvDetailDescription.text = "Bình giữ nhiệt Lock&Lock dung tích 500ml, giữ nóng 8 tiếng, giữ lạnh 12 tiếng. Lõi Inox 304 cao cấp an toàn cho sức khỏe, nắp có gioăng silicon chống tràn nước tuyệt đối."
                binding.tvSpecKey1.text = "Thương hiệu"
                binding.tvSpecVal1.text = "Lock&Lock"
                binding.tvSpecKey2.text = "Dung tích"
                binding.tvSpecVal2.text = "500ml"
                binding.tvSpecKey3.text = "Chất liệu"
                binding.tvSpecVal3.text = "Inox 304"
                binding.tvSpecKey4.text = "Giữ nhiệt"
                binding.tvSpecVal4.text = "Nóng 8h / Lạnh 12h"
            }
            title.contains("nồi cơm", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_noi_com_dien
                ))
                binding.tvDetailDescription.text = "Nồi cơm điện mini 1L phù hợp cho 1-2 sinh viên ở trọ hoặc KTX. Lòng nồi chống dính ceramic dày dặn, nấu cơm nhanh và tiết kiệm điện."
                binding.tvSpecKey1.text = "Dung tích"
                binding.tvSpecVal1.text = "1.0 Lít"
                binding.tvSpecKey2.text = "Công suất"
                binding.tvSpecVal2.text = "300W"
                binding.tvSpecKey3.text = "Lòng nồi"
                binding.tvSpecVal3.text = "Chống dính"
                binding.tvSpecKey4.text = "Tình trạng"
                binding.tvSpecVal4.text = "Hoạt động tốt"
            }
            title.contains("bàn", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_ban_hoc_gap,
                    R.drawable.img_listing_ban_gap
                ))
                binding.tvDetailDescription.text = "Bàn học gấp chân chữ U chắc chắn, có khe để iPad/điện thoại và chỗ để ly nước tiện lợi. Bề mặt phủ melamine chống nước và chống xước."
                binding.tvSpecKey1.text = "Kích thước"
                binding.tvSpecVal1.text = "60 x 40 x 28 cm"
                binding.tvSpecKey2.text = "Chất liệu"
                binding.tvSpecVal2.text = "Gỗ MDF + Thép"
                binding.tvSpecKey3.text = "Tính năng"
                binding.tvSpecVal3.text = "Gấp gọn"
                binding.tvSpecKey4.text = "Tiện ích"
                binding.tvSpecVal4.text = "Khe để tablet"
            }
            title.contains("tai nghe", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_tai_nghe,
                    R.drawable.img_listing_tai_nghe_sony
                ))
                binding.tvDetailDescription.text = "Tai nghe chân cắm Type-C tương thích tốt mọi dòng điện thoại Android và laptop. Âm bass ấm, micro đàm thoại rõ ràng khi học online."
                binding.tvSpecKey1.text = "Kết nối"
                binding.tvSpecVal1.text = "Cổng Type-C"
                binding.tvSpecKey2.text = "Chất âm"
                binding.tvSpecVal2.text = "Bass ấm, Mic rõ"
                binding.tvSpecKey3.text = "Chiều dài"
                binding.tvSpecVal3.text = "1.2 mét"
                binding.tvSpecKey4.text = "Phụ kiện"
                binding.tvSpecVal4.text = "Kèm nút đệm"
            }
            title.contains("triết", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_tai_lieu_triet,
                    R.drawable.img_listing_de_cuong
                ))
                binding.tvDetailDescription.text = "Bộ tài liệu tóm tắt sơ đồ tư duy môn Triết học Mác - Lênin kèm ngân hàng câu hỏi trắc nghiệm và tự luận có gợi ý làm bài."
                binding.tvSpecKey1.text = "Hình thức"
                binding.tvSpecVal1.text = "Tặng 0đ"
                binding.tvSpecKey2.text = "Số trang"
                binding.tvSpecVal2.text = "85 trang"
                binding.tvSpecKey3.text = "Môn học"
                binding.tvSpecVal3.text = "Triết học Mác"
                binding.tvSpecKey4.text = "Phương pháp"
                binding.tvSpecVal4.text = "Sơ đồ Mindmap"
            }
            else -> {
                if (primaryImage != 0) {
                    galleryImages.add(primaryImage)
                }
                galleryImages.addAll(listOf(
                    R.drawable.img_detail_giai_tich_1,
                    R.drawable.img_detail_giai_tich_2,
                    R.drawable.img_detail_giai_tich_3,
                    R.drawable.img_detail_giai_tich_4
                ))
            }
        }
        galleryAdapter?.notifyDataSetChanged()
        binding.tvImageCounter.text = "1 / ${galleryImages.size}"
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

        // Related Items ("Tin tương tự quanh bạn")
        binding.btnViewAllRelated.setOnClickListener {
            val intent = Intent(this, SearchResultsActivity::class.java).apply {
                putExtra(SearchResultsActivity.EXTRA_QUERY, "đồ dùng sinh viên quanh campus")
            }
            startActivity(intent)
        }

        binding.cardRel1.setOnClickListener {
            openProductDetail(
                title = "Giáo trình Đại số tuyến tính",
                price = 45000L,
                originalPrice = 90000L,
                condition = "Mới 90%",
                location = "KTX Khu A",
                imageRes = R.drawable.img_detail_rel_1
            )
        }

        binding.cardRel2.setOnClickListener {
            openProductDetail(
                title = "Máy tính Casio fx-580VN X",
                price = 380000L,
                originalPrice = 650000L,
                condition = "Như mới 98%",
                location = "Thư viện trung tâm",
                imageRes = R.drawable.img_detail_rel_2
            )
        }

        binding.cardRel3.setOnClickListener {
            openProductDetail(
                title = "Vở bài tập Vật lý đại cương 1",
                price = 0L,
                originalPrice = 0L,
                condition = "Tặng 0đ",
                location = "Cổng KTX",
                imageRes = R.drawable.img_detail_rel_3
            )
        }

        binding.cardRel4.setOnClickListener {
            openProductDetail(
                title = "Combo Đề thi & Đáp án Giải tích",
                price = 30000L,
                originalPrice = 60000L,
                condition = "Tốt",
                location = "KTX B",
                imageRes = R.drawable.img_detail_rel_4
            )
        }
    }

    private fun openProductDetail(
        title: String,
        price: Long,
        originalPrice: Long,
        condition: String,
        location: String,
        imageRes: Int
    ) {
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra(EXTRA_ID, "prod_${title.hashCode()}")
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_PRICE, price)
            if (originalPrice > 0) putExtra(EXTRA_ORIGINAL_PRICE, originalPrice)
            putExtra(EXTRA_CONDITION, condition)
            putExtra(EXTRA_LOCATION, location)
            putExtra(EXTRA_IMAGE_RES, imageRes)
            putExtra(EXTRA_IS_FAVORITE, vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite("prod_${title.hashCode()}", title))
        }
        startActivity(intent)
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

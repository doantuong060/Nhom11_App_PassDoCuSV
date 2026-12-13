package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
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
import vn.edu.ute.apppasscsinhvin_nhom11.ui.common.ListingReportHelper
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
    private val galleryMediaList = mutableListOf<Pair<String?, Int>>()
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

        setupDataFromIntent()
        setupGallery()
        setupClickEvents()
    }

    private fun setupGallery() {
        galleryAdapter = object : RecyclerView.Adapter<GalleryViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GalleryViewHolder {
                val itemBinding = ItemDetailGalleryImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return GalleryViewHolder(itemBinding)
            }

            override fun onBindViewHolder(holder: GalleryViewHolder, position: Int) {
                if (galleryMediaList.isNotEmpty() && position in galleryMediaList.indices) {
                    val (uri, fallbackRes) = galleryMediaList[position]
                    vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                        holder.binding.ivGalleryImage,
                        null,
                        uri,
                        fallbackRes
                    )
                } else if (position in galleryImages.indices) {
                    holder.binding.ivGalleryImage.setImageResource(galleryImages[position])
                }
            }

            override fun getItemCount() = if (galleryMediaList.isNotEmpty()) galleryMediaList.size else galleryImages.size
        }

        binding.vpDetailGallery.adapter = galleryAdapter
        val initialCount = if (galleryMediaList.isNotEmpty()) galleryMediaList.size else galleryImages.size
        if (initialCount > 0) {
            binding.vpDetailGallery.setCurrentItem(0, false)
            binding.tvImageCounter.text = "1 / $initialCount"
        }

        binding.vpDetailGallery.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val total = if (galleryMediaList.isNotEmpty()) galleryMediaList.size else galleryImages.size
                binding.tvImageCounter.text = "${position + 1} / $total"
            }
        })
    }

    class GalleryViewHolder(val binding: ItemDetailGalleryImageBinding) : RecyclerView.ViewHolder(binding.root)

    private fun setupDataFromIntent() {
        productId = intent.getStringExtra(EXTRA_ID)
            ?: intent.getStringExtra("PRODUCT_ID")
            ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE)
            ?: intent.getStringExtra("PRODUCT_TITLE")
            ?: intent.getStringExtra("extra_product_title")
            ?: "Giáo trình Giải tích 1 & 2"
        productTitle = title
        val price = intent.getLongExtra(EXTRA_PRICE, 100000L)
        val originalPrice = intent.getLongExtra(EXTRA_ORIGINAL_PRICE, 0L)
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
        binding.tvDetailLocationTime.text = "$location • Đăng 2 giờ trước"
        binding.tvLocationCampus.text = location

        // Update category tag dynamically
        binding.tvDetailCategory.text = when {
            title.contains("giáo trình", true) || title.contains("sách", true) || title.contains("đại số", true) ||
                    title.contains("giải tích", true) || title.contains("triết", true) || title.contains("cấu trúc", true) ||
                    title.contains("c++", true) || title.contains("lập trình", true) || title.contains("đề thi", true) -> "Sách & Giáo trình"
            title.contains("casio", true) || title.contains("máy tính", true) || title.contains("tai nghe", true) -> "Đồ điện tử & Phụ kiện"
            title.contains("bình", true) || title.contains("lock", true) || title.contains("nồi cơm", true) -> "Đồ dùng KTX & Gia dụng"
            title.contains("bàn", true) || title.contains("dụng cụ", true) || title.contains("thước", true) -> "Dụng cụ học tập"
            else -> "Đồ dùng sinh viên"
        }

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
            title.contains("giải tích", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_giai_tich,
                    R.drawable.img_detail_giai_tich_1,
                    R.drawable.img_detail_giai_tich_2,
                    R.drawable.img_detail_giai_tich_3
                ))
                binding.tvDetailDescription.text = "Bộ giáo trình Giải tích 1 & 2 bản chuẩn NXB Giáo Dục dành cho sinh viên kỹ thuật. Sách giữ gìn cẩn thận, giải thích lý thuyết trực quan và bài tập có lời giải mẫu rõ ràng."
                binding.tvSpecKey1.text = "Số trang"
                binding.tvSpecVal1.text = "320 trang"
                binding.tvSpecKey2.text = "Năm xuất bản"
                binding.tvSpecVal2.text = "2023"
                binding.tvSpecKey3.text = "Nhà xuất bản"
                binding.tvSpecVal3.text = "NXB Giáo Dục"
                binding.tvSpecKey4.text = "Môn học"
                binding.tvSpecVal4.text = "Giải tích 1 & 2"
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
            title.contains("dụng cụ", ignoreCase = true) || title.contains("thước", ignoreCase = true) || title.contains("vẽ", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_product_dung_cu_ve,
                    R.drawable.img_detail_giai_tich_2
                ))
                binding.tvDetailDescription.text = "Bộ dụng cụ vẽ kỹ thuật bao gồm thước chữ T 60cm, eke tam giác chuẩn độ và compa kỹ thuật. Phù hợp cho sinh viên ngành Cơ khí, Xây dựng, Kiến trúc."
                binding.tvSpecKey1.text = "Chất liệu"
                binding.tvSpecVal1.text = "Nhựa Acrylic & Thép"
                binding.tvSpecKey2.text = "Kích thước"
                binding.tvSpecVal2.text = "Thước T 60cm"
                binding.tvSpecKey3.text = "Tình trạng"
                binding.tvSpecVal3.text = "Tốt 95%"
                binding.tvSpecKey4.text = "Ngành học"
                binding.tvSpecVal4.text = "Cơ khí / Kỹ thuật"
            }
            title.contains("cấu trúc", ignoreCase = true) || title.contains("thuật toán", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_search_res_4,
                    R.drawable.img_detail_giai_tich_3
                ))
                binding.tvDetailDescription.text = "Giáo trình Cấu trúc dữ liệu và Giải thuật khối ngành CNTT & TT. Sách bìa mềm, giải thích chi tiết cây nhị phân, đồ thị, thuật toán sắp xếp và mã giả trực quan."
                binding.tvSpecKey1.text = "Số trang"
                binding.tvSpecVal1.text = "295 trang"
                binding.tvSpecKey2.text = "Ngôn ngữ demo"
                binding.tvSpecVal2.text = "C++ / Java"
                binding.tvSpecKey3.text = "NXB"
                binding.tvSpecVal3.text = "ĐHQG"
                binding.tvSpecKey4.text = "Chuyên ngành"
                binding.tvSpecVal4.text = "Khoa học Máy tính"
            }
            title.contains("c++", ignoreCase = true) || title.contains("lập trình", ignoreCase = true) || title.contains("python", ignoreCase = true) -> {
                galleryImages.addAll(listOf(
                    if (primaryImage != 0) primaryImage else R.drawable.img_search_res_1,
                    R.drawable.img_search_res_2,
                    R.drawable.img_search_res_6
                ))
                binding.tvDetailDescription.text = "Giáo trình Lập trình C++ & Hướng đối tượng chuẩn Đại học Bách Khoa. Sách cung cấp lý thuyết chi tiết từ cơ bản đến nâng cao, có code mẫu giải thuật, bài tập thực hành kèm đĩa CD/link drive tài liệu."
                binding.tvSpecKey1.text = "Số trang"
                binding.tvSpecVal1.text = "340 trang"
                binding.tvSpecKey2.text = "Ngôn ngữ"
                binding.tvSpecVal2.text = "C++ / OOP"
                binding.tvSpecKey3.text = "Nhà xuất bản"
                binding.tvSpecVal3.text = "NXB Bách Khoa"
                binding.tvSpecKey4.text = "Khối ngành"
                binding.tvSpecVal4.text = "CNTT & Kỹ thuật"
            }
            else -> {
                val fallbackImg = if (primaryImage != 0) primaryImage else R.drawable.img_search_res_1
                galleryImages.add(fallbackImg)
                if (primaryImage != 0) {
                    galleryImages.add(primaryImage)
                }
                binding.tvDetailDescription.text = "Bài đăng thanh lý đồ dùng sinh viên chính chủ: $title. Tình trạng $condition, bảo quản tốt, hỗ trợ xem trực tiếp và giao dịch nhanh chóng tại khuôn viên campus."
                binding.tvSpecKey1.text = "Tình trạng"
                binding.tvSpecVal1.text = condition
                binding.tvSpecKey2.text = "Khu vực"
                binding.tvSpecVal2.text = location
                binding.tvSpecKey3.text = "Giao dịch"
                binding.tvSpecVal3.text = "Trực tiếp Campus"
                binding.tvSpecKey4.text = "Hỗ trợ"
                binding.tvSpecVal4.text = "Kiểm tra trước"
            }
        }
        galleryAdapter?.notifyDataSetChanged()
        binding.tvImageCounter.text = "1 / ${galleryImages.size}"

        setupRelatedProducts(title)
    }

    private fun renderRelatedFromDb(items: List<vn.edu.ute.apppasscsinhvin_nhom11.model.Product>) {
        val selected = items.take(4)
        val df = DecimalFormat("#,###")

        val cards = listOf(binding.cardRel1, binding.cardRel2, binding.cardRel3, binding.cardRel4)
        val images = listOf(binding.ivRelImage1, binding.ivRelImage2, binding.ivRelImage3, binding.ivRelImage4)
        val locs = listOf(binding.tvRelLocation1, binding.tvRelLocation2, binding.tvRelLocation3, binding.tvRelLocation4)
        val titles = listOf(binding.tvRelTitle1, binding.tvRelTitle2, binding.tvRelTitle3, binding.tvRelTitle4)
        val prices = listOf(binding.tvRelPrice1, binding.tvRelPrice2, binding.tvRelPrice3, binding.tvRelPrice4)

        for (i in cards.indices) {
            if (i < selected.size) {
                val p = selected[i]
                cards[i].visibility = View.VISIBLE
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                    images[i],
                    null,
                    p.imageUri,
                    p.imageResId ?: R.drawable.img_product_giai_tich
                )
                locs[i].text = p.location.substringBefore("–").trim().take(18)
                titles[i].text = p.title
                prices[i].text = if (p.isFree || p.price == 0L) "Miễn phí" else "${df.format(p.price)}đ"
                val listener = View.OnClickListener {
                    openProductDetailFromDb(p)
                }
                cards[i].setOnClickListener(listener)
                images[i].setOnClickListener(listener)
                titles[i].setOnClickListener(listener)
            } else {
                cards[i].visibility = View.GONE
            }
        }
    }

    private fun openProductDetailFromDb(p: vn.edu.ute.apppasscsinhvin_nhom11.model.Product) {
        Toast.makeText(this, "Xem: ${p.title}", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, ProductDetailActivity::class.java).apply {
            putExtra(EXTRA_ID, p.id)
            putExtra(EXTRA_TITLE, p.title)
            putExtra(EXTRA_PRICE, p.price)
            p.originalPrice?.let { putExtra(EXTRA_ORIGINAL_PRICE, it) }
            p.discountPercent?.let { putExtra(EXTRA_DISCOUNT, it) }
            putExtra(EXTRA_CONDITION, p.condition)
            putExtra(EXTRA_LOCATION, p.location)
            putExtra(EXTRA_IMAGE_RES, p.imageResId ?: R.drawable.img_product_giai_tich)
            putExtra(EXTRA_IS_FAVORITE, vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.isFavorite(p))
        }
        startActivity(intent)
    }

    private fun loadListingDetailFromDatabase() {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
            val bundle = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getListingDetail(
                context = this@ProductDetailActivity,
                listingId = productId.takeIf { it.isNotBlank() },
                titleFallback = productTitle.takeIf { it.isNotBlank() }
            ) ?: return@launchInActivity

            val listing = bundle.listing
            val seller = bundle.seller

            productId = listing.id
            productTitle = listing.title
            loadedPrice = listing.price
            loadedOriginalPrice = listing.originalPrice ?: 0L
            loadedDiscountPercent = listing.discountPercent ?: 0
            loadedCondition = listing.condition
            loadedLocation = listing.hubName
            loadedCategoryId = listing.categoryId
            loadedPrimaryImageRes = vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.resolveDrawableId(
                this@ProductDetailActivity,
                listing.primaryImageResName
            )
            loadedSellerId = listing.sellerId
            loadedSellerName = seller?.fullName ?: "Sinh viên UniTrade"

            binding.tvDetailTitle.text = listing.title
            binding.tvDetailCategory.text = when (listing.categoryId) {
                "books" -> "Sách & Giáo trình"
                "electronics" -> "Đồ điện tử & Phụ kiện"
                "dorm" -> "Đồ dùng KTX & Gia dụng"
                "tools" -> "Dụng cụ học tập"
                "fashion" -> "Thời trang & Đồng phục"
                else -> "Đồ dùng sinh viên"
            }

            val df = DecimalFormat("#,###")
            if (listing.isFree || listing.price == 0L) {
                binding.tvDetailPrice.text = "0đ (MIỄN PHÍ)"
            } else {
                binding.tvDetailPrice.text = "${df.format(listing.price)}đ"
            }
            if ((listing.originalPrice ?: 0L) > listing.price) {
                binding.tvDetailOriginalPrice.text = "${df.format(listing.originalPrice)}đ"
                binding.tvDetailOriginalPrice.paintFlags =
                    binding.tvDetailOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.tvDetailOriginalPrice.text = ""
            }

            binding.tvDetailDescription.text = listing.description
            binding.tvLocationCampus.text = listing.hubName
            binding.tvDetailLocationTime.text = "Đăng ${listing.timeAgoLabel}"
            binding.tvDetailViewCount.text = "${listing.viewCount} lượt xem"

            // Specs
            if (listing.specsText.isNotBlank()) {
                val pairs = listing.specsText.split(";;").mapNotNull { seg ->
                    val parts = seg.split("|")
                    if (parts.size >= 2) parts[0] to parts[1] else null
                }
                if (pairs.isNotEmpty()) {
                    binding.tvSpecKey1.text = pairs[0].first
                    binding.tvSpecVal1.text = pairs[0].second
                }
                if (pairs.size >= 2) {
                    binding.tvSpecKey2.text = pairs[1].first
                    binding.tvSpecVal2.text = pairs[1].second
                }
                if (pairs.size >= 3) {
                    binding.tvSpecKey3.text = pairs[2].first
                    binding.tvSpecVal3.text = pairs[2].second
                }
                if (pairs.size >= 4) {
                    binding.tvSpecKey4.text = pairs[3].first
                    binding.tvSpecVal4.text = pairs[3].second
                }
            }

            // Gallery (ưu tiên ảnh thực tế từ Camera/Thư viện nếu có)
            val fallbackRes = if (loadedPrimaryImageRes != 0) loadedPrimaryImageRes else R.drawable.img_product_giai_tich
            val mediaEntries = buildList {
                listing.primaryImageUri?.takeIf { it.isNotBlank() }?.let { uri ->
                    add(uri to fallbackRes)
                }
                listing.galleryImagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { token ->
                    if (token.startsWith("file:") || token.startsWith("content:") || token.startsWith("http")) {
                        add(token to fallbackRes)
                    } else {
                        val resId = vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.resolveDrawableId(
                            this@ProductDetailActivity,
                            token
                        )
                        add(null to resId)
                    }
                }
            }.distinct()
            if (mediaEntries.isNotEmpty()) {
                galleryMediaList.clear()
                galleryMediaList.addAll(mediaEntries)
                galleryAdapter?.notifyDataSetChanged()
                binding.tvImageCounter.text = "1 / ${galleryMediaList.size}"
            }

            // Seller block
            if (seller != null) {
                binding.tvSellerName.text = seller.fullName
                binding.ivSellerVerifiedBadge.visibility =
                    if (seller.verificationStatus == "VERIFIED") View.VISIBLE else View.GONE
                binding.tvSellerSchoolFaculty.text =
                    "${seller.batch.substringBefore(" ")} ${seller.faculty.removePrefix("Khoa ")} · ${seller.university}"
                binding.tvSellerRating.text = String.format(java.util.Locale.US, "%.1f ★", seller.ratingAvg)
                binding.tvSellerReviewCount.text = "${seller.reviewCount} đánh giá"
                binding.tvSellerResponseSpeed.text = seller.responseSpeedText
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                    this@ProductDetailActivity,
                    binding.ivSellerAvatar,
                    seller.avatarResName,
                    seller.avatarUri,
                    R.drawable.img_detail_seller_avatar
                )
            }

            isFavorite = bundle.isFavorite
            favoriteCount = listing.saveCount
            updateFavoriteUI(isFavorite)
            renderRelatedFromDb(bundle.relatedProducts)
        }
    }

    data class RelatedItem(
        val title: String,
        val price: Long,
        val originalPrice: Long,
        val condition: String,
        val location: String,
        val badge: String,
        val imageRes: Int,
        val isFree: Boolean = false
    )

    private fun setupRelatedProducts(currentTitle: String) {
        val allRelatedPool = listOf(
            RelatedItem(
                title = "Giáo trình Giải tích 1 & 2",
                price = 100000L,
                originalPrice = 180000L,
                condition = "Tốt",
                location = "Thư viện ĐH Bách khoa",
                badge = "Thư viện",
                imageRes = R.drawable.img_product_giai_tich
            ),
            RelatedItem(
                title = "Giáo trình Đại số tuyến tính",
                price = 45000L,
                originalPrice = 90000L,
                condition = "Mới 90%",
                location = "KTX Khu A",
                badge = "KTX A",
                imageRes = R.drawable.img_detail_rel_1
            ),
            RelatedItem(
                title = "Máy tính Casio fx-580VN X",
                price = 380000L,
                originalPrice = 650000L,
                condition = "Như mới 98%",
                location = "Thư viện trung tâm",
                badge = "Thư viện",
                imageRes = R.drawable.img_detail_rel_2
            ),
            RelatedItem(
                title = "Vở bài tập Vật lý đại cương 1",
                price = 0L,
                originalPrice = 0L,
                condition = "Tặng 0đ",
                location = "Cổng KTX",
                badge = "🎁 Tặng",
                imageRes = R.drawable.img_detail_rel_3,
                isFree = true
            ),
            RelatedItem(
                title = "Combo Đề thi & Đáp án Giải tích",
                price = 30000L,
                originalPrice = 60000L,
                condition = "Tốt",
                location = "KTX Khu B",
                badge = "KTX B",
                imageRes = R.drawable.img_detail_rel_4
            ),
            RelatedItem(
                title = "Bộ tài liệu Ôn thi Triết & Đề cương",
                price = 0L,
                originalPrice = 0L,
                condition = "Khá",
                location = "Cổng KTX",
                badge = "🎁 Tặng",
                imageRes = R.drawable.img_product_tai_lieu_triet,
                isFree = true
            ),
            RelatedItem(
                title = "Bình giữ nhiệt Lock&Lock 500ml",
                price = 80000L,
                originalPrice = 150000L,
                condition = "Như mới",
                location = "Ký túc xá khu B",
                badge = "KTX khu B",
                imageRes = R.drawable.img_product_binh_giu_nhiet
            ),
            RelatedItem(
                title = "Nồi cơm điện mini 1L Lock&Lock",
                price = 180000L,
                originalPrice = 350000L,
                condition = "Tốt",
                location = "Ký túc xá",
                badge = "Ký túc xá",
                imageRes = R.drawable.img_product_noi_com_dien
            ),
            RelatedItem(
                title = "Bàn học gấp gọn sinh viên",
                price = 220000L,
                originalPrice = 300000L,
                condition = "Như mới",
                location = "Sảnh A1",
                badge = "Sảnh A1",
                imageRes = R.drawable.img_product_ban_hoc_gap
            ),
            RelatedItem(
                title = "Tai nghe Type-C chống ồn nhẹ",
                price = 60000L,
                originalPrice = 120000L,
                condition = "Tốt",
                location = "Căng tin",
                badge = "Căng tin",
                imageRes = R.drawable.img_product_tai_nghe
            ),
            RelatedItem(
                title = "Bộ dụng cụ vẽ Kỹ thuật & Thước chữ T",
                price = 75000L,
                originalPrice = 130000L,
                condition = "Tốt",
                location = "Xưởng cơ khí UTE",
                badge = "UTE",
                imageRes = R.drawable.img_product_dung_cu_ve
            ),
            RelatedItem(
                title = "Giáo trình Cấu trúc dữ liệu & Giải thuật",
                price = 55000L,
                originalPrice = 110000L,
                condition = "Như mới",
                location = "Khuôn viên VKU",
                badge = "VKU",
                imageRes = R.drawable.img_search_res_4
            )
        )

        // Filter out items that match the current product
        val filtered = allRelatedPool.filter { item ->
            !item.title.contains(currentTitle, ignoreCase = true) &&
            !currentTitle.contains(item.title, ignoreCase = true)
        }

        // Prioritize items of same category (books/study vs dorm/gadget)
        val isCurrentDorm = currentTitle.contains("bình", true) || currentTitle.contains("nồi", true) ||
                currentTitle.contains("bàn", true) || currentTitle.contains("tai nghe", true)

        val selected = if (isCurrentDorm) {
            val dorms = filtered.filter { it.title.contains("bình", true) || it.title.contains("nồi", true) || it.title.contains("bàn", true) || it.title.contains("tai nghe", true) }
            val others = filtered.filter { it !in dorms }
            (dorms + others).take(4)
        } else {
            val study = filtered.filter { !it.title.contains("bình", true) && !it.title.contains("nồi", true) }
            val others = filtered.filter { it !in study }
            (study + others).take(4)
        }

        val df = DecimalFormat("#,###")

        binding.cardRel1.visibility = if (selected.isNotEmpty()) View.VISIBLE else View.GONE
        if (selected.isNotEmpty()) {
            val item = selected[0]
            binding.ivRelImage1.setImageResource(item.imageRes)
            binding.tvRelLocation1.text = item.badge
            binding.tvRelTitle1.text = item.title
            binding.tvRelPrice1.text = if (item.isFree || item.price == 0L) "Miễn phí" else "${df.format(item.price)}đ"
            val clickListener = View.OnClickListener {
                openProductDetail(item.title, item.price, item.originalPrice, item.condition, item.location, item.imageRes)
            }
            binding.cardRel1.setOnClickListener(clickListener)
            binding.ivRelImage1.setOnClickListener(clickListener)
            binding.tvRelTitle1.setOnClickListener(clickListener)
        }

        binding.cardRel2.visibility = if (selected.size >= 2) View.VISIBLE else View.GONE
        if (selected.size >= 2) {
            val item = selected[1]
            binding.ivRelImage2.setImageResource(item.imageRes)
            binding.tvRelLocation2.text = item.badge
            binding.tvRelTitle2.text = item.title
            binding.tvRelPrice2.text = if (item.isFree || item.price == 0L) "Miễn phí" else "${df.format(item.price)}đ"
            val clickListener = View.OnClickListener {
                openProductDetail(item.title, item.price, item.originalPrice, item.condition, item.location, item.imageRes)
            }
            binding.cardRel2.setOnClickListener(clickListener)
            binding.ivRelImage2.setOnClickListener(clickListener)
            binding.tvRelTitle2.setOnClickListener(clickListener)
        }

        binding.cardRel3.visibility = if (selected.size >= 3) View.VISIBLE else View.GONE
        if (selected.size >= 3) {
            val item = selected[2]
            binding.ivRelImage3.setImageResource(item.imageRes)
            binding.tvRelLocation3.text = item.badge
            binding.tvRelTitle3.text = item.title
            binding.tvRelPrice3.text = if (item.isFree || item.price == 0L) "Miễn phí" else "${df.format(item.price)}đ"
            val clickListener = View.OnClickListener {
                openProductDetail(item.title, item.price, item.originalPrice, item.condition, item.location, item.imageRes)
            }
            binding.cardRel3.setOnClickListener(clickListener)
            binding.ivRelImage3.setOnClickListener(clickListener)
            binding.tvRelTitle3.setOnClickListener(clickListener)
        }

        binding.cardRel4.visibility = if (selected.size >= 4) View.VISIBLE else View.GONE
        if (selected.size >= 4) {
            val item = selected[3]
            binding.ivRelImage4.setImageResource(item.imageRes)
            binding.tvRelLocation4.text = item.badge
            binding.tvRelTitle4.text = item.title
            binding.tvRelPrice4.text = if (item.isFree || item.price == 0L) "Miễn phí" else "${df.format(item.price)}đ"
            val clickListener = View.OnClickListener {
                openProductDetail(item.title, item.price, item.originalPrice, item.condition, item.location, item.imageRes)
            }
            binding.cardRel4.setOnClickListener(clickListener)
            binding.ivRelImage4.setOnClickListener(clickListener)
            binding.tvRelTitle4.setOnClickListener(clickListener)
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

    private var loadedPrice: Long = 100000L
    private var loadedOriginalPrice: Long = 0L
    private var loadedDiscountPercent: Int = 0
    private var loadedCondition: String = "Tốt"
    private var loadedLocation: String = "Ký túc xá"
    private var loadedCategoryId: String = "books"
    private var loadedPrimaryImageRes: Int = R.drawable.img_product_giai_tich
    private var loadedSellerId: String = "u_nam"
    private var loadedSellerName: String = "Trần Hoàng Nam"

    private fun setupClickEvents() {
        loadedPrice = intent.getLongExtra(EXTRA_PRICE, 100000L)
        loadedOriginalPrice = intent.getLongExtra(EXTRA_ORIGINAL_PRICE, 0L)
        loadedDiscountPercent = intent.getIntExtra(EXTRA_DISCOUNT, 0)
        loadedCondition = intent.getStringExtra(EXTRA_CONDITION) ?: "Tốt"
        loadedLocation = intent.getStringExtra(EXTRA_LOCATION) ?: "Ký túc xá"
        loadedPrimaryImageRes = intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.img_product_giai_tich)
        loadListingDetailFromDatabase()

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
                price = loadedPrice,
                originalPrice = loadedOriginalPrice.takeIf { it > 0 },
                discountPercent = loadedDiscountPercent.takeIf { it > 0 },
                condition = loadedCondition,
                location = loadedLocation,
                timeAgo = "Vừa xong",
                imageResId = loadedPrimaryImageRes,
                isFavorite = isFavorite,
                sellerId = loadedSellerId,
                categoryId = loadedCategoryId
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
            val intent = Intent(this, SellerProfileActivity::class.java).apply {
                putExtra("extra_seller_id", loadedSellerId)
                putExtra("EXTRA_SELLER_ID", loadedSellerId)
                putExtra("extra_seller_name", loadedSellerName)
            }
            startActivity(intent)
        }

        // Contact Seller
        binding.btnContactSeller.setOnClickListener {
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("extra_seller_id", loadedSellerId)
                putExtra("extra_seller_name", loadedSellerName)
                putExtra("extra_listing_id", productId)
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
            val options = arrayOf(
                "Theo dõi giảm giá / trạng thái",
                "Báo cáo tin đăng vi phạm",
                "Chia sẻ tin đăng này"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn tin đăng")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val trackBottomSheet = TrackItemBottomSheetFragment.newInstance(
                                listingId = productId.ifEmpty { "prod_${productTitle.hashCode()}" },
                                title = binding.tvDetailTitle.text.toString(),
                                price = loadedPrice,
                                originalPrice = loadedOriginalPrice,
                                condition = loadedCondition,
                                location = loadedLocation,
                                imageResId = loadedPrimaryImageRes,
                                categorySchool = "${binding.tvDetailCategory.text} • $loadedLocation"
                            )
                            trackBottomSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
                        }
                        1 -> {
                            ListingReportHelper.showReportDialog(
                                activity = this,
                                listingId = productId,
                                listingTitle = binding.tvDetailTitle.text.toString(),
                                ownerId = loadedSellerId
                            )
                        }
                        else -> binding.btnShareProduct.performClick()
                    }
                }
                .show()
        }

        // Related Items ("Tin tương tự quanh bạn")
        binding.btnViewAllRelated.setOnClickListener {
            val intent = Intent(this, SearchResultsActivity::class.java).apply {
                putExtra(SearchResultsActivity.EXTRA_QUERY, "")
                putExtra(SearchResultsActivity.EXTRA_CATEGORY_ID, loadedCategoryId)
            }
            startActivity(intent)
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
        Toast.makeText(this, "Xem: $title", Toast.LENGTH_SHORT).show()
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

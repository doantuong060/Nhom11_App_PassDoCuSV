package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemComboDetailRowBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.common.ListingReportHelper
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.TrackItemBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity

class ComboDetailActiveActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnShareCombo: ImageView

    private lateinit var vpComboGallery: ViewPager2
    private lateinit var tvComboImageBadge: TextView
    private lateinit var dotViews: List<View>

    private val comboGalleryImages = mutableListOf<Pair<String?, Int>>(
        null to R.drawable.img_detail_giai_tich_1,
        null to R.drawable.img_detail_rel_2,
        null to R.drawable.img_combo_lamp,
        null to R.drawable.img_listing_binh_giu_nhiet
    )

    private lateinit var btnFavorite: LinearLayout
    private lateinit var ivFavoriteIcon: ImageView
    private lateinit var tvFavoriteCount: TextView
    private lateinit var btnMenuMore: ImageView

    private lateinit var tvComboTitle: TextView
    private lateinit var tvComboPrice: TextView
    private lateinit var tvComboOriginalPrice: TextView
    private lateinit var tvComboSavingBadge: TextView
    private lateinit var tvComboTimeSchool: TextView
    private lateinit var tvComboCountBadge: TextView
    private lateinit var containerComboDetailItems: LinearLayout
    private lateinit var tvComboDescription: TextView
    private lateinit var tvComboLocationMain: TextView
    private lateinit var tvComboLocationSub: TextView
    private lateinit var ivComboSellerAvatar: ImageView
    private lateinit var tvComboSellerName: TextView
    private lateinit var tvComboSellerBadge: TextView
    private lateinit var tvComboSellerSchool: TextView
    private lateinit var tvComboSellerRating: TextView

    private lateinit var btnViewSellerProfile: TextView
    private lateinit var chipMsgQuick1: TextView
    private lateinit var chipMsgQuick2: TextView

    private lateinit var btnTrackPrice: MaterialButton
    private lateinit var btnContactSeller: MaterialButton

    private var comboId: String = "combo_ktx_4"
    private var sellerId: String = "u_hoangnam"
    private var sellerName: String = "Trần Hoàng Nam"
    private var comboPrice: Long = 220000L
    private var comboOriginalPrice: Long = 350000L
    private var primaryImageRes: Int = R.drawable.img_combo_preview_hero
    private var isFavorite = false
    private var favoriteCount = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combo_detail_active)

        comboId = intent.getStringExtra(EXTRA_COMBO_ID).orEmpty()
        initViews()
        setupListeners()
        loadComboFromDatabase()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnShareCombo = findViewById(R.id.btnShareCombo)

        btnFavorite = findViewById(R.id.btnFavorite)
        ivFavoriteIcon = findViewById(R.id.ivFavoriteIcon)
        tvFavoriteCount = findViewById(R.id.tvFavoriteCount)
        btnMenuMore = findViewById(R.id.btnMenuMore)

        tvComboTitle = findViewById(R.id.tvComboTitle)
        tvComboPrice = findViewById(R.id.tvComboPrice)
        tvComboOriginalPrice = findViewById(R.id.tvComboOriginalPrice)
        tvComboSavingBadge = findViewById(R.id.tvComboSavingBadge)
        tvComboTimeSchool = findViewById(R.id.tvComboTimeSchool)
        tvComboCountBadge = findViewById(R.id.tvComboCountBadge)
        containerComboDetailItems = findViewById(R.id.containerComboDetailItems)
        tvComboDescription = findViewById(R.id.tvComboDescription)
        tvComboLocationMain = findViewById(R.id.tvComboLocationMain)
        tvComboLocationSub = findViewById(R.id.tvComboLocationSub)
        ivComboSellerAvatar = findViewById(R.id.ivComboSellerAvatar)
        tvComboSellerName = findViewById(R.id.tvComboSellerName)
        tvComboSellerBadge = findViewById(R.id.tvComboSellerBadge)
        tvComboSellerSchool = findViewById(R.id.tvComboSellerSchool)
        tvComboSellerRating = findViewById(R.id.tvComboSellerRating)

        btnViewSellerProfile = findViewById(R.id.btnViewSellerProfile)
        chipMsgQuick1 = findViewById(R.id.chipMsgQuick1)
        chipMsgQuick2 = findViewById(R.id.chipMsgQuick2)

        btnTrackPrice = findViewById(R.id.btnTrackPrice)
        btnContactSeller = findViewById(R.id.btnContactSeller)

        vpComboGallery = findViewById(R.id.vpComboGallery)
        tvComboImageBadge = findViewById(R.id.tvComboImageBadge)
        dotViews = listOf(
            findViewById(R.id.dotCombo0),
            findViewById(R.id.dotCombo1),
            findViewById(R.id.dotCombo2),
            findViewById(R.id.dotCombo3)
        )
        setupComboGallery()
    }

    private fun loadComboFromDatabase() {
        lifecycleScope.launch {
            val targetId = comboId.takeIf { it.isNotBlank() }
                ?: ProductRepository.getMyCombos(this@ComboDetailActiveActivity).firstOrNull()?.first?.id
                ?: "combo_ktx_4"
            val bundle = ProductRepository.getListingDetail(this@ComboDetailActiveActivity, targetId, null)
                ?: return@launch
            val listing = bundle.listing
            val seller = bundle.seller
            val items = bundle.comboItems

            comboId = listing.id
            comboPrice = listing.price
            comboOriginalPrice = listing.originalPrice ?: listing.price
            sellerId = listing.sellerId
            sellerName = seller?.fullName ?: "Sinh viên UniTrade"
            primaryImageRes = DrawableResolver.resolveDrawableId(this@ComboDetailActiveActivity, listing.primaryImageResName)

            tvComboTitle.text = listing.title
            tvComboPrice.text = SecurityUtils.formatVnd(listing.price)
            if (comboOriginalPrice > listing.price) {
                tvComboOriginalPrice.visibility = View.VISIBLE
                tvComboOriginalPrice.text = SecurityUtils.formatVnd(comboOriginalPrice)
                tvComboOriginalPrice.paintFlags = tvComboOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                val diff = comboOriginalPrice - listing.price
                val pct = listing.discountPercent ?: ((diff * 100) / comboOriginalPrice).toInt()
                tvComboSavingBadge.visibility = View.VISIBLE
                tvComboSavingBadge.text = "Tiết kiệm ${SecurityUtils.formatVnd(diff)} (-$pct%)"
            } else {
                tvComboOriginalPrice.visibility = View.GONE
                tvComboSavingBadge.visibility = View.GONE
            }

            tvComboTimeSchool.text = "🕒 ${listing.timeAgoLabel} · ${seller?.university ?: "Đại học Bách khoa – ĐH Đà Nẵng"}"
            tvComboDescription.text = listing.description
            tvComboLocationMain.text = listing.meetingSpotsCsv.ifBlank { listing.hubName }
            tvComboLocationSub.text = "Khuôn viên ${seller?.university ?: "Đại học Bách khoa (ĐH Đà Nẵng)"}"

            if (seller != null) {
                tvComboSellerName.text = seller.fullName
                tvComboSellerBadge.visibility = if (seller.verificationStatus == "VERIFIED") View.VISIBLE else View.GONE
                tvComboSellerSchool.text = "${seller.batch.substringBefore(" ")} ${seller.faculty.removePrefix("Khoa ")} · ${seller.university}"
                tvComboSellerRating.text = "★ ${seller.ratingAvg} (${seller.reviewCount} đánh giá) · ${seller.itemsTradedCount} đã bán"
                DrawableResolver.bindImage(
                    this@ComboDetailActiveActivity,
                    ivComboSellerAvatar,
                    seller.avatarResName,
                    seller.avatarUri,
                    R.drawable.img_detail_seller_avatar
                )
            }

            if (items.isNotEmpty()) {
                tvComboCountBadge.text = "Gồm ${items.size} món"
                while (containerComboDetailItems.childCount > 2) {
                    containerComboDetailItems.removeViewAt(2)
                }
                val newImages = mutableListOf<Pair<String?, Int>>()
                listing.primaryImageUri?.takeIf { it.isNotBlank() }?.let { uri ->
                    newImages.add(uri to primaryImageRes)
                }
                for (it in items) {
                    val imgRes = DrawableResolver.resolveDrawableId(this@ComboDetailActiveActivity, it.imageResName)
                    newImages.add(it.imageUri?.takeIf { u -> u.isNotBlank() } to imgRes)
                    val row = ItemComboDetailRowBinding.inflate(
                        LayoutInflater.from(this@ComboDetailActiveActivity),
                        containerComboDetailItems,
                        false
                    )
                    DrawableResolver.bindImage(row.ivComboItemThumb, it.imageResName, it.imageUri, imgRes)
                    row.tvComboItemTitle.text = it.itemTitle
                    row.tvComboItemCondition.text = it.itemCondition
                    row.tvComboItemSub.text = "Không bán lẻ · Giá lẻ ~${SecurityUtils.formatVnd(it.estimatedPrice)}"
                    containerComboDetailItems.addView(row.root)
                }
                if (newImages.isNotEmpty()) {
                    comboGalleryImages.clear()
                    comboGalleryImages.addAll(newImages.distinct())
                    vpComboGallery.adapter?.notifyDataSetChanged()
                    tvComboImageBadge.text = "1/${comboGalleryImages.size} ảnh"
                }
            }

            isFavorite = bundle.isFavorite
            favoriteCount = listing.saveCount
            refreshFavoriteIcon()
        }
    }

    private fun refreshFavoriteIcon() {
        if (isFavorite) {
            ivFavoriteIcon.setImageResource(R.drawable.ic_favorite_filled)
            ivFavoriteIcon.setColorFilter(Color.parseColor("#E11D48"))
        } else {
            ivFavoriteIcon.setImageResource(R.drawable.ic_favorite_border)
            ivFavoriteIcon.setColorFilter(Color.parseColor("#475569"))
        }
        tvFavoriteCount.text = favoriteCount.toString()
    }

    private fun setupComboGallery() {
        vpComboGallery.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_detail_gallery_image, parent, false)
                return object : RecyclerView.ViewHolder(view) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val iv = holder.itemView.findViewById<ImageView>(R.id.ivGalleryImage)
                val (uri, resId) = comboGalleryImages[position]
                DrawableResolver.bindImage(iv, null, uri, resId)
                iv.scaleType = ImageView.ScaleType.CENTER_CROP
            }

            override fun getItemCount(): Int = comboGalleryImages.size
        }

        vpComboGallery.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                tvComboImageBadge.text = "${position + 1}/${comboGalleryImages.size} ảnh"
                updateIndicatorDots(position)
            }
        })
    }

    private fun updateIndicatorDots(selectedIndex: Int) {
        val density = resources.displayMetrics.density
        for (i in dotViews.indices) {
            val dot = dotViews[i]
            val params = dot.layoutParams
            if (i == selectedIndex) {
                params.width = (16 * density).toInt()
                dot.setBackgroundResource(R.drawable.bg_indicator_active)
            } else {
                params.width = (6 * density).toInt()
                dot.setBackgroundResource(R.drawable.bg_indicator_inactive)
            }
            dot.layoutParams = params
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnShareCombo.setOnClickListener {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Xem combo thanh lý cực hời: ${tvComboTitle.text} trên UniTrade!")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Chia sẻ combo này"))
        }

        btnFavorite.setOnClickListener {
            isFavorite = !isFavorite
            FavoriteManager.setFavorite(comboId.ifBlank { "combo_ktx_4" }, tvComboTitle.text.toString(), isFavorite)
            if (isFavorite) {
                favoriteCount++
                Toast.makeText(this, "Đã lưu combo vào Yêu thích", Toast.LENGTH_SHORT).show()
            } else {
                favoriteCount = (favoriteCount - 1).coerceAtLeast(0)
                Toast.makeText(this, "Đã bỏ lưu combo", Toast.LENGTH_SHORT).show()
            }
            refreshFavoriteIcon()
        }

        btnMenuMore.setOnClickListener {
            val options = arrayOf("Quản lý danh sách combo & nhu cầu", "Báo cáo tin đăng", "Sao chép liên kết")
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn bài đăng")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity::class.java).apply {
                                putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity.EXTRA_TARGET_TAB, 1)
                            }
                            startActivity(intent)
                        }
                        1 -> {
                            ListingReportHelper.showReportDialog(
                                activity = this,
                                listingId = comboId,
                                listingTitle = tvComboTitle.text.toString(),
                                ownerId = sellerId
                            )
                        }
                        else -> Toast.makeText(this, "Đã sao chép liên kết combo!", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        btnViewSellerProfile.setOnClickListener {
            val intent = Intent(this, SellerProfileActivity::class.java).apply {
                putExtra("extra_seller_id", sellerId)
                putExtra("EXTRA_SELLER_ID", sellerId)
                putExtra("extra_seller_name", sellerName)
            }
            startActivity(intent)
        }

        btnTrackPrice.setOnClickListener {
            val trackSheet = TrackItemBottomSheetFragment.newInstance(
                listingId = comboId,
                title = tvComboTitle.text.toString(),
                price = comboPrice,
                originalPrice = comboOriginalPrice,
                condition = "Combo",
                location = tvComboLocationMain.text.toString(),
                imageResId = primaryImageRes
            )
            trackSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
        }

        btnContactSeller.setOnClickListener {
            openChatWithSeller("Chào bạn, mình quan tâm đến combo ${tvComboTitle.text}!")
        }

        chipMsgQuick1.setOnClickListener { openChatWithSeller(chipMsgQuick1.text.toString()) }
        chipMsgQuick2.setOnClickListener { openChatWithSeller(chipMsgQuick2.text.toString()) }
    }

    private fun openChatWithSeller(initialMessage: String) {
        val intent = Intent(this, DirectChatActivity::class.java).apply {
            putExtra(DirectChatActivity.EXTRA_SELLER_ID, sellerId)
            putExtra(DirectChatActivity.EXTRA_SELLER_NAME, sellerName)
            putExtra(DirectChatActivity.EXTRA_LISTING_ID, comboId)
            putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, tvComboTitle.text.toString())
            putExtra(DirectChatActivity.EXTRA_INITIAL_MESSAGE, initialMessage)
        }
        startActivity(intent)
    }

    companion object {
        const val EXTRA_COMBO_ID = "extra_combo_id"
    }
}

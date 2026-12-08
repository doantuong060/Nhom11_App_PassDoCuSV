package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemDemandSuggestionCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class DemandDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnMenuTop: ImageView
    private lateinit var switchDemandNotice: SwitchCompat

    private lateinit var tvDemandTitle: TextView
    private lateinit var tvDemandTagVisibility: TextView
    private lateinit var tvDemandTagDuration: TextView
    private lateinit var tvDemandCategory: TextView
    private lateinit var tvDemandCondition: TextView
    private lateinit var tvDemandMaxPrice: TextView
    private lateinit var tvDemandLocation: TextView
    private lateinit var tvDemandMatchesBadge: TextView
    private lateinit var tvSellerChatsCountBadge: TextView

    private lateinit var btnSortSuggestions: TextView
    private lateinit var containerDynamicSuggestions: LinearLayout
    private lateinit var cardSuggestion1: LinearLayout
    private lateinit var cardSuggestion2: LinearLayout
    private lateinit var cardSuggestion3: LinearLayout

    private lateinit var itemChatSeller1: LinearLayout
    private lateinit var itemChatSeller2: LinearLayout
    private lateinit var btnOpenAllChat: TextView

    private lateinit var btnCloseDemand: TextView
    private lateinit var btnMarkBought: MaterialButton

    private var demandId: String = ""
    private var currentSortMode = 0 // 0: lowest price, 1: condition, 2: newest
    private var currentMatches = listOf<Pair<ListingEntity, UserEntity?>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demand_detail)

        demandId = intent.getStringExtra(EXTRA_DEMAND_ID).orEmpty()
        initViews()
        setupDataFromIntent()
        setupListeners()
        loadDemandFromDatabase()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnMenuTop = findViewById(R.id.btnMenuTop)
        switchDemandNotice = findViewById(R.id.switchDemandNotice)

        tvDemandTitle = findViewById(R.id.tvDemandTitle)
        tvDemandTagVisibility = findViewById(R.id.tvDemandTagVisibility)
        tvDemandTagDuration = findViewById(R.id.tvDemandTagDuration)
        tvDemandCategory = findViewById(R.id.tvDemandCategory)
        tvDemandCondition = findViewById(R.id.tvDemandCondition)
        tvDemandMaxPrice = findViewById(R.id.tvDemandMaxPrice)
        tvDemandLocation = findViewById(R.id.tvDemandLocation)
        tvDemandMatchesBadge = findViewById(R.id.tvDemandMatchesBadge)
        tvSellerChatsCountBadge = findViewById(R.id.tvSellerChatsCountBadge)

        btnSortSuggestions = findViewById(R.id.btnSortSuggestions)
        containerDynamicSuggestions = findViewById(R.id.containerDynamicSuggestions)
        cardSuggestion1 = findViewById(R.id.cardSuggestion1)
        cardSuggestion2 = findViewById(R.id.cardSuggestion2)
        cardSuggestion3 = findViewById(R.id.cardSuggestion3)

        cardSuggestion1.visibility = View.GONE
        cardSuggestion2.visibility = View.GONE
        cardSuggestion3.visibility = View.GONE

        itemChatSeller1 = findViewById(R.id.itemChatSeller1)
        itemChatSeller2 = findViewById(R.id.itemChatSeller2)
        btnOpenAllChat = findViewById(R.id.btnOpenAllChat)

        btnCloseDemand = findViewById(R.id.btnCloseDemand)
        btnMarkBought = findViewById(R.id.btnMarkBought)
    }

    private fun setupDataFromIntent() {
        val itemName = intent.getStringExtra(EXTRA_ITEM_NAME)
        val maxPrice = intent.getStringExtra(EXTRA_MAX_PRICE)
        val category = intent.getStringExtra(EXTRA_CATEGORY)
        val condition = intent.getStringExtra(EXTRA_CONDITION)
        val scopeDuration = intent.getStringExtra(EXTRA_SCOPE_DURATION)
        val visibility = intent.getStringExtra(EXTRA_VISIBILITY)

        if (!itemName.isNullOrEmpty()) tvDemandTitle.text = itemName
        if (!maxPrice.isNullOrEmpty()) {
            tvDemandMaxPrice.text = if (maxPrice.startsWith("Dưới")) maxPrice else "Dưới $maxPrice"
        }
        if (!category.isNullOrEmpty()) tvDemandCategory.text = category
        if (!condition.isNullOrEmpty()) tvDemandCondition.text = condition
        if (!scopeDuration.isNullOrEmpty()) {
            tvDemandLocation.text = scopeDuration
            val parts = scopeDuration.split("·")
            if (parts.size > 1) tvDemandTagDuration.text = "⏳ Còn ${parts[1].trim()}"
        }
        if (!visibility.isNullOrEmpty()) {
            tvDemandTagVisibility.text = if (visibility.contains("Công khai", ignoreCase = true)) "🌐 Công khai" else "🔒 Riêng tư"
        }
    }

    private fun loadDemandFromDatabase() {
        lifecycleScope.launch {
            val demand = demandId.takeIf { it.isNotBlank() }?.let {
                EngagementRepository.getDemandById(this@DemandDetailActivity, it)
            } ?: EngagementRepository.getMyDemands(this@DemandDetailActivity).firstOrNull()

            if (demand != null) {
                demandId = demand.id
                tvDemandTitle.text = demand.itemName
                tvDemandMaxPrice.text = "Dưới ${SecurityUtils.formatVnd(demand.maxPrice)}"
                tvDemandCategory.text = demand.categoryName
                tvDemandCondition.text = demand.minCondition
                tvDemandLocation.text = demand.schoolsCsv
                val daysLeft = ((demand.expiresAt - System.currentTimeMillis()) / 86_400_000L).toInt().coerceAtLeast(1)
                tvDemandTagDuration.text = "⏳ Còn $daysLeft ngày"
                tvDemandTagVisibility.text = if (demand.visibility == "PUBLIC") "🌐 Công khai" else "🔒 Riêng tư"
                switchDemandNotice.setOnCheckedChangeListener(null)
                switchDemandNotice.isChecked = !demand.isAlertPaused
                switchDemandNotice.setOnCheckedChangeListener { _, isChecked ->
                    lifecycleScope.launch {
                        EngagementRepository.toggleDemandPause(this@DemandDetailActivity, demandId, !isChecked)
                        Toast.makeText(
                            this@DemandDetailActivity,
                            if (isChecked) "Đã bật thông báo khớp đồ cũ!" else "Đã tạm dừng thông báo cho nhu cầu này.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                currentMatches = EngagementRepository.getDemandMatches(this@DemandDetailActivity, demandId)
                renderSuggestions()
            }
        }
    }

    private fun renderSuggestions() {
        containerDynamicSuggestions.removeAllViews()
        val sorted = when (currentSortMode) {
            0 -> currentMatches.sortedBy { it.first.price }
            1 -> currentMatches.sortedBy { it.first.condition }
            else -> currentMatches.sortedByDescending { it.first.createdAt }
        }

        tvDemandMatchesBadge.text = sorted.size.toString()

        if (sorted.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Hiện chưa có gợi ý mới. UniTrade sẽ thông báo khi có sinh viên đăng bài phù hợp."
                setTextColor(android.graphics.Color.parseColor("#64748B"))
                textSize = 13f
                setPadding(16, 36, 16, 36)
            }
            containerDynamicSuggestions.addView(emptyTv)
            return
        }

        for ((listing, seller) in sorted) {
            val card = ItemDemandSuggestionCardBinding.inflate(
                LayoutInflater.from(this),
                containerDynamicSuggestions,
                false
            )
            card.ivSugThumb.setImageResource(DrawableResolver.resolveDrawableId(this, listing.primaryImageResName))
            card.tvSugTitle.text = listing.title
            card.tvSugPrice.text = if (listing.isFree || listing.price == 0L) "Miễn phí 0đ" else SecurityUtils.formatVnd(listing.price)
            card.tvSugMeta.text = "🏛 ${listing.hubName} · ${listing.condition}"
            card.tvSugMatchBadge.text = if (listing.listingType == "COMBO") "📦 Combo phù hợp" else "✨ Khớp tiêu chí giá"

            card.btnDismissSug.setOnClickListener {
                lifecycleScope.launch {
                    EngagementRepository.dismissDemandMatch(this@DemandDetailActivity, demandId, listing.id)
                    currentMatches = currentMatches.filterNot { it.first.id == listing.id }
                    renderSuggestions()
                    Toast.makeText(this@DemandDetailActivity, "Đã ẩn gợi ý: ${listing.title}", Toast.LENGTH_SHORT).show()
                }
            }

            card.btnViewSugProduct.setOnClickListener {
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, listing.id)
                    putExtra(ProductDetailActivity.EXTRA_TITLE, listing.title)
                    putExtra(ProductDetailActivity.EXTRA_PRICE, listing.price)
                    listing.originalPrice?.let { putExtra(ProductDetailActivity.EXTRA_ORIGINAL_PRICE, it) }
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, listing.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, listing.hubName)
                }
                startActivity(intent)
            }

            card.btnChatSugSeller.setOnClickListener {
                val intent = Intent(this, DirectChatActivity::class.java).apply {
                    putExtra("extra_seller_id", listing.sellerId)
                    putExtra(DirectChatActivity.EXTRA_SELLER_NAME, seller?.fullName ?: "Người bán")
                    putExtra("extra_listing_id", listing.id)
                    putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, listing.title)
                }
                startActivity(intent)
            }

            containerDynamicSuggestions.addView(card.root)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnMenuTop.setOnClickListener {
            val options = arrayOf(
                "Xem tất cả nhu cầu & combo",
                "Tạm dừng / Bật quét thông báo",
                "Xóa nhu cầu này"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn nhu cầu")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(this, ComboAndDemandsActivity::class.java).apply {
                            putExtra(ComboAndDemandsActivity.EXTRA_TARGET_TAB, 0)
                        })
                        1 -> switchDemandNotice.toggle()
                        2 -> lifecycleScope.launch {
                            if (demandId.isNotBlank()) {
                                EngagementRepository.deleteDemand(this@DemandDetailActivity, demandId)
                            }
                            Toast.makeText(this@DemandDetailActivity, "Đã xóa nhu cầu!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
                .show()
        }

        btnSortSuggestions.setOnClickListener {
            val sortOptions = arrayOf("Giá từ thấp đến cao", "Độ mới ưu tiên", "Mới đăng gần nhất")
            AlertDialog.Builder(this)
                .setTitle("Sắp xếp gợi ý")
                .setItems(sortOptions) { _, which ->
                    currentSortMode = which
                    renderSuggestions()
                    Toast.makeText(this, "Đã sắp xếp theo: ${sortOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        val openSellerChat = { sellerId: String, sellerName: String ->
            val intent = Intent(this, DirectChatActivity::class.java).apply {
                putExtra("extra_seller_id", sellerId)
                putExtra(DirectChatActivity.EXTRA_SELLER_NAME, sellerName)
                putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, tvDemandTitle.text.toString())
            }
            startActivity(intent)
        }
        itemChatSeller1.setOnClickListener { openSellerChat("u_hoangnam", "Trần Hoàng Nam") }
        itemChatSeller2.setOnClickListener { openSellerChat("u_thaovy", "Phạm Thảo Vy") }

        btnOpenAllChat.setOnClickListener {
            Toast.makeText(this, "Xem các cuộc trò chuyện trong tab Tin nhắn", Toast.LENGTH_SHORT).show()
        }

        btnCloseDemand.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đóng nhu cầu")
                .setMessage("Bạn có chắc muốn đóng nhu cầu này? Hệ thống sẽ ngừng quét và gửi thông báo mới.")
                .setPositiveButton("Đóng nhu cầu") { _, _ ->
                    lifecycleScope.launch {
                        if (demandId.isNotBlank()) {
                            EngagementRepository.updateDemandStatus(this@DemandDetailActivity, demandId, "CLOSED")
                        }
                        Toast.makeText(this@DemandDetailActivity, "Đã đóng nhu cầu tìm kiếm!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .setNegativeButton("Giữ lại", null)
                .show()
        }

        btnMarkBought.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đã mua được món này?")
                .setMessage("Chúc mừng bạn! UniTrade sẽ chuyển nhu cầu sang trạng thái 'Đã mua'.")
                .setPositiveButton("Xác nhận đã mua") { _, _ ->
                    lifecycleScope.launch {
                        if (demandId.isNotBlank()) {
                            EngagementRepository.updateDemandStatus(this@DemandDetailActivity, demandId, "BOUGHT")
                        }
                        Toast.makeText(this@DemandDetailActivity, "Đã chuyển sang mục 'Đã mua được'!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    companion object {
        const val EXTRA_DEMAND_ID = "extra_demand_id"
        const val EXTRA_ITEM_NAME = "extra_item_name"
        const val EXTRA_MAX_PRICE = "extra_max_price"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_SCOPE_DURATION = "extra_scope_duration"
        const val EXTRA_VISIBILITY = "extra_visibility"
    }
}

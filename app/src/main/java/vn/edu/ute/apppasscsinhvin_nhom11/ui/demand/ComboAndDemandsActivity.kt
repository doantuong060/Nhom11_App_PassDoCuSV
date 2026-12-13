package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.BuyDemandEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityComboAndDemandsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemBuyDemandCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemMyComboCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.review.TransactionReviewActivity

class ComboAndDemandsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComboAndDemandsBinding
    private var currentTabIndex = 0
    private var currentDemandFilter = "ACTIVE" // ACTIVE, BOUGHT, CLOSED, ALL
    private var currentComboFilter = "ALL" // ALL, PENDING, ACTIVE, REVISION
    private var searchKeyword: String = ""
    private var maxPriceCap: Long? = null

    private var allDemands = listOf<BuyDemandEntity>()
    private var allCombos = listOf<Pair<ListingEntity, List<ComboItemEntity>>>()
    private val demandMatchCounts = mutableMapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            binding = ActivityComboAndDemandsBinding.inflate(layoutInflater)
            setContentView(binding.root)

            ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                binding.appBarLayout.setPadding(0, systemBars.top, 0, 0)
                insets
            }

            // Hide legacy static cards cleanly while keeping dynamic containers active
            binding.cardDemand1.visibility = View.GONE
            binding.cardDemand2.visibility = View.GONE
            binding.cardDemand3.visibility = View.GONE
            binding.cardDemand4.visibility = View.GONE
            binding.cardMyCombo1.visibility = View.GONE
            binding.cardMyCombo2.visibility = View.GONE
            binding.cardMyCombo3.visibility = View.GONE

            setupListeners()

            val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
            switchToTab(targetTab)
            loadAllDataFromDb()
        } catch (e: Exception) {
            Log.e("ComboAndDemandsActivity", "Error initializing views", e)
            Toast.makeText(this, "Không thể tải trang: ${e.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadAllDataFromDb()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
        switchToTab(targetTab)
        loadAllDataFromDb()
    }

    private fun loadAllDataFromDb() {
        lifecycleScope.launch {
            allDemands = EngagementRepository.getMyDemands(this@ComboAndDemandsActivity)
            val (activeCount, publicCount) = EngagementRepository.getDemandQuota(this@ComboAndDemandsActivity)
            demandMatchCounts.clear()
            for (d in allDemands) {
                demandMatchCounts[d.id] = EngagementRepository.getMatchCountForDemand(this@ComboAndDemandsActivity, d.id)
            }
            allCombos = ProductRepository.getMyCombos(this@ComboAndDemandsActivity)

            binding.badgeDemandsCount.text = allDemands.size.toString()
            binding.badgeCombosCount.text = allCombos.size.toString()
            binding.tvDemandQuotaText.text = "Đang theo dõi $activeCount/10 · Công khai $publicCount/3 nhu cầu"
            binding.pbDemandQuota.progress = activeCount.coerceIn(0, 10)

            val pendingDemandCount = allDemands.count { it.status == "PENDING" || it.status == "FLAGGED" }
            val boughtCount = allDemands.count { it.status == "BOUGHT" }
            val closedCount = allDemands.count { it.status == "CLOSED" || it.status == "HIDDEN" }
            binding.chipFilterActive.text = "Đang hoạt động (${activeCount + pendingDemandCount})"
            binding.chipFilterBought.text = "Đã mua ($boughtCount)"
            binding.chipFilterClosed.text = "Đã đóng ($closedCount)"

            val pendingCombos = allCombos.count { it.first.status == "PENDING" }
            val activeCombos = allCombos.count { it.first.status == "ACTIVE" }
            val revisionCombos = allCombos.count { it.first.status == "REVISION" }
            binding.tvComboSummaryBanner.text =
                "Bạn có ${allCombos.size} combo: $activeCombos đang bán, $revisionCombos cần sửa"
            binding.chipComboFilterAll.text = "Tất cả (${allCombos.size})"
            binding.chipComboFilterPending.text = "Chờ duyệt ($pendingCombos)"
            binding.chipComboFilterSelling.text = "Đang bán ($activeCombos)"
            binding.chipComboFilterNeedEdit.text = "Cần sửa ($revisionCombos)"

            renderDemands()
            renderCombos()
        }
    }

    private fun renderDemands() {
        binding.containerDynamicDemands.removeAllViews()
        val normSearch = SecurityUtils.normalizeText(searchKeyword)
        val filtered = allDemands.filter { d ->
            val matchStatus = when (currentDemandFilter) {
                "ALL" -> true
                "ACTIVE" -> d.status == "ACTIVE" || d.status == "PENDING" || d.status == "FLAGGED"
                "CLOSED" -> d.status == "CLOSED" || d.status == "HIDDEN"
                else -> d.status == currentDemandFilter
            }
            val matchSearch = normSearch.isEmpty() || SecurityUtils.normalizeText(d.itemName).contains(normSearch)
            val matchPrice = maxPriceCap == null || d.maxPrice <= (maxPriceCap ?: Long.MAX_VALUE)
            matchStatus && matchSearch && matchPrice
        }

        if (filtered.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Không có nhu cầu nào trong mục này."
                setTextColor(Color.parseColor("#64748B"))
                textSize = 14f
                setPadding(16, 48, 16, 48)
                gravity = android.view.Gravity.CENTER
            }
            binding.containerDynamicDemands.addView(emptyTv)
            return
        }

        for (demand in filtered) {
            val itemBinding = ItemBuyDemandCardBinding.inflate(
                LayoutInflater.from(this),
                binding.containerDynamicDemands,
                false
            )
            itemBinding.tvDemandVisibilityBadge.text =
                if (demand.visibility == "PUBLIC") "Công khai" else "Riêng tư"
            val daysLeft = ((demand.expiresAt - System.currentTimeMillis()) / 86_400_000L).toInt().coerceAtLeast(1)
            itemBinding.tvDemandDurationBadge.text = when (demand.status) {
                "PENDING" -> "Chờ Admin duyệt"
                "FLAGGED" -> "AI cần kiểm tra"
                "HIDDEN" -> "BQT đã ẩn"
                "BOUGHT" -> "Đã mua"
                "CLOSED" -> "Đã đóng"
                else -> "Còn $daysLeft ngày"
            }

            val matchCount = demandMatchCounts[demand.id] ?: 0
            itemBinding.tvDemandMatchBadgeText.text = when {
                demand.status == "PENDING" -> "Chờ BQT duyệt"
                demand.status == "FLAGGED" -> "Đang kiểm duyệt"
                demand.status == "HIDDEN" -> "Đã tạm ẩn"
                demand.isAlertPaused -> "Tạm dừng báo"
                matchCount > 0 -> "$matchCount gợi ý mới"
                else -> "Đang quét"
            }

            itemBinding.tvDemandTitle.text = demand.itemName
            itemBinding.tvDemandSubtitle.text = "Dưới ${SecurityUtils.formatVnd(demand.maxPrice)} · ${demand.minCondition}"
            itemBinding.tvDemandFooterNote.text = if (matchCount > 0) {
                "Có $matchCount bài đăng phù hợp mức giá của bạn ›"
            } else {
                "${demand.schoolsCsv} · Tự động quét hàng ngày ›"
            }

            val openDetail = View.OnClickListener {
                val intent = Intent(this, DemandDetailActivity::class.java).apply {
                    putExtra(DemandDetailActivity.EXTRA_DEMAND_ID, demand.id)
                    putExtra(DemandDetailActivity.EXTRA_ITEM_NAME, demand.itemName)
                    putExtra(DemandDetailActivity.EXTRA_MAX_PRICE, SecurityUtils.formatVnd(demand.maxPrice))
                    putExtra(DemandDetailActivity.EXTRA_CATEGORY, demand.categoryName)
                    putExtra(DemandDetailActivity.EXTRA_CONDITION, demand.minCondition)
                    putExtra(DemandDetailActivity.EXTRA_SCOPE_DURATION, "${demand.schoolsCsv} · ${demand.durationDays} ngày")
                    putExtra(
                        DemandDetailActivity.EXTRA_VISIBILITY,
                        if (demand.visibility == "PUBLIC") "Công khai (nhận tin nhắn trực tiếp)" else "Riêng tư (chỉ nhận thông báo)"
                    )
                }
                startActivity(intent)
            }
            itemBinding.root.setOnClickListener(openDetail)
            itemBinding.layoutDemandSuggestionPreview.setOnClickListener(openDetail)
            itemBinding.btnMenuDemand.setOnClickListener { showDemandOptionsMenu(demand) }

            binding.containerDynamicDemands.addView(itemBinding.root)
        }
    }

    private fun renderCombos() {
        binding.containerDynamicCombos.removeAllViews()
        val normSearch = SecurityUtils.normalizeText(searchKeyword)
        val filtered = allCombos.filter { (combo, _) ->
            val matchStatus = when (currentComboFilter) {
                "PENDING" -> combo.status == "PENDING"
                "ACTIVE" -> combo.status == "ACTIVE"
                "REVISION" -> combo.status == "REVISION"
                else -> true
            }
            val matchSearch = normSearch.isEmpty() || combo.normalizedTitle.contains(normSearch)
            val matchPrice = maxPriceCap == null || combo.price <= (maxPriceCap ?: Long.MAX_VALUE)
            matchStatus && matchSearch && matchPrice
        }

        if (filtered.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Chưa có combo nào trong mục này."
                setTextColor(Color.parseColor("#64748B"))
                textSize = 14f
                setPadding(16, 48, 16, 48)
                gravity = android.view.Gravity.CENTER
            }
            binding.containerDynamicCombos.addView(emptyTv)
            return
        }

        for ((combo, items) in filtered) {
            val card = ItemMyComboCardBinding.inflate(
                LayoutInflater.from(this),
                binding.containerDynamicCombos,
                false
            )
            card.ivComboThumb.setImageResource(DrawableResolver.resolveDrawableId(this, combo.primaryImageResName))
            card.tvComboCountBadge.text = "Combo ${items.size.coerceAtLeast(2)} món"
            card.tvComboCardTitle.text = combo.title
            card.tvComboCardPrice.text = SecurityUtils.formatVnd(combo.price)
            val retail = combo.originalPrice ?: combo.price
            if (retail > combo.price) {
                card.tvComboCardOrigPrice.visibility = View.VISIBLE
                card.tvComboCardOrigPrice.text = SecurityUtils.formatVnd(retail)
                card.tvComboCardOrigPrice.paintFlags = card.tvComboCardOrigPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                card.tvComboCardOrigPrice.visibility = View.GONE
            }
            card.tvComboCardMeta.text = "👁 ${combo.viewCount} lượt xem · ${combo.hubName}"

            when (combo.status) {
                "REVISION" -> {
                    card.tvComboStatusBadge.text = "Cần sửa"
                    card.tvComboStatusBadge.setTextColor(Color.parseColor("#B91C1C"))
                    card.layoutComboRevisionBox.visibility = View.VISIBLE
                    card.tvComboRevisionReason.text = combo.revisionNote ?: "BQT yêu cầu bổ sung thông tin rõ hơn."
                    card.btnComboCardViewDetail.text = "Xem"
                    card.btnComboCardPrimary.text = "Sửa & gửi lại"
                    card.btnComboCardPrimary.setOnClickListener {
                        startActivity(Intent(this, CreateComboStep1Activity::class.java).apply {
                            putExtra(CreateComboStep1Activity.EXTRA_COMBO_ID, combo.id)
                        })
                    }
                }
                "PENDING" -> {
                    card.tvComboStatusBadge.text = "Chờ duyệt"
                    card.tvComboStatusBadge.setTextColor(Color.parseColor("#B45309"))
                    card.layoutComboRevisionBox.visibility = View.GONE
                    card.btnComboCardViewDetail.text = "Xem trước"
                    card.btnComboCardPrimary.text = "Sửa combo"
                    card.btnComboCardPrimary.setOnClickListener {
                        startActivity(Intent(this, CreateComboStep1Activity::class.java).apply {
                            putExtra(CreateComboStep1Activity.EXTRA_COMBO_ID, combo.id)
                        })
                    }
                }
                "SOLD" -> {
                    card.tvComboStatusBadge.text = "Đã bán"
                    card.tvComboStatusBadge.setTextColor(Color.parseColor("#475569"))
                    card.layoutComboRevisionBox.visibility = View.GONE
                    card.btnComboCardViewDetail.text = "Xem lại"
                    card.btnComboCardPrimary.text = "Đăng lại combo"
                    card.btnComboCardPrimary.setOnClickListener {
                        lifecycleScope.launch {
                            ProductRepository.relistCombo(this@ComboAndDemandsActivity, combo.id)
                            loadAllDataFromDb()
                            Toast.makeText(this@ComboAndDemandsActivity, "Đã đăng lại combo thành công!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                else -> {
                    card.tvComboStatusBadge.text = "● Đang bán"
                    card.tvComboStatusBadge.setTextColor(Color.parseColor("#15803D"))
                    card.layoutComboRevisionBox.visibility = View.GONE
                    card.btnComboCardViewDetail.text = "Xem chi tiết"
                    card.btnComboCardPrimary.text = "Đánh dấu đã bán"
                    card.btnComboCardPrimary.setOnClickListener {
                        lifecycleScope.launch {
                            val tx = ProductRepository.markListingCompleted(
                                context = this@ComboAndDemandsActivity,
                                listingId = combo.id,
                                partnerId = "u_hoangnam",
                                partnerName = "Trần Hoàng Nam",
                                soldOutsideApp = false,
                                isGiveAway = false
                            )
                            loadAllDataFromDb()
                            val intent = Intent(this@ComboAndDemandsActivity, TransactionReviewActivity::class.java).apply {
                                putExtra("extra_transaction_id", tx?.id ?: "")
                                putExtra("extra_listing_id", combo.id)
                                putExtra("extra_partner_id", "u_hoangnam")
                                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_TITLE, combo.title)
                                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_PRICE, SecurityUtils.formatVnd(combo.price))
                                putExtra(TransactionReviewActivity.EXTRA_PARTNER_NAME, "Trần Hoàng Nam")
                            }
                            startActivity(intent)
                        }
                    }
                }
            }

            val openComboDetail = View.OnClickListener {
                startActivity(Intent(this, ComboDetailActiveActivity::class.java).apply {
                    putExtra(ComboDetailActiveActivity.EXTRA_COMBO_ID, combo.id)
                })
            }
            card.root.setOnClickListener(openComboDetail)
            card.btnComboCardViewDetail.setOnClickListener(openComboDetail)
            card.btnComboMenu.setOnClickListener { showComboOptionsMenu(combo) }

            binding.containerDynamicCombos.addView(card.root)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSearch.setOnClickListener {
            val input = EditText(this).apply {
                hint = "Nhập tên nhu cầu hoặc combo..."
                setText(searchKeyword)
                setPadding(36, 24, 36, 24)
            }
            AlertDialog.Builder(this)
                .setTitle("Tìm kiếm")
                .setView(input)
                .setPositiveButton("Tìm") { _, _ ->
                    searchKeyword = input.text.toString().trim()
                    renderDemands()
                    renderCombos()
                }
                .setNegativeButton("Xóa lọc") { _, _ ->
                    searchKeyword = ""
                    renderDemands()
                    renderCombos()
                }
                .show()
        }

        binding.btnFilter.setOnClickListener {
            val filterOptions = arrayOf("Tất cả mức giá", "Dưới 100.000 đ", "Dưới 300.000 đ", "Dưới 500.000 đ")
            AlertDialog.Builder(this)
                .setTitle("Lọc danh sách theo giá")
                .setItems(filterOptions) { _, which ->
                    maxPriceCap = when (which) {
                        1 -> 100000L
                        2 -> 300000L
                        3 -> 500000L
                        else -> null
                    }
                    renderDemands()
                    renderCombos()
                    Toast.makeText(this, "Đã lọc: ${filterOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        binding.tabDemands.setOnClickListener { switchToTab(0) }
        binding.tabCombos.setOnClickListener { switchToTab(1) }

        val demandChips = listOf(binding.chipFilterActive, binding.chipFilterBought, binding.chipFilterClosed)
        binding.chipFilterActive.setOnClickListener {
            currentDemandFilter = if (currentDemandFilter == "ACTIVE") "ALL" else "ACTIVE"
            selectFilterChip(binding.chipFilterActive, demandChips)
            renderDemands()
        }
        binding.chipFilterBought.setOnClickListener {
            currentDemandFilter = if (currentDemandFilter == "BOUGHT") "ALL" else "BOUGHT"
            selectFilterChip(binding.chipFilterBought, demandChips)
            renderDemands()
        }
        binding.chipFilterClosed.setOnClickListener {
            currentDemandFilter = if (currentDemandFilter == "CLOSED") "ALL" else "CLOSED"
            selectFilterChip(binding.chipFilterClosed, demandChips)
            renderDemands()
        }

        val comboChips = listOf(
            binding.chipComboFilterAll,
            binding.chipComboFilterPending,
            binding.chipComboFilterSelling,
            binding.chipComboFilterNeedEdit
        )
        binding.chipComboFilterAll.setOnClickListener {
            currentComboFilter = "ALL"
            selectFilterChip(binding.chipComboFilterAll, comboChips)
            renderCombos()
        }
        binding.chipComboFilterPending.setOnClickListener {
            currentComboFilter = "PENDING"
            selectFilterChip(binding.chipComboFilterPending, comboChips)
            renderCombos()
        }
        binding.chipComboFilterSelling.setOnClickListener {
            currentComboFilter = "ACTIVE"
            selectFilterChip(binding.chipComboFilterSelling, comboChips)
            renderCombos()
        }
        binding.chipComboFilterNeedEdit.setOnClickListener {
            currentComboFilter = "REVISION"
            selectFilterChip(binding.chipComboFilterNeedEdit, comboChips)
            renderCombos()
        }

        binding.btnFabAddDemand.setOnClickListener {
            if (currentTabIndex == 0) {
                startActivity(Intent(this, PostBuyDemandActivity::class.java))
            } else {
                startActivity(Intent(this, CreateComboStep1Activity::class.java))
            }
        }
    }

    private fun switchToTab(tabIndex: Int) {
        currentTabIndex = tabIndex
        if (tabIndex == 0) {
            binding.tvTabDemandsTitle.setTextColor(Color.parseColor("#00875A"))
            binding.badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            binding.badgeDemandsCount.setTextColor(Color.WHITE)
            binding.indicatorDemands.visibility = View.VISIBLE

            binding.tvTabCombosTitle.setTextColor(Color.parseColor("#64748B"))
            binding.badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            binding.badgeCombosCount.setTextColor(Color.parseColor("#64748B"))
            binding.indicatorCombos.visibility = View.INVISIBLE

            binding.layoutTabDemandsContent.visibility = View.VISIBLE
            binding.layoutTabCombosContent.visibility = View.GONE

            binding.btnFabAddDemand.text = "  Đăng nhu cầu"
        } else {
            binding.tvTabDemandsTitle.setTextColor(Color.parseColor("#64748B"))
            binding.badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            binding.badgeDemandsCount.setTextColor(Color.parseColor("#64748B"))
            binding.indicatorDemands.visibility = View.INVISIBLE

            binding.tvTabCombosTitle.setTextColor(Color.parseColor("#00875A"))
            binding.badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            binding.badgeCombosCount.setTextColor(Color.WHITE)
            binding.indicatorCombos.visibility = View.VISIBLE

            binding.layoutTabDemandsContent.visibility = View.GONE
            binding.layoutTabCombosContent.visibility = View.VISIBLE

            binding.btnFabAddDemand.text = "  Tạo combo"
        }
    }

    private fun selectFilterChip(selectedChip: TextView, allChips: List<TextView>) {
        for (chip in allChips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_track_chip_selected)
                chip.setTextColor(Color.parseColor("#065F46"))
            } else {
                chip.setBackgroundResource(R.drawable.bg_track_chip_unselected)
                chip.setTextColor(Color.parseColor("#334155"))
            }
        }
    }

    private fun showDemandOptionsMenu(demand: BuyDemandEntity) {
        val pauseLabel = if (demand.isAlertPaused) "Bật lại thông báo quét" else "Tạm dừng quét thông báo"
        val options = arrayOf(pauseLabel, "Đánh dấu đã mua được", "Đóng nhu cầu", "Xóa nhu cầu")
        AlertDialog.Builder(this)
            .setTitle(demand.itemName)
            .setItems(options) { _, which ->
                lifecycleScope.launch {
                    when (which) {
                        0 -> EngagementRepository.toggleDemandPause(this@ComboAndDemandsActivity, demand.id, !demand.isAlertPaused)
                        1 -> EngagementRepository.updateDemandStatus(this@ComboAndDemandsActivity, demand.id, "BOUGHT")
                        2 -> EngagementRepository.updateDemandStatus(this@ComboAndDemandsActivity, demand.id, "CLOSED")
                        3 -> EngagementRepository.deleteDemand(this@ComboAndDemandsActivity, demand.id)
                    }
                    loadAllDataFromDb()
                    Toast.makeText(this@ComboAndDemandsActivity, "✓ Đã cập nhật \"${demand.itemName}\"", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun showComboOptionsMenu(combo: ListingEntity) {
        val options = arrayOf("Chỉnh sửa combo", "Đăng lại / Mở bán", "Đánh dấu đã bán", "Xóa combo")
        AlertDialog.Builder(this)
            .setTitle(combo.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> startActivity(Intent(this, CreateComboStep1Activity::class.java).apply {
                        putExtra(CreateComboStep1Activity.EXTRA_COMBO_ID, combo.id)
                    })
                    1 -> lifecycleScope.launch {
                        ProductRepository.relistCombo(this@ComboAndDemandsActivity, combo.id)
                        loadAllDataFromDb()
                    }
                    2 -> lifecycleScope.launch {
                        ProductRepository.markListingCompleted(this@ComboAndDemandsActivity, combo.id, "u_hoangnam", "Trần Hoàng Nam", false)
                        loadAllDataFromDb()
                    }
                    3 -> lifecycleScope.launch {
                        ProductRepository.deleteListing(this@ComboAndDemandsActivity, combo.id)
                        loadAllDataFromDb()
                    }
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }
}

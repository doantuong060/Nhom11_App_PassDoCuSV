package vn.edu.ute.apppasscsinhvin_nhom11.ui.listings

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import androidx.appcompat.app.AlertDialog
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMyListingsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemMyListingBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.post.ChoosePostTypeBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.review.TransactionReviewActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.search.FilterBottomSheetFragment

class MyListingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyListingsBinding

    data class ListingModel(
        val id: String,
        val title: String,
        val price: String,
        val priceColor: Int = Color.parseColor("#006947"),
        val isPriceStrikethrough: Boolean = false,
        val imageRes: Int,
        val badgeText: String,
        val badgeBgColor: Int = Color.parseColor("#CC29322D"),
        val badgeTextColor: Int = Color.parseColor("#E9F3EB"),
        val statusTab: String, // ACTIVE, PENDING, REVISION, SOLD, REMOVED, DRAFT
        val locationTime: String,
        val views: String = "",
        val saves: String = "",
        val noticeTitle: String? = null,
        val noticeDesc: String? = null,
        val noticeLink: String? = null,
        val reviewEstimate: String? = null,
        val btnSecondaryText: String? = null,
        val btnSecondaryIconRes: Int? = R.drawable.ic_edit,
        val btnPrimaryText: String? = null,
        val btnPrimaryBgColor: Int = Color.parseColor("#006947"),
        val btnPrimaryTextColor: Int = Color.parseColor("#FFFFFF"),
        val btnPrimaryIconRes: Int? = R.drawable.ic_check_circle,
        val isDimmed: Boolean = false
    )

    private val allListings = mutableListOf(
        // Card 1: Active Standard
        ListingModel(
            id = "1",
            title = "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
            price = "100.000 ₫",
            priceColor = Color.parseColor("#006947"),
            imageRes = R.drawable.img_listing_giai_tich,
            badgeText = "Như mới",
            badgeBgColor = Color.parseColor("#CC29322D"),
            badgeTextColor = Color.parseColor("#E9F3EB"),
            statusTab = "ACTIVE",
            locationTime = "Sảnh KTX Khu A • Đăng 2 giờ trước",
            views = "48 xem",
            saves = "12 lưu",
            btnSecondaryText = "Sửa tin",
            btnPrimaryText = "Đánh dấu đã bán",
            btnPrimaryBgColor = Color.parseColor("#006947"),
            btnPrimaryTextColor = Color.parseColor("#FFFFFF")
        ),
        // Card 2: Active Free give-away
        ListingModel(
            id = "2",
            title = "Tài liệu ôn thi & Đề cương Giải tích",
            price = "Miễn phí 0 ₫",
            priceColor = Color.parseColor("#825100"),
            imageRes = R.drawable.img_listing_de_cuong,
            badgeText = "Tặng 0đ",
            badgeBgColor = Color.parseColor("#FFDDB8"),
            badgeTextColor = Color.parseColor("#2A1700"),
            statusTab = "ACTIVE",
            locationTime = "Thư viện trung tâm • Đăng hôm qua",
            views = "86 xem",
            saves = "19 lưu",
            btnSecondaryText = "Sửa tin",
            btnPrimaryText = "Đánh dấu đã tặng",
            btnPrimaryBgColor = Color.parseColor("#A0F4CA"),
            btnPrimaryTextColor = Color.parseColor("#187250")
        ),
        // Card 3: Needs Revision Warning
        ListingModel(
            id = "3",
            title = "Đèn bàn tích điện chống cận",
            price = "85.000 ₫",
            priceColor = Color.parseColor("#141E19"),
            imageRes = R.drawable.img_listing_binh_giu_nhiet,
            badgeText = "Cần sửa",
            badgeBgColor = Color.parseColor("#BA1A1A"),
            badgeTextColor = Color.parseColor("#FFFFFF"),
            statusTab = "REVISION",
            locationTime = "KTX Khu B • Cập nhật 3 giờ trước",
            views = "32 xem",
            saves = "4 lưu",
            noticeTitle = "BQT yêu cầu sửa:",
            noticeDesc = "Ảnh bìa chụp bị mờ/chói lóa, vui lòng chụp lại rõ nguồn sạc và nhãn hiệu sản phẩm.",
            noticeLink = "Xem chi tiết lỗi & quy định ảnh",
            btnSecondaryText = "Xóa bài",
            btnSecondaryIconRes = R.drawable.ic_close,
            btnPrimaryText = "Sửa ngay",
            btnPrimaryBgColor = Color.parseColor("#BA1A1A"),
            btnPrimaryTextColor = Color.parseColor("#FFFFFF"),
            btnPrimaryIconRes = R.drawable.ic_edit
        ),
        // Card 4: Under Review
        ListingModel(
            id = "4",
            title = "Máy tính cầm tay Casio fx-580VN X",
            price = "380.000 ₫",
            priceColor = Color.parseColor("#006947"),
            imageRes = R.drawable.img_listing_tai_nghe_sony,
            badgeText = "Chờ duyệt",
            badgeBgColor = Color.parseColor("#825100"),
            badgeTextColor = Color.parseColor("#FFFFFF"),
            statusTab = "PENDING",
            locationTime = "Căng tin Khu B • Vừa đăng",
            views = "0 xem",
            saves = "0 lưu",
            reviewEstimate = "Dự kiến kiểm duyệt < 15 phút",
            btnSecondaryText = null,
            btnPrimaryText = "Hủy đăng tin",
            btnPrimaryBgColor = Color.parseColor("#E0EBE3"),
            btnPrimaryTextColor = Color.parseColor("#3D4A42"),
            btnPrimaryIconRes = R.drawable.ic_close
        ),
        // Card 5: Sold History
        ListingModel(
            id = "5",
            title = "Bình giữ nhiệt Lock&Lock 500ml",
            price = "70.000 ₫",
            priceColor = Color.parseColor("#6D7A71"),
            isPriceStrikethrough = true,
            imageRes = R.drawable.img_listing_binh_giu_nhiet,
            badgeText = "ĐÃ BÁN",
            badgeBgColor = Color.parseColor("#F5F5F5"),
            badgeTextColor = Color.parseColor("#141E19"),
            statusTab = "SOLD",
            locationTime = "Giao dịch 12/10 tại Căng tin SV",
            views = "142 xem",
            saves = "35 lưu",
            btnSecondaryText = null,
            btnPrimaryText = "Đăng lại tin tương tự",
            btnPrimaryBgColor = Color.parseColor("#FFFFFF"),
            btnPrimaryTextColor = Color.parseColor("#006947"),
            btnPrimaryIconRes = R.drawable.ic_refresh,
            isDimmed = true
        ),
        // Card 6: Removed / Policy Violation
        ListingModel(
            id = "6",
            title = "Đề thi nội bộ kèm lời giải đề 2023",
            price = "Vi phạm chính sách học thuật",
            priceColor = Color.parseColor("#BA1A1A"),
            imageRes = R.drawable.ic_shield_check,
            badgeText = "Bị gỡ",
            badgeBgColor = Color.parseColor("#BA1A1A"),
            badgeTextColor = Color.parseColor("#FFFFFF"),
            statusTab = "REMOVED",
            locationTime = "Hệ thống tự động gỡ ngày 08/10",
            views = "",
            saves = "",
            noticeTitle = "Lý do gỡ bài:",
            noticeDesc = "Vi phạm bản quyền đề thi khảo sát đánh giá nội bộ của khoa theo quy định sinh viên trường.",
            btnSecondaryText = null,
            btnPrimaryText = "Gửi khiếu nại",
            btnPrimaryBgColor = Color.parseColor("#FFDAD6"),
            btnPrimaryTextColor = Color.parseColor("#93000A"),
            btnPrimaryIconRes = R.drawable.ic_warning_amber,
            isDimmed = true
        )
    )

    private var currentFilterTab = "ALL" // ALL, ACTIVE, PENDING, REVISION, SOLD, REMOVED, DRAFT
    private var currentSearchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMyListingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupTabs()
        setupSearch()
        setupClickEvents()
        loadListingsFromDatabase()
    }

    override fun onResume() {
        super.onResume()
        loadListingsFromDatabase()
    }

    private val listingEntitiesById = mutableMapOf<String, vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity>()

    private fun loadListingsFromDatabase() {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
            val entities = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.getMyListings(
                context = this@MyListingsActivity,
                statusTab = "ALL",
                searchQuery = ""
            )
            listingEntitiesById.clear()
            allListings.clear()

            var viewsSum = 0
            var activeCount = 0
            var pendingCount = 0
            var revisionCount = 0
            var soldCount = 0
            var removedCount = 0
            var draftCount = 0

            for (e in entities) {
                listingEntitiesById[e.id] = e
                viewsSum += e.viewCount
                when (e.status) {
                    "ACTIVE" -> activeCount++
                    "PENDING" -> pendingCount++
                    "REVISION" -> revisionCount++
                    "SOLD", "GIVEN" -> soldCount++
                    "REMOVED" -> removedCount++
                    "DRAFT" -> draftCount++
                }
                allListings.add(entityToListingModel(e))
            }

            binding.tvWeeklyViewsCount.text = viewsSum.toString()
            binding.tvActiveListingsStatCount.text = activeCount.toString()
            binding.tvSoldListingsStatCount.text = soldCount.toString()

            binding.tvTabActiveBadge.text = activeCount.toString()
            binding.tvTabPendingBadge.text = pendingCount.toString()
            binding.tvTabRevisionBadge.text = revisionCount.toString()
            binding.tvTabSoldBadge.text = soldCount.toString()
            binding.tvTabRemovedBadge.text = removedCount.toString()
            binding.tvTabDraftBadge.text = draftCount.toString()

            renderListings()
        }
    }

    private fun entityToListingModel(e: vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity): ListingModel {
        val imgRes = vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.resolveDrawableId(
            this,
            e.primaryImageResName
        )
        val priceFormatted = if (e.isFree || e.price == 0L) {
            "0đ (Miễn phí)"
        } else {
            vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.formatVnd(e.price)
        }
        return when (e.status) {
            "ACTIVE" -> ListingModel(
                id = e.id,
                title = e.title,
                price = priceFormatted,
                priceColor = if (e.isFree || e.price == 0L) Color.parseColor("#0D6C4B") else Color.parseColor("#006947"),
                imageRes = imgRes,
                badgeText = if (e.listingType == "COMBO") "COMBO · ${e.condition}" else e.condition,
                badgeBgColor = Color.parseColor("#006947"),
                badgeTextColor = Color.WHITE,
                statusTab = "ACTIVE",
                locationTime = "${e.hubName} • ${e.timeAgoLabel}",
                views = "${e.viewCount} xem",
                saves = "${e.saveCount} lưu",
                btnSecondaryText = "Sửa tin",
                btnSecondaryIconRes = R.drawable.ic_edit,
                btnPrimaryText = if (e.isFree || e.price == 0L) "Đánh dấu đã tặng" else "Đánh dấu đã bán",
                btnPrimaryBgColor = Color.parseColor("#006947"),
                btnPrimaryTextColor = Color.WHITE,
                btnPrimaryIconRes = R.drawable.ic_check_circle
            )
            "PENDING" -> ListingModel(
                id = e.id,
                title = e.title,
                price = priceFormatted,
                priceColor = Color.parseColor("#006947"),
                imageRes = imgRes,
                badgeText = "CHỜ DUYỆT",
                badgeBgColor = Color.parseColor("#F59E0B"),
                badgeTextColor = Color.WHITE,
                statusTab = "PENDING",
                locationTime = "${e.hubName} • ${e.timeAgoLabel}",
                views = "${e.viewCount} xem",
                saves = "${e.saveCount} lưu",
                reviewEstimate = e.revisionNote ?: "Đang kiểm duyệt tự động (khoảng 10 phút)",
                btnSecondaryText = "Sửa tin",
                btnSecondaryIconRes = R.drawable.ic_edit,
                btnPrimaryText = "Hủy đăng tin",
                btnPrimaryBgColor = Color.parseColor("#FEE2E2"),
                btnPrimaryTextColor = Color.parseColor("#B91C1C"),
                btnPrimaryIconRes = R.drawable.ic_close
            )
            "REVISION" -> ListingModel(
                id = e.id,
                title = e.title,
                price = priceFormatted,
                priceColor = Color.parseColor("#006947"),
                imageRes = imgRes,
                badgeText = "CẦN SỬA",
                badgeBgColor = Color.parseColor("#D97706"),
                badgeTextColor = Color.WHITE,
                statusTab = "REVISION",
                locationTime = "${e.hubName} • ${e.timeAgoLabel}",
                views = "${e.viewCount} xem",
                saves = "${e.saveCount} lưu",
                noticeTitle = "Yêu cầu chỉnh sửa từ BQT:",
                noticeDesc = e.revisionNote ?: "Vui lòng cập nhật ảnh/mô tả rõ hơn để được duyệt.",
                btnSecondaryText = "Xóa bài",
                btnSecondaryIconRes = R.drawable.ic_close,
                btnPrimaryText = "Sửa ngay",
                btnPrimaryBgColor = Color.parseColor("#B45309"),
                btnPrimaryTextColor = Color.WHITE,
                btnPrimaryIconRes = R.drawable.ic_edit
            )
            "SOLD", "GIVEN" -> ListingModel(
                id = e.id,
                title = e.title,
                price = priceFormatted,
                priceColor = Color.parseColor("#6D7A71"),
                isPriceStrikethrough = !e.isFree && e.price > 0L,
                imageRes = imgRes,
                badgeText = if (e.status == "GIVEN") "ĐÃ TẶNG" else "ĐÃ BÁN",
                badgeBgColor = Color.parseColor("#F5F5F5"),
                badgeTextColor = Color.parseColor("#141E19"),
                statusTab = "SOLD",
                locationTime = "Giao dịch tại ${e.hubName}",
                views = "${e.viewCount} xem",
                saves = "${e.saveCount} lưu",
                btnSecondaryText = null,
                btnPrimaryText = "Đăng lại tin tương tự",
                btnPrimaryBgColor = Color.parseColor("#FFFFFF"),
                btnPrimaryTextColor = Color.parseColor("#006947"),
                btnPrimaryIconRes = R.drawable.ic_refresh,
                isDimmed = true
            )
            "REMOVED" -> ListingModel(
                id = e.id,
                title = e.title,
                price = "Vi phạm quy định sàn",
                priceColor = Color.parseColor("#BA1A1A"),
                imageRes = if (imgRes == 0) R.drawable.ic_shield_check else imgRes,
                badgeText = "Bị gỡ",
                badgeBgColor = Color.parseColor("#BA1A1A"),
                badgeTextColor = Color.WHITE,
                statusTab = "REMOVED",
                locationTime = e.timeAgoLabel,
                views = "",
                saves = "",
                noticeTitle = "Lý do gỡ bài:",
                noticeDesc = e.revisionNote ?: "Tin đăng vi phạm chính sách cộng đồng UniTrade.",
                btnSecondaryText = null,
                btnPrimaryText = "Gửi khiếu nại",
                btnPrimaryBgColor = Color.parseColor("#FFDAD6"),
                btnPrimaryTextColor = Color.parseColor("#93000A"),
                btnPrimaryIconRes = R.drawable.ic_warning_amber,
                isDimmed = true
            )
            else -> ListingModel(
                id = e.id,
                title = e.title,
                price = priceFormatted,
                priceColor = Color.parseColor("#64748B"),
                imageRes = imgRes,
                badgeText = "BẢN NHÁP",
                badgeBgColor = Color.parseColor("#64748B"),
                badgeTextColor = Color.WHITE,
                statusTab = "DRAFT",
                locationTime = "${e.hubName} • Bản nháp",
                views = "",
                saves = "",
                btnSecondaryText = "Xóa bài",
                btnSecondaryIconRes = R.drawable.ic_close,
                btnPrimaryText = "Sửa ngay",
                btnPrimaryBgColor = Color.parseColor("#006947"),
                btnPrimaryTextColor = Color.WHITE,
                btnPrimaryIconRes = R.drawable.ic_edit
            )
        }
    }

    private fun setupTabs() {
        binding.tabActive.setOnClickListener { switchTab("ACTIVE", binding.tabActive, binding.tvTabActiveText) }
        binding.tabPending.setOnClickListener { switchTab("PENDING", binding.tabPending, binding.tvTabPendingText) }
        binding.tabNeedsRevision.setOnClickListener { switchTab("REVISION", binding.tabNeedsRevision, binding.tvTabRevisionText) }
        binding.tabSold.setOnClickListener { switchTab("SOLD", binding.tabSold, binding.tvTabSoldText) }
        binding.tabRemoved.setOnClickListener { switchTab("REMOVED", binding.tabRemoved, binding.tvTabRemovedText) }
        binding.tabDraft.setOnClickListener { switchTab("DRAFT", binding.tabDraft, binding.tvTabDraftText) }
    }

    private fun switchTab(tab: String, selectedLayout: LinearLayout, selectedTextView: TextView) {
        if (currentFilterTab == tab) {
            // Click lại để hiển thị tất cả
            currentFilterTab = "ALL"
            resetTabStyles()
            binding.tabActive.setBackgroundResource(R.drawable.bg_tab_active)
            binding.tvTabActiveText.setTextColor(Color.WHITE)
            binding.tvTabActiveBadge.setBackgroundResource(R.drawable.bg_badge_active_num)
            binding.tvTabActiveBadge.setTextColor(Color.WHITE)
        } else {
            currentFilterTab = tab
            resetTabStyles()
            selectedLayout.setBackgroundResource(R.drawable.bg_tab_active)
            selectedTextView.setTextColor(Color.WHITE)
        }
        renderListings()
    }

    private fun resetTabStyles() {
        val tabs = listOf(
            binding.tabActive to binding.tvTabActiveText,
            binding.tabPending to binding.tvTabPendingText,
            binding.tabNeedsRevision to binding.tvTabRevisionText,
            binding.tabSold to binding.tvTabSoldText,
            binding.tabRemoved to binding.tvTabRemovedText,
            binding.tabDraft to binding.tvTabDraftText
        )
        for ((tabLayout, textView) in tabs) {
            tabLayout.setBackgroundResource(R.drawable.bg_tab_inactive)
            textView.setTextColor(Color.parseColor("#3D4A42"))
        }
        binding.tvTabActiveBadge.setBackgroundResource(R.drawable.bg_badge_grey)
        binding.tvTabActiveBadge.setTextColor(Color.parseColor("#3D4A42"))
    }

    private fun setupSearch() {
        binding.etSearchListings.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString()?.trim() ?: ""
                binding.btnClearSearch.visibility = if (currentSearchQuery.isNotEmpty()) View.VISIBLE else View.GONE
                renderListings()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearchListings.text.clear()
        }

        binding.btnFilterAdvanced.setOnClickListener {
            val filterBottomSheet = FilterBottomSheetFragment()
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }
    }

    private fun setupClickEvents() {
        binding.btnBackListings.setOnClickListener {
            finish()
        }

        binding.btnSearchHeader.setOnClickListener {
            binding.etSearchListings.requestFocus()
        }

        binding.btnQuickAddHeader.setOnClickListener {
            showChoosePostTypeBottomSheet()
        }

        binding.fabPostNewItem.setOnClickListener {
            showChoosePostTypeBottomSheet()
        }
    }

    private fun renderListings() {
        binding.containerMyListings.removeAllViews()

        val filteredList = allListings.filter { item ->
            val matchesTab = if (currentFilterTab == "ALL") true else item.statusTab == currentFilterTab
            val matchesSearch = if (currentSearchQuery.isEmpty()) true else item.title.contains(currentSearchQuery, ignoreCase = true)
            matchesTab && matchesSearch
        }

        if (filteredList.isEmpty()) {
            binding.cardAllLoadedInfo.visibility = View.GONE
            val emptyTextView = TextView(this).apply {
                text = "Không tìm thấy bài đăng nào phù hợp"
                setTextColor(Color.parseColor("#6D7A71"))
                textSize = 14f
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                setPadding(0, 60, 0, 60)
            }
            binding.containerMyListings.addView(emptyTextView)
            return
        }

        binding.cardAllLoadedInfo.visibility = View.VISIBLE

        for (item in filteredList) {
            val itemBinding = ItemMyListingBinding.inflate(LayoutInflater.from(this), binding.containerMyListings, false)

            // Image & Badge (ưu tiên ảnh chụp/thư viện, fallback drawable)
            val entity = listingEntitiesById[item.id]
            vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                itemBinding.ivListingThumb,
                entity?.primaryImageResName,
                entity?.primaryImageUri,
                item.imageRes
            )
            itemBinding.tvImageBadge.text = item.badgeText
            itemBinding.tvImageBadge.setBackgroundColor(item.badgeBgColor)
            itemBinding.tvImageBadge.setTextColor(item.badgeTextColor)

            if (item.isDimmed) {
                itemBinding.viewDimOverlay.visibility = View.VISIBLE
            } else {
                itemBinding.viewDimOverlay.visibility = View.GONE
            }

            // Info
            itemBinding.tvListingTitle.text = item.title
            itemBinding.tvListingPrice.text = item.price
            itemBinding.tvListingPrice.setTextColor(item.priceColor)
            if (item.isPriceStrikethrough) {
                itemBinding.tvListingPrice.paintFlags = itemBinding.tvListingPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                itemBinding.tvListingPrice.paintFlags = itemBinding.tvListingPrice.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            itemBinding.tvListingLocationTime.text = item.locationTime

            // Stats
            if (item.views.isNotEmpty() || item.saves.isNotEmpty()) {
                itemBinding.layoutStatsRow.visibility = View.VISIBLE
                itemBinding.tvListingViews.text = item.views
                itemBinding.tvListingSaves.text = item.saves
            } else {
                itemBinding.layoutStatsRow.visibility = View.GONE
            }

            // Notice Box (Warning/Violation)
            if (item.noticeTitle != null && item.noticeDesc != null) {
                itemBinding.layoutNoticeBox.visibility = View.VISIBLE
                itemBinding.tvNoticeTitle.text = item.noticeTitle
                itemBinding.tvNoticeDesc.text = item.noticeDesc
                if (item.statusTab == "REVISION") {
                    itemBinding.layoutNoticeBox.setBackgroundResource(R.drawable.bg_notice_box_amber)
                    itemBinding.ivNoticeIcon.setColorFilter(Color.parseColor("#B45309"))
                    itemBinding.tvNoticeTitle.setTextColor(Color.parseColor("#B45309"))
                    itemBinding.tvNoticeDesc.setTextColor(Color.parseColor("#78350F"))
                } else {
                    itemBinding.layoutNoticeBox.setBackgroundResource(R.drawable.bg_notice_box_red)
                    itemBinding.ivNoticeIcon.setColorFilter(Color.parseColor("#BA1A1A"))
                    itemBinding.tvNoticeTitle.setTextColor(Color.parseColor("#BA1A1A"))
                    itemBinding.tvNoticeDesc.setTextColor(Color.parseColor("#93000A"))
                }
                if (item.noticeLink != null) {
                    itemBinding.tvNoticeLink.visibility = View.VISIBLE
                    itemBinding.tvNoticeLink.text = item.noticeLink
                    itemBinding.tvNoticeLink.setOnClickListener {
                        Toast.makeText(this, "Xem chi tiết: ${item.noticeLink}", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    itemBinding.tvNoticeLink.visibility = View.GONE
                }
            } else {
                itemBinding.layoutNoticeBox.visibility = View.GONE
            }

            // Review note
            if (item.reviewEstimate != null) {
                itemBinding.layoutReviewNote.visibility = View.VISIBLE
                itemBinding.tvReviewEstimate.text = item.reviewEstimate
            } else {
                itemBinding.layoutReviewNote.visibility = View.GONE
            }

            // Buttons
            if (item.btnSecondaryText != null) {
                itemBinding.btnActionSecondary.visibility = View.VISIBLE
                itemBinding.btnActionSecondary.text = item.btnSecondaryText
                item.btnSecondaryIconRes?.let { itemBinding.btnActionSecondary.setIconResource(it) }
                itemBinding.btnActionSecondary.setOnClickListener {
                    when (item.btnSecondaryText) {
                        "Xóa bài" -> confirmDeleteListing(item)
                        "Sửa tin", "Sửa bài" -> openEditListing(item)
                        else -> openEditListing(item)
                    }
                }
            } else {
                itemBinding.btnActionSecondary.visibility = View.GONE
            }

            if (item.btnPrimaryText != null) {
                itemBinding.btnActionPrimary.visibility = View.VISIBLE
                itemBinding.btnActionPrimary.text = item.btnPrimaryText
                itemBinding.btnActionPrimary.setBackgroundColor(item.btnPrimaryBgColor)
                itemBinding.btnActionPrimary.setTextColor(item.btnPrimaryTextColor)
                item.btnPrimaryIconRes?.let {
                    itemBinding.btnActionPrimary.setIconResource(it)
                    itemBinding.btnActionPrimary.setIconTint(android.content.res.ColorStateList.valueOf(item.btnPrimaryTextColor))
                }
                itemBinding.btnActionPrimary.setOnClickListener {
                    when (item.btnPrimaryText) {
                        "Sửa ngay" -> openEditListing(item)
                        "Đánh dấu đã bán" -> showMarkAsSoldBottomSheet(item)
                        "Đánh dấu đã tặng" -> confirmMarkAsGiven(item)
                        "Hủy đăng tin" -> confirmCancelPendingListing(item)
                        "Đăng lại tin tương tự" -> repostListing(item)
                        "Gửi khiếu nại" -> showAppealDialog(item)
                        else -> Toast.makeText(this, "Thực hiện: ${item.btnPrimaryText} - ${item.title}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                itemBinding.btnActionPrimary.visibility = View.GONE
            }

            // Options menu click
            itemBinding.btnListingOptions.setOnClickListener {
                val options = arrayOf("Chỉnh sửa bài đăng", "Xóa bài đăng này", "Sao chép liên kết")
                AlertDialog.Builder(this)
                    .setTitle(item.title)
                    .setItems(options) { _, which ->
                        when (which) {
                            0 -> openEditListing(item)
                            1 -> confirmDeleteListing(item)
                            2 -> Toast.makeText(this, "Đã sao chép liên kết bài đăng!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .show()
            }

            // Click card to view details
            itemBinding.root.setOnClickListener {
                val entity = listingEntitiesById[item.id]
                if (entity?.listingType == "COMBO") {
                    val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity::class.java).apply {
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity.EXTRA_COMBO_ID, item.id)
                    }
                    startActivity(intent)
                } else {
                    val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity::class.java).apply {
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_ID, item.id)
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_TITLE, item.title)
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_PRICE, entity?.price ?: 0L)
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_CONDITION, entity?.condition ?: item.badgeText)
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_LOCATION, entity?.hubName ?: item.locationTime)
                        putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_IMAGE_RES, item.imageRes)
                    }
                    startActivity(intent)
                }
            }

            binding.containerMyListings.addView(itemBinding.root)
        }
    }

    private fun showChoosePostTypeBottomSheet() {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
            val user = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository.getCurrentUser(this@MyListingsActivity)
            val isVerified = user?.verificationStatus == "VERIFIED"
            val bottomSheet = ChoosePostTypeBottomSheetFragment.newInstance(isVerified = isVerified)
            bottomSheet.onPostSingleSelected = {
                val intent = Intent(this@MyListingsActivity, MainActivity::class.java).apply {
                    putExtra("EXTRA_TARGET_TAB", R.id.nav_sell)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
            }
            bottomSheet.onPostComboSelected = {
                val intent = Intent(this@MyListingsActivity, vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity::class.java)
                startActivity(intent)
            }
            bottomSheet.onPostBuyerRequestSelected = {
                val intent = Intent(this@MyListingsActivity, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity::class.java)
                startActivity(intent)
            }
            bottomSheet.show(supportFragmentManager, ChoosePostTypeBottomSheetFragment.TAG)
        }
    }

    private fun openEditListing(item: ListingModel) {
        val intent = Intent(this, EditListingActivity::class.java).apply {
            putExtra("EXTRA_LISTING_ID", item.id)
            putExtra("EXTRA_LISTING_TITLE", item.title)
            putExtra("EXTRA_LISTING_PRICE", item.price)
            putExtra("EXTRA_REVISION_NOTE", item.noticeDesc)
        }
        startActivity(intent)
    }

    private fun confirmDeleteListing(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa bài đăng")
            .setMessage("Bạn có chắc chắn muốn xóa bài đăng \"${item.title}\"? Bài viết sau khi xóa sẽ không thể phục hồi.")
            .setPositiveButton("Xóa bài") { _, _ ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
                    vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.deleteListing(this@MyListingsActivity, item.id)
                    loadListingsFromDatabase()
                    Toast.makeText(this@MyListingsActivity, "Đã xóa bài đăng \"${item.title}\" thành công!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun confirmCancelPendingListing(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Hủy đăng tin")
            .setMessage("Bạn có chắc muốn hủy đăng tin \"${item.title}\" đang chờ duyệt?")
            .setPositiveButton("Hủy đăng") { _, _ ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
                    vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.deleteListing(this@MyListingsActivity, item.id)
                    loadListingsFromDatabase()
                    Toast.makeText(this@MyListingsActivity, "Đã hủy đăng tin thành công!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Không", null)
            .show()
    }

    private fun confirmMarkAsGiven(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Đánh dấu đã tặng")
            .setMessage("Xác nhận bạn đã trao tặng món đồ này cho bạn sinh viên khác?")
            .setPositiveButton("Xác nhận") { _, _ ->
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
                    vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.markListingCompleted(
                        context = this@MyListingsActivity,
                        listingId = item.id,
                        partnerId = null,
                        partnerName = "Sinh viên UniTrade",
                        soldOutsideApp = false,
                        isGiveAway = true
                    )
                    loadListingsFromDatabase()
                    Toast.makeText(this@MyListingsActivity, "🎉 Đã đánh dấu bài đăng được trao tặng thành công!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun repostListing(item: ListingModel) {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
            vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.repostListing(this@MyListingsActivity, item.id)
            loadListingsFromDatabase()
            Toast.makeText(this@MyListingsActivity, "✓ Đã đăng lại \"${item.title}\" lên sàn Campus!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppealDialog(item: ListingModel) {
        val input = android.widget.EditText(this).apply {
            hint = "Nhập lý do khiếu nại (tối thiểu 10 ký tự)..."
            setPadding(40, 28, 40, 28)
        }
        AlertDialog.Builder(this)
            .setTitle("Gửi khiếu nại bài viết")
            .setMessage("Yêu cầu Ban Quản Trị xem xét lại việc gỡ bài \"${item.title}\":")
            .setView(input)
            .setPositiveButton("Gửi khiếu nại") { _, _ ->
                val reason = input.text.toString().trim().ifBlank { "Đề nghị xem xét lại nội dung bài đăng đúng quy định." }
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
                    vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.submitListingAppeal(
                        context = this@MyListingsActivity,
                        listingId = item.id,
                        appealReason = reason
                    )
                    loadListingsFromDatabase()
                    Toast.makeText(this@MyListingsActivity, "Đã gửi khiếu nại đến BQT UniTrade!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Đóng", null)
            .show()
    }

    private fun showMarkAsSoldBottomSheet(item: ListingModel) {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_mark_as_sold, null)
        val dialog = BottomSheetDialog(this, R.style.CustomBottomSheetDialogTheme)
        dialog.setContentView(bottomSheetView)

        val ivSoldProductThumb = bottomSheetView.findViewById<ImageView>(R.id.ivSoldProductThumb)
        val tvSoldProductTitle = bottomSheetView.findViewById<TextView>(R.id.tvSoldProductTitle)
        val tvSoldProductPrice = bottomSheetView.findViewById<TextView>(R.id.tvSoldProductPrice)
        val tvSoldProductLocation = bottomSheetView.findViewById<TextView>(R.id.tvSoldProductLocation)
        val btnCloseMarkSold = bottomSheetView.findViewById<ImageView>(R.id.btnCloseMarkSold)
        val tvBuyerCountHeader = bottomSheetView.findViewById<TextView>(R.id.tvBuyerCountHeader)

        val cardBuyer1 = bottomSheetView.findViewById<MaterialCardView>(R.id.cardBuyer1)
        val cardBuyer2 = bottomSheetView.findViewById<MaterialCardView>(R.id.cardBuyer2)
        val cardBuyer3 = bottomSheetView.findViewById<MaterialCardView>(R.id.cardBuyer3)
        val cardBuyer4 = bottomSheetView.findViewById<MaterialCardView>(R.id.cardBuyer4)

        val ivRadioBuyer1 = bottomSheetView.findViewById<ImageView>(R.id.ivRadioBuyer1)
        val ivRadioBuyer2 = bottomSheetView.findViewById<ImageView>(R.id.ivRadioBuyer2)
        val ivRadioBuyer3 = bottomSheetView.findViewById<ImageView>(R.id.ivRadioBuyer3)
        val ivRadioBuyer4 = bottomSheetView.findViewById<ImageView>(R.id.ivRadioBuyer4)

        val btnConfirmMarkSold = bottomSheetView.findViewById<MaterialButton>(R.id.btnConfirmMarkSold)
        val btnCancelMarkSold = bottomSheetView.findViewById<TextView>(R.id.btnCancelMarkSold)

        ivSoldProductThumb?.setImageResource(item.imageRes)
        tvSoldProductTitle?.text = item.title
        tvSoldProductPrice?.text = item.price
        tvSoldProductLocation?.text = item.locationTime

        val buyerIds = mutableListOf<String?>("u_nam", "u_thao", "u_dang", null)
        val buyerNames = mutableListOf("Trần Hoàng Nam", "Lê Minh Thảo", "Vũ Hải Đăng", "Bán ngoài UniTrade")
        var selectedIndex = 0

        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
            val buyers = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository.getPotentialBuyers(this@MyListingsActivity)
            if (buyers.isNotEmpty()) {
                tvBuyerCountHeader?.text = "${buyers.size.coerceAtMost(3)} người nhắn"
                val avatars = listOf(
                    bottomSheetView.findViewById<ImageView>(R.id.ivBuyerAvatar1),
                    bottomSheetView.findViewById<ImageView>(R.id.ivBuyerAvatar2),
                    bottomSheetView.findViewById<ImageView>(R.id.ivBuyerAvatar3)
                )
                val nameTvs = listOf(
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerName1),
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerName2),
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerName3)
                )
                val uniTvs = listOf(
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerUni1),
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerUni2),
                    bottomSheetView.findViewById<TextView>(R.id.tvBuyerUni3)
                )
                val cardsTop3 = listOf(cardBuyer1, cardBuyer2, cardBuyer3)
                for (i in 0 until 3) {
                    if (i < buyers.size) {
                        val b = buyers[i]
                        cardsTop3[i]?.visibility = View.VISIBLE
                        buyerIds[i] = b.id
                        buyerNames[i] = b.fullName
                        nameTvs[i]?.text = b.fullName
                        uniTvs[i]?.text = b.university
                        avatars[i]?.let {
                            vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                                this@MyListingsActivity,
                                it,
                                b.avatarResName,
                                b.avatarUri,
                                R.drawable.img_detail_seller_avatar
                            )
                        }
                    } else {
                        cardsTop3[i]?.visibility = View.GONE
                    }
                }
            }
        }

        fun updateBuyerSelection(index: Int) {
            selectedIndex = index
            val cards = listOf(cardBuyer1, cardBuyer2, cardBuyer3, cardBuyer4)
            val radios = listOf(ivRadioBuyer1, ivRadioBuyer2, ivRadioBuyer3, ivRadioBuyer4)

            for (i in cards.indices) {
                if (i == index) {
                    cards[i]?.setCardBackgroundColor(Color.parseColor("#F0FDF4"))
                    cards[i]?.strokeColor = Color.parseColor("#86EFAC")
                    cards[i]?.strokeWidth = (1.5 * resources.displayMetrics.density).toInt()
                    radios[i]?.setImageResource(R.drawable.ic_radio_checked_green)
                } else {
                    cards[i]?.setCardBackgroundColor(Color.WHITE)
                    cards[i]?.strokeColor = Color.parseColor("#E2E8F0")
                    cards[i]?.strokeWidth = (1 * resources.displayMetrics.density).toInt()
                    radios[i]?.setImageResource(R.drawable.ic_radio_unchecked_gray)
                }
            }
        }

        cardBuyer1?.setOnClickListener { updateBuyerSelection(0) }
        cardBuyer2?.setOnClickListener { updateBuyerSelection(1) }
        cardBuyer3?.setOnClickListener { updateBuyerSelection(2) }
        cardBuyer4?.setOnClickListener { updateBuyerSelection(3) }

        btnCloseMarkSold?.setOnClickListener { dialog.dismiss() }
        btnCancelMarkSold?.setOnClickListener { dialog.dismiss() }

        btnConfirmMarkSold?.setOnClickListener {
            val soldOutside = selectedIndex == 3
            val selectedBuyerId = buyerIds[selectedIndex]
            val selectedBuyerName = buyerNames[selectedIndex]
            dialog.dismiss()

            vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(this) {
                val tx = vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository.markListingCompleted(
                    context = this@MyListingsActivity,
                    listingId = item.id,
                    partnerId = selectedBuyerId,
                    partnerName = selectedBuyerName,
                    soldOutsideApp = soldOutside,
                    isGiveAway = false
                )
                loadListingsFromDatabase()
                if (!soldOutside) {
                    val reviewIntent = Intent(this@MyListingsActivity, TransactionReviewActivity::class.java).apply {
                        putExtra("extra_transaction_id", tx?.id ?: "")
                        putExtra("extra_listing_id", item.id)
                        putExtra("extra_partner_id", selectedBuyerId ?: "")
                        putExtra(TransactionReviewActivity.EXTRA_PRODUCT_TITLE, item.title)
                        putExtra(TransactionReviewActivity.EXTRA_PRODUCT_PRICE, item.price)
                        putExtra(TransactionReviewActivity.EXTRA_PARTNER_NAME, selectedBuyerName)
                    }
                    startActivity(reviewIntent)
                } else {
                    Toast.makeText(this@MyListingsActivity, "✓ Đã đánh dấu đã bán xong!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }
}

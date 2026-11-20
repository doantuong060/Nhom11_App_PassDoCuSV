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
        renderListings()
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

            // Image & Badge
            itemBinding.ivListingThumb.setImageResource(item.imageRes)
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
                val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity::class.java).apply {
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_TITLE, item.title)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_CONDITION, item.badgeText)
                    putExtra(vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity.EXTRA_IMAGE_RES, item.imageRes)
                }
                startActivity(intent)
            }

            binding.containerMyListings.addView(itemBinding.root)
        }
    }

    private fun showChoosePostTypeBottomSheet() {
        val bottomSheet = ChoosePostTypeBottomSheetFragment.newInstance(isVerified = true)
        bottomSheet.onPostSingleSelected = {
            val intent = Intent(this, MainActivity::class.java).apply {
                putExtra("EXTRA_TARGET_TAB", R.id.nav_sell)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }
        bottomSheet.onPostComboSelected = {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity::class.java)
            startActivity(intent)
        }
        bottomSheet.onPostBuyerRequestSelected = {
            val intent = Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity::class.java)
            startActivity(intent)
        }
        bottomSheet.show(supportFragmentManager, ChoosePostTypeBottomSheetFragment.TAG)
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
                allListings.removeAll { it.id == item.id }
                renderListings()
                Toast.makeText(this, "Đã xóa bài đăng \"${item.title}\" thành công!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun confirmCancelPendingListing(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Hủy đăng tin")
            .setMessage("Bạn có chắc muốn hủy đăng tin \"${item.title}\" đang chờ duyệt?")
            .setPositiveButton("Hủy đăng") { _, _ ->
                allListings.removeAll { it.id == item.id }
                renderListings()
                Toast.makeText(this, "Đã hủy đăng tin thành công!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Không", null)
            .show()
    }

    private fun confirmMarkAsGiven(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Đánh dấu đã tặng")
            .setMessage("Xác nhận bạn đã trao tặng món đồ này cho bạn sinh viên khác?")
            .setPositiveButton("Xác nhận") { _, _ ->
                val index = allListings.indexOfFirst { it.id == item.id }
                if (index != -1) {
                    allListings[index] = allListings[index].copy(
                        badgeText = "ĐÃ TẶNG",
                        badgeBgColor = Color.parseColor("#F5F5F5"),
                        badgeTextColor = Color.parseColor("#141E19"),
                        statusTab = "SOLD",
                        btnSecondaryText = null,
                        btnPrimaryText = "Đăng lại tin tương tự",
                        isDimmed = true
                    )
                    renderListings()
                    Toast.makeText(this, "🎉 Đã đánh dấu bài đăng được trao tặng thành công!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun repostListing(item: ListingModel) {
        val intent = Intent(this, EditListingActivity::class.java).apply {
            putExtra("EXTRA_LISTING_TITLE", item.title)
            putExtra("EXTRA_LISTING_PRICE", item.price)
        }
        startActivity(intent)
        Toast.makeText(this, "Đang mở trình tạo tin đăng cho \"${item.title}\"...", Toast.LENGTH_SHORT).show()
    }

    private fun showAppealDialog(item: ListingModel) {
        AlertDialog.Builder(this)
            .setTitle("Gửi khiếu nại bài viết")
            .setMessage("Gửi yêu cầu Ban Quản Trị xem xét lại việc gỡ bài \"${item.title}\"?")
            .setPositiveButton("Gửi khiếu nại") { _, _ ->
                Toast.makeText(this, "Đã gửi khiếu nại đến BQT UniTrade. Kết quả sẽ phản hồi qua Thông báo!", Toast.LENGTH_SHORT).show()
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

        var selectedBuyerName = "Trần Hoàng Nam"

        fun updateBuyerSelection(index: Int) {
            val cards = listOf(cardBuyer1, cardBuyer2, cardBuyer3, cardBuyer4)
            val radios = listOf(ivRadioBuyer1, ivRadioBuyer2, ivRadioBuyer3, ivRadioBuyer4)
            val names = listOf("Trần Hoàng Nam", "Lê Minh Thảo", "Vũ Hải Đăng", "Bán ngoài UniTrade")

            for (i in cards.indices) {
                if (i == index) {
                    cards[i]?.setCardBackgroundColor(Color.parseColor("#F0FDF4"))
                    cards[i]?.strokeColor = Color.parseColor("#86EFAC")
                    cards[i]?.strokeWidth = (1.5 * resources.displayMetrics.density).toInt()
                    radios[i]?.setImageResource(R.drawable.ic_radio_checked_green)
                    selectedBuyerName = names[i]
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
            val index = allListings.indexOfFirst { it.id == item.id }
            if (index != -1) {
                allListings[index] = item.copy(
                    statusTab = "SOLD",
                    badgeText = "Đã bán",
                    badgeBgColor = Color.parseColor("#475569"),
                    btnPrimaryText = null,
                    btnSecondaryText = "Đăng lại",
                    isDimmed = true
                )
                renderListings()
            }
            dialog.dismiss()

            // Nối nút Xác nhận đã bán sang giao diện Đánh giá giao dịch
            val reviewIntent = Intent(this, TransactionReviewActivity::class.java).apply {
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_TITLE, item.title)
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_PRICE, item.price)
                putExtra(TransactionReviewActivity.EXTRA_PARTNER_NAME, selectedBuyerName)
            }
            startActivity(reviewIntent)
        }

        dialog.show()
    }
}

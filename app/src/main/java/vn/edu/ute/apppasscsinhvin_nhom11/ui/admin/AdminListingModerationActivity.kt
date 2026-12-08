package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminListingModerationBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemReportedListingBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity
import java.text.NumberFormat
import java.util.Locale

class AdminListingModerationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminListingModerationBinding
    private var currentTab: String = "OPEN"
    private var loadSeq: Int = 0
    private val currencyFormat = NumberFormat.getInstance(Locale("vi", "VN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminListingModerationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickEvents()
        setupReportedList()
    }

    override fun onResume() {
        super.onResume()
        setupReportedList()
    }

    private fun setupReportedList() {
        val seq = ++loadSeq
        val activeTab = currentTab

        launchInActivity(this) {
            val db = UniTradeDatabase.getInstance(this@AdminListingModerationActivity)
            val (_, stats) = EngagementRepository.getListingReportsForAdmin(
                this@AdminListingModerationActivity,
                "OPEN"
            )
            if (seq != loadSeq || isFinishing || isDestroyed) return@launchInActivity

            binding.tvStatPendingCount.text = stats.first.toString()
            binding.tvStatReportedCount.text = stats.second.toString()
            binding.tvStatRemovedCount.text = stats.third.toString()
            binding.chipTabPendingNew.text = "Chờ duyệt mới (${stats.first})"
            binding.chipTabReported.text = "Bị tố cáo vi phạm (${stats.second})"
            binding.chipTabRemoved.text = "Đã gỡ bỏ (${stats.third})"

            if (activeTab == "PENDING") {
                val pendingListings = db.catalogDao().getListingsByStatus("PENDING")
                val sellerMap = pendingListings.associate { listing ->
                    listing.id to db.userDao().getUserById(listing.sellerId)
                }
                if (seq != loadSeq || isFinishing || isDestroyed) return@launchInActivity
                renderPendingListings(pendingListings, sellerMap)
            } else {
                val (reports, _) = EngagementRepository.getListingReportsForAdmin(
                    this@AdminListingModerationActivity,
                    activeTab
                )
                val listingMap = mutableMapOf<String, ListingEntity>()
                for (rep in reports) {
                    db.catalogDao().getListingById(rep.targetId)?.let {
                        listingMap[rep.targetId] = it
                    }
                }
                if (seq != loadSeq || isFinishing || isDestroyed) return@launchInActivity
                renderReports(reports, listingMap, isRemovedTab = (activeTab == "REMOVED"))
            }
        }
    }

    private fun renderReports(
        reports: List<ReportEntity>,
        listingMap: Map<String, ListingEntity>,
        isRemovedTab: Boolean
    ) {
        binding.containerReportedListings.removeAllViews()
        if (reports.isEmpty()) {
            addEmptyMessage(
                if (isRemovedTab) "Chưa có bài đăng nào bị gỡ bỏ."
                else "Hiện không còn bài đăng nào bị tố cáo chờ xử lý."
            )
            return
        }

        for (item in reports) {
            val itemBinding = ItemReportedListingBinding.inflate(
                LayoutInflater.from(this),
                binding.containerReportedListings,
                false
            )
            val linkedListing = listingMap[item.targetId]
            itemBinding.tvReportedTitle.text = item.targetTitle
            itemBinding.tvReportedPrice.text = item.priceDisplay
            itemBinding.tvReportedSeller.text = "Người đăng: ${item.sellerDisplay}"
            itemBinding.tvViolationReason.text = item.reason
            itemBinding.tvViolationReason.setTextColor(getColor(R.color.error))
            itemBinding.tvReportCount.text = if (isRemovedTab) "Đã gỡ bỏ" else "${item.reportCount} lượt tố cáo"

            if (linkedListing != null) {
                DrawableResolver.bindImage(
                    itemBinding.ivReportedThumb,
                    linkedListing.primaryImageResName,
                    linkedListing.primaryImageUri
                )
            } else {
                DrawableResolver.bindImage(
                    itemBinding.ivReportedThumb,
                    DrawableResolver.inferDrawableNameFromTitle(item.targetTitle)
                )
            }

            itemBinding.root.setOnClickListener {
                openListingPreview(linkedListing, item.targetId, item.targetTitle)
            }

            if (isRemovedTab) {
                itemBinding.btnIgnoreReport.text = "Khôi phục tin"
                itemBinding.btnRemoveListing.visibility = View.GONE
                itemBinding.btnIgnoreReport.setOnClickListener {
                    launchInActivity(this) {
                        val db = UniTradeDatabase.getInstance(this@AdminListingModerationActivity)
                        if (linkedListing != null) {
                            db.catalogDao().updateListingStatus(linkedListing.id, "ACTIVE", null)
                        }
                        db.engagementDao().updateReportStatus(item.id, "IGNORED")
                        Toast.makeText(
                            this@AdminListingModerationActivity,
                            "✓ Đã khôi phục bài đăng: ${item.targetTitle}",
                            Toast.LENGTH_SHORT
                        ).show()
                        setupReportedList()
                    }
                }
            } else {
                itemBinding.btnIgnoreReport.text = "Bỏ qua"
                itemBinding.btnRemoveListing.visibility = View.VISIBLE
                itemBinding.btnRemoveListing.text = "Gỡ tin & Cảnh cáo"
                itemBinding.btnRemoveListing.backgroundTintList =
                    ColorStateList.valueOf(getColor(R.color.error))

                itemBinding.btnIgnoreReport.setOnClickListener {
                    launchInActivity(this) {
                        EngagementRepository.ignoreListingReport(
                            this@AdminListingModerationActivity,
                            item
                        )
                        Toast.makeText(
                            this@AdminListingModerationActivity,
                            "Đã bỏ qua báo cáo cho bài: ${item.targetTitle}",
                            Toast.LENGTH_SHORT
                        ).show()
                        setupReportedList()
                    }
                }

                itemBinding.btnRemoveListing.setOnClickListener {
                    AlertDialog.Builder(this)
                        .setTitle("Xác nhận gỡ bài đăng")
                        .setMessage("Gỡ bỏ '${item.targetTitle}' khỏi sàn và gửi cảnh cáo tới người bán?")
                        .setPositiveButton("Gỡ tin & Cảnh cáo") { _, _ ->
                            launchInActivity(this) {
                                EngagementRepository.removeReportedListing(
                                    this@AdminListingModerationActivity,
                                    item
                                )
                                Toast.makeText(
                                    this@AdminListingModerationActivity,
                                    "🚫 Đã gỡ bỏ bài đăng và gửi cảnh cáo đến người bán!",
                                    Toast.LENGTH_LONG
                                ).show()
                                setupReportedList()
                            }
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun renderPendingListings(
        listings: List<ListingEntity>,
        sellerMap: Map<String, UserEntity?>
    ) {
        binding.containerReportedListings.removeAllViews()
        if (listings.isEmpty()) {
            addEmptyMessage("Tất cả bài đăng mới đã được kiểm duyệt xong.")
            return
        }

        for (listing in listings) {
            val itemBinding = ItemReportedListingBinding.inflate(
                LayoutInflater.from(this),
                binding.containerReportedListings,
                false
            )
            val seller = sellerMap[listing.id]
            itemBinding.tvViolationReason.text = "⏳ Tin chờ duyệt • ${formatCategoryLabel(listing.categoryId)}"
            itemBinding.tvViolationReason.setTextColor(getColor(R.color.primary))
            itemBinding.tvReportCount.text = if (listing.aiFlagged) "AI gắn cờ" else "Chờ duyệt"
            itemBinding.tvReportedTitle.text = listing.title
            itemBinding.tvReportedPrice.text = if (listing.isFree || listing.price <= 0L) {
                "0đ (MIỄN PHÍ)"
            } else {
                "${currencyFormat.format(listing.price)}đ"
            }
            itemBinding.tvReportedSeller.text =
                "Người đăng: ${seller?.fullName ?: "Sinh viên"} • ${listing.hubName}"

            DrawableResolver.bindImage(
                itemBinding.ivReportedThumb,
                listing.primaryImageResName,
                listing.primaryImageUri
            )

            itemBinding.root.setOnClickListener {
                openListingPreview(listing, listing.id, listing.title)
            }

            itemBinding.btnIgnoreReport.text = "Yêu cầu sửa"
            itemBinding.btnIgnoreReport.setOnClickListener {
                val input = EditText(this).apply {
                    hint = "Ví dụ: Vui lòng chụp rõ ảnh sản phẩm và giá mong muốn"
                }
                AlertDialog.Builder(this)
                    .setTitle("Yêu cầu chỉnh sửa tin đăng")
                    .setMessage("Nhập lý do yêu cầu sửa cho '${listing.title}':")
                    .setView(input)
                    .setPositiveButton("Gửi yêu cầu") { _, _ ->
                        val note = input.text?.toString()?.trim().orEmpty()
                            .ifBlank { "Vui lòng bổ sung mô tả chi tiết và hình ảnh rõ nét hơn." }
                        launchInActivity(this) {
                            val db = UniTradeDatabase.getInstance(this@AdminListingModerationActivity)
                            db.catalogDao().updateListingStatus(listing.id, "REVISION", note)
                            db.engagementDao().insertNotification(
                                NotificationEntity(
                                    id = "noti_adm_rev_${System.currentTimeMillis()}",
                                    userId = listing.sellerId,
                                    category = "LISTING",
                                    type = "MODERATION_REVISION",
                                    tagLabel = "Cần chỉnh sửa",
                                    title = "Bài đăng \"${listing.title}\" cần cập nhật",
                                    body = note,
                                    refType = "LISTING",
                                    refId = listing.id,
                                    isRead = false,
                                    timeBucket = "HÔM NAY",
                                    timeLabel = "Vừa xong"
                                )
                            )
                            Toast.makeText(
                                this@AdminListingModerationActivity,
                                "Đã chuyển '${listing.title}' sang trạng thái cần chỉnh sửa.",
                                Toast.LENGTH_SHORT
                            ).show()
                            setupReportedList()
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            }

            itemBinding.btnRemoveListing.visibility = View.VISIBLE
            itemBinding.btnRemoveListing.text = "Duyệt đăng"
            itemBinding.btnRemoveListing.setIconResource(R.drawable.ic_verified)
            itemBinding.btnRemoveListing.backgroundTintList =
                ColorStateList.valueOf(getColor(R.color.primary))
            itemBinding.btnRemoveListing.setOnClickListener {
                launchInActivity(this) {
                    val db = UniTradeDatabase.getInstance(this@AdminListingModerationActivity)
                    db.catalogDao().updateListingStatus(listing.id, "ACTIVE", null)
                    db.engagementDao().insertNotification(
                        NotificationEntity(
                            id = "noti_adm_ok_${System.currentTimeMillis()}",
                            userId = listing.sellerId,
                            category = "LISTING",
                            type = "MODERATION_APPROVED",
                            tagLabel = "Tin đã lên sàn",
                            title = "Bài đăng \"${listing.title}\" đã được duyệt!",
                            body = "Tin đăng của bạn đã hiển thị công khai trên sàn UniTrade Campus.",
                            refType = "LISTING",
                            refId = listing.id,
                            isRead = false,
                            timeBucket = "HÔM NAY",
                            timeLabel = "Vừa xong"
                        )
                    )
                    Toast.makeText(
                        this@AdminListingModerationActivity,
                        "✅ Đã duyệt cho phép hiển thị: ${listing.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                    setupReportedList()
                }
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun openListingPreview(listing: ListingEntity?, id: String, title: String) {
        if (listing?.listingType == "COMBO") {
            startActivity(Intent(this, ComboDetailActiveActivity::class.java).apply {
                putExtra(ComboDetailActiveActivity.EXTRA_COMBO_ID, listing.id)
            })
        } else {
            startActivity(Intent(this, ProductDetailActivity::class.java).apply {
                putExtra(ProductDetailActivity.EXTRA_ID, listing?.id ?: id)
                putExtra(ProductDetailActivity.EXTRA_TITLE, listing?.title ?: title)
                listing?.let {
                    putExtra(ProductDetailActivity.EXTRA_PRICE, it.price)
                    putExtra(ProductDetailActivity.EXTRA_CONDITION, it.condition)
                    putExtra(ProductDetailActivity.EXTRA_LOCATION, it.hubName)
                }
            })
        }
    }

    private fun formatCategoryLabel(categoryId: String): String = when (categoryId) {
        "books" -> "Giáo trình & Sách"
        "tools" -> "Dụng cụ học tập"
        "electronics" -> "Điện tử"
        "dorm" -> "Đồ KTX & Trọ"
        "fashion" -> "Thời trang"
        "vehicles" -> "Xe & Phụ kiện"
        else -> "Sản phẩm SV"
    }

    private fun addEmptyMessage(message: String) {
        val emptyTv = TextView(this).apply {
            text = message
            setTextColor(getColor(R.color.text_secondary))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(24, 64, 24, 64)
        }
        binding.containerReportedListings.addView(emptyTv)
    }

    private fun setupClickEvents() {
        binding.btnBackModeration.setOnClickListener {
            finish()
        }

        binding.chipTabReported.setOnClickListener {
            currentTab = "OPEN"
            setupReportedList()
        }
        binding.chipTabPendingNew.setOnClickListener {
            currentTab = "PENDING"
            setupReportedList()
        }
        binding.chipTabRemoved.setOnClickListener {
            currentTab = "REMOVED"
            setupReportedList()
        }
    }
}

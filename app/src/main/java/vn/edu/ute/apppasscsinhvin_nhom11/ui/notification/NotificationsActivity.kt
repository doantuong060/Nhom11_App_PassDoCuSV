package vn.edu.ute.apppasscsinhvin_nhom11.ui.notification

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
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
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemNotificationCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerifiedSuccessActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.DemandDetailActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.EditListingActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.MyReviewsActivity

class NotificationsActivity : AppCompatActivity() {

    private lateinit var btnBackNotify: ImageView
    private lateinit var btnMarkAllRead: TextView
    private lateinit var btnSettings: ImageView
    private lateinit var btnAvatarCorner: FrameLayout

    private lateinit var chipFilterAll: TextView
    private lateinit var chipFilterTrade: TextView
    private lateinit var chipFilterListings: TextView
    private lateinit var chipFilterSystem: TextView
    private lateinit var chipFilterAlerts: TextView

    private lateinit var tvSectionToday: TextView
    private lateinit var tvTodayCount: TextView
    private lateinit var containerDynamicNotifications: LinearLayout

    private var currentCategoryFilter = "ALL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        val rootView = findViewById<View>(R.id.rootNotifications)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        initViews()
        hideLegacyStaticCards()
        setupListeners()
        loadNotificationsFromDb()
    }

    override fun onResume() {
        super.onResume()
        loadNotificationsFromDb()
    }

    private fun initViews() {
        btnBackNotify = findViewById(R.id.btnBackNotify)
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead)
        btnSettings = findViewById(R.id.btnSettings)
        btnAvatarCorner = findViewById(R.id.btnAvatarCorner)

        chipFilterAll = findViewById(R.id.chipFilterAll)
        chipFilterTrade = findViewById(R.id.chipFilterTrade)
        chipFilterListings = findViewById(R.id.chipFilterListings)
        chipFilterSystem = findViewById(R.id.chipFilterSystem)
        chipFilterAlerts = findViewById(R.id.chipFilterAlerts)

        tvSectionToday = findViewById(R.id.tvSectionToday)
        tvTodayCount = findViewById(R.id.tvTodayCount)
        containerDynamicNotifications = findViewById(R.id.containerDynamicNotifications)
    }

    private fun hideLegacyStaticCards() {
        val parent = containerDynamicNotifications.parent as? LinearLayout ?: return
        val startIdx = parent.indexOfChild(containerDynamicNotifications) + 1
        val safeTipView = findViewById<View>(R.id.layoutSafeTradeTip)
        val endIdx = if (safeTipView != null) parent.indexOfChild(safeTipView) else parent.childCount
        for (i in startIdx until endIdx) {
            parent.getChildAt(i)?.visibility = View.GONE
        }
    }

    private fun loadNotificationsFromDb() {
        lifecycleScope.launch {
            val allList = EngagementRepository.getNotifications(this@NotificationsActivity, "ALL")
            val displayed = EngagementRepository.getNotifications(this@NotificationsActivity, currentCategoryFilter)

            chipFilterAll.text = "Tất cả (${allList.size})"
            chipFilterTrade.text = "Giao dịch (${allList.count { it.category == "TRADE" }})"
            chipFilterListings.text = "Tin đăng (${allList.count { it.category == "LISTING" }})"
            chipFilterSystem.text = "Hệ thống (${allList.count { it.category == "SYSTEM" }})"
            chipFilterAlerts.text = "Cảnh báo (${allList.count { it.category == "ALERT" || it.type == "MATCH_ALERT" || it.type == "MODERATION_REVISION" }})"

            val unreadCount = allList.count { !it.isRead }
            tvTodayCount.text = "$unreadCount tin mới"
            tvSectionToday.text = "● TẤT CẢ THÔNG BÁO (${displayed.size})"

            renderNotifications(displayed)
        }
    }

    private fun renderNotifications(items: List<NotificationEntity>) {
        containerDynamicNotifications.removeAllViews()
        if (items.isEmpty()) {
            val emptyTv = TextView(this).apply {
                text = "Chưa có thông báo nào trong mục này."
                setTextColor(Color.parseColor("#64748B"))
                textSize = 14f
                setPadding(24, 60, 24, 60)
                gravity = android.view.Gravity.CENTER
            }
            containerDynamicNotifications.addView(emptyTv)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (n in items) {
            val card = ItemNotificationCardBinding.inflate(inflater, containerDynamicNotifications, false)
            card.tvNotifTag.text = n.tagLabel
            card.tvNotifTime.text = "${n.timeBucket} · ${n.timeLabel}"
            card.tvNotifTitle.text = n.title
            card.tvNotifBody.text = n.body
            card.viewNotifUnreadDot.visibility = if (n.isRead) View.GONE else View.VISIBLE

            val (cardBg, iconBg, tagBg) = when (n.type) {
                "APPOINTMENT" -> Triple("#ECFDF5", "#00B16A", "#006C4A")
                "CHAT" -> Triple("#EFF6FF", "#2563EB", "#1D4ED8")
                "MODERATION_REVISION" -> Triple("#FEF2F2", "#DC2626", "#991B1B")
                "MODERATION_REMOVED" -> Triple("#FEF2F2", "#B91C1C", "#7F1D1D")
                "MODERATION_PENDING" -> Triple("#FFFBEB", "#D97706", "#B45309")
                "MODERATION_APPROVED" -> Triple("#ECFDF5", "#059669", "#047857")
                "PRICE_DROP" -> Triple("#FFFBEB", "#D97706", "#B45309")
                "VERIFICATION" -> Triple("#ECFDF5", "#059669", "#047857")
                else -> Triple(if (n.isRead) "#FFFFFF" else "#F8FAFC", "#0D9488", "#0F766E")
            }
            card.cardNotifRoot.backgroundTintList = ColorStateList.valueOf(
                Color.parseColor(
                    if (n.isRead && n.type != "MODERATION_REVISION" && n.type != "MODERATION_REMOVED") "#FFFFFF" else cardBg
                )
            )
            card.notifIconBox.backgroundTintList = ColorStateList.valueOf(Color.parseColor(iconBg))
            card.tvNotifTag.backgroundTintList = ColorStateList.valueOf(Color.parseColor(tagBg))

            val iconRes = when (n.type) {
                "APPOINTMENT" -> R.drawable.ic_calendar
                "CHAT" -> R.drawable.ic_chat
                "MODERATION_REVISION", "MODERATION_REMOVED" -> R.drawable.ic_warning_amber
                "MODERATION_PENDING" -> R.drawable.ic_hourglass
                "MODERATION_APPROVED" -> R.drawable.ic_check_circle_green
                "VERIFICATION" -> R.drawable.ic_verified
                else -> R.drawable.ic_bell_filled_green
            }
            card.ivNotifIcon.setImageResource(iconRes)

            if (n.extraMeta.isNotBlank()) {
                card.layoutNotifExtraBox.visibility = View.VISIBLE
                card.tvNotifExtraTitle.text = n.extraMeta
                card.tvNotifExtraSub.text = n.refType
                if (n.extraMeta2.isNotBlank() && n.extraMeta2.startsWith("img_")) {
                    card.ivNotifExtraThumb.setImageResource(DrawableResolver.resolveDrawableId(this, n.extraMeta2))
                } else {
                    card.ivNotifExtraThumb.setImageResource(R.drawable.img_product_giai_tich)
                }
            } else {
                card.layoutNotifExtraBox.visibility = View.GONE
            }

            if (n.actionLabel.isNotBlank() || n.secondaryActionLabel.isNotBlank()) {
                card.layoutNotifActions.visibility = View.VISIBLE
                if (n.actionLabel.isNotBlank()) {
                    card.btnNotifPrimary.visibility = View.VISIBLE
                    card.btnNotifPrimary.text = n.actionLabel
                    card.btnNotifPrimary.isEnabled = !n.actionLabel.contains("Đã xác nhận", true)
                    card.btnNotifPrimary.setOnClickListener { handleNotificationPrimaryAction(n) }
                } else {
                    card.btnNotifPrimary.visibility = View.GONE
                }
                if (n.secondaryActionLabel.isNotBlank()) {
                    card.btnNotifSecondary.visibility = View.VISIBLE
                    card.btnNotifSecondary.text = n.secondaryActionLabel
                    card.btnNotifSecondary.setOnClickListener { openNotificationTarget(n) }
                } else {
                    card.btnNotifSecondary.visibility = View.GONE
                }
            } else {
                card.layoutNotifActions.visibility = View.GONE
            }

            card.root.setOnClickListener { openNotificationTarget(n) }
            containerDynamicNotifications.addView(card.root)
        }
    }

    private fun handleNotificationPrimaryAction(n: NotificationEntity) {
        lifecycleScope.launch {
            EngagementRepository.markNotificationRead(this@NotificationsActivity, n.id)
            if (n.type == "APPOINTMENT" && n.refId.isNotBlank()) {
                EngagementRepository.respondAppointment(this@NotificationsActivity, n.refId, "CONFIRMED")
                Toast.makeText(this@NotificationsActivity, "✓ Đã xác nhận cuộc hẹn!", Toast.LENGTH_SHORT).show()
                loadNotificationsFromDb()
            } else {
                openNotificationTarget(n)
            }
        }
    }

    private fun openNotificationTarget(n: NotificationEntity) {
        lifecycleScope.launch {
            EngagementRepository.markNotificationRead(this@NotificationsActivity, n.id)
            when (n.refType) {
                "THREAD", "APPOINTMENT" -> {
                    val threadId = if (n.refType == "THREAD") n.refId else n.extraMeta2
                    val intent = Intent(this@NotificationsActivity, DirectChatActivity::class.java).apply {
                        if (threadId.isNotBlank()) putExtra(DirectChatActivity.EXTRA_THREAD_ID, threadId)
                        putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, n.extraMeta.ifBlank { n.title })
                    }
                    startActivity(intent)
                }
                "LISTING" -> {
                    when (n.type) {
                        "MODERATION_REVISION" -> {
                            startActivity(Intent(this@NotificationsActivity, EditListingActivity::class.java).apply {
                                putExtra("EXTRA_LISTING_ID", n.refId)
                                putExtra("EXTRA_REVISION_NOTE", n.body)
                            })
                        }
                        "MODERATION_PENDING", "MODERATION_REMOVED" -> {
                            if (n.refId.startsWith("combo", ignoreCase = true)) {
                                startActivity(Intent(this@NotificationsActivity, ComboAndDemandsActivity::class.java).apply {
                                    putExtra(ComboAndDemandsActivity.EXTRA_TARGET_TAB, 1)
                                })
                            } else {
                                startActivity(Intent(this@NotificationsActivity, MyListingsActivity::class.java))
                            }
                        }
                        else -> {
                            startActivity(Intent(this@NotificationsActivity, ProductDetailActivity::class.java).apply {
                                putExtra(ProductDetailActivity.EXTRA_ID, n.refId)
                                putExtra(ProductDetailActivity.EXTRA_TITLE, n.extraMeta.ifBlank { n.title })
                            })
                        }
                    }
                }
                "DEMAND" -> {
                    startActivity(Intent(this@NotificationsActivity, DemandDetailActivity::class.java).apply {
                        putExtra(DemandDetailActivity.EXTRA_DEMAND_ID, n.refId)
                    })
                }
                "VERIFICATION" -> {
                    startActivity(Intent(this@NotificationsActivity, StudentVerifiedSuccessActivity::class.java))
                }
                "REVIEW" -> {
                    startActivity(Intent(this@NotificationsActivity, MyReviewsActivity::class.java))
                }
                else -> {
                    AlertDialog.Builder(this@NotificationsActivity)
                        .setTitle(n.title)
                        .setMessage(n.body)
                        .setPositiveButton("Đã hiểu") { _, _ -> loadNotificationsFromDb() }
                        .show()
                }
            }
        }
    }

    private fun setupListeners() {
        btnBackNotify.setOnClickListener { finish() }

        btnAvatarCorner.setOnClickListener {
            lifecycleScope.launch {
                val user = AuthRepository.getCurrentUser(this@NotificationsActivity)
                val all = EngagementRepository.getNotifications(this@NotificationsActivity, "ALL")
                AlertDialog.Builder(this@NotificationsActivity)
                    .setTitle("Hồ sơ tài khoản")
                    .setMessage("${user?.fullName ?: "Lê Minh Anh"} - ${user?.university ?: "ĐH Bách Khoa"}\nBạn hiện có ${all.size} thông báo trong hệ thống.")
                    .setPositiveButton("Đóng", null)
                    .show()
            }
        }

        btnMarkAllRead.setOnClickListener {
            lifecycleScope.launch {
                EngagementRepository.markAllNotificationsRead(this@NotificationsActivity)
                loadNotificationsFromDb()
                Toast.makeText(this@NotificationsActivity, "Đã đánh dấu tất cả thông báo là đã đọc ✔", Toast.LENGTH_SHORT).show()
            }
        }

        btnSettings.setOnClickListener {
            NotificationSettingsBottomSheetFragment.newInstance()
                .show(supportFragmentManager, NotificationSettingsBottomSheetFragment.TAG)
        }

        val chips = listOf(chipFilterAll, chipFilterTrade, chipFilterListings, chipFilterSystem, chipFilterAlerts)
        fun selectChip(selected: TextView, categoryKey: String) {
            currentCategoryFilter = categoryKey
            for (chip in chips) {
                if (chip == selected) {
                    chip.setBackgroundResource(R.drawable.bg_badge_gift_pill)
                    chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00B16A"))
                    chip.setTextColor(Color.WHITE)
                    chip.setTypeface(null, android.graphics.Typeface.BOLD)
                } else {
                    chip.setBackgroundResource(R.drawable.bg_badge_gift_pill)
                    chip.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EFF6FF"))
                    chip.setTextColor(Color.parseColor("#334155"))
                    chip.setTypeface(null, android.graphics.Typeface.NORMAL)
                }
            }
            loadNotificationsFromDb()
        }

        chipFilterAll.setOnClickListener { selectChip(chipFilterAll, "ALL") }
        chipFilterTrade.setOnClickListener { selectChip(chipFilterTrade, "TRADE") }
        chipFilterListings.setOnClickListener { selectChip(chipFilterListings, "LISTING") }
        chipFilterSystem.setOnClickListener { selectChip(chipFilterSystem, "SYSTEM") }
        chipFilterAlerts.setOnClickListener { selectChip(chipFilterAlerts, "ALERT") }
    }
}

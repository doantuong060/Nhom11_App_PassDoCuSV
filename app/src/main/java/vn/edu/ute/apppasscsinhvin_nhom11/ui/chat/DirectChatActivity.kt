package vn.edu.ute.apppasscsinhvin_nhom11.ui.chat

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AppointmentEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatMessageEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityDirectChatBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.appointment.ScheduleAppointmentBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity

class DirectChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDirectChatBinding
    private var currentThreadId: String = ""
    private var currentPartnerId: String = "u_hoangnam"
    private var currentSellerName: String = "Trần Hoàng Nam"
    private var currentListingId: String? = null
    private var currentProductTitle: String = "Giáo trình Giải tích 1 & 2"
    private var currentSellerAvatar: Int = R.drawable.img_detail_seller_avatar
    private var isPinned: Boolean = false
    private var isMuted: Boolean = false
    private var activeAppointment: AppointmentEntity? = null
    private var pendingInitialMessage: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDirectChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentThreadId = intent.getStringExtra(EXTRA_THREAD_ID).orEmpty()
        currentPartnerId = intent.getStringExtra(EXTRA_SELLER_ID).orEmpty()
        currentSellerName = intent.getStringExtra(EXTRA_SELLER_NAME)
            ?: intent.getStringExtra("CHAT_USER_NAME")
            ?: intent.getStringExtra("SELLER_NAME")
            ?: "Trần Hoàng Nam"
        currentListingId = intent.getStringExtra(EXTRA_LISTING_ID)?.takeIf { it.isNotBlank() }
        currentProductTitle = intent.getStringExtra(EXTRA_PRODUCT_TITLE)
            ?: intent.getStringExtra("CHAT_ITEM_TITLE")
            ?: intent.getStringExtra("PRODUCT_TITLE")
            ?: "Giáo trình Giải tích 1 & 2"
        currentSellerAvatar = intent.getIntExtra(EXTRA_SELLER_AVATAR, R.drawable.img_detail_seller_avatar)
        pendingInitialMessage = intent.getStringExtra(EXTRA_INITIAL_MESSAGE)
            ?: intent.getStringExtra("EXTRA_INITIAL_MESSAGE")

        hideStaticMockMessages()
        bindPreliminaryHeader()
        setupClickEvents()
        loadOrCreateThreadFromDb()
    }

    private fun hideStaticMockMessages() {
        // Keep safety banner (index 0), cardDirectAppointment, and containerDynamicMessages; hide static sample bubbles
        for (i in 0 until binding.containerChatStream.childCount) {
            val child = binding.containerChatStream.getChildAt(i)
            val id = child.id
            if (id != R.id.layoutSafetyBanner &&
                id != R.id.cardDirectAppointment &&
                id != R.id.containerDynamicMessages
            ) {
                child.visibility = View.GONE
            }
        }
    }

    private fun bindPreliminaryHeader() {
        binding.tvChatSellerName.text = currentSellerName
        binding.tvChatProductTitle.text = currentProductTitle
        binding.ivChatSellerAvatar.setImageResource(currentSellerAvatar)
        binding.tvMsgSellerName.text = currentSellerName
        binding.ivMsgSellerAvatar.setImageResource(currentSellerAvatar)
        binding.ivMsgSellerAvatar2.setImageResource(currentSellerAvatar)
        binding.ivMsgSellerAvatarTyping.setImageResource(currentSellerAvatar)
    }

    private fun loadOrCreateThreadFromDb() {
        lifecycleScope.launch {
            val display = if (currentThreadId.isNotBlank()) {
                EngagementRepository.getThreadById(this@DirectChatActivity, currentThreadId)
            } else {
                null
            } ?: EngagementRepository.getOrCreateThread(
                context = this@DirectChatActivity,
                partnerId = currentPartnerId.takeIf { it.isNotBlank() },
                partnerName = currentSellerName,
                listingId = currentListingId,
                listingTitle = currentProductTitle
            )

            currentThreadId = display.thread.id
            currentListingId = display.thread.listingId ?: currentListingId
            currentProductTitle = display.thread.listingTitle
            isPinned = display.thread.isPinned
            isMuted = display.thread.isMuted
            activeAppointment = display.activeAppointment

            display.partner?.let { p ->
                currentPartnerId = p.id
                currentSellerName = p.fullName
                currentSellerAvatar = DrawableResolver.resolveDrawableId(this@DirectChatActivity, p.avatarResName)
                DrawableResolver.bindImage(this@DirectChatActivity, binding.ivChatSellerAvatar, p.avatarResName, p.avatarUri, R.drawable.img_detail_seller_avatar)
            }

            binding.tvChatSellerName.text = currentSellerName
            binding.tvChatProductTitle.text = currentProductTitle
            binding.tvChatProductPrice.text = if (display.thread.listingPrice > 0L) {
                SecurityUtils.formatVnd(display.thread.listingPrice)
            } else {
                "Thỏa thuận / 0đ"
            }
            binding.ivProductThumbChat.setImageResource(
                DrawableResolver.resolveDrawableId(this@DirectChatActivity, display.thread.listingImageResName)
            )

            pendingInitialMessage?.takeIf { it.isNotBlank() }?.let { initMsg ->
                pendingInitialMessage = null
                EngagementRepository.sendMessage(this@DirectChatActivity, currentThreadId, initMsg)
            }

            refreshMessagesAndAppointment()
        }
    }

    private suspend fun refreshMessagesAndAppointment() {
        val currentUserId = SessionManager.getCurrentUserId(this)
        val messages = EngagementRepository.getThreadMessages(this, currentThreadId)
        val display = EngagementRepository.getThreadById(this, currentThreadId)
        activeAppointment = display?.activeAppointment

        renderAppointmentCard(activeAppointment)

        binding.containerDynamicMessages.removeAllViews()
        for (m in messages) {
            renderMessageItem(m, m.senderId == currentUserId)
        }
        binding.scrollChatMessages.post {
            binding.scrollChatMessages.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun renderAppointmentCard(appt: AppointmentEntity?) {
        if (appt == null) {
            binding.cardDirectAppointment.visibility = View.GONE
            return
        }
        binding.cardDirectAppointment.visibility = View.VISIBLE
        binding.tvAppointmentTime.text = "🕒 ${appt.scheduledTimeText} ${appt.scheduledDateText}"
        binding.tvAppointmentDetailChat.text = "📍 ${appt.locationHub}"

        when (appt.status) {
            "CONFIRMED" -> {
                binding.tvAppointmentStatusTag.text = "✓ Đã xác nhận"
                binding.tvAppointmentStatusTag.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#ECFDF5"))
                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#047857"))
                binding.btnConfirmAppointmentInChat.visibility = View.VISIBLE
                binding.btnConfirmAppointmentInChat.isEnabled = false
                binding.btnConfirmAppointmentInChat.text = "✓ Đã xác nhận"
                binding.btnRescheduleAppointmentInChat.visibility = View.VISIBLE
            }
            "DECLINED", "CANCELLED" -> {
                binding.tvAppointmentStatusTag.text = "✕ Đã từ chối"
                binding.tvAppointmentStatusTag.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#DC2626"))
                binding.btnConfirmAppointmentInChat.visibility = View.GONE
                binding.btnRescheduleAppointmentInChat.visibility = View.VISIBLE
            }
            else -> {
                binding.tvAppointmentStatusTag.text = if (appt.status == "RESCHEDULED") "● Đề xuất đổi giờ" else "● Chờ xác nhận"
                binding.tvAppointmentStatusTag.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#B45309"))
                binding.btnConfirmAppointmentInChat.visibility = View.VISIBLE
                binding.btnConfirmAppointmentInChat.isEnabled = true
                binding.btnConfirmAppointmentInChat.text = "✓ Xác nhận hẹn"
                binding.btnRescheduleAppointmentInChat.visibility = View.VISIBLE
            }
        }
    }

    private fun renderMessageItem(msg: ChatMessageEntity, isMe: Boolean) {
        if (msg.messageType == "SYSTEM") {
            val sysTv = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    topMargin = 16
                }
                text = msg.content
                setTextColor(Color.parseColor("#065F46"))
                setBackgroundResource(R.drawable.bg_badge_white_pill)
                textSize = 11.5f
                setPadding(24, 12, 24, 12)
            }
            binding.containerDynamicMessages.addView(sysTv)
            return
        }

        if (isMe) {
            appendOutgoingBubble(msg.content, "${msg.timeLabel} ✔✔")
        } else {
            appendIncomingBubble(msg.content, msg.timeLabel)
        }
    }

    private fun sendAndPersistMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || currentThreadId.isBlank()) return
        lifecycleScope.launch {
            EngagementRepository.sendMessage(this@DirectChatActivity, currentThreadId, clean)
            refreshMessagesAndAppointment()
        }
    }

    private fun setupClickEvents() {
        binding.btnBackChat.setOnClickListener { finish() }

        binding.btnChatMoreOptions.setOnClickListener {
            val options = arrayOf(
                "Xem trang cá nhân của $currentSellerName",
                if (isPinned) "Bỏ ghim đoạn hội thoại" else "Ghim đoạn hội thoại",
                if (isMuted) "Bật thông báo tin nhắn" else "Tắt thông báo tin nhắn",
                "Báo cáo người bán"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn cuộc trò chuyện")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(this, SellerProfileActivity::class.java).apply {
                            putExtra("extra_seller_id", currentPartnerId)
                            putExtra("EXTRA_SELLER_ID", currentPartnerId)
                            putExtra("extra_seller_name", currentSellerName)
                        })
                        1 -> lifecycleScope.launch {
                            isPinned = !isPinned
                            EngagementRepository.setThreadPinned(this@DirectChatActivity, currentThreadId, isPinned)
                            Toast.makeText(this@DirectChatActivity, if (isPinned) "Đã ghim hội thoại!" else "Đã bỏ ghim", Toast.LENGTH_SHORT).show()
                        }
                        2 -> lifecycleScope.launch {
                            isMuted = !isMuted
                            EngagementRepository.setThreadMuted(this@DirectChatActivity, currentThreadId, isMuted)
                            Toast.makeText(this@DirectChatActivity, if (isMuted) "Đã tắt thông báo" else "Đã bật thông báo", Toast.LENGTH_SHORT).show()
                        }
                        3 -> Toast.makeText(this, "Đã gửi báo cáo để BQT UniTrade xem xét", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnChatUserProfile.setOnClickListener {
            startActivity(Intent(this, SellerProfileActivity::class.java).apply {
                putExtra("extra_seller_id", currentPartnerId)
                putExtra("EXTRA_SELLER_ID", currentPartnerId)
                putExtra("extra_seller_name", currentSellerName)
            })
        }

        binding.btnViewListingDetail.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                if (!currentListingId.isNullOrBlank()) putExtra(ProductDetailActivity.EXTRA_ID, currentListingId)
                putExtra(ProductDetailActivity.EXTRA_TITLE, currentProductTitle)
            }
            startActivity(intent)
        }

        binding.btnCloseSafetyBanner.setOnClickListener {
            binding.layoutSafetyBanner.visibility = View.GONE
        }

        binding.btnConfirmAppointmentInChat.setOnClickListener {
            val apptId = activeAppointment?.id ?: return@setOnClickListener
            lifecycleScope.launch {
                EngagementRepository.respondAppointment(this@DirectChatActivity, apptId, "CONFIRMED")
                refreshMessagesAndAppointment()
                Toast.makeText(this@DirectChatActivity, "✓ Bạn đã xác nhận lịch hẹn!", Toast.LENGTH_SHORT).show()
            }
        }

        val openScheduleSheet = {
            val sheet = ScheduleAppointmentBottomSheetFragment.newInstance(
                threadId = currentThreadId,
                listingId = currentListingId,
                listingTitle = currentProductTitle,
                receiverId = currentPartnerId,
                receiverName = currentSellerName
            )
            sheet.onAppointmentSent = { _, _, _, _ ->
                lifecycleScope.launch { refreshMessagesAndAppointment() }
            }
            sheet.show(supportFragmentManager, ScheduleAppointmentBottomSheetFragment.TAG)
        }

        binding.btnRescheduleAppointmentInChat.setOnClickListener { openScheduleSheet() }
        binding.chipAppointment.setOnClickListener { openScheduleSheet() }

        binding.btnDeclineAppointmentInChat.setOnClickListener {
            val apptId = activeAppointment?.id ?: return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("Từ chối lịch hẹn")
                .setMessage("Bạn có chắc chắn muốn hủy lịch hẹn này?")
                .setPositiveButton("Xác nhận hủy") { _, _ ->
                    lifecycleScope.launch {
                        EngagementRepository.respondAppointment(this@DirectChatActivity, apptId, "DECLINED")
                        refreshMessagesAndAppointment()
                        Toast.makeText(this@DirectChatActivity, "Đã hủy lịch hẹn", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Quay lại", null)
                .show()
        }

        binding.chipStock.setOnClickListener { sendAndPersistMessage("Bạn ơi món \"$currentProductTitle\" này còn không?") }
        binding.chipBargain.setOnClickListener { sendAndPersistMessage("Bạn có thể bớt giá một chút cho sinh viên được không ạ?") }

        binding.btnAddAttachment.setOnClickListener {
            val attachOptions = arrayOf(
                "📅 Đặt lịch hẹn giao dịch (Chọn giờ KTX)",
                "📍 Chia sẻ vị trí điểm hẹn an toàn",
                "📷 Gửi ảnh thẻ SV xác minh"
            )
            AlertDialog.Builder(this)
                .setTitle("Đính kèm giao dịch")
                .setItems(attachOptions) { _, which ->
                    when (which) {
                        0 -> openScheduleSheet()
                        1 -> sendAndPersistMessage("📍 Mình đang ở: Sảnh KTX Khu A – gần bàn bảo vệ")
                        2 -> Toast.makeText(this, "Đã chia sẻ trạng thái xác minh sinh viên", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        binding.btnAttachGallery.setOnClickListener {
            Toast.makeText(this, "Chọn ảnh từ thư viện thiết bị...", Toast.LENGTH_SHORT).show()
        }
        binding.btnAttachCamera.setOnClickListener {
            Toast.makeText(this, "Mở máy ảnh chụp nhanh...", Toast.LENGTH_SHORT).show()
        }
        binding.btnEmoji.setOnClickListener {
            binding.etMessageInput.append(" 😊")
        }
        binding.btnVoice.setOnClickListener {
            Toast.makeText(this, "Tính năng ghi âm đang sẵn sàng", Toast.LENGTH_SHORT).show()
        }

        binding.btnSendMessage.setOnClickListener {
            val text = binding.etMessageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                binding.etMessageInput.text.clear()
                sendAndPersistMessage(text)
            }
        }
    }

    private fun appendOutgoingBubble(msg: String, timeMeta: String) {
        val bubbleCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 14 }
            gravity = Gravity.END
            orientation = LinearLayout.VERTICAL
        }

        val tvMsg = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = 110 }
            text = msg
            setTextColor(Color.WHITE)
            setBackgroundResource(R.drawable.bg_chat_bubble_me)
            textSize = 13f
            setPadding(32, 24, 32, 24)
        }

        val tvMeta = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 4
                marginEnd = 6
            }
            text = timeMeta
            setTextColor(Color.parseColor("#006C4A"))
            textSize = 10f
        }

        bubbleCol.addView(tvMsg)
        bubbleCol.addView(tvMeta)
        binding.containerDynamicMessages.addView(bubbleCol)
    }

    private fun appendIncomingBubble(replyMsg: String, timeStr: String) {
        val row = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 14 }
            gravity = Gravity.START
            orientation = LinearLayout.HORIZONTAL
        }

        val avatar = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                (32 * resources.displayMetrics.density).toInt(),
                (32 * resources.displayMetrics.density).toInt()
            ).apply { marginEnd = (8 * resources.displayMetrics.density).toInt() }
            radius = 16 * resources.displayMetrics.density
            cardElevation = 0f
            strokeWidth = (1 * resources.displayMetrics.density).toInt()
            strokeColor = Color.parseColor("#CBD5E1")

            val iv = ImageView(this@DirectChatActivity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
                setImageResource(currentSellerAvatar)
            }
            addView(iv)
        }

        val col = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }

        val tvName = TextView(this).apply {
            text = currentSellerName
            setTextColor(Color.parseColor("#64748B"))
            textSize = 11f
        }

        val tvMsg = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 4
                marginEnd = 80
            }
            text = replyMsg
            setTextColor(Color.parseColor("#1E293B"))
            setBackgroundResource(R.drawable.bg_chat_bubble_other_soft)
            textSize = 13f
            setPadding(32, 24, 32, 24)
        }

        val tvTime = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 4
                marginStart = 6
            }
            text = timeStr
            setTextColor(Color.parseColor("#64748B"))
            textSize = 10f
        }

        col.addView(tvName)
        col.addView(tvMsg)
        col.addView(tvTime)
        row.addView(avatar)
        row.addView(col)
        binding.containerDynamicMessages.addView(row)
    }

    companion object {
        const val EXTRA_THREAD_ID = "extra_thread_id"
        const val EXTRA_SELLER_ID = "extra_seller_id"
        const val EXTRA_SELLER_NAME = "extra_seller_name"
        const val EXTRA_LISTING_ID = "extra_listing_id"
        const val EXTRA_PRODUCT_TITLE = "extra_product_title"
        const val EXTRA_SELLER_AVATAR = "extra_seller_avatar"
        const val EXTRA_INITIAL_MESSAGE = "extra_initial_message"
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.chat

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import vn.edu.ute.apppasscsinhvin_nhom11.R
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentChatInboxBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemChatThreadBinding

class ChatInboxFragment : Fragment() {

    private var _binding: FragmentChatInboxBinding? = null
    private val binding get() = _binding!!

    data class ChatThreadItem(
        val name: String,
        val productTitle: String,
        val lastMessage: String,
        val time: String,
        val hasAppointment: Boolean = false,
        val appointmentTime: String = "",
        val isUnread: Boolean = false,
        val avatarRes: Int = R.drawable.img_detail_seller_avatar
    )

    private val sampleChats = listOf(
        ChatThreadItem(
            name = "Trần Hoàng Nam",
            productTitle = "Giáo trình Giải tích 1 & 2",
            lastMessage = "Mình có mặt ở sảnh Thư viện rồi nha, đang ngồi bàn số 3.",
            time = "15:30",
            hasAppointment = true,
            appointmentTime = "📅 Hẹn 16:00",
            isUnread = true,
            avatarRes = R.drawable.img_detail_seller_avatar
        ),
        ChatThreadItem(
            name = "Lê Minh Anh",
            productTitle = "Máy tính Casio fx-580VN X",
            lastMessage = "Sách còn mới 95% không bạn ơi?",
            time = "14:15",
            isUnread = true,
            avatarRes = R.drawable.img_avatar_le_minh_anh
        ),
        ChatThreadItem(
            name = "Nguyễn Văn Hùng",
            productTitle = "Nồi cơm điện mini Lock&Lock",
            lastMessage = "Nồi cơm điện bạn còn bán không vậy?",
            time = "Hôm qua",
            isUnread = false,
            avatarRes = R.drawable.img_avatar_nguyen_van_hung
        ),
        ChatThreadItem(
            name = "Phạm Thảo Vy",
            productTitle = "Bàn học gấp gọn sinh viên",
            lastMessage = "Cảm ơn bạn nhé, bàn học dùng rất tốt!",
            time = "2 ngày",
            isUnread = false,
            avatarRes = R.drawable.img_avatar_pham_thao_vy
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatInboxBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnTabNotificationsNav.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.notification.NotificationsActivity::class.java)
            startActivity(intent)
        }

        binding.chipChatAll.setOnClickListener { setupChatThreads(sampleChats) }
        binding.chipChatBuying.setOnClickListener { setupChatThreads(sampleChats.take(2)) }
        binding.chipChatSelling.setOnClickListener { setupChatThreads(sampleChats.takeLast(2)) }
        binding.chipChatAppointments.setOnClickListener { setupChatThreads(sampleChats.filter { it.hasAppointment }) }

        setupChatThreads(sampleChats)
    }

    private fun setupChatThreads(chats: List<ChatThreadItem>) {
        binding.containerChatThreads.removeAllViews()

        for (item in chats) {
            val itemBinding = ItemChatThreadBinding.inflate(LayoutInflater.from(requireContext()), binding.containerChatThreads, false)
            itemBinding.tvSenderName.text = item.name
            itemBinding.ivSenderAvatar.setImageResource(item.avatarRes)
            itemBinding.ivSenderAvatar.setPadding(0, 0, 0, 0)
            itemBinding.tvProductContextTag.text = item.productTitle
            itemBinding.tvLastMessage.text = item.lastMessage
            itemBinding.tvChatTimestamp.text = item.time

            if (item.hasAppointment) {
                itemBinding.tvAppointmentTag.visibility = View.VISIBLE
                itemBinding.tvAppointmentTag.text = item.appointmentTime
            } else {
                itemBinding.tvAppointmentTag.visibility = View.GONE
            }

            itemBinding.viewUnreadIndicator.visibility = if (item.isUnread) View.VISIBLE else View.GONE

            itemBinding.root.setOnClickListener {
                val intent = Intent(requireContext(), DirectChatActivity::class.java).apply {
                    putExtra(DirectChatActivity.EXTRA_SELLER_NAME, item.name)
                    putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, item.productTitle)
                    putExtra(DirectChatActivity.EXTRA_SELLER_AVATAR, item.avatarRes)
                }
                startActivity(intent)
            }

            binding.containerChatThreads.addView(itemBinding.root)
        }
    }

    private var currentInboxFilter = "ALL"
    private var chatSearchQuery = ""
    private var inboxListenersBound = false

    override fun onResume() {
        super.onResume()
        bindDbInboxListeners()
        loadInboxThreadsFromDb()
    }

    private fun bindDbInboxListeners() {
        if (inboxListenersBound || _binding == null) return
        inboxListenersBound = true

        binding.chipChatAll.setOnClickListener {
            currentInboxFilter = "ALL"
            loadInboxThreadsFromDb()
        }
        binding.chipChatBuying.setOnClickListener {
            currentInboxFilter = "BUYING"
            loadInboxThreadsFromDb()
        }
        binding.chipChatSelling.setOnClickListener {
            currentInboxFilter = "SELLING"
            loadInboxThreadsFromDb()
        }
        binding.chipChatAppointments.setOnClickListener {
            currentInboxFilter = "APPOINTMENTS"
            loadInboxThreadsFromDb()
        }
        binding.btnTabNotificationsNav.setOnClickListener {
            startActivity(Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.notification.NotificationsActivity::class.java))
        }
        binding.etSearchChat.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                chatSearchQuery = s?.toString()?.trim().orEmpty()
                loadInboxThreadsFromDb()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun loadInboxThreadsFromDb() {
        vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchWithView(this) {
            val ctx = context ?: return@launchWithView
            val allThreads = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository.getInboxThreads(ctx, "ALL")
            val filteredByTab = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository.getInboxThreads(ctx, currentInboxFilter)
            val unreadNotifs = vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository.getNotifications(ctx, "ALL").count { !it.isRead }

            if (_binding == null) return@launchWithView

            val unreadChatCount = allThreads.sumOf { it.thread.unreadCount }.coerceAtLeast(allThreads.count { it.thread.unreadCount > 0 })
            binding.tvChatUnreadBadge.text = unreadChatCount.toString()
            binding.tvChatUnreadBadge.visibility = if (unreadChatCount > 0) View.VISIBLE else View.GONE
            binding.tvNotifyUnreadBadge.text = unreadNotifs.toString()
            binding.tvNotifyUnreadBadge.visibility = if (unreadNotifs > 0) View.VISIBLE else View.GONE

            binding.chipChatAll.text = "Tất cả (${allThreads.size})"
            binding.chipChatBuying.text = "Đang mua (${allThreads.count { it.isBuyingByCurrentUser }})"
            binding.chipChatSelling.text = "Đang bán (${allThreads.count { !it.isBuyingByCurrentUser }})"
            binding.chipChatAppointments.text = "📅 Lịch hẹn (${allThreads.count { it.activeAppointment != null }})"

            val normSearch = vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.normalizeText(chatSearchQuery)
            val displayed = if (normSearch.isEmpty()) {
                filteredByTab
            } else {
                filteredByTab.filter { item ->
                    val nameNorm = vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.normalizeText(item.partner?.fullName.orEmpty())
                    val itemNorm = vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils.normalizeText(item.thread.listingTitle)
                    nameNorm.contains(normSearch) || itemNorm.contains(normSearch)
                }
            }

            binding.containerChatThreads.removeAllViews()
            if (displayed.isEmpty()) {
                val tv = android.widget.TextView(ctx).apply {
                    text = "Chưa có cuộc trò chuyện nào phù hợp."
                    setTextColor(android.graphics.Color.parseColor("#64748B"))
                    textSize = 14f
                    setPadding(32, 64, 32, 64)
                    gravity = android.view.Gravity.CENTER
                }
                binding.containerChatThreads.addView(tv)
                return@launchWithView
            }

            val inflater = LayoutInflater.from(ctx)
            for (item in displayed) {
                val row = vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemChatThreadBinding.inflate(
                    inflater,
                    binding.containerChatThreads,
                    false
                )
                val partnerName = item.partner?.fullName ?: "Sinh viên UniTrade"
                row.tvSenderName.text = if (item.thread.isPinned) "📌 $partnerName" else partnerName
                row.tvChatTimestamp.text = item.thread.lastTimeLabel
                row.tvProductContextTag.text = item.thread.listingTitle
                row.tvLastMessage.text = item.thread.lastMessage
                row.viewUnreadIndicator.visibility = if (item.thread.unreadCount > 0) View.VISIBLE else View.GONE
                row.ivVerifiedBadgeMini.visibility =
                    if (item.partner?.verificationStatus == "VERIFIED") View.VISIBLE else View.GONE

                if (item.activeAppointment != null) {
                    row.tvAppointmentTag.visibility = View.VISIBLE
                    row.tvAppointmentTag.text = "📅 Hẹn ${item.activeAppointment.scheduledTimeText}"
                } else {
                    row.tvAppointmentTag.visibility = View.GONE
                }

                vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver.bindImage(
                    ctx,
                    row.ivSenderAvatar,
                    item.partner?.avatarResName,
                    item.partner?.avatarUri,
                    R.drawable.img_detail_seller_avatar
                )

                row.root.setOnClickListener {
                    val intent = Intent(ctx, DirectChatActivity::class.java).apply {
                        putExtra(DirectChatActivity.EXTRA_THREAD_ID, item.thread.id)
                        putExtra(DirectChatActivity.EXTRA_SELLER_ID, item.partner?.id ?: "")
                        putExtra(DirectChatActivity.EXTRA_SELLER_NAME, partnerName)
                        putExtra(DirectChatActivity.EXTRA_LISTING_ID, item.thread.listingId ?: "")
                        putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, item.thread.listingTitle)
                    }
                    startActivity(intent)
                }

                binding.containerChatThreads.addView(row.root)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ChatInboxFragment()
    }
}

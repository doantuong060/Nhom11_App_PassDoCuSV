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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ChatInboxFragment()
    }
}

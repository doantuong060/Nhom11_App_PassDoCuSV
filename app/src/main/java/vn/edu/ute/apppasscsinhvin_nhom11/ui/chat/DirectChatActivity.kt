package vn.edu.ute.apppasscsinhvin_nhom11.ui.chat

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityDirectChatBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.appointment.ScheduleAppointmentBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class DirectChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDirectChatBinding
    private var currentSellerAvatar: Int = R.drawable.img_detail_seller_avatar
    private var currentSellerName: String = "Trần Hoàng Nam"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDirectChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val seller = intent.getStringExtra(EXTRA_SELLER_NAME)
            ?: intent.getStringExtra("CHAT_USER_NAME")
            ?: "Trần Hoàng Nam"
        currentSellerName = seller

        val sellerAvatar = intent.getIntExtra(EXTRA_SELLER_AVATAR, R.drawable.img_detail_seller_avatar)
        currentSellerAvatar = sellerAvatar

        val product = intent.getStringExtra(EXTRA_PRODUCT_TITLE)
            ?: intent.getStringExtra("CHAT_ITEM_TITLE")
            ?: "Combo Sách Giải tích 1 & 2"

        val latestMsg = intent.getStringExtra("EXTRA_LATEST_MESSAGE")
        val location = intent.getStringExtra("EXTRA_LOCATION")

        binding.tvChatSellerName.text = seller
        binding.tvChatProductTitle.text = product
        binding.ivChatSellerAvatar.setImageResource(sellerAvatar)
        binding.tvMsgSellerName.text = seller
        binding.ivMsgSellerAvatar.setImageResource(sellerAvatar)
        binding.ivMsgSellerAvatar2.setImageResource(sellerAvatar)
        binding.ivMsgSellerAvatarTyping.setImageResource(sellerAvatar)

        if (!latestMsg.isNullOrEmpty()) {
            binding.tvLatestSellerMessage.text = latestMsg
        }
        if (!location.isNullOrEmpty()) {
            binding.tvAppointmentDetailChat.text = "📍 $location"
        }

        setupClickEvents()
    }

    private fun setupClickEvents() {
        binding.btnBackChat.setOnClickListener {
            finish()
        }

        // More options menu
        binding.btnChatMoreOptions.setOnClickListener {
            val options = arrayOf(
                "Xem trang cá nhân của Nam",
                "Ghim đoạn hội thoại",
                "Tắt thông báo tin nhắn",
                "Báo cáo người bán"
            )
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn cuộc trò chuyện")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> startActivity(Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity::class.java))
                        1 -> Toast.makeText(this, "Đã ghim đoạn chat lên đầu danh sách!", Toast.LENGTH_SHORT).show()
                        2 -> Toast.makeText(this, "Đã tắt thông báo tin nhắn", Toast.LENGTH_SHORT).show()
                        3 -> Toast.makeText(this, "Đã gửi yêu cầu kiểm tra tài khoản người bán", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        binding.btnChatUserProfile.setOnClickListener {
            startActivity(Intent(this, vn.edu.ute.apppasscsinhvin_nhom11.ui.profile.SellerProfileActivity::class.java))
        }

        // Xem tin chi tiết
        binding.btnViewListingDetail.setOnClickListener {
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("PRODUCT_TITLE", binding.tvChatProductTitle.text.toString())
                putExtra("PRODUCT_PRICE", binding.tvChatProductPrice.text.toString())
            }
            startActivity(intent)
        }

        // Close safety banner
        binding.btnCloseSafetyBanner.setOnClickListener {
            binding.layoutSafetyBanner.visibility = View.GONE
        }

        // Appointment Card Actions
        binding.btnConfirmAppointmentInChat.setOnClickListener {
            binding.tvAppointmentStatusTag.text = "✓ Đã xác nhận"
            binding.tvAppointmentStatusTag.backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.parseColor("#ECFDF5"))
            binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#047857"))

            binding.btnConfirmAppointmentInChat.text = "✓ Đã xác nhận"
            binding.btnConfirmAppointmentInChat.isEnabled = false
            binding.btnConfirmAppointmentInChat.backgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.parseColor("#006C4A"))

            Toast.makeText(this, "✓ Bạn đã xác nhận lịch hẹn 16:00 tại sảnh KTX!", Toast.LENGTH_SHORT).show()
        }

        binding.btnRescheduleAppointmentInChat.setOnClickListener {
            val sheet = ScheduleAppointmentBottomSheetFragment.newInstance()
            sheet.onAppointmentSent = { date, time, location, note ->
                binding.tvAppointmentTime.text = "🕒 $time $date"
                binding.tvAppointmentDetailChat.text = "📍 $location"
                binding.tvAppointmentStatusTag.text = "● Chờ xác nhận"
                binding.tvAppointmentStatusTag.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#B45309"))
                sendBubble("Nam ơi, mình hẹn gặp lúc $time ($date) tại $location nhé! ${if (note.isNotEmpty()) "Ghi chú: $note" else ""}")
            }
            sheet.show(supportFragmentManager, ScheduleAppointmentBottomSheetFragment.TAG)
        }

        binding.btnDeclineAppointmentInChat.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Từ chối lịch hẹn")
                .setMessage("Bạn có chắc chắn muốn hủy lịch hẹn lúc 16:00 này?")
                .setPositiveButton("Xác nhận hủy") { _, _ ->
                    binding.tvAppointmentStatusTag.text = "✕ Đã từ chối"
                    binding.tvAppointmentStatusTag.backgroundTintList =
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                    binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#DC2626"))
                    binding.btnConfirmAppointmentInChat.visibility = View.GONE
                    binding.btnRescheduleAppointmentInChat.visibility = View.GONE
                    Toast.makeText(this, "Đã hủy lịch hẹn", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Quay lại", null)
                .show()
        }

        // Quick Reply Chips
        binding.chipAppointment.setOnClickListener {
            val sheet = ScheduleAppointmentBottomSheetFragment.newInstance()
            sheet.onAppointmentSent = { date, time, location, note ->
                binding.tvAppointmentTime.text = "🕒 $time $date"
                binding.tvAppointmentDetailChat.text = "📍 $location"
                binding.tvAppointmentStatusTag.text = "● Chờ xác nhận"
                binding.tvAppointmentStatusTag.backgroundTintList =
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#B45309"))
                sendBubble("Nam ơi, mình hẹn gặp lúc $time ($date) tại $location nhé! ${if (note.isNotEmpty()) "Ghi chú: $note" else ""}")
            }
            sheet.show(supportFragmentManager, ScheduleAppointmentBottomSheetFragment.TAG)
        }

        binding.chipStock.setOnClickListener {
            sendBubble("Bạn ơi bộ sách này còn hàng không?")
        }

        binding.chipBargain.setOnClickListener {
            sendBubble("Bạn có thể bớt giá một chút cho sinh viên năm nhất được không?")
        }

        // Attachments
        binding.btnAddAttachment.setOnClickListener {
            val attachOptions = arrayOf(
                "📅 Đặt lịch hẹn giao dịch (Chọn giờ KTX)",
                "📍 Chia sẻ vị trí điểm hẹn an toàn",
                "📷 Gửi ảnh thẻ SV xác minh",
                "📄 Gửi tài liệu đính kèm"
            )
            AlertDialog.Builder(this)
                .setTitle("Đính kèm giao dịch")
                .setItems(attachOptions) { _, which ->
                    when (which) {
                        0 -> {
                            val sheet = ScheduleAppointmentBottomSheetFragment.newInstance()
                            sheet.onAppointmentSent = { date, time, location, note ->
                                binding.tvAppointmentTime.text = "🕒 $time $date"
                                binding.tvAppointmentDetailChat.text = "📍 $location"
                                binding.tvAppointmentStatusTag.text = "● Chờ xác nhận"
                                binding.tvAppointmentStatusTag.backgroundTintList =
                                    android.content.res.ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                                binding.tvAppointmentStatusTag.setTextColor(Color.parseColor("#B45309"))
                                sendBubble("Nam ơi, mình hẹn gặp lúc $time ($date) tại $location nhé! ${if (note.isNotEmpty()) "Ghi chú: $note" else ""}")
                            }
                            sheet.show(supportFragmentManager, ScheduleAppointmentBottomSheetFragment.TAG)
                        }
                        1 -> sendBubble("📍 Mình đang ở: Sảnh KTX Khu A – gần bàn bảo vệ")
                        2 -> Toast.makeText(this, "Mở thư viện ảnh thẻ sinh viên...", Toast.LENGTH_SHORT).show()
                        3 -> Toast.makeText(this, "Chọn file tài liệu đề cương...", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        binding.btnAttachGallery.setOnClickListener {
            Toast.makeText(this, "Mở thư viện ảnh gửi cho người bán...", Toast.LENGTH_SHORT).show()
        }

        binding.btnAttachCamera.setOnClickListener {
            Toast.makeText(this, "Mở máy ảnh chụp nhanh...", Toast.LENGTH_SHORT).show()
        }

        binding.btnEmoji.setOnClickListener {
            Toast.makeText(this, "Chọn biểu tượng cảm xúc 😊", Toast.LENGTH_SHORT).show()
        }

        binding.btnVoice.setOnClickListener {
            Toast.makeText(this, "Đang ghi âm tin nhắn thoại... 🎙️", Toast.LENGTH_SHORT).show()
        }

        // Send button
        binding.btnSendMessage.setOnClickListener {
            val text = binding.etMessageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                sendBubble(text)
                binding.etMessageInput.text.clear()

                // Giả lập Nam phản hồi sau 2s
                Handler(Looper.getMainLooper()).postDelayed({
                    receiveSellerReply("Ok bạn nha! Mình đã ghi nhận tin nhắn của bạn.")
                }, 2000)
            }
        }
    }

    private fun sendBubble(msg: String) {
        val bubbleCol = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            gravity = Gravity.END
            orientation = LinearLayout.VERTICAL
        }

        val tvMsg = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = 120
            }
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
            text = "Vừa xong ✔✔"
            setTextColor(Color.parseColor("#006C4A"))
            textSize = 10f
        }

        bubbleCol.addView(tvMsg)
        bubbleCol.addView(tvMeta)
        binding.containerDynamicMessages.addView(bubbleCol)

        binding.scrollChatMessages.post {
            binding.scrollChatMessages.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun receiveSellerReply(replyMsg: String) {
        val row = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            gravity = Gravity.START
            orientation = LinearLayout.HORIZONTAL
        }

        // Avatar Seller Card
        val avatar = com.google.android.material.card.MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                (32 * resources.displayMetrics.density).toInt(),
                (32 * resources.displayMetrics.density).toInt()
            ).apply {
                marginEnd = (8 * resources.displayMetrics.density).toInt()
            }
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
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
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
            text = "Vừa xong"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 10f
        }

        col.addView(tvName)
        col.addView(tvMsg)
        col.addView(tvTime)

        row.addView(avatar)
        row.addView(col)

        binding.containerDynamicMessages.addView(row)
        binding.scrollChatMessages.post {
            binding.scrollChatMessages.fullScroll(View.FOCUS_DOWN)
        }
    }

    companion object {
        const val EXTRA_SELLER_NAME = "extra_seller_name"
        const val EXTRA_PRODUCT_TITLE = "extra_product_title"
        const val EXTRA_SELLER_AVATAR = "extra_seller_avatar"
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.chat

import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityDirectChatBinding

class DirectChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDirectChatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDirectChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val seller = intent.getStringExtra(EXTRA_SELLER_NAME) ?: intent.getStringExtra("CHAT_USER_NAME") ?: "Trần Hoàng Nam"
        val product = intent.getStringExtra(EXTRA_PRODUCT_TITLE) ?: intent.getStringExtra("CHAT_ITEM_TITLE") ?: "Giáo trình Giải tích 1 & 2"
        val latestMsg = intent.getStringExtra("EXTRA_LATEST_MESSAGE")
        val location = intent.getStringExtra("EXTRA_LOCATION")

        binding.tvChatSellerName.text = seller
        binding.tvChatProductTitle.text = product

        if (!latestMsg.isNullOrEmpty()) {
            binding.tvLatestSellerMessage.text = latestMsg
        }
        if (!location.isNullOrEmpty()) {
            binding.tvAppointmentDetailChat.text = "⏰ 16:00 Hôm nay • 📍 $location"
        }

        setupClickEvents()
    }

    private fun setupClickEvents() {
        binding.btnBackChat.setOnClickListener {
            finish()
        }

        binding.btnBookAppointmentInChat.setOnClickListener {
            Toast.makeText(this, "Mở popup Đặt lịch hẹn giao dịch", Toast.LENGTH_SHORT).show()
        }

        binding.btnAttachFile.setOnClickListener {
            Toast.makeText(this, "Chọn ảnh thật hoặc video ngắn món đồ", Toast.LENGTH_SHORT).show()
        }

        binding.btnSendMessage.setOnClickListener {
            val text = binding.etMessageInput.text.toString().trim()
            if (text.isNotEmpty()) {
                sendBubble(text)
                binding.etMessageInput.text.clear()
            }
        }

        binding.chipQuickReply1.setOnClickListener {
            sendBubble("📍 Mình đã đến điểm hẹn ở sảnh rồi nha!")
        }

        binding.chipQuickReply2.setOnClickListener {
            sendBubble("⏱️ Mình tới trễ khoảng 5 phút nhé, thông cảm giúp mình!")
        }

        binding.chipQuickReply3.setOnClickListener {
            sendBubble("💵 Mình đã chuẩn bị sẵn tiền mặt rồi nhé.")
        }
    }

    private fun sendBubble(msg: String) {
        val row = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            gravity = Gravity.END
        }

        val tv = TextView(this).apply {
            text = msg
            setTextColor(ContextCompat.getColor(this@DirectChatActivity, R.color.white))
            setBackgroundResource(R.drawable.bg_chat_bubble_me)
            textSize = 14f
        }

        row.addView(tv)
        binding.containerDynamicMessages.addView(row)
        binding.scrollChatMessages.post {
            binding.scrollChatMessages.fullScroll(android.view.View.FOCUS_DOWN)
        }
    }

    companion object {
        const val EXTRA_SELLER_NAME = "extra_seller_name"
        const val EXTRA_PRODUCT_TITLE = "extra_product_title"
    }
}

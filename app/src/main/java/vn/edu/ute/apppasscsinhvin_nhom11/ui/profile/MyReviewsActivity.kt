package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.DemandDetailActivity

class MyReviewsActivity : AppCompatActivity() {

    private lateinit var btnBackReviews: ImageView
    private lateinit var btnHeaderStudentBadge: View
    private lateinit var btnHelpTrustScore: ImageView

    // Tabs
    private lateinit var cardTabReceived: MaterialCardView
    private lateinit var cardTabWritten: MaterialCardView
    private lateinit var ivIconTabReceived: ImageView
    private lateinit var tvTabReceived: TextView
    private lateinit var ivIconTabWritten: ImageView
    private lateinit var tvTabWritten: TextView

    private lateinit var layoutReceivedReviews: LinearLayout
    private lateinit var layoutWrittenReviews: LinearLayout

    // Card 1
    private lateinit var btnProductGiaiTich: LinearLayout
    private lateinit var btnEditReply1: LinearLayout
    private lateinit var tvReplyContent1: TextView
    private lateinit var btnReportReview1: ImageView

    // Card 2
    private lateinit var btnProductCasio: LinearLayout
    private lateinit var btnAddReply2: LinearLayout
    private lateinit var tvBtnReplyText2: TextView
    private lateinit var layoutReplyContainer2: LinearLayout
    private lateinit var tvReplyContent2: TextView
    private lateinit var btnReportReview2: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_reviews)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnBackReviews = findViewById(R.id.btnBackReviews)
        btnHeaderStudentBadge = findViewById(R.id.btnHeaderStudentBadge)
        btnHelpTrustScore = findViewById(R.id.btnHelpTrustScore)

        cardTabReceived = findViewById(R.id.cardTabReceived)
        cardTabWritten = findViewById(R.id.cardTabWritten)
        ivIconTabReceived = findViewById(R.id.ivIconTabReceived)
        tvTabReceived = findViewById(R.id.tvTabReceived)
        ivIconTabWritten = findViewById(R.id.ivIconTabWritten)
        tvTabWritten = findViewById(R.id.tvTabWritten)

        layoutReceivedReviews = findViewById(R.id.layoutReceivedReviews)
        layoutWrittenReviews = findViewById(R.id.layoutWrittenReviews)

        btnProductGiaiTich = findViewById(R.id.btnProductGiaiTich)
        btnEditReply1 = findViewById(R.id.btnEditReply1)
        tvReplyContent1 = findViewById(R.id.tvReplyContent1)
        btnReportReview1 = findViewById(R.id.btnReportReview1)

        btnProductCasio = findViewById(R.id.btnProductCasio)
        btnAddReply2 = findViewById(R.id.btnAddReply2)
        tvBtnReplyText2 = findViewById(R.id.tvBtnReplyText2)
        layoutReplyContainer2 = findViewById(R.id.layoutReplyContainer2)
        tvReplyContent2 = findViewById(R.id.tvReplyContent2)
        btnReportReview2 = findViewById(R.id.btnReportReview2)
    }

    private fun setupListeners() {
        btnBackReviews.setOnClickListener {
            finish()
        }

        btnHeaderStudentBadge.setOnClickListener {
            Toast.makeText(this, "Huy hiệu sinh viên Bách Khoa uy tín 4.8 ★", Toast.LENGTH_SHORT).show()
        }

        btnHelpTrustScore.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🛡️ Điểm tín nhiệm sinh viên UniTrade")
                .setMessage("Điểm tín nhiệm được tổng hợp từ:\n\n1. Đánh giá sao từ các sinh viên đã hoàn tất giao dịch tại KTX (4.8/5.0 ★).\n2. Tỷ lệ hài lòng 98% (24/28 đánh giá 5 sao).\n3. Tốc độ phản hồi tin nhắn trong vòng 30 phút.\n4. Đã xác thực sinh viên Bách Khoa chính thức.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        // Tab switching
        cardTabReceived.setOnClickListener {
            selectTab(isReceived = true)
        }

        cardTabWritten.setOnClickListener {
            selectTab(isReceived = false)
        }

        // Card 1 Items & Actions
        btnProductGiaiTich.setOnClickListener {
            val intent = Intent(this, DemandDetailActivity::class.java)
            startActivity(intent)
        }

        btnEditReply1.setOnClickListener {
            val currentReply = tvReplyContent1.text.toString()
            showReplyDialog("Chỉnh sửa phản hồi của bạn", currentReply) { newReply ->
                tvReplyContent1.text = newReply
                Toast.makeText(this, "Đã cập nhật phản hồi thành công! ✨", Toast.LENGTH_SHORT).show()
            }
        }

        btnReportReview1.setOnClickListener {
            showReportDialog("Lê Minh Anh")
        }

        // Card 2 Items & Actions
        btnProductCasio.setOnClickListener {
            Toast.makeText(this, "Mở chi tiết đơn hàng: Máy tính Casio fx-580VN X", Toast.LENGTH_SHORT).show()
        }

        btnAddReply2.setOnClickListener {
            val isEditing = layoutReplyContainer2.visibility == View.VISIBLE
            val currentText = if (isEditing) tvReplyContent2.text.toString() else ""
            val title = if (isEditing) "Chỉnh sửa phản hồi" else "Phản hồi cho Đỗ Phương Uyên"

            showReplyDialog(title, currentText) { replyText ->
                layoutReplyContainer2.visibility = View.VISIBLE
                tvReplyContent2.text = replyText
                tvBtnReplyText2.text = "Chỉnh sửa phản hồi"
                Toast.makeText(this, "Đã gửi phản hồi cho bạn Uyên thành công! 💬", Toast.LENGTH_SHORT).show()
            }
        }

        btnReportReview2.setOnClickListener {
            showReportDialog("Đỗ Phương Uyên")
        }
    }

    private fun selectTab(isReceived: Boolean) {
        if (isReceived) {
            // Tab Đã nhận
            cardTabReceived.setCardBackgroundColor(0xFFFFFFFF.toInt())
            cardTabReceived.cardElevation = 4f
            tvTabReceived.setTextColor(0xFF0F172A.toInt())
            tvTabReceived.paint.isFakeBoldText = true
            ivIconTabReceived.setColorFilter(0xFF005237.toInt())

            cardTabWritten.setCardBackgroundColor(0x00000000)
            cardTabWritten.cardElevation = 0f
            tvTabWritten.setTextColor(0xFF64748B.toInt())
            tvTabWritten.paint.isFakeBoldText = false
            ivIconTabWritten.setColorFilter(0xFF64748B.toInt())

            layoutReceivedReviews.visibility = View.VISIBLE
            layoutWrittenReviews.visibility = View.GONE
        } else {
            // Tab Đã viết
            cardTabWritten.setCardBackgroundColor(0xFFFFFFFF.toInt())
            cardTabWritten.cardElevation = 4f
            tvTabWritten.setTextColor(0xFF0F172A.toInt())
            tvTabWritten.paint.isFakeBoldText = true
            ivIconTabWritten.setColorFilter(0xFF005237.toInt())

            cardTabReceived.setCardBackgroundColor(0x00000000)
            cardTabReceived.cardElevation = 0f
            tvTabReceived.setTextColor(0xFF64748B.toInt())
            tvTabReceived.paint.isFakeBoldText = false
            ivIconTabReceived.setColorFilter(0xFF64748B.toInt())

            layoutReceivedReviews.visibility = View.GONE
            layoutWrittenReviews.visibility = View.VISIBLE
        }
    }

    private fun showReplyDialog(title: String, initialContent: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(initialContent)
            setHint("Nhập nội dung phản hồi chân thành cho sinh viên...")
            setPadding(40, 30, 40, 30)
            minLines = 3
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Gửi phản hồi") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    onConfirm(text)
                } else {
                    Toast.makeText(this, "Nội dung phản hồi không được để trống", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showReportDialog(userName: String) {
        val reasons = arrayOf(
            "Đánh giá sai sự thật / Nhầm lẫn sản phẩm",
            "Ngôn từ không phù hợp / Thiếu văn minh",
            "Spam / Quảng cáo dịch vụ ngoài trường",
            "Lý do khác"
        )
        AlertDialog.Builder(this)
            .setTitle("Báo cáo đánh giá của $userName")
            .setItems(reasons) { _, which ->
                Toast.makeText(
                    this,
                    "Đã gửi báo cáo kiểm duyệt (${reasons[which]}). Ban Quản trị KTX sẽ xem xét!",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Đóng", null)
            .show()
    }
}

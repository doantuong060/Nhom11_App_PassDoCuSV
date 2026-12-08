package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.ReviewDisplay
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityMyReviewsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemReviewCardBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.ProductDetailActivity

class MyReviewsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyReviewsBinding
    private var showingReceived = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyReviewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        loadReviewsFromDb()
    }

    override fun onResume() {
        super.onResume()
        loadReviewsFromDb()
    }

    private fun loadReviewsFromDb() {
        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@MyReviewsActivity)
            val (received, written) = EngagementRepository.getMyReviews(this@MyReviewsActivity)

            // Summary metrics computed directly from received reviews
            val total = received.size
            val avg = if (total > 0) received.map { it.review.rating }.average() else (user?.ratingAvg ?: 5.0)
            val posRate = if (total > 0) (received.count { it.review.rating >= 4 } * 100) / total else 100

            binding.tvReviewSummaryAvg.text = String.format("%.1f", avg)
            binding.tvReviewSummaryCount.text = "$total lượt đánh giá"
            binding.tvReviewSummaryPositive.text = "👍 $posRate% hài lòng"

            val maxProg = total.coerceAtLeast(1)
            val c5 = received.count { it.review.rating == 5 }
            val c4 = received.count { it.review.rating == 4 }
            val c3 = received.count { it.review.rating == 3 }
            val c2 = received.count { it.review.rating == 2 }
            val c1 = received.count { it.review.rating <= 1 }

            binding.pbStar5.max = maxProg; binding.pbStar5.progress = c5; binding.tvStar5Count.text = c5.toString()
            binding.pbStar4.max = maxProg; binding.pbStar4.progress = c4; binding.tvStar4Count.text = c4.toString()
            binding.pbStar3.max = maxProg; binding.pbStar3.progress = c3; binding.tvStar3Count.text = c3.toString()
            binding.pbStar2.max = maxProg; binding.pbStar2.progress = c2; binding.tvStar2Count.text = c2.toString()
            binding.pbStar1.max = maxProg; binding.pbStar1.progress = c1; binding.tvStar1Count.text = c1.toString()

            binding.tvTabReceived.text = "Đã nhận (${received.size})"
            binding.tvTabWritten.text = "Đã viết (${written.size})"

            renderReviews(binding.layoutReceivedReviews, received, isReceivedTab = true)
            renderReviews(binding.layoutWrittenReviews, written, isReceivedTab = false)
            updateEmptyState(received.isEmpty(), written.isEmpty())
        }
    }

    private fun renderReviews(
        container: android.widget.LinearLayout,
        list: List<ReviewDisplay>,
        isReceivedTab: Boolean
    ) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)
        for (item in list) {
            val card = ItemReviewCardBinding.inflate(inflater, container, false)
            val review = item.review
            val partner = item.partner

            DrawableResolver.bindImage(
                card.ivReviewerAvatar,
                partner?.avatarResName,
                partner?.avatarUri,
                R.drawable.img_detail_seller_avatar
            )
            card.tvReviewerName.text = if (isReceivedTab) {
                partner?.fullName ?: "Sinh viên UniTrade"
            } else {
                "Đánh giá cho: ${partner?.fullName ?: "Người bán"}"
            }
            val campusLabel = partner?.university?.substringBefore("–")?.trim() ?: "Bách khoa"
            card.tvReviewerCampus.text = "🎓 $campusLabel"
            card.tvReviewTime.text = review.timeAgoLabel
            card.tvReviewComment.text = review.comment

            bindStars(
                listOf(card.ivStar1, card.ivStar2, card.ivStar3, card.ivStar4, card.ivStar5),
                review.rating
            )

            card.tvReviewOrderLabel.text = if (isReceivedTab) "Đơn hàng hoàn tất" else "Đã hoàn tất mua"
            card.tvReviewProductTitle.text = review.listingTitle
            card.tvReviewProductPrice.text = review.listingPriceText
            DrawableResolver.bindImage(
                card.ivReviewProductThumb,
                review.listingImageResName,
                null,
                R.drawable.img_listing_giai_tich
            )

            card.btnReviewProduct.setOnClickListener {
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra(ProductDetailActivity.EXTRA_ID, review.listingId ?: "")
                    putExtra(ProductDetailActivity.EXTRA_TITLE, review.listingTitle)
                }
                startActivity(intent)
            }

            if (!review.replyText.isNullOrBlank()) {
                card.layoutReplyContainer.visibility = View.VISIBLE
                card.tvReplyContent.text = review.replyText
                card.tvReplyButtonLabel.text = "Chỉnh sửa phản hồi"
            } else {
                card.layoutReplyContainer.visibility = View.GONE
                card.tvReplyButtonLabel.text = "Phản hồi"
            }

            if (isReceivedTab) {
                card.btnReplyReview.visibility = View.VISIBLE
                card.btnReplyReview.setOnClickListener {
                    showReplyDialog(
                        if (review.replyText.isNullOrBlank()) "Phản hồi cho ${partner?.fullName ?: "bạn học"}" else "Chỉnh sửa phản hồi",
                        review.replyText ?: ""
                    ) { newReply ->
                        lifecycleScope.launch {
                            EngagementRepository.replyToReview(this@MyReviewsActivity, review.id, newReply)
                            Toast.makeText(this@MyReviewsActivity, "✓ Đã lưu phản hồi vào CSDL!", Toast.LENGTH_SHORT).show()
                            loadReviewsFromDb()
                        }
                    }
                }
            } else {
                card.btnReplyReview.visibility = View.GONE
            }

            card.btnReportReview.setOnClickListener {
                showReportDialog(review.id, review.listingTitle, partner?.fullName ?: "Người dùng")
            }

            container.addView(card.root)
        }
    }

    private fun bindStars(stars: List<ImageView>, rating: Int) {
        stars.forEachIndexed { idx, iv ->
            iv.setColorFilter(if (idx < rating) 0xFFF59E0B.toInt() else 0xFFCBD5E1.toInt())
        }
    }

    private fun setupListeners() {
        binding.btnBackReviews.setOnClickListener { finish() }

        binding.btnHeaderStudentBadge.setOnClickListener {
            Toast.makeText(this, "Huy hiệu sinh viên uy tín ${binding.tvReviewSummaryAvg.text} ★", Toast.LENGTH_SHORT).show()
        }

        binding.btnHelpTrustScore.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🛡️ Điểm tín nhiệm sinh viên UniTrade")
                .setMessage(
                    "Điểm tín nhiệm được tính trực tiếp từ lịch sử đánh giá thực tế trên hệ thống:\n\n" +
                        "• Điểm trung bình: ${binding.tvReviewSummaryAvg.text}/5.0 ★\n" +
                        "• Tổng lượt đánh giá nhận được: ${binding.tvReviewSummaryCount.text}\n" +
                        "• ${binding.tvReviewSummaryPositive.text}"
                )
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        binding.cardTabReceived.setOnClickListener { selectTab(isReceived = true) }
        binding.cardTabWritten.setOnClickListener { selectTab(isReceived = false) }
    }

    private fun selectTab(isReceived: Boolean) {
        showingReceived = isReceived
        if (isReceived) {
            binding.cardTabReceived.setCardBackgroundColor(0xFFFFFFFF.toInt())
            binding.cardTabReceived.cardElevation = 4f
            binding.tvTabReceived.setTextColor(0xFF0F172A.toInt())
            binding.tvTabReceived.paint.isFakeBoldText = true
            binding.ivIconTabReceived.setColorFilter(0xFF005237.toInt())

            binding.cardTabWritten.setCardBackgroundColor(0x00000000)
            binding.cardTabWritten.cardElevation = 0f
            binding.tvTabWritten.setTextColor(0xFF64748B.toInt())
            binding.tvTabWritten.paint.isFakeBoldText = false
            binding.ivIconTabWritten.setColorFilter(0xFF64748B.toInt())

            binding.layoutReceivedReviews.visibility = View.VISIBLE
            binding.layoutWrittenReviews.visibility = View.GONE
        } else {
            binding.cardTabWritten.setCardBackgroundColor(0xFFFFFFFF.toInt())
            binding.cardTabWritten.cardElevation = 4f
            binding.tvTabWritten.setTextColor(0xFF0F172A.toInt())
            binding.tvTabWritten.paint.isFakeBoldText = true
            binding.ivIconTabWritten.setColorFilter(0xFF005237.toInt())

            binding.cardTabReceived.setCardBackgroundColor(0x00000000)
            binding.cardTabReceived.cardElevation = 0f
            binding.tvTabReceived.setTextColor(0xFF64748B.toInt())
            binding.tvTabReceived.paint.isFakeBoldText = false
            binding.ivIconTabReceived.setColorFilter(0xFF64748B.toInt())

            binding.layoutReceivedReviews.visibility = View.GONE
            binding.layoutWrittenReviews.visibility = View.VISIBLE
        }
        updateEmptyState(
            binding.layoutReceivedReviews.childCount == 0,
            binding.layoutWrittenReviews.childCount == 0
        )
    }

    private fun updateEmptyState(receivedEmpty: Boolean, writtenEmpty: Boolean) {
        val isEmpty = if (showingReceived) receivedEmpty else writtenEmpty
        binding.tvEmptyReviews.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun showReplyDialog(title: String, initialContent: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(initialContent)
            hint = "Nhập nội dung phản hồi chân thành cho sinh viên..."
            setPadding(40, 30, 40, 30)
            minLines = 3
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Gửi phản hồi") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) onConfirm(text)
                else Toast.makeText(this, "Nội dung phản hồi không được để trống", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showReportDialog(reviewId: String, listingTitle: String, userName: String) {
        val reasons = arrayOf(
            "Đánh giá sai sự thật / Nhầm lẫn sản phẩm",
            "Ngôn từ không phù hợp / Thiếu văn minh",
            "Spam / Quảng cáo dịch vụ ngoài trường",
            "Lý do khác"
        )
        AlertDialog.Builder(this)
            .setTitle("Báo cáo đánh giá của $userName")
            .setItems(reasons) { _, which ->
                lifecycleScope.launch {
                    EngagementRepository.reportReview(this@MyReviewsActivity, reviewId, listingTitle, reasons[which])
                    Toast.makeText(
                        this@MyReviewsActivity,
                        "✓ Đã ghi nhận báo cáo kiểm duyệt (${reasons[which]}).",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Đóng", null)
            .show()
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.review

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityTransactionReviewBinding

class TransactionReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTransactionReviewBinding
    private var currentRating = 5
    private val selectedImpressions = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTransactionReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bindProductData()
        setupDismissActions()
        setupStarRating()
        setupImpressionChips()
        setupCommentInput()
        setupSubmitButton()
    }

    private fun bindProductData() {
        val title = intent.getStringExtra(EXTRA_PRODUCT_TITLE) ?: "Giáo trình Giải tích 1 & 2 – NXB Giáo Dục"
        val price = intent.getStringExtra(EXTRA_PRODUCT_PRICE) ?: "100.000đ"
        val partner = intent.getStringExtra(EXTRA_PARTNER_NAME) ?: "Trần Hoàng Nam"

        binding.tvReviewProductTitle.text = title
        binding.tvReviewProductPrice.text = price
        binding.tvReviewPartnerName.text = partner
    }

    private fun setupDismissActions() {
        binding.viewDismissScrim.setOnClickListener {
            finish()
        }

        binding.btnCloseReview.setOnClickListener {
            finish()
        }
    }

    private fun setupStarRating() {
        val starViews = listOf(
            binding.ivStar1,
            binding.ivStar2,
            binding.ivStar3,
            binding.ivStar4,
            binding.ivStar5
        )

        starViews.forEachIndexed { index, starImageView ->
            starImageView.setOnClickListener {
                setRating(index + 1)
            }
        }

        setRating(5)
    }

    private fun setRating(rating: Int) {
        currentRating = rating
        val starViews = listOf(
            binding.ivStar1,
            binding.ivStar2,
            binding.ivStar3,
            binding.ivStar4,
            binding.ivStar5
        )

        starViews.forEachIndexed { index, starView ->
            if (index < rating) {
                starView.setColorFilter(Color.parseColor("#F59E0B"))
            } else {
                starView.setColorFilter(Color.parseColor("#CBD5E1"))
            }
        }

        when (rating) {
            5 -> {
                binding.tvSentimentPill.text = "😄 Tuyệt vời! Rất hài lòng"
                binding.tvSentimentPill.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
                binding.tvSentimentPill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#EFF6FF"))
                binding.tvSentimentPill.setTextColor(Color.parseColor("#1E40AF"))
            }
            4 -> {
                binding.tvSentimentPill.text = "😊 Rất tốt & Hài lòng"
                binding.tvSentimentPill.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
                binding.tvSentimentPill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DCFCE7"))
                binding.tvSentimentPill.setTextColor(Color.parseColor("#047857"))
            }
            3 -> {
                binding.tvSentimentPill.text = "😐 Tạm ổn / Bình thường"
                binding.tvSentimentPill.setBackgroundResource(R.drawable.bg_badge_amber_soft)
                binding.tvSentimentPill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
                binding.tvSentimentPill.setTextColor(Color.parseColor("#B45309"))
            }
            2 -> {
                binding.tvSentimentPill.text = "😕 Chưa thực sự hài lòng"
                binding.tvSentimentPill.setBackgroundResource(R.drawable.bg_badge_rose_pill)
                binding.tvSentimentPill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFE4E6"))
                binding.tvSentimentPill.setTextColor(Color.parseColor("#C2410C"))
            }
            1 -> {
                binding.tvSentimentPill.text = "😞 Rất thất vọng"
                binding.tvSentimentPill.setBackgroundResource(R.drawable.bg_badge_red_pill)
                binding.tvSentimentPill.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEE2E2"))
                binding.tvSentimentPill.setTextColor(Color.parseColor("#B91C1C"))
            }
        }
    }

    private fun setupImpressionChips() {
        val chips = listOf(
            binding.chipImpression1,
            binding.chipImpression2,
            binding.chipImpression3,
            binding.chipImpression4,
            binding.chipImpression5
        )

        // Default active: Chip 1 and Chip 2
        toggleChipSelection(0, chips[0])
        toggleChipSelection(1, chips[1])

        chips.forEachIndexed { index, chipView ->
            chipView.setOnClickListener {
                if (selectedImpressions.contains(index)) {
                    // Deselect
                    selectedImpressions.remove(index)
                    renderChip(chipView, false)
                } else {
                    // Select (Max 3 items)
                    if (selectedImpressions.size < 3) {
                        selectedImpressions.add(index)
                        renderChip(chipView, true)
                    } else {
                        Toast.makeText(this, "Bạn chỉ có thể chọn tối đa 3 tiêu chí ấn tượng nhất", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun toggleChipSelection(index: Int, chipView: TextView) {
        selectedImpressions.add(index)
        renderChip(chipView, true)
    }

    private fun renderChip(chipView: TextView, isSelected: Boolean) {
        if (isSelected) {
            chipView.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            chipView.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00B16A"))
            chipView.setTextColor(Color.WHITE)
        } else {
            chipView.setBackgroundResource(R.drawable.bg_bento_stat_pill)
            chipView.backgroundTintList = null
            chipView.setTextColor(Color.parseColor("#334155"))
        }
    }

    private fun setupCommentInput() {
        binding.etReviewComment.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                binding.tvCommentCounter.text = "$length/200"
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupSubmitButton() {
        binding.btnSubmitReview.setOnClickListener {
            val chips = listOf(
                binding.chipImpression1,
                binding.chipImpression2,
                binding.chipImpression3,
                binding.chipImpression4,
                binding.chipImpression5
            )
            val tags = selectedImpressions.sorted().mapNotNull { idx ->
                chips.getOrNull(idx)?.text?.toString()
            }
            val comment = binding.etReviewComment.text.toString().trim()
            val txId = intent.getStringExtra(EXTRA_TRANSACTION_ID)
            val listingId = intent.getStringExtra(EXTRA_LISTING_ID)
            val partnerId = intent.getStringExtra(EXTRA_PARTNER_ID)
            val title = binding.tvReviewProductTitle.text.toString()
            val priceText = binding.tvReviewProductPrice.text.toString()
            val partnerName = binding.tvReviewPartnerName.text.toString()

            binding.btnSubmitReview.isEnabled = false
            lifecycleScope.launch {
                EngagementRepository.submitTransactionReview(
                    context = this@TransactionReviewActivity,
                    transactionId = txId,
                    listingId = listingId,
                    listingTitle = title,
                    listingPriceText = priceText,
                    partnerId = partnerId,
                    partnerName = partnerName,
                    rating = currentRating,
                    tags = tags,
                    comment = comment
                )
                Toast.makeText(this@TransactionReviewActivity, "✓ Cảm ơn bạn! Đã lưu đánh giá giao dịch thành công.", Toast.LENGTH_SHORT).show()

                val intent = Intent(this@TransactionReviewActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("EXTRA_TARGET_TAB", R.id.nav_home)
                }
                startActivity(intent)
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
        const val EXTRA_LISTING_ID = "extra_listing_id"
        const val EXTRA_PARTNER_ID = "extra_partner_id"
        const val EXTRA_PRODUCT_TITLE = "extra_product_title"
        const val EXTRA_PRODUCT_PRICE = "extra_product_price"
        const val EXTRA_PARTNER_NAME = "extra_partner_name"
    }
}

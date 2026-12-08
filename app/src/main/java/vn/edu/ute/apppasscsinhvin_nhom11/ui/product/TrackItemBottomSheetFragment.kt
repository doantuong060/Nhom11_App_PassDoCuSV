package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import java.text.DecimalFormat

class TrackItemBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var btnCloseTrack: FrameLayout
    private lateinit var btnCancelTrack: TextView
    private lateinit var btnStartTracking: MaterialButton

    private lateinit var ivProductThumbnail: ImageView
    private lateinit var tvProductConditionBadge: TextView
    private lateinit var tvProductCategorySchool: TextView
    private lateinit var tvProductTitle: TextView
    private lateinit var tvProductCurrentPrice: TextView
    private lateinit var tvProductOriginalPrice: TextView

    private lateinit var switchPriceDrop: SwitchCompat
    private lateinit var switchPriceThreshold: SwitchCompat
    private lateinit var layoutTargetPrice: LinearLayout
    private lateinit var layoutPriceChips: LinearLayout
    private lateinit var tvTargetPrice: TextView
    private lateinit var tvSavingsBadge: TextView

    private lateinit var chipPrice320: TextView
    private lateinit var chipPrice300: TextView
    private lateinit var chipPrice280: TextView

    private lateinit var switchCheaperSimilar: SwitchCompat

    private lateinit var btnTrackDays7: TextView
    private lateinit var btnTrackDays14: TextView
    private lateinit var btnTrackDays30: TextView

    private lateinit var pbTrackQuota: ProgressBar
    private lateinit var tvTrackQuotaText: TextView
    private lateinit var tvTrackRemainingText: TextView

    private var listingId: String = "p1"
    private var productTitle: String = "Giáo trình Giải tích 1 & 2"
    private var currentPrice = 350000L
    private var originalPrice = 0L
    private var productCondition = "Tốt"
    private var productCategorySchool = "Đồ dùng sinh viên"
    private var imageResId = R.drawable.img_detail_rel_2

    private var priceTiers = listOf(320000L, 300000L, 280000L)
    private var selectedTargetPrice = 300000L
    private var selectedDuration = 14

    var onTrackingStarted: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_track_item, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        bindInitialData()
        setupListeners()
        loadTrackingFromDb()
    }

    private fun bindInitialData() {
        arguments?.let { args ->
            listingId = args.getString(ARG_LISTING_ID).orEmpty().ifBlank { "p1" }
            productTitle = args.getString(ARG_TITLE).orEmpty().ifBlank { "Sản phẩm UniTrade" }
            currentPrice = args.getLong(ARG_PRICE, 350000L)
            originalPrice = args.getLong(ARG_ORIGINAL_PRICE, 0L)
            productCondition = args.getString(ARG_CONDITION).orEmpty().ifBlank { "Tốt" }
            productCategorySchool = args.getString(ARG_CATEGORY_SCHOOL).orEmpty().ifBlank { "Đồ dùng sinh viên" }
            imageResId = args.getInt(ARG_IMAGE_RES, R.drawable.img_detail_rel_2)
        }

        val df = DecimalFormat("#,###")
        ivProductThumbnail.setImageResource(imageResId)
        tvProductConditionBadge.text = productCondition
        tvProductCategorySchool.text = productCategorySchool
        tvProductTitle.text = productTitle
        tvProductCurrentPrice.text = if (currentPrice == 0L) "0 đ" else "${df.format(currentPrice)} đ"
        if (originalPrice > currentPrice) {
            tvProductOriginalPrice.visibility = View.VISIBLE
            tvProductOriginalPrice.text = "${df.format(originalPrice)} đ"
            tvProductOriginalPrice.paintFlags = tvProductOriginalPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            tvProductOriginalPrice.visibility = View.GONE
        }

        val tier1 = (((currentPrice * 0.90) / 5000.0).toLong() * 5000L).coerceAtLeast(10000L)
        val tier2 = (((currentPrice * 0.85) / 5000.0).toLong() * 5000L).coerceAtLeast(5000L)
        val tier3 = (((currentPrice * 0.75) / 5000.0).toLong() * 5000L).coerceAtLeast(5000L)
        priceTiers = if (currentPrice <= 10000L) listOf(10000L, 5000L, 0L) else listOf(tier1, tier2, tier3)

        chipPrice320.text = "${df.format(priceTiers[0])} đ"
        chipPrice300.text = "${df.format(priceTiers[1])} đ"
        chipPrice280.text = "${df.format(priceTiers[2])} đ"
        updatePriceSelection(priceTiers[1], chipPrice300)
    }

    private fun loadTrackingFromDb() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = context ?: return@launch
            val count = ProductRepository.getActiveTrackingCount(ctx)
            val existing = ProductRepository.getActiveTrackingForListing(ctx, listingId)
            pbTrackQuota.progress = count.coerceIn(0, 10)
            tvTrackQuotaText.text = "📌 Bạn đang theo dõi $count/10 món"
            tvTrackRemainingText.text = "Còn ${(10 - count).coerceAtLeast(0)} lượt"

            if (existing != null) {
                switchPriceDrop.isChecked = existing.notifyPriceDrop
                switchPriceThreshold.isChecked = existing.notifyBelowPrice
                switchCheaperSimilar.isChecked = existing.notifyCheaperSimilar
                updateDurationSelection(existing.durationDays)
                val matchedIdx = priceTiers.indexOfFirst { it == existing.targetPrice }
                val chips = listOf(chipPrice320, chipPrice300, chipPrice280)
                if (matchedIdx in chips.indices) {
                    updatePriceSelection(existing.targetPrice, chips[matchedIdx])
                }
                btnStartTracking.text = "  Cập nhật theo dõi"
            }
        }
    }

    private fun initViews(v: View) {
        btnCloseTrack = v.findViewById(R.id.btnCloseTrack)
        btnCancelTrack = v.findViewById(R.id.btnCancelTrack)
        btnStartTracking = v.findViewById(R.id.btnStartTracking)

        ivProductThumbnail = v.findViewById(R.id.ivProductThumbnail)
        tvProductConditionBadge = v.findViewById(R.id.tvProductConditionBadge)
        tvProductCategorySchool = v.findViewById(R.id.tvProductCategorySchool)
        tvProductTitle = v.findViewById(R.id.tvProductTitle)
        tvProductCurrentPrice = v.findViewById(R.id.tvProductCurrentPrice)
        tvProductOriginalPrice = v.findViewById(R.id.tvProductOriginalPrice)

        switchPriceDrop = v.findViewById(R.id.switchPriceDrop)
        switchPriceThreshold = v.findViewById(R.id.switchPriceThreshold)
        layoutTargetPrice = v.findViewById(R.id.layoutTargetPrice)
        layoutPriceChips = v.findViewById(R.id.layoutPriceChips)
        tvTargetPrice = v.findViewById(R.id.tvTargetPrice)
        tvSavingsBadge = v.findViewById(R.id.tvSavingsBadge)

        chipPrice320 = v.findViewById(R.id.chipPrice320)
        chipPrice300 = v.findViewById(R.id.chipPrice300)
        chipPrice280 = v.findViewById(R.id.chipPrice280)

        switchCheaperSimilar = v.findViewById(R.id.switchCheaperSimilar)

        btnTrackDays7 = v.findViewById(R.id.btnTrackDays7)
        btnTrackDays14 = v.findViewById(R.id.btnTrackDays14)
        btnTrackDays30 = v.findViewById(R.id.btnTrackDays30)

        pbTrackQuota = v.findViewById(R.id.pbTrackQuota)
        tvTrackQuotaText = v.findViewById(R.id.tvTrackQuotaText)
        tvTrackRemainingText = v.findViewById(R.id.tvTrackRemainingText)
    }

    private fun setupListeners() {
        btnCloseTrack.setOnClickListener { dismiss() }
        btnCancelTrack.setOnClickListener { dismiss() }

        // Switch bật/tắt ngưỡng giá
        switchPriceThreshold.setOnCheckedChangeListener { _, isChecked ->
            val visibility = if (isChecked) View.VISIBLE else View.GONE
            layoutTargetPrice.visibility = visibility
            layoutPriceChips.visibility = visibility
        }

        // Chọn các mức giá gợi ý
        chipPrice320.setOnClickListener { updatePriceSelection(priceTiers[0], chipPrice320) }
        chipPrice300.setOnClickListener { updatePriceSelection(priceTiers[1], chipPrice300) }
        chipPrice280.setOnClickListener { updatePriceSelection(priceTiers[2], chipPrice280) }

        // Chọn số ngày
        btnTrackDays7.setOnClickListener { updateDurationSelection(7) }
        btnTrackDays14.setOnClickListener { updateDurationSelection(14) }
        btnTrackDays30.setOnClickListener { updateDurationSelection(30) }

        // Bắt đầu theo dõi
        btnStartTracking.setOnClickListener {
            btnStartTracking.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                val ctx = context ?: return@launch
                val totalTracked = ProductRepository.startPriceTracking(
                    context = ctx,
                    listingId = listingId,
                    notifyPriceDrop = switchPriceDrop.isChecked,
                    notifyBelowPrice = switchPriceThreshold.isChecked,
                    targetPrice = selectedTargetPrice,
                    notifyCheaperSimilar = switchCheaperSimilar.isChecked,
                    durationDays = selectedDuration
                )
                Toast.makeText(
                    ctx,
                    "🔔 Đã bật theo dõi ${tvProductTitle.text} ($totalTracked/10 món) trong $selectedDuration ngày!",
                    Toast.LENGTH_LONG
                ).show()
                onTrackingStarted?.invoke()
                dismiss()
            }
        }
    }

    private fun updatePriceSelection(targetPrice: Long, selectedChip: TextView) {
        selectedTargetPrice = targetPrice
        val df = DecimalFormat("#,###")
        tvTargetPrice.text = "${df.format(targetPrice)} đ"

        val savings = (currentPrice - targetPrice).coerceAtLeast(0)
        tvSavingsBadge.text = "Tiết kiệm ${df.format(savings)} đ"

        val chips = listOf(chipPrice320, chipPrice300, chipPrice280)
        for (chip in chips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_track_chip_selected)
                chip.setTextColor(Color.parseColor("#065F46"))
            } else {
                chip.setBackgroundResource(R.drawable.bg_track_chip_unselected)
                chip.setTextColor(Color.parseColor("#334155"))
            }
        }
    }

    private fun updateDurationSelection(days: Int) {
        selectedDuration = days
        val unselectedBg = R.drawable.bg_track_chip_unselected
        val selectedBg = R.drawable.bg_track_chip_selected
        val unselectedColor = Color.parseColor("#334155")
        val selectedColor = Color.parseColor("#065F46")

        btnTrackDays7.apply {
            setBackgroundResource(if (days == 7) selectedBg else unselectedBg)
            setTextColor(if (days == 7) selectedColor else unselectedColor)
            text = if (days == 7) "✓ 7 ngày" else "7 ngày"
        }

        btnTrackDays14.apply {
            setBackgroundResource(if (days == 14) selectedBg else unselectedBg)
            setTextColor(if (days == 14) selectedColor else unselectedColor)
            text = if (days == 14) "✓ 14 ngày" else "14 ngày"
        }

        btnTrackDays30.apply {
            setBackgroundResource(if (days == 30) selectedBg else unselectedBg)
            setTextColor(if (days == 30) selectedColor else unselectedColor)
            text = if (days == 30) "✓ 30 ngày" else "30 ngày"
        }
    }

    companion object {
        const val TAG = "TrackItemBottomSheetFragment"
        private const val ARG_LISTING_ID = "arg_listing_id"
        private const val ARG_TITLE = "arg_title"
        private const val ARG_PRICE = "arg_price"
        private const val ARG_ORIGINAL_PRICE = "arg_original_price"
        private const val ARG_CONDITION = "arg_condition"
        private const val ARG_CATEGORY_SCHOOL = "arg_category_school"
        private const val ARG_IMAGE_RES = "arg_image_res"

        fun newInstance(
            listingId: String = "p1",
            title: String = "Sản phẩm UniTrade",
            price: Long = 350000L,
            originalPrice: Long = 0L,
            condition: String = "Tốt",
            location: String = "Campus",
            imageResId: Int = R.drawable.img_detail_rel_2,
            categorySchool: String = location
        ): TrackItemBottomSheetFragment {
            return TrackItemBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_LISTING_ID, listingId)
                    putString(ARG_TITLE, title)
                    putLong(ARG_PRICE, price)
                    putLong(ARG_ORIGINAL_PRICE, originalPrice)
                    putString(ARG_CONDITION, condition)
                    putString(ARG_CATEGORY_SCHOOL, categorySchool)
                    putInt(ARG_IMAGE_RES, imageResId)
                }
            }
        }
    }
}

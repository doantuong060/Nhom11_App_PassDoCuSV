package vn.edu.ute.apppasscsinhvin_nhom11.ui.product

import android.graphics.Color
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
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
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

    private var currentPrice = 350000L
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
        setupListeners()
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
        chipPrice320.setOnClickListener { updatePriceSelection(320000L, chipPrice320) }
        chipPrice300.setOnClickListener { updatePriceSelection(300000L, chipPrice300) }
        chipPrice280.setOnClickListener { updatePriceSelection(280000L, chipPrice280) }

        // Chọn số ngày
        btnTrackDays7.setOnClickListener { updateDurationSelection(7) }
        btnTrackDays14.setOnClickListener { updateDurationSelection(14) }
        btnTrackDays30.setOnClickListener { updateDurationSelection(30) }

        // Bắt đầu theo dõi
        btnStartTracking.setOnClickListener {
            dismiss()
            Toast.makeText(
                requireContext(),
                "🔔 Đã bật theo dõi ${tvProductTitle.text}! UniTrade sẽ báo ngay khi có giảm giá hoặc món tương tự rẻ hơn.",
                Toast.LENGTH_LONG
            ).show()
            onTrackingStarted?.invoke()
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

        fun newInstance(): TrackItemBottomSheetFragment {
            return TrackItemBottomSheetFragment()
        }
    }
}

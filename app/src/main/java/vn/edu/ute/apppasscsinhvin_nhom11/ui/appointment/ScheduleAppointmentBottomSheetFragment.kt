package vn.edu.ute.apppasscsinhvin_nhom11.ui.appointment

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BottomSheetScheduleAppointmentBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.chat.DirectChatActivity

class ScheduleAppointmentBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetScheduleAppointmentBinding? = null
    private val binding get() = _binding!!

    private var selectedDate = "Hôm nay 30/10"
    private var selectedTime = "16:00"
    private var selectedLocation = "Sảnh KTX Khu A – gần bàn bảo vệ"

    var onAppointmentSent: ((date: String, time: String, location: String, note: String) -> Unit)? = null

    override fun getTheme(): Int = R.style.CustomBottomSheetDialogTheme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetScheduleAppointmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCloseButtons()
        setupDateSelection()
        setupTimeSelection()
        setupLocationSelection()
        setupNoteInput()
        setupSubmitButton()
    }

    private fun setupCloseButtons() {
        binding.btnCloseSchedule.setOnClickListener { dismiss() }
        binding.btnCancelSchedule.setOnClickListener { dismiss() }
    }

    private fun setupDateSelection() {
        val dateCards = listOf(
            Triple(binding.cardDate1, binding.tvDateLabel1, binding.tvDateVal1),
            Triple(binding.cardDate2, binding.tvDateLabel2, binding.tvDateVal2),
            Triple(binding.cardDate3, binding.tvDateLabel3, binding.tvDateVal3),
            Triple(binding.cardDate4, binding.tvDateLabel4, binding.tvDateVal4),
            Triple(binding.cardDate5, binding.tvDateLabel5, binding.tvDateVal5)
        )

        dateCards.forEachIndexed { index, (card, tvLabel, tvVal) ->
            card.setOnClickListener {
                selectedDate = "${tvLabel.text} ${tvVal.text}"
                dateCards.forEachIndexed { i, (c, lbl, v) ->
                    if (i == index) {
                        c.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00B16A"))
                        lbl.setTextColor(Color.WHITE)
                        v.setTextColor(Color.WHITE)
                    } else {
                        c.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F1F5F9"))
                        lbl.setTextColor(Color.parseColor("#64748B"))
                        v.setTextColor(Color.parseColor("#0F172A"))
                    }
                }
            }
        }
    }

    private fun setupTimeSelection() {
        val timeViews = listOf(
            binding.tvTime0830 to "08:30",
            binding.tvTime1000 to "10:00",
            binding.tvTime1130 to "11:30",
            binding.tvTime1230 to "12:30",
            binding.tvTime1600 to "16:00",
            binding.tvTime1630 to "16:30",
            binding.tvTime1730 to "17:30",
            binding.tvTime1800 to "18:00",
            binding.tvTime1830 to "18:30",
            binding.tvTime1930 to "19:30",
            binding.tvTime2000 to "20:00",
            binding.tvTime2030 to "20:30"
        )

        timeViews.forEach { (textView, timeStr) ->
            textView.setOnClickListener {
                selectedTime = timeStr
                timeViews.forEach { (tv, tStr) ->
                    if (tStr == selectedTime) {
                        tv.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
                        tv.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#00B16A"))
                        tv.setTextColor(Color.WHITE)
                    } else {
                        tv.setBackgroundResource(R.drawable.bg_profile_input)
                        tv.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F1F5F9"))
                        val isPriority = tv.text.contains("🟢")
                        tv.setTextColor(if (isPriority) Color.parseColor("#047857") else Color.parseColor("#334155"))
                    }
                }
            }
        }
    }

    private fun setupLocationSelection() {
        val locOptions = listOf(
            Triple(binding.cardLocKtx, binding.ivRadioLoc1, "Sảnh KTX Khu A – gần bàn bảo vệ"),
            Triple(binding.cardLocLibrary, binding.ivRadioLoc2, "Sảnh Thư viện trung tâm (Tầng 1)"),
            Triple(binding.cardLocGate, binding.ivRadioLoc3, "Cổng KTX Bách khoa (ĐH Đà Nẵng)")
        )

        locOptions.forEachIndexed { index, (card, radio, locName) ->
            card.setOnClickListener {
                selectedLocation = locName
                locOptions.forEachIndexed { i, (c, r, _) ->
                    if (i == index) {
                        c.setCardBackgroundColor(Color.parseColor("#EFF6FF"))
                        c.strokeColor = Color.parseColor("#2563EB")
                        c.strokeWidth = (1.5f * resources.displayMetrics.density).toInt()
                        r.setImageResource(R.drawable.ic_radio_checked_green)
                        r.setColorFilter(Color.parseColor("#005237"))
                    } else {
                        c.setCardBackgroundColor(Color.WHITE)
                        c.strokeColor = Color.parseColor("#E2E8F0")
                        c.strokeWidth = (1 * resources.displayMetrics.density).toInt()
                        r.setImageResource(R.drawable.ic_radio_unchecked_gray)
                        r.setColorFilter(Color.parseColor("#94A3B8"))
                    }
                }
            }
        }
    }

    private fun setupNoteInput() {
        binding.etScheduleNote.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val len = s?.length ?: 0
                binding.tvNoteCounter.text = "$len/100"
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupSubmitButton() {
        binding.btnSubmitSchedule.setOnClickListener {
            val note = binding.etScheduleNote.text.toString().trim()
            val argThreadId = arguments?.getString(ARG_THREAD_ID).orEmpty()
            val argListingId = arguments?.getString(ARG_LISTING_ID)
            val argListingTitle = arguments?.getString(ARG_LISTING_TITLE) ?: "Giáo trình Giải tích 1 & 2"
            val argReceiverId = arguments?.getString(ARG_RECEIVER_ID).orEmpty()
            val argReceiverName = arguments?.getString(ARG_RECEIVER_NAME) ?: "Trần Hoàng Nam"
            val parentAct = activity as? androidx.appcompat.app.AppCompatActivity
            val appCtx = requireContext().applicationContext

            if (parentAct != null) {
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.launchInActivity(parentAct) {
                    val threadDisplay = if (argThreadId.isNotBlank()) {
                        EngagementRepository.getThreadById(appCtx, argThreadId)
                    } else {
                        EngagementRepository.getOrCreateThread(
                            context = appCtx,
                            partnerId = argReceiverId.takeIf { it.isNotBlank() },
                            partnerName = argReceiverName,
                            listingId = argListingId,
                            listingTitle = argListingTitle
                        )
                    }
                    if (threadDisplay != null) {
                        EngagementRepository.scheduleAppointment(
                            context = appCtx,
                            threadId = threadDisplay.thread.id,
                            listingId = argListingId ?: threadDisplay.thread.listingId,
                            listingTitle = argListingTitle,
                            receiverId = threadDisplay.partner?.id ?: argReceiverId.ifBlank { "u_hoangnam" },
                            dateText = selectedDate,
                            timeText = selectedTime,
                            locationHub = selectedLocation,
                            note = note
                        )
                    }
                    onAppointmentSent?.invoke(selectedDate, selectedTime, selectedLocation, note)
                    if (parentAct !is DirectChatActivity && threadDisplay != null) {
                        val intent = Intent(parentAct, DirectChatActivity::class.java).apply {
                            putExtra(DirectChatActivity.EXTRA_THREAD_ID, threadDisplay.thread.id)
                            putExtra(DirectChatActivity.EXTRA_SELLER_ID, threadDisplay.partner?.id ?: argReceiverId)
                            putExtra(DirectChatActivity.EXTRA_SELLER_NAME, threadDisplay.partner?.fullName ?: argReceiverName)
                            putExtra(DirectChatActivity.EXTRA_PRODUCT_TITLE, argListingTitle)
                        }
                        parentAct.startActivity(intent)
                    }
                }
            } else {
                onAppointmentSent?.invoke(selectedDate, selectedTime, selectedLocation, note)
            }

            Toast.makeText(
                requireContext(),
                "✓ Đã gửi lời hẹn: $selectedTime ($selectedDate) tại $selectedLocation!",
                Toast.LENGTH_LONG
            ).show()
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ScheduleAppointmentBottomSheet"
        private const val ARG_THREAD_ID = "arg_thread_id"
        private const val ARG_LISTING_ID = "arg_listing_id"
        private const val ARG_LISTING_TITLE = "arg_listing_title"
        private const val ARG_RECEIVER_ID = "arg_receiver_id"
        private const val ARG_RECEIVER_NAME = "arg_receiver_name"

        fun newInstance(
            threadId: String? = null,
            listingId: String? = null,
            listingTitle: String? = null,
            receiverId: String? = null,
            receiverName: String? = null
        ): ScheduleAppointmentBottomSheetFragment {
            return ScheduleAppointmentBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    threadId?.let { putString(ARG_THREAD_ID, it) }
                    listingId?.let { putString(ARG_LISTING_ID, it) }
                    listingTitle?.let { putString(ARG_LISTING_TITLE, it) }
                    receiverId?.let { putString(ARG_RECEIVER_ID, it) }
                    receiverName?.let { putString(ARG_RECEIVER_NAME, it) }
                }
            }
        }
    }
}

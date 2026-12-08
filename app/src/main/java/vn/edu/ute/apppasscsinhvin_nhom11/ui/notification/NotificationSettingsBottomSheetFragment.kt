package vn.edu.ute.apppasscsinhvin_nhom11.ui.notification

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationSettingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository

class NotificationSettingsBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var btnCloseSettings: ImageView
    private lateinit var switchMatchingNotify: SwitchCompat
    private lateinit var switchDiscountNotify: SwitchCompat
    private lateinit var switchApprovalNotify: SwitchCompat
    private lateinit var switchQuietHours: SwitchCompat
    private lateinit var layoutQuietHoursTime: LinearLayout
    private lateinit var tvQuietHoursRange: TextView
    private lateinit var btnSaveConfig: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_notification_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnCloseSettings = view.findViewById(R.id.btnCloseSettings)
        switchMatchingNotify = view.findViewById(R.id.switchMatchingNotify)
        switchDiscountNotify = view.findViewById(R.id.switchDiscountNotify)
        switchApprovalNotify = view.findViewById(R.id.switchApprovalNotify)
        switchQuietHours = view.findViewById(R.id.switchQuietHours)
        layoutQuietHoursTime = view.findViewById(R.id.layoutQuietHoursTime)
        tvQuietHoursRange = view.findViewById(R.id.tvQuietHoursRange)
        btnSaveConfig = view.findViewById(R.id.btnSaveConfig)

        loadSettingsFromDb()
        setupListeners()
    }

    private fun loadSettingsFromDb() {
        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = context ?: return@launch
            val setting = EngagementRepository.getNotificationSettings(ctx)
            switchMatchingNotify.isChecked = setting.notifyDemandMatch
            switchDiscountNotify.isChecked = setting.notifyPriceDrop
            switchApprovalNotify.isChecked = setting.notifyListingApproval
            switchQuietHours.isChecked = setting.quietHoursEnabled
            tvQuietHoursRange.text = "${setting.quietStartTime} – ${setting.quietEndTime}"
            layoutQuietHoursTime.alpha = if (setting.quietHoursEnabled) 1.0f else 0.5f
            layoutQuietHoursTime.isEnabled = setting.quietHoursEnabled
        }
    }

    private fun setupListeners() {
        btnCloseSettings.setOnClickListener {
            dismiss()
        }

        switchMatchingNotify.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Bật" else "Tắt"
            Toast.makeText(requireContext(), "$status thông báo món phù hợp", Toast.LENGTH_SHORT).show()
        }

        switchDiscountNotify.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Bật" else "Tắt"
            Toast.makeText(requireContext(), "$status thông báo giảm giá", Toast.LENGTH_SHORT).show()
        }

        switchApprovalNotify.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Bật" else "Tắt"
            Toast.makeText(requireContext(), "$status thông báo duyệt bài", Toast.LENGTH_SHORT).show()
        }

        switchQuietHours.setOnCheckedChangeListener { _, isChecked ->
            layoutQuietHoursTime.alpha = if (isChecked) 1.0f else 0.5f
            layoutQuietHoursTime.isEnabled = isChecked
            val status = if (isChecked) "Bật" else "Tắt"
            Toast.makeText(requireContext(), "$status chế độ giờ yên lặng", Toast.LENGTH_SHORT).show()
        }

        layoutQuietHoursTime.setOnClickListener {
            val hourOptions = arrayOf("22:00 – 07:00 (Mặc định KTX)", "23:00 – 06:30", "00:00 – 08:00", "Tùy chỉnh...")
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Chọn khung giờ yên lặng")
                .setItems(hourOptions) { _, which ->
                    if (which == 3) {
                        TimePickerDialog(requireContext(), { _, h, m ->
                            val startStr = String.format("%02d:%02d", h, m)
                            tvQuietHoursRange.text = "$startStr – 07:00"
                            Toast.makeText(requireContext(), "Đã đặt giờ bắt đầu im lặng: $startStr", Toast.LENGTH_SHORT).show()
                        }, 22, 0, true).show()
                    } else {
                        val selected = hourOptions[which].substringBefore(" (")
                        tvQuietHoursRange.text = selected
                        Toast.makeText(requireContext(), "Đã chọn: $selected", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        btnSaveConfig.setOnClickListener {
            val range = tvQuietHoursRange.text.toString()
            val parts = range.split("–", "-").map { it.trim() }
            val startTime = parts.getOrNull(0)?.ifBlank { "22:00" } ?: "22:00"
            val endTime = parts.getOrNull(1)?.ifBlank { "07:00" } ?: "07:00"
            viewLifecycleOwner.lifecycleScope.launch {
                val ctx = context ?: return@launch
                EngagementRepository.saveNotificationSettings(
                    ctx,
                    NotificationSettingEntity(
                        userId = SessionManager.getCurrentUserId(ctx),
                        notifyDemandMatch = switchMatchingNotify.isChecked,
                        notifyPriceDrop = switchDiscountNotify.isChecked,
                        notifyListingApproval = switchApprovalNotify.isChecked,
                        quietHoursEnabled = switchQuietHours.isChecked,
                        quietStartTime = startTime,
                        quietEndTime = endTime
                    )
                )
                Toast.makeText(ctx, "✓ Đã lưu cài đặt thông báo vào SQLite!", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }
    }

    companion object {
        const val TAG = "NotificationSettingsBottomSheetFragment"
        fun newInstance() = NotificationSettingsBottomSheetFragment()
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.common

import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository

/**
 * Shared student-to-admin violation reporting dialog helper so both single listings
 * and combos submit real ReportEntity records into Room database cleanly.
 */
object ListingReportHelper {

    fun showReportDialog(
        activity: AppCompatActivity,
        listingId: String,
        listingTitle: String,
        ownerId: String
    ) {
        if (listingId.isBlank()) {
            Toast.makeText(activity, "Không xác định được mã tin đăng để báo cáo", Toast.LENGTH_SHORT).show()
            return
        }
        val reasons = arrayOf(
            "Tin spam / đăng lặp nhiều lần",
            "Nghi ngờ hàng giả / kém chất lượng",
            "Giá ảo / mô tả sai sự thật",
            "Mặt hàng bị cấm trong Campus",
            "Khác (nhập chi tiết)"
        )
        var selectedIdx = 0
        val noteInput = EditText(activity).apply {
            hint = "Mô tả thêm để Ban Quản trị kiểm tra nhanh hơn..."
            setPadding(40, 24, 40, 24)
        }
        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 8, 24, 0)
            addView(noteInput)
        }

        AlertDialog.Builder(activity)
            .setTitle("Báo cáo tin đăng vi phạm")
            .setSingleChoiceItems(reasons, 0) { _, which -> selectedIdx = which }
            .setView(container)
            .setPositiveButton("Gửi báo cáo") { _, _ ->
                val reason = reasons[selectedIdx]
                val note = noteInput.text.toString().trim()
                activity.lifecycleScope.launch {
                    EngagementRepository.reportListing(
                        context = activity,
                        listingId = listingId,
                        listingTitle = listingTitle,
                        ownerId = ownerId,
                        reason = reason,
                        note = note
                    )
                    Toast.makeText(
                        activity,
                        "✓ Đã gửi báo cáo vi phạm tới Ban Quản trị Admin!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}

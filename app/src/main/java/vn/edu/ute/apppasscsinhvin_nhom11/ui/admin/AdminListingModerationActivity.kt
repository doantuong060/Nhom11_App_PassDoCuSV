package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminListingModerationBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemReportedListingBinding

class AdminListingModerationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminListingModerationBinding

    data class ReportedItem(
        val title: String,
        val price: String,
        val seller: String,
        val reason: String,
        val reports: String
    )

    private val sampleReports = mutableListOf(
        ReportedItem("Bán đề thi cuối kỳ môn Giải tích kèm lời giải", "80.000đ", "Hoàng Nam (K21) • Cổng KTX", "⚠️ Báo cáo: Vi phạm quy chế thi cử / học vụ trường", "3 lượt tố cáo"),
        ReportedItem("Thuốc lá điện tử / Pod mini thơm phòng", "150.000đ", "Tuấn Anh (K22) • Ký túc xá", "⚠️ Báo cáo: Hàng cấm trong khuôn viên trường", "5 lượt tố cáo"),
        ReportedItem("Pass lại tài khoản Netflix dùng chung giá rẻ", "30.000đ", "Minh Trang (K20) • Thư viện", "⚠️ Báo cáo: Spam dịch vụ trực tuyến không hợp lệ", "2 lượt tố cáo")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminListingModerationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupReportedList()
        setupClickEvents()
    }

    private fun setupReportedList() {
        binding.containerReportedListings.removeAllViews()

        for (item in sampleReports) {
            val itemBinding = ItemReportedListingBinding.inflate(LayoutInflater.from(this), binding.containerReportedListings, false)
            itemBinding.tvReportedTitle.text = item.title
            itemBinding.tvReportedPrice.text = item.price
            itemBinding.tvReportedSeller.text = "Người đăng: ${item.seller}"
            itemBinding.tvViolationReason.text = item.reason
            itemBinding.tvReportCount.text = item.reports

            itemBinding.btnIgnoreReport.setOnClickListener {
                sampleReports.remove(item)
                setupReportedList()
                binding.chipTabReported.text = "Bị tố cáo vi phạm (${sampleReports.size})"
                Toast.makeText(this, "Đã bỏ qua báo cáo cho bài: ${item.title}", Toast.LENGTH_SHORT).show()
            }

            itemBinding.btnRemoveListing.setOnClickListener {
                sampleReports.remove(item)
                setupReportedList()
                binding.chipTabReported.text = "Bị tố cáo vi phạm (${sampleReports.size})"
                Toast.makeText(this, "🚫 Đã gỡ bỏ bài đăng và gửi cảnh cáo đến người bán!", Toast.LENGTH_LONG).show()
            }

            binding.containerReportedListings.addView(itemBinding.root)
        }
    }

    private fun setupClickEvents() {
        binding.btnBackModeration.setOnClickListener {
            finish()
        }
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminStudentApprovalBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemStudentCardRequestBinding

class AdminStudentApprovalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminStudentApprovalBinding

    data class StudentRequestItem(
        val name: String,
        val mssv: String,
        val faculty: String,
        val email: String,
        val timeAgo: String
    )

    private val sampleRequests = mutableListOf(
        StudentRequestItem("Nguyễn Văn Tuấn", "102210145", "Khoa CNTT", "102210145@sv1.dut.udn.vn", "10 phút trước"),
        StudentRequestItem("Trần Mai Phương", "107220089", "Khoa Quản lý Dự án", "107220089@sv1.dut.udn.vn", "25 phút trước"),
        StudentRequestItem("Lê Hoàng Phúc", "105200312", "Khoa Điện - Điện tử", "105200312@sv1.dut.udn.vn", "1 giờ trước")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminStudentApprovalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupRequestsList()
        setupClickEvents()
    }

    private fun setupRequestsList() {
        binding.containerStudentApprovalRequests.removeAllViews()

        for (item in sampleRequests) {
            val itemBinding = ItemStudentCardRequestBinding.inflate(LayoutInflater.from(this), binding.containerStudentApprovalRequests, false)
            itemBinding.tvStudentFullName.text = item.name
            itemBinding.tvStudentMssvEmail.text = "MSSV: ${item.mssv} • ${item.faculty}\n${item.email}"
            itemBinding.tvSubmitTime.text = item.timeAgo

            itemBinding.ivStudentIdPreview.setOnClickListener {
                Toast.makeText(this, "Xem ảnh chụp thẻ sinh viên của: ${item.name}", Toast.LENGTH_SHORT).show()
            }

            itemBinding.btnApproveStudent.setOnClickListener {
                sampleRequests.remove(item)
                setupRequestsList()
                binding.tvPendingCountHeader.text = "${sampleRequests.size} chờ duyệt"
                Toast.makeText(this, "✅ Đã duyệt thẻ sinh viên: ${item.name} (${item.mssv})", Toast.LENGTH_SHORT).show()
            }

            itemBinding.btnRejectStudent.setOnClickListener {
                sampleRequests.remove(item)
                setupRequestsList()
                binding.tvPendingCountHeader.text = "${sampleRequests.size} chờ duyệt"
                Toast.makeText(this, "❌ Đã từ chối thẻ sinh viên: ${item.name}", Toast.LENGTH_SHORT).show()
            }

            binding.containerStudentApprovalRequests.addView(itemBinding.root)
        }
    }

    private fun setupClickEvents() {
        binding.btnBackAdminApproval.setOnClickListener {
            finish()
        }
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R

class AdminComboAndDemandsModerationActivity : AppCompatActivity() {

    private lateinit var btnAdminNotif: FrameLayout

    private lateinit var tabAdminPost: LinearLayout
    private lateinit var tabAdminCombo: LinearLayout
    private lateinit var tabAdminDemand: LinearLayout
    private lateinit var tvAdminComboCountBadge: TextView

    private lateinit var chipAdminPending: LinearLayout
    private lateinit var chipAdminAiFlagged: LinearLayout
    private lateinit var chipAdminProcessed: LinearLayout

    private lateinit var tvAdminPendingCount: TextView

    private lateinit var cardComboReview1: LinearLayout
    private lateinit var tvOldPriceCombo1: TextView
    private lateinit var btnInspectEachItem: TextView
    private lateinit var btnEditCombo1: MaterialButton
    private lateinit var btnApproveCombo1: MaterialButton
    private lateinit var btnDeleteCombo1: FrameLayout

    private lateinit var cardComboReview2: LinearLayout
    private lateinit var btnEditCombo2: MaterialButton
    private lateinit var btnApproveCombo2: MaterialButton
    private lateinit var btnDeleteCombo2: FrameLayout

    private lateinit var cardDemandViolation: LinearLayout
    private lateinit var btnKeepDemand: MaterialButton
    private lateinit var btnHideDemand: MaterialButton
    private lateinit var btnWarnDemand: MaterialButton

    private lateinit var btnRefreshAdminList: MaterialButton

    // Bottom Nav
    private lateinit var adminNavDashboard: LinearLayout
    private lateinit var adminNavModeration: LinearLayout
    private lateinit var adminNavStudent: LinearLayout
    private lateinit var adminNavReport: LinearLayout
    private lateinit var adminNavSystem: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_combo_and_demands_moderation)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnAdminNotif = findViewById(R.id.btnAdminNotif)

        tabAdminPost = findViewById(R.id.tabAdminPost)
        tabAdminCombo = findViewById(R.id.tabAdminCombo)
        tabAdminDemand = findViewById(R.id.tabAdminDemand)
        tvAdminComboCountBadge = findViewById(R.id.tvAdminComboCountBadge)

        chipAdminPending = findViewById(R.id.chipAdminPending)
        chipAdminAiFlagged = findViewById(R.id.chipAdminAiFlagged)
        chipAdminProcessed = findViewById(R.id.chipAdminProcessed)

        tvAdminPendingCount = findViewById(R.id.tvAdminPendingCount)

        cardComboReview1 = findViewById(R.id.cardComboReview1)
        tvOldPriceCombo1 = findViewById(R.id.tvOldPriceCombo1)
        tvOldPriceCombo1.paintFlags = tvOldPriceCombo1.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        btnInspectEachItem = findViewById(R.id.btnInspectEachItem)
        btnEditCombo1 = findViewById(R.id.btnEditCombo1)
        btnApproveCombo1 = findViewById(R.id.btnApproveCombo1)
        btnDeleteCombo1 = findViewById(R.id.btnDeleteCombo1)

        cardComboReview2 = findViewById(R.id.cardComboReview2)
        btnEditCombo2 = findViewById(R.id.btnEditCombo2)
        btnApproveCombo2 = findViewById(R.id.btnApproveCombo2)
        btnDeleteCombo2 = findViewById(R.id.btnDeleteCombo2)

        cardDemandViolation = findViewById(R.id.cardDemandViolation)
        btnKeepDemand = findViewById(R.id.btnKeepDemand)
        btnHideDemand = findViewById(R.id.btnHideDemand)
        btnWarnDemand = findViewById(R.id.btnWarnDemand)

        btnRefreshAdminList = findViewById(R.id.btnRefreshAdminList)

        adminNavDashboard = findViewById(R.id.adminNavDashboard)
        adminNavModeration = findViewById(R.id.adminNavModeration)
        adminNavStudent = findViewById(R.id.adminNavStudent)
        adminNavReport = findViewById(R.id.adminNavReport)
        adminNavSystem = findViewById(R.id.adminNavSystem)
    }

    private fun setupListeners() {
        findViewById<View>(R.id.btnBackAdmin)?.setOnClickListener {
            finish()
        }

        btnAdminNotif.setOnClickListener {
            Toast.makeText(this, "Thông báo ca trực QTV: 5 bài đăng và 12 combo mới cần duyệt.", Toast.LENGTH_SHORT).show()
        }

        // Segmented Tabs
        tabAdminPost.setOnClickListener {
            val intent = Intent(this, AdminListingModerationActivity::class.java)
            startActivity(intent)
            finish()
        }

        tabAdminDemand.setOnClickListener {
            Toast.makeText(this, "Đang cuộn tới danh sách Nhu cầu cần xử lý...", Toast.LENGTH_SHORT).show()
            cardDemandViolation.parent?.requestChildFocus(cardDemandViolation, cardDemandViolation)
        }

        // Filter chips
        chipAdminPending.setOnClickListener {
            selectAdminChip(chipAdminPending)
            cardComboReview1.visibility = View.VISIBLE
            cardComboReview2.visibility = View.VISIBLE
            cardDemandViolation.visibility = View.VISIBLE
            tvAdminPendingCount.text = "12 combo đang chờ duyệt"
        }

        chipAdminAiFlagged.setOnClickListener {
            selectAdminChip(chipAdminAiFlagged)
            cardComboReview1.visibility = View.VISIBLE
            cardComboReview2.visibility = View.GONE
            cardDemandViolation.visibility = View.VISIBLE
            tvAdminPendingCount.text = "5 mục nghi ngờ AI gắn cờ"
        }

        chipAdminProcessed.setOnClickListener {
            selectAdminChip(chipAdminProcessed)
            cardComboReview1.visibility = View.GONE
            cardComboReview2.visibility = View.GONE
            cardDemandViolation.visibility = View.GONE
            tvAdminPendingCount.text = "Đã xử lý 8 mục trong ca trực"
            Toast.makeText(this, "Hiển thị lịch sử các combo & nhu cầu đã xử lý hôm nay", Toast.LENGTH_SHORT).show()
        }

        // Combo 1 actions
        btnInspectEachItem.setOnClickListener {
            val items = arrayOf(
                "Món 1: Giáo trình Giải tích 1 & 2 (Khá) - Hợp lệ",
                "Món 2: Đèn LED chống cận (Tốt) - Hợp lệ",
                "Món 3: Bàn gấp chân gỗ KTX (Tốt) - Hợp lệ",
                "Món 4: Dao gọt hoa quả inox (20cm) - ⚠ VI PHẠM NỘI QUY KTX"
            )
            AlertDialog.Builder(this)
                .setTitle("Kiểm tra 4 món trong Combo")
                .setItems(items, null)
                .setPositiveButton("Đóng", null)
                .show()
        }

        btnEditCombo1.setOnClickListener {
            showReasonDialog("Yêu cầu sửa combo: Trần Quốc Huy", "Món số 4 (dao gọt hoa quả cán kim loại dài 20cm) vi phạm quy định an toàn vật sắc nhọn KTX. Vui lòng gỡ món này để được duyệt.") { reason ->
                cardComboReview1.visibility = View.GONE
                Toast.makeText(this, "Đã gửi yêu cầu chỉnh sửa kèm lý do cho Trần Quốc Huy!", Toast.LENGTH_LONG).show()
            }
        }

        btnApproveCombo1.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cảnh báo AI")
                .setMessage("Món số 4 có cờ cảnh báo vật sắc nhọn. Bạn có chắc chắn muốn bỏ qua cảnh báo và phê duyệt?")
                .setPositiveButton("Vẫn phê duyệt") { _, _ ->
                    cardComboReview1.visibility = View.GONE
                    Toast.makeText(this, "✓ Đã phê duyệt combo thành công!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        btnDeleteCombo1.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Từ chối & Gỡ combo")
                .setMessage("Bạn có chắc muốn từ chối bài đăng combo này do vi phạm nghiêm trọng quy chế KTX?")
                .setPositiveButton("Gỡ bài") { _, _ ->
                    cardComboReview1.visibility = View.GONE
                    Toast.makeText(this, "Đã từ chối và gỡ bỏ combo vi phạm!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Combo 2 actions
        btnEditCombo2.setOnClickListener {
            showReasonDialog("Yêu cầu sửa combo: Lê Minh Anh", "Cần bổ sung thêm ảnh mặt sau của sách lập trình C.") {
                cardComboReview2.visibility = View.GONE
                Toast.makeText(this, "Đã gửi yêu cầu sửa cho Lê Minh Anh!", Toast.LENGTH_SHORT).show()
            }
        }

        btnApproveCombo2.setOnClickListener {
            cardComboReview2.visibility = View.GONE
            Toast.makeText(this, "✓ Đã duyệt Combo 3 món tân sinh viên CNTT!", Toast.LENGTH_SHORT).show()
        }

        btnDeleteCombo2.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Xác nhận gỡ")
                .setMessage("Gỡ bỏ combo của Lê Minh Anh?")
                .setPositiveButton("Gỡ", { _, _ ->
                    cardComboReview2.visibility = View.GONE
                    Toast.makeText(this, "Đã gỡ bài đăng combo!", Toast.LENGTH_SHORT).show()
                })
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Section Nhu cầu
        btnKeepDemand.setOnClickListener {
            cardDemandViolation.visibility = View.GONE
            Toast.makeText(this, "Đã giữ lại nhu cầu và bỏ cờ cảnh báo.", Toast.LENGTH_SHORT).show()
        }

        btnHideDemand.setOnClickListener {
            cardDemandViolation.visibility = View.GONE
            Toast.makeText(this, "Đã ẩn nhu cầu tìm mua khỏi bản tin công khai.", Toast.LENGTH_SHORT).show()
        }

        btnWarnDemand.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Gửi cảnh cáo sinh viên")
                .setMessage("Gửi cảnh cáo vi phạm quy chế thi cử đến sinh viên Phạm Hoàng Đạt (ĐH Kinh tế Quốc dân) và đình chỉ đăng tin 7 ngày?")
                .setPositiveButton("Xác nhận cảnh cáo") { _, _ ->
                    cardDemandViolation.visibility = View.GONE
                    Toast.makeText(this, "Đã gửi cảnh cáo vi phạm quy chế thi cử tới Phạm Hoàng Đạt!", Toast.LENGTH_LONG).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Refresh List
        btnRefreshAdminList.setOnClickListener {
            cardComboReview1.visibility = View.VISIBLE
            cardComboReview2.visibility = View.VISIBLE
            cardDemandViolation.visibility = View.VISIBLE
            tvAdminPendingCount.text = "12 combo đang chờ duyệt"
            Toast.makeText(this, "✓ Đã làm mới danh sách hàng chờ kiểm duyệt!", Toast.LENGTH_SHORT).show()
        }

        // Admin Bottom Navigation
        adminNavDashboard.setOnClickListener {
            Toast.makeText(this, "Mở Bảng điều khiển Tổng quan QTV", Toast.LENGTH_SHORT).show()
        }

        adminNavModeration.setOnClickListener {
            Toast.makeText(this, "Đang ở màn hình Kiểm duyệt combo & nhu cầu", Toast.LENGTH_SHORT).show()
        }

        adminNavStudent.setOnClickListener {
            val intent = Intent(this, AdminStudentApprovalActivity::class.java)
            startActivity(intent)
        }

        adminNavReport.setOnClickListener {
            Toast.makeText(this, "Mở Báo cáo vi phạm & Khiếu nại", Toast.LENGTH_SHORT).show()
        }

        adminNavSystem.setOnClickListener {
            Toast.makeText(this, "Mở Cấu hình Hệ thống & Quy tắc AI", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showReasonDialog(title: String, defaultReason: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(defaultReason)
            setSelection(defaultReason.length)
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage("Nhập nội dung nhắc nhở sinh viên:")
            .setView(input)
            .setPositiveButton("Gửi yêu cầu") { _, _ ->
                onConfirm(input.text.toString())
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun selectAdminChip(selected: LinearLayout) {
        val chips = listOf(chipAdminPending, chipAdminAiFlagged, chipAdminProcessed)
        chips.forEach { chip ->
            if (chip == selected) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected_combo)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView) {
                        v.setTextColor(getColor(R.color.white))
                    }
                }
            } else {
                chip.setBackgroundResource(R.drawable.bg_segmented_selected)
                for (i in 0 until chip.childCount) {
                    val v = chip.getChildAt(i)
                    if (v is TextView) {
                        v.setTextColor(0xFF334155.toInt())
                    }
                }
            }
        }
    }
}

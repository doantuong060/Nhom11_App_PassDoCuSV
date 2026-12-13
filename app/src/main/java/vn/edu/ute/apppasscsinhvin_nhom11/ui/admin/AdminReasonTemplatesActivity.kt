package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminReasonTemplateEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminReasonTemplatesBinding

/**
 * Manages reusable Admin moderation & rejection reason templates stored in Room DB
 * so feedback sent to students stays consistent across moderators.
 */
class AdminReasonTemplatesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminReasonTemplatesBinding
    private var currentCat = "ALL"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminReasonTemplatesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminReasonTemplates) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
            insets
        }

        binding.btnBackReasonTemplates.setOnClickListener { finish() }
        binding.btnAddReasonTemplate.setOnClickListener { showTemplateEditorDialog(null) }

        binding.chipGroupTemplateCats.setOnCheckedStateChangeListener { _, checkedIds ->
            val next = when (checkedIds.firstOrNull()) {
                R.id.chipTplRevision -> "LISTING_REVISION"
                R.id.chipTplRemove -> "LISTING_REMOVE"
                R.id.chipTplStudentReject -> "STUDENT_REJECT"
                else -> "ALL"
            }
            if (next != currentCat) {
                currentCat = next
                loadTemplates()
            }
        }

        loadTemplates()
    }

    override fun onResume() {
        super.onResume()
        loadTemplates()
    }

    private fun loadTemplates() {
        lifecycleScope.launch {
            val templates = EngagementRepository.getReasonTemplates(this@AdminReasonTemplatesActivity, currentCat)
            renderTemplates(templates)
        }
    }

    private fun renderTemplates(templates: List<AdminReasonTemplateEntity>) {
        val container = binding.containerReasonTemplatesList
        container.removeAllViews()

        if (templates.isEmpty()) {
            container.addView(TextView(this).apply {
                text = "Chưa có mẫu lý do nào trong nhóm này. Bấm \"+ Thêm mẫu\" để tạo mới."
                gravity = Gravity.CENTER
                setTextColor(getColor(R.color.text_secondary))
                setBackgroundResource(R.drawable.bg_empty_state_box)
                setPadding(dp(16), dp(28), dp(16), dp(28))
            })
            return
        }

        templates.forEach { tpl ->
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
                setCardBackgroundColor(getColor(R.color.surface))
                radius = dp(14).toFloat()
                strokeWidth = dp(1)
                strokeColor = getColor(R.color.outline)
                cardElevation = 0f
            }

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(14))
            }

            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val (catLabel, textCol, bgRes) = when (tpl.category) {
                "LISTING_REVISION" -> Triple("YÊU CẦU SỬA TIN", getColor(R.color.warning), R.drawable.bg_badge_amber_soft)
                "LISTING_REMOVE" -> Triple("GỠ TIN VI PHẠM", getColor(R.color.error), R.drawable.bg_badge_red_warning_box)
                else -> Triple("TỪ CHỐI THẺ SV", getColor(R.color.info), R.drawable.bg_badge_blue_soft)
            }
            top.addView(TextView(this).apply {
                text = catLabel
                setTextColor(textCol)
                textSize = 10.5f
                setTypeface(null, Typeface.BOLD)
                setBackgroundResource(bgRes)
                setPadding(dp(8), dp(4), dp(8), dp(4))
            })
            top.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                gravity = Gravity.END
                text = "Đã dùng ${tpl.usageCount} lượt"
                setTextColor(getColor(R.color.text_tertiary))
                textSize = 11f
            })
            root.addView(top)

            root.addView(TextView(this).apply {
                text = tpl.title
                setTextColor(getColor(R.color.text_primary))
                textSize = 14.5f
                setTypeface(null, Typeface.BOLD)
                setPadding(0, dp(8), 0, dp(4))
            })

            root.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
                text = tpl.body
                setTextColor(getColor(R.color.text_secondary))
                textSize = 12.5f
                setBackgroundResource(R.drawable.bg_bento_item)
                setPadding(dp(10), dp(8), dp(10), dp(8))
            })

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            row.addView(buildBtn("Sao chép", outlined = true, weight = 1f) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("template", tpl.body))
                Toast.makeText(this, "Đã sao chép nội dung mẫu", Toast.LENGTH_SHORT).show()
            })
            row.addView(buildBtn("Sửa", outlined = true, weight = 0.9f, marginStartDp = 8) {
                showTemplateEditorDialog(tpl)
            })
            row.addView(buildBtn("Xóa", outlined = true, textColor = getColor(R.color.error), weight = 0.8f, marginStartDp = 8) {
                AlertDialog.Builder(this)
                    .setTitle("Xóa mẫu lý do?")
                    .setMessage("Xóa mẫu \"${tpl.title}\" khỏi danh sách chuẩn?")
                    .setPositiveButton("Xóa") { _, _ ->
                        lifecycleScope.launch {
                            EngagementRepository.deleteReasonTemplate(this@AdminReasonTemplatesActivity, tpl.id)
                            loadTemplates()
                        }
                    }
                    .setNegativeButton("Hủy", null)
                    .show()
            })
            root.addView(row)
            card.addView(root)
            container.addView(card)
        }
    }

    private fun buildBtn(
        label: String,
        outlined: Boolean,
        textColor: Int = getColor(R.color.text_primary),
        weight: Float = 1f,
        marginStartDp: Int = 0,
        onClick: () -> Unit
    ): MaterialButton {
        val styleAttr = if (outlined) {
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        } else {
            com.google.android.material.R.attr.materialButtonStyle
        }
        return MaterialButton(this, null, styleAttr).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(38), weight).apply {
                if (marginStartDp > 0) marginStart = dp(marginStartDp)
            }
            text = label
            isAllCaps = false
            textSize = 12f
            cornerRadius = dp(10)
            insetTop = 0
            insetBottom = 0
            setTextColor(if (outlined) textColor else Color.WHITE)
            if (outlined) {
                strokeColor = ColorStateList.valueOf(getColor(R.color.outline))
                strokeWidth = dp(1)
                backgroundTintList = ColorStateList.valueOf(getColor(R.color.surface))
            } else {
                backgroundTintList = ColorStateList.valueOf(getColor(R.color.primary))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun showTemplateEditorDialog(existing: AdminReasonTemplateEntity?) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(10), dp(18), dp(4))
        }
        val categories = listOf(
            "LISTING_REVISION" to "Yêu cầu sửa tin",
            "LISTING_REMOVE" to "Gỡ tin vi phạm",
            "STUDENT_REJECT" to "Từ chối thẻ SV"
        )
        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@AdminReasonTemplatesActivity,
                android.R.layout.simple_spinner_dropdown_item,
                categories.map { it.second }
            )
            val preIdx = categories.indexOfFirst { it.first == existing?.category }.coerceAtLeast(0)
            setSelection(preIdx)
        }
        val etTitle = EditText(this).apply {
            hint = "Tiêu đề ngắn (VD: Thiếu ảnh thật sản phẩm)"
            setText(existing?.title.orEmpty())
        }
        val etBody = EditText(this).apply {
            hint = "Nội dung chi tiết gửi cho sinh viên..."
            minLines = 2
            setText(existing?.body.orEmpty())
        }
        box.addView(spinner)
        box.addView(etTitle)
        box.addView(etBody)

        AlertDialog.Builder(this)
            .setTitle(if (existing == null) "Thêm mẫu lý do kiểm duyệt" else "Cập nhật mẫu lý do")
            .setView(box)
            .setPositiveButton("Lưu mẫu") { _, _ ->
                val title = etTitle.text?.toString()?.trim().orEmpty()
                val body = etBody.text?.toString()?.trim().orEmpty()
                if (title.isBlank() || body.isBlank()) {
                    Toast.makeText(this, "Vui lòng nhập đủ tiêu đề và nội dung", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val selectedCat = categories[spinner.selectedItemPosition].first
                val entity = AdminReasonTemplateEntity(
                    id = existing?.id ?: "tpl_${System.currentTimeMillis()}",
                    category = selectedCat,
                    title = title,
                    body = body,
                    severity = existing?.severity ?: "MEDIUM",
                    usageCount = existing?.usageCount ?: 0
                )
                lifecycleScope.launch {
                    EngagementRepository.upsertReasonTemplate(this@AdminReasonTemplatesActivity, entity)
                    Toast.makeText(this@AdminReasonTemplatesActivity, "✓ Đã lưu mẫu lý do", Toast.LENGTH_SHORT).show()
                    loadTemplates()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}

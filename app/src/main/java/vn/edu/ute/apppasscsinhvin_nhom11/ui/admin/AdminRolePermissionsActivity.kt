package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminModeratorEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminRolePermissionsBinding

/**
 * Interactive Admin Role & Permissions matrix persisted in Room DB (admin_moderators):
 * toggles approval, student ID verification, violation removal, and AI policy rights per CTV.
 */
class AdminRolePermissionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminRolePermissionsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminRolePermissionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminRolePermissions) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
            insets
        }

        binding.btnBackRolePerms.setOnClickListener { finish() }
        binding.btnAddModeratorRole.setOnClickListener { showAddModeratorDialog() }
        loadModerators()
    }

    override fun onResume() {
        super.onResume()
        loadModerators()
    }

    private fun loadModerators() {
        lifecycleScope.launch {
            val list = EngagementRepository.getModerators(this@AdminRolePermissionsActivity)
            val activeCount = list.count { it.isActive }
            binding.tvModeratorSummaryInfo.text =
                "Tổng ${list.size} tài khoản quản trị & CTV Campus ($activeCount đang hoạt động)"
            renderModerators(list)
        }
    }

    private fun renderModerators(list: List<AdminModeratorEntity>) {
        val container = binding.containerModeratorsList
        container.removeAllViews()

        list.forEach { mod ->
            val isSuper = mod.roleTitle == "SUPER_ADMIN"
            val card = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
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

            val infoCol = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                orientation = LinearLayout.VERTICAL
            }
            infoCol.addView(TextView(this).apply {
                text = mod.fullName
                setTextColor(getColor(R.color.text_primary))
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
            })
            infoCol.addView(TextView(this).apply {
                text = "${mod.email} • ${mod.campusName}"
                setTextColor(getColor(R.color.text_secondary))
                textSize = 11.5f
            })
            top.addView(infoCol)

            top.addView(TextView(this).apply {
                text = when (mod.roleTitle) {
                    "SUPER_ADMIN" -> "SUPER ADMIN"
                    "MOD_LISTING" -> "CTV BÀI ĐĂNG"
                    "MOD_STUDENT" -> "CTV THẺ SV"
                    else -> "CTV HỖ TRỢ"
                }
                setTextColor(if (isSuper) getColor(R.color.primary) else getColor(R.color.info))
                textSize = 10.5f
                setTypeface(null, Typeface.BOLD)
                setBackgroundResource(if (isSuper) R.drawable.bg_ai_safe_box else R.drawable.bg_badge_blue_soft)
                setPadding(dp(8), dp(4), dp(8), dp(4))
            })
            root.addView(top)

            // Active status + 4 permission switches
            val permsBox = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(10), 0, 0)
            }

            permsBox.addView(buildPermSwitch("Trạng thái kích hoạt tài khoản", mod.isActive, enabled = !isSuper) { checked ->
                saveUpdated(mod.copy(isActive = checked))
            })
            permsBox.addView(buildPermSwitch("Duyệt tin đăng, Combo & Nhu cầu", mod.canApproveListings, enabled = !isSuper) { checked ->
                saveUpdated(mod.copy(canApproveListings = checked))
            })
            permsBox.addView(buildPermSwitch("Duyệt thẻ Sinh viên & Cảnh cáo", mod.canVerifyStudents, enabled = !isSuper) { checked ->
                saveUpdated(mod.copy(canVerifyStudents = checked))
            })
            permsBox.addView(buildPermSwitch("Gỡ vi phạm & Chốt tố cáo", mod.canRemoveReports, enabled = !isSuper) { checked ->
                saveUpdated(mod.copy(canRemoveReports = checked))
            })
            permsBox.addView(buildPermSwitch("Cấu hình AI & Quản lý DB", mod.canEditPolicy, enabled = !isSuper) { checked ->
                saveUpdated(mod.copy(canEditPolicy = checked))
            })

            root.addView(permsBox)
            card.addView(root)
            container.addView(card)
        }
    }

    private fun buildPermSwitch(
        label: String,
        checked: Boolean,
        enabled: Boolean,
        onToggle: (Boolean) -> Unit
    ): LinearLayout {
        return LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_bento_item)
            setPadding(dp(10), dp(6), dp(10), dp(6))

            addView(TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = label
                setTextColor(getColor(R.color.text_primary))
                textSize = 12f
            })

            addView(MaterialSwitch(context).apply {
                isChecked = checked
                isEnabled = enabled
                setOnCheckedChangeListener { _, value -> onToggle(value) }
            })
        }
    }

    private fun saveUpdated(updated: AdminModeratorEntity) {
        lifecycleScope.launch {
            EngagementRepository.saveModerator(this@AdminRolePermissionsActivity, updated)
            Toast.makeText(
                this@AdminRolePermissionsActivity,
                "✓ Đã cập nhật phân quyền cho ${updated.fullName}",
                Toast.LENGTH_SHORT
            ).show()
            loadModerators()
        }
    }

    private fun showAddModeratorDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(4))
        }
        val etName = EditText(this).apply { hint = "Họ và tên CTV (VD: Lê Hoàng Bảo)" }
        val etEmail = EditText(this).apply { hint = "Email trường (VD: bao@ute.udn.vn)" }
        val etCampus = EditText(this).apply { hint = "Cơ sở (VD: ĐH Sư phạm Kỹ thuật)" }
        box.addView(etName)
        box.addView(etEmail)
        box.addView(etCampus)

        AlertDialog.Builder(this)
            .setTitle("Thêm Cộng tác viên Kiểm duyệt")
            .setView(box)
            .setPositiveButton("Thêm CTV") { _, _ ->
                val name = etName.text?.toString()?.trim().orEmpty()
                val email = etEmail.text?.toString()?.trim().orEmpty()
                val campus = etCampus.text?.toString()?.trim().orEmpty().ifBlank { "ĐH Đà Nẵng" }
                if (name.isBlank() || email.isBlank()) {
                    Toast.makeText(this, "Vui lòng nhập đủ tên và email CTV", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val newMod = AdminModeratorEntity(
                    id = "mod_${System.currentTimeMillis()}",
                    fullName = name,
                    email = email,
                    studentId = "CTV-${(100..999).random()}",
                    campusName = campus,
                    roleTitle = "MOD_LISTING",
                    canApproveListings = true,
                    canVerifyStudents = true,
                    canRemoveReports = false,
                    canEditPolicy = false,
                    isActive = true
                )
                saveUpdated(newMod)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}

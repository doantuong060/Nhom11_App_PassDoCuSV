package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity

/**
 * Shared Admin Portal helper providing consistent 5-tab navigation, live DB overview modal,
 * and clean Admin logout back to LoginActivity.
 */
object AdminNavHelper {

    const val TAB_DASHBOARD = 0
    const val TAB_MODERATION = 1
    const val TAB_STUDENT = 2
    const val TAB_REPORT = 3
    const val TAB_SYSTEM = 4

    const val EXTRA_INITIAL_TAB = "extra_admin_initial_tab"
    const val EXTRA_SECTION = "extra_admin_section"

    fun applyBottomNavInsets(navView: View?) {
        navView ?: return
        val baseHeight = (68 * navView.resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(navView) { v, insets ->
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            v.setPadding(0, (4 * navView.resources.displayMetrics.density).toInt(), 0, navBars.bottom)
            val params = v.layoutParams
            if (params != null && params.height != baseHeight + navBars.bottom) {
                params.height = baseHeight + navBars.bottom
                v.layoutParams = params
            }
            insets
        }
    }

    fun highlightActiveTab(rootView: View, activeTab: Int) {
        val activeColor = Color.parseColor("#006947")
        val inactiveColor = Color.parseColor("#64748B")

        val items = listOf(
            Triple(TAB_DASHBOARD, R.id.ivAdminNavDashboard, R.id.tvAdminNavDashboard),
            Triple(TAB_MODERATION, R.id.ivAdminNavModeration, R.id.tvAdminNavModeration),
            Triple(TAB_STUDENT, R.id.ivAdminNavStudent, R.id.tvAdminNavStudent),
            Triple(TAB_REPORT, R.id.ivAdminNavReport, R.id.tvAdminNavReport),
            Triple(TAB_SYSTEM, R.id.ivAdminNavSystem, R.id.tvAdminNavSystem)
        )

        for ((tabId, iconId, labelId) in items) {
            val isSelected = tabId == activeTab
            val color = if (isSelected) activeColor else inactiveColor
            rootView.findViewById<ImageView>(iconId)?.imageTintList = ColorStateList.valueOf(color)
            rootView.findViewById<TextView>(labelId)?.apply {
                setTextColor(color)
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            }
        }
    }

    fun bindSwitchToStudentButton(activity: AppCompatActivity, switchButton: View?) {
        switchButton?.setOnClickListener {
            confirmAndSwitchToStudent(activity)
        }
    }

    fun confirmAndSwitchToStudent(activity: AppCompatActivity) {
        AlertDialog.Builder(activity)
            .setTitle("Đăng xuất Quản trị viên")
            .setMessage("Kết thúc phiên đăng nhập Quản trị viên và quay về màn hình Đăng nhập?")
            .setPositiveButton("Đăng xuất") { _, _ ->
                performSwitchBackToStudent(activity)
            }
            .setNegativeButton("Ở lại Admin", null)
            .show()
    }

    fun performSwitchBackToStudent(activity: AppCompatActivity) {
        activity.lifecycleScope.launch {
            AuthRepository.logout(activity)
            Toast.makeText(
                activity,
                "✓ Đã đăng xuất khỏi tài khoản Quản trị viên",
                Toast.LENGTH_SHORT
            ).show()
            val intent = Intent(activity, LoginActivity::class.java).apply {
                putExtra(LoginActivity.EXTRA_AFTER_LOGOUT, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            activity.startActivity(intent)
            activity.finish()
        }
    }

    fun setupBottomNav(
        activity: AppCompatActivity,
        rootView: View,
        activeTab: Int,
        onModerationTabClick: (() -> Unit)? = null,
        onReportTabClick: (() -> Unit)? = null,
        onRefreshRequested: (() -> Unit)? = null
    ) {
        val navContainer = rootView.findViewById<View>(R.id.adminBottomNavContainer)
        applyBottomNavInsets(navContainer)
        highlightActiveTab(rootView, activeTab)

        rootView.findViewById<View>(R.id.adminNavDashboard)?.setOnClickListener {
            if (activity is AdminDashboardActivity) {
                onRefreshRequested?.invoke()
            } else {
                val intent = Intent(activity, AdminDashboardActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                activity.startActivity(intent)
                activity.finish()
            }
        }

        rootView.findViewById<View>(R.id.adminNavModeration)?.setOnClickListener {
            if (onModerationTabClick != null) {
                onModerationTabClick()
            } else {
                val intent = Intent(activity, AdminListingModerationActivity::class.java).apply {
                    putExtra(EXTRA_INITIAL_TAB, "PENDING")
                }
                activity.startActivity(intent)
                activity.finish()
            }
        }

        rootView.findViewById<View>(R.id.adminNavStudent)?.setOnClickListener {
            if (activity is AdminStudentApprovalActivity) {
                onRefreshRequested?.invoke()
            } else {
                activity.startActivity(Intent(activity, AdminStudentApprovalActivity::class.java))
                activity.finish()
            }
        }

        rootView.findViewById<View>(R.id.adminNavReport)?.setOnClickListener {
            if (activity is AdminReportsActivity) {
                onReportTabClick?.invoke() ?: onRefreshRequested?.invoke()
            } else {
                val intent = Intent(activity, AdminReportsActivity::class.java).apply {
                    putExtra(EXTRA_INITIAL_TAB, "OPEN")
                }
                activity.startActivity(intent)
                activity.finish()
            }
        }

        rootView.findViewById<View>(R.id.adminNavSystem)?.setOnClickListener {
            if (activity is AdminSystemActivity) {
                onRefreshRequested?.invoke()
            } else {
                activity.startActivity(Intent(activity, AdminSystemActivity::class.java))
                activity.finish()
            }
        }
    }
}

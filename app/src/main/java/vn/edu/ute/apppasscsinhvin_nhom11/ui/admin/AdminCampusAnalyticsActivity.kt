package vn.edu.ute.apppasscsinhvin_nhom11.ui.admin

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminAnalyticsSummary
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityAdminCampusAnalyticsBinding

/**
 * Live Campus & Category Analytics screen aggregating student verification ratios and listing
 * volumes across Da Nang university campuses directly from Room UniTradeDatabase.
 */
class AdminCampusAnalyticsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminCampusAnalyticsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAdminCampusAnalyticsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAdminCampusAnalytics) { v, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sysBars.left, sysBars.top, sysBars.right, sysBars.bottom)
            insets
        }

        binding.btnBackAnalytics.setOnClickListener { finish() }
        AdminNavHelper.bindSwitchToStudentButton(this, binding.btnSwitchToStudentAnalytics)
        loadAnalytics()
    }

    override fun onResume() {
        super.onResume()
        loadAnalytics()
    }

    private fun loadAnalytics() {
        lifecycleScope.launch {
            val summary = EngagementRepository.getAdminCampusAnalytics(this@AdminCampusAnalyticsActivity)
            bindSummary(summary)
        }
    }

    private fun bindSummary(summary: AdminAnalyticsSummary) {
        binding.tvAnalyticsTotalStudents.text = summary.totalStudents.toString()
        binding.tvAnalyticsActiveListings.text = summary.totalActiveListings.toString()
        binding.tvAnalyticsPendingListings.text = summary.totalPendingQueue.toString()

        binding.containerCampusBreakdown.removeAllViews()
        val maxListings = summary.campusStats.maxOfOrNull { it.activeListings + it.pendingListings }
            ?.coerceAtLeast(1) ?: 1

        summary.campusStats.forEach { c ->
            val box = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
                orientation = LinearLayout.VERTICAL
                setBackgroundResource(R.drawable.bg_bento_item)
                setPadding(dp(12), dp(10), dp(12), dp(10))
            }

            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            top.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = c.campusName
                setTextColor(getColor(R.color.text_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            })
            top.addView(TextView(this).apply {
                text = "${c.activeListings} đang bán • ${c.pendingListings} chờ"
                setTextColor(getColor(R.color.primary))
                textSize = 11.5f
                setTypeface(null, Typeface.BOLD)
            })
            box.addView(top)

            val totalForCampus = c.activeListings + c.pendingListings
            box.addView(ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(8)
                ).apply {
                    topMargin = dp(6)
                    bottomMargin = dp(6)
                }
                max = maxListings
                progress = totalForCampus
                progressDrawable = getDrawable(R.drawable.progress_drawable_green)
            })

            box.addView(TextView(this).apply {
                text = "Sinh viên: ${c.verifiedCount}/${c.studentCount} đã xác minh thẻ"
                setTextColor(getColor(R.color.text_secondary))
                textSize = 11.5f
            })
            binding.containerCampusBreakdown.addView(box)
        }

        binding.containerCategoryBreakdown.removeAllViews()
        summary.categoryStats.forEach { cat ->
            val row = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_bento_item)
                setPadding(dp(12), dp(9), dp(12), dp(9))
            }
            row.addView(TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                text = cat.categoryName
                setTextColor(getColor(R.color.text_primary))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
            })
            row.addView(TextView(this).apply {
                text = "${cat.activeCount} hiển thị"
                setTextColor(getColor(R.color.primary))
                textSize = 11.5f
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(8), 0, dp(8), 0)
            })
            row.addView(TextView(this).apply {
                text = "${cat.pendingCount} chờ"
                setTextColor(if (cat.pendingCount > 0) getColor(R.color.warning) else getColor(R.color.text_tertiary))
                textSize = 11.5f
                setTypeface(null, Typeface.BOLD)
            })
            binding.containerCategoryBreakdown.addView(row)
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}

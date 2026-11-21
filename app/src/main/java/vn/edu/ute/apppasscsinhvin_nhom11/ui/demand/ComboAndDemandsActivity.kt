package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityComboAndDemandsBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.review.TransactionReviewActivity

class ComboAndDemandsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComboAndDemandsBinding
    private var currentTabIndex = 0 // 0: Demands, 1: Combos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            binding = ActivityComboAndDemandsBinding.inflate(layoutInflater)
            setContentView(binding.root)

            ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                binding.appBarLayout.setPadding(0, systemBars.top, 0, 0)
                insets
            }

            setupListeners()

            // Hỗ trợ mở sẵn tab Combo nếu Intent yêu cầu (hoặc mặc định)
            val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
            switchToTab(targetTab)
        } catch (e: Exception) {
            Log.e("ComboAndDemandsActivity", "Error initializing views", e)
            Toast.makeText(this, "Không thể tải trang: ${e.message}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
        switchToTab(targetTab)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSearch.setOnClickListener {
            Toast.makeText(this, "Tìm kiếm trong nhu cầu và combo của tôi...", Toast.LENGTH_SHORT).show()
        }

        binding.btnFilter.setOnClickListener {
            val filterOptions = arrayOf("Tất cả mức giá", "Dưới 100.000 đ", "100.000 đ - 300.000 đ", "Trên 300.000 đ", "Theo campus ĐH Bách Khoa")
            AlertDialog.Builder(this)
                .setTitle("Lọc danh sách")
                .setItems(filterOptions) { _, which ->
                    Toast.makeText(this, "Đã áp dụng bộ lọc: ${filterOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Chuyển tab
        binding.tabDemands.setOnClickListener { switchToTab(0) }
        binding.tabCombos.setOnClickListener { switchToTab(1) }

        // === TAB 1: NHU CẦU ===
        binding.chipFilterActive.setOnClickListener { selectFilterChip(binding.chipFilterActive, listOf(binding.chipFilterActive, binding.chipFilterBought, binding.chipFilterClosed)) }
        binding.chipFilterBought.setOnClickListener { selectFilterChip(binding.chipFilterBought, listOf(binding.chipFilterActive, binding.chipFilterBought, binding.chipFilterClosed)) }
        binding.chipFilterClosed.setOnClickListener { selectFilterChip(binding.chipFilterClosed, listOf(binding.chipFilterActive, binding.chipFilterBought, binding.chipFilterClosed)) }

        val openDemandDetail = View.OnClickListener {
            val intent = Intent(this, DemandDetailActivity::class.java)
            startActivity(intent)
        }

        binding.cardDemand1.setOnClickListener(openDemandDetail)
        binding.cardDemand2.setOnClickListener(openDemandDetail)
        binding.cardDemand3.setOnClickListener(openDemandDetail)
        binding.cardDemand4.setOnClickListener(openDemandDetail)
        binding.boxSuggestions1.setOnClickListener(openDemandDetail)

        binding.btnMenuDemand1.setOnClickListener { showDemandOptionsMenu("Giáo trình Giải tích 1") }
        binding.btnMenuDemand2.setOnClickListener { showDemandOptionsMenu("Máy tính Casio fx–580VN X") }
        binding.btnMenuDemand3.setOnClickListener { showDemandOptionsMenu("Bình giữ nhiệt Lock&Lock") }
        binding.btnMenuDemand4.setOnClickListener { showDemandOptionsMenu("Combo tân sinh viên CNTT") }

        // === TAB 2: COMBO CỦA TÔI ===
        val comboChips = listOf(binding.chipComboFilterAll, binding.chipComboFilterPending, binding.chipComboFilterSelling, binding.chipComboFilterNeedEdit)
        binding.chipComboFilterAll.setOnClickListener { selectFilterChip(binding.chipComboFilterAll, comboChips) }
        binding.chipComboFilterPending.setOnClickListener { selectFilterChip(binding.chipComboFilterPending, comboChips) }
        binding.chipComboFilterSelling.setOnClickListener { selectFilterChip(binding.chipComboFilterSelling, comboChips) }
        binding.chipComboFilterNeedEdit.setOnClickListener { selectFilterChip(binding.chipComboFilterNeedEdit, comboChips) }

        // Bấm vào Combo 1 mở màn hình Chi tiết combo - Đang bán
        binding.cardMyCombo1.setOnClickListener {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        binding.btnMenuCombo1.setOnClickListener { showComboOptionsMenu("Combo 4 món góc học tập KTX") }
        binding.btnMenuCombo2.setOnClickListener { showComboOptionsMenu("Combo 3 món tân sinh viên CNTT") }
        binding.btnMenuCombo3.setOnClickListener { showComboOptionsMenu("Combo 2 giáo trình Giải tích & Đại số") }

        binding.btnEditCombo1.setOnClickListener {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        binding.btnMarkSoldCombo1.setOnClickListener {
            val intent = Intent(this, TransactionReviewActivity::class.java).apply {
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_TITLE, "Combo 4 món góc học tập KTX")
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_PRICE, "220.000đ")
                putExtra(TransactionReviewActivity.EXTRA_PARTNER_NAME, "Trần Hoàng Nam")
            }
            startActivity(intent)
        }

        // Nút Sửa và gửi lại (cho combo bị QTV yêu cầu sửa)
        binding.btnFixAndResubmitCombo2.setOnClickListener {
            val intent = Intent(this, CreateComboStep1Activity::class.java)
            startActivity(intent)
        }

        // Đăng lại combo tương tự
        binding.btnRelistCombo3.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Đăng lại combo")
                .setMessage("Tạo bản sao mới từ \"Combo 2 giáo trình Giải tích & Đại số\" và đưa vào danh sách đang bán?")
                .setPositiveButton("Đăng lại ngay") { _, _ ->
                    Toast.makeText(this, "Đã đăng lại combo thành công!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        // Nút FAB Đăng nhu cầu / Tạo combo
        binding.btnFabAddDemand.setOnClickListener {
            if (currentTabIndex == 0) {
                val intent = Intent(this, PostBuyDemandActivity::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, CreateComboStep1Activity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun switchToTab(tabIndex: Int) {
        currentTabIndex = tabIndex
        if (tabIndex == 0) {
            // Tab Nhu cầu của tôi
            binding.tvTabDemandsTitle.setTextColor(Color.parseColor("#00875A"))
            binding.badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            binding.badgeDemandsCount.setTextColor(Color.WHITE)
            binding.indicatorDemands.visibility = View.VISIBLE

            binding.tvTabCombosTitle.setTextColor(Color.parseColor("#64748B"))
            binding.badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            binding.badgeCombosCount.setTextColor(Color.parseColor("#64748B"))
            binding.indicatorCombos.visibility = View.INVISIBLE

            binding.layoutTabDemandsContent.visibility = View.VISIBLE
            binding.layoutTabCombosContent.visibility = View.GONE

            binding.btnFabAddDemand.text = "  Đăng nhu cầu"
        } else {
            // Tab Combo của tôi
            binding.tvTabDemandsTitle.setTextColor(Color.parseColor("#64748B"))
            binding.badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            binding.badgeDemandsCount.setTextColor(Color.parseColor("#64748B"))
            binding.indicatorDemands.visibility = View.INVISIBLE

            binding.tvTabCombosTitle.setTextColor(Color.parseColor("#00875A"))
            binding.badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            binding.badgeCombosCount.setTextColor(Color.WHITE)
            binding.indicatorCombos.visibility = View.VISIBLE

            binding.layoutTabDemandsContent.visibility = View.GONE
            binding.layoutTabCombosContent.visibility = View.VISIBLE

            binding.btnFabAddDemand.text = "  Tạo combo"
        }
    }

    private fun selectFilterChip(selectedChip: TextView, allChips: List<TextView>) {
        for (chip in allChips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_track_chip_selected)
                chip.setTextColor(Color.parseColor("#065F46"))
            } else {
                chip.setBackgroundResource(R.drawable.bg_track_chip_unselected)
                chip.setTextColor(Color.parseColor("#334155"))
            }
        }
        Toast.makeText(this, "Lọc: ${selectedChip.text}", Toast.LENGTH_SHORT).show()
    }

    private fun showDemandOptionsMenu(title: String) {
        val options = arrayOf("Chỉnh sửa nhu cầu", "Tạm dừng quét thông báo", "Đánh dấu đã mua được", "Chia sẻ nhu cầu", "Hủy theo dõi")
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(options) { _, which ->
                Toast.makeText(this, "${options[which]}: $title", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun showComboOptionsMenu(title: String) {
        val options = arrayOf("Chỉnh sửa combo", "Tạm ẩn bài đăng", "Đánh dấu đã bán", "Chia sẻ liên kết", "Xóa combo")
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(options) { _, which ->
                Toast.makeText(this, "${options[which]}: $title", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }
}

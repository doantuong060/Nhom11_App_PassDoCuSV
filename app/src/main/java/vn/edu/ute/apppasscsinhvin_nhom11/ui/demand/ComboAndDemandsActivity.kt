package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep3Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.TrackItemBottomSheetFragment

class ComboAndDemandsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var btnSearch: ImageView
    private lateinit var btnFilter: ImageView

    private lateinit var tabDemands: LinearLayout
    private lateinit var tabCombos: LinearLayout
    private lateinit var tvTabDemandsTitle: TextView
    private lateinit var tvTabCombosTitle: TextView
    private lateinit var badgeDemandsCount: TextView
    private lateinit var badgeCombosCount: TextView
    private lateinit var indicatorDemands: View
    private lateinit var indicatorCombos: View

    private lateinit var layoutTabDemandsContent: LinearLayout
    private lateinit var layoutTabCombosContent: LinearLayout

    private lateinit var chipFilterActive: TextView
    private lateinit var chipFilterBought: TextView
    private lateinit var chipFilterClosed: TextView

    private lateinit var cardDemand1: LinearLayout
    private lateinit var cardDemand2: LinearLayout
    private lateinit var cardDemand3: LinearLayout
    private lateinit var cardDemand4: LinearLayout
    private lateinit var boxSuggestions1: LinearLayout

    private lateinit var btnMenuDemand1: ImageView
    private lateinit var btnMenuDemand2: ImageView
    private lateinit var btnMenuDemand3: ImageView
    private lateinit var btnMenuDemand4: ImageView

    private lateinit var cardCombo1: LinearLayout
    private lateinit var cardCombo2: LinearLayout

    private lateinit var btnFabAddDemand: MaterialButton

    private var currentTabIndex = 0 // 0: Demands, 1: Combos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combo_and_demands)

        initViews()
        setupListeners()

        // Hỗ trợ mở sẵn tab Combo nếu Intent yêu cầu
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
        if (targetTab == 1) {
            switchToTab(1)
        } else {
            switchToTab(0)
        }
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnSearch = findViewById(R.id.btnSearch)
        btnFilter = findViewById(R.id.btnFilter)

        tabDemands = findViewById(R.id.tabDemands)
        tabCombos = findViewById(R.id.tabCombos)
        tvTabDemandsTitle = findViewById(R.id.tvTabDemandsTitle)
        tvTabCombosTitle = findViewById(R.id.tvTabCombosTitle)
        badgeDemandsCount = findViewById(R.id.badgeDemandsCount)
        badgeCombosCount = findViewById(R.id.badgeCombosCount)
        indicatorDemands = findViewById(R.id.indicatorDemands)
        indicatorCombos = findViewById(R.id.indicatorCombos)

        layoutTabDemandsContent = findViewById(R.id.layoutTabDemandsContent)
        layoutTabCombosContent = findViewById(R.id.layoutTabCombosContent)

        chipFilterActive = findViewById(R.id.chipFilterActive)
        chipFilterBought = findViewById(R.id.chipFilterBought)
        chipFilterClosed = findViewById(R.id.chipFilterClosed)

        cardDemand1 = findViewById(R.id.cardDemand1)
        cardDemand2 = findViewById(R.id.cardDemand2)
        cardDemand3 = findViewById(R.id.cardDemand3)
        cardDemand4 = findViewById(R.id.cardDemand4)
        boxSuggestions1 = findViewById(R.id.boxSuggestions1)

        btnMenuDemand1 = findViewById(R.id.btnMenuDemand1)
        btnMenuDemand2 = findViewById(R.id.btnMenuDemand2)
        btnMenuDemand3 = findViewById(R.id.btnMenuDemand3)
        btnMenuDemand4 = findViewById(R.id.btnMenuDemand4)

        cardCombo1 = findViewById(R.id.cardCombo1)
        cardCombo2 = findViewById(R.id.cardCombo2)

        btnFabAddDemand = findViewById(R.id.btnFabAddDemand)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnSearch.setOnClickListener {
            Toast.makeText(this, "Tìm kiếm trong nhu cầu và combo của tôi...", Toast.LENGTH_SHORT).show()
        }

        btnFilter.setOnClickListener {
            val filterOptions = arrayOf("Tất cả mức giá", "Dưới 100.000 đ", "100.000 đ - 300.000 đ", "Trên 300.000 đ", "Theo campus ĐH Bách Khoa")
            AlertDialog.Builder(this)
                .setTitle("Lọc danh sách")
                .setItems(filterOptions) { _, which ->
                    Toast.makeText(this, "Đã áp dụng bộ lọc: ${filterOptions[which]}", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Chuyển tab
        tabDemands.setOnClickListener { switchToTab(0) }
        tabCombos.setOnClickListener { switchToTab(1) }

        // Chips lọc
        chipFilterActive.setOnClickListener { selectFilterChip(chipFilterActive) }
        chipFilterBought.setOnClickListener { selectFilterChip(chipFilterBought) }
        chipFilterClosed.setOnClickListener { selectFilterChip(chipFilterClosed) }

        // Menus của các item nhu cầu
        btnMenuDemand1.setOnClickListener { showDemandOptionsMenu("Giáo trình Giải tích 1") }
        btnMenuDemand2.setOnClickListener { showDemandOptionsMenu("Máy tính Casio fx–580VN X") }
        btnMenuDemand3.setOnClickListener { showDemandOptionsMenu("Bình giữ nhiệt Lock&Lock") }
        btnMenuDemand4.setOnClickListener { showDemandOptionsMenu("Combo tân sinh viên CNTT") }

        // Xem gợi ý món phù hợp
        boxSuggestions1.setOnClickListener {
            Toast.makeText(this, "Đang mở 2 bài đăng pass Giáo trình Giải tích tại KTX Khu A...", Toast.LENGTH_SHORT).show()
        }

        cardDemand2.setOnClickListener {
            val trackSheet = TrackItemBottomSheetFragment.newInstance()
            trackSheet.show(supportFragmentManager, TrackItemBottomSheetFragment.TAG)
        }

        // Combo xem trước
        cardCombo1.setOnClickListener {
            val intent = Intent(this, CreateComboStep3Activity::class.java)
            startActivity(intent)
        }
        cardCombo2.setOnClickListener {
            Toast.makeText(this, "Mở chi tiết Combo đồ phòng trọ KTX (Đang bán)", Toast.LENGTH_SHORT).show()
        }

        // Nút FAB Đăng nhu cầu / Tạo combo
        btnFabAddDemand.setOnClickListener {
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
            tvTabDemandsTitle.setTextColor(Color.parseColor("#00875A"))
            badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            badgeDemandsCount.setTextColor(Color.WHITE)
            indicatorDemands.visibility = View.VISIBLE

            tvTabCombosTitle.setTextColor(Color.parseColor("#64748B"))
            badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            badgeCombosCount.setTextColor(Color.parseColor("#64748B"))
            indicatorCombos.visibility = View.INVISIBLE

            layoutTabDemandsContent.visibility = View.VISIBLE
            layoutTabCombosContent.visibility = View.GONE

            btnFabAddDemand.text = "  Đăng nhu cầu"
        } else {
            // Tab Combo của tôi
            tvTabDemandsTitle.setTextColor(Color.parseColor("#64748B"))
            badgeDemandsCount.setBackgroundResource(R.drawable.bg_badge_indigo_pill)
            badgeDemandsCount.setTextColor(Color.parseColor("#64748B"))
            indicatorDemands.visibility = View.INVISIBLE

            tvTabCombosTitle.setTextColor(Color.parseColor("#00875A"))
            badgeCombosCount.setBackgroundResource(R.drawable.bg_badge_emerald_pill)
            badgeCombosCount.setTextColor(Color.WHITE)
            indicatorCombos.visibility = View.VISIBLE

            layoutTabDemandsContent.visibility = View.GONE
            layoutTabCombosContent.visibility = View.VISIBLE

            btnFabAddDemand.text = "  Tạo combo mới"
        }
    }

    private fun selectFilterChip(selectedChip: TextView) {
        val chips = listOf(chipFilterActive, chipFilterBought, chipFilterClosed)
        for (chip in chips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_track_chip_selected)
                chip.setTextColor(Color.parseColor("#065F46"))
            } else {
                chip.setBackgroundResource(R.drawable.bg_track_chip_unselected)
                chip.setTextColor(Color.parseColor("#334155"))
            }
        }
        Toast.makeText(this, "Lọc danh sách: ${selectedChip.text}", Toast.LENGTH_SHORT).show()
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

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }
}

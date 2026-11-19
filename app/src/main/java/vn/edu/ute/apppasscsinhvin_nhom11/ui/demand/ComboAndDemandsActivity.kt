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
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.ComboDetailActiveActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep3Activity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.product.TrackItemBottomSheetFragment
import vn.edu.ute.apppasscsinhvin_nhom11.ui.review.TransactionReviewActivity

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

    // Tab 1: Nhu cầu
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

    // Tab 2: Combo của tôi
    private lateinit var chipComboFilterAll: TextView
    private lateinit var chipComboFilterPending: TextView
    private lateinit var chipComboFilterSelling: TextView
    private lateinit var chipComboFilterNeedEdit: TextView

    private lateinit var cardMyCombo1: LinearLayout
    private lateinit var cardMyCombo2: LinearLayout
    private lateinit var cardMyCombo3: LinearLayout

    private lateinit var btnMenuCombo1: ImageView
    private lateinit var btnMenuCombo2: ImageView
    private lateinit var btnMenuCombo3: ImageView

    private lateinit var btnEditCombo1: TextView
    private lateinit var btnMarkSoldCombo1: TextView
    private lateinit var btnFixAndResubmitCombo2: MaterialButton
    private lateinit var btnRelistCombo3: TextView

    private lateinit var btnFabAddDemand: MaterialButton

    private var currentTabIndex = 0 // 0: Demands, 1: Combos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_combo_and_demands)

        initViews()
        setupListeners()

        // Hỗ trợ mở sẵn tab Combo nếu Intent yêu cầu (hoặc mặc định)
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
        switchToTab(targetTab)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0)
        switchToTab(targetTab)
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

        // Tab 1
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

        // Tab 2
        chipComboFilterAll = findViewById(R.id.chipComboFilterAll)
        chipComboFilterPending = findViewById(R.id.chipComboFilterPending)
        chipComboFilterSelling = findViewById(R.id.chipComboFilterSelling)
        chipComboFilterNeedEdit = findViewById(R.id.chipComboFilterNeedEdit)

        cardMyCombo1 = findViewById(R.id.cardMyCombo1)
        cardMyCombo2 = findViewById(R.id.cardMyCombo2)
        cardMyCombo3 = findViewById(R.id.cardMyCombo3)

        btnMenuCombo1 = findViewById(R.id.btnMenuCombo1)
        btnMenuCombo2 = findViewById(R.id.btnMenuCombo2)
        btnMenuCombo3 = findViewById(R.id.btnMenuCombo3)

        btnEditCombo1 = findViewById(R.id.btnEditCombo1)
        btnMarkSoldCombo1 = findViewById(R.id.btnMarkSoldCombo1)
        btnFixAndResubmitCombo2 = findViewById(R.id.btnFixAndResubmitCombo2)
        btnRelistCombo3 = findViewById(R.id.btnRelistCombo3)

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

        // === TAB 1: NHU CẦU ===
        chipFilterActive.setOnClickListener { selectFilterChip(chipFilterActive, listOf(chipFilterActive, chipFilterBought, chipFilterClosed)) }
        chipFilterBought.setOnClickListener { selectFilterChip(chipFilterBought, listOf(chipFilterActive, chipFilterBought, chipFilterClosed)) }
        chipFilterClosed.setOnClickListener { selectFilterChip(chipFilterClosed, listOf(chipFilterActive, chipFilterBought, chipFilterClosed)) }

        val openDemandDetail = View.OnClickListener {
            val intent = Intent(this, DemandDetailActivity::class.java)
            startActivity(intent)
        }

        cardDemand1.setOnClickListener(openDemandDetail)
        cardDemand2.setOnClickListener(openDemandDetail)
        cardDemand3.setOnClickListener(openDemandDetail)
        cardDemand4.setOnClickListener(openDemandDetail)
        boxSuggestions1.setOnClickListener(openDemandDetail)

        btnMenuDemand1.setOnClickListener { showDemandOptionsMenu("Giáo trình Giải tích 1") }
        btnMenuDemand2.setOnClickListener { showDemandOptionsMenu("Máy tính Casio fx–580VN X") }
        btnMenuDemand3.setOnClickListener { showDemandOptionsMenu("Bình giữ nhiệt Lock&Lock") }
        btnMenuDemand4.setOnClickListener { showDemandOptionsMenu("Combo tân sinh viên CNTT") }

        // === TAB 2: COMBO CỦA TÔI ===
        val comboChips = listOf(chipComboFilterAll, chipComboFilterPending, chipComboFilterSelling, chipComboFilterNeedEdit)
        chipComboFilterAll.setOnClickListener { selectFilterChip(chipComboFilterAll, comboChips) }
        chipComboFilterPending.setOnClickListener { selectFilterChip(chipComboFilterPending, comboChips) }
        chipComboFilterSelling.setOnClickListener { selectFilterChip(chipComboFilterSelling, comboChips) }
        chipComboFilterNeedEdit.setOnClickListener { selectFilterChip(chipComboFilterNeedEdit, comboChips) }

        // Bấm vào Combo 1 mở màn hình Chi tiết combo - Đang bán
        cardMyCombo1.setOnClickListener {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        btnMenuCombo1.setOnClickListener { showComboOptionsMenu("Combo 4 món góc học tập KTX") }
        btnMenuCombo2.setOnClickListener { showComboOptionsMenu("Combo 3 món tân sinh viên CNTT") }
        btnMenuCombo3.setOnClickListener { showComboOptionsMenu("Combo 2 giáo trình Giải tích & Đại số") }

        btnEditCombo1.setOnClickListener {
            val intent = Intent(this, ComboDetailActiveActivity::class.java)
            startActivity(intent)
        }

        btnMarkSoldCombo1.setOnClickListener {
            val intent = Intent(this, TransactionReviewActivity::class.java).apply {
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_TITLE, "Combo 4 món góc học tập KTX")
                putExtra(TransactionReviewActivity.EXTRA_PRODUCT_PRICE, "220.000đ")
                putExtra(TransactionReviewActivity.EXTRA_PARTNER_NAME, "Trần Hoàng Nam")
            }
            startActivity(intent)
        }

        // Nút Sửa và gửi lại (cho combo bị QTV yêu cầu sửa)
        btnFixAndResubmitCombo2.setOnClickListener {
            val intent = Intent(this, CreateComboStep1Activity::class.java)
            startActivity(intent)
        }

        // Đăng lại combo tương tự
        btnRelistCombo3.setOnClickListener {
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

            btnFabAddDemand.text = "  Tạo combo"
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

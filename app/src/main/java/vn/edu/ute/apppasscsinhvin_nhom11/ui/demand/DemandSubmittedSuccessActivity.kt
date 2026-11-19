package vn.edu.ute.apppasscsinhvin_nhom11.ui.demand

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R

class DemandSubmittedSuccessActivity : AppCompatActivity() {

    private lateinit var tvSuccessDesc: TextView
    private lateinit var tvSummaryItemName: TextView
    private lateinit var tvSummaryCategory: TextView
    private lateinit var tvSummaryMaxPrice: TextView
    private lateinit var tvSummaryCondition: TextView
    private lateinit var tvSummaryScopeDuration: TextView
    private lateinit var tvSummaryVisibility: TextView

    private lateinit var btnViewMyDemands: MaterialButton
    private lateinit var btnBackToHome: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_demand_submitted_success)

        initViews()
        setupData()
        setupListeners()
    }

    private fun initViews() {
        tvSuccessDesc = findViewById(R.id.tvSuccessDesc)
        tvSummaryItemName = findViewById(R.id.tvSummaryItemName)
        tvSummaryCategory = findViewById(R.id.tvSummaryCategory)
        tvSummaryMaxPrice = findViewById(R.id.tvSummaryMaxPrice)
        tvSummaryCondition = findViewById(R.id.tvSummaryCondition)
        tvSummaryScopeDuration = findViewById(R.id.tvSummaryScopeDuration)
        tvSummaryVisibility = findViewById(R.id.tvSummaryVisibility)

        btnViewMyDemands = findViewById(R.id.btnViewMyDemands)
        btnBackToHome = findViewById(R.id.btnBackToHome)
    }

    private fun setupData() {
        val itemName = intent.getStringExtra(EXTRA_ITEM_NAME) ?: "Giáo trình Giải tích 1"
        val maxPrice = intent.getStringExtra(EXTRA_MAX_PRICE) ?: "120.000 đ"
        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: "Sách & Giáo trình"
        val condition = intent.getStringExtra(EXTRA_CONDITION) ?: "Khá trở lên"
        val scopeDuration = intent.getStringExtra(EXTRA_SCOPE_DURATION) ?: "Tất cả các trường tại Đà Nẵng · 14 ngày"
        val visibility = intent.getStringExtra(EXTRA_VISIBILITY) ?: "Công khai (nhận tin nhắn trực tiếp)"

        tvSummaryItemName.text = itemName
        tvSummaryMaxPrice.text = maxPrice
        tvSummaryCategory.text = category
        tvSummaryCondition.text = condition
        tvSummaryScopeDuration.text = scopeDuration
        tvSummaryVisibility.text = visibility

        tvSuccessDesc.text = "UniTrade đã kích hoạt trợ lý theo dõi. Khi có bạn học đăng món “$itemName” đúng mức giá và yêu cầu của bạn, hệ thống sẽ gửi thông báo ngay lập tức."
    }

    private fun setupListeners() {
        // Nút 1: Xem nhu cầu của tôi (Chuyển sang ComboAndDemandsActivity - Tab 0)
        btnViewMyDemands.setOnClickListener {
            val intent = Intent(this, ComboAndDemandsActivity::class.java).apply {
                putExtra(ComboAndDemandsActivity.EXTRA_TARGET_TAB, 0)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        // Nút 2: Về trang chủ
        btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            finish()
        }

        // Xử lý nút back
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@DemandSubmittedSuccessActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
        })
    }

    companion object {
        const val EXTRA_ITEM_NAME = "extra_item_name"
        const val EXTRA_MAX_PRICE = "extra_max_price"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_CONDITION = "extra_condition"
        const val EXTRA_SCOPE_DURATION = "extra_scope_duration"
        const val EXTRA_VISIBILITY = "extra_visibility"
    }
}

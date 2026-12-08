package vn.edu.ute.apppasscsinhvin_nhom11.ui.help

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityHelpGuidelinesBinding

class HelpAndCommunityGuidelinesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHelpGuidelinesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpGuidelinesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTopBar()
        setupSearchBar()
        setupQuickFilterChips()
        setupAccordionRules()
        setupAccordionFaq()
        setupSupportButtons()
    }

    private fun setupTopBar() {
        binding.btnBackHelp.setOnClickListener {
            finish()
        }

        binding.btnTopSearch.setOnClickListener {
            binding.etSearchHelp.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(binding.etSearchHelp, InputMethodManager.SHOW_IMPLICIT)
        }

        binding.btnTopHelpInfo.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Văn hóa cộng đồng UniTrade")
                .setMessage("UniTrade là nền tảng trao đổi và pass đồ cũ phi lợi nhuận dành riêng cho sinh viên Đại học Đà Nẵng. Mọi giao dịch đều được khuyến khích diễn ra trực tiếp, an toàn tại khuôn viên trường.")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }
    }

    private fun setupSearchBar() {
        binding.etSearchHelp.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                val normQ = SecurityUtils.normalizeText(query)
                val pairs = listOf(
                    binding.cardRuleProhibited to "cam giao dich thiet bi dien sac nhon",
                    binding.cardRuleCopyright to "ban quyen de thi giao trinh tai lieu",
                    binding.cardRuleFakeGoods to "hang gia nhai kem chat luong",
                    binding.cardRuleSpamPrice to "spam gia ao dang nhieu lan",
                    binding.cardFaqVerified to "xac minh the sinh vien email truong",
                    binding.cardFaqBomOrder to "bom hen khong den giao dich ktx",
                    binding.cardFaqScam to "lua dao dat coc chuyen khoan truoc",
                    binding.cardFaqChangeLocation to "doi dia diem hen thu vien can tin"
                )
                for ((card, keywords) in pairs) {
                    card.visibility = if (normQ.isEmpty() || keywords.contains(normQ) || normQ.split(" ").any { keywords.contains(it) }) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearchHelp.text.clear()
        }
    }

    private fun setupQuickFilterChips() {
        binding.chipMeetupKtx.setOnClickListener {
            binding.scrollHelpGuidelines.smoothScrollTo(0, binding.sectionSafetyGuide.top)
            Toast.makeText(this, "Ưu tiên hẹn gặp tại Sảnh KTX Khu A hoặc Thư viện", Toast.LENGTH_SHORT).show()
        }

        binding.chipCopyright.setOnClickListener {
            binding.scrollHelpGuidelines.smoothScrollTo(0, binding.cardRuleCopyright.top - 20)
            expandItem(binding.layoutContentCopyright, binding.ivArrowCopyright, true)
            Toast.makeText(this, "Xem chi tiết quy chế bản quyền học liệu", Toast.LENGTH_SHORT).show()
        }

        binding.chipBomOrder.setOnClickListener {
            binding.scrollHelpGuidelines.smoothScrollTo(0, binding.cardFaqBomOrder.top - 20)
            expandItem(binding.layoutContentFaqBomOrder, binding.ivArrowFaqBomOrder, true)
            Toast.makeText(this, "Xem hướng dẫn xử lý khi bị bom hẹn", Toast.LENGTH_SHORT).show()
        }

        binding.chipSafeTrading.setOnClickListener {
            binding.scrollHelpGuidelines.smoothScrollTo(0, binding.sectionSafetyGuide.top)
            Toast.makeText(this, "Không cọc tiền trước • Kiểm tra sản phẩm tại chỗ", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupAccordionRules() {
        binding.cardRuleProhibited.setOnClickListener {
            toggleAccordion(binding.layoutContentProhibited, binding.ivArrowProhibited)
        }

        binding.cardRuleCopyright.setOnClickListener {
            toggleAccordion(binding.layoutContentCopyright, binding.ivArrowCopyright)
        }

        binding.cardRuleFakeGoods.setOnClickListener {
            toggleAccordion(binding.layoutContentFakeGoods, binding.ivArrowFakeGoods)
        }

        binding.cardRuleSpamPrice.setOnClickListener {
            toggleAccordion(binding.layoutContentSpamPrice, binding.ivArrowSpamPrice)
        }
    }

    private fun setupAccordionFaq() {
        binding.cardFaqVerified.setOnClickListener {
            toggleAccordion(binding.layoutContentFaqVerified, binding.ivArrowFaqVerified)
        }

        binding.cardFaqBomOrder.setOnClickListener {
            toggleAccordion(binding.layoutContentFaqBomOrder, binding.ivArrowFaqBomOrder)
        }

        binding.cardFaqScam.setOnClickListener {
            toggleAccordion(binding.layoutContentFaqScam, binding.ivArrowFaqScam)
        }

        binding.cardFaqChangeLocation.setOnClickListener {
            toggleAccordion(binding.layoutContentFaqChangeLocation, binding.ivArrowFaqChangeLocation)
        }
    }

    private fun toggleAccordion(contentLayout: LinearLayout, arrowView: ImageView) {
        val willExpand = contentLayout.visibility != View.VISIBLE
        expandItem(contentLayout, arrowView, willExpand)
    }

    private fun expandItem(contentLayout: LinearLayout, arrowView: ImageView, expand: Boolean) {
        if (expand) {
            contentLayout.visibility = View.VISIBLE
            arrowView.setImageResource(R.drawable.ic_expand_less)
        } else {
            contentLayout.visibility = View.GONE
            arrowView.setImageResource(R.drawable.ic_expand_more)
        }
    }

    private fun setupSupportButtons() {
        // Nút Liên hệ hỗ trợ
        binding.btnContactSupport.setOnClickListener {
            val options = arrayOf(
                "📞 Hotline KTX Bách Khoa: 0236 3842 308",
                "💬 Zalo Hỗ trợ Sinh viên UniTrade",
                "✉️ Gửi Email: support.unitrade@dut.udn.vn"
            )
            AlertDialog.Builder(this)
                .setTitle("Liên hệ Ban Quản Trị & KTX")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:02363842308"))
                            startActivity(intent)
                        }
                        1 -> {
                            Toast.makeText(this, "Đang mở kết nối kênh hỗ trợ Zalo...", Toast.LENGTH_SHORT).show()
                        }
                        2 -> {
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support.unitrade@dut.udn.vn")
                                putExtra(Intent.EXTRA_SUBJECT, "[UniTrade] Yêu cầu hỗ trợ sinh viên")
                            }
                            try {
                                startActivity(emailIntent)
                            } catch (e: Exception) {
                                Toast.makeText(this, "Email: support.unitrade@dut.udn.vn", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                .setNegativeButton("Đóng", null)
                .show()
        }

        // Nút Báo lỗi ứng dụng
        binding.btnReportBug.setOnClickListener {
            val input = EditText(this).apply {
                hint = "Mô tả sự cố hoặc tính năng cần cải thiện..."
                minLines = 3
                setPadding(32, 24, 32, 24)
            }

            AlertDialog.Builder(this)
                .setTitle("Báo lỗi & Góp ý ứng dụng")
                .setMessage("Hãy cho Ban Quản Trị biết bạn gặp lỗi gì để đội ngũ kỹ thuật khắc phục sớm nhất.")
                .setView(input)
                .setPositiveButton("Gửi phản hồi") { _, _ ->
                    val text = input.text.toString().trim()
                    if (text.isNotEmpty()) {
                        lifecycleScope.launch {
                            EngagementRepository.submitBugReport(this@HelpAndCommunityGuidelinesActivity, text)
                            Toast.makeText(
                                this@HelpAndCommunityGuidelinesActivity,
                                "Cảm ơn bạn! Phản hồi đã được lưu vào hệ thống hỗ trợ.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(this, "Vui lòng nhập nội dung góp ý", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }
}

package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityCreateComboStep3Binding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemComboDetailRowBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

class CreateComboStep3Activity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateComboStep3Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCreateComboStep3Binding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindPreviewFromDraft()
        setupToolbar()
        setupHeroInteractions()
        setupBottomActions()
    }

    private fun bindPreviewFromDraft() {
        val draft = ProductRepository.currentComboDraft
        val count = draft.items.size.coerceAtLeast(2)
        binding.tvComboHeroTitle.text = draft.title.ifBlank { "Combo sinh viên UniTrade" }
        binding.tvComboHeroPrice.text = SecurityUtils.formatVnd(draft.comboPrice)
        binding.tvComboHeroRetailPrice.text = SecurityUtils.formatVnd(draft.estimatedRetailPrice)
        val savings = (draft.estimatedRetailPrice - draft.comboPrice).coerceAtLeast(0L)
        binding.tvPreviewComboBadge.text = "📦 Combo $count món"
        binding.tvPreviewSavingsBadge.text = "Tiết kiệm ${SecurityUtils.formatVnd(savings)}"
        binding.tvPreviewItemsHeading.text = "Bao gồm $count món trong gói"
        binding.tvPreviewDescription.text = draft.description.ifBlank {
            "Trọn bộ $count món đồ sinh viên còn sử dụng tốt, ưu tiên giao dịch trực tiếp trong khuôn viên trường."
        }
        binding.tvPreviewMeetupSpots.text = draft.meetingSpots.joinToString(", ")

        if (draft.items.isNotEmpty()) {
            val first = draft.items.first()
            DrawableResolver.bindImage(
                binding.ivComboHero,
                first.imageResName,
                first.imageUri,
                DrawableResolver.resolveDrawableId(this, first.imageResName)
            )
            // Keep heading row at index 0, replace static item rows at index >= 1
            while (binding.containerPreviewItemsList.childCount > 1) {
                binding.containerPreviewItemsList.removeViewAt(1)
            }
            for (item in draft.items) {
                val row = ItemComboDetailRowBinding.inflate(
                    LayoutInflater.from(this),
                    binding.containerPreviewItemsList,
                    false
                )
                DrawableResolver.bindImage(
                    row.ivComboItemThumb,
                    item.imageResName,
                    item.imageUri,
                    DrawableResolver.resolveDrawableId(this, item.imageResName)
                )
                row.tvComboItemTitle.text = item.itemTitle
                row.tvComboItemCondition.text = item.itemCondition
                row.tvComboItemSub.text = "Không bán lẻ"
                binding.containerPreviewItemsList.addView(row.root)
            }
        }

        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@CreateComboStep3Activity)
            if (user != null) {
                binding.tvPreviewMeetupSchool.text = user.university
            }
        }
    }

    private fun setupToolbar() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnSaveDraft.setOnClickListener {
            lifecycleScope.launch {
                val saved = ProductRepository.submitComboDraft(
                    this@CreateComboStep3Activity,
                    ProductRepository.currentComboDraft,
                    asDraft = true
                )
                ProductRepository.currentComboDraft = ProductRepository.currentComboDraft.copy(id = saved.id)
                Toast.makeText(this@CreateComboStep3Activity, "💾 Đã lưu nháp Combo vào tài khoản!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupHeroInteractions() {
        binding.cardComboHero.setOnClickListener {
            Toast.makeText(this, "🔍 Chế độ xem trước ảnh bìa combo", Toast.LENGTH_SHORT).show()
        }

        binding.layoutSellerAvatar.setOnClickListener {
            lifecycleScope.launch {
                val user = AuthRepository.getCurrentUser(this@CreateComboStep3Activity)
                Toast.makeText(
                    this@CreateComboStep3Activity,
                    "👤 ${user?.fullName ?: "Lê Minh Anh"} (${user?.ratingAvg ?: 4.8} ★)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupBottomActions() {
        binding.btnEditInfo.setOnClickListener { finish() }

        binding.btnSubmitCombo.setOnClickListener {
            binding.btnSubmitCombo.isEnabled = false
            lifecycleScope.launch {
                val created = ProductRepository.submitComboDraft(
                    this@CreateComboStep3Activity,
                    ProductRepository.currentComboDraft,
                    asDraft = false
                )
                CreateComboStep1Activity.instance?.finish()
                CreateComboStep2Activity.instance?.finish()
                val intent = Intent(this@CreateComboStep3Activity, ComboSubmittedSuccessActivity::class.java).apply {
                    putExtra(ComboSubmittedSuccessActivity.EXTRA_COMBO_ID, created.id)
                }
                startActivity(intent)
                finish()
            }
        }
    }

    private fun showSubmissionSuccessDialog() {
        AlertDialog.Builder(this)
            .setTitle("🎉 Đã gửi duyệt combo!")
            .setMessage("Bài đăng '${binding.tvComboHeroTitle.text}' đã được lưu vào hệ thống.")
            .setPositiveButton("Về trang chủ") { _, _ ->
                startActivity(Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                })
                finish()
            }
            .setNegativeButton("Quản lý bài đăng") { _, _ ->
                startActivity(Intent(this, MyListingsActivity::class.java))
                finish()
            }
            .show()
    }
}

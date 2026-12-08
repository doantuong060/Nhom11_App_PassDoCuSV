package vn.edu.ute.apppasscsinhvin_nhom11.ui.combo

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivityComboSubmittedSuccessBinding

class ComboSubmittedSuccessActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComboSubmittedSuccessBinding
    private var comboId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityComboSubmittedSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        comboId = intent.getStringExtra(EXTRA_COMBO_ID).orEmpty()
        bindComboSummary()
        setupButtons()
    }

    private fun bindComboSummary() {
        lifecycleScope.launch {
            val listing = comboId.takeIf { it.isNotBlank() }?.let {
                ProductRepository.getListingById(this@ComboSubmittedSuccessActivity, it)
            }
            val items = if (listing != null) {
                ProductRepository.getComboItems(this@ComboSubmittedSuccessActivity, listing.id)
            } else emptyList()
            val user = AuthRepository.getCurrentUser(this@ComboSubmittedSuccessActivity)

            if (listing != null) {
                val count = items.size.coerceAtLeast(ProductRepository.currentComboDraft.items.size)
                binding.tvSummaryTitle.text = "${listing.title} · $count món"
                binding.tvSummaryPrice.text = SecurityUtils.formatVnd(listing.price)
                val retail = listing.originalPrice ?: listing.price
                binding.tvSummaryRetailPrice.text = SecurityUtils.formatVnd(retail)
                val savings = (retail - listing.price).coerceAtLeast(0L)
                binding.tvComboSuccessSavingsBadge.text = "Tiết kiệm ${SecurityUtils.formatVnd(savings)}"
                binding.tvComboSuccessLocation.text = listing.meetingSpotsCsv.ifBlank { listing.hubName }
            }
            if (user != null) {
                binding.tvComboSuccessSchool.text = user.university
            }
        }
    }

    private fun setupButtons() {
        val openComboDetailAction = {
            val intent = Intent(this, ComboDetailActiveActivity::class.java).apply {
                if (comboId.isNotBlank()) putExtra(ComboDetailActiveActivity.EXTRA_COMBO_ID, comboId)
            }
            startActivity(intent)
        }

        binding.cardComboSummary.setOnClickListener { openComboDetailAction() }
        binding.btnViewMyCombo.setOnClickListener { openComboDetailAction() }

        binding.btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val intent = Intent(this@ComboSubmittedSuccessActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
                finish()
            }
        })
    }

    companion object {
        const val EXTRA_COMBO_ID = "extra_combo_id"
    }
}

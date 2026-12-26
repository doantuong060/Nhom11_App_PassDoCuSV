package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ActivitySearchBinding
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.ItemRecentSearchBinding

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding

    private val recentSearches = mutableListOf<String>()

    private val campusTrends = listOf(
        Pair("#1", "Giáo trình Kinh Tế Lượng"),
        Pair("#2", "Bình giữ nhiệt Lock&Lock"),
        Pair("#3", "Áo khoác đồng phục BK"),
        Pair("#4", "Đèn bàn LED học bài"),
        Pair("#5", "Quạt tích điện KTX"),
        Pair("#6", "Sạc dự phòng 20000mAh")
    )

    private val quickCategories = listOf(
        "books" to "📚 Sách & Giáo trình",
        "tools" to "📐 Dụng cụ học tập",
        "electronics" to "🎧 Đồ điện tử",
        "dorm" to "🍳 Đồ phòng trọ / KTX",
        "fashion" to "👕 Quần áo / Đồng phục",
        "vehicles" to "🚲 Xe đạp / Phụ kiện"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupSearchInput()
        loadRecentSearchesFromDb()
        setupCampusTrends()
        setupQuickCategories()
        setupClickEvents()
    }

    override fun onResume() {
        super.onResume()
        loadRecentSearchesFromDb()
    }

    private fun loadRecentSearchesFromDb() {
        lifecycleScope.launch {
            val saved = EngagementRepository.getRecentSearches(this@SearchActivity)
            recentSearches.clear()
            recentSearches.addAll(saved.map { it.query })
            setupRecentSearches()
        }
    }

    private fun setupSearchInput() {
        binding.etSearchQuery.requestFocus()
        binding.etSearchQuery.postDelayed({
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(binding.etSearchQuery, InputMethodManager.SHOW_IMPLICIT)
        }, 200)

        binding.etSearchQuery.addTextChangedListener { text ->
            binding.btnClearSearch.visibility = if (text.isNullOrEmpty()) View.GONE else View.VISIBLE
        }

        binding.btnClearSearch.setOnClickListener {
            binding.etSearchQuery.text.clear()
        }

        binding.etSearchQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearchQuery.text.toString().trim()
                if (query.isNotEmpty()) {
                    performSearch(query)
                }
                true
            } else {
                false
            }
        }
    }

    private fun setupRecentSearches() {
        binding.containerRecentList.removeAllViews()

        if (recentSearches.isEmpty()) {
            binding.layoutRecentSection.visibility = View.GONE
            return
        }

        binding.layoutRecentSection.visibility = View.VISIBLE
        for (keyword in recentSearches) {
            val itemBinding = ItemRecentSearchBinding.inflate(
                LayoutInflater.from(this),
                binding.containerRecentList,
                false
            )
            itemBinding.tvKeyword.text = keyword
            itemBinding.root.setOnClickListener {
                performSearch(keyword)
            }
            itemBinding.btnRemoveKeyword.setOnClickListener {
                recentSearches.remove(keyword)
                setupRecentSearches()
                lifecycleScope.launch {
                    EngagementRepository.removeSearchQuery(this@SearchActivity, keyword)
                }
            }
            binding.containerRecentList.addView(itemBinding.root)
        }
    }

    private fun setupCampusTrends() {
        binding.chipGroupTrends.removeAllViews()
        for ((rank, keyword) in campusTrends) {
            val chip = Chip(this).apply {
                text = "$rank $keyword"
                isCheckable = false
                isClickable = true
                setChipBackgroundColorResource(R.color.surface_variant)
                setTextColor(getColor(R.color.text_primary))
                setOnClickListener {
                    performSearch(keyword)
                }
            }
            binding.chipGroupTrends.addView(chip)
        }
    }

    private fun setupQuickCategories() {
        binding.containerQuickCategories.removeAllViews()
        for ((categoryId, label) in quickCategories) {
            val chip = Chip(this).apply {
                text = label
                isCheckable = false
                isClickable = true
                setChipBackgroundColorResource(R.color.surface)
                setChipStrokeColorResource(R.color.outline)
                chipStrokeWidth = 2f
                setTextColor(getColor(R.color.text_secondary))
                setOnClickListener {
                    performCategorySearch(categoryId)
                }
            }
            binding.containerQuickCategories.addView(chip)
        }
    }

    private fun setupClickEvents() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnClearAllRecent.setOnClickListener {
            recentSearches.clear()
            setupRecentSearches()
            lifecycleScope.launch {
                EngagementRepository.clearSearchHistory(this@SearchActivity)
            }
            Toast.makeText(this, "Đã xóa toàn bộ lịch sử tìm kiếm", Toast.LENGTH_SHORT).show()
        }

        binding.btnOpenFilter.setOnClickListener {
            val currentQuery = binding.etSearchQuery.text.toString().trim()
            val filterBottomSheet = FilterBottomSheetFragment.newInstance(query = currentQuery)
            filterBottomSheet.onFilterAppliedWithCategory = { price, cond, campus, categoryId, verified ->
                val intent = Intent(this, SearchResultsActivity::class.java).apply {
                    putExtra(SearchResultsActivity.EXTRA_QUERY, currentQuery)
                    price?.let { putExtra(SearchResultsActivity.EXTRA_PRICE, it) }
                    cond?.let { putExtra(SearchResultsActivity.EXTRA_CONDITION, it) }
                    campus?.let { putExtra(SearchResultsActivity.EXTRA_CAMPUS, it) }
                    categoryId?.let { putExtra(SearchResultsActivity.EXTRA_CATEGORY_ID, it) }
                    putExtra(SearchResultsActivity.EXTRA_VERIFIED_ONLY, verified)
                }
                startActivity(intent)
            }
            filterBottomSheet.show(supportFragmentManager, "FilterBottomSheet")
        }
    }

    private fun performCategorySearch(categoryId: String) {
        val intent = Intent(this, SearchResultsActivity::class.java).apply {
            putExtra(SearchResultsActivity.EXTRA_QUERY, "")
            putExtra(SearchResultsActivity.EXTRA_CATEGORY_ID, categoryId)
        }
        startActivity(intent)
    }

    private fun performSearch(query: String) {
        val clean = query.trim()
        if (clean.isNotEmpty()) {
            recentSearches.removeAll { it.equals(clean, ignoreCase = true) }
            recentSearches.add(0, clean)
            lifecycleScope.launch {
                EngagementRepository.saveSearchQuery(this@SearchActivity, clean)
            }
        }
        val intent = Intent(this, SearchResultsActivity::class.java).apply {
            putExtra(SearchResultsActivity.EXTRA_QUERY, clean)
        }
        startActivity(intent)
    }
}
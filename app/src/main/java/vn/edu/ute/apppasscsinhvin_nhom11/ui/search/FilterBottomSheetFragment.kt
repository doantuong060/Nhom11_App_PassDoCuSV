package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BottomSheetFilterBinding

class FilterBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFilterBinding? = null
    private val binding get() = _binding!!

    var onFilterApplied: ((priceRange: String?, condition: String?, campus: String?, verifiedOnly: Boolean) -> Unit)? = null
    var onFilterAppliedWithCategory: ((priceRange: String?, condition: String?, campus: String?, categoryId: String?, verifiedOnly: Boolean) -> Unit)? = null

    private var initialPrice: String? = null
    private var initialCondition: String? = null
    private var initialCampus: String? = null
    private var initialCategoryId: String? = null
    private var initialQuery: String? = null
    private var initialVerified: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        when (initialCategoryId) {
            "books" -> binding.chipCatBooks.isChecked = true
            "tools" -> binding.chipCatTools.isChecked = true
            "electronics" -> binding.chipCatElectronics.isChecked = true
            "dorm" -> binding.chipCatDorm.isChecked = true
            "fashion" -> binding.chipCatFashion.isChecked = true
            "vehicles" -> binding.chipCatVehicles.isChecked = true
            else -> binding.chipCatAll.isChecked = true
        }

        initialPrice?.let { p ->
            when {
                p.contains("Dưới", true) || p.contains("< 50", true) -> binding.chipPriceUnder50.isChecked = true
                p.contains("50k – 200k", true) || p.contains("50k - 200k", true) -> binding.chipPrice50to200.isChecked = true
                p.contains("200k – 500k", true) || p.contains("200k - 500k", true) -> binding.chipPrice200to500.isChecked = true
                p.contains("50k – 500k", true) || p.contains("50k - 500k", true) -> binding.chipPrice50to200.isChecked = true
                p.contains("0đ", true) || p.contains("Tặng", true) -> binding.chipPriceFree.isChecked = true
                else -> binding.chipPriceAll.isChecked = true
            }
        }

        initialCondition?.let { c ->
            when {
                c.contains("Như mới", true) -> binding.chipCondLikeNew.isChecked = true
                c.contains("Tốt", true) -> binding.chipCondGood.isChecked = true
                c.contains("Khá", true) -> binding.chipCondFair.isChecked = true
                else -> binding.chipCondAll.isChecked = true
            }
        }

        initialCampus?.let { cp ->
            when {
                cp.contains("Khu A", true) -> binding.chipCampusKtxA.isChecked = true
                cp.contains("Khu B", true) -> binding.chipCampusKhuB.isChecked = true
                cp.contains("Thư viện", true) -> binding.chipCampusCentral.isChecked = true
                else -> binding.chipCampusAll.isChecked = true
            }
        }

        binding.switchVerifiedOnly.isChecked = initialVerified

        binding.btnCloseFilter.setOnClickListener {
            dismiss()
        }

        binding.btnResetFilter.setOnClickListener {
            binding.chipCatAll.isChecked = true
            binding.chipCampusAll.isChecked = true
            binding.chipPriceAll.isChecked = true
            binding.chipCondAll.isChecked = true
            binding.switchVerifiedOnly.isChecked = false
            binding.switchNearKtx.isChecked = false
            updateLiveMatchCount()
            Toast.makeText(requireContext(), "Đã thiết lập lại bộ lọc", Toast.LENGTH_SHORT).show()
        }

        val refreshListener = { _: Any?, _: Any? -> updateLiveMatchCount() }
        binding.chipGroupCategory.setOnCheckedStateChangeListener(refreshListener)
        binding.chipGroupCampus.setOnCheckedStateChangeListener(refreshListener)
        binding.chipGroupPrice.setOnCheckedStateChangeListener(refreshListener)
        binding.chipGroupCondition.setOnCheckedStateChangeListener(refreshListener)
        binding.switchVerifiedOnly.setOnCheckedChangeListener { _, _ -> updateLiveMatchCount() }
        binding.switchNearKtx.setOnCheckedChangeListener { _, _ -> updateLiveMatchCount() }

        updateLiveMatchCount()

        binding.btnApplyFilter.setOnClickListener {
            val (selectedPrice, selectedCondition, selectedCampus, selectedCategoryId, verifiedOnly) = currentSelection()
            dismiss()
            if (onFilterAppliedWithCategory != null) {
                onFilterAppliedWithCategory?.invoke(selectedPrice, selectedCondition, selectedCampus, selectedCategoryId, verifiedOnly)
            } else {
                onFilterApplied?.invoke(selectedPrice, selectedCondition, selectedCampus, verifiedOnly)
            }
        }
    }

    private data class FilterSelection(
        val price: String?,
        val condition: String?,
        val campus: String?,
        val categoryId: String?,
        val verifiedOnly: Boolean
    )

    private fun currentSelection(): FilterSelection {
        val selectedCategoryId = when {
            binding.chipCatBooks.isChecked -> "books"
            binding.chipCatTools.isChecked -> "tools"
            binding.chipCatElectronics.isChecked -> "electronics"
            binding.chipCatDorm.isChecked -> "dorm"
            binding.chipCatFashion.isChecked -> "fashion"
            binding.chipCatVehicles.isChecked -> "vehicles"
            else -> null
        }

        var selectedCampus = when {
            binding.chipCampusKtxA.isChecked -> "KTX Khu A"
            binding.chipCampusKhuB.isChecked -> "Khu B"
            binding.chipCampusCentral.isChecked -> "Thư viện"
            else -> null
        }
        if (binding.switchNearKtx.isChecked && selectedCampus == null) {
            selectedCampus = "KTX"
        }

        val selectedPrice = when {
            binding.chipPriceUnder50.isChecked -> "< 50k"
            binding.chipPrice50to200.isChecked -> "50k – 200k"
            binding.chipPrice200to500.isChecked -> "200k – 500k"
            binding.chipPriceFree.isChecked -> "Tặng 0đ"
            else -> null
        }

        val selectedCondition = when {
            binding.chipCondLikeNew.isChecked -> "Như mới"
            binding.chipCondGood.isChecked -> "Tốt"
            binding.chipCondFair.isChecked -> "Khá"
            else -> null
        }

        val verifiedOnly = binding.switchVerifiedOnly.isChecked
        return FilterSelection(selectedPrice, selectedCondition, selectedCampus, selectedCategoryId, verifiedOnly)
    }

    private fun updateLiveMatchCount() {
        val sel = currentSelection()
        viewLifecycleOwner.lifecycleScope.launch {
            val ctx = context ?: return@launch
            val matches = ProductRepository.searchProductsFromDb(
                context = ctx,
                query = initialQuery,
                priceRange = sel.price,
                condition = sel.condition,
                campus = sel.campus,
                categoryId = sel.categoryId,
                verifiedOnly = sel.verifiedOnly
            )
            if (_binding != null) {
                binding.btnApplyFilter.text = "Áp dụng bộ lọc (${matches.size} kết quả)"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(
            price: String? = null,
            condition: String? = null,
            campus: String? = null,
            verified: Boolean = false,
            categoryId: String? = null,
            query: String? = null
        ) = FilterBottomSheetFragment().apply {
            initialPrice = price
            initialCondition = condition
            initialCampus = campus
            initialVerified = verified
            initialCategoryId = categoryId
            initialQuery = query
        }
    }
}
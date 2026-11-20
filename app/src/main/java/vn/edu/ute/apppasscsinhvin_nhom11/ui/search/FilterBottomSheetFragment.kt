package vn.edu.ute.apppasscsinhvin_nhom11.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BottomSheetFilterBinding

class FilterBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetFilterBinding? = null
    private val binding get() = _binding!!

    var onFilterApplied: ((priceRange: String, condition: String, campus: String) -> Unit)? = null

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

        binding.btnCloseFilter.setOnClickListener {
            dismiss()
        }

        binding.btnResetFilter.setOnClickListener {
            binding.chipCampusAll.isChecked = true
            binding.chipPriceAll.isChecked = true
            binding.chipCondAll.isChecked = true
            binding.switchVerifiedOnly.isChecked = false
            binding.switchNearKtx.isChecked = false
            Toast.makeText(requireContext(), "Đã thiết lập lại bộ lọc", Toast.LENGTH_SHORT).show()
        }

        binding.btnApplyFilter.setOnClickListener {
            dismiss()
            onFilterApplied?.invoke("50k – 500k", "Tốt", "KTX Khu A")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = FilterBottomSheetFragment()
    }
}

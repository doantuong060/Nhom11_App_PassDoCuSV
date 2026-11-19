package vn.edu.ute.apppasscsinhvin_nhom11.ui.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BottomSheetChoosePostTypeBinding

/**
 * BottomSheetDialogFragment - Bảng chọn hình thức đăng tin (Figma Frame 159:375)
 * Cho phép người dùng lựa chọn:
 * 1. Đăng một món (Phổ biến)
 * 2. Tạo combo (Mới · Thanh lý nhanh)
 * 3. Đăng nhu cầu cần mua (Tìm đồ nhanh)
 */
class ChoosePostTypeBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetChoosePostTypeBinding? = null
    private val binding get() = _binding!!

    var onPostSingleSelected: (() -> Unit)? = null
    var onPostComboSelected: (() -> Unit)? = null
    var onPostBuyerRequestSelected: (() -> Unit)? = null

    override fun getTheme(): Int = R.style.CustomBottomSheetDialogTheme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetChoosePostTypeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Đóng BottomSheet
        binding.btnClose.setOnClickListener {
            dismiss()
        }

        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        // 1. Lựa chọn: Đăng một món
        binding.cardPostSingle.setOnClickListener {
            dismiss()
            onPostSingleSelected?.invoke()
        }

        // 2. Lựa chọn: Tạo combo
        binding.cardPostCombo.setOnClickListener {
            dismiss()
            if (onPostComboSelected != null) {
                onPostComboSelected?.invoke()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Đang mở tính năng Tạo Combo đồ cũ...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // 3. Lựa chọn: Đăng nhu cầu cần mua
        binding.cardPostBuyerRequest.setOnClickListener {
            dismiss()
            if (onPostBuyerRequestSelected != null) {
                onPostBuyerRequestSelected?.invoke()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Đang mở tính năng Đăng nhu cầu cần mua...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ChoosePostTypeBottomSheet"

        fun newInstance(): ChoosePostTypeBottomSheetFragment {
            return ChoosePostTypeBottomSheetFragment()
        }
    }
}

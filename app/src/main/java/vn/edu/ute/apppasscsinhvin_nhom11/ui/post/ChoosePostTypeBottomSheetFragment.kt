package vn.edu.ute.apppasscsinhvin_nhom11.ui.post

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.BottomSheetChoosePostTypeBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminStudentApprovalActivity

/**
 * BottomSheetDialogFragment - Bảng chọn hình thức đăng tin (Figma Frame 159:375)
 * Hỗ trợ 2 trạng thái:
 * - Đã xác minh (Verified): Mở toàn quyền đăng món & tạo combo.
 * - Chưa xác minh (Unverified): Khóa đăng món/tạo combo, hiển thị banner kích hoạt xác minh sinh viên,
 *   nhưng vẫn cho phép đăng nhu cầu tìm mua đồ cũ.
 */
class ChoosePostTypeBottomSheetFragment : BottomSheetDialogFragment() {

    private var _binding: BottomSheetChoosePostTypeBinding? = null
    private val binding get() = _binding!!

    // Mặc định true (khớp 100% với giao diện đã xác minh trong Ảnh 1)
    private var isVerified: Boolean = true

    var onPostSingleSelected: (() -> Unit)? = null
    var onPostComboSelected: (() -> Unit)? = null
    var onPostBuyerRequestSelected: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isVerified = arguments?.getBoolean(ARG_IS_VERIFIED) ?: true
    }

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

        renderVerificationState(isVerified)

        viewLifecycleOwner.lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(requireContext())
            val dbVerified = user?.verificationStatus == "VERIFIED"
            isVerified = dbVerified
            if (_binding != null) {
                renderVerificationState(dbVerified)
            }
        }

        // Nút Đóng 'X'
        binding.btnClose.setOnClickListener {
            dismiss()
        }

        // Nút Hủy
        binding.btnCancel.setOnClickListener {
            dismiss()
        }

        // Nút Xác minh ngay trong Banner -> Mở màn hình Xác minh sinh viên
        binding.btnVerifyNow.setOnClickListener {
            dismiss()
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java)
            startActivity(intent)
        }

        // Banner click cũng hỗ trợ mở xác minh
        binding.bannerVerification.setOnClickListener {
            dismiss()
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java)
            startActivity(intent)
        }

        // 1. Tùy chọn: Đăng một món
        binding.cardPostSingle.setOnClickListener {
            if (!isVerified) {
                Toast.makeText(requireContext(), "Vui lòng xác minh thẻ sinh viên để đăng bán món đồ!", Toast.LENGTH_SHORT).show()
                dismiss()
                startActivity(Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java))
                return@setOnClickListener
            }
            dismiss()
            onPostSingleSelected?.invoke()
        }

        // 2. Tùy chọn: Tạo combo (Mở trực tiếp màn hình Tạo Combo Bước 1)
        binding.cardPostCombo.setOnClickListener {
            if (!isVerified) {
                Toast.makeText(requireContext(), "Vui lòng xác minh thẻ sinh viên để tạo combo thanh lý!", Toast.LENGTH_SHORT).show()
                dismiss()
                startActivity(Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity::class.java))
                return@setOnClickListener
            }
            dismiss()
            if (onPostComboSelected != null) {
                onPostComboSelected?.invoke()
            } else {
                val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.combo.CreateComboStep1Activity::class.java)
                startActivity(intent)
            }
        }

        // 3. Tùy chọn: Đăng nhu cầu cần mua (Luôn khả dụng kể cả chưa xác minh)
        binding.cardPostBuyerRequest.setOnClickListener {
            dismiss()
            if (onPostBuyerRequestSelected != null) {
                onPostBuyerRequestSelected?.invoke()
            } else {
                val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.PostBuyDemandActivity::class.java)
                startActivity(intent)
            }
        }
    }

    private fun renderVerificationState(verified: Boolean) {
        if (verified) {
            // === TRẠNG THÁI: ĐÃ XÁC MINH ===
            binding.bannerVerification.visibility = View.GONE

            // Card 1: Đăng một món (Active)
            binding.ivLockSingle.visibility = View.GONE
            binding.tvBadgeSingle.text = "Phổ biến"
            binding.tvBadgeSingle.setTextColor(Color.parseColor("#16A34A"))
            binding.layoutBadgeSingle.setBackgroundResource(R.drawable.bg_badge_popular)
            binding.layoutIconSingle.setBackgroundResource(R.drawable.bg_icon_post_single)
            binding.ivIconSingle.clearColorFilter()
            binding.ivChevronSingle.visibility = View.VISIBLE
            binding.tvDescSingle.text = "Dành cho một món đồ cũ, giáo trình hoặc phụ kiện cá nhân."

            // Card 2: Tạo combo (Active)
            binding.ivLockCombo.visibility = View.GONE
            binding.tvBadgeCombo.text = "Mới · Thanh lý nhanh"
            binding.tvBadgeCombo.setTextColor(Color.parseColor("#C2410C"))
            binding.layoutBadgeCombo.setBackgroundResource(R.drawable.bg_badge_combo)
            binding.layoutIconCombo.setBackgroundResource(R.drawable.bg_icon_post_combo)
            binding.ivIconCombo.clearColorFilter()
            binding.ivChevronCombo.visibility = View.VISIBLE
            binding.tvDescCombo.text = "Gom từ 2 đến 10 món bán chung một giá ưu đãi, thanh lý nhanh."
        } else {
            // === TRẠNG THÁI: CHƯA XÁC MINH (Khớp 100% Figma) ===
            binding.bannerVerification.visibility = View.VISIBLE

            // Card 1: Đăng một món (Khóa cần xác minh)
            binding.ivLockSingle.visibility = View.VISIBLE
            binding.tvBadgeSingle.text = "Cần xác minh"
            binding.tvBadgeSingle.setTextColor(Color.parseColor("#64748B"))
            binding.layoutBadgeSingle.setBackgroundResource(R.drawable.bg_badge_locked)
            binding.layoutIconSingle.setBackgroundResource(R.drawable.bg_icon_post_locked)
            binding.ivIconSingle.setColorFilter(Color.parseColor("#94A3B8"))
            binding.ivChevronSingle.visibility = View.GONE
            binding.tvDescSingle.text = "Đăng bán lẻ sách vở, giáo trình hoặc đồ dùng cá nhân."

            // Card 2: Tạo combo (Khóa cần xác minh)
            binding.ivLockCombo.visibility = View.VISIBLE
            binding.tvBadgeCombo.text = "Cần xác minh"
            binding.tvBadgeCombo.setTextColor(Color.parseColor("#64748B"))
            binding.layoutBadgeCombo.setBackgroundResource(R.drawable.bg_badge_locked)
            binding.layoutIconCombo.setBackgroundResource(R.drawable.bg_icon_post_locked)
            binding.ivIconCombo.setColorFilter(Color.parseColor("#94A3B8"))
            binding.ivChevronCombo.visibility = View.GONE
            binding.tvDescCombo.text = "Gom nhiều món bán một lần chung ưu đãi, thanh lý nhanh."
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "ChoosePostTypeBottomSheet"
        private const val ARG_IS_VERIFIED = "arg_is_verified"

        fun newInstance(isVerified: Boolean = true): ChoosePostTypeBottomSheetFragment {
            val fragment = ChoosePostTypeBottomSheetFragment()
            val args = Bundle().apply {
                putBoolean(ARG_IS_VERIFIED, isVerified)
            }
            fragment.arguments = args
            return fragment
        }
    }
}

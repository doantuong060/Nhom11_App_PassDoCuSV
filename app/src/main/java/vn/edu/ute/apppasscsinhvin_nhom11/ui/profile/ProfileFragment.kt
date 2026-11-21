package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentProfileBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminStudentApprovalActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.help.HelpAndCommunityGuidelinesActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadUserProfile()
            Toast.makeText(requireContext(), "✓ Đã cập nhật hồ sơ cá nhân", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserProfile()
        updateFavoriteCount()

        // Quản lý bài đăng của tôi
        binding.menuMyListings.setOnClickListener {
            val intent = Intent(requireContext(), MyListingsActivity::class.java)
            startActivity(intent)
        }

        // Sản phẩm yêu thích -> Chuyển sang tab Yêu thích
        binding.menuFavorites.setOnClickListener {
            (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_favorites
        }

        // Nhu cầu & Combo của tôi -> Mở ComboAndDemandsActivity
        binding.menuDemandsAndCombos.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity::class.java)
            startActivity(intent)
        }

        // Thông tin trường & xác minh -> Mở Thẻ sinh viên Đã xác minh chính thức
        binding.menuUniversityVerification.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerifiedSuccessActivity::class.java)
            startActivity(intent)
        }
        binding.menuUniversityVerification.setOnLongClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationRejectedActivity::class.java)
            startActivity(intent)
            true
        }

        // Đổi ảnh đại diện
        binding.btnChangeAvatar.setOnClickListener {
            val intent = Intent(requireContext(), EditStudentProfileActivity::class.java)
            editProfileLauncher.launch(intent)
        }

        // Chỉnh sửa thông tin sinh viên / hồ sơ
        binding.btnEditProfileName.setOnClickListener {
            val intent = Intent(requireContext(), EditStudentProfileActivity::class.java)
            editProfileLauncher.launch(intent)
        }
        binding.menuEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditStudentProfileActivity::class.java)
            editProfileLauncher.launch(intent)
        }

        // Đánh giá của tôi (từ Menu hoặc từ Bento Rating)
        val openReviews = View.OnClickListener {
            val intent = Intent(requireContext(), MyReviewsActivity::class.java)
            startActivity(intent)
        }
        binding.menuReviews.setOnClickListener(openReviews)
        binding.cardBentoRating.setOnClickListener(openReviews)
        binding.cardBentoFeedback.setOnClickListener(openReviews)

        // Bento Listings -> MyListingsActivity
        binding.cardBentoListings.setOnClickListener {
            startActivity(Intent(requireContext(), MyListingsActivity::class.java))
        }

        // Bento Response Time -> Toast
        binding.cardBentoResponse.setOnClickListener {
            Toast.makeText(requireContext(), "Tốc độ phản hồi trung bình: ~5 phút (Rất nhanh)", Toast.LENGTH_SHORT).show()
        }

        // Đổi địa chỉ giao dịch ưu tiên
        val savedPref = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val currentAddress = savedPref.getString("preferred_address", "KTX Bách Khoa") ?: "KTX Bách Khoa"
        binding.tvProfilePreferredAddress.text = currentAddress

        binding.menuAddressDorm.setOnClickListener {
            showPreferredAddressDialog()
        }

        // Đổi mật khẩu & bảo mật
        binding.menuSecurity.setOnClickListener {
            val intent = Intent(requireContext(), AccountSecurityActivity::class.java)
            startActivity(intent)
        }

        // Trợ giúp & quy tắc cộng đồng
        binding.menuAppointments.setOnClickListener {
            val intent = Intent(requireContext(), HelpAndCommunityGuidelinesActivity::class.java)
            startActivity(intent)
        }

        // Cài đặt -> Mở cài đặt tài khoản bảo mật
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(requireContext(), AccountSecurityActivity::class.java))
        }

        // Đăng xuất
        binding.menuLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Đã đăng xuất tài khoản thành công", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun showPreferredAddressDialog() {
        val addresses = arrayOf(
            "KTX Bách Khoa (497 Hòa Hảo, Q.10)",
            "KTX Khu A – ĐHQG TP.HCM (Sảnh D5 - D6)",
            "KTX Khu B – ĐHQG TP.HCM (Sảnh BA1 - BA2)",
            "Thư viện Trung tâm ĐHQG TP.HCM",
            "Trường ĐH Sư phạm Kỹ thuật (Số 1 Võ Văn Ngân, Thủ Đức)",
            "Trường ĐH Khoa học Tự nhiên (Linh Trung, Thủ Đức)",
            "Nhà Văn hóa Sinh viên ĐHQG (Khu đô thị ĐHQG)",
            "Nhập địa chỉ / KTX khác..."
        )

        val prefs = requireContext().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val current = prefs.getString("preferred_address", "KTX Bách Khoa") ?: "KTX Bách Khoa"
        var selectedIdx = addresses.indexOfFirst { it.startsWith(current) || current.startsWith(it) }
        if (selectedIdx < 0) selectedIdx = 0

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Chọn địa chỉ giao dịch ưu tiên")
            .setSingleChoiceItems(addresses, selectedIdx) { dialog, which ->
                if (which == addresses.size - 1) {
                    dialog.dismiss()
                    showCustomAddressInputDialog()
                } else {
                    val chosen = addresses[which]
                    savePreferredAddress(chosen)
                    dialog.dismiss()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showCustomAddressInputDialog() {
        val input = android.widget.EditText(requireContext()).apply {
            hint = "Ví dụ: Phòng 304, KTX Khu B, Tòa B3..."
            setPadding(48, 32, 48, 32)
        }
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Nhập địa chỉ giao dịch ưu tiên")
            .setView(input)
            .setPositiveButton("Lưu") { _, _ ->
                val custom = input.text.toString().trim()
                if (custom.isNotEmpty()) {
                    savePreferredAddress(custom)
                } else {
                    Toast.makeText(requireContext(), "Địa chỉ không được để trống", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun loadUserProfile() {
        val ctx = context ?: return
        val name = UserProfileManager.getFullName(ctx)
        val faculty = UserProfileManager.getFaculty(ctx)
        val batch = UserProfileManager.getBatch(ctx)
        val address = UserProfileManager.getPreferredAddress(ctx)

        binding.tvProfileName.text = name
        val shortBatch = batch.split(" ").firstOrNull() ?: batch
        binding.tvProfileFaculty.text = "$faculty • $shortBatch"
        binding.tvProfilePreferredAddress.text = address
    }

    private fun savePreferredAddress(address: String) {
        val ctx = requireContext()
        UserProfileManager.savePreferredAddress(ctx, address)
        binding.tvProfilePreferredAddress.text = address
        Toast.makeText(ctx, "✓ Đã cập nhật địa chỉ giao dịch ưu tiên: $address", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
        updateFavoriteCount()
    }

    private fun updateFavoriteCount() {
        val count = vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager.getFavoriteCount()
        binding.tvFavoriteCountSubtitle.text = "$count món đang lưu"
        binding.tvProfileFavCountBadge.text = "$count món"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ProfileFragment()
    }
}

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
            val updatedName = result.data?.getStringExtra("UPDATED_NAME")
            if (!updatedName.isNullOrEmpty()) {
                binding.tvProfileName.text = updatedName
            }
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

        // Địa chỉ KTX
        binding.menuAddressDorm.setOnClickListener {
            Toast.makeText(requireContext(), "Địa chỉ giao dịch ưu tiên: KTX Bách Khoa", Toast.LENGTH_SHORT).show()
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

    override fun onResume() {
        super.onResume()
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

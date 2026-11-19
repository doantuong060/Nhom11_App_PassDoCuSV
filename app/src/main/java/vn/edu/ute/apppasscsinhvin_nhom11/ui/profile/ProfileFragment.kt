package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentProfileBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminStudentApprovalActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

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

        // Quản lý bài đăng của tôi
        binding.menuMyListings.setOnClickListener {
            val intent = Intent(requireContext(), MyListingsActivity::class.java)
            startActivity(intent)
        }

        // Sản phẩm yêu thích -> Chuyển sang tab Yêu thích
        binding.menuFavorites.setOnClickListener {
            (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_favorites
        }

        // Thông tin trường & xác minh -> Mở Thẻ sinh viên Đã xác minh chính thức
        binding.menuUniversityVerification.setOnClickListener {
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerifiedSuccessActivity::class.java)
            startActivity(intent)
        }

        // Đổi ảnh đại diện
        binding.btnChangeAvatar.setOnClickListener {
            Toast.makeText(requireContext(), "Mở thư viện ảnh để đổi ảnh đại diện", Toast.LENGTH_SHORT).show()
        }

        // Chỉnh sửa tên / hồ sơ
        binding.btnEditProfileName.setOnClickListener {
            Toast.makeText(requireContext(), "Chỉnh sửa tên hiển thị: Lê Minh Anh", Toast.LENGTH_SHORT).show()
        }
        binding.menuEditProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Chỉnh sửa thông tin cá nhân", Toast.LENGTH_SHORT).show()
        }

        // Đánh giá
        binding.menuReviews.setOnClickListener {
            Toast.makeText(requireContext(), "Xem 24 lượt đánh giá uy tín (4.8 ★)", Toast.LENGTH_SHORT).show()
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

        // Trợ giúp & quy tắc
        binding.menuAppointments.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Trợ giúp & Quy tắc cộng đồng UniTrade", Toast.LENGTH_SHORT).show()
        }

        // Cài đặt
        binding.btnSettings.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Cài đặt ứng dụng", Toast.LENGTH_SHORT).show()
        }

        // Đăng xuất
        binding.menuLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Đã đăng xuất tài khoản thành công", Toast.LENGTH_SHORT).show()
            val intent = Intent(requireContext(), vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ProfileFragment()
    }
}

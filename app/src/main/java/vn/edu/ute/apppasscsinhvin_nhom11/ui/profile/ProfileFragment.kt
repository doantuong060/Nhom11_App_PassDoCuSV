package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentProfileBinding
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

        binding.menuMyListings.setOnClickListener {
            val intent = Intent(requireContext(), MyListingsActivity::class.java)
            startActivity(intent)
        }

        binding.menuAppointments.setOnClickListener {
            Toast.makeText(requireContext(), "Mở danh sách Lịch hẹn giao dịch campus", Toast.LENGTH_SHORT).show()
        }

        binding.menuReviews.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Đánh giá & Nhận xét uy tín", Toast.LENGTH_SHORT).show()
        }

        binding.menuSecurity.setOnClickListener {
            Toast.makeText(requireContext(), "Mở Đổi mật khẩu & Bảo mật tài khoản", Toast.LENGTH_SHORT).show()
        }

        binding.menuLogout.setOnClickListener {
            Toast.makeText(requireContext(), "Đăng xuất tài khoản thành công", Toast.LENGTH_SHORT).show()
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

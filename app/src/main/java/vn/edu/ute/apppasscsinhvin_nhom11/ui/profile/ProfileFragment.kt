package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.MainActivity
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentProfileBinding
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.LoginActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerificationRejectedActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.StudentVerifiedSuccessActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.auth.VerificationPendingStatusActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.demand.ComboAndDemandsActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.help.HelpAndCommunityGuidelinesActivity
import vn.edu.ute.apppasscsinhvin_nhom11.ui.listings.MyListingsActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private var currentVerificationStatus: String = "VERIFIED"
    private var currentPreferredAddress: String = "KTX Bách Khoa"
    private var currentResponseSpeed: String = "~5 phút"

    private val editProfileLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadUserProfileFromDb()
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

        loadUserProfileFromDb()

        binding.menuMyListings.setOnClickListener {
            startActivity(Intent(requireContext(), MyListingsActivity::class.java))
        }

        binding.menuFavorites.setOnClickListener {
            (activity as? MainActivity)?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.nav_favorites
        }

        binding.menuDemandsAndCombos.setOnClickListener {
            startActivity(Intent(requireContext(), ComboAndDemandsActivity::class.java))
        }

        binding.menuUniversityVerification.setOnClickListener {
            val target = when (currentVerificationStatus) {
                "VERIFIED" -> StudentVerifiedSuccessActivity::class.java
                "PENDING" -> VerificationPendingStatusActivity::class.java
                "REJECTED" -> StudentVerificationRejectedActivity::class.java
                else -> StudentVerificationActivity::class.java
            }
            startActivity(Intent(requireContext(), target))
        }

        binding.menuUniversityVerification.setOnLongClickListener {
            startActivity(Intent(requireContext(), StudentVerificationRejectedActivity::class.java))
            true
        }

        binding.btnChangeAvatar.setOnClickListener {
            editProfileLauncher.launch(Intent(requireContext(), EditStudentProfileActivity::class.java))
        }
        binding.btnEditProfileName.setOnClickListener {
            editProfileLauncher.launch(Intent(requireContext(), EditStudentProfileActivity::class.java))
        }
        binding.menuEditProfile.setOnClickListener {
            editProfileLauncher.launch(Intent(requireContext(), EditStudentProfileActivity::class.java))
        }

        val openReviews = View.OnClickListener {
            startActivity(Intent(requireContext(), MyReviewsActivity::class.java))
        }
        binding.menuReviews.setOnClickListener(openReviews)
        binding.cardBentoRating.setOnClickListener(openReviews)
        binding.cardBentoFeedback.setOnClickListener(openReviews)

        binding.cardBentoListings.setOnClickListener {
            startActivity(Intent(requireContext(), MyListingsActivity::class.java))
        }

        binding.cardBentoResponse.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Tốc độ phản hồi trung bình: $currentResponseSpeed (Rất nhanh)",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.menuAddressDorm.setOnClickListener {
            showPreferredAddressDialog()
        }

        binding.menuSecurity.setOnClickListener {
            startActivity(Intent(requireContext(), AccountSecurityActivity::class.java))
        }

        binding.menuAppointments.setOnClickListener {
            startActivity(Intent(requireContext(), HelpAndCommunityGuidelinesActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(requireContext(), AccountSecurityActivity::class.java))
        }

        binding.menuSwitchToAdmin.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Chuyển sang tài khoản Admin")
                .setMessage(
                    "Chuyển phiên hiện tại sang tài khoản Ban Quản trị (admin@ute.udn.vn)?\n\n" +
                        "• Kiểm duyệt bài đăng, combo, nhu cầu & báo cáo vi phạm\n" +
                        "• Duyệt thẻ sinh viên & xử lý khiếu nại\n" +
                        "• Dữ liệu đồng bộ trực tiếp qua CSDL Room"
                )
                .setPositiveButton("Chuyển sang Admin") { _, _ ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        val adminUser = AuthRepository.switchToAdminAccount(requireContext())
                        Toast.makeText(
                            requireContext(),
                            "✓ Đã chuyển sang tài khoản ${adminUser.fullName}",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(
                            requireContext(),
                            vn.edu.ute.apppasscsinhvin_nhom11.ui.admin.AdminDashboardActivity::class.java
                        )
                        startActivity(intent)
                    }
                }
                .setNegativeButton("Hủy", null)
                .show()
        }

        binding.menuLogout.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                AuthRepository.logout(requireContext())
                Toast.makeText(requireContext(), "Đã đăng xuất tài khoản thành công", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    private fun showPreferredAddressDialog() {
        val addresses = arrayOf(
            "KTX Bách Khoa",
            "KTX Khu A – ĐHQG (Sảnh D5 - D6)",
            "KTX Khu B – ĐHQG (Sảnh BA1 - BA2)",
            "Thư viện Trung tâm ĐH Bách khoa",
            "Trường ĐH Sư phạm Kỹ thuật (UTE)",
            "Trường ĐH Kinh tế – ĐH Đà Nẵng (DUE)",
            "ĐH CNTT & TT Việt – Hàn (VKU)",
            "Nhập địa chỉ / KTX khác..."
        )

        var selectedIdx = addresses.indexOfFirst {
            it.equals(currentPreferredAddress, true) || currentPreferredAddress.startsWith(it)
        }
        if (selectedIdx < 0) selectedIdx = 0

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn địa chỉ giao dịch ưu tiên")
            .setSingleChoiceItems(addresses, selectedIdx) { dialog, which ->
                if (which == addresses.size - 1) {
                    dialog.dismiss()
                    showCustomAddressInputDialog()
                } else {
                    savePreferredAddress(addresses[which])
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
        AlertDialog.Builder(requireContext())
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

    private fun loadUserProfileFromDb() {
        val ctx = context ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(ctx) ?: return@launch
            val favs = FavoriteManager.refreshFromDb(ctx)
            val myListings = ProductRepository.getMyListings(ctx)
            val myDemands = EngagementRepository.getMyDemands(ctx)
            val myCombos = ProductRepository.getMyCombos(ctx)
            val adminStats = EngagementRepository.getAdminDashboardStats(ctx)
            binding.tvSwitchAdminSubtitle.text =
                "Đang chờ: ${adminStats.pendingSingleListings} tin · ${adminStats.pendingCombos} combo · ${adminStats.pendingVerifications} thẻ SV"
            val reviews = EngagementRepository.getMyReviews(ctx).first

            if (_binding == null) return@launch

            UserProfileManager.syncCacheFromUser(
                ctx, user.fullName, user.nickname, user.faculty, user.batch, user.bio, user.preferredAddress
            )

            currentVerificationStatus = user.verificationStatus
            currentPreferredAddress = user.preferredAddress
            currentResponseSpeed = user.responseSpeedText

            DrawableResolver.bindImage(binding.ivAvatar, user.avatarResName, user.avatarUri, R.drawable.img_avatar_le_minh_anh)
            binding.tvProfileName.text = user.fullName
            binding.tvProfileUniversity.text = user.university
            val shortBatch = user.batch.split(" ").firstOrNull() ?: user.batch
            binding.tvProfileFaculty.text = "${user.faculty} • $shortBatch"
            binding.tvProfilePreferredAddress.text = user.preferredAddress

            binding.tvProfileVerifiedLabel.text = when (user.verificationStatus) {
                "VERIFIED" -> "Đã xác minh sinh viên"
                "PENDING" -> "Đang chờ duyệt thẻ"
                "REJECTED" -> "Hồ sơ bị từ chối"
                else -> "Chưa xác minh sinh viên"
            }

            val activeListings = myListings.count { it.status == "ACTIVE" && it.listingType == "SINGLE" }
            val actionNeededCount = myListings.count { it.status == "PENDING" || it.status == "REVISION" }

            binding.tvBentoRatingValue.text = String.format("%.1f ", user.ratingAvg)
            binding.tvBentoRatingCount.text = "${reviews.size} lượt đánh giá"
            binding.tvBentoListingsCount.text = myListings.size.toString()
            binding.tvBentoFeedbackRate.text = "${user.positiveFeedbackRate}%"
            binding.tvBentoResponseSpeed.text = user.responseSpeedText

            binding.tvGreenCo2Saved.text = String.format("Giảm %.1f kg CO₂", user.co2SavedKg)
            binding.tvGreenTradedCount.text = "${user.itemsTradedCount} đồ dùng"

            binding.tvMenuListingsSubtitle.text = "$activeListings tin đang hiển thị"
            if (actionNeededCount > 0) {
                binding.tvMenuListingsBadge.visibility = View.VISIBLE
                binding.tvMenuListingsBadge.text = "$actionNeededCount cần xử lý"
            } else {
                binding.tvMenuListingsBadge.visibility = View.GONE
            }

            binding.tvFavoriteCountSubtitle.text = "${favs.size} món đang lưu"
            binding.tvProfileFavCountBadge.text = "${favs.size} món"

            binding.tvMenuDemandsCombosSubtitle.text = "${myDemands.size} nhu cầu đang theo dõi · ${myCombos.size} combo"
            binding.tvMenuReviewsSubtitle.text = "${String.format("%.1f", user.ratingAvg)} ★ / ${reviews.size} lượt"

            binding.tvMenuVerifySubtitle.text = user.email
            binding.tvMenuVerifyBadge.text = when (user.verificationStatus) {
                "VERIFIED" -> "Đã kích hoạt"
                "PENDING" -> "Đang duyệt"
                "REJECTED" -> "Cần sửa"
                else -> "Xác minh ngay"
            }
        }
    }

    private fun savePreferredAddress(address: String) {
        val ctx = context ?: return
        currentPreferredAddress = address
        UserProfileManager.savePreferredAddress(ctx, address)
        binding.tvProfilePreferredAddress.text = address
        Toast.makeText(ctx, "✓ Đã lưu địa chỉ giao dịch ưu tiên: $address", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadUserProfileFromDb()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = ProfileFragment()
    }
}

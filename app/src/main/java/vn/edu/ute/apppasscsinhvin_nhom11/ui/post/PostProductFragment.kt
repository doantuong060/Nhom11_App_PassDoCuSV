package vn.edu.ute.apppasscsinhvin_nhom11.ui.post

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import vn.edu.ute.apppasscsinhvin_nhom11.databinding.FragmentPostProductBinding

class PostProductFragment : Fragment() {

    private var _binding: FragmentPostProductBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.layoutUploadPhotos.setOnClickListener {
            Toast.makeText(requireContext(), "Mở thư viện ảnh hoặc Camera để chụp món đồ", Toast.LENGTH_SHORT).show()
        }

        binding.switchGiveFree.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.etPostPrice.setText("0")
                binding.etPostPrice.isEnabled = false
            } else {
                binding.etPostPrice.isEnabled = true
                binding.etPostPrice.text.clear()
            }
        }

        binding.btnSubmitPost.setOnClickListener {
            val title = binding.etPostTitle.text.toString().trim()
            val price = binding.etPostPrice.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập tiêu đề món đồ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (price.isEmpty() && !binding.switchGiveFree.isChecked) {
                Toast.makeText(requireContext(), "Vui lòng nhập giá hoặc chọn Tặng 0đ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(requireContext(), "🎉 Đã gửi tin đăng! Tin của bạn đang chờ hiển thị trên campus.", Toast.LENGTH_LONG).show()
            binding.etPostTitle.text.clear()
            binding.etPostPrice.text.clear()
            binding.etPostDescription.text.clear()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance() = PostProductFragment()
    }
}

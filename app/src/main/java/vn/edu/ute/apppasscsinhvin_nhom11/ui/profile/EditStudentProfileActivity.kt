package vn.edu.ute.apppasscsinhvin_nhom11.ui.profile

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AuthRepository

class EditStudentProfileActivity : AppCompatActivity() {

    private lateinit var btnBackEditProfile: ImageView
    private lateinit var tvCancelEdit: TextView
    private lateinit var btnHeaderStudentBadge: View
    private lateinit var badgeVerifiedStudent: LinearLayout

    private lateinit var btnAvatarImageContainer: MaterialCardView
    private lateinit var btnCameraFloating: View
    private lateinit var tvChangeAvatarLabel: TextView
    private lateinit var ivEditAvatar: ImageView

    private lateinit var edtFullName: EditText
    private lateinit var edtNickname: EditText
    private lateinit var layoutFacultyPicker: LinearLayout
    private lateinit var tvFaculty: TextView
    private lateinit var layoutBatchPicker: LinearLayout
    private lateinit var tvBatch: TextView
    private lateinit var edtBio: EditText
    private lateinit var tvBioCounter: TextView

    private lateinit var cardLockedEmail: LinearLayout
    private lateinit var cardLockedUniversity: LinearLayout
    private lateinit var cardLockedMSSV: LinearLayout
    private lateinit var tvLockedEmail: TextView
    private lateinit var tvLockedUniversity: TextView
    private lateinit var tvLockedMssv: TextView
    private lateinit var btnContactSupportIdentity: LinearLayout

    private lateinit var btnSaveProfile: MaterialButton

    private val faculties = arrayOf(
        "Khoa Công nghệ Thông tin",
        "Khoa Khoa học & Kỹ thuật Máy tính",
        "Khoa Điện - Điện tử",
        "Khoa Cơ khí",
        "Khoa Xây dựng Cầu đường",
        "Khoa Quản trị Kinh doanh",
        "Khoa Hóa & Công nghệ Thực phẩm"
    )
    private var selectedFacultyIndex = 0

    private val batches = arrayOf(
        "K66 (2022 - 2026)",
        "K65 (2021 - 2025)",
        "K64 (2020 - 2024)",
        "K67 (2023 - 2027)",
        "K68 (2024 - 2028)"
    )
    private var selectedBatchIndex = 0
    private var pickedAvatarUri: String? = null

    private val avatarPickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            pickedAvatarUri = uri.toString()
            ivEditAvatar.setImageURI(uri)
            Toast.makeText(this, "✓ Đã chọn ảnh đại diện mới!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_student_profile)

        initViews()
        loadUserFromDb()
        setupListeners()
    }

    private fun initViews() {
        btnBackEditProfile = findViewById(R.id.btnBackEditProfile)
        tvCancelEdit = findViewById(R.id.tvCancelEdit)
        btnHeaderStudentBadge = findViewById(R.id.btnHeaderStudentBadge)
        badgeVerifiedStudent = findViewById(R.id.badgeVerifiedStudent)

        btnAvatarImageContainer = findViewById(R.id.btnAvatarImageContainer)
        btnCameraFloating = findViewById(R.id.btnCameraFloating)
        tvChangeAvatarLabel = findViewById(R.id.tvChangeAvatarLabel)
        ivEditAvatar = findViewById(R.id.ivEditAvatar)

        edtFullName = findViewById(R.id.edtFullName)
        edtNickname = findViewById(R.id.edtNickname)
        layoutFacultyPicker = findViewById(R.id.layoutFacultyPicker)
        tvFaculty = findViewById(R.id.tvFaculty)
        layoutBatchPicker = findViewById(R.id.layoutBatchPicker)
        tvBatch = findViewById(R.id.tvBatch)
        edtBio = findViewById(R.id.edtBio)
        tvBioCounter = findViewById(R.id.tvBioCounter)

        cardLockedEmail = findViewById(R.id.cardLockedEmail)
        cardLockedUniversity = findViewById(R.id.cardLockedUniversity)
        cardLockedMSSV = findViewById(R.id.cardLockedMSSV)
        tvLockedEmail = findViewById(R.id.tvLockedEmail)
        tvLockedUniversity = findViewById(R.id.tvLockedUniversity)
        tvLockedMssv = findViewById(R.id.tvLockedMssv)
        btnContactSupportIdentity = findViewById(R.id.btnContactSupportIdentity)

        btnSaveProfile = findViewById(R.id.btnSaveProfile)
    }

    private fun loadUserFromDb() {
        lifecycleScope.launch {
            val user = AuthRepository.getCurrentUser(this@EditStudentProfileActivity) ?: return@launch
            pickedAvatarUri = user.avatarUri
            DrawableResolver.bindImage(ivEditAvatar, user.avatarResName, user.avatarUri, R.drawable.img_avatar_le_minh_anh)
            edtFullName.setText(user.fullName)
            edtNickname.setText(user.nickname)
            tvFaculty.text = user.faculty
            tvBatch.text = user.batch
            edtBio.setText(user.bio)
            tvBioCounter.text = "${user.bio.length}/150"

            tvLockedEmail.text = user.email
            tvLockedUniversity.text = user.university
            tvLockedMssv.text = user.studentId

            selectedFacultyIndex = faculties.indexOf(user.faculty).let { if (it >= 0) it else 0 }
            selectedBatchIndex = batches.indexOf(user.batch).let { if (it >= 0) it else 0 }
        }
    }

    private fun setupListeners() {
        btnBackEditProfile.setOnClickListener { finish() }
        tvCancelEdit.setOnClickListener { finish() }

        val showVerifiedToast = View.OnClickListener {
            Toast.makeText(this, "Hồ sơ sinh viên đã được xác minh chính thức ✓", Toast.LENGTH_SHORT).show()
        }
        badgeVerifiedStudent.setOnClickListener(showVerifiedToast)
        btnHeaderStudentBadge.setOnClickListener(showVerifiedToast)

        val avatarClickListener = View.OnClickListener { showAvatarOptionsDialog() }
        btnAvatarImageContainer.setOnClickListener(avatarClickListener)
        btnCameraFloating.setOnClickListener(avatarClickListener)
        tvChangeAvatarLabel.setOnClickListener(avatarClickListener)

        val openFacultyPicker = View.OnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn Khoa / Viện trực thuộc")
                .setSingleChoiceItems(faculties, selectedFacultyIndex) { dialog, which ->
                    selectedFacultyIndex = which
                    tvFaculty.text = faculties[which]
                    dialog.dismiss()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }
        layoutFacultyPicker.setOnClickListener(openFacultyPicker)
        tvFaculty.setOnClickListener(openFacultyPicker)

        val openBatchPicker = View.OnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Chọn Niên khóa")
                .setSingleChoiceItems(batches, selectedBatchIndex) { dialog, which ->
                    selectedBatchIndex = which
                    tvBatch.text = batches[which]
                    dialog.dismiss()
                }
                .setNegativeButton("Đóng", null)
                .show()
        }
        layoutBatchPicker.setOnClickListener(openBatchPicker)
        tvBatch.setOnClickListener(openBatchPicker)

        edtBio.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                tvBioCounter.text = "${s?.length ?: 0}/150"
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        val lockedClickListener = View.OnClickListener {
            Toast.makeText(
                this,
                "🔒 Thông tin định danh đã xác thực theo thẻ sinh viên. Bấm 'Liên hệ hỗ trợ' nếu cần chỉnh sửa.",
                Toast.LENGTH_LONG
            ).show()
        }
        cardLockedEmail.setOnClickListener(lockedClickListener)
        cardLockedUniversity.setOnClickListener(lockedClickListener)
        cardLockedMSSV.setOnClickListener(lockedClickListener)

        btnContactSupportIdentity.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("🎧 Hỗ trợ thay đổi thông tin định danh")
                .setMessage("Để đổi Email trường, Trường đại học hoặc MSSV, vui lòng liên hệ Ban Quản Trị UniTrade Campus.\n\n• Hotline KTX: 0912 345 678\n• Email: hotro@unitrade.edu.vn")
                .setPositiveButton("Đã hiểu", null)
                .show()
        }

        btnSaveProfile.setOnClickListener {
            val fullName = edtFullName.text.toString().trim()
            val nickname = edtNickname.text.toString().trim()
            val faculty = tvFaculty.text.toString().trim()
            val batch = tvBatch.text.toString().trim()
            val bio = edtBio.text.toString().trim()

            if (fullName.isEmpty()) {
                edtFullName.error = "Vui lòng nhập họ và tên"
                edtFullName.requestFocus()
                return@setOnClickListener
            }

            btnSaveProfile.isEnabled = false
            lifecycleScope.launch {
                val updated = AuthRepository.updateProfile(
                    this@EditStudentProfileActivity,
                    fullName,
                    nickname,
                    faculty,
                    batch,
                    bio,
                    pickedAvatarUri
                )
                if (updated != null) {
                    UserProfileManager.syncCacheFromUser(
                        this@EditStudentProfileActivity,
                        updated.fullName,
                        updated.nickname,
                        updated.faculty,
                        updated.batch,
                        updated.bio,
                        updated.preferredAddress
                    )
                }
                btnSaveProfile.isEnabled = true

                val resultIntent = Intent().apply {
                    putExtra("UPDATED_NAME", fullName)
                    putExtra("UPDATED_NICKNAME", nickname)
                    putExtra("UPDATED_FACULTY", faculty)
                    putExtra("UPDATED_BATCH", batch)
                    putExtra("UPDATED_BIO", bio)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                Toast.makeText(
                    this@EditStudentProfileActivity,
                    "✓ Đã lưu hồ sơ sinh viên vào CSDL thành công!",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        }
    }

    private fun showAvatarOptionsDialog() {
        val options = arrayOf("Chọn ảnh từ Thư viện máy", "Dùng ảnh đại diện mặc định")
        AlertDialog.Builder(this)
            .setTitle("Đổi ảnh đại diện sinh viên")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> avatarPickerLauncher.launch("image/*")
                    else -> {
                        pickedAvatarUri = null
                        ivEditAvatar.setImageResource(R.drawable.img_avatar_le_minh_anh)
                        Toast.makeText(this, "Đã khôi phục ảnh thẻ sinh viên mặc định", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}

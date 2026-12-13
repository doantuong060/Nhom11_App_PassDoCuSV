package vn.edu.ute.apppasscsinhvin_nhom11.data.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.ute.apppasscsinhvin_nhom11.data.FavoriteManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.UserProfileManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationSettingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.OtpTokenEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserSessionEntity
import java.util.UUID

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String, val isDuplicateEmail: Boolean = false) : AuthResult()
}

object AuthRepository {

    private suspend fun db(context: Context): UniTradeDatabase {
        val database = UniTradeDatabase.getInstance(context)
        DatabaseSeeder.ensureSeeded(context, database)
        return database
    }

    suspend fun getCurrentUser(context: Context): UserEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        database.userDao().getUserById(userId)
            ?: database.userDao().getUserById(DatabaseSeeder.DEFAULT_USER_ID)
    }

    suspend fun getUserById(context: Context, userId: String): UserEntity? = withContext(Dispatchers.IO) {
        db(context).userDao().getUserById(userId)
    }

    suspend fun getUserByEmail(context: Context, email: String): UserEntity? = withContext(Dispatchers.IO) {
        val normalized = normalizeDemoEmail(email)
        db(context).userDao().getUserByEmail(normalized)
    }

    private fun normalizeDemoEmail(email: String): String {
        val clean = email.trim()
        return when {
            clean.equals(DatabaseSeeder.ADMIN_USERNAME, ignoreCase = true) -> DatabaseSeeder.ADMIN_EMAIL
            clean.equals("minhanh.le@dut.udn.vn", ignoreCase = true) -> "minhanh@truong.udn.vn"
            else -> clean
        }
    }

    suspend fun login(
        context: Context,
        email: String,
        password: String,
        rememberDevice: Boolean
    ): AuthResult = withContext(Dispatchers.IO) {
        val database = db(context)
        val cleanIdentifier = normalizeDemoEmail(email)
        val user = database.userDao().getUserByEmailOrStudentId(cleanIdentifier)
            ?: return@withContext AuthResult.Error("Tài khoản hoặc email chưa được đăng ký trên hệ thống.")

        val hashed = SecurityUtils.hashPassword(password)
        if (user.passwordHash != hashed) {
            return@withContext AuthResult.Error("Mật khẩu không chính xác. Vui lòng kiểm tra lại!")
        }

        SessionManager.saveSession(context, user.id, rememberDevice)
        database.userDao().insertSession(
            UserSessionEntity(
                id = "sess_${System.currentTimeMillis()}",
                userId = user.id,
                deviceName = "${android.os.Build.MODEL} (Thiết bị này)",
                deviceType = "MOBILE",
                locationHint = "Đà Nẵng • Đang hoạt động",
                isCurrentDevice = true,
                isActive = true,
                lastActiveAt = System.currentTimeMillis()
            )
        )
        FavoriteManager.refreshFromDb(context)
        AuthResult.Success(user)
    }

    suspend fun loginWithGoogle(context: Context, googleEmail: String = "minhanh@truong.udn.vn"): AuthResult =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val user = database.userDao().getUserByEmail(googleEmail)
                ?: database.userDao().getUserById(DatabaseSeeder.DEFAULT_USER_ID)
                ?: return@withContext AuthResult.Error("Không tìm thấy tài khoản Google sinh viên.")

            SessionManager.saveSession(context, user.id, true)
            FavoriteManager.refreshFromDb(context)
            AuthResult.Success(user)
        }

    suspend fun register(
        context: Context,
        fullName: String,
        email: String,
        university: String,
        faculty: String,
        studentId: String,
        password: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val database = db(context)
        val cleanEmail = email.trim()
        val existing = database.userDao().getUserByEmail(cleanEmail)
        if (existing != null) {
            return@withContext AuthResult.Error(
                "Email này đã tồn tại trên hệ thống UniTrade.",
                isDuplicateEmail = true
            )
        }

        val campusId = inferCampusId(university)
        val isEduEmail = cleanEmail.endsWith(".edu.vn", true) || cleanEmail.contains(".udn.vn", true)
        val newUser = UserEntity(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            email = cleanEmail,
            passwordHash = SecurityUtils.hashPassword(password),
            fullName = fullName.trim(),
            nickname = fullName.trim().substringAfterLast(" "),
            studentId = studentId.trim().ifBlank { "SV${(100000..999999).random()}" },
            university = university.ifBlank { "Đại học Bách khoa – ĐH Đà Nẵng" },
            campusId = campusId,
            faculty = faculty.ifBlank { "Khoa Công nghệ Thông tin" },
            batch = "K66 (2022 - 2026)",
            bio = "Sinh viên $university tham gia trao đổi đồ dùng học tập UniTrade.",
            preferredAddress = "KTX Khu A",
            phone = "0905000000",
            avatarResName = "img_avatar_le_minh_anh",
            verificationStatus = if (isEduEmail) "VERIFIED" else "PENDING",
            ratingAvg = 5.0,
            reviewCount = 0,
            positiveFeedbackRate = 100,
            responseSpeedText = "~5 phút",
            co2SavedKg = 0.0,
            itemsTradedCount = 0,
            joinedDateText = "12/2026"
        )
        database.userDao().insertUser(newUser)
        database.engagementDao().upsertNotificationSetting(NotificationSettingEntity(userId = newUser.id))
        database.userDao().insertSession(
            UserSessionEntity(
                id = "sess_${System.currentTimeMillis()}",
                userId = newUser.id,
                deviceName = "${android.os.Build.MODEL} (Thiết bị này)",
                deviceType = "MOBILE",
                locationHint = "Đà Nẵng • Mới đăng ký",
                isCurrentDevice = true,
                isActive = true
            )
        )
        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_welcome_${System.currentTimeMillis()}",
                userId = newUser.id,
                category = "SYSTEM",
                type = "VERIFICATION",
                tagLabel = "Chào mừng",
                title = "Chào mừng ${newUser.fullName} đến với UniTrade!",
                body = if (isEduEmail) {
                    "Tài khoản sinh viên qua email trường của bạn đã được kích hoạt sẵn."
                } else {
                    "Hãy hoàn tất xác minh thẻ sinh viên để mở khóa huy hiệu Đã xác minh."
                },
                refType = "VERIFICATION",
                refId = newUser.id,
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )

        SessionManager.saveSession(context, newUser.id, true)
        FavoriteManager.refreshFromDb(context)
        AuthResult.Success(newUser)
    }

    suspend fun requestOtp(context: Context, email: String, purpose: String): Result<String> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val cleanEmail = normalizeDemoEmail(email)
            if (purpose == "RESET_PASSWORD") {
                database.userDao().getUserByEmail(cleanEmail)
                    ?: return@withContext Result.failure(IllegalArgumentException("Không tìm thấy tài khoản với email $cleanEmail"))
            }
            val code = (100000..999999).random().toString()
            val token = OtpTokenEntity(
                id = "otp_${System.currentTimeMillis()}",
                email = cleanEmail,
                code = code,
                purpose = purpose,
                expiresAt = System.currentTimeMillis() + 10 * 60_000L
            )
            database.userDao().insertOtp(token)
            Result.success(code)
        }

    suspend fun verifyOtp(context: Context, email: String, code: String, purpose: String): Boolean =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val cleanEmail = normalizeDemoEmail(email)
            val latest = database.userDao().getLatestValidOtp(cleanEmail, purpose, System.currentTimeMillis())
                ?: return@withContext false
            if (latest.code != code.trim()) return@withContext false
            database.userDao().markOtpUsed(latest.id)
            true
        }

    suspend fun resetPassword(context: Context, email: String, newPassword: String): Boolean =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val cleanEmail = normalizeDemoEmail(email)
            val user = database.userDao().getUserByEmail(cleanEmail) ?: return@withContext false
            database.userDao().updatePassword(user.id, SecurityUtils.hashPassword(newPassword))
            true
        }

    suspend fun changePassword(context: Context, currentPass: String, newPass: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val user = getCurrentUser(context)
                ?: return@withContext Result.failure(IllegalStateException("Chưa đăng nhập"))
            if (user.passwordHash != SecurityUtils.hashPassword(currentPass)) {
                return@withContext Result.failure(IllegalArgumentException("Mật khẩu hiện tại không đúng"))
            }
            database.userDao().updatePassword(user.id, SecurityUtils.hashPassword(newPass))
            Result.success(Unit)
        }

    suspend fun updateProfile(
        context: Context,
        fullName: String,
        nickname: String,
        faculty: String,
        batch: String,
        bio: String,
        avatarUri: String? = null
    ): UserEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val user = getCurrentUser(context) ?: return@withContext null
        database.userDao().updateProfile(
            userId = user.id,
            fullName = fullName.trim(),
            nickname = nickname.trim().ifBlank { fullName.trim().substringAfterLast(" ") },
            faculty = faculty.trim(),
            batch = batch.trim(),
            bio = bio.trim(),
            avatarResName = user.avatarResName,
            avatarUri = avatarUri ?: user.avatarUri
        )
        database.userDao().getUserById(user.id)
    }

    suspend fun updatePreferredAddress(context: Context, address: String) = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        database.userDao().updatePreferredAddress(userId, address.trim())
    }

    suspend fun verifyStudentByEmailOtp(context: Context, campusEmail: String): StudentVerificationEntity =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val user = getCurrentUser(context)!!
            val req = StudentVerificationEntity(
                id = "#UN-${(100000..999999).random()}",
                userId = user.id,
                submittedName = user.fullName,
                submittedStudentId = user.studentId,
                campusEmail = campusEmail.trim(),
                university = user.university,
                faculty = user.faculty,
                status = "APPROVED",
                reviewedAt = System.currentTimeMillis()
            )
            database.userDao().insertVerification(req)
            database.userDao().updateVerificationStatus(user.id, "VERIFIED")
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_verif_${System.currentTimeMillis()}",
                    userId = user.id,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "Xác minh sinh viên",
                    title = "Xác minh email trường thành công",
                    body = "Email $campusEmail đã được xác thực. Tài khoản của bạn nhận huy hiệu Đã xác minh.",
                    refType = "VERIFICATION",
                    refId = req.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
            req
        }

    suspend fun submitVerificationCard(
        context: Context,
        submittedName: String,
        studentId: String,
        campusEmail: String,
        cardImageUri: String? = null
    ): StudentVerificationEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val user = getCurrentUser(context)!!
        val reqId = "#UN-${(241100..299999).random()}"
        val req = StudentVerificationEntity(
            id = reqId,
            userId = user.id,
            submittedName = submittedName.trim(),
            submittedStudentId = studentId.trim(),
            campusEmail = campusEmail.trim().ifBlank { user.email },
            university = user.university,
            faculty = user.faculty,
            cardImageResName = "img_student_card_submitted",
            cardImageUri = cardImageUri,
            status = "PENDING",
            submittedAt = System.currentTimeMillis()
        )
        database.userDao().insertVerification(req)
        database.userDao().updateVerificationStatus(user.id, "PENDING")
        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_verif_pending_${System.currentTimeMillis()}",
                userId = user.id,
                category = "SYSTEM",
                type = "VERIFICATION",
                tagLabel = "Hồ sơ xác minh",
                title = "Đã tiếp nhận thẻ sinh viên ($reqId)",
                body = "Yêu cầu xác minh của $submittedName (MSSV: $studentId) đang được BQT kiểm duyệt.",
                refType = "VERIFICATION",
                refId = reqId,
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        req
    }

    suspend fun getLatestVerification(context: Context): StudentVerificationEntity? =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            database.userDao().getLatestVerificationForUser(userId)
        }

    suspend fun simulateApproveLatestVerification(context: Context): Boolean = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val latest = database.userDao().getLatestVerificationForUser(userId)
        if (latest != null) {
            database.userDao().updateVerificationDecision(latest.id, "APPROVED", null, System.currentTimeMillis())
        }
        database.userDao().updateVerificationStatus(userId, "VERIFIED")
        true
    }

    suspend fun simulateRejectLatestVerification(context: Context, reason: String): Boolean =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val latest = database.userDao().getLatestVerificationForUser(userId)
            if (latest != null) {
                database.userDao().updateVerificationDecision(latest.id, "REJECTED", reason, System.currentTimeMillis())
            }
            database.userDao().updateVerificationStatus(userId, "REJECTED")
            true
        }

    suspend fun cancelLatestVerification(context: Context): Boolean = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val latest = database.userDao().getLatestVerificationForUser(userId) ?: return@withContext false
        database.userDao().updateVerificationDecision(latest.id, "CANCELLED", null, System.currentTimeMillis())
        database.userDao().updateVerificationStatus(userId, "UNVERIFIED")
        true
    }

    suspend fun submitVerificationAppeal(context: Context, message: String) = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val latest = database.userDao().getLatestVerificationForUser(userId)
        if (latest != null) {
            database.userDao().updateVerificationAppeal(latest.id, message.trim())
        }
        database.userDao().updateVerificationStatus(userId, "PENDING")
        database.engagementDao().insertSupportTicket(
            SupportTicketEntity(
                id = "tkt_${System.currentTimeMillis()}",
                userId = userId,
                type = "VERIFICATION_APPEAL",
                refId = latest?.id,
                message = message.trim()
            )
        )
    }

    // Security & Sessions
    suspend fun getActiveSessions(context: Context): List<UserSessionEntity> = withContext(Dispatchers.IO) {
        val database = db(context)
        database.userDao().getActiveSessions(SessionManager.getCurrentUserId(context))
    }

    suspend fun setTwoFactorEnabled(context: Context, enabled: Boolean) = withContext(Dispatchers.IO) {
        val database = db(context)
        database.userDao().updateTwoFactor(SessionManager.getCurrentUserId(context), enabled)
    }

    suspend fun revokeSession(context: Context, sessionId: String) = withContext(Dispatchers.IO) {
        db(context).userDao().deactivateSession(sessionId)
    }

    suspend fun revokeOtherSessions(context: Context) = withContext(Dispatchers.IO) {
        db(context).userDao().deactivateOtherSessions(SessionManager.getCurrentUserId(context))
    }

    suspend fun unlinkGoogleAccount(context: Context) = withContext(Dispatchers.IO) {
        db(context).userDao().unlinkGoogle(SessionManager.getCurrentUserId(context))
    }

    suspend fun deleteAccount(context: Context, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        val database = db(context)
        val user = getCurrentUser(context)
            ?: return@withContext Result.failure(IllegalStateException("Không tìm thấy tài khoản"))
        if (password.isBlank() || user.passwordHash != SecurityUtils.hashPassword(password)) {
            return@withContext Result.failure(IllegalArgumentException("Mật khẩu xác nhận không đúng"))
        }
        database.userDao().deleteUserById(user.id)
        SessionManager.clearSession(context)
        FavoriteManager.refreshFromDb(context)
        Result.success(Unit)
    }

    suspend fun logout(context: Context) = withContext(Dispatchers.IO) {
        SessionManager.clearSession(context)
        FavoriteManager.refreshFromDb(context)
    }

    suspend fun isSellerSaved(context: Context, sellerId: String): Boolean = withContext(Dispatchers.IO) {
        db(context).catalogDao().isSellerSaved(SessionManager.getCurrentUserId(context), sellerId)
    }

    suspend fun toggleSaveSeller(context: Context, sellerId: String): Boolean = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val currentlySaved = database.catalogDao().isSellerSaved(userId, sellerId)
        if (currentlySaved) {
            database.catalogDao().deleteSavedSeller(userId, sellerId)
            false
        } else {
            database.catalogDao().insertSavedSeller(
                vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SavedSellerEntity(userId, sellerId)
            )
            true
        }
    }

    suspend fun switchToAdminAccount(context: Context): UserEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val admin = DatabaseSeeder.ensureAdminAccount(context)
        SessionManager.switchToAdminSession(context, admin.id)
        FavoriteManager.refreshFromDb(context)
        UserProfileManager.syncCacheFromUser(
            context,
            admin.fullName,
            admin.nickname,
            admin.faculty,
            admin.batch,
            admin.bio,
            admin.preferredAddress
        )
        admin
    }

    suspend fun switchBackToStudentAccount(context: Context): UserEntity? = withContext(Dispatchers.IO) {
        val database = db(context)
        val targetId = SessionManager.switchBackToStudentSession(context)
        val student = database.userDao().getUserById(targetId)
            ?: database.userDao().getUserById(DatabaseSeeder.DEFAULT_USER_ID)
        if (student != null) {
            SessionManager.saveSession(context, student.id, rememberDevice = SessionManager.isRememberDevice(context))
            FavoriteManager.refreshFromDb(context)
            UserProfileManager.syncCacheFromUser(
                context,
                student.fullName,
                student.nickname,
                student.faculty,
                student.batch,
                student.bio,
                student.preferredAddress
            )
        }
        student
    }

    suspend fun getPotentialBuyers(context: Context): List<UserEntity> = withContext(Dispatchers.IO) {
        db(context).userDao().getPotentialPartners(SessionManager.getCurrentUserId(context))
    }

    fun inferCampusId(university: String): String {
        return when {
            university.contains("Kinh tế", true) -> "campus_due"
            university.contains("Sư phạm Kỹ thuật", true) -> "campus_ute"
            university.contains("Việt - Hàn", true) || university.contains("Việt – Hàn", true) -> "campus_vku"
            university.contains("KTX", true) -> "campus_ktx"
            else -> "campus_bk"
        }
    }
}

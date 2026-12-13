package vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.OtpTokenEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserSessionEntity

@Dao
interface UserDao {

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:identifier) OR LOWER(studentId) = LOWER(:identifier) LIMIT 1")
    suspend fun getUserByEmailOrStudentId(identifier: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) OR studentId = :studentId LIMIT 1")
    suspend fun findByEmailOrStudentId(email: String, studentId: String): UserEntity?

    @Query("SELECT * FROM users WHERE id != :excludeUserId AND isAdmin = 0 ORDER BY ratingAvg DESC")
    suspend fun getPotentialPartners(excludeUserId: String): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: String)

    @Query(
        """
        UPDATE users SET 
            fullName = :fullName,
            nickname = :nickname,
            faculty = :faculty,
            batch = :batch,
            bio = :bio,
            avatarResName = :avatarResName,
            avatarUri = :avatarUri
        WHERE id = :userId
        """
    )
    suspend fun updateProfile(
        userId: String,
        fullName: String,
        nickname: String,
        faculty: String,
        batch: String,
        bio: String,
        avatarResName: String,
        avatarUri: String?
    )

    @Query("UPDATE users SET preferredAddress = :address WHERE id = :userId")
    suspend fun updatePreferredAddress(userId: String, address: String)

    @Query("UPDATE users SET verificationStatus = :status WHERE id = :userId")
    suspend fun updateVerificationStatus(userId: String, status: String)

    @Query("UPDATE users SET passwordHash = :passwordHash WHERE id = :userId")
    suspend fun updatePassword(userId: String, passwordHash: String)

    @Query("UPDATE users SET isTwoFactorEnabled = :enabled WHERE id = :userId")
    suspend fun updateTwoFactor(userId: String, enabled: Boolean)

    @Query("UPDATE users SET googleLinkedEmail = NULL WHERE id = :userId")
    suspend fun unlinkGoogle(userId: String)

    @Query("UPDATE users SET warningCount = warningCount + 1 WHERE id = :userId")
    suspend fun incrementWarningCount(userId: String)

    @Query("UPDATE users SET itemsTradedCount = itemsTradedCount + 1, co2SavedKg = co2SavedKg + :co2Delta WHERE id = :userId")
    suspend fun incrementTradedStats(userId: String, co2Delta: Double = 1.8)

    @Query("UPDATE users SET ratingAvg = :avg, reviewCount = :count, positiveFeedbackRate = :positiveRate WHERE id = :userId")
    suspend fun updateRatingStats(userId: String, avg: Double, count: Int, positiveRate: Int)

    // Sessions
    @Query("SELECT * FROM user_sessions WHERE userId = :userId AND isActive = 1 ORDER BY isCurrentDevice DESC, lastActiveAt DESC")
    suspend fun getActiveSessions(userId: String): List<UserSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<UserSessionEntity>)

    @Query("UPDATE user_sessions SET isActive = 0 WHERE id = :sessionId")
    suspend fun deactivateSession(sessionId: String)

    @Query("UPDATE user_sessions SET isActive = 0 WHERE userId = :userId AND isCurrentDevice = 0")
    suspend fun deactivateOtherSessions(userId: String)

    // OTP
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOtp(otp: OtpTokenEntity)

    @Query(
        """
        SELECT * FROM otp_tokens 
        WHERE LOWER(email) = LOWER(:email) AND purpose = :purpose AND isUsed = 0 AND expiresAt > :now 
        ORDER BY createdAt DESC LIMIT 1
        """
    )
    suspend fun getLatestValidOtp(email: String, purpose: String, now: Long): OtpTokenEntity?

    @Query("UPDATE otp_tokens SET isUsed = 1 WHERE id = :otpId")
    suspend fun markOtpUsed(otpId: String)

    // Student Verification Requests
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerification(request: StudentVerificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerifications(requests: List<StudentVerificationEntity>)

    @Query("SELECT * FROM student_verifications WHERE userId = :userId ORDER BY submittedAt DESC LIMIT 1")
    suspend fun getLatestVerificationForUser(userId: String): StudentVerificationEntity?

    @Query("SELECT * FROM student_verifications WHERE status = :status ORDER BY submittedAt DESC")
    suspend fun getVerificationsByStatus(status: String): List<StudentVerificationEntity>

    @Query("SELECT * FROM student_verifications ORDER BY submittedAt DESC")
    suspend fun getAllVerifications(): List<StudentVerificationEntity>

    @Query("SELECT COUNT(*) FROM student_verifications WHERE status = :status")
    suspend fun countVerificationsByStatus(status: String): Int

    @Query("UPDATE student_verifications SET status = :status, rejectReason = :reason, reviewedAt = :reviewedAt WHERE id = :id")
    suspend fun updateVerificationDecision(id: String, status: String, reason: String?, reviewedAt: Long)

    @Query("UPDATE student_verifications SET appealMessage = :appealMessage, status = 'PENDING' WHERE id = :id")
    suspend fun updateVerificationAppeal(id: String, appealMessage: String)

    @Query("SELECT * FROM users WHERE isAdmin = 1 ORDER BY createdAt ASC LIMIT 1")
    suspend fun getAdminUser(): UserEntity?

    @Query("SELECT * FROM users WHERE isAdmin = 0 ORDER BY createdAt DESC")
    suspend fun getAllStudents(): List<UserEntity>

    @Query("UPDATE users SET warningCount = :count WHERE id = :userId")
    suspend fun setWarningCount(userId: String, count: Int)

    @Query("SELECT COUNT(*) FROM users WHERE isAdmin = 0")
    suspend fun getStudentCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE isAdmin = 0 AND verificationStatus = :status")
    suspend fun countStudentsByVerificationStatus(status: String): Int

    @Query("SELECT COALESCE(SUM(co2SavedKg), 0.0) FROM users WHERE isAdmin = 0")
    suspend fun sumTotalCo2SavedKg(): Double

    @Query("SELECT COALESCE(SUM(itemsTradedCount), 0) FROM users WHERE isAdmin = 0")
    suspend fun sumTotalItemsTraded(): Int
}

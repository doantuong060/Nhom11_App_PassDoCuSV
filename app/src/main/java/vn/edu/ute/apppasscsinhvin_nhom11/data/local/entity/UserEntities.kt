package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["studentId"])
    ]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val nickname: String,
    val studentId: String,
    val university: String,
    val campusId: String,
    val faculty: String,
    val batch: String,
    val bio: String,
    val preferredAddress: String,
    val phone: String,
    val avatarResName: String,
    val avatarUri: String? = null,
    val verificationStatus: String = "VERIFIED", // UNVERIFIED, PENDING, VERIFIED, REJECTED
    val isAdmin: Boolean = false,
    val isTwoFactorEnabled: Boolean = true,
    val googleLinkedEmail: String? = null,
    val ratingAvg: Double = 4.8,
    val reviewCount: Int = 0,
    val positiveFeedbackRate: Int = 98,
    val responseSpeedText: String = "~5 phút",
    val co2SavedKg: Double = 14.2,
    val itemsTradedCount: Int = 8,
    val joinedDateText: String = "09/2025",
    val warningCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_sessions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class UserSessionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val deviceName: String,
    val deviceType: String, // MOBILE, WEB
    val locationHint: String,
    val isCurrentDevice: Boolean = false,
    val isActive: Boolean = true,
    val lastActiveAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "otp_tokens",
    indices = [Index("email")]
)
data class OtpTokenEntity(
    @PrimaryKey val id: String,
    val email: String,
    val code: String,
    val purpose: String, // RESET_PASSWORD, VERIFY_STUDENT_EMAIL
    val expiresAt: Long,
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "student_verifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("status")]
)
data class StudentVerificationEntity(
    @PrimaryKey val id: String, // e.g. #UN-241088
    val userId: String,
    val submittedName: String,
    val submittedStudentId: String,
    val campusEmail: String,
    val university: String,
    val faculty: String,
    val cardImageResName: String = "img_student_card_submitted",
    val cardImageUri: String? = null,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED, CANCELLED
    val rejectReason: String? = null,
    val appealMessage: String? = null,
    val submittedAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
)

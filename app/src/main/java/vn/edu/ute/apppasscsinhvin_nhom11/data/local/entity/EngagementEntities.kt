package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "buy_demands",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["buyerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("buyerId"), Index("status")]
)
data class BuyDemandEntity(
    @PrimaryKey val id: String,
    val buyerId: String,
    val itemName: String,
    val categoryId: String,
    val categoryName: String,
    val minCondition: String,
    val maxPrice: Long,
    val acceptCombo: Boolean = true,
    val schoolsCsv: String = "ĐH Bách Khoa, ĐH Sư phạm Kỹ thuật",
    val durationDays: Int = 14,
    val visibility: String = "PUBLIC", // PUBLIC, PRIVATE
    val notes: String = "",
    val status: String = "ACTIVE", // ACTIVE, BOUGHT, CLOSED, HIDDEN, FLAGGED
    val isAlertPaused: Boolean = false,
    val aiFlagged: Boolean = false,
    val aiFlagReason: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 14L * 24 * 3600 * 1000
)

@Entity(
    tableName = "demand_matches",
    primaryKeys = ["demandId", "listingId"],
    foreignKeys = [
        ForeignKey(
            entity = BuyDemandEntity::class,
            parentColumns = ["id"],
            childColumns = ["demandId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ListingEntity::class,
            parentColumns = ["id"],
            childColumns = ["listingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listingId")]
)
data class DemandMatchEntity(
    val demandId: String,
    val listingId: String,
    val isDismissed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_threads",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["buyerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["sellerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("buyerId"), Index("sellerId"), Index("listingId")]
)
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val listingId: String? = null,
    val listingTitle: String,
    val listingPrice: Long = 0L,
    val listingImageResName: String = "img_product_giai_tich",
    val buyerId: String,
    val sellerId: String,
    val lastMessage: String,
    val lastMessageAt: Long = System.currentTimeMillis(),
    val lastTimeLabel: String = "Vừa xong",
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatThreadEntity::class,
            parentColumns = ["id"],
            childColumns = ["threadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("threadId"), Index("senderId")]
)
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val senderId: String,
    val messageType: String = "TEXT", // TEXT, APPOINTMENT, SYSTEM, IMAGE
    val content: String,
    val appointmentId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val timeLabel: String = "Vừa xong"
)

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(
            entity = ChatThreadEntity::class,
            parentColumns = ["id"],
            childColumns = ["threadId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("threadId"), Index("proposerId"), Index("receiverId"), Index("listingId")]
)
data class AppointmentEntity(
    @PrimaryKey val id: String,
    val threadId: String,
    val listingId: String? = null,
    val listingTitle: String,
    val proposerId: String,
    val receiverId: String,
    val scheduledDateText: String,
    val scheduledTimeText: String,
    val locationHub: String,
    val note: String = "",
    val status: String = "PENDING", // PENDING, CONFIRMED, RESCHEDULED, DECLINED, CANCELLED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = ListingEntity::class,
            parentColumns = ["id"],
            childColumns = ["listingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("listingId"), Index("sellerId"), Index("buyerId")]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val listingId: String,
    val listingTitle: String,
    val priceText: String,
    val priceAmount: Long,
    val sellerId: String,
    val buyerId: String? = null,
    val partnerName: String,
    val location: String,
    val soldOutsideApp: Boolean = false,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["reviewerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["revieweeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("reviewerId"), Index("revieweeId"), Index("listingId"), Index("transactionId")]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val transactionId: String? = null,
    val listingId: String? = null,
    val listingTitle: String,
    val listingPriceText: String,
    val listingImageResName: String = "img_listing_giai_tich",
    val reviewerId: String,
    val revieweeId: String,
    val rating: Int,
    val tagsCsv: String,
    val comment: String,
    val replyText: String? = null,
    val replyAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val timeAgoLabel: String = "Vừa xong"
)

@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("type"), Index("isRead")]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val category: String, // TRADE, LISTING, SYSTEM, ALERT
    val type: String, // APPOINTMENT, CHAT, MODERATION_APPROVED, MODERATION_REVISION, MATCH_ALERT, PRICE_DROP, REVIEW, VERIFICATION
    val tagLabel: String,
    val title: String,
    val body: String,
    val refType: String, // THREAD, LISTING, APPOINTMENT, VERIFICATION, DEMAND, REVIEW, RULES
    val refId: String,
    val extraMeta: String = "", // e.g. partner name / price / location
    val extraMeta2: String = "", // e.g. image resName
    val actionLabel: String = "",
    val secondaryActionLabel: String = "",
    val isRead: Boolean = false,
    val timeBucket: String = "HÔM NAY", // HÔM NAY, HÔM QUA, TRƯỚC ĐÓ
    val timeLabel: String = "Vừa xong",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notification_settings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class NotificationSettingEntity(
    @PrimaryKey val userId: String,
    val notifyDemandMatch: Boolean = true,
    val notifyPriceDrop: Boolean = true,
    val notifyListingApproval: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietStartTime: String = "22:00",
    val quietEndTime: String = "07:00"
)

@Entity(
    tableName = "search_history",
    indices = [Index("userId"), Index("normalizedQuery")]
)
data class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val query: String,
    val normalizedQuery: String,
    val searchedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reports",
    indices = [Index("targetType"), Index("targetId"), Index("status")]
)
data class ReportEntity(
    @PrimaryKey val id: String,
    val reporterId: String,
    val targetType: String, // LISTING, USER, REVIEW
    val targetId: String,
    val targetTitle: String,
    val priceDisplay: String = "",
    val sellerDisplay: String = "",
    val reason: String,
    val reportCount: Int = 1,
    val status: String = "OPEN", // OPEN, IGNORED, REMOVED, WARNED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "support_tickets",
    indices = [Index("userId"), Index("type")]
)
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // BUG, LISTING_APPEAL, VERIFICATION_APPEAL
    val refId: String? = null,
    val message: String,
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis()
)

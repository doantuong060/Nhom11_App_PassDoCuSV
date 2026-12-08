package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "campuses")
data class CampusEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val address: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "campus_hubs",
    foreignKeys = [
        ForeignKey(
            entity = CampusEntity::class,
            parentColumns = ["id"],
            childColumns = ["campusId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("campusId")]
)
data class CampusHubEntity(
    @PrimaryKey val id: String,
    val campusId: String,
    val name: String,
    val description: String = "",
    val sortOrder: Int = 0
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "listings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["sellerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("sellerId"),
        Index("categoryId"),
        Index("campusId"),
        Index("status"),
        Index("listingType"),
        Index("normalizedTitle")
    ]
)
data class ListingEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val categoryId: String, // books, tools, electronics, dorm, fashion, vehicles
    val campusId: String, // campus_bk, campus_ktx, campus_ute, campus_vku, campus_due
    val hubName: String,
    val listingType: String = "SINGLE", // SINGLE, COMBO
    val title: String,
    val normalizedTitle: String,
    val description: String,
    val condition: String, // "Mới 95%", "Như mới", "Tốt", "Khá"
    val price: Long,
    val originalPrice: Long? = null,
    val discountPercent: Int? = null,
    val isFree: Boolean = false,
    val status: String = "ACTIVE", // ACTIVE, PENDING, REVISION, SOLD, GIVEN, REMOVED, DRAFT
    val revisionNote: String? = null,
    val aiFlagged: Boolean = false,
    val aiFlagReason: String? = null,
    val viewCount: Int = 0,
    val saveCount: Int = 0,
    val meetingSpotsCsv: String = "",
    val availableTimesCsv: String = "",
    val primaryImageResName: String = "img_product_giai_tich",
    val primaryImageUri: String? = null,
    val galleryImagesCsv: String = "",
    val specsText: String = "", // format: "Key|Value;;Key|Value"
    val createdAt: Long = System.currentTimeMillis(),
    val timeAgoLabel: String = "Vừa xong"
)

@Entity(
    tableName = "combo_items",
    foreignKeys = [
        ForeignKey(
            entity = ListingEntity::class,
            parentColumns = ["id"],
            childColumns = ["comboListingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("comboListingId")]
)
data class ComboItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val comboListingId: String,
    val itemTitle: String,
    val itemCondition: String,
    val imageResName: String,
    val imageUri: String? = null,
    val estimatedPrice: Long = 0L,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "listingId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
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
data class FavoriteEntity(
    val userId: String,
    val listingId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_sellers",
    primaryKeys = ["userId", "sellerId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["sellerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sellerId")]
)
data class SavedSellerEntity(
    val userId: String,
    val sellerId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "price_trackings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ListingEntity::class,
            parentColumns = ["id"],
            childColumns = ["listingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId"), Index("listingId")]
)
data class PriceTrackingEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val listingId: String,
    val notifyPriceDrop: Boolean = true,
    val notifyBelowPrice: Boolean = true,
    val targetPrice: Long,
    val notifyCheaperSimilar: Boolean = true,
    val durationDays: Int = 14,
    val status: String = "ACTIVE", // ACTIVE, CANCELLED, EXPIRED
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long
)

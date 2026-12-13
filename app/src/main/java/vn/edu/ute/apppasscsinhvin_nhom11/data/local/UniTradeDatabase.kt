package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao.CatalogDao
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao.EngagementDao
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao.UserDao
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminAuditLogEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminModeratorEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminReasonTemplateEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AppointmentEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.BuyDemandEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusHubEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CategoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatMessageEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatThreadEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.DemandMatchEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.FavoriteEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationSettingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.OtpTokenEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.PriceTrackingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReviewEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SavedSellerEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SearchHistoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.TransactionEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserSessionEntity

@Database(
    entities = [
        UserEntity::class,
        UserSessionEntity::class,
        OtpTokenEntity::class,
        StudentVerificationEntity::class,
        CampusEntity::class,
        CampusHubEntity::class,
        CategoryEntity::class,
        ListingEntity::class,
        ComboItemEntity::class,
        FavoriteEntity::class,
        SavedSellerEntity::class,
        PriceTrackingEntity::class,
        BuyDemandEntity::class,
        DemandMatchEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        AppointmentEntity::class,
        TransactionEntity::class,
        ReviewEntity::class,
        NotificationEntity::class,
        NotificationSettingEntity::class,
        SearchHistoryEntity::class,
        ReportEntity::class,
        SupportTicketEntity::class,
        AdminAuditLogEntity::class,
        AdminReasonTemplateEntity::class,
        AdminModeratorEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class UniTradeDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun catalogDao(): CatalogDao
    abstract fun engagementDao(): EngagementDao

    companion object {
        @Volatile
        private var INSTANCE: UniTradeDatabase? = null

        fun getInstance(context: Context): UniTradeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UniTradeDatabase::class.java,
                    "unitrade_campus.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

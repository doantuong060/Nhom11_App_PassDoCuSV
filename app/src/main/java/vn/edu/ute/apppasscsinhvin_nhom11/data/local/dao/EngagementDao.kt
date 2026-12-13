package vn.edu.ute.apppasscsinhvin_nhom11.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminAuditLogEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminModeratorEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminReasonTemplateEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AppointmentEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.BuyDemandEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatMessageEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatThreadEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.DemandMatchEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationSettingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReviewEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SearchHistoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.TransactionEntity

@Dao
interface EngagementDao {

    // Buy Demands & Matches
    @Query("SELECT * FROM buy_demands WHERE buyerId = :buyerId ORDER BY createdAt DESC")
    suspend fun getDemandsByBuyer(buyerId: String): List<BuyDemandEntity>

    @Query("SELECT * FROM buy_demands WHERE buyerId = :buyerId AND status = :status ORDER BY createdAt DESC")
    suspend fun getDemandsByBuyerAndStatus(buyerId: String, status: String): List<BuyDemandEntity>

    @Query("SELECT * FROM buy_demands WHERE id = :id LIMIT 1")
    suspend fun getDemandById(id: String): BuyDemandEntity?

    @Query("SELECT * FROM buy_demands WHERE aiFlagged = 1 OR status = 'FLAGGED' ORDER BY createdAt DESC")
    suspend fun getFlaggedDemands(): List<BuyDemandEntity>

    @Query("SELECT * FROM buy_demands WHERE aiFlagged = 1 OR status IN ('PENDING', 'FLAGGED') ORDER BY createdAt DESC")
    suspend fun getPendingOrFlaggedDemands(): List<BuyDemandEntity>

    @Query("SELECT * FROM buy_demands ORDER BY createdAt DESC")
    suspend fun getAllDemands(): List<BuyDemandEntity>

    @Query("SELECT COUNT(*) FROM buy_demands WHERE buyerId = :buyerId AND status = 'ACTIVE'")
    suspend fun countActiveDemands(buyerId: String): Int

    @Query("SELECT COUNT(*) FROM buy_demands WHERE buyerId = :buyerId AND status = 'ACTIVE' AND visibility = 'PUBLIC'")
    suspend fun countPublicDemands(buyerId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemand(demand: BuyDemandEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemands(demands: List<BuyDemandEntity>)

    @Update
    suspend fun updateDemand(demand: BuyDemandEntity)

    @Query("UPDATE buy_demands SET status = :status, aiFlagged = 0 WHERE id = :demandId")
    suspend fun updateDemandStatus(demandId: String, status: String)

    @Query("UPDATE buy_demands SET isAlertPaused = :paused WHERE id = :demandId")
    suspend fun setDemandAlertPaused(demandId: String, paused: Boolean)

    @Query("DELETE FROM buy_demands WHERE id = :demandId")
    suspend fun deleteDemand(demandId: String)

    @Query(
        """
        SELECT l.* FROM listings l
        INNER JOIN demand_matches m ON l.id = m.listingId
        WHERE m.demandId = :demandId AND m.isDismissed = 0 AND l.status = 'ACTIVE'
        ORDER BY l.price ASC
        """
    )
    suspend fun getMatchedListingsForDemand(demandId: String): List<ListingEntity>

    @Query("SELECT COUNT(*) FROM demand_matches WHERE demandId = :demandId AND isDismissed = 0")
    suspend fun countMatchesForDemand(demandId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemandMatch(match: DemandMatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemandMatches(matches: List<DemandMatchEntity>)

    @Query("UPDATE demand_matches SET isDismissed = 1 WHERE demandId = :demandId AND listingId = :listingId")
    suspend fun dismissDemandMatch(demandId: String, listingId: String)

    // Chat Threads & Messages
    @Query(
        """
        SELECT * FROM chat_threads 
        WHERE buyerId = :userId OR sellerId = :userId 
        ORDER BY isPinned DESC, lastMessageAt DESC
        """
    )
    suspend fun getThreadsForUser(userId: String): List<ChatThreadEntity>

    @Query("SELECT * FROM chat_threads WHERE id = :threadId LIMIT 1")
    suspend fun getThreadById(threadId: String): ChatThreadEntity?

    @Query(
        """
        SELECT * FROM chat_threads 
        WHERE ((buyerId = :userA AND sellerId = :userB) OR (buyerId = :userB AND sellerId = :userA))
        AND (:listingTitle = '' OR LOWER(listingTitle) = LOWER(:listingTitle))
        ORDER BY lastMessageAt DESC LIMIT 1
        """
    )
    suspend fun findThreadBetweenUsers(userA: String, userB: String, listingTitle: String): ChatThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: ChatThreadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<ChatThreadEntity>)

    @Query(
        """
        UPDATE chat_threads 
        SET lastMessage = :lastMessage, lastMessageAt = :lastMessageAt, lastTimeLabel = :timeLabel, unreadCount = :unreadCount 
        WHERE id = :threadId
        """
    )
    suspend fun updateThreadPreview(
        threadId: String,
        lastMessage: String,
        lastMessageAt: Long,
        timeLabel: String,
        unreadCount: Int
    )

    @Query("UPDATE chat_threads SET unreadCount = 0 WHERE id = :threadId")
    suspend fun markThreadRead(threadId: String)

    @Query("UPDATE chat_threads SET isPinned = :pinned WHERE id = :threadId")
    suspend fun setThreadPinned(threadId: String, pinned: Boolean)

    @Query("UPDATE chat_threads SET isMuted = :muted WHERE id = :threadId")
    suspend fun setThreadMuted(threadId: String, muted: Boolean)

    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    suspend fun getMessagesForThread(threadId: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Query("UPDATE chat_messages SET isRead = 1 WHERE threadId = :threadId AND senderId != :currentUserId")
    suspend fun markMessagesRead(threadId: String, currentUserId: String)

    // Appointments
    @Query("SELECT * FROM appointments WHERE threadId = :threadId ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestAppointmentForThread(threadId: String): AppointmentEntity?

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun getAppointmentById(id: String): AppointmentEntity?

    @Query("SELECT DISTINCT threadId FROM appointments WHERE (proposerId = :userId OR receiverId = :userId) AND status IN ('PENDING', 'CONFIRMED', 'RESCHEDULED')")
    suspend fun getActiveAppointmentThreadIds(userId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<AppointmentEntity>)

    @Query("UPDATE appointments SET status = :status WHERE id = :appointmentId")
    suspend fun updateAppointmentStatus(appointmentId: String, status: String)

    @Query(
        """
        UPDATE appointments 
        SET scheduledDateText = :dateText, scheduledTimeText = :timeText, locationHub = :locationHub, note = :note, status = :status 
        WHERE id = :appointmentId
        """
    )
    suspend fun updateAppointmentDetails(
        appointmentId: String,
        dateText: String,
        timeText: String,
        locationHub: String,
        note: String,
        status: String
    )

    // Transactions & Reviews
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("SELECT * FROM transactions WHERE sellerId = :sellerId ORDER BY completedAt DESC")
    suspend fun getTransactionsBySeller(sellerId: String): List<TransactionEntity>

    @Query("SELECT * FROM reviews WHERE revieweeId = :userId ORDER BY createdAt DESC")
    suspend fun getReviewsReceived(userId: String): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE reviewerId = :userId ORDER BY createdAt DESC")
    suspend fun getReviewsWritten(userId: String): List<ReviewEntity>

    @Query("SELECT COUNT(*) > 0 FROM reviews WHERE transactionId = :transactionId AND reviewerId = :reviewerId")
    suspend fun hasReviewedTransaction(transactionId: String, reviewerId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("UPDATE reviews SET replyText = :replyText, replyAt = :replyAt WHERE id = :reviewId")
    suspend fun updateReviewReply(reviewId: String, replyText: String, replyAt: Long)

    // Notifications & Settings
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getNotificationsForUser(userId: String): List<NotificationEntity>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    suspend fun getUnreadNotificationCount(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET actionLabel = :actionLabel, secondaryActionLabel = :secondaryActionLabel, tagLabel = :tagLabel, isRead = 1 WHERE refId = :refId AND type = 'APPOINTMENT'")
    suspend fun updateAppointmentNotificationState(
        refId: String,
        actionLabel: String,
        secondaryActionLabel: String,
        tagLabel: String
    )

    @Query("SELECT * FROM notification_settings WHERE userId = :userId LIMIT 1")
    suspend fun getNotificationSetting(userId: String): NotificationSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotificationSetting(setting: NotificationSettingEntity)

    // Search History
    @Query("SELECT * FROM search_history WHERE userId = :userId ORDER BY searchedAt DESC LIMIT 10")
    suspend fun getRecentSearches(userId: String): List<SearchHistoryEntity>

    @Query("DELETE FROM search_history WHERE userId = :userId AND LOWER(query) = LOWER(:query)")
    suspend fun deleteSearchHistoryByQuery(userId: String, query: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchHistory(history: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE userId = :userId")
    suspend fun clearSearchHistory(userId: String)

    // Reports & Support Tickets
    @Query("SELECT * FROM reports WHERE targetType = :targetType AND status = :status ORDER BY createdAt DESC")
    suspend fun getReportsByTypeAndStatus(targetType: String, status: String): List<ReportEntity>

    @Query("SELECT * FROM reports WHERE targetType = :targetType ORDER BY createdAt DESC")
    suspend fun getAllReportsByType(targetType: String): List<ReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<ReportEntity>)

    @Query("UPDATE reports SET status = :status WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: String, status: String)

    @Query("UPDATE reports SET status = :status WHERE targetId = :targetId AND status = 'OPEN'")
    suspend fun resolveOpenReportsByTarget(targetId: String, status: String)

    @Query("SELECT COUNT(*) FROM reports WHERE targetType = :targetType AND status = :status")
    suspend fun countReportsByTypeAndStatus(targetType: String, status: String): Int

    @Query("SELECT COUNT(*) FROM buy_demands WHERE status = :status")
    suspend fun countDemandsByStatus(status: String): Int

    @Query("SELECT COUNT(*) FROM buy_demands WHERE aiFlagged = 1 OR status = 'FLAGGED'")
    suspend fun countFlaggedDemands(): Int

    @Query("SELECT completedAt FROM transactions")
    suspend fun getAllTransactionTimestamps(): List<Long>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun countAllTransactions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicketEntity)

    @Query("SELECT * FROM support_tickets WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getSupportTicketsByUser(userId: String): List<SupportTicketEntity>

    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    suspend fun getAllSupportTickets(): List<SupportTicketEntity>

    @Query("SELECT * FROM support_tickets WHERE refId = :refId ORDER BY createdAt DESC")
    suspend fun getSupportTicketsByRef(refId: String): List<SupportTicketEntity>

    @Query("SELECT COUNT(*) FROM support_tickets WHERE status = :status")
    suspend fun countSupportTicketsByStatus(status: String): Int

    @Query("UPDATE support_tickets SET status = :status WHERE id = :ticketId")
    suspend fun updateSupportTicketStatus(ticketId: String, status: String)

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    suspend fun getAllReports(): List<ReportEntity>

    @Query("SELECT * FROM reports WHERE status = :status ORDER BY createdAt DESC")
    suspend fun getReportsByStatus(status: String): List<ReportEntity>

    @Query("SELECT * FROM reports WHERE targetId = :targetId ORDER BY createdAt DESC")
    suspend fun getReportsForTarget(targetId: String): List<ReportEntity>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countAllNotifications(): Int

    // Admin Audit Logs
    @Query("SELECT * FROM admin_audit_logs ORDER BY createdAt DESC")
    suspend fun getAllAuditLogs(): List<AdminAuditLogEntity>

    @Query("SELECT COUNT(*) FROM admin_audit_logs")
    suspend fun countAuditLogs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AdminAuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AdminAuditLogEntity>)

    // Admin Reason Templates
    @Query("SELECT * FROM admin_reason_templates ORDER BY category ASC, usageCount DESC")
    suspend fun getAllReasonTemplates(): List<AdminReasonTemplateEntity>

    @Query("SELECT * FROM admin_reason_templates WHERE category = :category ORDER BY usageCount DESC")
    suspend fun getReasonTemplatesByCategory(category: String): List<AdminReasonTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReasonTemplate(template: AdminReasonTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReasonTemplates(templates: List<AdminReasonTemplateEntity>)

    @Query("DELETE FROM admin_reason_templates WHERE id = :id")
    suspend fun deleteReasonTemplate(id: String)

    @Query("UPDATE admin_reason_templates SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementReasonUsage(id: String)

    // Admin Moderators & Permissions
    @Query("SELECT * FROM admin_moderators ORDER BY isActive DESC, roleTitle ASC")
    suspend fun getAllModerators(): List<AdminModeratorEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModerator(moderator: AdminModeratorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModerators(moderators: List<AdminModeratorEntity>)

    @Query("DELETE FROM admin_moderators WHERE id = :id")
    suspend fun deleteModerator(id: String)
}

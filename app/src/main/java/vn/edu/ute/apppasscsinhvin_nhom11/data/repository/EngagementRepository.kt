package vn.edu.ute.apppasscsinhvin_nhom11.data.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SessionManager
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.UniTradeDatabase
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminAuditLogEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminModeratorEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminReasonTemplateEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AppointmentEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.BuyDemandEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatMessageEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ChatThreadEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ComboItemEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.DemandMatchEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.NotificationSettingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReviewEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SearchHistoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SupportTicketEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.remote.SqlServerSyncClient

data class ChatThreadDisplay(
    val thread: ChatThreadEntity,
    val partner: UserEntity?,
    val activeAppointment: AppointmentEntity?,
    val isBuyingByCurrentUser: Boolean
)

data class ReviewDisplay(
    val review: ReviewEntity,
    val partner: UserEntity?
)

data class AdminComboModerationDisplay(
    val combo: ListingEntity,
    val seller: UserEntity?,
    val items: List<ComboItemEntity>
)

data class AdminDemandModerationDisplay(
    val demand: BuyDemandEntity,
    val buyer: UserEntity?
)

data class AdminDashboardStats(
    val pendingSingleListings: Int,
    val aiFlaggedSingleListings: Int,
    val openReports: Int,
    val removedListings: Int,
    val revisionListings: Int,
    val pendingCombos: Int,
    val pendingDemands: Int,
    val pendingVerifications: Int,
    val approvedVerifications: Int,
    val totalStudents: Int
)

data class AdminChartPoint(
    val label: String,
    val listingsCount: Int,
    val transactionsCount: Int
) {
    val total: Int get() = listingsCount + transactionsCount
}

data class AdminDashboardOverview(
    val adminName: String,
    val adminEmail: String,
    val stats: AdminDashboardStats,
    val activeListingsCount: Int,
    val totalListingsCount: Int,
    val verifiedStudentsCount: Int,
    val totalCo2SavedKg: Double,
    val totalItemsTraded: Int,
    val pendingVerifications: List<StudentVerificationEntity>,
    val topPendingListings: List<Pair<ListingEntity, UserEntity?>>,
    val topOpenReports: List<ReportEntity>,
    val topPendingDemands: List<AdminDemandModerationDisplay>,
    val weeklyPoints: List<AdminChartPoint>,
    val monthlyPoints: List<AdminChartPoint>
)

data class AdminStudentDirectoryItem(
    val user: UserEntity,
    val latestVerification: StudentVerificationEntity?,
    val activeListingsCount: Int
)

data class AdminStudentManagementData(
    val items: List<AdminStudentDirectoryItem>,
    val allCount: Int,
    val pendingCount: Int,
    val verifiedCount: Int,
    val flaggedOrRejectedCount: Int,
    val universities: List<String>
)

data class AdminModerationDetailBundle(
    val listing: ListingEntity,
    val seller: UserEntity?,
    val comboItems: List<ComboItemEntity>,
    val reports: List<ReportEntity>,
    val appeals: List<SupportTicketEntity>,
    val sellerActiveCount: Int
)

data class AdminReportFeedDisplay(
    val report: ReportEntity,
    val listing: ListingEntity?,
    val seller: UserEntity?,
    val reporter: UserEntity?
)

data class AdminSupportTicketDisplay(
    val ticket: SupportTicketEntity,
    val user: UserEntity?
)

data class AdminReportsHubData(
    val reports: List<AdminReportFeedDisplay>,
    val tickets: List<AdminSupportTicketDisplay>,
    val openReportsCount: Int,
    val openTicketsCount: Int,
    val removedCount: Int,
    val resolvedCount: Int
)

data class AdminSystemDbSummary(
    val adminUser: UserEntity,
    val studentCount: Int,
    val listingCount: Int,
    val demandCount: Int,
    val verificationCount: Int,
    val reportCount: Int,
    val ticketCount: Int,
    val notificationCount: Int,
    val auditLogCount: Int = 0,
    val reasonTemplateCount: Int = 0,
    val moderatorCount: Int = 0
)

data class AdminCampusBreakdown(
    val campusId: String,
    val campusName: String,
    val shortName: String,
    val studentCount: Int,
    val verifiedCount: Int,
    val activeListings: Int,
    val pendingListings: Int
)

data class AdminCategoryBreakdown(
    val categoryId: String,
    val categoryName: String,
    val activeCount: Int,
    val pendingCount: Int
)

data class AdminAnalyticsSummary(
    val totalStudents: Int,
    val totalActiveListings: Int,
    val totalPendingQueue: Int,
    val totalAuditLogs: Int,
    val campusStats: List<AdminCampusBreakdown>,
    val categoryStats: List<AdminCategoryBreakdown>
)

object EngagementRepository {

    private suspend fun db(context: Context): UniTradeDatabase {
        val database = UniTradeDatabase.getInstance(context)
        DatabaseSeeder.ensureSeeded(context, database)
        return database
    }

    // ==================== BUY DEMANDS & AUTO-MATCHING ====================

    suspend fun getMyDemands(context: Context, statusFilter: String? = null): List<BuyDemandEntity> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val all = if (statusFilter == null) {
                database.engagementDao().getDemandsByBuyer(userId)
            } else {
                database.engagementDao().getDemandsByBuyerAndStatus(userId, statusFilter)
            }
            // Ensure each active demand has updated matches
            all.filter { it.status != "HIDDEN" }
        }

    suspend fun getDemandById(context: Context, demandId: String): BuyDemandEntity? =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().getDemandById(demandId)
        }

    suspend fun getDemandQuota(context: Context): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val activeCount = database.engagementDao().countActiveDemands(userId)
        val publicCount = database.engagementDao().countPublicDemands(userId)
        activeCount to publicCount
    }

    suspend fun createBuyDemand(
        context: Context,
        itemName: String,
        categoryName: String,
        minCondition: String,
        maxPrice: Long,
        acceptCombo: Boolean,
        schoolsCsv: String,
        durationDays: Int,
        visibility: String,
        notes: String
    ): BuyDemandEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        val now = System.currentTimeMillis()
        val categoryId = when {
            categoryName.contains("Sách", true) -> "books"
            categoryName.contains("điện tử", true) -> "electronics"
            categoryName.contains("KTX", true) || categoryName.contains("trọ", true) -> "dorm"
            categoryName.contains("Dụng cụ", true) -> "tools"
            else -> "books"
        }
        val aiCheck = ProductRepository.evaluateListingAiModeration(itemName, notes, maxPrice)
        val demandStatus = if (aiCheck.first) "FLAGGED" else "PENDING"
        val demand = BuyDemandEntity(
            id = "dem_${now}",
            buyerId = userId,
            itemName = itemName.trim(),
            categoryId = categoryId,
            categoryName = categoryName,
            minCondition = minCondition,
            maxPrice = maxPrice,
            acceptCombo = acceptCombo,
            schoolsCsv = schoolsCsv.ifBlank { "ĐH Bách khoa, KTX Khu A" },
            durationDays = durationDays,
            visibility = visibility,
            notes = notes.trim(),
            status = demandStatus,
            aiFlagged = aiCheck.first,
            aiFlagReason = aiCheck.second,
            createdAt = now,
            expiresAt = now + durationDays.toLong() * 86_400_000L
        )
        database.engagementDao().insertDemand(demand)

        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_dem_${now}",
                userId = userId,
                category = "SYSTEM",
                type = "MODERATION_PENDING",
                tagLabel = if (aiCheck.first) "Cần kiểm tra" else "Nhu cầu chờ duyệt",
                title = if (aiCheck.first) {
                    "Nhu cầu \"${demand.itemName}\" đang được kiểm tra"
                } else {
                    "Đã gửi nhu cầu \"${demand.itemName}\" chờ duyệt"
                },
                body = if (aiCheck.first) {
                    "Hệ thống AI ghi nhận: ${aiCheck.second ?: "nội dung cần Admin rà soát trước khi quét gợi ý."}"
                } else {
                    "Yêu cầu mua dưới ${SecurityUtils.formatVndCompact(demand.maxPrice)} đã gửi tới BQT UniTrade."
                },
                refType = "DEMAND",
                refId = demand.id,
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        demand
    }

    private suspend fun matchDemandWithActiveListings(database: UniTradeDatabase, demand: BuyDemandEntity) {
        val activeListings = database.catalogDao().getAllActiveListings()
        val tokens = SecurityUtils.normalizeText(demand.itemName)
            .split("\\s+".toRegex())
            .filter { it.length >= 2 }
        val matches = activeListings.filter { l ->
            l.sellerId != demand.buyerId &&
                l.price <= demand.maxPrice &&
                (demand.acceptCombo || l.listingType == "SINGLE") &&
                (tokens.any { t -> l.normalizedTitle.contains(t) } || l.categoryId == demand.categoryId)
        }.take(5)
        if (matches.isNotEmpty()) {
            database.engagementDao().insertDemandMatches(
                matches.map { DemandMatchEntity(demandId = demand.id, listingId = it.id) }
            )
        }
    }

    suspend fun getDemandMatches(context: Context, demandId: String): List<Pair<ListingEntity, UserEntity?>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val demand = database.engagementDao().getDemandById(demandId)
            var matched = database.engagementDao().getMatchedListingsForDemand(demandId)
            if (matched.isEmpty() && demand != null) {
                matchDemandWithActiveListings(database, demand)
                matched = database.engagementDao().getMatchedListingsForDemand(demandId)
            }
            matched.map { listing -> listing to database.userDao().getUserById(listing.sellerId) }
        }

    suspend fun getMatchCountForDemand(context: Context, demandId: String): Int =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().countMatchesForDemand(demandId)
        }

    suspend fun dismissDemandMatch(context: Context, demandId: String, listingId: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().dismissDemandMatch(demandId, listingId)
        }

    suspend fun updateDemandStatus(context: Context, demandId: String, status: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().updateDemandStatus(demandId, status)
        }

    suspend fun toggleDemandPause(context: Context, demandId: String, paused: Boolean) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().setDemandAlertPaused(demandId, paused)
        }

    suspend fun deleteDemand(context: Context, demandId: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().deleteDemand(demandId)
        }

    // ==================== CHAT & APPOINTMENTS ====================

    suspend fun getInboxThreads(context: Context, filter: String = "ALL"): List<ChatThreadDisplay> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val threads = database.engagementDao().getThreadsForUser(userId)
            val apptThreads = database.engagementDao().getActiveAppointmentThreadIds(userId).toSet()

            val mapped = threads.map { t ->
                val partnerId = if (t.buyerId == userId) t.sellerId else t.buyerId
                val partner = database.userDao().getUserById(partnerId)
                val appt = database.engagementDao().getLatestAppointmentForThread(t.id)
                ChatThreadDisplay(
                    thread = t,
                    partner = partner,
                    activeAppointment = appt,
                    isBuyingByCurrentUser = t.buyerId == userId
                )
            }

            when (filter) {
                "BUYING" -> mapped.filter { it.isBuyingByCurrentUser }
                "SELLING" -> mapped.filter { !it.isBuyingByCurrentUser }
                "APPOINTMENTS" -> mapped.filter { it.thread.id in apptThreads || it.activeAppointment != null }
                else -> mapped
            }
        }

    suspend fun getOrCreateThread(
        context: Context,
        partnerId: String? = null,
        partnerName: String = "Trần Hoàng Nam",
        listingId: String? = null,
        listingTitle: String = "Giáo trình Giải tích 1 & 2"
    ): ChatThreadDisplay = withContext(Dispatchers.IO) {
        val database = db(context)
        val currentUserId = SessionManager.getCurrentUserId(context)

        val resolvedListing = when {
            !listingId.isNullOrBlank() -> database.catalogDao().getListingById(listingId)
            listingTitle.isNotBlank() -> database.catalogDao().getListingByTitle(listingTitle)
            else -> null
        }

        val resolvedPartner = when {
            !partnerId.isNullOrBlank() && partnerId != currentUserId -> database.userDao().getUserById(partnerId)
            resolvedListing != null && resolvedListing.sellerId != currentUserId -> database.userDao().getUserById(resolvedListing.sellerId)
            else -> database.userDao().getPotentialPartners(currentUserId)
                .firstOrNull { it.fullName.equals(partnerName, true) }
                ?: database.userDao().getUserById("u_hoangnam")
        } ?: UserEntity(
            id = "u_hoangnam",
            email = "hoangnam@dut.udn.vn",
            passwordHash = "",
            fullName = partnerName,
            nickname = partnerName.substringAfterLast(" "),
            studentId = "2112088",
            university = "Đại học Bách khoa – ĐH Đà Nẵng",
            campusId = "campus_bk",
            faculty = "Khoa CNTT",
            batch = "K66",
            bio = "",
            preferredAddress = "Sảnh KTX Khu A",
            phone = "0912345678",
            avatarResName = "img_detail_seller_avatar"
        )

        val cleanTitle = resolvedListing?.title ?: listingTitle
        val existing = database.engagementDao().findThreadBetweenUsers(currentUserId, resolvedPartner.id, cleanTitle)
            ?: database.engagementDao().findThreadBetweenUsers(currentUserId, resolvedPartner.id, "")

        if (existing != null) {
            val appt = database.engagementDao().getLatestAppointmentForThread(existing.id)
            return@withContext ChatThreadDisplay(existing, resolvedPartner, appt, existing.buyerId == currentUserId)
        }

        val now = System.currentTimeMillis()
        val newThread = ChatThreadEntity(
            id = "th_${now}",
            listingId = resolvedListing?.id,
            listingTitle = cleanTitle,
            listingPrice = resolvedListing?.price ?: 0L,
            listingImageResName = resolvedListing?.primaryImageResName ?: "img_product_giai_tich",
            buyerId = currentUserId,
            sellerId = resolvedPartner.id,
            lastMessage = "Bắt đầu trao đổi về $cleanTitle",
            lastMessageAt = now,
            lastTimeLabel = "Vừa xong",
            unreadCount = 0
        )
        database.engagementDao().insertThread(newThread)
        ChatThreadDisplay(newThread, resolvedPartner, null, true)
    }

    suspend fun getThreadById(context: Context, threadId: String): ChatThreadDisplay? =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val t = database.engagementDao().getThreadById(threadId) ?: return@withContext null
            val partnerId = if (t.buyerId == userId) t.sellerId else t.buyerId
            val partner = database.userDao().getUserById(partnerId)
            val appt = database.engagementDao().getLatestAppointmentForThread(t.id)
            ChatThreadDisplay(t, partner, appt, t.buyerId == userId)
        }

    suspend fun getThreadMessages(context: Context, threadId: String): List<ChatMessageEntity> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            database.engagementDao().markThreadRead(threadId)
            database.engagementDao().markMessagesRead(threadId, userId)
            database.engagementDao().getMessagesForThread(threadId)
        }

    suspend fun sendMessage(
        context: Context,
        threadId: String,
        content: String,
        senderIdOverride: String? = null
    ): ChatMessageEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val senderId = senderIdOverride ?: SessionManager.getCurrentUserId(context)
        val now = System.currentTimeMillis()
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = now }
        val timeLabel = String.format("%02d:%02d", cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))

        val msg = ChatMessageEntity(
            id = "msg_${now}_${(100..999).random()}",
            threadId = threadId,
            senderId = senderId,
            messageType = "TEXT",
            content = content.trim(),
            isRead = senderIdOverride == null,
            createdAt = now,
            timeLabel = timeLabel
        )
        database.engagementDao().insertMessage(msg)
        database.engagementDao().updateThreadPreview(threadId, content.trim(), now, timeLabel, 0)
        msg
    }

    suspend fun setThreadPinned(context: Context, threadId: String, pinned: Boolean) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().setThreadPinned(threadId, pinned)
        }

    suspend fun setThreadMuted(context: Context, threadId: String, muted: Boolean) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().setThreadMuted(threadId, muted)
        }

    suspend fun scheduleAppointment(
        context: Context,
        threadId: String,
        listingId: String?,
        listingTitle: String,
        receiverId: String,
        dateText: String,
        timeText: String,
        locationHub: String,
        note: String
    ): AppointmentEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val currentUser = AuthRepository.getCurrentUser(context)
        val proposerId = currentUser?.id ?: SessionManager.getCurrentUserId(context)
        val now = System.currentTimeMillis()

        val existingAppt = database.engagementDao().getLatestAppointmentForThread(threadId)
        val appt = if (existingAppt != null && (existingAppt.status == "PENDING" || existingAppt.status == "RESCHEDULED")) {
            database.engagementDao().updateAppointmentDetails(
                existingAppt.id, dateText, timeText, locationHub, note, "RESCHEDULED"
            )
            existingAppt.copy(
                scheduledDateText = dateText,
                scheduledTimeText = timeText,
                locationHub = locationHub,
                note = note,
                status = "RESCHEDULED"
            )
        } else {
            val created = AppointmentEntity(
                id = "appt_${now}",
                threadId = threadId,
                listingId = listingId,
                listingTitle = listingTitle,
                proposerId = proposerId,
                receiverId = receiverId,
                scheduledDateText = dateText,
                scheduledTimeText = timeText,
                locationHub = locationHub,
                note = note,
                status = "PENDING",
                createdAt = now
            )
            database.engagementDao().insertAppointment(created)
            created
        }

        val summary = "📅 Đã đề xuất lịch hẹn: $timeText $dateText tại $locationHub" +
            if (note.isNotBlank()) " ($note)" else ""
        database.engagementDao().insertMessage(
            ChatMessageEntity(
                id = "msg_appt_${now}",
                threadId = threadId,
                senderId = proposerId,
                messageType = "APPOINTMENT",
                content = summary,
                appointmentId = appt.id,
                isRead = true,
                createdAt = now,
                timeLabel = "Vừa xong"
            )
        )
        database.engagementDao().updateThreadPreview(threadId, summary, now, "Vừa xong", 0)

        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_appt_${now}",
                userId = proposerId,
                category = "TRADE",
                type = "APPOINTMENT",
                tagLabel = "Lịch hẹn đã gửi",
                title = "Đã gửi lịch hẹn giao dịch",
                body = "Bạn đã hẹn $timeText $dateText tại $locationHub cho món \"$listingTitle\".",
                refType = "APPOINTMENT",
                refId = appt.id,
                extraMeta2 = threadId,
                actionLabel = "Xem chi tiết",
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        appt
    }

    suspend fun respondAppointment(context: Context, appointmentId: String, newStatus: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val appt = database.engagementDao().getAppointmentById(appointmentId) ?: return@withContext
            database.engagementDao().updateAppointmentStatus(appointmentId, newStatus)
            val now = System.currentTimeMillis()

            val msgText = if (newStatus == "CONFIRMED") {
                "✓ Đã xác nhận lịch hẹn: ${appt.scheduledTimeText} ${appt.scheduledDateText} tại ${appt.locationHub}"
            } else {
                "✕ Đã từ chối / hủy lịch hẹn ${appt.scheduledTimeText} tại ${appt.locationHub}"
            }
            database.engagementDao().insertMessage(
                ChatMessageEntity(
                    id = "msg_resp_${now}",
                    threadId = appt.threadId,
                    senderId = userId,
                    messageType = "SYSTEM",
                    content = msgText,
                    appointmentId = appointmentId,
                    isRead = true,
                    createdAt = now,
                    timeLabel = "Vừa xong"
                )
            )
            database.engagementDao().updateThreadPreview(appt.threadId, msgText, now, "Vừa xong", 0)
            database.engagementDao().updateAppointmentNotificationState(
                refId = appointmentId,
                actionLabel = if (newStatus == "CONFIRMED") "Đã xác nhận ✓" else "Đã từ chối",
                secondaryActionLabel = "Mở chat",
                tagLabel = if (newStatus == "CONFIRMED") "Đã chốt hẹn" else "Đã hủy hẹn"
            )
        }

    // ==================== REVIEWS ====================

    suspend fun getMyReviews(context: Context): Pair<List<ReviewDisplay>, List<ReviewDisplay>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            val received = database.engagementDao().getReviewsReceived(userId).map { rev ->
                ReviewDisplay(rev, database.userDao().getUserById(rev.reviewerId))
            }
            val written = database.engagementDao().getReviewsWritten(userId).map { rev ->
                ReviewDisplay(rev, database.userDao().getUserById(rev.revieweeId))
            }
            received to written
        }

    suspend fun getSellerReviews(context: Context, sellerId: String): List<ReviewDisplay> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().getReviewsReceived(sellerId).map { rev ->
                ReviewDisplay(rev, database.userDao().getUserById(rev.reviewerId))
            }
        }

    suspend fun submitTransactionReview(
        context: Context,
        transactionId: String?,
        listingId: String?,
        listingTitle: String,
        listingPriceText: String,
        partnerId: String?,
        partnerName: String,
        rating: Int,
        tags: List<String>,
        comment: String
    ): ReviewEntity = withContext(Dispatchers.IO) {
        val database = db(context)
        val currentUserId = SessionManager.getCurrentUserId(context)
        val partner = when {
            !partnerId.isNullOrBlank() -> database.userDao().getUserById(partnerId)
            else -> database.userDao().getPotentialPartners(currentUserId)
                .firstOrNull { it.fullName.equals(partnerName, true) }
                ?: database.userDao().getUserById("u_hoangnam")
        }
        val revieweeId = partner?.id ?: "u_hoangnam"
        val now = System.currentTimeMillis()
        val review = ReviewEntity(
            id = "rev_${now}",
            transactionId = transactionId,
            listingId = listingId,
            listingTitle = listingTitle,
            listingPriceText = listingPriceText,
            listingImageResName = "img_listing_giai_tich",
            reviewerId = currentUserId,
            revieweeId = revieweeId,
            rating = rating,
            tagsCsv = tags.joinToString(","),
            comment = comment.trim(),
            createdAt = now,
            timeAgoLabel = "Vừa xong"
        )
        database.engagementDao().insertReview(review)

        // Recalculate rating stats for reviewee
        val allReceived = database.engagementDao().getReviewsReceived(revieweeId)
        if (allReceived.isNotEmpty()) {
            val avg = allReceived.map { it.rating }.average()
            val posRate = (allReceived.count { it.rating >= 4 } * 100) / allReceived.size
            database.userDao().updateRatingStats(
                revieweeId,
                Math.round(avg * 10.0) / 10.0,
                allReceived.size,
                posRate
            )
        }

        database.engagementDao().insertNotification(
            NotificationEntity(
                id = "noti_rev_${now}",
                userId = currentUserId,
                category = "TRADE",
                type = "REVIEW",
                tagLabel = "Đánh giá hoàn tất",
                title = "Đã gửi đánh giá ${rating}★ cho ${partner?.fullName ?: partnerName}",
                body = "Cảm ơn bạn đã đóng góp đánh giá cho giao dịch \"$listingTitle\".",
                refType = "REVIEW",
                refId = review.id,
                isRead = false,
                timeBucket = "HÔM NAY",
                timeLabel = "Vừa xong"
            )
        )
        review
    }

    suspend fun replyToReview(context: Context, reviewId: String, replyText: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().updateReviewReply(reviewId, replyText.trim(), System.currentTimeMillis())
        }

    suspend fun reportReview(context: Context, reviewId: String, listingTitle: String, reason: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().insertReport(
                ReportEntity(
                    id = "rep_rev_${System.currentTimeMillis()}",
                    reporterId = SessionManager.getCurrentUserId(context),
                    targetType = "REVIEW",
                    targetId = reviewId,
                    targetTitle = listingTitle,
                    reason = reason
                )
            )
        }

    // ==================== NOTIFICATIONS & SETTINGS ====================

    suspend fun getNotifications(context: Context, categoryFilter: String = "ALL"): List<NotificationEntity> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val all = database.engagementDao().getNotificationsForUser(SessionManager.getCurrentUserId(context))
            when (categoryFilter) {
                "TRADE" -> all.filter { it.category == "TRADE" }
                "LISTING" -> all.filter { it.category == "LISTING" }
                "SYSTEM" -> all.filter { it.category == "SYSTEM" }
                "ALERT" -> all.filter { it.category == "ALERT" || it.type == "MATCH_ALERT" || it.type == "MODERATION_REVISION" }
                else -> all
            }
        }

    suspend fun markAllNotificationsRead(context: Context) = withContext(Dispatchers.IO) {
        db(context).engagementDao().markAllNotificationsRead(SessionManager.getCurrentUserId(context))
    }

    suspend fun markNotificationRead(context: Context, id: String) = withContext(Dispatchers.IO) {
        db(context).engagementDao().markNotificationRead(id)
    }

    suspend fun getNotificationSettings(context: Context): NotificationSettingEntity =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val userId = SessionManager.getCurrentUserId(context)
            database.engagementDao().getNotificationSetting(userId)
                ?: NotificationSettingEntity(userId = userId).also {
                    database.engagementDao().upsertNotificationSetting(it)
                }
        }

    suspend fun saveNotificationSettings(context: Context, setting: NotificationSettingEntity) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().upsertNotificationSetting(setting)
        }

    // ==================== SEARCH HISTORY ====================

    suspend fun getRecentSearches(context: Context): List<SearchHistoryEntity> =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().getRecentSearches(SessionManager.getCurrentUserId(context))
        }

    suspend fun saveSearchQuery(context: Context, query: String) = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isEmpty()) return@withContext
        val database = db(context)
        val userId = SessionManager.getCurrentUserId(context)
        database.engagementDao().deleteSearchHistoryByQuery(userId, clean)
        database.engagementDao().insertSearchHistory(
            SearchHistoryEntity(
                userId = userId,
                query = clean,
                normalizedQuery = SecurityUtils.normalizeText(clean),
                searchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeSearchQuery(context: Context, query: String) = withContext(Dispatchers.IO) {
        db(context).engagementDao().deleteSearchHistoryByQuery(SessionManager.getCurrentUserId(context), query)
    }

    suspend fun clearSearchHistory(context: Context) = withContext(Dispatchers.IO) {
        db(context).engagementDao().clearSearchHistory(SessionManager.getCurrentUserId(context))
    }

    // ==================== ADMIN MODERATION & SUPPORT ====================

    suspend fun getVerificationsForAdmin(context: Context, statusFilter: String, query: String = ""): Pair<List<StudentVerificationEntity>, Triple<Int, Int, Int>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val all = database.userDao().getAllVerifications()
            val pendingCount = all.count { it.status == "PENDING" }
            val approvedCount = all.count { it.status == "APPROVED" }
            val rejectedCount = all.count { it.status == "REJECTED" }
            val filtered = all.filter { it.status == statusFilter }
                .filter {
                    query.isBlank() ||
                        SecurityUtils.normalizeText(it.submittedName).contains(SecurityUtils.normalizeText(query)) ||
                        it.submittedStudentId.contains(query.trim(), true) ||
                        it.campusEmail.contains(query.trim(), true)
                }
            filtered to Triple(pendingCount, approvedCount, rejectedCount)
        }

    suspend fun getAdminStudentManagementData(
        context: Context,
        filterTab: String,
        query: String = "",
        universityFilter: String? = null
    ): AdminStudentManagementData = withContext(Dispatchers.IO) {
        val database = db(context)
        val usr = database.userDao()
        val cat = database.catalogDao()

        val students = usr.getAllStudents()
        val allVerifications = usr.getAllVerifications()
        val latestVerifByUser = mutableMapOf<String, StudentVerificationEntity>()
        for (v in allVerifications) {
            if (!latestVerifByUser.containsKey(v.userId)) {
                latestVerifByUser[v.userId] = v
            }
        }

        val combined = students.map { s ->
            val v = latestVerifByUser[s.id]
            val activeListings = cat.countActiveListingsBySeller(s.id)
            AdminStudentDirectoryItem(
                user = s,
                latestVerification = v,
                activeListingsCount = activeListings
            )
        }

        fun isPendingItem(item: AdminStudentDirectoryItem): Boolean =
            item.latestVerification?.status == "PENDING" || item.user.verificationStatus == "PENDING"

        fun isFlaggedOrRejected(item: AdminStudentDirectoryItem): Boolean =
            item.user.warningCount > 0 ||
                item.user.verificationStatus == "REJECTED" ||
                item.latestVerification?.status == "REJECTED"

        fun isVerifiedItem(item: AdminStudentDirectoryItem): Boolean =
            item.user.verificationStatus == "VERIFIED" && !isPendingItem(item)

        val universities = students.mapNotNull { it.university.takeIf { u -> u.isNotBlank() } }.distinct().sorted()
        val campusScoped = if (universityFilter.isNullOrBlank() || universityFilter == "ALL") {
            combined
        } else {
            combined.filter { it.user.university.equals(universityFilter, ignoreCase = true) }
        }

        val allCount = campusScoped.size
        val pendingCount = campusScoped.count { isPendingItem(it) }
        val verifiedCount = campusScoped.count { isVerifiedItem(it) }
        val flaggedCount = campusScoped.count { isFlaggedOrRejected(it) }

        val normQuery = SecurityUtils.normalizeText(query)
        val tabFiltered = when (filterTab) {
            "PENDING" -> campusScoped.filter { isPendingItem(it) }
            "APPROVED", "VERIFIED" -> campusScoped.filter { isVerifiedItem(it) }
            "REJECTED", "FLAGGED" -> campusScoped.filter { isFlaggedOrRejected(it) }
            else -> campusScoped
        }.filter { item ->
            normQuery.isEmpty() ||
                SecurityUtils.normalizeText(item.user.fullName).contains(normQuery) ||
                item.user.studentId.contains(query.trim(), true) ||
                item.user.email.contains(query.trim(), true) ||
                SecurityUtils.normalizeText(item.user.university).contains(normQuery) ||
                SecurityUtils.normalizeText(item.user.faculty).contains(normQuery) ||
                (item.latestVerification?.submittedStudentId?.contains(query.trim(), true) == true)
        }.sortedWith(
            compareBy<AdminStudentDirectoryItem>(
                {
                    when {
                        isPendingItem(it) -> 0
                        isFlaggedOrRejected(it) -> 1
                        isVerifiedItem(it) -> 2
                        else -> 3
                    }
                },
                { -it.user.warningCount },
                { -it.user.ratingAvg }
            )
        )

        AdminStudentManagementData(
            items = tabFiltered,
            allCount = allCount,
            pendingCount = pendingCount,
            verifiedCount = verifiedCount,
            flaggedOrRejectedCount = flaggedCount,
            universities = universities
        )
    }

    suspend fun approveStudentDirectByAdmin(context: Context, user: UserEntity, existingReq: StudentVerificationEntity?) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val now = System.currentTimeMillis()
            if (existingReq != null) {
                database.userDao().updateVerificationDecision(existingReq.id, "APPROVED", null, now)
            } else {
                database.userDao().insertVerification(
                    StudentVerificationEntity(
                        id = "#UN-${now % 1000000}",
                        userId = user.id,
                        submittedName = user.fullName,
                        submittedStudentId = user.studentId,
                        campusEmail = user.email,
                        university = user.university,
                        faculty = user.faculty,
                        status = "APPROVED",
                        submittedAt = now,
                        reviewedAt = now
                    )
                )
            }
            database.userDao().updateVerificationStatus(user.id, "VERIFIED")
            recordAdminAudit(
                database,
                actionType = "APPROVE_STUDENT",
                targetType = "STUDENT",
                targetId = user.id,
                targetTitle = "${user.fullName} (${user.studentId})",
                detailNote = "Phê duyệt xác minh thẻ SV & cấp tick xanh trực tiếp."
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_adm_ap_${now}",
                    userId = user.id,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "BQT Đã duyệt",
                    title = "Xác minh thẻ sinh viên thành công!",
                    body = "Chúc mừng ${user.fullName}! Tài khoản của bạn đã được cấp tick xanh sinh viên.",
                    refType = "VERIFICATION",
                    refId = existingReq?.id ?: user.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun warnStudentByAdmin(context: Context, student: UserEntity, reason: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.userDao().incrementWarningCount(student.id)
            recordAdminAudit(
                database,
                actionType = "WARN_STUDENT",
                targetType = "STUDENT",
                targetId = student.id,
                targetTitle = "${student.fullName} (${student.studentId})",
                detailNote = "Cảnh cáo tài khoản: ${reason.trim()}"
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_adm_warn_usr_${System.currentTimeMillis()}",
                    userId = student.id,
                    category = "SYSTEM",
                    type = "MODERATION_REVISION",
                    tagLabel = "Cảnh cáo tài khoản",
                    title = "Ban Quản trị gửi cảnh báo đến tài khoản của bạn",
                    body = "Lý do: ${reason.trim()}. Vui lòng tuân thủ quy tắc cộng đồng UniTrade để tránh bị hạn chế.",
                    refType = "SYSTEM",
                    refId = student.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun clearStudentWarningsByAdmin(context: Context, student: UserEntity) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.userDao().setWarningCount(student.id, 0)
            recordAdminAudit(
                database,
                actionType = "APPROVE_STUDENT",
                targetType = "STUDENT",
                targetId = student.id,
                targetTitle = "${student.fullName} (${student.studentId})",
                detailNote = "Gỡ bỏ toàn bộ cảnh cáo tài khoản sinh viên."
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_adm_clr_${System.currentTimeMillis()}",
                    userId = student.id,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "Đã gỡ cảnh cáo",
                    title = "Tài khoản sinh viên đã được khôi phục uy tín",
                    body = "Ban Quản trị đã gỡ bỏ cảnh cáo trên tài khoản ${student.fullName}.",
                    refType = "SYSTEM",
                    refId = student.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun approveStudentVerification(context: Context, request: StudentVerificationEntity) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.userDao().updateVerificationDecision(request.id, "APPROVED", null, System.currentTimeMillis())
            database.userDao().updateVerificationStatus(request.userId, "VERIFIED")
            recordAdminAudit(
                database,
                actionType = "APPROVE_STUDENT",
                targetType = "STUDENT",
                targetId = request.userId,
                targetTitle = "${request.submittedName} (${request.submittedStudentId})",
                detailNote = "Duyệt hồ sơ thẻ sinh viên #${request.id}."
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_adm_ap_${System.currentTimeMillis()}",
                    userId = request.userId,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "BQT Đã duyệt",
                    title = "Xác minh thẻ sinh viên thành công!",
                    body = "Thẻ sinh viên ${request.submittedName} (MSSV: ${request.submittedStudentId}) đã được BQT phê duyệt.",
                    refType = "VERIFICATION",
                    refId = request.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun rejectStudentVerification(context: Context, request: StudentVerificationEntity, reason: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.userDao().updateVerificationDecision(request.id, "REJECTED", reason, System.currentTimeMillis())
            database.userDao().updateVerificationStatus(request.userId, "REJECTED")
            recordAdminAudit(
                database,
                actionType = "REJECT_STUDENT",
                targetType = "STUDENT",
                targetId = request.userId,
                targetTitle = "${request.submittedName} (${request.submittedStudentId})",
                detailNote = "Từ chối thẻ SV: $reason"
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_adm_rej_${System.currentTimeMillis()}",
                    userId = request.userId,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "Cần bổ sung",
                    title = "Hồ sơ xác minh sinh viên bị từ chối",
                    body = "Lý do: $reason. Vui lòng chụp lại rõ nét và gửi lại.",
                    refType = "VERIFICATION",
                    refId = request.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun getAdminDashboardStats(context: Context): AdminDashboardStats = withContext(Dispatchers.IO) {
        val database = db(context)
        val cat = database.catalogDao()
        val eng = database.engagementDao()
        val usr = database.userDao()
        AdminDashboardStats(
            pendingSingleListings = cat.countSingleListingsByStatus("PENDING"),
            aiFlaggedSingleListings = cat.countAiFlaggedSingleListings(),
            openReports = eng.countReportsByTypeAndStatus("LISTING", "OPEN"),
            removedListings = cat.countSingleListingsByStatus("REMOVED"),
            revisionListings = cat.countSingleListingsByStatus("REVISION"),
            pendingCombos = cat.countPendingCombos(),
            pendingDemands = eng.getPendingOrFlaggedDemands().size,
            pendingVerifications = usr.countVerificationsByStatus("PENDING"),
            approvedVerifications = usr.countVerificationsByStatus("APPROVED"),
            totalStudents = usr.getStudentCount()
        )
    }

    suspend fun getAdminDashboardOverview(context: Context): AdminDashboardOverview = withContext(Dispatchers.IO) {
        val database = db(context)
        val cat = database.catalogDao()
        val eng = database.engagementDao()
        val usr = database.userDao()

        val adminUser = usr.getAdminUser() ?: DatabaseSeeder.ensureAdminAccount(context)
        val stats = AdminDashboardStats(
            pendingSingleListings = cat.countSingleListingsByStatus("PENDING"),
            aiFlaggedSingleListings = cat.countAiFlaggedSingleListings(),
            openReports = eng.countReportsByTypeAndStatus("LISTING", "OPEN"),
            removedListings = cat.countSingleListingsByStatus("REMOVED"),
            revisionListings = cat.countSingleListingsByStatus("REVISION"),
            pendingCombos = cat.countPendingCombos(),
            pendingDemands = eng.getPendingOrFlaggedDemands().size,
            pendingVerifications = usr.countVerificationsByStatus("PENDING"),
            approvedVerifications = usr.countVerificationsByStatus("APPROVED"),
            totalStudents = usr.getStudentCount()
        )

        val activeListings = cat.countListingsByStatus("ACTIVE")
        val totalListings = cat.countAllListings().coerceAtLeast(activeListings)
        val verifiedStudents = usr.countStudentsByVerificationStatus("VERIFIED")
        val txCount = eng.countAllTransactions()
        val sumCo2 = usr.sumTotalCo2SavedKg()
        val sumTraded = usr.sumTotalItemsTraded().coerceAtLeast(txCount)

        val pendingVerifList = usr.getVerificationsByStatus("PENDING")
        val topCandidates = cat.getTopModerationCandidates().map { listing ->
            listing to usr.getUserById(listing.sellerId)
        }
        val topReports = eng.getReportsByTypeAndStatus("LISTING", "OPEN").take(3)
        val topDemands = eng.getPendingOrFlaggedDemands().take(3).map { d ->
            AdminDemandModerationDisplay(demand = d, buyer = usr.getUserById(d.buyerId))
        }

        val listingTimes = cat.getAllListingTimestamps()
        val txTimes = eng.getAllTransactionTimestamps()
        val weekLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val weekListings = IntArray(7)
        val weekTxs = IntArray(7)
        val cal = java.util.Calendar.getInstance()
        fun dayIdx(ts: Long): Int {
            cal.timeInMillis = ts
            return when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
                java.util.Calendar.MONDAY -> 0
                java.util.Calendar.TUESDAY -> 1
                java.util.Calendar.WEDNESDAY -> 2
                java.util.Calendar.THURSDAY -> 3
                java.util.Calendar.FRIDAY -> 4
                java.util.Calendar.SATURDAY -> 5
                else -> 6
            }
        }
        listingTimes.forEach { weekListings[dayIdx(it)]++ }
        txTimes.forEach { weekTxs[dayIdx(it)]++ }
        val weeklyPoints = weekLabels.mapIndexed { idx, label ->
            AdminChartPoint(
                label = label,
                listingsCount = weekListings[idx],
                transactionsCount = weekTxs[idx]
            )
        }

        val now = System.currentTimeMillis()
        val weekMillis = 7L * 86_400_000L
        val monthListings = IntArray(4)
        val monthTxs = IntArray(4)
        fun weekBucket(ts: Long): Int {
            val weeksAgo = ((now - ts).coerceAtLeast(0L) / weekMillis).toInt()
            return (3 - weeksAgo.coerceIn(0, 3)).coerceIn(0, 3)
        }
        listingTimes.forEach { monthListings[weekBucket(it)]++ }
        txTimes.forEach { monthTxs[weekBucket(it)]++ }
        val monthlyPoints = listOf("Tuần 1", "Tuần 2", "Tuần 3", "Tuần 4").mapIndexed { idx, label ->
            AdminChartPoint(
                label = label,
                listingsCount = monthListings[idx],
                transactionsCount = monthTxs[idx]
            )
        }

        AdminDashboardOverview(
            adminName = adminUser.fullName,
            adminEmail = adminUser.email,
            stats = stats,
            activeListingsCount = activeListings,
            totalListingsCount = totalListings,
            verifiedStudentsCount = verifiedStudents,
            totalCo2SavedKg = sumCo2,
            totalItemsTraded = sumTraded,
            pendingVerifications = pendingVerifList,
            topPendingListings = topCandidates,
            topOpenReports = topReports,
            topPendingDemands = topDemands,
            weeklyPoints = weeklyPoints,
            monthlyPoints = monthlyPoints
        )
    }

    suspend fun reportListing(
        context: Context,
        listingId: String,
        listingTitle: String,
        ownerId: String,
        reason: String,
        note: String = ""
    ) = withContext(Dispatchers.IO) {
        val database = db(context)
        val reporterId = SessionManager.getCurrentUserId(context)
        val now = System.currentTimeMillis()
        val listing = database.catalogDao().getListingById(listingId)
        val seller = database.userDao().getUserById(listing?.sellerId ?: ownerId)
        val priceText = when {
            listing == null -> "Đang kiểm tra"
            listing.isFree || listing.price == 0L -> "Miễn phí 0đ"
            else -> SecurityUtils.formatVnd(listing.price)
        }
        val sellerText = if (seller != null) {
            "Người đăng: ${seller.fullName} (${seller.faculty}) • ${listing?.hubName ?: "Campus"}"
        } else {
            "Người đăng: Sinh viên Campus"
        }
        val existingOpen = database.engagementDao()
            .getReportsByTypeAndStatus("LISTING", "OPEN")
            .firstOrNull { it.targetId == listingId }
        val combinedReason = if (note.isNotBlank()) "${reason.trim()} — ${note.trim()}" else reason.trim()
        if (existingOpen != null) {
            database.engagementDao().insertReport(
                existingOpen.copy(
                    reason = combinedReason,
                    reportCount = existingOpen.reportCount + 1,
                    createdAt = now
                )
            )
        } else {
            database.engagementDao().insertReport(
                ReportEntity(
                    id = "rep_list_${now}",
                    reporterId = reporterId,
                    targetType = "LISTING",
                    targetId = listingId,
                    targetTitle = listingTitle.trim(),
                    priceDisplay = priceText,
                    sellerDisplay = sellerText,
                    reason = combinedReason,
                    reportCount = 1,
                    status = "OPEN",
                    createdAt = now
                )
            )
        }
    }

    suspend fun moderateSingleListing(
        context: Context,
        listing: ListingEntity,
        decision: String,
        reason: String? = null
    ) = withContext(Dispatchers.IO) {
        val database = db(context)
        val now = System.currentTimeMillis()
        when (decision) {
            "APPROVE", "RESTORE" -> {
                database.catalogDao().updateListingModeration(listing.id, "ACTIVE", false, null)
                database.engagementDao().resolveOpenReportsByTarget(listing.id, "IGNORED")
                recordAdminAudit(
                    database,
                    actionType = "APPROVE_LISTING",
                    targetType = listing.listingType,
                    targetId = listing.id,
                    targetTitle = listing.title,
                    detailNote = if (decision == "RESTORE") "Khôi phục bài đăng hiển thị lên sàn." else "Duyệt bài đăng hiển thị lên sàn."
                )
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_adm_app_${now}",
                        userId = listing.sellerId,
                        category = "LISTING",
                        type = "MODERATION_APPROVED",
                        tagLabel = if (decision == "RESTORE") "Đã khôi phục" else "Đã lên sàn",
                        title = if (decision == "RESTORE") {
                            "Tin \"${listing.title}\" đã được khôi phục"
                        } else {
                            "Tin \"${listing.title}\" đã được Admin duyệt!"
                        },
                        body = "Bài đăng của bạn hiện đã hiển thị công khai cho toàn bộ sinh viên Campus.",
                        refType = "LISTING",
                        refId = listing.id,
                        extraMeta = "Đang mở bán",
                        isRead = false,
                        timeBucket = "HÔM NAY",
                        timeLabel = "Vừa xong"
                    )
                )
            }
            "REVISION" -> {
                val noteText = reason?.trim().takeIf { !it.isNullOrBlank() }
                    ?: "Vui lòng cập nhật rõ hơn ảnh thật và mô tả tình trạng món đồ."
                database.catalogDao().updateListingModeration(listing.id, "REVISION", false, noteText)
                database.engagementDao().resolveOpenReportsByTarget(listing.id, "IGNORED")
                recordAdminAudit(
                    database,
                    actionType = "REVISION_LISTING",
                    targetType = listing.listingType,
                    targetId = listing.id,
                    targetTitle = listing.title,
                    detailNote = "Yêu cầu sửa: $noteText"
                )
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_adm_rev_${now}",
                        userId = listing.sellerId,
                        category = "LISTING",
                        type = "MODERATION_REVISION",
                        tagLabel = "Cần chỉnh sửa",
                        title = "BQT yêu cầu sửa tin \"${listing.title}\"",
                        body = noteText,
                        refType = "LISTING",
                        refId = listing.id,
                        extraMeta = "Nhấn để chỉnh sửa",
                        isRead = false,
                        timeBucket = "HÔM NAY",
                        timeLabel = "Vừa xong"
                    )
                )
            }
            else -> {
                val rmReason = reason?.trim().takeIf { !it.isNullOrBlank() }
                    ?: "Vi phạm quy định cộng đồng UniTrade."
                database.catalogDao().updateListingModeration(listing.id, "REMOVED", false, rmReason)
                database.engagementDao().resolveOpenReportsByTarget(listing.id, "REMOVED")
                database.userDao().incrementWarningCount(listing.sellerId)
                recordAdminAudit(
                    database,
                    actionType = "REMOVE_LISTING",
                    targetType = listing.listingType,
                    targetId = listing.id,
                    targetTitle = listing.title,
                    detailNote = "Gỡ bài vi phạm: $rmReason"
                )
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_adm_rm_${now}",
                        userId = listing.sellerId,
                        category = "LISTING",
                        type = "MODERATION_REMOVED",
                        tagLabel = "Đã bị gỡ",
                        title = "Tin \"${listing.title}\" đã bị gỡ bởi Admin",
                        body = "Lý do: $rmReason",
                        refType = "LISTING",
                        refId = listing.id,
                        extraMeta = "Đã gỡ bỏ",
                        isRead = false,
                        timeBucket = "HÔM NAY",
                        timeLabel = "Vừa xong"
                    )
                )
            }
        }
        val syncedStatus = when (decision) {
            "APPROVE", "RESTORE" -> "ACTIVE"
            "REVISION" -> "REVISION"
            else -> "REMOVED"
        }
        SqlServerSyncClient.syncListingStatus(
            context = context,
            listingId = listing.id,
            status = syncedStatus,
            note = reason,
            byAdmin = true,
            listingTitle = listing.title,
            listingType = listing.listingType
        )
    }

    suspend fun getListingReportsForAdmin(context: Context, tab: String): Pair<List<ReportEntity>, Triple<Int, Int, Int>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val openReports = database.engagementDao().getReportsByTypeAndStatus("LISTING", "OPEN")
            val pendingCount = database.catalogDao().countListingsByStatus("PENDING")
            val removedCount = database.catalogDao().countListingsByStatus("REMOVED")
            val list = when (tab) {
                "OPEN" -> openReports
                "REMOVED" -> database.engagementDao().getReportsByTypeAndStatus("LISTING", "REMOVED")
                else -> database.engagementDao().getAllReportsByType("LISTING")
            }
            list to Triple(pendingCount, openReports.size, removedCount)
        }

    suspend fun ignoreListingReport(context: Context, report: ReportEntity) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().updateReportStatus(report.id, "IGNORED")
            recordAdminAudit(
                database,
                actionType = "RESOLVE_REPORT",
                targetType = "REPORT",
                targetId = report.targetId,
                targetTitle = report.targetTitle,
                detailNote = "Bỏ qua tố cáo #${report.id} (tin đăng hợp lệ)."
            )
        }

    suspend fun removeReportedListing(context: Context, report: ReportEntity, reason: String? = null) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val finalReason = reason?.trim().takeIf { !it.isNullOrBlank() } ?: report.reason
            database.engagementDao().resolveOpenReportsByTarget(report.targetId, "REMOVED")
            database.catalogDao().updateListingModeration(
                report.targetId,
                "REMOVED",
                false,
                "Đã bị BQT gỡ bỏ: $finalReason"
            )
            val listing = database.catalogDao().getListingById(report.targetId)
            recordAdminAudit(
                database,
                actionType = "REMOVE_LISTING",
                targetType = "REPORT",
                targetId = report.targetId,
                targetTitle = listing?.title ?: report.targetTitle,
                detailNote = "Gỡ tin từ tố cáo: $finalReason"
            )
            if (listing != null) {
                database.userDao().incrementWarningCount(listing.sellerId)
                database.engagementDao().insertNotification(
                    NotificationEntity(
                        id = "noti_adm_rm_${System.currentTimeMillis()}",
                        userId = listing.sellerId,
                        category = "LISTING",
                        type = "MODERATION_REMOVED",
                        tagLabel = "Vi phạm quy định",
                        title = "Bài đăng \"${listing.title}\" đã bị gỡ",
                        body = "Lý do: $finalReason. Vui lòng tuân thủ quy tắc cộng đồng UniTrade.",
                        refType = "LISTING",
                        refId = listing.id,
                        isRead = false,
                        timeBucket = "HÔM NAY",
                        timeLabel = "Vừa xong"
                    )
                )
                SqlServerSyncClient.syncListingStatus(
                    context = context,
                    listingId = listing.id,
                    status = "REMOVED",
                    note = finalReason,
                    byAdmin = true,
                    listingTitle = listing.title,
                    listingType = listing.listingType
                )
            }
        }

    suspend fun getAdminComboAndDemandQueue(context: Context): Pair<List<AdminComboModerationDisplay>, List<AdminDemandModerationDisplay>> =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val combos = database.catalogDao().getPendingOrFlaggedCombos().map { combo ->
                AdminComboModerationDisplay(
                    combo = combo,
                    seller = database.userDao().getUserById(combo.sellerId),
                    items = database.catalogDao().getComboItems(combo.id)
                )
            }
            val demands = database.engagementDao().getPendingOrFlaggedDemands().map { dem ->
                AdminDemandModerationDisplay(
                    demand = dem,
                    buyer = database.userDao().getUserById(dem.buyerId)
                )
            }
            combos to demands
        }

    suspend fun moderateCombo(context: Context, combo: ListingEntity, decision: String, note: String? = null) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val newStatus = when (decision) {
                "APPROVE" -> "ACTIVE"
                "REVISION" -> "REVISION"
                else -> "REMOVED"
            }
            database.catalogDao().updateListing(
                combo.copy(
                    status = newStatus,
                    aiFlagged = false,
                    revisionNote = note ?: combo.revisionNote
                )
            )
            recordAdminAudit(
                database,
                actionType = when (newStatus) {
                    "ACTIVE" -> "APPROVE_LISTING"
                    "REVISION" -> "REVISION_LISTING"
                    else -> "REMOVE_LISTING"
                },
                targetType = "COMBO",
                targetId = combo.id,
                targetTitle = combo.title,
                detailNote = note ?: "Xử lý combo với trạng thái $newStatus."
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_combo_mod_${System.currentTimeMillis()}",
                    userId = combo.sellerId,
                    category = "LISTING",
                    type = if (newStatus == "ACTIVE") "MODERATION_APPROVED" else "MODERATION_REVISION",
                    tagLabel = if (newStatus == "ACTIVE") "Combo đã duyệt" else "Cập nhật combo",
                    title = if (newStatus == "ACTIVE") {
                        "Combo \"${combo.title}\" đã được duyệt!"
                    } else {
                        "BQT phản hồi combo \"${combo.title}\""
                    },
                    body = note ?: "Combo của bạn hiện đã hiển thị trên sàn UniTrade.",
                    refType = "LISTING",
                    refId = combo.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
            SqlServerSyncClient.syncListingStatus(
                context = context,
                listingId = combo.id,
                status = newStatus,
                note = note,
                byAdmin = true,
                listingTitle = combo.title,
                listingType = "COMBO"
            )
        }

    suspend fun moderateDemand(context: Context, demand: BuyDemandEntity, decision: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            when (decision) {
                "KEEP", "APPROVE" -> {
                    database.engagementDao().updateDemandStatus(demand.id, "ACTIVE")
                    recordAdminAudit(
                        database,
                        actionType = "MODERATE_DEMAND",
                        targetType = "DEMAND",
                        targetId = demand.id,
                        targetTitle = demand.itemName,
                        detailNote = "Duyệt & kích hoạt khớp nhu cầu tìm mua tự động."
                    )
                    val refreshed = database.engagementDao().getDemandById(demand.id) ?: demand.copy(status = "ACTIVE", aiFlagged = false)
                    matchDemandWithActiveListings(database, refreshed)
                    database.engagementDao().insertNotification(
                        NotificationEntity(
                            id = "noti_dem_app_${System.currentTimeMillis()}",
                            userId = demand.buyerId,
                            category = "SYSTEM",
                            type = "MODERATION_APPROVED",
                            tagLabel = "Nhu cầu đã duyệt",
                            title = "Nhu cầu \"${demand.itemName}\" đã lên sàn!",
                            body = "Hệ thống đã kích hoạt tự động quét bài đăng phù hợp dưới ${SecurityUtils.formatVndCompact(demand.maxPrice)}.",
                            refType = "DEMAND",
                            refId = demand.id,
                            isRead = false,
                            timeBucket = "HÔM NAY",
                            timeLabel = "Vừa xong"
                        )
                    )
                }
                "HIDE" -> {
                    database.engagementDao().updateDemandStatus(demand.id, "HIDDEN")
                    recordAdminAudit(
                        database,
                        actionType = "MODERATE_DEMAND",
                        targetType = "DEMAND",
                        targetId = demand.id,
                        targetTitle = demand.itemName,
                        detailNote = "Ẩn nhu cầu tìm mua khỏi bảng tin Campus."
                    )
                }
                "WARN" -> {
                    database.engagementDao().updateDemandStatus(demand.id, "HIDDEN")
                    database.userDao().incrementWarningCount(demand.buyerId)
                    recordAdminAudit(
                        database,
                        actionType = "REMOVE_LISTING",
                        targetType = "DEMAND",
                        targetId = demand.id,
                        targetTitle = demand.itemName,
                        detailNote = "Ẩn nhu cầu & cảnh cáo học vụ người đăng."
                    )
                    database.engagementDao().insertNotification(
                        NotificationEntity(
                            id = "noti_dem_warn_${System.currentTimeMillis()}",
                            userId = demand.buyerId,
                            category = "SYSTEM",
                            type = "MODERATION_REMOVED",
                            tagLabel = "Cảnh cáo học vụ",
                            title = "Nhu cầu tìm mua vi phạm quy định",
                            body = "Nhu cầu \"${demand.itemName}\" đã bị ẩn do từ khóa vi phạm quy chế trường.",
                            refType = "DEMAND",
                            refId = demand.id,
                            isRead = false,
                            timeBucket = "HÔM NAY",
                            timeLabel = "Vừa xong"
                        )
                    )
                }
            }
        }

    suspend fun submitBugReport(context: Context, message: String) = withContext(Dispatchers.IO) {
        db(context).engagementDao().insertSupportTicket(
            SupportTicketEntity(
                id = "bug_${System.currentTimeMillis()}",
                userId = SessionManager.getCurrentUserId(context),
                type = "BUG",
                message = message.trim()
            )
        )
    }

    suspend fun getModerationDetailBundle(context: Context, listingId: String): AdminModerationDetailBundle? =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val listing = database.catalogDao().getListingById(listingId) ?: return@withContext null
            val seller = database.userDao().getUserById(listing.sellerId)
            val comboItems = if (listing.listingType == "COMBO") {
                database.catalogDao().getComboItems(listing.id)
            } else emptyList()
            val reports = database.engagementDao().getReportsForTarget(listing.id)
            val appeals = database.engagementDao().getSupportTicketsByRef(listing.id)
            val activeCount = database.catalogDao().countActiveListingsBySeller(listing.sellerId)
            AdminModerationDetailBundle(
                listing = listing,
                seller = seller,
                comboItems = comboItems,
                reports = reports,
                appeals = appeals,
                sellerActiveCount = activeCount
            )
        }

    suspend fun getAdminReportsHubData(
        context: Context,
        tab: String,
        query: String = ""
    ): AdminReportsHubData = withContext(Dispatchers.IO) {
        val database = db(context)
        val eng = database.engagementDao()
        val cat = database.catalogDao()
        val usr = database.userDao()

        val allReports = eng.getAllReports()
        val allTickets = eng.getAllSupportTickets()

        val openReportsCount = allReports.count { it.status == "OPEN" }
        val openTicketsCount = allTickets.count { it.status == "OPEN" }
        val removedCount = allReports.count { it.status == "REMOVED" }
        val resolvedCount = allReports.count { it.status != "OPEN" } + allTickets.count { it.status != "OPEN" }

        val normQuery = SecurityUtils.normalizeText(query)

        val reportDisplays = when (tab) {
            "OPEN" -> allReports.filter { it.status == "OPEN" }
            "RESOLVED" -> allReports.filter { it.status != "OPEN" }
            "TICKETS" -> emptyList()
            else -> allReports
        }.map { rep ->
            val listing = if (rep.targetType == "LISTING") cat.getListingById(rep.targetId) else null
            val seller = listing?.let { usr.getUserById(it.sellerId) }
            val reporter = usr.getUserById(rep.reporterId)
            AdminReportFeedDisplay(report = rep, listing = listing, seller = seller, reporter = reporter)
        }.filter { d ->
            normQuery.isEmpty() ||
                SecurityUtils.normalizeText(d.report.targetTitle).contains(normQuery) ||
                SecurityUtils.normalizeText(d.report.reason).contains(normQuery) ||
                SecurityUtils.normalizeText(d.seller?.fullName.orEmpty()).contains(normQuery)
        }

        val ticketDisplays = when (tab) {
            "TICKETS" -> allTickets
            "RESOLVED" -> allTickets.filter { it.status != "OPEN" }
            "ALL" -> allTickets
            else -> emptyList()
        }.map { t ->
            AdminSupportTicketDisplay(ticket = t, user = usr.getUserById(t.userId))
        }.filter { d ->
            normQuery.isEmpty() ||
                SecurityUtils.normalizeText(d.ticket.message).contains(normQuery) ||
                SecurityUtils.normalizeText(d.user?.fullName.orEmpty()).contains(normQuery)
        }

        AdminReportsHubData(
            reports = reportDisplays,
            tickets = ticketDisplays,
            openReportsCount = openReportsCount,
            openTicketsCount = openTicketsCount,
            removedCount = removedCount,
            resolvedCount = resolvedCount
        )
    }

    suspend fun resolveSupportTicket(context: Context, ticket: SupportTicketEntity) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().updateSupportTicketStatus(ticket.id, "RESOLVED")
            recordAdminAudit(
                database,
                actionType = "RESOLVE_REPORT",
                targetType = "TICKET",
                targetId = ticket.id,
                targetTitle = "Khiếu nại / Hỗ trợ (${ticket.type})",
                detailNote = ticket.message.take(90)
            )
            database.engagementDao().insertNotification(
                NotificationEntity(
                    id = "noti_tkt_${System.currentTimeMillis()}",
                    userId = ticket.userId,
                    category = "SYSTEM",
                    type = "VERIFICATION",
                    tagLabel = "Hỗ trợ đã xử lý",
                    title = "Ban Quản trị đã xử lý yêu cầu hỗ trợ",
                    body = "Phản hồi của bạn (${ticket.message.take(60)}) đã được BQT ghi nhận và xử lý.",
                    refType = "SYSTEM",
                    refId = ticket.id,
                    isRead = false,
                    timeBucket = "HÔM NAY",
                    timeLabel = "Vừa xong"
                )
            )
        }

    suspend fun getAdminSystemDbSummary(context: Context): AdminSystemDbSummary = withContext(Dispatchers.IO) {
        val database = db(context)
        val usr = database.userDao()
        val cat = database.catalogDao()
        val eng = database.engagementDao()
        val admin = usr.getAdminUser() ?: DatabaseSeeder.ensureAdminAccount(context)
        AdminSystemDbSummary(
            adminUser = admin,
            studentCount = usr.getStudentCount(),
            listingCount = cat.countAllListings(),
            demandCount = eng.getAllDemands().size,
            verificationCount = usr.getAllVerifications().size,
            reportCount = eng.getAllReports().size,
            ticketCount = eng.getAllSupportTickets().size,
            notificationCount = eng.countAllNotifications(),
            auditLogCount = eng.countAuditLogs(),
            reasonTemplateCount = eng.getAllReasonTemplates().size,
            moderatorCount = eng.getAllModerators().size
        )
    }

    private suspend fun recordAdminAudit(
        database: UniTradeDatabase,
        actionType: String,
        targetType: String,
        targetId: String,
        targetTitle: String,
        detailNote: String
    ) {
        val admin = database.userDao().getAdminUser()
        database.engagementDao().insertAuditLog(
            AdminAuditLogEntity(
                id = "audit_${System.currentTimeMillis()}_${(100..999).random()}",
                actorName = admin?.fullName ?: "Ban Quản Trị UniTrade",
                actorRole = "SUPER_ADMIN",
                actionType = actionType,
                targetType = targetType,
                targetId = targetId,
                targetTitle = targetTitle,
                detailNote = detailNote,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun logPolicyChange(context: Context, title: String, detailNote: String) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            recordAdminAudit(
                database,
                actionType = "POLICY_CHANGE",
                targetType = "POLICY",
                targetId = "ai_policy",
                targetTitle = title,
                detailNote = detailNote
            )
        }

    suspend fun getAuditLogs(
        context: Context,
        filterCategory: String = "ALL",
        query: String = ""
    ): List<AdminAuditLogEntity> = withContext(Dispatchers.IO) {
        val all = db(context).engagementDao().getAllAuditLogs()
        val normQuery = SecurityUtils.normalizeText(query)
        all.filter { log ->
            val catOk = when (filterCategory) {
                "LISTING" -> log.targetType in setOf("LISTING", "SINGLE", "COMBO", "DEMAND")
                "STUDENT" -> log.targetType == "STUDENT"
                "REPORT_POLICY" -> log.targetType in setOf("REPORT", "TICKET", "POLICY", "MODERATOR")
                else -> true
            }
            val queryOk = normQuery.isEmpty() ||
                SecurityUtils.normalizeText(log.targetTitle).contains(normQuery) ||
                SecurityUtils.normalizeText(log.detailNote).contains(normQuery) ||
                SecurityUtils.normalizeText(log.actorName).contains(normQuery)
            catOk && queryOk
        }
    }

    suspend fun getReasonTemplates(
        context: Context,
        category: String = "ALL"
    ): List<AdminReasonTemplateEntity> = withContext(Dispatchers.IO) {
        val eng = db(context).engagementDao()
        if (category == "ALL") eng.getAllReasonTemplates() else eng.getReasonTemplatesByCategory(category)
    }

    suspend fun upsertReasonTemplate(context: Context, template: AdminReasonTemplateEntity) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().insertReasonTemplate(template)
        }

    suspend fun deleteReasonTemplate(context: Context, id: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().deleteReasonTemplate(id)
        }

    suspend fun getModerators(context: Context): List<AdminModeratorEntity> =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().getAllModerators()
        }

    suspend fun saveModerator(context: Context, mod: AdminModeratorEntity) =
        withContext(Dispatchers.IO) {
            val database = db(context)
            database.engagementDao().insertModerator(mod)
            recordAdminAudit(
                database,
                actionType = "ROLE_UPDATE",
                targetType = "MODERATOR",
                targetId = mod.id,
                targetTitle = "${mod.fullName} (${mod.roleTitle})",
                detailNote = "Cập nhật quyền CTV tại ${mod.campusName}."
            )
        }

    suspend fun deleteModerator(context: Context, id: String) =
        withContext(Dispatchers.IO) {
            db(context).engagementDao().deleteModerator(id)
        }

    suspend fun getAdminCampusAnalytics(context: Context): AdminAnalyticsSummary =
        withContext(Dispatchers.IO) {
            val database = db(context)
            val campuses = database.catalogDao().getAllCampuses().filter { it.id != "campus_all" }
            val categories = database.catalogDao().getAllCategories().filter { it.id != "all" }
            val students = database.userDao().getAllStudents()
            val listings = database.catalogDao().getAllListingsRaw()
            val auditCount = database.engagementDao().countAuditLogs()

            val campusStats = campuses.map { c ->
                val stuIn = students.filter { it.campusId == c.id }
                val lstIn = listings.filter { it.campusId == c.id }
                AdminCampusBreakdown(
                    campusId = c.id,
                    campusName = c.name,
                    shortName = c.shortName,
                    studentCount = stuIn.size,
                    verifiedCount = stuIn.count { it.verificationStatus == "VERIFIED" },
                    activeListings = lstIn.count { it.status == "ACTIVE" },
                    pendingListings = lstIn.count { it.status == "PENDING" }
                )
            }

            val categoryStats = categories.map { cat ->
                val inCat = listings.filter { it.categoryId == cat.id }
                AdminCategoryBreakdown(
                    categoryId = cat.id,
                    categoryName = cat.name,
                    activeCount = inCat.count { it.status == "ACTIVE" },
                    pendingCount = inCat.count { it.status == "PENDING" }
                )
            }

            AdminAnalyticsSummary(
                totalStudents = students.size,
                totalActiveListings = listings.count { it.status == "ACTIVE" },
                totalPendingQueue = listings.count { it.status == "PENDING" },
                totalAuditLogs = auditCount,
                campusStats = campusStats,
                categoryStats = categoryStats
            )
        }
}

package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.PriceTrackingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReportEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ReviewEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.SearchHistoryEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.StudentVerificationEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.TransactionEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserSessionEntity

object DatabaseSeeder {

    private val seedMutex = Mutex()
    @Volatile
    private var seededInProcess = false

    const val DEFAULT_USER_ID = "u_minhanh"
    const val ADMIN_USER_ID = "u_admin"
    const val ADMIN_USERNAME = "admin"
    const val ADMIN_EMAIL = "admin@ute.udn.vn"
    const val ADMIN_DEFAULT_PASSWORD = "Admin@123"

    private fun buildAdminUser(now: Long = System.currentTimeMillis()): UserEntity {
        return UserEntity(
            id = ADMIN_USER_ID,
            email = ADMIN_EMAIL,
            passwordHash = SecurityUtils.hashPassword(ADMIN_DEFAULT_PASSWORD),
            fullName = "Ban Quản Trị UniTrade",
            nickname = "Admin Campus",
            studentId = "ADMIN-01",
            university = "ĐH Sư phạm Kỹ thuật - ĐHĐN",
            campusId = "campus_ute",
            faculty = "Ban Quản Trị & Kiểm Duyệt",
            batch = "Staff",
            bio = "Tài khoản Quản trị viên chịu trách nhiệm kiểm duyệt tin đăng, combo, nhu cầu và hồ sơ thẻ sinh viên UniTrade.",
            preferredAddress = "Phòng CTSV - Khu A ĐH Sư phạm Kỹ thuật",
            phone = "02363822571",
            avatarResName = "ic_shield_check_green",
            avatarUri = null,
            verificationStatus = "VERIFIED",
            isAdmin = true,
            isTwoFactorEnabled = true,
            googleLinkedEmail = ADMIN_EMAIL,
            ratingAvg = 5.0,
            reviewCount = 0,
            positiveFeedbackRate = 100,
            responseSpeedText = "< 3 phút",
            co2SavedKg = 0.0,
            itemsTradedCount = 0,
            joinedDateText = "09/2024",
            warningCount = 0,
            createdAt = now - 365L * 86_400_000L
        )
    }

    suspend fun ensureAdminAccount(context: Context): UserEntity {
        val db = UniTradeDatabase.getInstance(context)
        val userDao = db.userDao()
        val existing = userDao.getUserById(ADMIN_USER_ID) ?: userDao.getAdminUser()
        if (existing != null) {
            val legacyDefaultHash = SecurityUtils.hashPassword("MatKhauBaoMat")
            val newDefaultHash = SecurityUtils.hashPassword(ADMIN_DEFAULT_PASSWORD)
            if (existing.passwordHash == legacyDefaultHash) {
                userDao.updatePassword(existing.id, newDefaultHash)
                return existing.copy(passwordHash = newDefaultHash)
            }
            return existing
        }
        val admin = buildAdminUser()
        userDao.insertUser(admin)
        return admin
    }

    suspend fun ensureSeeded(context: Context, db: UniTradeDatabase) {
        if (seededInProcess) return
        seedMutex.withLock {
            if (seededInProcess) return
            val userDao = db.userDao()
            if (userDao.getUserCount() > 0) {
                val existingAdmin = userDao.getUserById(ADMIN_USER_ID) ?: userDao.getAdminUser()
                if (existingAdmin == null) {
                    userDao.insertUser(buildAdminUser())
                } else if (existingAdmin.passwordHash == SecurityUtils.hashPassword("MatKhauBaoMat")) {
                    userDao.updatePassword(existingAdmin.id, SecurityUtils.hashPassword(ADMIN_DEFAULT_PASSWORD))
                }
                ensureAdminOpsSeeded(db)
                seededInProcess = true
                return
            }

            val now = System.currentTimeMillis()
            val min = 60_000L
            val hr = 3_600_000L
            val day = 86_400_000L
            val defaultPwdHash = SecurityUtils.hashPassword("MatKhauBaoMat")

            db.withTransaction {
                val catalogDao = db.catalogDao()
                val engagementDao = db.engagementDao()

                // 1. Campuses & Hubs
                val campuses = listOf(
                    CampusEntity("campus_all", "Tất cả cơ sở (Đà Nẵng)", "Tất cả", "TP. Đà Nẵng", 0),
                    CampusEntity("campus_bk", "ĐH Bách khoa – ĐH Đà Nẵng", "ĐH Bách khoa", "54 Nguyễn Lương Bằng, Liên Chiểu", 1),
                    CampusEntity("campus_ktx", "KTX Khu A & Khu B – ĐHQG", "Ký túc xá", "Hòa Khánh Bắc, Liên Chiểu", 2),
                    CampusEntity("campus_ute", "ĐH Sư phạm Kỹ thuật (UTE)", "ĐH SP Kỹ thuật", "48 Cao Thắng, Hải Châu", 3),
                    CampusEntity("campus_vku", "ĐH CNTT & TT Việt – Hàn (VKU)", "VKU", "470 Trần Đại Nghĩa, Ngũ Hành Sơn", 4),
                    CampusEntity("campus_due", "ĐH Kinh tế – ĐH Đà Nẵng (DUE)", "ĐH Kinh tế", "71 Ngũ Hành Sơn, Đà Nẵng", 5)
                )
                catalogDao.insertCampuses(campuses)

                val hubs = listOf(
                    CampusHubEntity("hub_all", "campus_all", "Tất cả điểm hẹn", "Toàn bộ điểm giao dịch an toàn", 0),
                    CampusHubEntity("hub1", "campus_bk", "Cổng chính", "Cổng chính 54 Nguyễn Lương Bằng", 1),
                    CampusHubEntity("hub2", "campus_bk", "Thư viện", "Sảnh Thư viện ĐH Bách khoa", 2),
                    CampusHubEntity("hub3", "campus_bk", "Sảnh nhà A1", "Sảnh khu hiệu bộ nhà A1", 3),
                    CampusHubEntity("hub4", "campus_bk", "Khu F", "Giảng đường Khu F", 4),
                    CampusHubEntity("hub5", "campus_bk", "Căng tin Khu B", "Căng tin sinh viên Khu B", 5),
                    CampusHubEntity("hub_ktx1", "campus_ktx", "Cổng KTX", "Cổng bảo vệ KTX Khu A", 1),
                    CampusHubEntity("hub_ktx2", "campus_ktx", "Sảnh KTX Khu A", "Khu vực bàn bảo vệ sảnh A", 2),
                    CampusHubEntity("hub_ktx3", "campus_ktx", "Sảnh KTX Khu B", "Khu vực sảnh sinh hoạt Khu B", 3),
                    CampusHubEntity("hub_ktx4", "campus_ktx", "Căng tin KTX", "Căng tin chung KTX", 4),
                    CampusHubEntity("hub_ute1", "campus_ute", "Cổng chính UTE", "48 Cao Thắng", 1),
                    CampusHubEntity("hub_ute2", "campus_ute", "Sảnh Khu A UTE", "Sảnh tầng 1 khu A", 2),
                    CampusHubEntity("hub_ute3", "campus_ute", "Thư viện UTE", "Phòng đọc thư viện", 3),
                    CampusHubEntity("hub_vku1", "campus_vku", "Sảnh Khu K VKU", "Sảnh trung tâm VKU", 1),
                    CampusHubEntity("hub_vku2", "campus_vku", "KTX VKU", "Sảnh KTX sinh viên VKU", 2),
                    CampusHubEntity("hub_due1", "campus_due", "Cổng Ngũ Hành Sơn", "Cổng chính DUE", 1),
                    CampusHubEntity("hub_due2", "campus_due", "Thư viện DUE", "Sảnh thư viện Kinh tế", 2)
                )
                catalogDao.insertHubs(hubs)

                // 2. Categories
                val categories = listOf(
                    CategoryEntity("all", "Tất cả", 0),
                    CategoryEntity("books", "Sách & Giáo trình", 1),
                    CategoryEntity("tools", "Dụng cụ học tập", 2),
                    CategoryEntity("electronics", "Đồ điện tử", 3),
                    CategoryEntity("dorm", "Đồ phòng trọ / KTX", 4),
                    CategoryEntity("fashion", "Quần áo / Đồng phục", 5),
                    CategoryEntity("vehicles", "Xe đạp / Phụ kiện", 6)
                )
                catalogDao.insertCategories(categories)

                // 3. Users
                val users = listOf(
                    UserEntity(
                        id = DEFAULT_USER_ID,
                        email = "minhanh@truong.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Lê Minh Anh",
                        nickname = "Minh Anh",
                        studentId = "2113456",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_bk",
                        faculty = "Khoa Công nghệ Thông tin",
                        batch = "K66 (2022 - 2026)",
                        bio = "Sinh viên năm 3 thích đọc sách và trao đổi giáo trình CNTT tại KTX Khu A. Luôn rep tin nhắn nhanh!",
                        preferredAddress = "KTX Bách Khoa",
                        phone = "0905123456",
                        avatarResName = "img_avatar_le_minh_anh",
                        verificationStatus = "VERIFIED",
                        isAdmin = false,
                        isTwoFactorEnabled = true,
                        googleLinkedEmail = "minhanh.le@gmail.com",
                        ratingAvg = 4.9,
                        reviewCount = 2,
                        positiveFeedbackRate = 98,
                        responseSpeedText = "~5 phút",
                        co2SavedKg = 14.2,
                        itemsTradedCount = 8,
                        joinedDateText = "09/2025",
                        createdAt = now - 180 * day
                    ),
                    UserEntity(
                        id = "u_hoangnam",
                        email = "hoangnam@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Trần Hoàng Nam",
                        nickname = "Hoàng Nam",
                        studentId = "2112088",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_bk",
                        faculty = "Khoa Công nghệ Thông tin",
                        batch = "K66 (2022 - 2026)",
                        bio = "Sinh viên năm 3 thích đọc sách và trao đổi đồ dùng học tập gọn nhẹ tại KTX Khu A.",
                        preferredAddress = "Sảnh KTX Khu A",
                        phone = "0912345678",
                        avatarResName = "img_detail_seller_avatar",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.8,
                        reviewCount = 2,
                        positiveFeedbackRate = 98,
                        responseSpeedText = "~5 phút",
                        co2SavedKg = 22.5,
                        itemsTradedCount = 34,
                        joinedDateText = "09/2025",
                        createdAt = now - 200 * day
                    ),
                    UserEntity(
                        id = "u_vanhung",
                        email = "vanhung@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Nguyễn Văn Hùng",
                        nickname = "Văn Hùng",
                        studentId = "2214011",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_ktx",
                        faculty = "Khoa Điện - Điện tử",
                        batch = "K67 (2023 - 2027)",
                        bio = "Cần pass đồ dùng phòng trọ KTX Khu A giá sinh viên.",
                        preferredAddress = "KTX Khu A",
                        phone = "0905999111",
                        avatarResName = "img_avatar_nguyen_van_hung",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.7,
                        reviewCount = 5,
                        positiveFeedbackRate = 96,
                        responseSpeedText = "~10 phút",
                        co2SavedKg = 8.4,
                        itemsTradedCount = 5,
                        joinedDateText = "10/2025",
                        createdAt = now - 150 * day
                    ),
                    UserEntity(
                        id = "u_thaovy",
                        email = "thaovy@due.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Phạm Thảo Vy",
                        nickname = "Thảo Vy",
                        studentId = "2215022",
                        university = "ĐH Kinh tế – ĐH Đà Nẵng (DUE)",
                        campusId = "campus_due",
                        faculty = "Khoa Kinh tế & Quản trị",
                        batch = "K67 (2023 - 2027)",
                        bio = "Trao đổi sách giáo trình và đồ decor bàn học.",
                        preferredAddress = "Thư viện trung tâm",
                        phone = "0935888222",
                        avatarResName = "img_avatar_pham_thao_vy",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.9,
                        reviewCount = 9,
                        positiveFeedbackRate = 99,
                        responseSpeedText = "~5 phút",
                        co2SavedKg = 11.0,
                        itemsTradedCount = 7,
                        joinedDateText = "11/2025",
                        createdAt = now - 120 * day
                    ),
                    UserEntity(
                        id = "u_minhthao",
                        email = "minhthao@ute.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Lê Minh Thảo",
                        nickname = "Minh Thảo",
                        studentId = "2214019",
                        university = "ĐH Sư phạm Kỹ thuật (UTE)",
                        campusId = "campus_ute",
                        faculty = "Khoa Kinh tế Xây dựng",
                        batch = "K67 (2023 - 2027)",
                        bio = "Sinh viên năm 2 cần tìm giáo trình đại cương.",
                        preferredAddress = "Cổng chính UTE",
                        phone = "0977111222",
                        avatarResName = "img_avatar_pham_thao_vy",
                        verificationStatus = "PENDING",
                        ratingAvg = 5.0,
                        reviewCount = 2,
                        itemsTradedCount = 2,
                        joinedDateText = "01/2026",
                        createdAt = now - 90 * day
                    ),
                    UserEntity(
                        id = "u_haidang",
                        email = "haidang@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Vũ Hải Đăng",
                        nickname = "Hải Đăng",
                        studentId = "2211904",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_bk",
                        faculty = "Khoa Cơ khí",
                        batch = "K67 (2023 - 2027)",
                        bio = "Trao đổi đồ vẽ kỹ thuật và dụng cụ cơ khí.",
                        preferredAddress = "Sảnh nhà A1",
                        phone = "0919333444",
                        avatarResName = "img_avatar_nguyen_van_hung",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.6,
                        reviewCount = 4,
                        itemsTradedCount = 3,
                        joinedDateText = "02/2026",
                        createdAt = now - 80 * day
                    ),
                    UserEntity(
                        id = "u_phuonguyen",
                        email = "phuonguyen@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Đỗ Phương Uyên",
                        nickname = "Phương Uyên",
                        studentId = "2311055",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_ktx",
                        faculty = "Khoa Công nghệ Thông tin",
                        batch = "K68 (2024 - 2028)",
                        bio = "Sinh viên năm 2 mua máy tính và sách học kỳ.",
                        preferredAddress = "KTX Khu A",
                        phone = "0944555666",
                        avatarResName = "img_avatar_pham_thao_vy",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.9,
                        reviewCount = 3,
                        itemsTradedCount = 4,
                        joinedDateText = "03/2026",
                        createdAt = now - 60 * day
                    ),
                    UserEntity(
                        id = "u_quochuy",
                        email = "quochuy@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Trần Quốc Huy",
                        nickname = "Quốc Huy",
                        studentId = "2111223",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_bk",
                        faculty = "Khoa Kỹ thuật Phần mềm",
                        batch = "K66 (2022 - 2026)",
                        bio = "Pass lại sách kỹ thuật và đồ KTX trước khi tốt nghiệp.",
                        preferredAddress = "Sảnh KTX Khu A",
                        phone = "0902777888",
                        avatarResName = "img_detail_seller_avatar",
                        verificationStatus = "PENDING",
                        ratingAvg = 4.7,
                        reviewCount = 6,
                        itemsTradedCount = 5,
                        joinedDateText = "10/2025",
                        createdAt = now - 100 * day
                    ),
                    UserEntity(
                        id = "u_hoangdat",
                        email = "hoangdat@dut.udn.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Phạm Hoàng Đạt",
                        nickname = "Hoàng Đạt",
                        studentId = "2312089",
                        university = "Đại học Bách khoa – ĐH Đà Nẵng",
                        campusId = "campus_bk",
                        faculty = "Khoa Điện - Điện tử",
                        batch = "K68 (2024 - 2028)",
                        bio = "Sinh viên K68.",
                        preferredAddress = "Cổng chính",
                        phone = "0988999000",
                        avatarResName = "img_avatar_nguyen_van_hung",
                        verificationStatus = "VERIFIED",
                        ratingAvg = 4.4,
                        reviewCount = 2,
                        itemsTradedCount = 1,
                        joinedDateText = "04/2026",
                        createdAt = now - 40 * day
                    ),
                    UserEntity(
                        id = "u_lananh",
                        email = "lananh.nguyen@hcmussh.edu.vn",
                        passwordHash = defaultPwdHash,
                        fullName = "Nguyễn Thị Lan Anh",
                        nickname = "Lan Anh",
                        studentId = "2056789123",
                        university = "Trường ĐH KHXH&NV (ĐHQG-HCM)",
                        campusId = "campus_ktx",
                        faculty = "Khoa Công nghệ Thông tin",
                        batch = "K66 (2022 - 2026)",
                        bio = "Sinh viên chuẩn bị xác minh tài khoản.",
                        preferredAddress = "KTX Khu A",
                        phone = "0909112233",
                        avatarResName = "img_avatar_pham_thao_vy",
                        verificationStatus = "PENDING",
                        ratingAvg = 5.0,
                        reviewCount = 0,
                        itemsTradedCount = 0,
                        joinedDateText = "11/2026",
                        createdAt = now - 1 * day
                    ),
                    buildAdminUser(now)
                )
                userDao.insertUsers(users)

                // User sessions
                userDao.insertSessions(
                    listOf(
                        UserSessionEntity(
                            id = "sess_1",
                            userId = DEFAULT_USER_ID,
                            deviceName = "Pixel 9 (Thiết bị này)",
                            deviceType = "MOBILE",
                            locationHint = "Đà Nẵng • Đang hoạt động",
                            isCurrentDevice = true,
                            isActive = true,
                            lastActiveAt = now
                        ),
                        UserSessionEntity(
                            id = "sess_2",
                            userId = DEFAULT_USER_ID,
                            deviceName = "Chrome trên Windows (KTX Khu A)",
                            deviceType = "WEB",
                            locationHint = "KTX Khu A • Hoạt động 2 giờ trước",
                            isCurrentDevice = false,
                            isActive = true,
                            lastActiveAt = now - 2 * hr
                        ),
                        UserSessionEntity(
                            id = "sess_3",
                            userId = DEFAULT_USER_ID,
                            deviceName = "Xiaomi Redmi Note 12",
                            deviceType = "MOBILE",
                            locationHint = "Thư viện ĐHBK • Hôm qua",
                            isCurrentDevice = false,
                            isActive = true,
                            lastActiveAt = now - day
                        )
                    )
                )

                // Student verifications (for Pending status + Admin queue)
                userDao.insertVerifications(
                    listOf(
                        StudentVerificationEntity(
                            id = "#UN-241088",
                            userId = "u_lananh",
                            submittedName = "Nguyễn Thị Lan Anh",
                            submittedStudentId = "2056789123",
                            campusEmail = "lananh.nguyen@hcmussh.edu.vn",
                            university = "Trường ĐH KHXH&NV (ĐHQG-HCM)",
                            faculty = "Khoa Quan hệ Quốc tế",
                            cardImageResName = "img_student_card_submitted",
                            status = "PENDING",
                            submittedAt = now - 18 * min
                        ),
                        StudentVerificationEntity(
                            id = "#UN-241089",
                            userId = "u_minhthao",
                            submittedName = "Lê Minh Thảo",
                            submittedStudentId = "2214019",
                            campusEmail = "minhthao@ute.udn.vn",
                            university = "ĐH Sư phạm Kỹ thuật (UTE)",
                            faculty = "Khoa Kinh tế Xây dựng",
                            cardImageResName = "img_student_card_submitted",
                            status = "PENDING",
                            submittedAt = now - 12 * min
                        ),
                        StudentVerificationEntity(
                            id = "#UN-241090",
                            userId = "u_quochuy",
                            submittedName = "Trần Quốc Huy",
                            submittedStudentId = "2111223",
                            campusEmail = "quochuy@dut.udn.vn",
                            university = "Đại học Bách khoa – ĐH Đà Nẵng",
                            faculty = "Khoa Kỹ thuật Phần mềm",
                            cardImageResName = "img_student_card_submitted",
                            status = "PENDING",
                            submittedAt = now - 45 * min
                        ),
                        StudentVerificationEntity(
                            id = "#UN-241001",
                            userId = DEFAULT_USER_ID,
                            submittedName = "Lê Minh Anh",
                            submittedStudentId = "2113456",
                            campusEmail = "minhanh@truong.udn.vn",
                            university = "Đại học Bách khoa – ĐH Đà Nẵng",
                            faculty = "Khoa Công nghệ Thông tin",
                            cardImageResName = "img_student_card_submitted",
                            status = "APPROVED",
                            submittedAt = now - 30 * day,
                            reviewedAt = now - 29 * day
                        )
                    )
                )

                // 4. Listings (All active marketplace products + current user's listings across statuses + Combos)
                fun createListing(
                    id: String,
                    sellerId: String,
                    categoryId: String,
                    campusId: String,
                    hubName: String,
                    title: String,
                    price: Long,
                    originalPrice: Long? = null,
                    discountPercent: Int? = null,
                    condition: String = "Tốt",
                    isFree: Boolean = false,
                    listingType: String = "SINGLE",
                    status: String = "ACTIVE",
                    revisionNote: String? = null,
                    aiFlagged: Boolean = false,
                    aiFlagReason: String? = null,
                    viewCount: Int = 24,
                    saveCount: Int = 5,
                    imageResName: String,
                    galleryCsv: String = "",
                    description: String = "",
                    specsText: String = "",
                    createdAt: Long = now,
                    timeAgoLabel: String = "Hôm nay"
                ) = ListingEntity(
                    id = id,
                    sellerId = sellerId,
                    categoryId = categoryId,
                    campusId = campusId,
                    hubName = hubName,
                    listingType = listingType,
                    title = title,
                    normalizedTitle = SecurityUtils.normalizeText(title),
                    description = description.ifBlank {
                        "$title tình trạng $condition, giữ gìn cẩn thận. Giao dịch trực tiếp tại $hubName cho các bạn sinh viên kiểm tra thoải mái trước khi nhận."
                    },
                    condition = condition,
                    price = price,
                    originalPrice = originalPrice,
                    discountPercent = discountPercent,
                    isFree = isFree,
                    status = status,
                    revisionNote = revisionNote,
                    aiFlagged = aiFlagged,
                    aiFlagReason = aiFlagReason,
                    viewCount = viewCount,
                    saveCount = saveCount,
                    meetingSpotsCsv = "$hubName,Cổng chính,Thư viện",
                    availableTimesCsv = "Trưa (11:30 - 13:30),Tối (18:30 - 21:00)",
                    primaryImageResName = imageResName,
                    galleryImagesCsv = galleryCsv.ifBlank { imageResName },
                    specsText = specsText.ifBlank {
                        "Tình trạng|$condition;;Danh mục|${categories.find { it.id == categoryId }?.name ?: "Đồ sinh viên"};;Điểm hẹn|$hubName;;Xác minh|Sinh viên chính chủ"
                    },
                    createdAt = createdAt,
                    timeAgoLabel = timeAgoLabel
                )

                val allListings = listOf(
                    // Marketplace Products (Trần Hoàng Nam & others) + Current User Active Listings
                    createListing(
                        id = "casio1",
                        sellerId = "u_hoangnam",
                        categoryId = "electronics",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Máy tính Casio fx-580VN X chính hãng Bitex",
                        price = 380000L,
                        originalPrice = 650000L,
                        discountPercent = 42,
                        condition = "Tốt",
                        imageResName = "img_detail_rel_2",
                        galleryCsv = "img_detail_rel_2,img_search_res_2",
                        specsText = "Thương hiệu|Casio chính hãng;;Dòng máy|fx-580VN X (521 tính năng);;Tình trạng|Màn hình nét, còn tem Bitex;;Phụ kiện|Nắp trượt zin theo máy",
                        createdAt = now - 10 * min,
                        timeAgoLabel = "10p trước"
                    ),
                    createListing(
                        id = "casio2",
                        sellerId = "u_vanhung",
                        categoryId = "electronics",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Máy tính Casio fx-580VN X ClassWiz",
                        price = 350000L,
                        originalPrice = 650000L,
                        discountPercent = 46,
                        condition = "Tốt",
                        imageResName = "img_search_res_2",
                        createdAt = now - 30 * min,
                        timeAgoLabel = "30p trước"
                    ),
                    createListing(
                        id = "casio3",
                        sellerId = "u_thaovy",
                        categoryId = "electronics",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Máy tính Casio fx-580VN X màu hồng pastel",
                        price = 420000L,
                        originalPrice = 680000L,
                        discountPercent = 38,
                        condition = "Như mới",
                        imageResName = "img_detail_rel_2",
                        createdAt = now - 1 * hr,
                        timeAgoLabel = "1h trước"
                    ),
                    createListing(
                        id = "casio4",
                        sellerId = "u_hoangnam",
                        categoryId = "electronics",
                        campusId = "campus_bk",
                        hubName = "Giảng đường Khu B",
                        title = "Máy tính Casio fx 580 VNX còn bảo hành Bitex",
                        price = 390000L,
                        originalPrice = 670000L,
                        discountPercent = 41,
                        condition = "Tốt",
                        imageResName = "img_detail_rel_2",
                        createdAt = now - 2 * hr,
                        timeAgoLabel = "2h trước"
                    ),
                    createListing(
                        id = "casio5",
                        sellerId = "u_thaovy",
                        categoryId = "electronics",
                        campusId = "campus_bk",
                        hubName = "Thư viện trung tâm",
                        title = "Máy tính Casio fx-580VN X tặng kèm bao da",
                        price = 370000L,
                        originalPrice = 650000L,
                        discountPercent = 43,
                        condition = "Như mới",
                        imageResName = "img_search_res_2",
                        createdAt = now - 3 * hr,
                        timeAgoLabel = "3h trước"
                    ),
                    createListing(
                        id = "casio6",
                        sellerId = "u_hoangdat",
                        categoryId = "electronics",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Máy tính Casio fx-570VN Plus 2nd Edition",
                        price = 180000L,
                        originalPrice = 450000L,
                        discountPercent = 60,
                        condition = "Khá",
                        imageResName = "img_detail_rel_2",
                        createdAt = now - 24 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    // C++ & Programming Books
                    createListing(
                        id = "cpp1",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Giáo trình C++ & Lập trình hướng đối tượng",
                        price = 65000L,
                        originalPrice = 120000L,
                        discountPercent = 46,
                        condition = "Như mới",
                        imageResName = "img_search_res_1",
                        galleryCsv = "img_search_res_1,img_search_res_4,img_search_res_5",
                        specsText = "Môn học|Lập trình hướng đối tượng C++;;Nhà xuất bản|NXB ĐHQG TP.HCM;;Tình trạng|Giấy trắng tinh, không rách trang;;Ghi chú|Có note các bài lab trọng tâm",
                        createdAt = now - 15 * min,
                        timeAgoLabel = "15p trước"
                    ),
                    createListing(
                        id = "cpp2",
                        sellerId = "u_vanhung",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Giáo trình C++ nâng cao ĐH Bách Khoa",
                        price = 50000L,
                        condition = "Tốt",
                        imageResName = "img_search_res_4",
                        createdAt = now - 1 * hr,
                        timeAgoLabel = "1h trước"
                    ),
                    createListing(
                        id = "cpp3",
                        sellerId = "u_hoangdat",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Sách bài tập & giáo trình C++ cơ bản",
                        price = 0L,
                        isFree = true,
                        condition = "Tốt",
                        imageResName = "img_search_res_5",
                        createdAt = now - 2 * hr,
                        timeAgoLabel = "Hôm nay"
                    ),
                    createListing(
                        id = "cpp4",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Thư viện KTX",
                        title = "Giáo trình C++ thầy Trần Đan Thư",
                        price = 80000L,
                        condition = "Tốt",
                        imageResName = "img_search_res_4",
                        createdAt = now - 3 * hr,
                        timeAgoLabel = "3h trước"
                    ),
                    createListing(
                        id = "cpp5",
                        sellerId = "u_haidang",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Combo Đề cương & Giáo trình C++",
                        price = 55000L,
                        condition = "Khá",
                        imageResName = "img_search_res_5",
                        createdAt = now - 24 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    createListing(
                        id = "cpp6",
                        sellerId = "u_thaovy",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Giáo trình C++ Primer Plus (Tiếng Việt)",
                        price = 110000L,
                        condition = "Tốt",
                        imageResName = "img_search_res_1",
                        createdAt = now - 2 * day,
                        timeAgoLabel = "2 ngày trước"
                    ),
                    // General University Textbooks & Student Gear
                    createListing(
                        id = "p1",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_bk",
                        hubName = "Thư viện ĐH Bách khoa",
                        title = "Giáo trình Giải tích 1 & 2 ĐHBK",
                        price = 45000L,
                        originalPrice = 120000L,
                        discountPercent = 62,
                        condition = "Mới 95%",
                        imageResName = "img_product_giai_tich",
                        galleryCsv = "img_product_giai_tich,img_detail_giai_tich_1,img_detail_giai_tich_2,img_detail_giai_tich_3,img_detail_giai_tich_4",
                        specsText = "Ngành học|Khối kỹ thuật & CNTT;;Nhà xuất bản|NXB ĐHQG;;Tình trạng|Mới 95%, sách sạch sẽ, không rách;;Bao gồm|Tập 1 + Tập 2 + Note công thức",
                        createdAt = now - 20 * min,
                        timeAgoLabel = "20p trước"
                    ),
                    createListing(
                        id = "p3",
                        sellerId = "u_thaovy",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Cổng KTX",
                        title = "Bộ tài liệu Ôn thi Triết & Đề cương",
                        price = 0L,
                        isFree = true,
                        condition = "Khá",
                        imageResName = "img_product_tai_lieu_triet",
                        createdAt = now - 35 * min,
                        timeAgoLabel = "30p trước"
                    ),
                    createListing(
                        id = "p8",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_bk",
                        hubName = "Giảng đường Khu B",
                        title = "Giáo trình Cấu trúc dữ liệu & Giải thuật",
                        price = 55000L,
                        originalPrice = 110000L,
                        discountPercent = 50,
                        condition = "Như mới",
                        imageResName = "img_search_res_4",
                        createdAt = now - 4 * hr,
                        timeAgoLabel = "4h trước"
                    ),
                    createListing(
                        id = "p10",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Giáo trình Đại số tuyến tính",
                        price = 45000L,
                        originalPrice = 90000L,
                        discountPercent = 50,
                        condition = "Tốt",
                        imageResName = "img_detail_rel_1",
                        createdAt = now - 6 * hr,
                        timeAgoLabel = "6h trước"
                    ),
                    createListing(
                        id = "p11",
                        sellerId = "u_haidang",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Cổng KTX",
                        title = "Vở bài tập Vật lý đại cương 1",
                        price = 0L,
                        isFree = true,
                        condition = "Khá",
                        imageResName = "img_detail_rel_3",
                        createdAt = now - 7 * hr,
                        timeAgoLabel = "7h trước"
                    ),
                    createListing(
                        id = "p12",
                        sellerId = "u_hoangnam",
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Combo Đề thi & Đáp án Giải tích",
                        price = 30000L,
                        originalPrice = 60000L,
                        discountPercent = 50,
                        condition = "Tốt",
                        imageResName = "img_detail_rel_4",
                        createdAt = now - 8 * hr,
                        timeAgoLabel = "8h trước"
                    ),
                    createListing(
                        id = "p7",
                        sellerId = "u_haidang",
                        categoryId = "tools",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Bộ dụng cụ vẽ Kỹ thuật & Thước chữ T",
                        price = 75000L,
                        originalPrice = 130000L,
                        discountPercent = 42,
                        condition = "Tốt",
                        imageResName = "img_product_dung_cu_ve",
                        galleryCsv = "img_product_dung_cu_ve,img_search_res_3",
                        specsText = "Thành phần|Thước chữ T + Eke + Compa kỹ thuật;;Phù hợp|Kỹ thuật, Cơ khí, Xây dựng;;Tình trạng|Đầy đủ phụ kiện kèm hộp đựng",
                        createdAt = now - 3 * hr,
                        timeAgoLabel = "3h trước"
                    ),
                    createListing(
                        id = "p5",
                        sellerId = "u_thaovy",
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Bàn học gấp gọn sinh viên",
                        price = 220000L,
                        originalPrice = 340000L,
                        discountPercent = 35,
                        condition = "Như mới",
                        imageResName = "img_product_ban_hoc_gap",
                        createdAt = now - 5 * hr,
                        timeAgoLabel = "Hôm nay"
                    ),
                    createListing(
                        id = "p14",
                        sellerId = "u_hoangnam",
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Đèn học LED chống cận cắm USB",
                        price = 85000L,
                        originalPrice = 160000L,
                        discountPercent = 47,
                        condition = "Tốt",
                        imageResName = "img_combo_lamp",
                        createdAt = now - 22 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    createListing(
                        id = "p2",
                        sellerId = "u_vanhung",
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Bình giữ nhiệt Lock&Lock 500ml Inox",
                        price = 80000L,
                        originalPrice = 150000L,
                        discountPercent = 47,
                        condition = "Tốt",
                        imageResName = "img_product_binh_giu_nhiet",
                        createdAt = now - 1 * hr,
                        timeAgoLabel = "1h trước"
                    ),
                    createListing(
                        id = "p4",
                        sellerId = "u_vanhung",
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "Ký túc xá",
                        title = "Nồi cơm điện mini 1L Lock&Lock",
                        price = 180000L,
                        originalPrice = 350000L,
                        discountPercent = 48,
                        condition = "Tốt",
                        imageResName = "img_product_noi_com_dien",
                        createdAt = now - 24 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    createListing(
                        id = "p6",
                        sellerId = "u_thaovy",
                        categoryId = "electronics",
                        campusId = "campus_ute",
                        hubName = "Sảnh Khu A UTE",
                        title = "Tai nghe Type-C chống ồn nhẹ",
                        price = 60000L,
                        condition = "Tốt",
                        imageResName = "img_product_tai_nghe",
                        createdAt = now - 25 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    createListing(
                        id = "p16",
                        sellerId = "u_vanhung",
                        categoryId = "fashion",
                        campusId = "campus_bk",
                        hubName = "Giảng đường Khu B",
                        title = "Áo khoác đồng phục trường ĐHBK size L",
                        price = 90000L,
                        originalPrice = 180000L,
                        discountPercent = 50,
                        condition = "Tốt",
                        imageResName = "img_search_res_6",
                        createdAt = now - 2 * day,
                        timeAgoLabel = "2 ngày trước"
                    ),
                    // === Current user's (u_minhanh) Listings for MyListingsActivity ===
                    createListing(
                        id = "my_1",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
                        price = 100000L,
                        originalPrice = 180000L,
                        discountPercent = 44,
                        condition = "Như mới",
                        status = "ACTIVE",
                        viewCount = 48,
                        saveCount = 12,
                        imageResName = "img_listing_giai_tich",
                        galleryCsv = "img_listing_giai_tich,img_detail_giai_tich_1,img_detail_giai_tich_2",
                        createdAt = now - 2 * hr,
                        timeAgoLabel = "2 giờ trước"
                    ),
                    createListing(
                        id = "my_2",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "books",
                        campusId = "campus_bk",
                        hubName = "Thư viện trung tâm",
                        title = "Tài liệu ôn thi & Đề cương Giải tích",
                        price = 0L,
                        isFree = true,
                        condition = "Tốt",
                        status = "ACTIVE",
                        viewCount = 86,
                        saveCount = 19,
                        imageResName = "img_listing_de_cuong",
                        createdAt = now - 24 * hr,
                        timeAgoLabel = "Hôm qua"
                    ),
                    createListing(
                        id = "my_3",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu B",
                        title = "Đèn bàn tích điện chống cận",
                        price = 85000L,
                        condition = "Tốt",
                        status = "REVISION",
                        revisionNote = "Ảnh bìa chụp bị mờ/chói lóa, vui lòng chụp lại rõ nguồn sạc và nhãn hiệu sản phẩm.",
                        viewCount = 32,
                        saveCount = 4,
                        imageResName = "img_combo_lamp",
                        createdAt = now - 3 * hr,
                        timeAgoLabel = "3 giờ trước"
                    ),
                    createListing(
                        id = "my_4",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "electronics",
                        campusId = "campus_bk",
                        hubName = "Căng tin Khu B",
                        title = "Máy tính cầm tay Casio fx-580VN X",
                        price = 380000L,
                        condition = "Như mới",
                        status = "PENDING",
                        viewCount = 0,
                        saveCount = 0,
                        imageResName = "img_search_res_2",
                        createdAt = now - 5 * min,
                        timeAgoLabel = "Vừa đăng"
                    ),
                    createListing(
                        id = "my_5",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "Cổng KTX",
                        title = "Bình giữ nhiệt Lock&Lock 500ml",
                        price = 70000L,
                        condition = "Tốt",
                        status = "SOLD",
                        viewCount = 54,
                        saveCount = 9,
                        imageResName = "img_listing_binh_giu_nhiet",
                        createdAt = now - 3 * day,
                        timeAgoLabel = "3 ngày trước"
                    ),
                    createListing(
                        id = "my_6",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "books",
                        campusId = "campus_bk",
                        hubName = "Thư viện ĐH Bách khoa",
                        title = "Tài liệu Photo Đề thi có đáp án Giải tích",
                        price = 30000L,
                        condition = "Khá",
                        status = "REMOVED",
                        revisionNote = "Tài liệu vi phạm quy định tài liệu lưu hành nội bộ / chưa được cấp phép phân phối.",
                        viewCount = 12,
                        saveCount = 1,
                        imageResName = "img_detail_rel_4",
                        createdAt = now - 5 * day,
                        timeAgoLabel = "5 ngày trước"
                    ),
                    // === Combos (trọn bộ combo) ===
                    createListing(
                        id = "combo_active_1",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Combo 4 món góc học tập KTX",
                        price = 220000L,
                        originalPrice = 340000L,
                        discountPercent = 35,
                        condition = "Như mới",
                        listingType = "COMBO",
                        status = "ACTIVE",
                        viewCount = 67,
                        saveCount = 24,
                        imageResName = "img_combo_preview_hero",
                        galleryCsv = "img_combo_preview_hero,img_product_ban_hoc_gap,img_combo_lamp,img_product_binh_giu_nhiet",
                        description = "Trọn bộ 4 món thiết yếu góc học tập sinh viên ở KTX: bàn học gấp gỗ ép, đèn học LED chống cận 3 mức sáng, bình giữ nhiệt 500ml và bộ 2 giáo trình đại cương.",
                        specsText = "Số lượng|4 món ghép bộ;;Tiết kiệm|120.000đ (35%);;Địa điểm|Sảnh KTX Khu A;;Tình trạng|Đồng bộ mới đẹp",
                        createdAt = now - 4 * hr,
                        timeAgoLabel = "4 giờ trước"
                    ),
                    createListing(
                        id = "combo_rev_2",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "books",
                        campusId = "campus_bk",
                        hubName = "Thư viện ĐH Bách khoa",
                        title = "Combo 3 món tân sinh viên CNTT",
                        price = 280000L,
                        originalPrice = 420000L,
                        discountPercent = 33,
                        condition = "Tốt",
                        listingType = "COMBO",
                        status = "REVISION",
                        revisionNote = "Vui lòng chụp rõ tem mặt sau máy tính Casio để BQT xác thực chính hãng trước khi hiển thị.",
                        aiFlagged = true,
                        aiFlagReason = "AI gợi ý kiểm tra tem chính hãng máy tính trong combo",
                        viewCount = 18,
                        saveCount = 6,
                        imageResName = "img_detail_giai_tich_1",
                        galleryCsv = "img_detail_giai_tich_1,img_search_res_2,img_search_res_1",
                        createdAt = now - 10 * hr,
                        timeAgoLabel = "Hôm nay"
                    ),
                    createListing(
                        id = "combo_sold_3",
                        sellerId = DEFAULT_USER_ID,
                        categoryId = "books",
                        campusId = "campus_ktx",
                        hubName = "KTX Khu A",
                        title = "Combo 2 giáo trình Giải tích & Đại số",
                        price = 95000L,
                        originalPrice = 175000L,
                        discountPercent = 45,
                        condition = "Tốt",
                        listingType = "COMBO",
                        status = "SOLD",
                        viewCount = 91,
                        saveCount = 15,
                        imageResName = "img_product_ban_hoc_gap",
                        createdAt = now - 4 * day,
                        timeAgoLabel = "4 ngày trước"
                    ),
                    // Admin moderation pending combo
                    createListing(
                        id = "combo_admin_1",
                        sellerId = "u_quochuy",
                        categoryId = "dorm",
                        campusId = "campus_ktx",
                        hubName = "Sảnh KTX Khu A",
                        title = "Combo 4 món sinh viên năm nhất (Bàn học + Đèn + Sách + Bình)",
                        price = 260000L,
                        originalPrice = 390000L,
                        discountPercent = 33,
                        condition = "Tốt",
                        listingType = "COMBO",
                        status = "PENDING",
                        aiFlagged = true,
                        aiFlagReason = "Cần kiểm duyệt đồng bộ 4 món trước khi public",
                        viewCount = 0,
                        saveCount = 0,
                        imageResName = "img_combo_preview_hero",
                        galleryCsv = "img_combo_preview_hero,img_product_giai_tich,img_combo_lamp,img_product_ban_hoc_gap",
                        createdAt = now - 25 * min,
                        timeAgoLabel = "25 phút trước"
                    )
                )
                catalogDao.insertListings(allListings)

                // Combo items breakdown
                catalogDao.insertComboItems(
                    listOf(
                        ComboItemEntity(comboListingId = "combo_active_1", itemTitle = "Bàn học gấp gọn mặt gỗ sồi", itemCondition = "Như mới", imageResName = "img_product_ban_hoc_gap", estimatedPrice = 160000L, sortOrder = 0),
                        ComboItemEntity(comboListingId = "combo_active_1", itemTitle = "Đèn bàn LED chống cận 3 mức sáng", itemCondition = "Tốt", imageResName = "img_combo_lamp", estimatedPrice = 75000L, sortOrder = 1),
                        ComboItemEntity(comboListingId = "combo_active_1", itemTitle = "Bình giữ nhiệt 500ml inox", itemCondition = "Tốt", imageResName = "img_product_binh_giu_nhiet", estimatedPrice = 55000L, sortOrder = 2),
                        ComboItemEntity(comboListingId = "combo_active_1", itemTitle = "Bộ tài liệu Giải tích + Công thức", itemCondition = "Tốt", imageResName = "img_detail_rel_4", estimatedPrice = 50000L, sortOrder = 3),

                        ComboItemEntity(comboListingId = "combo_rev_2", itemTitle = "Máy tính Casio fx-580VN X", itemCondition = "Tốt", imageResName = "img_search_res_2", estimatedPrice = 300000L, sortOrder = 0),
                        ComboItemEntity(comboListingId = "combo_rev_2", itemTitle = "Giáo trình C++ Hướng đối tượng", itemCondition = "Như mới", imageResName = "img_search_res_1", estimatedPrice = 65000L, sortOrder = 1),
                        ComboItemEntity(comboListingId = "combo_rev_2", itemTitle = "Vở bài tập Đại số tuyến tính", itemCondition = "Tốt", imageResName = "img_detail_rel_1", estimatedPrice = 55000L, sortOrder = 2),

                        ComboItemEntity(comboListingId = "combo_sold_3", itemTitle = "Giáo trình Giải tích 1 & 2", itemCondition = "Tốt", imageResName = "img_product_giai_tich", estimatedPrice = 95000L, sortOrder = 0),
                        ComboItemEntity(comboListingId = "combo_sold_3", itemTitle = "Giáo trình Đại số tuyến tính", itemCondition = "Tốt", imageResName = "img_detail_rel_1", estimatedPrice = 80000L, sortOrder = 1),

                        ComboItemEntity(comboListingId = "combo_admin_1", itemTitle = "Giáo trình Giải tích 1", itemCondition = "Tốt", imageResName = "img_product_giai_tich", estimatedPrice = 70000L, sortOrder = 0),
                        ComboItemEntity(comboListingId = "combo_admin_1", itemTitle = "Đèn học chống cận", itemCondition = "Tốt", imageResName = "img_combo_lamp", estimatedPrice = 90000L, sortOrder = 1),
                        ComboItemEntity(comboListingId = "combo_admin_1", itemTitle = "Bàn học gấp gọn", itemCondition = "Như mới", imageResName = "img_product_ban_hoc_gap", estimatedPrice = 150000L, sortOrder = 2),
                        ComboItemEntity(comboListingId = "combo_admin_1", itemTitle = "Bộ đề thi có đáp án", itemCondition = "Tốt", imageResName = "img_detail_rel_4", estimatedPrice = 80000L, sortOrder = 3)
                    )
                )

                // 5. Initial Favorites for Default User (pointing to real listings!)
                catalogDao.insertFavorites(
                    listOf(
                        FavoriteEntity(DEFAULT_USER_ID, "p1", now - 4 * hr),
                        FavoriteEntity(DEFAULT_USER_ID, "casio1", now - 3 * hr),
                        FavoriteEntity(DEFAULT_USER_ID, "p4", now - 2 * hr),
                        FavoriteEntity(DEFAULT_USER_ID, "p5", now - 1 * hr)
                    )
                )

                // 6. Buy Demands & Matched Suggestions
                engagementDao.insertDemands(
                    listOf(
                        BuyDemandEntity(
                            id = "dem_1",
                            buyerId = DEFAULT_USER_ID,
                            itemName = "Giáo trình Giải tích 1 & 2",
                            categoryId = "books",
                            categoryName = "Sách & Giáo trình",
                            minCondition = "Khá trở lên",
                            maxPrice = 90000L,
                            acceptCombo = true,
                            schoolsCsv = "ĐH Bách khoa, KTX Khu A",
                            durationDays = 14,
                            visibility = "PUBLIC",
                            notes = "Cần bản sạch sẽ không rách trang, có note công thức càng tốt.",
                            status = "ACTIVE",
                            createdAt = now - 2 * day
                        ),
                        BuyDemandEntity(
                            id = "dem_2",
                            buyerId = DEFAULT_USER_ID,
                            itemName = "Máy tính Casio fx-580VN X",
                            categoryId = "electronics",
                            categoryName = "Đồ điện tử",
                            minCondition = "Tốt",
                            maxPrice = 400000L,
                            acceptCombo = true,
                            schoolsCsv = "Tất cả cơ sở",
                            durationDays = 14,
                            visibility = "PUBLIC",
                            notes = "Ưu tiên máy còn tem Bitex và nắp trượt.",
                            status = "ACTIVE",
                            createdAt = now - 1 * day
                        ),
                        BuyDemandEntity(
                            id = "dem_3",
                            buyerId = DEFAULT_USER_ID,
                            itemName = "Bình giữ nhiệt Lock&Lock",
                            categoryId = "dorm",
                            categoryName = "Đồ phòng trọ / KTX",
                            minCondition = "Tốt",
                            maxPrice = 120000L,
                            acceptCombo = false,
                            schoolsCsv = "KTX Khu A",
                            durationDays = 7,
                            visibility = "PRIVATE",
                            notes = "Loại 500ml inox 304.",
                            status = "ACTIVE",
                            createdAt = now - 10 * hr
                        ),
                        BuyDemandEntity(
                            id = "dem_4",
                            buyerId = DEFAULT_USER_ID,
                            itemName = "Combo tân sinh viên CNTT",
                            categoryId = "books",
                            categoryName = "Sách & Giáo trình",
                            minCondition = "Tốt",
                            maxPrice = 200000L,
                            acceptCombo = true,
                            schoolsCsv = "ĐH Bách khoa",
                            durationDays = 30,
                            visibility = "PUBLIC",
                            notes = "Đã mua đủ sách kỳ 1 tại Thư viện trung tâm.",
                            status = "BOUGHT",
                            createdAt = now - 6 * day
                        ),
                        // Flagged demand for Admin moderation
                        BuyDemandEntity(
                            id = "dem_admin_flag",
                            buyerId = "u_hoangdat",
                            itemName = "Cần mua đề thi + phao thi môn Triết học",
                            categoryId = "books",
                            categoryName = "Sách & Giáo trình",
                            minCondition = "Tất cả",
                            maxPrice = 50000L,
                            acceptCombo = false,
                            schoolsCsv = "ĐH Bách khoa",
                            durationDays = 7,
                            visibility = "PUBLIC",
                            notes = "Nhắn riêng mình gửi tiền liền.",
                            status = "FLAGGED",
                            aiFlagged = true,
                            aiFlagReason = "Từ khóa nhạy cảm: 'phao thi', vi phạm quy chế học vụ trường",
                            createdAt = now - 40 * min
                        )
                    )
                )

                engagementDao.insertDemandMatches(
                    listOf(
                        DemandMatchEntity("dem_1", "p1", false, now - 1 * hr),
                        DemandMatchEntity("dem_1", "p12", false, now - 2 * hr),
                        DemandMatchEntity("dem_1", "p10", false, now - 3 * hr),
                        DemandMatchEntity("dem_2", "casio1", false, now - 1 * hr),
                        DemandMatchEntity("dem_2", "casio2", false, now - 2 * hr),
                        DemandMatchEntity("dem_3", "p2", false, now - 1 * hr)
                    )
                )

                // 7. Chat Threads, Messages, Appointments
                engagementDao.insertThreads(
                    listOf(
                        ChatThreadEntity(
                            id = "th_hoangnam_giaitich",
                            listingId = "p1",
                            listingTitle = "Giáo trình Giải tích 1 & 2",
                            listingPrice = 45000L,
                            listingImageResName = "img_product_giai_tich",
                            buyerId = DEFAULT_USER_ID,
                            sellerId = "u_hoangnam",
                            lastMessage = "Ok bạn nhé, mình đang soạn sách mang xuống đây.",
                            lastMessageAt = now - 10 * min,
                            lastTimeLabel = "15:30",
                            unreadCount = 1,
                            isPinned = true
                        ),
                        ChatThreadEntity(
                            id = "th_vanhung_noicom",
                            listingId = "p4",
                            listingTitle = "Nồi cơm điện mini 1L Lock&Lock",
                            listingPrice = 180000L,
                            listingImageResName = "img_product_noi_com_dien",
                            buyerId = DEFAULT_USER_ID,
                            sellerId = "u_vanhung",
                            lastMessage = "Nồi cơm điện bạn còn bán không vậy?",
                            lastMessageAt = now - 24 * hr,
                            lastTimeLabel = "Hôm qua",
                            unreadCount = 0
                        ),
                        ChatThreadEntity(
                            id = "th_thaovy_banhoc",
                            listingId = "p5",
                            listingTitle = "Bàn học gấp gọn sinh viên",
                            listingPrice = 220000L,
                            listingImageResName = "img_product_ban_hoc_gap",
                            buyerId = "u_thaovy",
                            sellerId = DEFAULT_USER_ID,
                            lastMessage = "Cảm ơn bạn nhé, bàn học dùng rất tốt!",
                            lastMessageAt = now - 2 * day,
                            lastTimeLabel = "2 ngày",
                            unreadCount = 0
                        ),
                        ChatThreadEntity(
                            id = "th_phuonguyen_casio",
                            listingId = "casio1",
                            listingTitle = "Máy tính Casio fx-580VN X",
                            listingPrice = 380000L,
                            listingImageResName = "img_detail_rel_2",
                            buyerId = "u_phuonguyen",
                            sellerId = DEFAULT_USER_ID,
                            lastMessage = "Máy tính còn mới 95% không bạn ơi?",
                            lastMessageAt = now - 2 * hr,
                            lastTimeLabel = "14:15",
                            unreadCount = 1
                        )
                    )
                )

                val appt1Id = "appt_hoangnam_1"
                engagementDao.insertAppointments(
                    listOf(
                        AppointmentEntity(
                            id = appt1Id,
                            threadId = "th_hoangnam_giaitich",
                            listingId = "p1",
                            listingTitle = "Giáo trình Giải tích 1 & 2 (Bách Khoa)",
                            proposerId = "u_hoangnam",
                            receiverId = DEFAULT_USER_ID,
                            scheduledDateText = "Hôm nay",
                            scheduledTimeText = "16:00",
                            locationHub = "Sảnh KTX Khu A – gần bàn bảo vệ",
                            note = "Mang theo tập 1 và tập 2 để kiểm tra tại chỗ",
                            status = "PENDING",
                            createdAt = now - 12 * min
                        )
                    )
                )

                engagementDao.insertMessages(
                    listOf(
                        ChatMessageEntity(
                            id = "msg_1",
                            threadId = "th_hoangnam_giaitich",
                            senderId = DEFAULT_USER_ID,
                            messageType = "TEXT",
                            content = "Chào bạn, bộ Giáo trình Giải tích 1 & 2 vẫn còn hàng chứ ạ? Mình ở KTX Khu A muốn qua lấy trong chiều nay.",
                            isRead = true,
                            createdAt = now - 25 * min,
                            timeLabel = "15:18"
                        ),
                        ChatMessageEntity(
                            id = "msg_2",
                            threadId = "th_hoangnam_giaitich",
                            senderId = "u_hoangnam",
                            messageType = "TEXT",
                            content = "Chào Minh Anh, sách vẫn còn nhé! Sách mới 95%, không rách trang nào. 16h chiều nay mình xuống sảnh KTX Khu A nhé?",
                            isRead = true,
                            createdAt = now - 20 * min,
                            timeLabel = "15:22"
                        ),
                        ChatMessageEntity(
                            id = "msg_3",
                            threadId = "th_hoangnam_giaitich",
                            senderId = "u_hoangnam",
                            messageType = "APPOINTMENT",
                            content = "Lịch hẹn giao dịch: 16:00 Hôm nay tại Sảnh KTX Khu A – gần bàn bảo vệ",
                            appointmentId = appt1Id,
                            isRead = true,
                            createdAt = now - 12 * min,
                            timeLabel = "15:26"
                        ),
                        ChatMessageEntity(
                            id = "msg_4",
                            threadId = "th_hoangnam_giaitich",
                            senderId = "u_hoangnam",
                            messageType = "TEXT",
                            content = "Ok bạn nhé, mình đang soạn sách mang xuống đây.",
                            isRead = false,
                            createdAt = now - 10 * min,
                            timeLabel = "15:30"
                        ),
                        ChatMessageEntity(
                            id = "msg_vh_1",
                            threadId = "th_vanhung_noicom",
                            senderId = DEFAULT_USER_ID,
                            messageType = "TEXT",
                            content = "Nồi cơm điện bạn còn bán không vậy?",
                            isRead = true,
                            createdAt = now - 24 * hr,
                            timeLabel = "Hôm qua"
                        ),
                        ChatMessageEntity(
                            id = "msg_tv_1",
                            threadId = "th_thaovy_banhoc",
                            senderId = "u_thaovy",
                            messageType = "TEXT",
                            content = "Cảm ơn bạn nhé, bàn học dùng rất tốt!",
                            isRead = true,
                            createdAt = now - 2 * day,
                            timeLabel = "2 ngày trước"
                        ),
                        ChatMessageEntity(
                            id = "msg_pu_1",
                            threadId = "th_phuonguyen_casio",
                            senderId = "u_phuonguyen",
                            messageType = "TEXT",
                            content = "Máy tính còn mới 95% không bạn ơi?",
                            isRead = false,
                            createdAt = now - 2 * hr,
                            timeLabel = "14:15"
                        )
                    )
                )

                // 8. Transactions & Reviews
                engagementDao.insertTransactions(
                    listOf(
                        TransactionEntity(
                            id = "tx_1",
                            listingId = "my_5",
                            listingTitle = "Bình giữ nhiệt Lock&Lock 500ml",
                            priceText = "70.000đ",
                            priceAmount = 70000L,
                            sellerId = DEFAULT_USER_ID,
                            buyerId = "u_phuonguyen",
                            partnerName = "Đỗ Phương Uyên",
                            location = "Cổng KTX",
                            completedAt = now - 3 * day
                        ),
                        TransactionEntity(
                            id = "tx_2",
                            listingId = "combo_sold_3",
                            listingTitle = "Combo 2 giáo trình Giải tích & Đại số",
                            priceText = "95.000đ",
                            priceAmount = 95000L,
                            sellerId = DEFAULT_USER_ID,
                            buyerId = "u_hoangnam",
                            partnerName = "Trần Hoàng Nam",
                            location = "KTX Khu A",
                            completedAt = now - 4 * day
                        )
                    )
                )

                engagementDao.insertReviews(
                    listOf(
                        ReviewEntity(
                            id = "rev_1",
                            transactionId = "tx_2",
                            listingId = "p1",
                            listingTitle = "Giáo trình Giải tích 1 & 2",
                            listingPriceText = "45.000đ",
                            listingImageResName = "img_listing_giai_tich",
                            reviewerId = "u_hoangnam",
                            revieweeId = DEFAULT_USER_ID,
                            rating = 5,
                            tagsCsv = "Đúng hẹn,Sách đẹp như mô tả,Thân thiện",
                            comment = "Bạn giao sách rất đúng giờ ở sảnh KTX Khu A, sách còn mới tinh và được tặng kèm bộ đề cương ôn tập chi tiết nữa!",
                            replyText = "Cảm ơn Nam đã ủng hộ nhé, chúc bạn thi tốt học kỳ này!",
                            replyAt = now - 2 * day,
                            createdAt = now - 3 * day,
                            timeAgoLabel = "3 ngày trước"
                        ),
                        ReviewEntity(
                            id = "rev_2",
                            transactionId = "tx_1",
                            listingId = "my_5",
                            listingTitle = "Bình giữ nhiệt Lock&Lock 500ml",
                            listingPriceText = "70.000đ",
                            listingImageResName = "img_listing_binh_giu_nhiet",
                            reviewerId = "u_phuonguyen",
                            revieweeId = DEFAULT_USER_ID,
                            rating = 5,
                            tagsCsv = "Đồ sạch sẽ,Giá sinh viên,Trả lời nhanh",
                            comment = "Bình giữ nhiệt còn rất mới, bạn ấy lau rửa sạch sẽ trước khi giao. Rất uy tín!",
                            replyText = null,
                            createdAt = now - 4 * day,
                            timeAgoLabel = "4 ngày trước"
                        ),
                        // Written by DEFAULT_USER_ID to Hoang Nam
                        ReviewEntity(
                            id = "rev_3",
                            transactionId = null,
                            listingId = "casio1",
                            listingTitle = "Máy tính Casio fx-580VN X",
                            listingPriceText = "380.000đ",
                            listingImageResName = "img_detail_rel_2",
                            reviewerId = DEFAULT_USER_ID,
                            revieweeId = "u_hoangnam",
                            rating = 5,
                            tagsCsv = "Chính hãng,Đúng hẹn",
                            comment = "Máy chạy mượt, còn nguyên tem Bitex, giao dịch nhanh gọn tại Thư viện trung tâm.",
                            createdAt = now - 5 * day,
                            timeAgoLabel = "5 ngày trước"
                        ),
                        ReviewEntity(
                            id = "rev_4",
                            transactionId = null,
                            listingId = "p1",
                            listingTitle = "Giáo trình Giải tích 1 & 2 ĐHBK",
                            listingPriceText = "45.000đ",
                            listingImageResName = "img_product_giai_tich",
                            reviewerId = "u_thaovy",
                            revieweeId = "u_hoangnam",
                            rating = 5,
                            tagsCsv = "Nhiệt tình,Sách đẹp",
                            comment = "Anh Nam nhiệt tình cực kỳ, hướng dẫn luôn mấy phần ôn thi trọng tâm!",
                            createdAt = now - 7 * day,
                            timeAgoLabel = "1 tuần trước"
                        )
                    )
                )

                // 9. Notifications & Settings
                engagementDao.upsertNotificationSetting(NotificationSettingEntity(userId = DEFAULT_USER_ID))
                engagementDao.insertNotifications(
                    listOf(
                        NotificationEntity(
                            id = "noti_1",
                            userId = DEFAULT_USER_ID,
                            category = "TRADE",
                            type = "APPOINTMENT",
                            tagLabel = "Campus hẹn gặp",
                            title = "Lịch hẹn giao dịch mới",
                            body = "Trần Hoàng Nam muốn hẹn 16:00 hôm nay tại Sảnh KTX Khu A để trao đổi Giáo trình Giải tích.",
                            refType = "APPOINTMENT",
                            refId = appt1Id,
                            extraMeta = "Trần Hoàng Nam",
                            extraMeta2 = "th_hoangnam_giaitich",
                            actionLabel = "Xác nhận hẹn",
                            secondaryActionLabel = "Xem chi tiết",
                            isRead = false,
                            timeBucket = "HÔM NAY",
                            timeLabel = "10 phút trước",
                            createdAt = now - 10 * min
                        ),
                        NotificationEntity(
                            id = "noti_2",
                            userId = DEFAULT_USER_ID,
                            category = "TRADE",
                            type = "CHAT",
                            tagLabel = "Tin nhắn",
                            title = "Tin nhắn mới từ người bán",
                            body = "Trần Hoàng Nam đã gửi tin nhắn: \"Ok bạn nhé, mình đang soạn sách mang xuống đây.\"",
                            refType = "THREAD",
                            refId = "th_hoangnam_giaitich",
                            extraMeta = "Trần Hoàng Nam",
                            extraMeta2 = "Giáo trình Giải tích 1 & 2",
                            isRead = false,
                            timeBucket = "HÔM NAY",
                            timeLabel = "25 phút trước",
                            createdAt = now - 25 * min
                        ),
                        NotificationEntity(
                            id = "noti_3",
                            userId = DEFAULT_USER_ID,
                            category = "LISTING",
                            type = "MODERATION_APPROVED",
                            tagLabel = "Kiểm duyệt tự động",
                            title = "Tin đăng đã lên sàn Campus",
                            body = "Tin \"Giáo trình Giải tích 1 & 2 – NXB ĐHQG\" của bạn đã được kiểm duyệt thành công và hiển thị tới sinh viên toàn trường.",
                            refType = "LISTING",
                            refId = "my_1",
                            extraMeta = "Đang mở bán",
                            isRead = true,
                            timeBucket = "HÔM NAY",
                            timeLabel = "1 giờ trước",
                            createdAt = now - 1 * hr
                        ),
                        NotificationEntity(
                            id = "noti_4",
                            userId = DEFAULT_USER_ID,
                            category = "LISTING",
                            type = "MODERATION_REVISION",
                            tagLabel = "Cần cập nhật",
                            title = "Yêu cầu sửa tin đăng",
                            body = "Tin \"Đèn bàn tích điện chống cận\": Ảnh bìa bị mờ, vui lòng chụp lại rõ nguồn sạc và nhãn hiệu.",
                            refType = "LISTING",
                            refId = "my_3",
                            actionLabel = "Sửa ngay",
                            isRead = false,
                            timeBucket = "HÔM QUA",
                            timeLabel = "Hôm qua, 15:10",
                            createdAt = now - 24 * hr
                        ),
                        NotificationEntity(
                            id = "noti_5",
                            userId = DEFAULT_USER_ID,
                            category = "SYSTEM",
                            type = "MATCH_ALERT",
                            tagLabel = "Phù hợp nhu cầu",
                            title = "Có người đăng món bạn đang tìm!",
                            body = "Máy tính Casio fx-580VN X (350.000đ) vừa được đăng gần KTX Khu A, khớp với nhu cầu theo dõi của bạn.",
                            refType = "LISTING",
                            refId = "casio2",
                            actionLabel = "Xem ngay",
                            isRead = true,
                            timeBucket = "HÔM QUA",
                            timeLabel = "Hôm qua, 09:20",
                            createdAt = now - 30 * hr
                        ),
                        NotificationEntity(
                            id = "noti_6",
                            userId = DEFAULT_USER_ID,
                            category = "SYSTEM",
                            type = "VERIFICATION",
                            tagLabel = "Xác minh sinh viên",
                            title = "Tài khoản sinh viên đã xác minh",
                            body = "Chúc mừng Lê Minh Anh! Thẻ sinh viên ĐH Bách khoa của bạn đã được duyệt chính thức.",
                            refType = "VERIFICATION",
                            refId = "#UN-241001",
                            isRead = true,
                            timeBucket = "TRƯỚC ĐÓ",
                            timeLabel = "3 ngày trước",
                            createdAt = now - 3 * day
                        )
                    )
                )

                // 10. Search History & Moderation Reports
                listOf("Giáo trình Giải tích 1", "Máy tính Casio fx-580VN X", "Đồ dùng KTX Khu A").reversed().forEachIndexed { idx, q ->
                    engagementDao.insertSearchHistory(
                        SearchHistoryEntity(
                            userId = DEFAULT_USER_ID,
                            query = q,
                            normalizedQuery = SecurityUtils.normalizeText(q),
                            searchedAt = now - (idx + 1) * hr
                        )
                    )
                }

                // Reports for AdminListingModerationActivity (seeded alongside flagged listings)
                catalogDao.insertListings(
                    listOf(
                        createListing(
                            id = "rep_listing_1",
                            sellerId = "u_hoangnam",
                            categoryId = "books",
                            campusId = "campus_ktx",
                            hubName = "Cổng KTX",
                            title = "Bán đề thi cuối kỳ môn Giải tích kèm lời giải",
                            price = 80000L,
                            condition = "Tốt",
                            status = "ACTIVE",
                            imageResName = "img_detail_rel_4",
                            createdAt = now - 2 * hr
                        ),
                        createListing(
                            id = "rep_listing_2",
                            sellerId = "u_hoangdat",
                            categoryId = "dorm",
                            campusId = "campus_ktx",
                            hubName = "Ký túc xá",
                            title = "Thuốc lá điện tử / Pod mini thơm phòng",
                            price = 150000L,
                            condition = "Tốt",
                            status = "ACTIVE",
                            imageResName = "img_product_binh_giu_nhiet",
                            createdAt = now - 3 * hr
                        ),
                        createListing(
                            id = "rep_listing_3",
                            sellerId = "u_thaovy",
                            categoryId = "electronics",
                            campusId = "campus_bk",
                            hubName = "Thư viện",
                            title = "Pass lại tài khoản Netflix dùng chung giá rẻ",
                            price = 30000L,
                            condition = "Tốt",
                            status = "ACTIVE",
                            imageResName = "img_product_tai_nghe",
                            createdAt = now - 4 * hr
                        )
                    )
                )

                engagementDao.insertReports(
                    listOf(
                        ReportEntity(
                            id = "rep_1",
                            reporterId = "u_vanhung",
                            targetType = "LISTING",
                            targetId = "rep_listing_1",
                            targetTitle = "Bán đề thi cuối kỳ môn Giải tích kèm lời giải",
                            priceDisplay = "80.000đ",
                            sellerDisplay = "Hoàng Nam (K66) • Cổng KTX",
                            reason = "⚠️ Báo cáo: Vi phạm quy chế thi cử / học vụ trường",
                            reportCount = 3,
                            status = "OPEN",
                            createdAt = now - 2 * hr
                        ),
                        ReportEntity(
                            id = "rep_2",
                            reporterId = "u_phuonguyen",
                            targetType = "LISTING",
                            targetId = "rep_listing_2",
                            targetTitle = "Thuốc lá điện tử / Pod mini thơm phòng",
                            priceDisplay = "150.000đ",
                            sellerDisplay = "Hoàng Đạt (K68) • Ký túc xá",
                            reason = "⚠️ Báo cáo: Hàng cấm trong khuôn viên trường",
                            reportCount = 5,
                            status = "OPEN",
                            createdAt = now - 3 * hr
                        ),
                        ReportEntity(
                            id = "rep_3",
                            reporterId = "u_haidang",
                            targetType = "LISTING",
                            targetId = "rep_listing_3",
                            targetTitle = "Pass lại tài khoản Netflix dùng chung giá rẻ",
                            priceDisplay = "30.000đ",
                            sellerDisplay = "Thảo Vy (K67) • Thư viện",
                            reason = "⚠️ Báo cáo: Spam dịch vụ trực tuyến không hợp lệ",
                            reportCount = 2,
                            status = "OPEN",
                            createdAt = now - 4 * hr
                        )
                    )
                )
                ensureAdminOpsSeeded(db)
            }
            seededInProcess = true
        }
    }

    private suspend fun ensureAdminOpsSeeded(db: UniTradeDatabase) {
        val eng = db.engagementDao()
        val now = System.currentTimeMillis()
        val min = 60_000L
        val hr = 3_600_000L

        if (eng.getAllReasonTemplates().isEmpty()) {
            eng.insertReasonTemplates(
                listOf(
                    AdminReasonTemplateEntity(
                        id = "tpl_rev_1",
                        category = "LISTING_REVISION",
                        title = "Ảnh sản phẩm mờ hoặc thiếu góc chụp",
                        body = "Ảnh đăng tải hiện bị mờ/thiếu góc chụp thực tế. Vui lòng chụp lại rõ nét tối thiểu 2 góc.",
                        severity = "LOW",
                        usageCount = 14
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_rev_2",
                        category = "LISTING_REVISION",
                        title = "Sai danh mục hoặc thiếu mô tả tình trạng",
                        body = "Bài đăng chưa chọn đúng danh mục hoặc thiếu mô tả chi tiết tình trạng sử dụng (%).",
                        severity = "LOW",
                        usageCount = 9
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_rev_3",
                        category = "LISTING_REVISION",
                        title = "Giá bán chưa rõ ràng / nghi vấn câu tương tác",
                        body = "Vui lòng cập nhật đúng giá thực tế (hoặc bật chế độ Tặng miễn phí 0đ nếu là đồ cho tặng).",
                        severity = "MEDIUM",
                        usageCount = 6
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_rm_1",
                        category = "LISTING_REMOVE",
                        title = "Tài liệu thi cử / đề thi cấm lưu hành",
                        body = "Nội dung liên quan đến đề thi, phao thi hoặc tài liệu mật vi phạm quy chế học vụ nhà trường.",
                        severity = "HIGH",
                        usageCount = 5
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_rm_2",
                        category = "LISTING_REMOVE",
                        title = "Hàng cấm KTX / Vape, Pod, đồ uống có cồn",
                        body = "Mặt hàng thuộc danh mục cấm mua bán trao đổi trong khuôn viên Đại học và Ký túc xá.",
                        severity = "HIGH",
                        usageCount = 4
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_rm_3",
                        category = "LISTING_REMOVE",
                        title = "Hàng giả / Replica 1:1 / Spam dịch vụ",
                        body = "Sản phẩm bị phản ánh là hàng nhái, kém chất lượng hoặc bài đăng spam dịch vụ ngoài sinh viên.",
                        severity = "MEDIUM",
                        usageCount = 3
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_stu_1",
                        category = "STUDENT_REJECT",
                        title = "Ảnh thẻ SV mờ, lóa sáng không đọc được MSSV",
                        body = "Ảnh chụp thẻ sinh viên bị lóa hoặc mờ số MSSV. Vui lòng chụp lại dưới ánh sáng rõ nét.",
                        severity = "LOW",
                        usageCount = 11
                    ),
                    AdminReasonTemplateEntity(
                        id = "tpl_stu_2",
                        category = "STUDENT_REJECT",
                        title = "Họ tên hoặc MSSV chưa khớp email trường",
                        body = "Thông tin MSSV nhập vào không trùng khớp với họ tên trên ảnh thẻ sinh viên tải lên.",
                        severity = "MEDIUM",
                        usageCount = 4
                    )
                )
            )
        }

        if (eng.getAllModerators().isEmpty()) {
            eng.insertModerators(
                listOf(
                    AdminModeratorEntity(
                        id = "mod_super_1",
                        fullName = "Ban Quản Trị UniTrade",
                        email = ADMIN_EMAIL,
                        studentId = "ADMIN-01",
                        campusName = "ĐH Sư phạm Kỹ thuật (UTE)",
                        roleTitle = "SUPER_ADMIN",
                        canApproveListings = true,
                        canVerifyStudents = true,
                        canRemoveReports = true,
                        canEditPolicy = true,
                        isActive = true
                    ),
                    AdminModeratorEntity(
                        id = "mod_bk_1",
                        fullName = "Nguyễn Minh Tuấn",
                        email = "tuan.bk@dut.udn.vn",
                        studentId = "102210142",
                        campusName = "ĐH Bách khoa – ĐHĐN",
                        roleTitle = "MOD_LISTING",
                        canApproveListings = true,
                        canVerifyStudents = true,
                        canRemoveReports = false,
                        canEditPolicy = false,
                        isActive = true
                    ),
                    AdminModeratorEntity(
                        id = "mod_due_1",
                        fullName = "Trần Thảo Vy",
                        email = "vy.kt@due.udn.vn",
                        studentId = "24112140118",
                        campusName = "ĐH Kinh tế – ĐHĐN",
                        roleTitle = "MOD_STUDENT",
                        canApproveListings = false,
                        canVerifyStudents = true,
                        canRemoveReports = false,
                        canEditPolicy = false,
                        isActive = true
                    ),
                    AdminModeratorEntity(
                        id = "mod_ktx_1",
                        fullName = "Phạm Hoàng Đạt",
                        email = "dat.vku@vku.udn.vn",
                        studentId = "24IT089",
                        campusName = "KTX Khu A & VKU",
                        roleTitle = "MOD_SUPPORT",
                        canApproveListings = true,
                        canVerifyStudents = false,
                        canRemoveReports = true,
                        canEditPolicy = false,
                        isActive = false
                    )
                )
            )
        }

        if (eng.countAuditLogs() == 0) {
            eng.insertAuditLogs(
                listOf(
                    AdminAuditLogEntity(
                        id = "audit_seed_1",
                        actorName = "Ban Quản Trị UniTrade",
                        actorRole = "SUPER_ADMIN",
                        actionType = "APPROVE_LISTING",
                        targetType = "LISTING",
                        targetId = "p_giai_tich",
                        targetTitle = "Giáo trình Giải tích 1 & 2 - ĐH Bách khoa",
                        detailNote = "Duyệt hiển thị lên sàn sau kiểm tra AI hợp lệ.",
                        createdAt = now - 15 * min
                    ),
                    AdminAuditLogEntity(
                        id = "audit_seed_2",
                        actorName = "Nguyễn Minh Tuấn",
                        actorRole = "MOD_LISTING",
                        actionType = "REVISION_LISTING",
                        targetType = "COMBO",
                        targetId = "combo_ktx_4",
                        targetTitle = "Combo phòng trọ KTX (4 món)",
                        detailNote = "Yêu cầu bổ sung ảnh thật mặt bàn gấp và dây sạc đèn LED.",
                        createdAt = now - 42 * min
                    ),
                    AdminAuditLogEntity(
                        id = "audit_seed_3",
                        actorName = "Trần Thảo Vy",
                        actorRole = "MOD_STUDENT",
                        actionType = "APPROVE_STUDENT",
                        targetType = "STUDENT",
                        targetId = "u_minhanh",
                        targetTitle = "Lê Minh Anh (MSSV: 102220188)",
                        detailNote = "Khớp thẻ sinh viên chính chủ ĐH Bách khoa, cấp tick xanh.",
                        createdAt = now - 2 * hr
                    ),
                    AdminAuditLogEntity(
                        id = "audit_seed_4",
                        actorName = "Ban Quản Trị UniTrade",
                        actorRole = "SUPER_ADMIN",
                        actionType = "REMOVE_LISTING",
                        targetType = "REPORT",
                        targetId = "rep_seed_1",
                        targetTitle = "Bán phao thi Giải tích 1 photo sẵn",
                        detailNote = "Gỡ bài đăng vi phạm quy chế học vụ & cộng 1 lần cảnh cáo người đăng.",
                        createdAt = now - 4 * hr
                    ),
                    AdminAuditLogEntity(
                        id = "audit_seed_5",
                        actorName = "Ban Quản Trị UniTrade",
                        actorRole = "SUPER_ADMIN",
                        actionType = "POLICY_CHANGE",
                        targetType = "POLICY",
                        targetId = "ai_policy",
                        targetTitle = "Bật quét từ khóa & giá bất thường 1đ-999đ",
                        detailNote = "Đồng bộ cấu hình AI Auto-Moderation sang luồng đăng bài Sinh viên.",
                        createdAt = now - 6 * hr
                    )
                )
            )
        }
    }
}

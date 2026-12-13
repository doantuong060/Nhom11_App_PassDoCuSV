-- ============================================================================
-- CƠ SỞ DỮ LIỆU SQL SERVER: dbPassDoCuSinhVien
-- Dự án: Ứng dụng Trao đổi & Pass Đồ Cũ Sinh Viên (Nhóm 11)
-- Máy chủ: .\MSSQLSERVER02 (APPLE-MEWMEW\MSSQLSERVER02)
-- Toàn bộ 28 bảng (Sinh viên + Cổng Quản trị Admin), khóa ngoại, View và dữ liệu Tiếng Việt
-- ============================================================================

IF DB_ID(N'dbPassDoCuSinhVien') IS NULL
BEGIN
    CREATE DATABASE [dbPassDoCuSinhVien];
END
GO

USE [dbPassDoCuSinhVien];
GO

-- ============================================================================
-- 0. DỌN DẸP CÁC BẢNG / VIEW TIẾNG ANH CŨ (NẾU TỒN TẠI) ĐỂ ĐẢM BẢO SẠCH 100%
-- ============================================================================
IF OBJECT_ID(N'dbo.vw_ActiveListings', N'V') IS NOT NULL DROP VIEW dbo.vw_ActiveListings;
IF OBJECT_ID(N'dbo.vw_DemandMatchDetails', N'V') IS NOT NULL DROP VIEW dbo.vw_DemandMatchDetails;
GO

DROP TABLE IF EXISTS
    dbo.support_tickets,
    dbo.reports,
    dbo.search_history,
    dbo.notification_settings,
    dbo.notifications,
    dbo.reviews,
    dbo.transactions,
    dbo.appointments,
    dbo.chat_messages,
    dbo.chat_threads,
    dbo.demand_matches,
    dbo.buy_demands,
    dbo.price_trackings,
    dbo.saved_sellers,
    dbo.favorites,
    dbo.combo_items,
    dbo.listings,
    dbo.student_verifications,
    dbo.otp_tokens,
    dbo.user_sessions,
    dbo.users,
    dbo.categories,
    dbo.campus_hubs,
    dbo.campuses;
GO

-- Drop lại các bảng Tiếng Việt nếu chạy lại script để làm mới toàn bộ dữ liệu Tiếng Việt
IF OBJECT_ID(N'dbo.vw_TinDangDangBan', N'V') IS NOT NULL DROP VIEW dbo.vw_TinDangDangBan;
IF OBJECT_ID(N'dbo.vw_ChiTietKhopNhuCau', N'V') IS NOT NULL DROP VIEW dbo.vw_ChiTietKhopNhuCau;
IF OBJECT_ID(N'dbo.vw_TongQuanKiemDuyetAdmin', N'V') IS NOT NULL DROP VIEW dbo.vw_TongQuanKiemDuyetAdmin;
IF OBJECT_ID(N'dbo.vw_ThongKeTheoCoSo', N'V') IS NOT NULL DROP VIEW dbo.vw_ThongKeTheoCoSo;
GO

DROP TABLE IF EXISTS
    dbo.CauHinhChinhSachHeThong,
    dbo.PhanQuyenQuanTri,
    dbo.MauLyDoKiemDuyet,
    dbo.NhatKyHoatDongAdmin,
    dbo.YeuCauHoTro,
    dbo.BaoCaoViPham,
    dbo.LichSuTimKiem,
    dbo.CaiDatThongBao,
    dbo.ThongBao,
    dbo.DanhGiaUyTin,
    dbo.LichSuGiaoDich,
    dbo.LichHenGiaoDich,
    dbo.TinNhan,
    dbo.CuocTroChuyen,
    dbo.GoiYKhopNhuCau,
    dbo.NhuCauTimMua,
    dbo.TheoDoiGia,
    dbo.NguoiBanDaLuu,
    dbo.TinYeuThich,
    dbo.ChiTietCombo,
    dbo.TinDangSanPham,
    dbo.HoSoXacMinhSinhVien,
    dbo.MaXacThucOtp,
    dbo.PhienDangNhap,
    dbo.NguoiDung,
    dbo.DanhMucSanPham,
    dbo.DiemHenCoSo,
    dbo.CoSoDaoTao;
GO

-- ============================================================================
-- 1. TẠO 28 BẢNG QUAN HỆ HOÀN TOÀN BẰNG TIẾNG VIỆT (SINH VIÊN & ADMIN)
-- ============================================================================

-- 1. Cơ sở đào tạo
CREATE TABLE dbo.CoSoDaoTao (
    MaCoSo        NVARCHAR(50)  NOT NULL PRIMARY KEY,
    TenCoSo       NVARCHAR(200) NOT NULL,
    TenVietTat    NVARCHAR(100) NOT NULL,
    DiaChi        NVARCHAR(300) NOT NULL,
    ThuTuSapXep   INT           NOT NULL DEFAULT 0
);
GO

-- 2. Điểm hẹn giao dịch trong cơ sở
CREATE TABLE dbo.DiemHenCoSo (
    MaDiemHen     NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaCoSo        NVARCHAR(50)  NOT NULL CONSTRAINT FK_DiemHen_CoSo FOREIGN KEY REFERENCES dbo.CoSoDaoTao(MaCoSo) ON DELETE CASCADE,
    TenDiemHen    NVARCHAR(200) NOT NULL,
    MoTa          NVARCHAR(300) NOT NULL DEFAULT N'',
    ThuTuSapXep   INT           NOT NULL DEFAULT 0
);
CREATE NONCLUSTERED INDEX IX_DiemHenCoSo_MaCoSo ON dbo.DiemHenCoSo(MaCoSo);
GO

-- 3. Danh mục sản phẩm
CREATE TABLE dbo.DanhMucSanPham (
    MaDanhMuc     NVARCHAR(50)  NOT NULL PRIMARY KEY,
    TenDanhMuc    NVARCHAR(150) NOT NULL,
    ThuTuSapXep   INT           NOT NULL DEFAULT 0
);
GO

-- 4. Người dùng / Sinh viên
CREATE TABLE dbo.NguoiDung (
    MaNguoiDung           NVARCHAR(50)   NOT NULL PRIMARY KEY,
    Email                 NVARCHAR(150)  NOT NULL CONSTRAINT UQ_NguoiDung_Email UNIQUE,
    MatKhauMaHoa          NVARCHAR(128)  NOT NULL,
    HoTen                 NVARCHAR(150)  NOT NULL,
    BietDanh              NVARCHAR(100)  NOT NULL,
    MaSinhVien            NVARCHAR(50)   NOT NULL,
    TruongDaiHoc          NVARCHAR(250)  NOT NULL,
    MaCoSo                NVARCHAR(50)   NOT NULL CONSTRAINT FK_NguoiDung_CoSo FOREIGN KEY REFERENCES dbo.CoSoDaoTao(MaCoSo) ON DELETE NO ACTION,
    KhoaVien              NVARCHAR(200)  NOT NULL,
    KhoaHoc               NVARCHAR(100)  NOT NULL,
    TieuSu                NVARCHAR(MAX)  NOT NULL,
    DiaChiUuTien          NVARCHAR(250)  NOT NULL,
    SoDienThoai           NVARCHAR(30)   NOT NULL,
    AnhDaiDien            NVARCHAR(150)  NOT NULL,
    DuongDanAnhDaiDien    NVARCHAR(400)  NULL,
    TrangThaiXacMinh      NVARCHAR(50)   NOT NULL DEFAULT N'Đã xác minh',
    LaQuanTriVien         BIT            NOT NULL DEFAULT 0,
    BatBaoMatHaiLop       BIT            NOT NULL DEFAULT 1,
    EmailGoogleLienKet    NVARCHAR(150)  NULL,
    DiemDanhGiaTrungBinh  FLOAT          NOT NULL DEFAULT 4.8,
    SoLuotDanhGia         INT            NOT NULL DEFAULT 0,
    TyLePhanHoiTichCuc    INT            NOT NULL DEFAULT 98,
    TocDoPhanHoi          NVARCHAR(50)   NOT NULL DEFAULT N'~5 phút',
    LuongCo2TietKiemKg    FLOAT          NOT NULL DEFAULT 14.2,
    SoMonDaTraoDoi        INT            NOT NULL DEFAULT 8,
    ThoiGianThamGia       NVARCHAR(30)   NOT NULL DEFAULT N'09/2025',
    SoLanCanhCao          INT            NOT NULL DEFAULT 0,
    NgayTao               DATETIME2      NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_NguoiDung_MaSinhVien ON dbo.NguoiDung(MaSinhVien);
GO

-- 5. Phiên đăng nhập thiết bị
CREATE TABLE dbo.PhienDangNhap (
    MaPhien           NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiDung       NVARCHAR(50)  NOT NULL CONSTRAINT FK_Phien_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    TenThietBi        NVARCHAR(200) NOT NULL,
    LoaiThietBi       NVARCHAR(50)  NOT NULL,
    ViTriTruyCap      NVARCHAR(200) NOT NULL,
    LaThietBiHienTai  BIT           NOT NULL DEFAULT 0,
    DangHoatDong      BIT           NOT NULL DEFAULT 1,
    HoatDongLanCuoi   DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_PhienDangNhap_MaNguoiDung ON dbo.PhienDangNhap(MaNguoiDung);
GO

-- 6. Mã xác thực OTP
CREATE TABLE dbo.MaXacThucOtp (
    MaOtp         NVARCHAR(50)  NOT NULL PRIMARY KEY,
    Email         NVARCHAR(150) NOT NULL,
    MaSo          NVARCHAR(20)  NOT NULL,
    MucDich       NVARCHAR(100) NOT NULL,
    ThoiGianHetHan DATETIME2    NOT NULL,
    DaSuDung      BIT           NOT NULL DEFAULT 0,
    NgayTao       DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_MaXacThucOtp_Email ON dbo.MaXacThucOtp(Email);
GO

-- 7. Hồ sơ xác minh thẻ sinh viên
CREATE TABLE dbo.HoSoXacMinhSinhVien (
    MaHoSo            NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiDung       NVARCHAR(50)  NOT NULL CONSTRAINT FK_HoSoXacMinh_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    HoTenGuiDuyet     NVARCHAR(150) NOT NULL,
    MaSinhVienGuiDuyet NVARCHAR(50) NOT NULL,
    EmailTruong       NVARCHAR(150) NOT NULL,
    TruongDaiHoc      NVARCHAR(250) NOT NULL,
    KhoaVien          NVARCHAR(200) NOT NULL,
    AnhTheSinhVien    NVARCHAR(150) NOT NULL DEFAULT N'anh_the_sinh_vien',
    DuongDanAnhThe    NVARCHAR(400) NULL,
    TrangThai         NVARCHAR(50)  NOT NULL DEFAULT N'Chờ duyệt',
    LyDoTuChoi        NVARCHAR(500) NULL,
    NoiDungKhieuNai   NVARCHAR(500) NULL,
    ThoiGianGui       DATETIME2     NOT NULL DEFAULT GETDATE(),
    ThoiGianDuyet     DATETIME2     NULL
);
CREATE NONCLUSTERED INDEX IX_HoSoXacMinh_MaNguoiDung ON dbo.HoSoXacMinhSinhVien(MaNguoiDung);
CREATE NONCLUSTERED INDEX IX_HoSoXacMinh_TrangThai ON dbo.HoSoXacMinhSinhVien(TrangThai);
GO

-- 8. Tin đăng sản phẩm & Combo
CREATE TABLE dbo.TinDangSanPham (
    MaTinDang          NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiBan         NVARCHAR(50)  NOT NULL CONSTRAINT FK_TinDang_NguoiBan FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    MaDanhMuc          NVARCHAR(50)  NOT NULL CONSTRAINT FK_TinDang_DanhMuc FOREIGN KEY REFERENCES dbo.DanhMucSanPham(MaDanhMuc) ON DELETE NO ACTION,
    MaCoSo             NVARCHAR(50)  NOT NULL CONSTRAINT FK_TinDang_CoSo FOREIGN KEY REFERENCES dbo.CoSoDaoTao(MaCoSo) ON DELETE NO ACTION,
    TenDiemHen         NVARCHAR(200) NOT NULL,
    LoaiTinDang        NVARCHAR(50)  NOT NULL DEFAULT N'Đơn lẻ',
    TieuDe             NVARCHAR(300) NOT NULL,
    TieuDeKhongDau     NVARCHAR(300) NOT NULL,
    MoTa               NVARCHAR(MAX) NOT NULL,
    TinhTrang          NVARCHAR(50)  NOT NULL,
    GiaBan             BIGINT        NOT NULL,
    GiaGoc             BIGINT        NULL,
    PhanTramGiam       INT           NULL,
    LaDoTangMienPhi    BIT           NOT NULL DEFAULT 0,
    TrangThai          NVARCHAR(50)  NOT NULL DEFAULT N'Đang bán',
    GhiChuChinhSua     NVARCHAR(500) NULL,
    BiAiCanhBao        BIT           NOT NULL DEFAULT 0,
    LyDoAiCanhBao      NVARCHAR(500) NULL,
    LuotXem            INT           NOT NULL DEFAULT 0,
    LuotLuu            INT           NOT NULL DEFAULT 0,
    CacDiemHen         NVARCHAR(500) NOT NULL DEFAULT N'',
    KhungGioRanh       NVARCHAR(500) NOT NULL DEFAULT N'',
    AnhChinh           NVARCHAR(150) NOT NULL DEFAULT N'anh_giao_trinh_giai_tich',
    DuongDanAnhChinh   NVARCHAR(400) NULL,
    DanhSachAnh        NVARCHAR(MAX) NOT NULL DEFAULT N'',
    ThongSoChiTiet     NVARCHAR(MAX) NOT NULL DEFAULT N'',
    NgayDang           DATETIME2     NOT NULL DEFAULT GETDATE(),
    NhanThoiGian       NVARCHAR(60)  NOT NULL DEFAULT N'Vừa xong'
);
CREATE NONCLUSTERED INDEX IX_TinDang_MaNguoiBan ON dbo.TinDangSanPham(MaNguoiBan);
CREATE NONCLUSTERED INDEX IX_TinDang_MaDanhMuc ON dbo.TinDangSanPham(MaDanhMuc);
CREATE NONCLUSTERED INDEX IX_TinDang_TrangThai ON dbo.TinDangSanPham(TrangThai);
GO

-- 9. Chi tiết từng món trong Combo
CREATE TABLE dbo.ChiTietCombo (
    MaChiTiet     BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    MaTinCombo    NVARCHAR(50)  NOT NULL CONSTRAINT FK_ChiTietCombo_TinDang FOREIGN KEY REFERENCES dbo.TinDangSanPham(MaTinDang) ON DELETE CASCADE,
    TenMonDo      NVARCHAR(250) NOT NULL,
    TinhTrangMon  NVARCHAR(50)  NOT NULL,
    TenAnh        NVARCHAR(150) NOT NULL,
    DuongDanAnh   NVARCHAR(400) NULL,
    GiaUocTinh    BIGINT        NOT NULL DEFAULT 0,
    ThuTuSapXep   INT           NOT NULL DEFAULT 0
);
CREATE NONCLUSTERED INDEX IX_ChiTietCombo_MaTinCombo ON dbo.ChiTietCombo(MaTinCombo);
GO

-- 10. Tin yêu thích
CREATE TABLE dbo.TinYeuThich (
    MaNguoiDung NVARCHAR(50) NOT NULL CONSTRAINT FK_TinYeuThich_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    MaTinDang   NVARCHAR(50) NOT NULL CONSTRAINT FK_TinYeuThich_TinDang FOREIGN KEY REFERENCES dbo.TinDangSanPham(MaTinDang) ON DELETE CASCADE,
    NgayLuu     DATETIME2    NOT NULL DEFAULT GETDATE(),
    CONSTRAINT PK_TinYeuThich PRIMARY KEY (MaNguoiDung, MaTinDang)
);
GO

-- 11. Người bán đã lưu / theo dõi
CREATE TABLE dbo.NguoiBanDaLuu (
    MaNguoiDung NVARCHAR(50) NOT NULL CONSTRAINT FK_NguoiBanDaLuu_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    MaNguoiBan  NVARCHAR(50) NOT NULL CONSTRAINT FK_NguoiBanDaLuu_NguoiBan FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    NgayLuu     DATETIME2    NOT NULL DEFAULT GETDATE(),
    CONSTRAINT PK_NguoiBanDaLuu PRIMARY KEY (MaNguoiDung, MaNguoiBan)
);
GO

-- 12. Theo dõi giảm giá sản phẩm
CREATE TABLE dbo.TheoDoiGia (
    MaTheoDoi         NVARCHAR(50) NOT NULL PRIMARY KEY,
    MaNguoiDung       NVARCHAR(50) NOT NULL CONSTRAINT FK_TheoDoiGia_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    MaTinDang         NVARCHAR(50) NOT NULL CONSTRAINT FK_TheoDoiGia_TinDang FOREIGN KEY REFERENCES dbo.TinDangSanPham(MaTinDang) ON DELETE CASCADE,
    BaoKhiGiamGia     BIT          NOT NULL DEFAULT 1,
    BaoKhiDuoiMucGia  BIT          NOT NULL DEFAULT 1,
    GiaMucTieu        BIGINT       NOT NULL,
    BaoMonTuongTuRe   BIT          NOT NULL DEFAULT 1,
    SoNgayTheoDoi     INT          NOT NULL DEFAULT 14,
    TrangThai         NVARCHAR(50) NOT NULL DEFAULT N'Đang theo dõi',
    NgayTao           DATETIME2    NOT NULL DEFAULT GETDATE(),
    NgayHetHan        DATETIME2    NOT NULL
);
CREATE NONCLUSTERED INDEX IX_TheoDoiGia_MaNguoiDung ON dbo.TheoDoiGia(MaNguoiDung);
GO

-- 13. Nhu cầu tìm mua của sinh viên
CREATE TABLE dbo.NhuCauTimMua (
    MaNhuCau          NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiMua        NVARCHAR(50)  NOT NULL CONSTRAINT FK_NhuCau_NguoiMua FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    TenMonCanTim      NVARCHAR(250) NOT NULL,
    MaDanhMuc         NVARCHAR(50)  NOT NULL CONSTRAINT FK_NhuCau_DanhMuc FOREIGN KEY REFERENCES dbo.DanhMucSanPham(MaDanhMuc) ON DELETE NO ACTION,
    TenDanhMuc        NVARCHAR(150) NOT NULL,
    TinhTrangToiThieu NVARCHAR(50)  NOT NULL,
    GiaToiDa          BIGINT        NOT NULL,
    ChapNhanCombo     BIT           NOT NULL DEFAULT 1,
    KhuVucTruong      NVARCHAR(300) NOT NULL,
    ThoiHanNgay       INT           NOT NULL DEFAULT 14,
    CheDoHienThi      NVARCHAR(50)  NOT NULL DEFAULT N'Công khai',
    GhiChu            NVARCHAR(MAX) NOT NULL DEFAULT N'',
    TrangThai         NVARCHAR(50)  NOT NULL DEFAULT N'Đang tìm',
    TamDungThongBao   BIT           NOT NULL DEFAULT 0,
    BiAiCanhBao       BIT           NOT NULL DEFAULT 0,
    LyDoAiCanhBao     NVARCHAR(500) NULL,
    NgayTao           DATETIME2     NOT NULL DEFAULT GETDATE(),
    NgayHetHan        DATETIME2     NOT NULL
);
CREATE NONCLUSTERED INDEX IX_NhuCauTimMua_MaNguoiMua ON dbo.NhuCauTimMua(MaNguoiMua);
CREATE NONCLUSTERED INDEX IX_NhuCauTimMua_TrangThai ON dbo.NhuCauTimMua(TrangThai);
GO

-- 14. Gợi ý khớp nhu cầu tìm mua với tin đăng
CREATE TABLE dbo.GoiYKhopNhuCau (
    MaNhuCau   NVARCHAR(50) NOT NULL CONSTRAINT FK_GoiY_NhuCau FOREIGN KEY REFERENCES dbo.NhuCauTimMua(MaNhuCau) ON DELETE NO ACTION,
    MaTinDang  NVARCHAR(50) NOT NULL CONSTRAINT FK_GoiY_TinDang FOREIGN KEY REFERENCES dbo.TinDangSanPham(MaTinDang) ON DELETE CASCADE,
    DaBoQua    BIT          NOT NULL DEFAULT 0,
    NgayKhop   DATETIME2    NOT NULL DEFAULT GETDATE(),
    CONSTRAINT PK_GoiYKhopNhuCau PRIMARY KEY (MaNhuCau, MaTinDang)
);
GO

-- 15. Cuộc trò chuyện (Chat)
CREATE TABLE dbo.CuocTroChuyen (
    MaHoiThoai       NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaTinDang        NVARCHAR(50)  NULL,
    TieuDeTinDang    NVARCHAR(250) NOT NULL,
    GiaTinDang       BIGINT        NOT NULL DEFAULT 0,
    AnhTinDang       NVARCHAR(150) NOT NULL DEFAULT N'anh_giao_trinh_giai_tich',
    MaNguoiMua       NVARCHAR(50)  NOT NULL CONSTRAINT FK_HoiThoai_NguoiMua FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    MaNguoiBan       NVARCHAR(50)  NOT NULL CONSTRAINT FK_HoiThoai_NguoiBan FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    TinNhanCuoi      NVARCHAR(MAX) NOT NULL,
    ThoiGianCuoi     DATETIME2     NOT NULL DEFAULT GETDATE(),
    NhanThoiGian     NVARCHAR(50)  NOT NULL DEFAULT N'Vừa xong',
    SoTinChuaDoc     INT           NOT NULL DEFAULT 0,
    DaGhim           BIT           NOT NULL DEFAULT 0,
    DaTatThongBao    BIT           NOT NULL DEFAULT 0
);
CREATE NONCLUSTERED INDEX IX_CuocTroChuyen_MaNguoiMua ON dbo.CuocTroChuyen(MaNguoiMua);
CREATE NONCLUSTERED INDEX IX_CuocTroChuyen_MaNguoiBan ON dbo.CuocTroChuyen(MaNguoiBan);
GO

-- 16. Tin nhắn chi tiết
CREATE TABLE dbo.TinNhan (
    MaTinNhan     NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaHoiThoai    NVARCHAR(50)  NOT NULL CONSTRAINT FK_TinNhan_HoiThoai FOREIGN KEY REFERENCES dbo.CuocTroChuyen(MaHoiThoai) ON DELETE CASCADE,
    MaNguoiGui    NVARCHAR(50)  NOT NULL,
    LoaiTinNhan   NVARCHAR(50)  NOT NULL DEFAULT N'Văn bản',
    NoiDung       NVARCHAR(MAX) NOT NULL,
    MaLichHen     NVARCHAR(50)  NULL,
    DaDoc         BIT           NOT NULL DEFAULT 0,
    ThoiGianGui   DATETIME2     NOT NULL DEFAULT GETDATE(),
    NhanThoiGian  NVARCHAR(50)  NOT NULL DEFAULT N'Vừa xong'
);
CREATE NONCLUSTERED INDEX IX_TinNhan_MaHoiThoai ON dbo.TinNhan(MaHoiThoai);
GO

-- 17. Lịch hẹn giao dịch trực tiếp
CREATE TABLE dbo.LichHenGiaoDich (
    MaLichHen         NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaHoiThoai        NVARCHAR(50)  NOT NULL CONSTRAINT FK_LichHen_HoiThoai FOREIGN KEY REFERENCES dbo.CuocTroChuyen(MaHoiThoai) ON DELETE CASCADE,
    MaTinDang         NVARCHAR(50)  NULL,
    TieuDeTinDang     NVARCHAR(250) NOT NULL,
    MaNguoiDeXuat     NVARCHAR(50)  NOT NULL,
    MaNguoiNhan       NVARCHAR(50)  NOT NULL,
    NgayHen           NVARCHAR(100) NOT NULL,
    GioHen            NVARCHAR(50)  NOT NULL,
    DiaDiemHen        NVARCHAR(250) NOT NULL,
    GhiChu            NVARCHAR(500) NOT NULL DEFAULT N'',
    TrangThai         NVARCHAR(50)  NOT NULL DEFAULT N'Chờ xác nhận',
    NgayTao           DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_LichHenGiaoDich_MaHoiThoai ON dbo.LichHenGiaoDich(MaHoiThoai);
GO

-- 18. Lịch sử giao dịch hoàn tất
CREATE TABLE dbo.LichSuGiaoDich (
    MaGiaoDich     NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaTinDang      NVARCHAR(50)  NOT NULL CONSTRAINT FK_GiaoDich_TinDang FOREIGN KEY REFERENCES dbo.TinDangSanPham(MaTinDang) ON DELETE CASCADE,
    TieuDeTinDang  NVARCHAR(250) NOT NULL,
    GiaHienThi     NVARCHAR(80)  NOT NULL,
    SoTien         BIGINT        NOT NULL,
    MaNguoiBan     NVARCHAR(50)  NOT NULL,
    MaNguoiMua     NVARCHAR(50)  NULL,
    TenDoiTac      NVARCHAR(150) NOT NULL,
    DiaDiem        NVARCHAR(250) NOT NULL,
    BanNgoaiApp    BIT           NOT NULL DEFAULT 0,
    NgayHoanTat    DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_LichSuGiaoDich_MaTinDang ON dbo.LichSuGiaoDich(MaTinDang);
GO

-- 19. Đánh giá uy tín sinh viên
CREATE TABLE dbo.DanhGiaUyTin (
    MaDanhGia        NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaGiaoDich       NVARCHAR(50)  NULL,
    MaTinDang        NVARCHAR(50)  NULL,
    TieuDeTinDang    NVARCHAR(250) NOT NULL,
    GiaTinDang       NVARCHAR(80)  NOT NULL,
    AnhTinDang       NVARCHAR(150) NOT NULL DEFAULT N'anh_giao_trinh_giai_tich',
    MaNguoiDanhGia   NVARCHAR(50)  NOT NULL CONSTRAINT FK_DanhGia_NguoiDanhGia FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    MaNguoiDuocChon  NVARCHAR(50)  NOT NULL CONSTRAINT FK_DanhGia_NguoiNhan FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    SoSao            INT           NOT NULL,
    CacTheNhanXet    NVARCHAR(300) NOT NULL,
    BinhLuan         NVARCHAR(MAX) NOT NULL,
    NoiDungPhanHoi   NVARCHAR(MAX) NULL,
    ThoiGianPhanHoi  DATETIME2     NULL,
    NgayTao          DATETIME2     NOT NULL DEFAULT GETDATE(),
    NhanThoiGian     NVARCHAR(50)  NOT NULL DEFAULT N'Vừa xong'
);
CREATE NONCLUSTERED INDEX IX_DanhGiaUyTin_MaNguoiDuocChon ON dbo.DanhGiaUyTin(MaNguoiDuocChon);
GO

-- 20. Thông báo hệ thống
CREATE TABLE dbo.ThongBao (
    MaThongBao        NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiDung       NVARCHAR(50)  NOT NULL CONSTRAINT FK_ThongBao_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    NhomThongBao      NVARCHAR(50)  NOT NULL,
    LoaiThongBao      NVARCHAR(50)  NOT NULL,
    NhanPhanLoai      NVARCHAR(100) NOT NULL,
    TieuDe            NVARCHAR(250) NOT NULL,
    NoiDung           NVARCHAR(MAX) NOT NULL,
    LoaiThamChieu     NVARCHAR(50)  NOT NULL,
    MaThamChieu       NVARCHAR(50)  NOT NULL,
    ThongTinPhu1      NVARCHAR(250) NOT NULL DEFAULT N'',
    ThongTinPhu2      NVARCHAR(250) NOT NULL DEFAULT N'',
    NutHanhDong1      NVARCHAR(100) NOT NULL DEFAULT N'',
    NutHanhDong2      NVARCHAR(100) NOT NULL DEFAULT N'',
    DaDoc             BIT           NOT NULL DEFAULT 0,
    MocThoiGian       NVARCHAR(50)  NOT NULL DEFAULT N'Hôm nay',
    NhanThoiGian      NVARCHAR(50)  NOT NULL DEFAULT N'Vừa xong',
    NgayTao           DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_ThongBao_MaNguoiDung ON dbo.ThongBao(MaNguoiDung);
GO

-- 21. Cài đặt thông báo
CREATE TABLE dbo.CaiDatThongBao (
    MaNguoiDung          NVARCHAR(50) NOT NULL PRIMARY KEY CONSTRAINT FK_CaiDatTB_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    BaoKhiKhopNhuCau     BIT          NOT NULL DEFAULT 1,
    BaoKhiGiamGia        BIT          NOT NULL DEFAULT 1,
    BaoKhiDuyetTin       BIT          NOT NULL DEFAULT 1,
    BatKhungGioYenLang   BIT          NOT NULL DEFAULT 1,
    GioBatDauYenLang     NVARCHAR(20) NOT NULL DEFAULT N'22:00',
    GioKetThucYenLang    NVARCHAR(20) NOT NULL DEFAULT N'07:00'
);
GO

-- 22. Lịch sử tìm kiếm
CREATE TABLE dbo.LichSuTimKiem (
    MaTimKiem      BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    MaNguoiDung    NVARCHAR(50)  NOT NULL CONSTRAINT FK_TimKiem_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    TuKhoa         NVARCHAR(300) NOT NULL,
    TuKhoaKhongDau NVARCHAR(300) NOT NULL,
    ThoiGianTim    DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_LichSuTimKiem_MaNguoiDung ON dbo.LichSuTimKiem(MaNguoiDung);
GO

-- 23. Báo cáo vi phạm
CREATE TABLE dbo.BaoCaoViPham (
    MaBaoCao       NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiBaoCao  NVARCHAR(50)  NOT NULL CONSTRAINT FK_BaoCao_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE NO ACTION,
    LoaiDoiTuong   NVARCHAR(50)  NOT NULL,
    MaDoiTuong     NVARCHAR(50)  NOT NULL,
    TieuDeDoiTuong NVARCHAR(250) NOT NULL,
    GiaHienThi     NVARCHAR(80)  NOT NULL DEFAULT N'',
    ThongTinNguoiBan NVARCHAR(200) NOT NULL DEFAULT N'',
    LyDoViPham     NVARCHAR(500) NOT NULL,
    SoLuotBaoCao   INT           NOT NULL DEFAULT 1,
    TrangThai      NVARCHAR(50)  NOT NULL DEFAULT N'Đang chờ xử lý',
    NgayTao        DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_BaoCaoViPham_TrangThai ON dbo.BaoCaoViPham(TrangThai);
GO

-- 24. Yêu cầu hỗ trợ / Khiếu nại
CREATE TABLE dbo.YeuCauHoTro (
    MaYeuCau    NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiDung NVARCHAR(50)  NOT NULL CONSTRAINT FK_HoTro_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE CASCADE,
    LoaiHoTro   NVARCHAR(80)  NOT NULL,
    MaThamChieu NVARCHAR(50)  NULL,
    NoiDung     NVARCHAR(MAX) NOT NULL,
    TrangThai   NVARCHAR(50)  NOT NULL DEFAULT N'Đang mở',
    NgayTao     DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_YeuCauHoTro_MaNguoiDung ON dbo.YeuCauHoTro(MaNguoiDung);
GO

-- 25. Nhật ký hoạt động Quản trị viên (Admin Audit Log)
CREATE TABLE dbo.NhatKyHoatDongAdmin (
    MaNhatKy          NVARCHAR(60)  NOT NULL PRIMARY KEY,
    TenNguoiThucHien  NVARCHAR(150) NOT NULL,
    VaiTroThucHien    NVARCHAR(60)  NOT NULL,
    LoaiHanhDong      NVARCHAR(80)  NOT NULL,
    LoaiDoiTuong      NVARCHAR(60)  NOT NULL,
    MaDoiTuong        NVARCHAR(60)  NOT NULL,
    TieuDeDoiTuong    NVARCHAR(250) NOT NULL,
    GhiChuChiTiet     NVARCHAR(500) NOT NULL,
    NgayThucHien      DATETIME2     NOT NULL DEFAULT GETDATE()
);
CREATE NONCLUSTERED INDEX IX_NhatKyAdmin_LoaiHanhDong ON dbo.NhatKyHoatDongAdmin(LoaiHanhDong);
CREATE NONCLUSTERED INDEX IX_NhatKyAdmin_NgayThucHien ON dbo.NhatKyHoatDongAdmin(NgayThucHien DESC);
GO

-- 26. Mẫu lý do kiểm duyệt & từ chối chuẩn hóa cho Admin
CREATE TABLE dbo.MauLyDoKiemDuyet (
    MaMau             NVARCHAR(50)  NOT NULL PRIMARY KEY,
    PhanLoai          NVARCHAR(60)  NOT NULL, -- Yêu cầu sửa tin | Gỡ tin vi phạm | Từ chối thẻ SV
    TieuDeMau         NVARCHAR(200) NOT NULL,
    NoiDungChiTiet    NVARCHAR(500) NOT NULL,
    MucDo             NVARCHAR(30)  NOT NULL DEFAULT N'Trung bình', -- Thấp | Trung bình | Cao
    SoLuotSuDung      INT           NOT NULL DEFAULT 0
);
CREATE NONCLUSTERED INDEX IX_MauLyDo_PhanLoai ON dbo.MauLyDoKiemDuyet(PhanLoai);
GO

-- 27. Phân quyền Quản trị viên & Cộng tác viên Campus
CREATE TABLE dbo.PhanQuyenQuanTri (
    MaQuanTriVien     NVARCHAR(50)  NOT NULL PRIMARY KEY,
    MaNguoiDung       NVARCHAR(50)  NULL CONSTRAINT FK_PhanQuyen_NguoiDung FOREIGN KEY REFERENCES dbo.NguoiDung(MaNguoiDung) ON DELETE SET NULL,
    HoTen             NVARCHAR(150) NOT NULL,
    EmailTruong       NVARCHAR(150) NOT NULL,
    MaSinhVien        NVARCHAR(50)  NOT NULL,
    TenCoSo           NVARCHAR(200) NOT NULL,
    ChucDanh          NVARCHAR(80)  NOT NULL,
    QuyenDuyetTin     BIT           NOT NULL DEFAULT 1,
    QuyenDuyetTheSv   BIT           NOT NULL DEFAULT 1,
    QuyenGoViPham     BIT           NOT NULL DEFAULT 0,
    QuyenCauHinhAi    BIT           NOT NULL DEFAULT 0,
    DangHoatDong      BIT           NOT NULL DEFAULT 1,
    NgayCapNhat       DATETIME2     NOT NULL DEFAULT GETDATE()
);
GO

-- 28. Cấu hình chính sách kiểm duyệt AI & Hệ thống Admin
CREATE TABLE dbo.CauHinhChinhSachHeThong (
    MaCauHinh         NVARCHAR(60)  NOT NULL PRIMARY KEY,
    TenChinhSach      NVARCHAR(200) NOT NULL,
    GiaTriBat         BIT           NOT NULL DEFAULT 1,
    MoTaChiTiet       NVARCHAR(400) NOT NULL,
    CapNhatBoi        NVARCHAR(150) NOT NULL,
    NgayCapNhat       DATETIME2     NOT NULL DEFAULT GETDATE()
);
GO

-- ============================================================================
-- 2. TẠO CÁC VIEW TIẾNG VIỆT HỖ TRỢ TRUY VẤN NHANH TRÊN SSMS
-- ============================================================================
CREATE VIEW dbo.vw_TinDangDangBan AS
SELECT td.MaTinDang,
       td.TieuDe,
       dm.TenDanhMuc,
       cs.TenVietTat AS CoSo,
       td.TenDiemHen,
       td.LoaiTinDang,
       td.GiaBan,
       td.TinhTrang,
       td.TrangThai,
       nd.HoTen AS NguoiBan,
       nd.MaSinhVien
FROM dbo.TinDangSanPham td
INNER JOIN dbo.NguoiDung nd ON td.MaNguoiBan = nd.MaNguoiDung
INNER JOIN dbo.DanhMucSanPham dm ON td.MaDanhMuc = dm.MaDanhMuc
INNER JOIN dbo.CoSoDaoTao cs ON td.MaCoSo = cs.MaCoSo;
GO

CREATE VIEW dbo.vw_ChiTietKhopNhuCau AS
SELECT nc.MaNhuCau,
       nc.TenMonCanTim,
       nc.GiaToiDa,
       nd.HoTen AS NguoiTimMua,
       td.MaTinDang AS MaTinKhop,
       td.TieuDe AS TieuDeTinKhop,
       td.GiaBan AS GiaTinKhop,
       td.TenDiemHen
FROM dbo.GoiYKhopNhuCau gy
INNER JOIN dbo.NhuCauTimMua nc ON gy.MaNhuCau = nc.MaNhuCau
INNER JOIN dbo.NguoiDung nd ON nc.MaNguoiMua = nd.MaNguoiDung
INNER JOIN dbo.TinDangSanPham td ON gy.MaTinDang = td.MaTinDang;
GO

CREATE VIEW dbo.vw_TongQuanKiemDuyetAdmin AS
SELECT
    (SELECT COUNT(*) FROM dbo.NguoiDung WHERE LaQuanTriVien = 0) AS TongSinhVien,
    (SELECT COUNT(*) FROM dbo.HoSoXacMinhSinhVien WHERE TrangThai = N'Chờ duyệt') AS HoSoTheChoDuyet,
    (SELECT COUNT(*) FROM dbo.TinDangSanPham WHERE TrangThai = N'Đang bán') AS TinDangHienThi,
    (SELECT COUNT(*) FROM dbo.TinDangSanPham WHERE TrangThai = N'Chờ duyệt') AS TinVaComboChoDuyet,
    (SELECT COUNT(*) FROM dbo.TinDangSanPham WHERE BiAiCanhBao = 1) AS TinBiAiCanhBao,
    (SELECT COUNT(*) FROM dbo.NhuCauTimMua WHERE TrangThai IN (N'Đang chờ duyệt', N'Bị gắn cờ')) AS NhuCauCanXuLy,
    (SELECT COUNT(*) FROM dbo.BaoCaoViPham WHERE TrangThai = N'Đang chờ xử lý') AS BaoCaoDangMo,
    (SELECT COUNT(*) FROM dbo.YeuCauHoTro WHERE TrangThai = N'Đang mở') AS KhieuNaiDangMo,
    (SELECT COUNT(*) FROM dbo.NhatKyHoatDongAdmin) AS TongNhatKyAdmin,
    (SELECT COUNT(*) FROM dbo.PhanQuyenQuanTri WHERE DangHoatDong = 1) AS QuanTriVienDangHoatDong;
GO

CREATE VIEW dbo.vw_ThongKeTheoCoSo AS
SELECT cs.MaCoSo,
       cs.TenCoSo,
       cs.TenVietTat,
       (SELECT COUNT(*) FROM dbo.NguoiDung nd WHERE nd.MaCoSo = cs.MaCoSo AND nd.LaQuanTriVien = 0) AS TongSinhVien,
       (SELECT COUNT(*) FROM dbo.NguoiDung nd WHERE nd.MaCoSo = cs.MaCoSo AND nd.LaQuanTriVien = 0 AND nd.TrangThaiXacMinh = N'Đã xác minh') AS SinhVienDaXacMinh,
       (SELECT COUNT(*) FROM dbo.TinDangSanPham td WHERE td.MaCoSo = cs.MaCoSo AND td.TrangThai = N'Đang bán') AS TinDangBan,
       (SELECT COUNT(*) FROM dbo.TinDangSanPham td WHERE td.MaCoSo = cs.MaCoSo AND td.TrangThai = N'Chờ duyệt') AS TinChoDuyet
FROM dbo.CoSoDaoTao cs
WHERE cs.MaCoSo <> N'coso_tatca';
GO

-- ============================================================================
-- 3. NẠP DỮ LIỆU MẪU 100% TIẾNG VIỆT
-- ============================================================================
DECLARE @hienTai DATETIME2 = GETDATE();
DECLARE @matKhauMaHoa NVARCHAR(128) = N'1e7a5accdf668c8813bb210b1d64e82338a8f91a47f88b333143fa065dc2a92b';
DECLARE @matKhauAdminMaHoa NVARCHAR(128) = N'e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7'; -- SHA-256 của Admin@123 (tài khoản đăng nhập: admin / admin@ute.udn.vn)

INSERT INTO dbo.CoSoDaoTao (MaCoSo, TenCoSo, TenVietTat, DiaChi, ThuTuSapXep) VALUES
(N'coso_tatca', N'Tất cả cơ sở (Đà Nẵng)',          N'Tất cả',         N'TP. Đà Nẵng',                        0),
(N'coso_bk',    N'ĐH Bách khoa – ĐH Đà Nẵng',        N'ĐH Bách khoa',   N'54 Nguyễn Lương Bằng, Liên Chiểu',   1),
(N'coso_ktx',   N'KTX Khu A & Khu B – ĐHQG',         N'Ký túc xá',      N'Hòa Khánh Bắc, Liên Chiểu',          2),
(N'coso_spkt',  N'ĐH Sư phạm Kỹ thuật (UTE)',        N'ĐH SP Kỹ thuật', N'48 Cao Thắng, Hải Châu',             3),
(N'coso_vku',   N'ĐH CNTT & TT Việt – Hàn (VKU)',    N'ĐH Việt – Hàn',  N'470 Trần Đại Nghĩa, Ngũ Hành Sơn',   4),
(N'coso_kt',    N'ĐH Kinh tế – ĐH Đà Nẵng (DUE)',    N'ĐH Kinh tế',    N'71 Ngũ Hành Sơn, Đà Nẵng',           5);

INSERT INTO dbo.DiemHenCoSo (MaDiemHen, MaCoSo, TenDiemHen, MoTa, ThuTuSapXep) VALUES
(N'diemhen_tatca', N'coso_tatca', N'Tất cả điểm hẹn',    N'Toàn bộ điểm giao dịch an toàn',     0),
(N'diemhen_bk1',   N'coso_bk',    N'Cổng chính',         N'Cổng chính 54 Nguyễn Lương Bằng',    1),
(N'diemhen_bk2',   N'coso_bk',    N'Thư viện',           N'Sảnh Thư viện ĐH Bách khoa',         2),
(N'diemhen_bk3',   N'coso_bk',    N'Sảnh nhà A1',        N'Sảnh khu hiệu bộ nhà A1',            3),
(N'diemhen_bk4',   N'coso_bk',    N'Khu F',              N'Giảng đường Khu F',                  4),
(N'diemhen_bk5',   N'coso_bk',    N'Căng tin Khu B',     N'Căng tin sinh viên Khu B',           5),
(N'diemhen_ktx1',  N'coso_ktx',   N'Cổng KTX',           N'Cổng bảo vệ KTX Khu A',              1),
(N'diemhen_ktx2',  N'coso_ktx',   N'Sảnh KTX Khu A',     N'Khu vực bàn bảo vệ sảnh A',          2),
(N'diemhen_ktx3',  N'coso_ktx',   N'Sảnh KTX Khu B',     N'Khu vực sảnh sinh hoạt Khu B',       3),
(N'diemhen_ktx4',  N'coso_ktx',   N'Căng tin KTX',       N'Căng tin chung KTX',                 4),
(N'diemhen_spkt1', N'coso_spkt',  N'Cổng chính UTE',     N'48 Cao Thắng',                       1),
(N'diemhen_spkt2', N'coso_spkt',  N'Sảnh Khu A UTE',     N'Sảnh tầng 1 khu A',                  2),
(N'diemhen_spkt3', N'coso_spkt',  N'Thư viện UTE',       N'Phòng đọc thư viện',                 3),
(N'diemhen_vku1',  N'coso_vku',   N'Sảnh Khu K VKU',     N'Sảnh trung tâm VKU',                 1),
(N'diemhen_vku2',  N'coso_vku',   N'KTX VKU',            N'Sảnh KTX sinh viên VKU',             2),
(N'diemhen_kt1',   N'coso_kt',    N'Cổng Ngũ Hành Sơn',  N'Cổng chính ĐH Kinh tế',              1),
(N'diemhen_kt2',   N'coso_kt',    N'Thư viện Kinh tế',   N'Sảnh thư viện Kinh tế',              2);

INSERT INTO dbo.DanhMucSanPham (MaDanhMuc, TenDanhMuc, ThuTuSapXep) VALUES
(N'dm_tatca',     N'Tất cả',              0),
(N'dm_sach',      N'Sách & Giáo trình',   1),
(N'dm_dungcu',    N'Dụng cụ học tập',     2),
(N'dm_dientu',    N'Đồ điện tử',          3),
(N'dm_phongtro',  N'Đồ phòng trọ / KTX',  4),
(N'dm_dongphuc',  N'Quần áo / Đồng phục', 5),
(N'dm_xedap',     N'Xe đạp / Phụ kiện',   6);

INSERT INTO dbo.NguoiDung (MaNguoiDung, Email, MatKhauMaHoa, HoTen, BietDanh, MaSinhVien, TruongDaiHoc, MaCoSo, KhoaVien, KhoaHoc, TieuSu, DiaChiUuTien, SoDienThoai, AnhDaiDien, TrangThaiXacMinh, LaQuanTriVien, BatBaoMatHaiLop, EmailGoogleLienKet, DiemDanhGiaTrungBinh, SoLuotDanhGia, TyLePhanHoiTichCuc, TocDoPhanHoi, LuongCo2TietKiemKg, SoMonDaTraoDoi, ThoiGianThamGia, NgayTao) VALUES
(N'nd_minh_anh',   N'minhanh@truong.udn.vn',         @matKhauMaHoa, N'Lê Minh Anh',       N'Minh Anh',    N'2113456',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_bk',   N'Khoa Công nghệ Thông tin', N'K66 (2022 - 2026)', N'Sinh viên năm 3 thích đọc sách và trao đổi giáo trình CNTT tại KTX Khu A. Luôn trả lời tin nhắn nhanh!', N'KTX Bách Khoa',      N'0905123456', N'anh_dai_dien_minh_anh',   N'Đã xác minh', 0, 1, N'minhanh.le@gmail.com', 4.9, 2,  98, N'~5 phút',  14.2, 8,  N'09/2025', DATEADD(DAY, -180, @hienTai)),
(N'nd_hoang_nam',  N'hoangnam@dut.udn.vn',           @matKhauMaHoa, N'Trần Hoàng Nam',    N'Hoàng Nam',   N'2112088',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_bk',   N'Khoa Công nghệ Thông tin', N'K66 (2022 - 2026)', N'Sinh viên năm 3 thích đọc sách và trao đổi đồ dùng học tập gọn nhẹ tại KTX Khu A.',                       N'Sảnh KTX Khu A',     N'0912345678', N'anh_dai_dien_hoang_nam',  N'Đã xác minh', 0, 1, NULL,                    4.8, 2,  98, N'~5 phút',  22.5, 34, N'09/2025', DATEADD(DAY, -200, @hienTai)),
(N'nd_van_hung',   N'vanhung@dut.udn.vn',            @matKhauMaHoa, N'Nguyễn Văn Hùng',   N'Văn Hùng',    N'2214011',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_ktx',  N'Khoa Điện - Điện tử',      N'K67 (2023 - 2027)', N'Cần pass đồ dùng phòng trọ KTX Khu A giá sinh viên.',                                                   N'KTX Khu A',          N'0905999111', N'anh_dai_dien_van_hung',   N'Đã xác minh', 0, 1, NULL,                    4.7, 5,  96, N'~10 phút', 8.4,  5,  N'10/2025', DATEADD(DAY, -150, @hienTai)),
(N'nd_thao_vy',    N'thaovy@due.udn.vn',             @matKhauMaHoa, N'Phạm Thảo Vy',      N'Thảo Vy',     N'2215022',       N'ĐH Kinh tế – ĐH Đà Nẵng (DUE)',     N'coso_kt',   N'Khoa Kinh tế & Quản trị',  N'K67 (2023 - 2027)', N'Trao đổi sách giáo trình và đồ trang trí bàn học.',                                                     N'Thư viện trung tâm', N'0935888222', N'anh_dai_dien_thao_vy',    N'Đã xác minh', 0, 1, NULL,                    4.9, 9,  99, N'~5 phút',  11.0, 7,  N'11/2025', DATEADD(DAY, -120, @hienTai)),
(N'nd_minh_thao',  N'minhthao@ute.udn.vn',           @matKhauMaHoa, N'Lê Minh Thảo',      N'Minh Thảo',   N'2214019',       N'ĐH Sư phạm Kỹ thuật (UTE)',         N'coso_spkt', N'Khoa Kinh tế Xây dựng',    N'K67 (2023 - 2027)', N'Sinh viên năm 2 cần tìm giáo trình đại cương.',                                                         N'Cổng chính UTE',     N'0977111222', N'anh_dai_dien_minh_thao',  N'Chờ duyệt',   0, 1, NULL,                    5.0, 2,  98, N'~5 phút',  5.0,  2,  N'01/2026', DATEADD(DAY, -90, @hienTai)),
(N'nd_hai_dang',   N'haidang@dut.udn.vn',            @matKhauMaHoa, N'Vũ Hải Đăng',       N'Hải Đăng',    N'2211904',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_bk',   N'Khoa Cơ khí',              N'K67 (2023 - 2027)', N'Trao đổi đồ vẽ kỹ thuật và dụng cụ cơ khí.',                                                            N'Sảnh nhà A1',        N'0919333444', N'anh_dai_dien_hai_dang',   N'Đã xác minh', 0, 1, NULL,                    4.6, 4,  95, N'~5 phút',  7.5,  3,  N'02/2026', DATEADD(DAY, -80, @hienTai)),
(N'nd_phuong_uyen',N'phuonguyen@dut.udn.vn',         @matKhauMaHoa, N'Đỗ Phương Uyên',    N'Phương Uyên', N'2311055',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_ktx',  N'Khoa Công nghệ Thông tin', N'K68 (2024 - 2028)', N'Sinh viên năm 2 mua máy tính và sách học kỳ.',                                                          N'KTX Khu A',          N'0944555666', N'anh_dai_dien_phuong_uyen',N'Đã xác minh', 0, 1, NULL,                    4.9, 3,  98, N'~5 phút',  9.0,  4,  N'03/2026', DATEADD(DAY, -60, @hienTai)),
(N'nd_quoc_huy',   N'quochuy@dut.udn.vn',            @matKhauMaHoa, N'Trần Quốc Huy',     N'Quốc Huy',    N'2111223',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_bk',   N'Khoa Kỹ thuật Phần mềm',   N'K66 (2022 - 2026)', N'Pass lại sách kỹ thuật và đồ KTX trước khi tốt nghiệp.',                                                N'Sảnh KTX Khu A',     N'0902777888', N'anh_dai_dien_quoc_huy',   N'Chờ duyệt',   0, 1, NULL,                    4.7, 6,  97, N'~5 phút',  12.0, 5,  N'10/2025', DATEADD(DAY, -100, @hienTai)),
(N'nd_hoang_dat',  N'hoangdat@dut.udn.vn',           @matKhauMaHoa, N'Phạm Hoàng Đạt',    N'Hoàng Đạt',   N'2312089',       N'Đại học Bách khoa – ĐH Đà Nẵng',    N'coso_bk',   N'Khoa Điện - Điện tử',      N'K68 (2024 - 2028)', N'Sinh viên K68 năng động tại ĐH Bách Khoa.',                                                             N'Cổng chính',         N'0988999000', N'anh_dai_dien_hoang_dat',  N'Đã xác minh', 0, 1, NULL,                    4.4, 2,  92, N'~15 phút', 3.0,  1,  N'04/2026', DATEADD(DAY, -40, @hienTai)),
(N'nd_lan_anh',    N'lananh.nguyen@hcmussh.edu.vn',  @matKhauMaHoa, N'Nguyễn Thị Lan Anh',N'Lan Anh',     N'2056789123',    N'Trường ĐH KHXH&NV (ĐHQG-HCM)',      N'coso_ktx',  N'Khoa Công nghệ Thông tin', N'K66 (2022 - 2026)', N'Sinh viên chuẩn bị xác minh tài khoản.',                                                               N'KTX Khu A',          N'0909112233', N'anh_dai_dien_lan_anh',    N'Chờ duyệt',   0, 1, NULL,                    5.0, 0,  100,N'~5 phút',  0.0,  0,  N'11/2026', DATEADD(DAY, -1, @hienTai)),
(N'nd_quan_tri',   N'admin@ute.udn.vn',              @matKhauAdminMaHoa, N'Lê Văn Hải',        N'Quản trị Hải',N'2415053122316', N'ĐH Sư phạm Kỹ thuật (UTE)',         N'coso_spkt', N'Công nghệ Thông tin',      N'Ban Quản Trị',      N'Quản trị viên hệ thống kiểm duyệt & xác minh thẻ sinh viên Nhóm 11.',                                   N'Văn phòng Ban Quản trị', N'0905312231', N'anh_dai_dien_quan_tri', N'Đã xác minh', 1, 1, N'levanhai@ute.udn.vn', 5.0, 10, 100,N'~2 phút',  45.0, 20, N'09/2025', DATEADD(DAY, -300, @hienTai));

INSERT INTO dbo.PhienDangNhap (MaPhien, MaNguoiDung, TenThietBi, LoaiThietBi, ViTriTruyCap, LaThietBiHienTai, DangHoatDong, HoatDongLanCuoi) VALUES
(N'phien_1', N'nd_minh_anh', N'Điện thoại Pixel 9 (Thiết bị này)',     N'Điện thoại',       N'Đà Nẵng • Đang hoạt động',       1, 1, @hienTai),
(N'phien_2', N'nd_minh_anh', N'Trình duyệt Chrome Windows (KTX Khu A)', N'Trình duyệt Web',  N'KTX Khu A • Hoạt động 2 giờ trước', 0, 1, DATEADD(HOUR, -2, @hienTai)),
(N'phien_3', N'nd_minh_anh', N'Điện thoại Xiaomi Redmi Note 12',       N'Điện thoại',       N'Thư viện ĐHBK • Hôm qua',         0, 1, DATEADD(DAY, -1, @hienTai));

INSERT INTO dbo.MaXacThucOtp (MaOtp, Email, MaSo, MucDich, ThoiGianHetHan, DaSuDung, NgayTao) VALUES
(N'otp_1', N'minhanh@truong.udn.vn', N'482910', N'Xác minh email sinh viên', DATEADD(MINUTE, 15, @hienTai), 1, DATEADD(DAY, -30, @hienTai));

INSERT INTO dbo.HoSoXacMinhSinhVien (MaHoSo, MaNguoiDung, HoTenGuiDuyet, MaSinhVienGuiDuyet, EmailTruong, TruongDaiHoc, KhoaVien, AnhTheSinhVien, TrangThai, ThoiGianGui, ThoiGianDuyet) VALUES
(N'#HS-241088', N'nd_lan_anh',   N'Nguyễn Thị Lan Anh', N'2056789123', N'lananh.nguyen@hcmussh.edu.vn', N'Trường ĐH KHXH&NV (ĐHQG-HCM)', N'Khoa Quan hệ Quốc tế',    N'anh_the_sinh_vien', N'Chờ duyệt', DATEADD(MINUTE, -18, @hienTai), NULL),
(N'#HS-241089', N'nd_minh_thao', N'Lê Minh Thảo',       N'2214019',    N'minhthao@ute.udn.vn',          N'ĐH Sư phạm Kỹ thuật (UTE)',     N'Khoa Kinh tế Xây dựng',   N'anh_the_sinh_vien', N'Chờ duyệt', DATEADD(MINUTE, -12, @hienTai), NULL),
(N'#HS-241090', N'nd_quoc_huy',  N'Trần Quốc Huy',      N'2111223',    N'quochuy@dut.udn.vn',           N'Đại học Bách khoa – ĐH Đà Nẵng', N'Khoa Kỹ thuật Phần mềm',  N'anh_the_sinh_vien', N'Chờ duyệt', DATEADD(MINUTE, -45, @hienTai), NULL),
(N'#HS-241001', N'nd_minh_anh',  N'Lê Minh Anh',        N'2113456',    N'minhanh@truong.udn.vn',        N'Đại học Bách khoa – ĐH Đà Nẵng', N'Khoa Công nghệ Thông tin', N'anh_the_sinh_vien', N'Đã duyệt',  DATEADD(DAY, -30, @hienTai), DATEADD(DAY, -29, @hienTai));

INSERT INTO dbo.TinDangSanPham (MaTinDang, MaNguoiBan, MaDanhMuc, MaCoSo, TenDiemHen, LoaiTinDang, TieuDe, TieuDeKhongDau, MoTa, TinhTrang, GiaBan, GiaGoc, PhanTramGiam, LaDoTangMienPhi, TrangThai, GhiChuChinhSua, BiAiCanhBao, LyDoAiCanhBao, LuotXem, LuotLuu, CacDiemHen, KhungGioRanh, AnhChinh, DanhSachAnh, ThongSoChiTiet, NgayDang, NhanThoiGian) VALUES
(N'tin_casio_1',   N'nd_hoang_nam', N'dm_dientu',  N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Máy tính Casio fx-580VN X chính hãng Bitex',     N'may tinh casio fx-580vn x chinh hang bitex',     N'Máy tính Casio fx-580VN X chính hãng Bitex còn tem, màn hình rõ nét.', N'Tốt',      380000, 650000, 42, 0, N'Đang bán',       NULL, 0, NULL, 42, 11, N'KTX Khu A,Cổng chính', N'Trưa,Tối',   N'anh_casio_580_1',    N'anh_casio_580_1,anh_casio_580_2', N'Thương hiệu|Casio chính hãng;;Dòng máy|fx-580VN X', DATEADD(MINUTE, -10, @hienTai), N'10 phút trước'),
(N'tin_casio_2',   N'nd_van_hung',  N'dm_dientu',  N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Máy tính Casio fx-580VN X ClassWiz',             N'may tinh casio fx-580vn x classwiz',             N'Máy Casio fx-580VN X ClassWiz sử dụng tốt, đầy đủ chức năng.',         N'Tốt',      350000, 650000, 46, 0, N'Đang bán',       NULL, 0, NULL, 31, 8,  N'KTX Khu A',            N'Chiều,Tối',  N'anh_casio_580_2',    N'anh_casio_580_2',                 N'Thương hiệu|Casio', DATEADD(MINUTE, -30, @hienTai), N'30 phút trước'),
(N'tin_casio_3',   N'nd_thao_vy',   N'dm_dientu',  N'coso_ktx',  N'Sảnh KTX Khu A',       N'Đơn lẻ',        N'Máy tính Casio fx-580VN X màu hồng pastel',      N'may tinh casio fx-580vn x mau hong pastel',      N'Bản hồng pastel còn như mới 95%, ít sử dụng.',                          N'Như mới',  420000, 680000, 38, 0, N'Đang bán',       NULL, 0, NULL, 28, 9,  N'Sảnh KTX Khu A',       N'Trưa,Tối',   N'anh_casio_hong',     N'anh_casio_hong',                  N'Màu sắc|Hồng pastel', DATEADD(HOUR, -1, @hienTai), N'1 giờ trước'),
(N'tin_casio_4',   N'nd_hoang_nam', N'dm_dientu',  N'coso_bk',   N'Giảng đường Khu B',    N'Đơn lẻ',        N'Máy tính Casio fx 580 VNX còn bảo hành Bitex',   N'may tinh casio fx 580 vnx con bao hanh bitex',   N'Còn bảo hành Bitex chính hãng, kiểm tra thoải mái.',                   N'Tốt',      390000, 670000, 41, 0, N'Đang bán',       NULL, 0, NULL, 19, 4,  N'Giảng đường Khu B',    N'Sáng,Trưa',  N'anh_casio_580_1',    N'anh_casio_580_1',                 N'Bảo hành|Bitex', DATEADD(HOUR, -2, @hienTai), N'2 giờ trước'),
(N'tin_casio_5',   N'nd_thao_vy',   N'dm_dientu',  N'coso_bk',   N'Thư viện trung tâm',   N'Đơn lẻ',        N'Máy tính Casio fx-580VN X tặng kèm bao da',     N'may tinh casio fx-580vn x tang kem bao da',     N'Tặng kèm bao da bảo vệ chống sốc.',                                    N'Như mới',  370000, 650000, 43, 0, N'Đang bán',       NULL, 0, NULL, 25, 6,  N'Thư viện',             N'Chiều',      N'anh_casio_580_2',    N'anh_casio_580_2',                 N'Phụ kiện|Bao da', DATEADD(HOUR, -3, @hienTai), N'3 giờ trước'),
(N'tin_casio_6',   N'nd_hoang_dat', N'dm_dientu',  N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Máy tính Casio fx-570VN Plus thế hệ 2',          N'may tinh casio fx-570vn plus the he 2',          N'Casio fx-570VN Plus giá rẻ cho sinh viên năm nhất.',                   N'Khá',      180000, 450000, 60, 0, N'Đang bán',       NULL, 0, NULL, 33, 5,  N'KTX Khu A',            N'Tối',        N'anh_casio_570',      N'anh_casio_570',                   N'Dòng máy|fx-570VN Plus', DATEADD(HOUR, -24, @hienTai), N'Hôm qua'),
(N'tin_cpp_1',     N'nd_hoang_nam', N'dm_sach',    N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Giáo trình C++ & Lập trình hướng đối tượng',     N'giao trinh c++ & lap trinh huong doi tuong',     N'Sách sạch sẽ, có ghi chú các bài thực hành trọng tâm.',                N'Như mới',  65000,  120000, 46, 0, N'Đang bán',       NULL, 0, NULL, 40, 12, N'KTX Khu A',            N'Trưa,Tối',   N'anh_sach_cpp_1',     N'anh_sach_cpp_1,anh_sach_cpp_2',   N'Môn học|Lập trình hướng đối tượng C++', DATEADD(MINUTE, -15, @hienTai), N'15 phút trước'),
(N'tin_cpp_2',     N'nd_van_hung',  N'dm_sach',    N'coso_ktx',  N'Sảnh KTX Khu A',       N'Đơn lẻ',        N'Giáo trình C++ nâng cao ĐH Bách Khoa',           N'giao trinh c++ nang cao dh bach khoa',           N'Giáo trình C++ nâng cao in chuẩn ĐH Bách Khoa.',                       N'Tốt',      50000,  90000,  44, 0, N'Đang bán',       NULL, 0, NULL, 22, 4,  N'Sảnh KTX Khu A',       N'Chiều',      N'anh_sach_cpp_2',     N'anh_sach_cpp_2',                  N'Ngành học|Công nghệ Thông tin', DATEADD(HOUR, -1, @hienTai), N'1 giờ trước'),
(N'tin_cpp_3',     N'nd_hoang_dat', N'dm_sach',    N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Sách bài tập & giáo trình C++ cơ bản',           N'sach bai tap & giao trinh c++ co ban',           N'Tặng miễn phí cho các bạn tân sinh viên.',                             N'Tốt',      0,      NULL,   NULL, 1, N'Đang bán',       NULL, 0, NULL, 61, 18, N'KTX Khu A',          N'Trưa,Tối',   N'anh_sach_cpp_3',     N'anh_sach_cpp_3',                  N'Chi phí|Miễn phí 0đ', DATEADD(HOUR, -2, @hienTai), N'Hôm nay'),
(N'tin_cpp_4',     N'nd_hoang_nam', N'dm_sach',    N'coso_ktx',  N'Thư viện KTX',         N'Đơn lẻ',        N'Giáo trình C++ thầy Trần Đan Thư',               N'giao trinh c++ thay tran dan thu',               N'Sách chuẩn theo đề cương môn nhập môn lập trình.',                     N'Tốt',      80000,  130000, 38, 0, N'Đang bán',       NULL, 0, NULL, 17, 3,  N'Thư viện KTX',         N'Tối',        N'anh_sach_cpp_2',     N'anh_sach_cpp_2',                  N'Tác giả|Trần Đan Thư', DATEADD(HOUR, -3, @hienTai), N'3 giờ trước'),
(N'tin_cpp_5',     N'nd_hai_dang',  N'dm_sach',    N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Combo Đề cương & Giáo trình C++',                N'combo de cuong & giao trinh c++',                N'Trọn bộ sách và đề cương tổng hợp ôn thi.',                            N'Khá',      55000,  100000, 45, 0, N'Đang bán',       NULL, 0, NULL, 18, 5,  N'KTX Khu A',            N'Chiều',      N'anh_sach_cpp_3',     N'anh_sach_cpp_3',                  N'Bao gồm|Sách + Đề cương', DATEADD(HOUR, -24, @hienTai), N'Hôm qua'),
(N'tin_cpp_6',     N'nd_thao_vy',   N'dm_sach',    N'coso_ktx',  N'Sảnh KTX Khu A',       N'Đơn lẻ',        N'Giáo trình C++ Primer Plus bản Tiếng Việt',      N'giao trinh c++ primer plus ban tieng viet',      N'Bản dịch chuẩn, giấy đẹp không nhàu nát.',                             N'Tốt',      110000, 195000, 43, 0, N'Đang bán',       NULL, 0, NULL, 29, 7,  N'Sảnh KTX Khu A',       N'Tối',        N'anh_sach_cpp_1',     N'anh_sach_cpp_1',                  N'Ngôn ngữ|Tiếng Việt', DATEADD(DAY, -2, @hienTai), N'2 ngày trước'),
(N'tin_giaitich_1',N'nd_hoang_nam', N'dm_sach',    N'coso_bk',   N'Thư viện ĐH Bách khoa',N'Đơn lẻ',        N'Giáo trình Giải tích 1 & 2 ĐHBK',                N'giao trinh giai tich 1 & 2 dhbk',                N'Sách sạch sẽ, không rách trang, kèm ghi chú công thức.',               N'Mới 95%',  45000,  120000, 62, 0, N'Đang bán',       NULL, 0, NULL, 95, 22, N'Thư viện ĐH Bách khoa',N'Trưa,Tối',   N'anh_giao_trinh_giai_tich', N'anh_giao_trinh_giai_tich,anh_giai_tich_2', N'Ngành học|Kỹ thuật & CNTT', DATEADD(MINUTE, -20, @hienTai), N'20 phút trước'),
(N'tin_triet_1',   N'nd_thao_vy',   N'dm_sach',    N'coso_ktx',  N'Cổng KTX',             N'Đơn lẻ',        N'Bộ tài liệu Ôn thi Triết & Đề cương',            N'bo tai lieu on thi triet & de cuong',            N'Tài liệu chia sẻ miễn phí cho sinh viên ôn cuối kỳ.',                  N'Khá',      0,      NULL,   NULL, 1, N'Đang bán',       NULL, 0, NULL, 74, 21, N'Cổng KTX',           N'Sáng,Chiều', N'anh_tai_lieu_triet', N'anh_tai_lieu_triet',              N'Chi phí|Miễn phí', DATEADD(MINUTE, -35, @hienTai), N'35 phút trước'),
(N'tin_ctdl_1',    N'nd_hoang_nam', N'dm_sach',    N'coso_bk',   N'Giảng đường Khu B',    N'Đơn lẻ',        N'Giáo trình Cấu trúc dữ liệu & Giải thuật',       N'giao trinh cau truc du lieu & giai thuat',       N'Sách mới, mã nguồn minh họa rõ ràng dễ hiểu.',                         N'Như mới',  55000,  110000, 50, 0, N'Đang bán',       NULL, 0, NULL, 44, 10, N'Giảng đường Khu B',    N'Chiều',      N'anh_sach_ctdl',      N'anh_sach_ctdl',                   N'Môn học|Cấu trúc dữ liệu & Giải thuật', DATEADD(HOUR, -4, @hienTai), N'4 giờ trước'),
(N'tin_daiso_1',   N'nd_hoang_nam', N'dm_sach',    N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Giáo trình Đại số tuyến tính',                   N'giao trinh dai so tuyen tinh',                   N'Giáo trình Đại số tuyến tính bản in rõ nét.',                          N'Tốt',      45000,  90000,  50, 0, N'Đang bán',       NULL, 0, NULL, 26, 6,  N'KTX Khu A',            N'Tối',        N'anh_sach_dai_so',    N'anh_sach_dai_so',                 N'Môn học|Đại số tuyến tính', DATEADD(HOUR, -6, @hienTai), N'6 giờ trước'),
(N'tin_vatly_1',   N'nd_hai_dang',  N'dm_sach',    N'coso_ktx',  N'Cổng KTX',             N'Đơn lẻ',        N'Vở bài tập Vật lý đại cương 1',                  N'vo bai tap vat ly dai cuong 1',                  N'Tặng lại cho bạn nào học kỳ này.',                                     N'Khá',      0,      NULL,   NULL, 1, N'Đang bán',       NULL, 0, NULL, 38, 9,  N'Cổng KTX',           N'Trưa',       N'anh_vo_vat_ly',      N'anh_vo_vat_ly',                   N'Chi phí|Miễn phí', DATEADD(HOUR, -7, @hienTai), N'7 giờ trước'),
(N'tin_dethi_1',   N'nd_hoang_nam', N'dm_sach',    N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Combo Đề thi & Đáp án Giải tích',                N'combo de thi & dap an giai tich',                N'Tổng hợp đề thi qua các năm có lời giải chi tiết.',                    N'Tốt',      30000,  60000,  50, 0, N'Đang bán',       NULL, 0, NULL, 51, 14, N'KTX Khu A',            N'Tối',        N'anh_de_thi_giai_tich', N'anh_de_thi_giai_tich',          N'Môn học|Giải tích', DATEADD(HOUR, -8, @hienTai), N'8 giờ trước'),
(N'tin_dungcu_1',  N'nd_hai_dang',  N'dm_dungcu',  N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Bộ dụng cụ vẽ Kỹ thuật & Thước chữ T',           N'bo dung cu ve ky thuat & thuoc chu t',           N'Thước chữ T + Ê-ke + Compa kỹ thuật kèm hộp đựng.',                    N'Tốt',      75000,  130000, 42, 0, N'Đang bán',       NULL, 0, NULL, 35, 8,  N'KTX Khu A',            N'Chiều,Tối',  N'anh_dung_cu_ve',     N'anh_dung_cu_ve',                  N'Ngành|Cơ khí, Xây dựng', DATEADD(HOUR, -3, @hienTai), N'3 giờ trước'),
(N'tin_banhoc_1',  N'nd_thao_vy',   N'dm_phongtro',N'coso_ktx',  N'Sảnh KTX Khu A',       N'Đơn lẻ',        N'Bàn học gấp gọn sinh viên',                      N'ban hoc gap gon sinh vien',                      N'Bàn học mặt gỗ ép chắc chắn, gấp gọn tiện lợi.',                       N'Như mới',  220000, 340000, 35, 0, N'Đang bán',       NULL, 0, NULL, 63, 15, N'Sảnh KTX Khu A',       N'Trưa,Tối',   N'anh_ban_hoc_gap',    N'anh_ban_hoc_gap',                 N'Loại|Gấp gọn KTX', DATEADD(HOUR, -5, @hienTai), N'Hôm nay'),
(N'tin_denhoc_1',  N'nd_hoang_nam', N'dm_phongtro',N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Đèn học LED chống cận cắm cổng USB',             N'den hoc led chong can cam cong usb',             N'Đèn 3 chế độ ánh sáng bảo vệ mắt.',                                    N'Tốt',      85000,  160000, 47, 0, N'Đang bán',       NULL, 0, NULL, 27, 7,  N'KTX Khu A',            N'Tối',        N'anh_den_hoc_led',    N'anh_den_hoc_led',                 N'Nguồn điện|Cổng USB', DATEADD(HOUR, -22, @hienTai), N'Hôm qua'),
(N'tin_binhnuoc_1',N'nd_van_hung',  N'dm_phongtro',N'coso_ktx',  N'KTX Khu A',            N'Đơn lẻ',        N'Bình giữ nhiệt Lock&Lock 500ml Inox',            N'binh giu nhiet lock&lock 500ml inox',            N'Inox 304 giữ nhiệt nóng lạnh suốt 8 giờ.',                             N'Tốt',      80000,  150000, 47, 0, N'Đang bán',       NULL, 0, NULL, 41, 10, N'KTX Khu A',            N'Chiều',      N'anh_binh_giu_nhiet', N'anh_binh_giu_nhiet',              N'Dung tích|500ml', DATEADD(HOUR, -1, @hienTai), N'1 giờ trước'),
(N'tin_noicom_1',  N'nd_van_hung',  N'dm_phongtro',N'coso_ktx',  N'Ký túc xá',            N'Đơn lẻ',        N'Nồi cơm điện mini 1 lít Lock&Lock',              N'noi com dien mini 1 lit lock&lock',              N'Nấu vừa 1-2 người ăn, lòng nồi chống dính tốt.',                       N'Tốt',      180000, 350000, 48, 0, N'Đang bán',       NULL, 0, NULL, 52, 13, N'Ký túc xá',            N'Tối',        N'anh_noi_com_dien',   N'anh_noi_com_dien',                N'Dung tích|1 Lít', DATEADD(HOUR, -24, @hienTai), N'Hôm qua'),
(N'tin_tainghe_1', N'nd_thao_vy',   N'dm_dientu',  N'coso_spkt', N'Sảnh Khu A UTE',       N'Đơn lẻ',        N'Tai nghe cổng Type-C chống ồn nhẹ',              N'tai nghe cong type-c chong on nhe',              N'Âm thanh rõ, micro nhạy phục vụ học trực tuyến.',                      N'Tốt',      60000,  120000, 50, 0, N'Đang bán',       NULL, 0, NULL, 20, 3,  N'Sảnh Khu A UTE',       N'Trưa',       N'anh_tai_nghe',       N'anh_tai_nghe',                    N'Chân cắm|Type-C', DATEADD(HOUR, -25, @hienTai), N'Hôm qua'),
(N'tin_aokhoac_1', N'nd_van_hung',  N'dm_dongphuc',N'coso_bk',   N'Giảng đường Khu B',    N'Đơn lẻ',        N'Áo khoác đồng phục trường ĐHBK cỡ L',            N'ao khoac dong phuc truong dhbk co l',            N'Áo khoác chính hãng nhà trường, khóa kéo tốt.',                        N'Tốt',      90000,  180000, 50, 0, N'Đang bán',       NULL, 0, NULL, 19, 4,  N'Giảng đường Khu B',    N'Sáng,Chiều', N'anh_ao_khoac_dhbk',  N'anh_ao_khoac_dhbk',               N'Kích cỡ|Cỡ L', DATEADD(DAY, -2, @hienTai), N'2 ngày trước'),
(N'tin_cua_toi_1', N'nd_minh_anh',  N'dm_sach',    N'coso_ktx',  N'Sảnh KTX Khu A',       N'Đơn lẻ',        N'Giáo trình Giải tích 1 & 2 – NXB ĐHQG',          N'giao trinh giai tich 1 & 2 - nxb dhqg',          N'Sách của Minh Anh, giữ kỹ như mới.',                                  N'Như mới',  100000, 180000, 44, 0, N'Đang bán',       NULL, 0, NULL, 48, 12, N'Sảnh KTX Khu A',       N'Trưa,Tối',   N'anh_giao_trinh_giai_tich', N'anh_giao_trinh_giai_tich',   N'Tình trạng|Như mới', DATEADD(HOUR, -2, @hienTai), N'2 giờ trước'),
(N'tin_cua_toi_2', N'nd_minh_anh',  N'dm_sach',    N'coso_bk',   N'Thư viện trung tâm',   N'Đơn lẻ',        N'Tài liệu ôn thi & Đề cương Giải tích',           N'tai lieu on thi & de cuong giai tich',           N'Tài liệu tặng miễn phí tại thư viện.',                                 N'Tốt',      0,      NULL,   NULL, 1, N'Đang bán',       NULL, 0, NULL, 86, 19, N'Thư viện trung tâm',   N'Trưa',       N'anh_de_cuong_giai_tich', N'anh_de_cuong_giai_tich',     N'Chi phí|Miễn phí', DATEADD(HOUR, -24, @hienTai), N'Hôm qua'),
(N'tin_cua_toi_3', N'nd_minh_anh',  N'dm_phongtro',N'coso_ktx',  N'KTX Khu B',            N'Đơn lẻ',        N'Đèn bàn tích điện chống cận',                    N'den ban tich dien chong can',                    N'Đèn tích điện dùng được khi mất điện KTX.',                            N'Tốt',      85000,  150000, 43, 0, N'Cần chỉnh sửa',  N'Ảnh bìa chụp bị mờ/chói lóa, vui lòng chụp lại rõ nguồn sạc và nhãn hiệu sản phẩm.', 0, NULL, 32, 4, N'KTX Khu B', N'Tối', N'anh_den_hoc_led', N'anh_den_hoc_led', N'Loại|Tích điện', DATEADD(HOUR, -3, @hienTai), N'3 giờ trước'),
(N'tin_cua_toi_4', N'nd_minh_anh',  N'dm_dientu',  N'coso_bk',   N'Căng tin Khu B',       N'Đơn lẻ',        N'Máy tính cầm tay Casio fx-580VN X',              N'may tinh cam tay casio fx-580vn x',              N'Tin đang chờ kiểm duyệt tự động.',                                    N'Như mới',  380000, 650000, 42, 0, N'Chờ duyệt',      NULL, 0, NULL, 0,  0,  N'Căng tin Khu B',       N'Chiều',      N'anh_casio_580_2',    N'anh_casio_580_2',                 N'Dòng máy|fx-580VN X', DATEADD(MINUTE, -5, @hienTai), N'Vừa đăng'),
(N'tin_cua_toi_5', N'nd_minh_anh',  N'dm_phongtro',N'coso_ktx',  N'Cổng KTX',             N'Đơn lẻ',        N'Bình giữ nhiệt Lock&Lock 500ml',                 N'binh giu nhiet lock&lock 500ml',                 N'Đã bán thành công cho Đỗ Phương Uyên.',                                N'Tốt',      70000,  150000, 53, 0, N'Đã bán',         NULL, 0, NULL, 54, 9,  N'Cổng KTX',           N'Tối',        N'anh_binh_giu_nhiet', N'anh_binh_giu_nhiet',              N'Đã bán|Hoàn tất', DATEADD(DAY, -3, @hienTai), N'3 ngày trước'),
(N'tin_cua_toi_6', N'nd_minh_anh',  N'dm_sach',    N'coso_bk',   N'Thư viện ĐH Bách khoa',N'Đơn lẻ',        N'Tài liệu Photo Đề thi có đáp án Giải tích',      N'tai lieu photo de thi co dap an giai tich',      N'Tài liệu lưu hành nội bộ.',                                            N'Khá',      30000,  60000,  50, 0, N'Đã gỡ',          N'Tài liệu vi phạm quy định tài liệu lưu hành nội bộ / chưa được cấp phép phân phối.', 0, NULL, 12, 1, N'Thư viện', N'Sáng', N'anh_de_thi_giai_tich', N'anh_de_thi_giai_tich', N'Trạng thái|Đã gỡ', DATEADD(DAY, -5, @hienTai), N'5 ngày trước'),
(N'combo_goc_hoc_tap', N'nd_minh_anh', N'dm_phongtro', N'coso_ktx', N'Sảnh KTX Khu A',    N'Combo trọn bộ', N'Combo 4 món góc học tập KTX',                    N'combo 4 mon goc hoc tap ktx',                    N'Trọn bộ 4 món thiết yếu góc học tập sinh viên ở KTX: bàn gấp, đèn LED, bình giữ nhiệt và giáo trình.', N'Như mới', 220000, 340000, 35, 0, N'Đang bán', NULL, 0, NULL, 67, 24, N'Sảnh KTX Khu A', N'Trưa,Tối', N'anh_combo_goc_hoc_tap', N'anh_combo_goc_hoc_tap,anh_ban_hoc_gap,anh_den_hoc_led,anh_binh_giu_nhiet', N'Số lượng|4 món ghép bộ;;Tiết kiệm|120.000đ (35%)', DATEADD(HOUR, -4, @hienTai), N'4 giờ trước'),
(N'combo_tan_sv_cntt', N'nd_minh_anh', N'dm_sach',     N'coso_bk',  N'Thư viện ĐH Bách khoa',N'Combo trọn bộ',N'Combo 3 món tân sinh viên CNTT',                 N'combo 3 mon tan sinh vien cntt',                 N'Gồm Casio fx-580VN X, sách C++ và vở bài tập Đại số tuyến tính.',      N'Tốt',      280000, 420000, 33, 0, N'Cần chỉnh sửa',  N'Vui lòng chụp rõ tem mặt sau máy tính Casio để Ban Quản trị xác thực chính hãng trước khi hiển thị.', 1, N'Hệ thống gợi ý kiểm tra tem chính hãng máy tính trong combo', 18, 6, N'Thư viện', N'Chiều', N'anh_giai_tich_1', N'anh_giai_tich_1,anh_casio_580_2,anh_sach_cpp_1', N'Số lượng|3 món CNTT', DATEADD(HOUR, -10, @hienTai), N'Hôm nay'),
(N'combo_giai_tich_da_ban', N'nd_minh_anh', N'dm_sach', N'coso_ktx', N'KTX Khu A',       N'Combo trọn bộ', N'Combo 2 giáo trình Giải tích & Đại số',          N'combo 2 giao trinh giai tich & dai so',          N'Đã giao dịch thành công trọn bộ 2 cuốn.',                              N'Tốt',      95000,  175000, 45, 0, N'Đã bán',         NULL, 0, NULL, 91, 15, N'KTX Khu A', N'Tối', N'anh_ban_hoc_gap', N'anh_ban_hoc_gap', N'Đã bán|Combo 2 món', DATEADD(DAY, -4, @hienTai), N'4 ngày trước'),
(N'combo_cho_duyet_1', N'nd_quoc_huy', N'dm_phongtro', N'coso_ktx', N'Sảnh KTX Khu A',   N'Combo trọn bộ', N'Combo 4 món sinh viên năm nhất (Bàn học + Đèn + Sách + Bình)', N'combo 4 mon sinh vien nam nhat', N'Combo 4 món KTX chờ Ban Quản trị duyệt hiển thị.',                     N'Tốt',      260000, 390000, 33, 0, N'Chờ duyệt',      NULL, 1, N'Cần kiểm duyệt đồng bộ 4 món trước khi công khai', 0, 0, N'Sảnh KTX Khu A', N'Trưa,Tối', N'anh_combo_goc_hoc_tap', N'anh_combo_goc_hoc_tap,anh_giao_trinh_giai_tich,anh_den_hoc_led', N'Số lượng|4 món', DATEADD(MINUTE, -25, @hienTai), N'25 phút trước'),
(N'tin_baocao_1',      N'nd_hoang_nam',N'dm_sach',     N'coso_ktx', N'Cổng KTX',         N'Đơn lẻ',        N'Bán đề thi cuối kỳ môn Giải tích kèm lời giải',  N'ban de thi cuoi ky mon giai tich kem loi giai',  N'Đề thi cuối kỳ môn Giải tích.',                                        N'Tốt',      80000,  NULL,   NULL, 0, N'Đang bán',       NULL, 1, N'Báo cáo vi phạm quy chế học vụ', 12, 0, N'Cổng KTX', N'Tối', N'anh_de_thi_giai_tich', N'anh_de_thi_giai_tich', N'Cảnh báo|Kiểm duyệt', DATEADD(HOUR, -2, @hienTai), N'2 giờ trước'),
(N'tin_baocao_2',      N'nd_hoang_dat',N'dm_phongtro', N'coso_ktx', N'Ký túc xá',        N'Đơn lẻ',        N'Thuốc lá điện tử mini thơm phòng',               N'thuoc la dien tu mini thom phong',               N'Sản phẩm không được phép giao dịch trong trường.',                      N'Tốt',      150000, NULL,   NULL, 0, N'Đang bán',       NULL, 1, N'Báo cáo hàng cấm KTX',           8,  0, N'Ký túc xá', N'Tối', N'anh_binh_giu_nhiet', N'anh_binh_giu_nhiet', N'Cảnh báo|Hàng cấm', DATEADD(HOUR, -3, @hienTai), N'3 giờ trước'),
(N'tin_baocao_3',      N'nd_thao_vy',  N'dm_dientu',   N'coso_bk',  N'Thư viện',         N'Đơn lẻ',        N'Pass lại tài khoản xem phim dùng chung giá rẻ',  N'pass lai tai khoan xem phim dung chung gia re',  N'Tài khoản trực tuyến.',                                                N'Tốt',      30000,  NULL,   NULL, 0, N'Đang bán',       NULL, 1, N'Báo cáo tin rác dịch vụ số',     15, 0, N'Thư viện', N'Trưa', N'anh_tai_nghe', N'anh_tai_nghe', N'Cảnh báo|Tin rác', DATEADD(HOUR, -4, @hienTai), N'4 giờ trước');

INSERT INTO dbo.ChiTietCombo (MaTinCombo, TenMonDo, TinhTrangMon, TenAnh, GiaUocTinh, ThuTuSapXep) VALUES
(N'combo_goc_hoc_tap',     N'Bàn học gấp gọn mặt gỗ sồi',        N'Như mới', N'anh_ban_hoc_gap',          160000, 0),
(N'combo_goc_hoc_tap',     N'Đèn bàn LED chống cận 3 mức sáng',  N'Tốt',     N'anh_den_hoc_led',          75000,  1),
(N'combo_goc_hoc_tap',     N'Bình giữ nhiệt 500ml inox',         N'Tốt',     N'anh_binh_giu_nhiet',       55000,  2),
(N'combo_goc_hoc_tap',     N'Bộ tài liệu Giải tích + Công thức', N'Tốt',     N'anh_de_thi_giai_tich',     50000,  3),
(N'combo_tan_sv_cntt',     N'Máy tính Casio fx-580VN X',         N'Tốt',     N'anh_casio_580_2',          300000, 0),
(N'combo_tan_sv_cntt',     N'Giáo trình C++ Hướng đối tượng',    N'Như mới', N'anh_sach_cpp_1',           65000,  1),
(N'combo_tan_sv_cntt',     N'Vở bài tập Đại số tuyến tính',      N'Tốt',     N'anh_sach_dai_so',          55000,  2),
(N'combo_giai_tich_da_ban',N'Giáo trình Giải tích 1 & 2',        N'Tốt',     N'anh_giao_trinh_giai_tich', 95000,  0),
(N'combo_giai_tich_da_ban',N'Giáo trình Đại số tuyến tính',      N'Tốt',     N'anh_sach_dai_so',          80000,  1),
(N'combo_cho_duyet_1',     N'Giáo trình Giải tích 1',            N'Tốt',     N'anh_giao_trinh_giai_tich', 70000,  0),
(N'combo_cho_duyet_1',     N'Đèn học chống cận',                 N'Tốt',     N'anh_den_hoc_led',          90000,  1),
(N'combo_cho_duyet_1',     N'Bàn học gấp gọn',                   N'Như mới', N'anh_ban_hoc_gap',          150000, 2),
(N'combo_cho_duyet_1',     N'Bộ đề thi có đáp án',               N'Tốt',     N'anh_de_thi_giai_tich',     80000,  3);

INSERT INTO dbo.TinYeuThich (MaNguoiDung, MaTinDang, NgayLuu) VALUES
(N'nd_minh_anh', N'tin_giaitich_1', DATEADD(HOUR, -4, @hienTai)),
(N'nd_minh_anh', N'tin_casio_1',    DATEADD(HOUR, -3, @hienTai)),
(N'nd_minh_anh', N'tin_noicom_1',   DATEADD(HOUR, -2, @hienTai)),
(N'nd_minh_anh', N'tin_banhoc_1',   DATEADD(HOUR, -1, @hienTai));

INSERT INTO dbo.NguoiBanDaLuu (MaNguoiDung, MaNguoiBan, NgayLuu) VALUES
(N'nd_minh_anh', N'nd_hoang_nam', DATEADD(DAY, -5, @hienTai)),
(N'nd_minh_anh', N'nd_thao_vy',   DATEADD(DAY, -2, @hienTai));

INSERT INTO dbo.TheoDoiGia (MaTheoDoi, MaNguoiDung, MaTinDang, BaoKhiGiamGia, BaoKhiDuoiMucGia, GiaMucTieu, BaoMonTuongTuRe, SoNgayTheoDoi, TrangThai, NgayTao, NgayHetHan) VALUES
(N'tdg_1', N'nd_minh_anh', N'tin_casio_1',  1, 1, 350000, 1, 14, N'Đang theo dõi', DATEADD(DAY, -2, @hienTai), DATEADD(DAY, 12, @hienTai)),
(N'tdg_2', N'nd_minh_anh', N'tin_banhoc_1', 1, 1, 180000, 1, 14, N'Đang theo dõi', DATEADD(DAY, -1, @hienTai), DATEADD(DAY, 13, @hienTai));

INSERT INTO dbo.NhuCauTimMua (MaNhuCau, MaNguoiMua, TenMonCanTim, MaDanhMuc, TenDanhMuc, TinhTrangToiThieu, GiaToiDa, ChapNhanCombo, KhuVucTruong, ThoiHanNgay, CheDoHienThi, GhiChu, TrangThai, TamDungThongBao, BiAiCanhBao, LyDoAiCanhBao, NgayTao, NgayHetHan) VALUES
(N'nhucau_1',      N'nd_minh_anh',  N'Giáo trình Giải tích 1 & 2',              N'dm_sach',     N'Sách & Giáo trình', N'Khá trở lên', 90000,  1, N'ĐH Bách khoa, KTX Khu A', 14, N'Công khai', N'Cần bản sạch sẽ không rách trang, có ghi chú công thức càng tốt.', N'Đang tìm',    0, 0, NULL, DATEADD(DAY, -2, @hienTai), DATEADD(DAY, 12, @hienTai)),
(N'nhucau_2',      N'nd_minh_anh',  N'Máy tính Casio fx-580VN X',               N'dm_dientu',   N'Đồ điện tử',        N'Tốt',         400000, 1, N'Tất cả cơ sở',           14, N'Công khai', N'Ưu tiên máy còn tem Bitex và nắp trượt.',                        N'Đang tìm',    0, 0, NULL, DATEADD(DAY, -1, @hienTai), DATEADD(DAY, 13, @hienTai)),
(N'nhucau_3',      N'nd_minh_anh',  N'Bình giữ nhiệt Lock&Lock',                N'dm_phongtro', N'Đồ phòng trọ / KTX', N'Tốt',        120000, 0, N'KTX Khu A',               7,  N'Riêng tư',  N'Loại 500ml inox 304.',                                           N'Đang tìm',    0, 0, NULL, DATEADD(HOUR, -10, @hienTai), DATEADD(DAY, 6, @hienTai)),
(N'nhucau_4',      N'nd_minh_anh',  N'Combo tân sinh viên CNTT',                N'dm_sach',     N'Sách & Giáo trình', N'Tốt',         200000, 1, N'ĐH Bách khoa',           30, N'Công khai', N'Đã mua đủ sách kỳ 1 tại Thư viện trung tâm.',                    N'Đã mua xong', 0, 0, NULL, DATEADD(DAY, -6, @hienTai), DATEADD(DAY, 24, @hienTai)),
(N'nhucau_canhbao',N'nd_hoang_dat', N'Cần mua đề thi và phao thi môn Triết học', N'dm_sach',    N'Sách & Giáo trình', N'Tất cả',      50000,  0, N'ĐH Bách khoa',            7,  N'Công khai', N'Nhắn riêng mình gửi tiền liền.',                                 N'Bị gắn cờ',   0, 1, N'Từ khóa nhạy cảm: ''phao thi'', vi phạm quy chế học vụ nhà trường', DATEADD(MINUTE, -40, @hienTai), DATEADD(DAY, 7, @hienTai));

INSERT INTO dbo.GoiYKhopNhuCau (MaNhuCau, MaTinDang, DaBoQua, NgayKhop) VALUES
(N'nhucau_1', N'tin_giaitich_1', 0, DATEADD(HOUR, -1, @hienTai)),
(N'nhucau_1', N'tin_dethi_1',    0, DATEADD(HOUR, -2, @hienTai)),
(N'nhucau_1', N'tin_daiso_1',    0, DATEADD(HOUR, -3, @hienTai)),
(N'nhucau_2', N'tin_casio_1',    0, DATEADD(HOUR, -1, @hienTai)),
(N'nhucau_2', N'tin_casio_2',    0, DATEADD(HOUR, -2, @hienTai)),
(N'nhucau_3', N'tin_binhnuoc_1', 0, DATEADD(HOUR, -1, @hienTai));

INSERT INTO dbo.CuocTroChuyen (MaHoiThoai, MaTinDang, TieuDeTinDang, GiaTinDang, AnhTinDang, MaNguoiMua, MaNguoiBan, TinNhanCuoi, ThoiGianCuoi, NhanThoiGian, SoTinChuaDoc, DaGhim, DaTatThongBao) VALUES
(N'ht_hoangnam_giaitich', N'tin_giaitich_1', N'Giáo trình Giải tích 1 & 2',     45000,  N'anh_giao_trinh_giai_tich', N'nd_minh_anh',    N'nd_hoang_nam', N'Ok bạn nhé, mình đang soạn sách mang xuống đây.', DATEADD(MINUTE, -10, @hienTai), N'15:30',   1, 1, 0),
(N'ht_vanhung_noicom',    N'tin_noicom_1',   N'Nồi cơm điện mini 1 lít Lock&Lock',180000, N'anh_noi_com_dien',         N'nd_minh_anh',    N'nd_van_hung',  N'Nồi cơm điện bạn còn bán không vậy?',           DATEADD(HOUR, -24, @hienTai),   N'Hôm qua', 0, 0, 0),
(N'ht_thaovy_banhoc',     N'tin_banhoc_1',   N'Bàn học gấp gọn sinh viên',      220000, N'anh_ban_hoc_gap',          N'nd_thao_vy',     N'nd_minh_anh',  N'Cảm ơn bạn nhé, bàn học dùng rất tốt!',         DATEADD(DAY, -2, @hienTai),     N'2 ngày',  0, 0, 0),
(N'ht_phuonguyen_casio',  N'tin_casio_1',    N'Máy tính Casio fx-580VN X',      380000, N'anh_casio_580_1',          N'nd_phuong_uyen', N'nd_minh_anh',  N'Máy tính còn mới 95% không bạn ơi?',            DATEADD(HOUR, -2, @hienTai),    N'14:15',   1, 0, 0);

INSERT INTO dbo.LichHenGiaoDich (MaLichHen, MaHoiThoai, MaTinDang, TieuDeTinDang, MaNguoiDeXuat, MaNguoiNhan, NgayHen, GioHen, DiaDiemHen, GhiChu, TrangThai, NgayTao) VALUES
(N'lichhen_1', N'ht_hoangnam_giaitich', N'tin_giaitich_1', N'Giáo trình Giải tích 1 & 2 (Bách Khoa)', N'nd_hoang_nam', N'nd_minh_anh', N'Hôm nay', N'16:00', N'Sảnh KTX Khu A – gần bàn bảo vệ', N'Mang theo tập 1 và tập 2 để kiểm tra tại chỗ', N'Chờ xác nhận', DATEADD(MINUTE, -12, @hienTai));

INSERT INTO dbo.TinNhan (MaTinNhan, MaHoiThoai, MaNguoiGui, LoaiTinNhan, NoiDung, MaLichHen, DaDoc, ThoiGianGui, NhanThoiGian) VALUES
(N'tn_1', N'ht_hoangnam_giaitich', N'nd_minh_anh',    N'Văn bản',  N'Chào bạn, bộ Giáo trình Giải tích 1 & 2 vẫn còn hàng chứ ạ? Mình ở KTX Khu A muốn qua lấy trong chiều nay.', NULL, 1, DATEADD(MINUTE, -25, @hienTai), N'15:18'),
(N'tn_2', N'ht_hoangnam_giaitich', N'nd_hoang_nam',   N'Văn bản',  N'Chào Minh Anh, sách vẫn còn nhé! Sách mới 95%, không rách trang nào. 16h chiều nay mình xuống sảnh KTX Khu A nhé?', NULL, 1, DATEADD(MINUTE, -20, @hienTai), N'15:22'),
(N'tn_3', N'ht_hoangnam_giaitich', N'nd_hoang_nam',   N'Lịch hẹn', N'Lịch hẹn giao dịch: 16:00 Hôm nay tại Sảnh KTX Khu A – gần bàn bảo vệ', N'lichhen_1', 1, DATEADD(MINUTE, -12, @hienTai), N'15:26'),
(N'tn_4', N'ht_hoangnam_giaitich', N'nd_hoang_nam',   N'Văn bản',  N'Ok bạn nhé, mình đang soạn sách mang xuống đây.', NULL, 0, DATEADD(MINUTE, -10, @hienTai), N'15:30'),
(N'tn_5', N'ht_vanhung_noicom',    N'nd_minh_anh',    N'Văn bản',  N'Nồi cơm điện bạn còn bán không vậy?', NULL, 1, DATEADD(HOUR, -24, @hienTai), N'Hôm qua'),
(N'tn_6', N'ht_thaovy_banhoc',     N'nd_thao_vy',     N'Văn bản',  N'Cảm ơn bạn nhé, bàn học dùng rất tốt!', NULL, 1, DATEADD(DAY, -2, @hienTai), N'2 ngày trước'),
(N'tn_7', N'ht_phuonguyen_casio',  N'nd_phuong_uyen', N'Văn bản',  N'Máy tính còn mới 95% không bạn ơi?', NULL, 0, DATEADD(HOUR, -2, @hienTai), N'14:15');

INSERT INTO dbo.LichSuGiaoDich (MaGiaoDich, MaTinDang, TieuDeTinDang, GiaHienThi, SoTien, MaNguoiBan, MaNguoiMua, TenDoiTac, DiaDiem, BanNgoaiApp, NgayHoanTat) VALUES
(N'gd_1', N'tin_cua_toi_5',          N'Bình giữ nhiệt Lock&Lock 500ml',          N'70.000đ', 70000, N'nd_minh_anh', N'nd_phuong_uyen', N'Đỗ Phương Uyên', N'Cổng KTX',  0, DATEADD(DAY, -3, @hienTai)),
(N'gd_2', N'combo_giai_tich_da_ban', N'Combo 2 giáo trình Giải tích & Đại số', N'95.000đ', 95000, N'nd_minh_anh', N'nd_hoang_nam',   N'Trần Hoàng Nam', N'KTX Khu A', 0, DATEADD(DAY, -4, @hienTai));

INSERT INTO dbo.DanhGiaUyTin (MaDanhGia, MaGiaoDich, MaTinDang, TieuDeTinDang, GiaTinDang, AnhTinDang, MaNguoiDanhGia, MaNguoiDuocChon, SoSao, CacTheNhanXet, BinhLuan, NoiDungPhanHoi, ThoiGianPhanHoi, NgayTao, NhanThoiGian) VALUES
(N'dg_1', N'gd_2', N'tin_giaitich_1', N'Giáo trình Giải tích 1 & 2',      N'45.000đ',  N'anh_giao_trinh_giai_tich', N'nd_hoang_nam',   N'nd_minh_anh',  5, N'Đúng hẹn,Sách đẹp như mô tả,Thân thiện', N'Bạn giao sách rất đúng giờ ở sảnh KTX Khu A, sách còn mới tinh và được tặng kèm bộ đề cương ôn tập chi tiết nữa!', N'Cảm ơn Nam đã ủng hộ nhé, chúc bạn thi tốt học kỳ này!', DATEADD(DAY, -2, @hienTai), DATEADD(DAY, -3, @hienTai), N'3 ngày trước'),
(N'dg_2', N'gd_1', N'tin_cua_toi_5',  N'Bình giữ nhiệt Lock&Lock 500ml',  N'70.000đ',  N'anh_binh_giu_nhiet',       N'nd_phuong_uyen', N'nd_minh_anh',  5, N'Đồ sạch sẽ,Giá sinh viên,Trả lời nhanh', N'Bình giữ nhiệt còn rất mới, bạn ấy lau rửa sạch sẽ trước khi giao. Rất uy tín!', NULL, NULL, DATEADD(DAY, -4, @hienTai), N'4 ngày trước'),
(N'dg_3', NULL,    N'tin_casio_1',    N'Máy tính Casio fx-580VN X',       N'380.000đ', N'anh_casio_580_1',          N'nd_minh_anh',    N'nd_hoang_nam', 5, N'Chính hãng,Đúng hẹn',                     N'Máy chạy mượt, còn nguyên tem Bitex, giao dịch nhanh gọn tại Thư viện trung tâm.', NULL, NULL, DATEADD(DAY, -5, @hienTai), N'5 ngày trước'),
(N'dg_4', NULL,    N'tin_giaitich_1', N'Giáo trình Giải tích 1 & 2 ĐHBK', N'45.000đ',  N'anh_giao_trinh_giai_tich', N'nd_thao_vy',     N'nd_hoang_nam', 5, N'Nhiệt tình,Sách đẹp',                     N'Anh Nam nhiệt tình cực kỳ, hướng dẫn luôn mấy phần ôn thi trọng tâm!', NULL, NULL, DATEADD(DAY, -7, @hienTai), N'1 tuần trước');

INSERT INTO dbo.CaiDatThongBao (MaNguoiDung, BaoKhiKhopNhuCau, BaoKhiGiamGia, BaoKhiDuyetTin, BatKhungGioYenLang, GioBatDauYenLang, GioKetThucYenLang) VALUES
(N'nd_minh_anh', 1, 1, 1, 1, N'22:00', N'07:00');

INSERT INTO dbo.ThongBao (MaThongBao, MaNguoiDung, NhomThongBao, LoaiThongBao, NhanPhanLoai, TieuDe, NoiDung, LoaiThamChieu, MaThamChieu, ThongTinPhu1, ThongTinPhu2, NutHanhDong1, NutHanhDong2, DaDoc, MocThoiGian, NhanThoiGian, NgayTao) VALUES
(N'tb_1', N'nd_minh_anh', N'Giao dịch', N'Lịch hẹn',    N'Hẹn gặp tại trường', N'Lịch hẹn giao dịch mới',                 N'Trần Hoàng Nam muốn hẹn 16:00 hôm nay tại Sảnh KTX Khu A để trao đổi Giáo trình Giải tích.',     N'Lịch hẹn',    N'lichhen_1',            N'Trần Hoàng Nam', N'ht_hoangnam_giaitich',      N'Xác nhận hẹn', N'Xem chi tiết', 0, N'Hôm nay',   N'10 phút trước',  DATEADD(MINUTE, -10, @hienTai)),
(N'tb_2', N'nd_minh_anh', N'Giao dịch', N'Tin nhắn',    N'Tin nhắn',           N'Tin nhắn mới từ người bán',              N'Trần Hoàng Nam đã gửi tin nhắn: "Ok bạn nhé, mình đang soạn sách mang xuống đây."',             N'Hội thoại',   N'ht_hoangnam_giaitich', N'Trần Hoàng Nam', N'Giáo trình Giải tích 1 & 2', N'',            N'',             0, N'Hôm nay',   N'25 phút trước',  DATEADD(MINUTE, -25, @hienTai)),
(N'tb_3', N'nd_minh_anh', N'Tin đăng',  N'Duyệt tin',   N'Kiểm duyệt tự động', N'Tin đăng đã lên sàn sinh viên',          N'Tin "Giáo trình Giải tích 1 & 2 – NXB ĐHQG" của bạn đã được duyệt thành công.',                 N'Tin đăng',    N'tin_cua_toi_1',        N'Đang mở bán',   N'',                           N'',            N'',             1, N'Hôm nay',   N'1 giờ trước',    DATEADD(HOUR, -1, @hienTai)),
(N'tb_4', N'nd_minh_anh', N'Tin đăng',  N'Yêu cầu sửa', N'Cần cập nhật',       N'Yêu cầu sửa tin đăng',                 N'Tin "Đèn bàn tích điện chống cận": Ảnh bìa bị mờ, vui lòng chụp lại rõ nguồn sạc.',             N'Tin đăng',    N'tin_cua_toi_3',        N'',              N'',                           N'Sửa ngay',    N'',             0, N'Hôm qua',   N'Hôm qua, 15:10', DATEADD(HOUR, -24, @hienTai)),
(N'tb_5', N'nd_minh_anh', N'Hệ thống',  N'Khớp nhu cầu',N'Phù hợp nhu cầu',    N'Có người đăng món bạn đang tìm!',        N'Máy tính Casio fx-580VN X (350.000đ) vừa được đăng gần KTX Khu A.',                             N'Tin đăng',    N'tin_casio_2',          N'',              N'',                           N'Xem ngay',    N'',             1, N'Hôm qua',   N'Hôm qua, 09:20', DATEADD(HOUR, -30, @hienTai)),
(N'tb_6', N'nd_minh_anh', N'Hệ thống',  N'Xác minh SV', N'Xác minh sinh viên', N'Tài khoản sinh viên đã xác minh',      N'Chúc mừng Lê Minh Anh! Thẻ sinh viên ĐH Bách khoa của bạn đã được duyệt chính thức.',           N'Hồ sơ xác minh', N'#HS-241001',        N'',              N'',                           N'',            N'',             1, N'Trước đó',  N'3 ngày trước',   DATEADD(DAY, -3, @hienTai));

INSERT INTO dbo.LichSuTimKiem (MaNguoiDung, TuKhoa, TuKhoaKhongDau, ThoiGianTim) VALUES
(N'nd_minh_anh', N'Đồ dùng KTX Khu A',          N'do dung ktx khu a',          DATEADD(HOUR, -3, @hienTai)),
(N'nd_minh_anh', N'Máy tính Casio fx-580VN X',  N'may tinh casio fx-580vn x',  DATEADD(HOUR, -2, @hienTai)),
(N'nd_minh_anh', N'Giáo trình Giải tích 1',     N'giao trinh giai tich 1',     DATEADD(HOUR, -1, @hienTai));

INSERT INTO dbo.BaoCaoViPham (MaBaoCao, MaNguoiBaoCao, LoaiDoiTuong, MaDoiTuong, TieuDeDoiTuong, GiaHienThi, ThongTinNguoiBan, LyDoViPham, SoLuotBaoCao, TrangThai, NgayTao) VALUES
(N'bc_1', N'nd_van_hung',    N'Tin đăng', N'tin_baocao_1', N'Bán đề thi cuối kỳ môn Giải tích kèm lời giải', N'80.000đ',  N'Hoàng Nam (K66) • Cổng KTX', N'Cảnh báo: Vi phạm quy chế thi cử / học vụ trường',   3, N'Đang chờ xử lý', DATEADD(HOUR, -2, @hienTai)),
(N'bc_2', N'nd_phuong_uyen', N'Tin đăng', N'tin_baocao_2', N'Thuốc lá điện tử mini thơm phòng',              N'150.000đ', N'Hoàng Đạt (K68) • Ký túc xá',N'Cảnh báo: Hàng cấm trong khuôn viên nhà trường',      5, N'Đang chờ xử lý', DATEADD(HOUR, -3, @hienTai)),
(N'bc_3', N'nd_hai_dang',    N'Tin đăng', N'tin_baocao_3', N'Pass lại tài khoản xem phim dùng chung giá rẻ', N'30.000đ',  N'Thảo Vy (K67) • Thư viện',   N'Cảnh báo: Tin rác dịch vụ trực tuyến không hợp lệ',   2, N'Đang chờ xử lý', DATEADD(HOUR, -4, @hienTai));

INSERT INTO dbo.YeuCauHoTro (MaYeuCau, MaNguoiDung, LoaiHoTro, MaThamChieu, NoiDung, TrangThai, NgayTao) VALUES
(N'ht_1', N'nd_minh_anh', N'Khiếu nại tin đăng',  N'tin_cua_toi_3', N'Mình đã chụp lại ảnh rõ tem nguồn sạc đèn bàn tích điện, nhờ Ban Quản trị duyệt lại giúp.', N'Đang mở',  DATEADD(HOUR, -2, @hienTai)),
(N'ht_2', N'nd_minh_thao',N'Kháng nghị thẻ SV',   N'#HS-241089',    N'Em đã chụp lại mặt trước thẻ sinh viên ĐH SPKT dưới ánh sáng rõ nét hơn, nhờ Admin xem xét lại.', N'Đang mở',  DATEADD(HOUR, -1, @hienTai)),
(N'ht_3', N'nd_hoang_dat',N'Báo lỗi hệ thống',   NULL,             N'Gửi góp ý bổ sung bộ lọc theo giảng đường khu F tại ĐH Bách khoa.',                              N'Đã xử lý', DATEADD(DAY, -1, @hienTai));

-- Dữ liệu mẫu Cổng Quản trị Admin (khớp Room DB v2)
INSERT INTO dbo.NhatKyHoatDongAdmin (MaNhatKy, TenNguoiThucHien, VaiTroThucHien, LoaiHanhDong, LoaiDoiTuong, MaDoiTuong, TieuDeDoiTuong, GhiChuChiTiet, NgayThucHien) VALUES
(N'nk_1', N'Ban Quản Trị UniTrade', N'Siêu Quản Trị',  N'Duyệt tin đăng',          N'Tin đăng',   N'tin_giaitich_1',    N'Giáo trình Giải tích 1 & 2 ĐHBK',              N'Duyệt hiển thị lên sàn sau kiểm tra AI hợp lệ.',                       DATEADD(MINUTE, -15, @hienTai)),
(N'nk_2', N'Nguyễn Minh Tuấn',      N'CTV Duyệt Tin',   N'Yêu cầu sửa',             N'Combo',      N'combo_tan_sv_cntt', N'Combo 3 món tân sinh viên CNTT',               N'Yêu cầu chụp rõ tem mặt sau máy tính Casio fx-580VN X trước khi duyệt.', DATEADD(MINUTE, -42, @hienTai)),
(N'nk_3', N'Trần Thảo Vy',          N'CTV Duyệt Thẻ SV',N'Duyệt thẻ SV',            N'Sinh viên',  N'nd_minh_anh',       N'Lê Minh Anh (MSSV: 2113456)',                  N'Khớp thẻ sinh viên chính chủ ĐH Bách khoa, cấp tick xanh xác minh.',   DATEADD(HOUR, -2, @hienTai)),
(N'nk_4', N'Ban Quản Trị UniTrade', N'Siêu Quản Trị',  N'Gỡ vi phạm',              N'Báo cáo',    N'tin_cua_toi_6',     N'Tài liệu Photo Đề thi có đáp án Giải tích',    N'Gỡ bài đăng vi phạm quy chế học vụ & cộng 1 lần cảnh cáo người đăng.', DATEADD(HOUR, -4, @hienTai)),
(N'nk_5', N'Ban Quản Trị UniTrade', N'Siêu Quản Trị',  N'Thay đổi chính sách AI',  N'Hệ thống',   N'ai_policy',         N'Bật quét từ khóa & giá bất thường 1đ-999đ',    N'Đồng bộ cấu hình AI Auto-Moderation sang luồng đăng bài Sinh viên.',   DATEADD(HOUR, -6, @hienTai)),
(N'nk_6', N'Ban Quản Trị UniTrade', N'Siêu Quản Trị',  N'Cập nhật phân quyền',     N'Quản trị',   N'qtv_bk_1',          N'Nguyễn Minh Tuấn (CTV Duyệt Tin)',             N'Kích hoạt quyền duyệt tin đăng & thẻ SV tại ĐH Bách khoa – ĐHĐN.',     DATEADD(DAY, -1, @hienTai));

INSERT INTO dbo.MauLyDoKiemDuyet (MaMau, PhanLoai, TieuDeMau, NoiDungChiTiet, MucDo, SoLuotSuDung) VALUES
(N'mau_sua_1', N'Yêu cầu sửa tin',  N'Ảnh sản phẩm mờ hoặc thiếu góc chụp',          N'Ảnh đăng tải hiện bị mờ/thiếu góc chụp thực tế. Vui lòng chụp lại rõ nét tối thiểu 2 góc.',         N'Thấp',       14),
(N'mau_sua_2', N'Yêu cầu sửa tin',  N'Sai danh mục hoặc thiếu mô tả tình trạng',      N'Bài đăng chưa chọn đúng danh mục hoặc thiếu mô tả chi tiết tình trạng sử dụng (%).',                  N'Thấp',       9),
(N'mau_sua_3', N'Yêu cầu sửa tin',  N'Giá bán chưa rõ ràng / nghi vấn câu tương tác', N'Vui lòng cập nhật đúng giá thực tế (hoặc bật chế độ Tặng miễn phí 0đ nếu là đồ cho tặng).',          N'Trung bình', 6),
(N'mau_go_1',  N'Gỡ tin vi phạm',   N'Tài liệu thi cử / đề thi cấm lưu hành',        N'Nội dung liên quan đến đề thi, phao thi hoặc tài liệu mật vi phạm quy chế học vụ nhà trường.',        N'Cao',        5),
(N'mau_go_2',  N'Gỡ tin vi phạm',   N'Hàng cấm KTX / Vape, Pod, đồ uống có cồn',     N'Mặt hàng thuộc danh mục cấm mua bán trao đổi trong khuôn viên Đại học và Ký túc xá.',                 N'Cao',        4),
(N'mau_go_3',  N'Gỡ tin vi phạm',   N'Hàng giả / Replica 1:1 / Spam dịch vụ',        N'Sản phẩm bị phản ánh là hàng nhái, kém chất lượng hoặc bài đăng spam dịch vụ ngoài sinh viên.',       N'Trung bình', 3),
(N'mau_the_1', N'Từ chối thẻ SV',   N'Ảnh thẻ SV mờ, lóa sáng không đọc được MSSV',  N'Ảnh chụp thẻ sinh viên bị lóa hoặc mờ số MSSV. Vui lòng chụp lại dưới ánh sáng rõ nét.',             N'Thấp',       11),
(N'mau_the_2', N'Từ chối thẻ SV',   N'Họ tên hoặc MSSV chưa khớp email trường',      N'Thông tin MSSV nhập vào không trùng khớp với họ tên trên ảnh thẻ sinh viên tải lên.',                 N'Trung bình', 4);

INSERT INTO dbo.PhanQuyenQuanTri (MaQuanTriVien, MaNguoiDung, HoTen, EmailTruong, MaSinhVien, TenCoSo, ChucDanh, QuyenDuyetTin, QuyenDuyetTheSv, QuyenGoViPham, QuyenCauHinhAi, DangHoatDong, NgayCapNhat) VALUES
(N'qtv_sieu_1', N'nd_quan_tri',  N'Ban Quản Trị UniTrade (Lê Văn Hải)', N'admin@ute.udn.vn',  N'2415053122316', N'ĐH Sư phạm Kỹ thuật (UTE)',     N'Siêu Quản Trị',    1, 1, 1, 1, 1, @hienTai),
(N'qtv_bk_1',   N'nd_quoc_huy',  N'Nguyễn Minh Tuấn',                   N'tuan.bk@dut.udn.vn',N'102210142',     N'ĐH Bách khoa – ĐH Đà Nẵng',     N'CTV Duyệt Tin',    1, 1, 0, 0, 1, DATEADD(HOUR, -12, @hienTai)),
(N'qtv_kt_1',   N'nd_thao_vy',   N'Trần Thảo Vy',                       N'vy.kt@due.udn.vn',  N'24112140118',   N'ĐH Kinh tế – ĐH Đà Nẵng (DUE)', N'CTV Duyệt Thẻ SV', 0, 1, 0, 0, 1, DATEADD(DAY, -1, @hienTai)),
(N'qtv_ktx_1',  N'nd_hoang_dat', N'Phạm Hoàng Đạt',                     N'dat.vku@vku.udn.vn',N'24IT089',       N'KTX Khu A & VKU',               N'CTV Hỗ Trợ',       1, 0, 1, 0, 0, DATEADD(DAY, -2, @hienTai));

INSERT INTO dbo.CauHinhChinhSachHeThong (MaCauHinh, TenChinhSach, GiaTriBat, MoTaChiTiet, CapNhatBoi, NgayCapNhat) VALUES
(N'cs_ai_tukhoa',   N'Quét từ khóa vi phạm & hàng cấm',        1, N'Tự động gắn cờ các tin chứa 22 từ khóa cấm: đề thi, phao thi, vape, pod, replica 1:1, key lậu...', N'Ban Quản Trị UniTrade', @hienTai),
(N'cs_ai_giabatthuong', N'Gắn cờ giá bất thường (1đ - 999đ)',  1, N'Chặn tin rao giá tượng trưng dưới 1.000đ (trừ 0đ cho tặng) để câu tương tác.',                    N'Ban Quản Trị UniTrade', @hienTai),
(N'cs_batbuocduyet',N'Bắt buộc Admin duyệt trước khi lên sàn', 1, N'Khi bật: mọi tin đăng & combo mới phải qua hàng đợi duyệt của Ban Quản trị.',                      N'Ban Quản Trị UniTrade', @hienTai);
GO

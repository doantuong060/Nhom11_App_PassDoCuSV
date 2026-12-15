using System.Data;
using System.Security.Cryptography;
using System.Text;
using AppPassDoCuSinhVien_API.Models;
using Microsoft.Data.SqlClient;

namespace AppPassDoCuSinhVien_API.Data;

public class SqlDbHelper
{
    private readonly string _connectionString;

    private static readonly Dictionary<string, string> UserIdMap = new(StringComparer.OrdinalIgnoreCase)
    {
        ["u_minhanh"] = "nd_minh_anh",
        ["u_hoangnam"] = "nd_hoang_nam",
        ["u_vanhung"] = "nd_van_hung",
        ["u_thaovy"] = "nd_thao_vy",
        ["u_minhthao"] = "nd_minh_thao",
        ["u_haidang"] = "nd_hai_dang",
        ["u_phuonguyen"] = "nd_phuong_uyen",
        ["u_quochuy"] = "nd_quoc_huy",
        ["u_hoangdat"] = "nd_hoang_dat",
        ["u_lananh"] = "nd_lan_anh",
        ["u_admin"] = "nd_quan_tri"
    };

    private static readonly Dictionary<string, string> CampusMap = new(StringComparer.OrdinalIgnoreCase)
    {
        ["campus_all"] = "coso_tatca",
        ["campus_bk"] = "coso_bk",
        ["campus_ktx"] = "coso_ktx",
        ["campus_ute"] = "coso_spkt",
        ["campus_vku"] = "coso_vku",
        ["campus_due"] = "coso_kt"
    };

    private static readonly Dictionary<string, string> CategoryMap = new(StringComparer.OrdinalIgnoreCase)
    {
        ["all"] = "dm_tatca",
        ["books"] = "dm_sach",
        ["tools"] = "dm_dungcu",
        ["electronics"] = "dm_dientu",
        ["dorm"] = "dm_phongtro",
        ["fashion"] = "dm_dongphuc",
        ["vehicles"] = "dm_xedap"
    };

    private static readonly Dictionary<string, string> ListingIdMap = new(StringComparer.OrdinalIgnoreCase)
    {
        ["my_1"] = "tin_cua_toi_1",
        ["my_2"] = "tin_cua_toi_2",
        ["my_3"] = "tin_cua_toi_3",
        ["my_4"] = "tin_cua_toi_4",
        ["my_5"] = "tin_cua_toi_5",
        ["my_6"] = "tin_cua_toi_6",
        ["combo_active_1"] = "combo_goc_hoc_tap",
        ["combo_rev_2"] = "combo_tan_sv_cntt",
        ["combo_sold_3"] = "combo_giai_tich_da_ban",
        ["combo_admin_1"] = "combo_cho_duyet_1",
        ["p1"] = "tin_giaitich_1",
        ["casio1"] = "tin_casio_1",
        ["casio2"] = "tin_casio_2",
        ["casio3"] = "tin_casio_3",
        ["casio4"] = "tin_casio_4",
        ["casio5"] = "tin_casio_5",
        ["casio6"] = "tin_casio_6"
    };

    public static string MapMaTinDang(string? listingId)
    {
        var raw = Trunc(listingId, 50);
        return ListingIdMap.TryGetValue(raw, out var mapped) ? mapped : raw;
    }

    public SqlDbHelper(IConfiguration configuration)
    {
        _connectionString = configuration.GetConnectionString("DefaultConnection")
            ?? throw new InvalidOperationException("Chưa cấu hình DefaultConnection.");
    }

    public SqlConnection CreateConnection() => new(_connectionString);

    public async Task<bool> TestConnectionAsync()
    {
        using var conn = CreateConnection();
        await conn.OpenAsync();
        using var cmd = new SqlCommand("SELECT COUNT(*) FROM dbo.TinDangSanPham", conn);
        await cmd.ExecuteScalarAsync();
        return true;
    }

    public static string MapCoSo(string? campusId)
    {
        if (string.IsNullOrWhiteSpace(campusId)) return "coso_bk";
        return CampusMap.TryGetValue(campusId.Trim(), out var mapped) ? mapped : "coso_bk";
    }

    public static string MapDanhMuc(string? categoryId)
    {
        if (string.IsNullOrWhiteSpace(categoryId)) return "dm_sach";
        return CategoryMap.TryGetValue(categoryId.Trim(), out var mapped) ? mapped : "dm_sach";
    }

    public static string MapTrangThai(string? status) => (status ?? "").Trim().ToUpperInvariant() switch
    {
        "ACTIVE" => "Đang bán",
        "PENDING" => "Chờ duyệt",
        "REVISION" => "Cần sửa",
        "SOLD" => "Đã bán",
        "GIVEN" => "Đã tặng",
        "REMOVED" => "Đã gỡ",
        "DRAFT" => "Bản nháp",
        _ => string.IsNullOrWhiteSpace(status) ? "Chờ duyệt" : Trunc(status, 50)
    };

    public static string MapLoaiTin(string? listingType) =>
        string.Equals(listingType, "COMBO", StringComparison.OrdinalIgnoreCase) ? "Combo" : "Đơn lẻ";

    private static string Trunc(string? val, int maxLen)
    {
        var s = (val ?? "").Trim();
        return s.Length <= maxLen ? s : s[..maxLen];
    }

    private static string Sha256Hex(string raw)
    {
        var bytes = SHA256.HashData(Encoding.UTF8.GetBytes(raw));
        return Convert.ToHexString(bytes).ToLowerInvariant();
    }

    public async Task<string> ResolveAndEnsureNguoiDungAsync(
        SqlConnection conn,
        string? rawSellerId,
        UserSyncDto? seller)
    {
        var rawId = (rawSellerId ?? seller?.Id ?? "").Trim();
        if (UserIdMap.TryGetValue(rawId, out var mappedKnown))
        {
            using var chkKnown = new SqlCommand(
                "SELECT TOP 1 MaNguoiDung FROM dbo.NguoiDung WHERE MaNguoiDung = @id", conn);
            chkKnown.Parameters.AddWithValue("@id", mappedKnown);
            var foundKnown = await chkKnown.ExecuteScalarAsync();
            if (foundKnown != null && foundKnown != DBNull.Value)
                return mappedKnown;
        }

        var email = Trunc(seller?.Email, 150);
        if (!string.IsNullOrWhiteSpace(rawId) || !string.IsNullOrWhiteSpace(email))
        {
            using var chkCmd = new SqlCommand(
                "SELECT TOP 1 MaNguoiDung FROM dbo.NguoiDung WHERE (@id <> '' AND MaNguoiDung = @id) OR (@email <> '' AND Email = @email)",
                conn);
            chkCmd.Parameters.AddWithValue("@id", Trunc(rawId, 50));
            chkCmd.Parameters.AddWithValue("@email", email);
            var existing = await chkCmd.ExecuteScalarAsync();
            if (existing != null && existing != DBNull.Value)
                return existing.ToString()!;
        }

        // Tự động tạo dòng NguoiDung mới để không lỗi khóa ngoại khi sinh viên mới đăng bài
        var newMaNd = string.IsNullOrWhiteSpace(rawId) ? $"nd_{DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()}" : Trunc(rawId, 50);
        var finalEmail = string.IsNullOrWhiteSpace(email) ? $"{newMaNd}@student.udn.vn" : email;
        var fullName = string.IsNullOrWhiteSpace(seller?.FullName) ? "Sinh viên UniTrade" : Trunc(seller.FullName, 150);
        var nickname = string.IsNullOrWhiteSpace(seller?.Nickname) ? fullName : Trunc(seller.Nickname, 100);
        var maSv = string.IsNullOrWhiteSpace(seller?.StudentId) ? "2415050000" : Trunc(seller.StudentId, 50);
        var uni = string.IsNullOrWhiteSpace(seller?.University) ? "Đại học Đà Nẵng" : Trunc(seller.University, 250);
        var maCoSo = MapCoSo(seller?.CampusId);
        var faculty = string.IsNullOrWhiteSpace(seller?.Faculty) ? "Công nghệ thông tin" : Trunc(seller.Faculty, 200);
        var batch = string.IsNullOrWhiteSpace(seller?.Batch) ? "K68" : Trunc(seller.Batch, 100);
        var bio = string.IsNullOrWhiteSpace(seller?.Bio) ? "Thành viên UniTrade Campus" : seller.Bio;
        var addr = string.IsNullOrWhiteSpace(seller?.PreferredAddress) ? "Đà Nẵng" : Trunc(seller.PreferredAddress, 250);
        var phone = string.IsNullOrWhiteSpace(seller?.Phone) ? "0905000000" : Trunc(seller.Phone, 30);
        var avatar = string.IsNullOrWhiteSpace(seller?.AvatarResName) ? "anh_dai_dien_minh_anh" : Trunc(seller.AvatarResName, 150);
        var verStatus = (seller?.VerificationStatus ?? "").ToUpperInvariant() switch
        {
            "VERIFIED" => "Đã xác minh",
            "REJECTED" => "Từ chối",
            _ => "Chờ duyệt"
        };

        const string insertUserSql = @"
            INSERT INTO dbo.NguoiDung (
                MaNguoiDung, Email, MatKhauMaHoa, HoTen, BietDanh, MaSinhVien, TruongDaiHoc,
                MaCoSo, KhoaVien, KhoaHoc, TieuSu, DiaChiUuTien, SoDienThoai, AnhDaiDien,
                DuongDanAnhDaiDien, TrangThaiXacMinh, LaQuanTriVien
            ) VALUES (
                @id, @email, @pwd, @hoten, @bietdanh, @masv, @truong,
                @coso, @khoa, @khoahoc, @tieusu, @diachi, @sdt, @anh,
                @duongdan, @ttxm, @laAdmin
            )";
        using var insCmd = new SqlCommand(insertUserSql, conn);
        insCmd.Parameters.AddWithValue("@id", newMaNd);
        insCmd.Parameters.AddWithValue("@email", finalEmail);
        insCmd.Parameters.AddWithValue("@pwd", Sha256Hex("MatKhauBaoMat"));
        insCmd.Parameters.AddWithValue("@hoten", fullName);
        insCmd.Parameters.AddWithValue("@bietdanh", nickname);
        insCmd.Parameters.AddWithValue("@masv", maSv);
        insCmd.Parameters.AddWithValue("@truong", uni);
        insCmd.Parameters.AddWithValue("@coso", maCoSo);
        insCmd.Parameters.AddWithValue("@khoa", faculty);
        insCmd.Parameters.AddWithValue("@khoahoc", batch);
        insCmd.Parameters.AddWithValue("@tieusu", bio);
        insCmd.Parameters.AddWithValue("@diachi", addr);
        insCmd.Parameters.AddWithValue("@sdt", phone);
        insCmd.Parameters.AddWithValue("@anh", avatar);
        insCmd.Parameters.AddWithValue("@duongdan", (object?)TruncNullable(seller?.AvatarUri, 400) ?? DBNull.Value);
        insCmd.Parameters.AddWithValue("@ttxm", verStatus);
        insCmd.Parameters.AddWithValue("@laAdmin", seller?.IsAdmin ?? false);
        await insCmd.ExecuteNonQueryAsync();
        return newMaNd;
    }

    private static string? TruncNullable(string? val, int maxLen) =>
        string.IsNullOrWhiteSpace(val) ? null : Trunc(val, maxLen);

    public async Task<object> UpsertListingAsync(ListingSyncRequest req)
    {
        if (string.IsNullOrWhiteSpace(req.Id))
            req.Id = $"post_{DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()}";

        using var conn = CreateConnection();
        await conn.OpenAsync();

        var maNguoiBan = await ResolveAndEnsureNguoiDungAsync(conn, req.SellerId, req.Seller);
        var maTin = MapMaTinDang(req.Id);
        var maDanhMuc = MapDanhMuc(req.CategoryId);
        var maCoSo = MapCoSo(req.CampusId);
        var loaiTin = MapLoaiTin(req.ListingType);
        var trangThai = MapTrangThai(req.Status);
        var ngayDang = req.CreatedAtMillis > 0
            ? DateTimeOffset.FromUnixTimeMilliseconds(req.CreatedAtMillis).LocalDateTime
            : DateTime.Now;

        const string upsertSql = @"
            IF EXISTS (SELECT 1 FROM dbo.TinDangSanPham WHERE MaTinDang = @MaTinDang)
            BEGIN
                UPDATE dbo.TinDangSanPham SET
                    MaDanhMuc = @MaDanhMuc,
                    MaCoSo = @MaCoSo,
                    TenDiemHen = @TenDiemHen,
                    LoaiTinDang = @LoaiTinDang,
                    TieuDe = @TieuDe,
                    TieuDeKhongDau = @TieuDeKhongDau,
                    MoTa = @MoTa,
                    TinhTrang = @TinhTrang,
                    GiaBan = @GiaBan,
                    GiaGoc = @GiaGoc,
                    PhanTramGiam = @PhanTramGiam,
                    LaDoTangMienPhi = @LaDoTangMienPhi,
                    TrangThai = @TrangThai,
                    GhiChuChinhSua = @GhiChuChinhSua,
                    BiAiCanhBao = @BiAiCanhBao,
                    LyDoAiCanhBao = @LyDoAiCanhBao,
                    CacDiemHen = @CacDiemHen,
                    KhungGioRanh = @KhungGioRanh,
                    AnhChinh = @AnhChinh,
                    DuongDanAnhChinh = @DuongDanAnhChinh,
                    DanhSachAnh = @DanhSachAnh,
                    ThongSoChiTiet = @ThongSoChiTiet,
                    NhanThoiGian = @NhanThoiGian
                WHERE MaTinDang = @MaTinDang;
            END
            ELSE
            BEGIN
                INSERT INTO dbo.TinDangSanPham (
                    MaTinDang, MaNguoiBan, MaDanhMuc, MaCoSo, TenDiemHen, LoaiTinDang,
                    TieuDe, TieuDeKhongDau, MoTa, TinhTrang, GiaBan, GiaGoc, PhanTramGiam,
                    LaDoTangMienPhi, TrangThai, GhiChuChinhSua, BiAiCanhBao, LyDoAiCanhBao,
                    LuotXem, LuotLuu, CacDiemHen, KhungGioRanh, AnhChinh, DuongDanAnhChinh,
                    DanhSachAnh, ThongSoChiTiet, NgayDang, NhanThoiGian
                ) VALUES (
                    @MaTinDang, @MaNguoiBan, @MaDanhMuc, @MaCoSo, @TenDiemHen, @LoaiTinDang,
                    @TieuDe, @TieuDeKhongDau, @MoTa, @TinhTrang, @GiaBan, @GiaGoc, @PhanTramGiam,
                    @LaDoTangMienPhi, @TrangThai, @GhiChuChinhSua, @BiAiCanhBao, @LyDoAiCanhBao,
                    @LuotXem, @LuotLuu, @CacDiemHen, @KhungGioRanh, @AnhChinh, @DuongDanAnhChinh,
                    @DanhSachAnh, @ThongSoChiTiet, @NgayDang, @NhanThoiGian
                );
            END";

        using (var cmd = new SqlCommand(upsertSql, conn))
        {
            cmd.Parameters.AddWithValue("@MaTinDang", maTin);
            cmd.Parameters.AddWithValue("@MaNguoiBan", maNguoiBan);
            cmd.Parameters.AddWithValue("@MaDanhMuc", maDanhMuc);
            cmd.Parameters.AddWithValue("@MaCoSo", maCoSo);
            cmd.Parameters.AddWithValue("@TenDiemHen", Trunc(string.IsNullOrWhiteSpace(req.HubName) ? "Sảnh Thư viện" : req.HubName, 200));
            cmd.Parameters.AddWithValue("@LoaiTinDang", loaiTin);
            cmd.Parameters.AddWithValue("@TieuDe", Trunc(req.Title, 300));
            cmd.Parameters.AddWithValue("@TieuDeKhongDau", Trunc(string.IsNullOrWhiteSpace(req.NormalizedTitle) ? req.Title : req.NormalizedTitle, 300));
            cmd.Parameters.AddWithValue("@MoTa", req.Description ?? "");
            cmd.Parameters.AddWithValue("@TinhTrang", Trunc(string.IsNullOrWhiteSpace(req.Condition) ? "Tốt" : req.Condition, 50));
            cmd.Parameters.AddWithValue("@GiaBan", req.Price);
            cmd.Parameters.AddWithValue("@GiaGoc", (object?)req.OriginalPrice ?? DBNull.Value);
            cmd.Parameters.AddWithValue("@PhanTramGiam", (object?)req.DiscountPercent ?? DBNull.Value);
            cmd.Parameters.AddWithValue("@LaDoTangMienPhi", req.IsFree);
            cmd.Parameters.AddWithValue("@TrangThai", trangThai);
            cmd.Parameters.AddWithValue("@GhiChuChinhSua", (object?)TruncNullable(req.RevisionNote, 500) ?? DBNull.Value);
            cmd.Parameters.AddWithValue("@BiAiCanhBao", req.AiFlagged);
            cmd.Parameters.AddWithValue("@LyDoAiCanhBao", (object?)TruncNullable(req.AiFlagReason, 500) ?? DBNull.Value);
            cmd.Parameters.AddWithValue("@LuotXem", req.ViewCount);
            cmd.Parameters.AddWithValue("@LuotLuu", req.SaveCount);
            cmd.Parameters.AddWithValue("@CacDiemHen", Trunc(req.MeetingSpotsCsv, 500));
            cmd.Parameters.AddWithValue("@KhungGioRanh", Trunc(req.AvailableTimesCsv, 500));
            cmd.Parameters.AddWithValue("@AnhChinh", Trunc(string.IsNullOrWhiteSpace(req.PrimaryImageResName) ? "img_product_giai_tich" : req.PrimaryImageResName, 150));
            cmd.Parameters.AddWithValue("@DuongDanAnhChinh", (object?)TruncNullable(req.PrimaryImageUri, 400) ?? DBNull.Value);
            cmd.Parameters.AddWithValue("@DanhSachAnh", req.GalleryImagesCsv ?? "");
            cmd.Parameters.AddWithValue("@ThongSoChiTiet", req.SpecsText ?? "");
            cmd.Parameters.AddWithValue("@NgayDang", ngayDang);
            cmd.Parameters.AddWithValue("@NhanThoiGian", Trunc(string.IsNullOrWhiteSpace(req.TimeAgoLabel) ? "Vừa đăng" : req.TimeAgoLabel, 60));
            await cmd.ExecuteNonQueryAsync();
        }

        if (req.ComboItems.Count > 0)
        {
            using var delItems = new SqlCommand("DELETE FROM dbo.ChiTietCombo WHERE MaTinCombo = @id", conn);
            delItems.Parameters.AddWithValue("@id", maTin);
            await delItems.ExecuteNonQueryAsync();

            const string itemSql = @"
                INSERT INTO dbo.ChiTietCombo (MaTinCombo, TenMonDo, TinhTrangMon, TenAnh, DuongDanAnh, GiaUocTinh, ThuTuSapXep)
                VALUES (@MaTinCombo, @TenMonDo, @TinhTrangMon, @TenAnh, @DuongDanAnh, @GiaUocTinh, @ThuTuSapXep)";
            for (int i = 0; i < req.ComboItems.Count; i++)
            {
                var it = req.ComboItems[i];
                using var itemCmd = new SqlCommand(itemSql, conn);
                itemCmd.Parameters.AddWithValue("@MaTinCombo", maTin);
                itemCmd.Parameters.AddWithValue("@TenMonDo", Trunc(it.ItemTitle, 250));
                itemCmd.Parameters.AddWithValue("@TinhTrangMon", Trunc(string.IsNullOrWhiteSpace(it.ItemCondition) ? "Tốt" : it.ItemCondition, 50));
                itemCmd.Parameters.AddWithValue("@TenAnh", Trunc(string.IsNullOrWhiteSpace(it.ImageResName) ? "img_product_giai_tich" : it.ImageResName, 150));
                itemCmd.Parameters.AddWithValue("@DuongDanAnh", (object?)TruncNullable(it.ImageUri, 400) ?? DBNull.Value);
                itemCmd.Parameters.AddWithValue("@GiaUocTinh", it.EstimatedPrice);
                itemCmd.Parameters.AddWithValue("@ThuTuSapXep", it.SortOrder > 0 ? it.SortOrder : i);
                await itemCmd.ExecuteNonQueryAsync();
            }
        }

        if (req.WriteNotification)
        {
            var notiId = Trunc($"tb_{maTin}", 50);
            const string notiSql = @"
                IF NOT EXISTS (SELECT 1 FROM dbo.ThongBao WHERE MaThongBao = @MaThongBao)
                INSERT INTO dbo.ThongBao (
                    MaThongBao, MaNguoiDung, NhomThongBao, LoaiThongBao, NhanPhanLoai,
                    TieuDe, NoiDung, LoaiThamChieu, MaThamChieu, ThongTinPhu1, MocThoiGian, NhanThoiGian
                ) VALUES (
                    @MaThongBao, @MaNguoiDung, N'TIN_DANG', @LoaiTb, @Nhan,
                    @TieuDe, @NoiDung, N'TIN_DANG', @MaTin, @Phu1, N'Hôm nay', N'Vừa xong'
                )";
            using var notiCmd = new SqlCommand(notiSql, conn);
            var isActive = trangThai == "Đang bán";
            notiCmd.Parameters.AddWithValue("@MaThongBao", notiId);
            notiCmd.Parameters.AddWithValue("@MaNguoiDung", maNguoiBan);
            notiCmd.Parameters.AddWithValue("@LoaiTb", isActive ? "DA_DUYET" : "CHO_DUYET");
            notiCmd.Parameters.AddWithValue("@Nhan", isActive ? "Đã lên sàn" : "Đang kiểm duyệt");
            notiCmd.Parameters.AddWithValue("@TieuDe", Trunc(isActive ? $"Tin \"{req.Title}\" đã lên sàn Campus!" : $"Đã gửi tin \"{req.Title}\" chờ duyệt", 250));
            notiCmd.Parameters.AddWithValue("@NoiDung", $"Đồng bộ trực tiếp từ ứng dụng Android vào SQL Server ({trangThai}).");
            notiCmd.Parameters.AddWithValue("@MaTin", maTin);
            notiCmd.Parameters.AddWithValue("@Phu1", trangThai);
            await notiCmd.ExecuteNonQueryAsync();
        }

        return new
        {
            ok = true,
            maTinDang = maTin,
            maNguoiBan,
            loaiTinDang = loaiTin,
            trangThai,
            database = "dbPassDoCuSinhVien"
        };
    }

    public async Task<bool> UpdateStatusAsync(string listingId, StatusUpdateRequest req)
    {
        var maTin = MapMaTinDang(listingId);
        var trangThai = MapTrangThai(req.Status);

        using var conn = CreateConnection();
        await conn.OpenAsync();

        const string sql = @"
            UPDATE dbo.TinDangSanPham
            SET TrangThai = @tt,
                GhiChuChinhSua = COALESCE(@note, GhiChuChinhSua),
                BiAiCanhBao = CASE WHEN @clearAi = 1 THEN 0 ELSE BiAiCanhBao END
            WHERE MaTinDang = @id";
        using var cmd = new SqlCommand(sql, conn);
        cmd.Parameters.AddWithValue("@tt", trangThai);
        cmd.Parameters.AddWithValue("@note", (object?)TruncNullable(req.Note, 500) ?? DBNull.Value);
        cmd.Parameters.AddWithValue("@clearAi", trangThai == "Đang bán" ? 1 : 0);
        cmd.Parameters.AddWithValue("@id", maTin);
        var affected = await cmd.ExecuteNonQueryAsync();

        if (req.ByAdmin && affected > 0)
        {
            const string logSql = @"
                INSERT INTO dbo.NhatKyHoatDongAdmin (
                    MaNhatKy, TenNguoiThucHien, VaiTroThucHien, LoaiHanhDong,
                    LoaiDoiTuong, MaDoiTuong, TieuDeDoiTuong, GhiChuChiTiet
                ) VALUES (
                    @id, N'Lê Văn Hải', N'Quản trị viên', @action,
                    @objType, @objId, @title, @detail
                )";
            using var logCmd = new SqlCommand(logSql, conn);
            logCmd.Parameters.AddWithValue("@id", Trunc($"nk_{DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()}", 60));
            logCmd.Parameters.AddWithValue("@action", Trunc($"DUYET_{req.Status}", 80));
            logCmd.Parameters.AddWithValue("@objType", Trunc(req.ListingType ?? "TIN_DANG", 60));
            logCmd.Parameters.AddWithValue("@objId", maTin);
            logCmd.Parameters.AddWithValue("@title", Trunc(req.ListingTitle ?? maTin, 250));
            logCmd.Parameters.AddWithValue("@detail", Trunc(req.Note ?? $"Cập nhật trạng thái: {trangThai}", 500));
            await logCmd.ExecuteNonQueryAsync();
        }

        return affected > 0;
    }

    public async Task<bool> DeleteListingAsync(string listingId)
    {
        using var conn = CreateConnection();
        await conn.OpenAsync();
        using var cmd = new SqlCommand("DELETE FROM dbo.TinDangSanPham WHERE MaTinDang = @id", conn);
        cmd.Parameters.AddWithValue("@id", MapMaTinDang(listingId));
        return await cmd.ExecuteNonQueryAsync() > 0;
    }

    public async Task<List<Dictionary<string, object?>>> GetLatestListingsAsync(int top = 100)
    {
        using var conn = CreateConnection();
        await conn.OpenAsync();
        using var cmd = new SqlCommand($@"
            SELECT TOP ({Math.Clamp(top, 1, 500)})
                td.MaTinDang, td.MaNguoiBan, nd.HoTen AS TenNguoiBan, nd.Email,
                td.MaDanhMuc, td.MaCoSo, td.TenDiemHen, td.LoaiTinDang,
                td.TieuDe, td.TinhTrang, td.GiaBan, td.TrangThai,
                td.NgayDang, td.NhanThoiGian
            FROM dbo.TinDangSanPham td
            LEFT JOIN dbo.NguoiDung nd ON td.MaNguoiBan = nd.MaNguoiDung
            ORDER BY td.NgayDang DESC", conn);
        using var reader = await cmd.ExecuteReaderAsync();
        var list = new List<Dictionary<string, object?>>();
        while (await reader.ReadAsync())
        {
            var row = new Dictionary<string, object?>();
            for (int i = 0; i < reader.FieldCount; i++)
                row[reader.GetName(i)] = reader.IsDBNull(i) ? null : reader.GetValue(i);
            list.Add(row);
        }
        return list;
    }
}

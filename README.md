# UniTrade Campus — Ứng dụng Pass Đồ Cũ Sinh Viên (Nhóm 11)

Hệ thống trao đổi, mua bán đồ cũ nội bộ dành cho sinh viên các trường Đại học khu vực Đà Nẵng (ĐH Bách khoa, ĐH SP Kỹ thuật - UTE, KTX Khu A/B, VKU, DUE), bao gồm:
- **Phân hệ Sinh viên (`app/.../ui/*`)**: Đăng nhập / Đăng ký, xác minh thẻ sinh viên (Camera/Thư viện), tìm kiếm & lọc theo cơ sở/danh mục, đăng tin đơn lẻ, tạo Combo từ 2 món trở lên, đăng nhu cầu tìm mua, chat 1-1 & đặt lịch hẹn giao dịch, đánh giá uy tín, trợ lý hỏi đáp AI.
- **Phân hệ Quản trị viên (`app/.../ui/admin/*`)**: Dashboard thống kê tổng quan, kiểm duyệt bài đăng đơn lẻ / combo / nhu cầu tìm mua, duyệt hồ sơ thẻ sinh viên, xử lý báo cáo vi phạm & khiếu nại, cấu hình quy tắc kiểm duyệt & nhật ký Admin.
- **Cơ sở dữ liệu SQL Server (`database/dbPassDoCuSinhVien.sql`)**: Gồm 28 bảng chuẩn tiếng Việt và dữ liệu mẫu hoàn chỉnh.
- **Web API đồng bộ SQL Server (`AppPassDoCuSinhVien_API/`)**: Dịch vụ RESTful API (.NET 10) giúp thao tác đăng bài, tạo combo, sửa/xóa, duyệt bài trên app Android đồng bộ trực tiếp xuống SQL Server (`dbo.TinDangSanPham`, `dbo.ChiTietCombo`, `dbo.NguoiDung`, `dbo.ThongBao`, `dbo.NhatKyHoatDongAdmin`).

---

## 1. Cấu trúc thư mục hệ thống

```text
AppPassDoCuSinhVien_Nhom11/
├── app/                              # Mã nguồn Android (Kotlin, XML, Room SQLite)
│   └── src/main/java/.../
│       ├── data/                     # Room DB (unitrade_campus.db), Repository, API Sync
│       ├── ui/auth/                  # Đăng nhập, Đăng ký, Quên MK, Xác minh sinh viên
│       ├── ui/home/, search/, post/  # Trang chủ, Tìm kiếm, Đăng bài đơn lẻ
│       ├── ui/combo/, demand/        # Tạo Combo (>= 2 món), Đăng nhu cầu mua
│       ├── ui/chat/, listings/, ...  # Nhắn tin, Quản lý bài đăng, Hồ sơ cá nhân
│       └── ui/admin/                 # Giao diện & nghiệp vụ Quản trị viên (Admin)
├── AppPassDoCuSinhVien_API/          # Web API .NET 10 kết nối Android <-> SQL Server
├── database/
│   └── dbPassDoCuSinhVien.sql        # Script khởi tạo toàn bộ CSDL & dữ liệu mẫu SQL Server
├── figma/                            # Tài liệu thiết kế màn hình Figma Admin
├── Chay_API_KetNoi_SQL.bat           # File chạy nhanh Web API & mở cổng ADB 5090
├── build.gradle.kts                  # Cấu hình Gradle project
└── README.md                         # Hướng dẫn cài đặt & sử dụng hệ thống
```

---

## 2. Yêu cầu môi trường cài đặt

- **Android Studio** (JDK 11+, Android Gradle Plugin / Kotlin, Android Emulator SDK 24–37).
- **SQL Server** (ví dụ `.\MSSQLSERVER02`) + **SQL Server Management Studio (SSMS)**.
- **.NET 10 SDK** *(nếu muốn chạy kèm Web API đồng bộ dữ liệu sang SQL Server)*.

---

## 3. Hướng dẫn cài đặt & chạy từng bước

### Bước 1: Khởi tạo Cơ sở dữ liệu SQL Server
1. Mở **SSMS**, kết nối vào SQL Server (mặc định đang cấu hình `.\MSSQLSERVER02`).
2. Mở file `database/dbPassDoCuSinhVien.sql` và nhấn **Execute (`F5`)**.
3. Kiểm tra thấy database **`dbPassDoCuSinhVien`** đã được tạo cùng đầy đủ các bảng (`NguoiDung`, `TinDangSanPham`, `ChiTietCombo`, `HoSoXacMinhSinhVien`, `NhuCauTimMua`, `CuocTroChuyen`, `TinNhan`, `NhatKyHoatDongAdmin`, ...).

### Bước 2: Chạy Web API trung gian (tùy chọn để đồng bộ realtime sang SSMS)
- Nếu máy dùng SQL Server instance khác `.\MSSQLSERVER02`, cập nhật chuỗi kết nối trong `AppPassDoCuSinhVien_API/appsettings.json`.
- Chạy nhanh bằng cách nhấp đúp file **`Chay_API_KetNoi_SQL.bat`** (hoặc chạy `dotnet run` trong thư mục `AppPassDoCuSinhVien_API`).
- Kiểm tra API tại `http://localhost:5090/swagger`.
*(Lưu ý: Nếu không bật API, ứng dụng Android vẫn hoạt động độc lập ổn định trên Room SQLite cục bộ `unitrade_campus.db`).*

### Bước 3: Mở & Chạy App Android
1. Mở **Android Studio** → **Open** → chọn thư mục **`AppPassDoCuSinhVien_Nhom11`**.
2. Chờ Gradle Sync hoàn tất → chọn thiết bị **Android Emulator** (API 24 trở lên) → nhấn **Run (`Shift + F10`)**.
3. Nếu vừa bật Emulator sau khi chạy API, chạy lệnh `adb reverse tcp:5090 tcp:5090` (hoặc chạy lại `Chay_API_KetNoi_SQL.bat`) để máy ảo kết nối ổn định tới API cổng `5090`.

---

## 4. Tài khoản đăng nhập kiểm thử

- **Tài khoản Sinh viên mẫu:**
  - Email: `minhanh@truong.udn.vn`
  - Mật khẩu: `MatKhauBaoMat`
  - *(Hoặc nhấn **Đăng ký ngay** để tạo tài khoản sinh viên mới trên hệ thống).*
- **Tài khoản Quản trị viên (Admin):**
  - Tên đăng nhập / Email: `admin` hoặc `admin@ute.udn.vn`
  - Mật khẩu: `Admin@123`
  - Sau khi đăng nhập sẽ tự động vào giao diện **Admin Dashboard** (`AdminDashboardActivity`).

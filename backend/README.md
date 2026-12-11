# SportPark Backend

REST API cho SportPark (Spring Boot 3, Java 21, PostgreSQL, Flyway).
**Trạng thái: Phần 1 (nền tảng) và Phần 2 (xác thực, phân quyền, gồm cả giao diện đăng nhập/hồ sơ) đã xong.** Các API dữ liệu (công viên, hoạt động, nhóm...) nằm ở Phần 3 trở đi.

> Đặt thư mục này vào repo SportPark: `SportPark/backend/` (cạnh `SportPark/src/` của frontend).

## Chạy nhanh

Yêu cầu: Docker, JDK 21, Maven 3.9+ (hoặc chỉ cần Docker, xem "Chạy bằng Docker hoàn toàn").

```bash
cd backend
cp .env.example .env              # tùy chọn
docker compose up -d db           # PostgreSQL 16 ở localhost:5432
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Khi khởi động, ứng dụng sẽ: (1) Flyway tạo schema từ `V1__init_schema.sql`, (2) Hibernate kiểm tra schema khớp entity,
(3) profile `dev` nạp dữ liệu mẫu nếu bảng `users` còn trống. Kiểm tra: <http://localhost:8080/actuator/health>.

Chạy bằng Docker hoàn toàn: `docker compose --profile full up --build`.

Làm lại CSDL từ đầu: `docker compose down -v && docker compose up -d db`.

## Tài khoản mẫu (chỉ dev)

| Email | Mật khẩu | Vai trò |
|---|---|---|
| haochuvan@example.com | 123456 | USER |
| admin@sportpark.vn | admin123 | ADMIN |

Các tài khoản mẫu khác dùng mật khẩu `123456`. **Không bao giờ chạy profile `dev` trên production.**

## Xác thực và phân quyền (Phần 2)

Đăng nhập bằng JWT: access token sống 15 phút (gửi trong header `Authorization: Bearer ...`), refresh token sống 7 ngày
(xoay vòng mỗi lần dùng, chỉ lưu bản băm SHA-256 trong bảng `refresh_tokens`).

| Method | Đường dẫn | Mô tả |
|---|---|---|
| POST | `/api/auth/register` | Tạo tài khoản và đăng nhập luôn (trả cặp token) |
| POST | `/api/auth/login` | Đăng nhập, trả access token, refresh token, thông tin người dùng |
| POST | `/api/auth/refresh` | Đổi refresh token lấy cặp token mới |
| POST | `/api/auth/logout` | Thu hồi refresh token (luôn trả 204) |
| GET, PATCH | `/api/me` | Xem, sửa hồ sơ (họ tên, điện thoại, ngày sinh, địa chỉ, giới thiệu, môn yêu thích...) |
| POST | `/api/me/change-password` | Đổi mật khẩu; thu hồi mọi phiên cũ và trả token mới |

Ví dụ thử bằng PowerShell:

```powershell
$r = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType 'application/json' `
     -Body '{"email":"haochuvan@example.com","password":"123456"}'
Invoke-RestMethod -Uri http://localhost:8080/api/me -Headers @{ Authorization = "Bearer $($r.accessToken)" }
```

Quy tắc phân quyền (`SecurityConfig`): `/api/auth/**`, `/actuator/health`, các `GET` dữ liệu công khai và `POST /api/contact` mở cho mọi người;
`/api/admin/**` chỉ `ADMIN`; còn lại cần đăng nhập. Lỗi trả về dạng ProblemDetail (`status`, `title`, `detail` tiếng Việt, `errors` theo trường).

Những điểm bảo mật đã xử lý:

- Mật khẩu băm BCrypt; thông báo đăng nhập sai dùng một câu chung cho "sai email" và "sai mật khẩu"; có băm giả để thời gian phản hồi không lộ email nào tồn tại.
- Giới hạn đăng nhập sai: 5 lần / 15 phút theo email, 20 lần / 15 phút theo IP (trả 429). Đếm trong bộ nhớ; chạy nhiều máy chủ thì cần chuyển sang Redis hoặc CSDL.
- Vai trò và trạng thái người dùng được đọc lại từ CSDL ở mỗi request: khóa tài khoản hoặc đổi quyền có hiệu lực ngay, không phải đợi access token hết hạn.
- Dùng lại refresh token cũ (ngoài khoảng ân hạn 10 giây) bị coi là token đã lộ và thu hồi mọi phiên của người dùng đó.
- Production **bắt buộc** đặt `JWT_SECRET` (>= 32 ký tự) và `CORS_ALLOWED_ORIGINS`; thiếu thì ứng dụng không khởi động.
- CORS: mặc định (dev) cho phép mọi cổng của `localhost`/`127.0.0.1` qua `sportpark.cors.allowed-origin-patterns`; profile `prod` tắt mẫu này, chỉ cho phép các origin trong `CORS_ALLOWED_ORIGINS`.
- Sau reverse proxy, cấu hình `server.forward-headers-strategy` để giới hạn theo IP dùng đúng IP người dùng.

## Cấu trúc

```
src/main/java/com/sportpark
  common/        AuditedEntity, SkillLevel, PublishStatus
  common/web/    ApiException, GlobalExceptionHandler
  security/      SecurityConfig, JwtService, JwtAuthenticationFilter, CORS
  auth/          AuthController, AuthService, RefreshToken, LoginAttemptService
  user/          User, Role, UserStatus
  sport/         Sport (danh mục môn)
  park/          Park (+ tiện ích, môn thể thao)
  activity/      Activity, ActivityRegistration
  group/         SportGroup, GroupMember, GroupAnnouncement
  notification/  Notification
  news/          News
  contact/       ContactMessage
  config/        DevDataSeeder
src/main/resources
  db/migration/  V1__init_schema.sql, V2__auth_and_profile.sql   (mọi môi trường)
  db/seed/       dev-seed.sql                (chỉ dev, sinh tự động)
tools/generate-seed.js                       (sinh dev-seed.sql từ src/js/data.js)
```

## Mô hình dữ liệu

```mermaid
erDiagram
    users ||--o{ activities : "tổ chức"
    users ||--o{ activity_registrations : "đăng ký"
    users ||--o{ group_members : "thành viên"
    users ||--o{ sport_groups : "trưởng nhóm"
    users ||--o{ notifications : "nhận"
    sports ||--o{ activities : ""
    sports ||--o{ sport_groups : ""
    sports }o--o{ parks : "park_sports"
    parks ||--o{ activities : ""
    parks ||--o{ sport_groups : ""
    sport_groups ||--o{ group_members : ""
    sport_groups ||--o{ group_announcements : ""
    sport_groups ||--o{ activities : "hoạt động của nhóm"
    activities ||--o{ activity_registrations : ""
```

Các quyết định thiết kế chính:

- **Số đếm không lưu cứng.** Số người tham gia = số `activity_registrations` có `status = APPROVED`;
  số thành viên nhóm = số `group_members` có `status = ACTIVE`. Dữ liệu mẫu được sinh để các số này khớp với `data.js`.
- **Thời gian chuẩn.** `activities.start_time/end_time` là `TIMESTAMPTZ`; chuỗi lịch lặp như "Thứ 3 & 5, 18:00 - 20:00" giữ ở `schedule_text`
  để hiển thị (lịch lặp có cấu trúc sẽ làm sau nếu cần).
- **Luồng duyệt.** `PENDING → APPROVED/REJECTED` cho cả đăng ký hoạt động và gia nhập nhóm (khớp màn hình "yêu cầu chờ duyệt").
- **Hoạt động của nhóm.** `activities.group_id` — tab "Hoạt động trong 7 ngày tới" chỉ là một truy vấn theo `group_id` và khoảng thời gian
  (`ActivityRepository.findByGroupIdAndStatusAndStartTimeBetween...`).
- **Ẩn thay vì xóa.** `status = HIDDEN` thay cho trường `status: "hidden"` của admin ở frontend.
- **`distanceKm` không lưu.** Khoảng cách phụ thuộc vị trí người dùng nên sẽ tính ở API (Phần 3) từ `latitude/longitude` của công viên.
- **Công viên "Bách Thảo", "Tuổi Trẻ"** xuất hiện trong hoạt động/nhóm nhưng không có trong `parksList`; seed tạo bản ghi tối thiểu ở trạng thái `HIDDEN`.
  Bổ sung thông tin rồi đổi sang `VISIBLE` khi có dữ liệu thật.
- **`sportLocations` (marker bản đồ)** chưa được seed riêng: Phần 3 sẽ dựng API bản đồ từ `activities` + tọa độ công viên.
- Seed dev **không** nằm trong Flyway để tránh lẫn tài khoản mẫu vào production và tránh xung đột thứ tự version migration.

## Sinh lại dữ liệu mẫu

Khi sửa `src/js/data.js`:

```bash
node tools/generate-seed.js            # đọc ../src/js/data.js, ghi db/seed/dev-seed.sql
docker compose down -v && docker compose up -d db
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Kiểm thử

```bash
mvn test        # cần Docker (Testcontainers); không có Docker thì test tự bỏ qua
```

`SchemaAndSeedSmokeTest` chạy migration trên PostgreSQL thật, kiểm tra schema khớp entity và đối chiếu số liệu seed với frontend.

## Lộ trình

2. ~~**Auth**~~ (đã xong): Spring Security + JWT, đăng ký/đăng nhập, phân quyền USER/ADMIN.
3. **API đọc công khai** (parks, activities, news, map) + phân trang/lọc; frontend dùng `fetch` thay `data.js`.
4. **Luồng người dùng**: tạo/đăng ký hoạt động, nhóm, duyệt yêu cầu, thông báo.
5. **Admin**: thay `AdminStore` (localStorage) bằng `/api/admin/**`.
6. **Hoàn thiện**: Swagger, CI, hướng dẫn triển khai.

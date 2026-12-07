# SportPark Backend

REST API cho SportPark (Spring Boot 3, Java 21, PostgreSQL, Flyway).
**Trạng thái: Phần 1 – nền tảng** (schema, entity, repository, dữ liệu mẫu). Chưa có controller/đăng nhập; các phần đó nằm ở Phần 2–3.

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

## Cấu trúc

```
src/main/java/com/sportpark
  common/        AuditedEntity, SkillLevel, PublishStatus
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
  db/migration/  V1__init_schema.sql         (mọi môi trường)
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

2. **Auth**: Spring Security + JWT, đăng ký/đăng nhập, phân quyền USER/ADMIN (thay `auth.js`).
3. **API đọc công khai** (parks, activities, news, map) + phân trang/lọc; frontend dùng `fetch` thay `data.js`.
4. **Luồng người dùng**: tạo/đăng ký hoạt động, nhóm, duyệt yêu cầu, thông báo.
5. **Admin**: thay `AdminStore` (localStorage) bằng `/api/admin/**`.
6. **Hoàn thiện**: Swagger, CI, hướng dẫn triển khai.

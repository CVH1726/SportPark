<p align="center"><img src="../assets/banners/database-schema.svg" alt="Từ điển dữ liệu" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Từ điển dữ liệu

Sinh từ catalog của PostgreSQL 16 sau khi chạy V1 → V3. Gồm **17 bảng** (không tính `flyway_schema_history` do Flyway tạo). Ký hiệu: **PK** khóa chính, **FK** khóa ngoại, **UQ** duy nhất.

<p align="center"><img src="../assets/charts/db-columns.svg" alt="Số cột mỗi bảng" width="80%"></p>

## Danh sách bảng

| Bảng | Ý nghĩa |
|---|---|
| [`users`](#users) | Người dùng |
| [`sports`](#sports) | Danh mục môn thể thao |
| [`parks`](#parks) | Công viên |
| [`park_sports`](#park_sports) | Môn có tại công viên (n–n) |
| [`park_facilities`](#park_facilities) | Tiện ích của công viên (danh sách có thứ tự) |
| [`sport_groups`](#sport_groups) | Nhóm / CLB |
| [`group_highlights`](#group_highlights) | Điểm nổi bật của nhóm |
| [`group_rules`](#group_rules) | Nội quy nhóm |
| [`group_members`](#group_members) | Thành viên và yêu cầu gia nhập |
| [`group_announcements`](#group_announcements) | Thông báo nội bộ nhóm |
| [`activities`](#activities) | Hoạt động thể thao |
| [`activity_registrations`](#activity_registrations) | Đăng ký tham gia |
| [`notifications`](#notifications) | Thông báo cá nhân |
| [`news`](#news) | Tin tức |
| [`news_paragraphs`](#news_paragraphs) | Các đoạn văn của tin |
| [`contact_messages`](#contact_messages) | Tin nhắn liên hệ |
| [`refresh_tokens`](#refresh_tokens) | Refresh token |

## users

Người dùng

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `email` | `character varying(255)` | Không |  |  | Tên đăng nhập; duy nhất không phân biệt hoa thường |
| `password_hash` | `character varying(100)` | Không |  |  | BCrypt |
| `full_name` | `character varying(120)` | Không |  |  | Họ tên |
| `phone` | `character varying(20)` | Có |  |  |  |
| `avatar_url` | `character varying(500)` | Có |  |  |  |
| `skill_level` | `character varying(20)` | Có |  |  | Trình độ tự đánh giá |
| `role` | `character varying(20)` | Không | `'USER'::character varying` |  | Vai trò hệ thống |
| `status` | `character varying(20)` | Không | `'ACTIVE'::character varying` |  | LOCKED = bị khóa |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `updated_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm cập nhật |
| `birth_date` | `date` | Có |  |  |  |
| `address` | `character varying(255)` | Có |  |  |  |
| `bio` | `character varying(1000)` | Có |  |  |  |
| `favorite_sport_id` | `bigint` | Có |  | FK → `sports(id)` | Môn yêu thích |

**Ràng buộc**

- `ck_users_role`: `CHECK (((role)::text = ANY ((ARRAY['USER'::character varying, 'ADMIN'::character varying])::text[])))`
- `ck_users_skill`: `CHECK (((skill_level IS NULL) OR ((skill_level)::text = ANY ((ARRAY['BEGINNER'::character varying, 'INTERMEDIATE'::character varying, 'ADVANCED'::character varying, 'ALL_LEVELS'::character varying])::text[]))))`
- `ck_users_status`: `CHECK (((status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'LOCKED'::character varying])::text[])))`

**Index**

- `uq_users_email_lower`: `btree (lower((email)::text))` (unique)
- `users_pkey`: `btree (id)` (unique)

## sports

Danh mục môn thể thao

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `code` | `character varying(50)` | Không |  | UQ | Khóa dùng ở frontend, ví dụ "cầu lông" |
| `name` | `character varying(100)` | Không |  |  | Tên |
| `icon` | `character varying(60)` | Có |  |  | Class Font Awesome |
| `color` | `character varying(9)` | Có |  |  | Mã màu hex |

**Ràng buộc**

- `uq_sports_code`: `UNIQUE (code)`

**Index**

- `sports_pkey`: `btree (id)` (unique)
- `uq_sports_code`: `btree (code)` (unique)

## parks

Công viên

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `slug` | `character varying(100)` | Không |  | UQ | Định danh trên URL |
| `name` | `character varying(150)` | Không |  |  | Tên |
| `district` | `character varying(100)` | Có |  |  |  |
| `ward` | `character varying(100)` | Có |  |  |  |
| `address` | `character varying(255)` | Có |  |  |  |
| `open_hours` | `character varying(100)` | Có |  |  |  |
| `area_size` | `character varying(60)` | Có |  |  |  |
| `crowd_level` | `character varying(20)` | Có |  |  | Mức đông đúc |
| `rating` | `numeric(2,1)` | Có |  |  | Điểm đánh giá (nhập tay) |
| `description` | `text` | Có |  |  | Mô tả |
| `image_url` | `character varying(500)` | Có |  |  | Đường dẫn ảnh |
| `latitude` | `double precision` | Có |  |  |  |
| `longitude` | `double precision` | Có |  |  |  |
| `status` | `character varying(20)` | Không | `'VISIBLE'::character varying` |  | HIDDEN = bị ẩn |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `updated_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm cập nhật |

**Ràng buộc**

- `ck_parks_crowd`: `CHECK (((crowd_level IS NULL) OR ((crowd_level)::text = ANY ((ARRAY['QUIET'::character varying, 'MODERATE'::character varying, 'CROWDED'::character varying])::text[]))))`
- `ck_parks_status`: `CHECK (((status)::text = ANY ((ARRAY['VISIBLE'::character varying, 'HIDDEN'::character varying])::text[])))`
- `uq_parks_slug`: `UNIQUE (slug)`

**Index**

- `parks_pkey`: `btree (id)` (unique)
- `uq_parks_slug`: `btree (slug)` (unique)

## park_sports

Môn có tại công viên (n–n)

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `park_id` | `bigint` | Không |  | FK → `parks(id)` (cascade), PK | Công viên |
| `sport_id` | `bigint` | Không |  | FK → `sports(id)`, PK | Môn thể thao |

**Index**

- `park_sports_pkey`: `btree (park_id, sport_id)` (unique)

## park_facilities

Tiện ích của công viên (danh sách có thứ tự)

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `park_id` | `bigint` | Không |  | FK → `parks(id)` (cascade), PK | Công viên |
| `sort_order` | `integer` | Không |  | PK | Thứ tự |
| `content` | `character varying(500)` | Không |  |  | Nội dung |

**Index**

- `park_facilities_pkey`: `btree (park_id, sort_order)` (unique)

## sport_groups

Nhóm / CLB

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `name` | `character varying(150)` | Không |  |  | Tên |
| `sport_id` | `bigint` | Không |  | FK → `sports(id)` | Môn thể thao |
| `park_id` | `bigint` | Có |  | FK → `parks(id)` | Công viên |
| `leader_id` | `bigint` | Không |  | FK → `users(id)` | Nhóm trưởng |
| `join_policy` | `character varying(20)` | Không | `'OPEN'::character varying` |  | OPEN vào ngay; APPROVAL chờ duyệt |
| `schedule_text` | `character varying(150)` | Có |  |  |  |
| `description` | `text` | Có |  |  | Mô tả |
| `level_text` | `character varying(80)` | Có |  |  |  |
| `fee_text` | `character varying(150)` | Có |  |  |  |
| `meeting_point` | `character varying(255)` | Có |  |  |  |
| `founded_on` | `date` | Có |  |  |  |
| `max_members` | `integer` | Có |  |  |  |
| `recruiting` | `boolean` | Không | `true` |  | Có đang nhận thành viên |
| `image_url` | `character varying(500)` | Có |  |  | Đường dẫn ảnh |
| `status` | `character varying(20)` | Không | `'VISIBLE'::character varying` |  | HIDDEN = đã giải tán hoặc bị ẩn |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `updated_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm cập nhật |

**Ràng buộc**

- `ck_groups_max_members`: `CHECK (((max_members IS NULL) OR (max_members > 0)))`
- `ck_groups_policy`: `CHECK (((join_policy)::text = ANY ((ARRAY['OPEN'::character varying, 'APPROVAL'::character varying])::text[])))`
- `ck_groups_status`: `CHECK (((status)::text = ANY ((ARRAY['VISIBLE'::character varying, 'HIDDEN'::character varying])::text[])))`

**Index**

- `ix_groups_leader`: `btree (leader_id)`
- `ix_groups_sport`: `btree (sport_id)`
- `sport_groups_pkey`: `btree (id)` (unique)

## group_highlights

Điểm nổi bật của nhóm

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `group_id` | `bigint` | Không |  | FK → `sport_groups(id)` (cascade), PK | Nhóm |
| `sort_order` | `integer` | Không |  | PK | Thứ tự |
| `content` | `character varying(500)` | Không |  |  | Nội dung |

**Index**

- `group_highlights_pkey`: `btree (group_id, sort_order)` (unique)

## group_rules

Nội quy nhóm

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `group_id` | `bigint` | Không |  | FK → `sport_groups(id)` (cascade), PK | Nhóm |
| `sort_order` | `integer` | Không |  | PK | Thứ tự |
| `content` | `character varying(500)` | Không |  |  | Nội dung |

**Index**

- `group_rules_pkey`: `btree (group_id, sort_order)` (unique)

## group_members

Thành viên và yêu cầu gia nhập

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `group_id` | `bigint` | Không |  | FK → `sport_groups(id)` (cascade), UQ (kết hợp) | Nhóm |
| `user_id` | `bigint` | Không |  | FK → `users(id)`, UQ (kết hợp) | Người dùng |
| `role` | `character varying(20)` | Không | `'MEMBER'::character varying` |  | LEADER / DEPUTY / MEMBER |
| `status` | `character varying(20)` | Không | `'ACTIVE'::character varying` |  | PENDING / ACTIVE / REJECTED / LEFT |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |

**Ràng buộc**

- `ck_group_members_role`: `CHECK (((role)::text = ANY ((ARRAY['LEADER'::character varying, 'DEPUTY'::character varying, 'MEMBER'::character varying])::text[])))`
- `ck_group_members_status`: `CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'ACTIVE'::character varying, 'REJECTED'::character varying, 'LEFT'::character varying])::text[])))`
- `uq_group_members`: `UNIQUE (group_id, user_id)`

**Index**

- `group_members_pkey`: `btree (id)` (unique)
- `ix_group_members_user`: `btree (user_id)`
- `uq_group_members`: `btree (group_id, user_id)` (unique)

## group_announcements

Thông báo nội bộ nhóm

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `group_id` | `bigint` | Không |  | FK → `sport_groups(id)` (cascade) | Nhóm |
| `title` | `character varying(200)` | Không |  |  | Tiêu đề |
| `body` | `text` | Không |  |  |  |
| `pinned` | `boolean` | Không | `false` |  | Ghim lên đầu |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |

**Index**

- `group_announcements_pkey`: `btree (id)` (unique)
- `ix_group_announcements_group`: `btree (group_id)`

## activities

Hoạt động thể thao

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `title` | `character varying(200)` | Không |  |  | Tiêu đề |
| `sport_id` | `bigint` | Không |  | FK → `sports(id)` | Môn thể thao |
| `park_id` | `bigint` | Không |  | FK → `parks(id)` | Công viên |
| `organizer_id` | `bigint` | Không |  | FK → `users(id)` | Người tổ chức |
| `organizer_label` | `character varying(150)` | Có |  |  | Tên đơn vị hiển thị |
| `group_id` | `bigint` | Có |  | FK → `sport_groups(id)` | Khác NULL nếu là hoạt động của nhóm |
| `meeting_point` | `character varying(255)` | Có |  |  |  |
| `start_time` | `timestamp with time zone` | Không |  |  |  |
| `end_time` | `timestamp with time zone` | Không |  |  |  |
| `schedule_text` | `character varying(150)` | Có |  |  |  |
| `cost_amount` | `integer` | Không | `0` |  | Chi phí (VND) |
| `level` | `character varying(20)` | Không | `'ALL_LEVELS'::character varying` |  |  |
| `max_participants` | `integer` | Không |  |  |  |
| `registration_open` | `boolean` | Không | `true` |  | Đang mở đăng ký |
| `equipment_note` | `character varying(500)` | Có |  |  |  |
| `description` | `text` | Có |  |  | Mô tả |
| `image_url` | `character varying(500)` | Có |  |  | Đường dẫn ảnh |
| `status` | `character varying(20)` | Không | `'VISIBLE'::character varying` |  | VISIBLE / HIDDEN (admin ẩn) / CANCELLED (đã hủy) |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `updated_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm cập nhật |

**Ràng buộc**

- `ck_activities_cost`: `CHECK ((cost_amount >= 0))`
- `ck_activities_level`: `CHECK (((level)::text = ANY ((ARRAY['BEGINNER'::character varying, 'INTERMEDIATE'::character varying, 'ADVANCED'::character varying, 'ALL_LEVELS'::character varying])::text[])))`
- `ck_activities_max`: `CHECK ((max_participants > 0))`
- `ck_activities_status`: `CHECK (((status)::text = ANY ((ARRAY['VISIBLE'::character varying, 'HIDDEN'::character varying, 'CANCELLED'::character varying])::text[])))`
- `ck_activities_time`: `CHECK ((end_time > start_time))`

**Index**

- `activities_pkey`: `btree (id)` (unique)
- `ix_activities_group`: `btree (group_id)`
- `ix_activities_organizer`: `btree (organizer_id)`
- `ix_activities_park`: `btree (park_id)`
- `ix_activities_sport`: `btree (sport_id)`
- `ix_activities_start`: `btree (start_time)`

## activity_registrations

Đăng ký tham gia

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `activity_id` | `bigint` | Không |  | FK → `activities(id)` (cascade), UQ (kết hợp) | Hoạt động |
| `user_id` | `bigint` | Không |  | FK → `users(id)`, UQ (kết hợp) | Người dùng |
| `status` | `character varying(20)` | Không | `'APPROVED'::character varying` |  | PENDING / APPROVED / REJECTED / CANCELLED |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |

**Ràng buộc**

- `ck_activity_registrations_status`: `CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'CANCELLED'::character varying])::text[])))`
- `uq_activity_registrations`: `UNIQUE (activity_id, user_id)`

**Index**

- `activity_registrations_pkey`: `btree (id)` (unique)
- `ix_activity_registrations_user`: `btree (user_id)`
- `uq_activity_registrations`: `btree (activity_id, user_id)` (unique)

## notifications

Thông báo cá nhân

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `user_id` | `bigint` | Không |  | FK → `users(id)` (cascade) | Người dùng |
| `title` | `character varying(200)` | Không |  |  | Tiêu đề |
| `message` | `text` | Không |  |  |  |
| `icon` | `character varying(60)` | Có |  |  |  |
| `read_at` | `timestamp with time zone` | Có |  |  | NULL = chưa đọc |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `category` | `character varying(20)` | Không | `'activity'::character varying` |  | activity | group (không có CHECK) |

**Index**

- `ix_notifications_user`: `btree (user_id, created_at DESC)`
- `notifications_pkey`: `btree (id)` (unique)

## news

Tin tức

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `category` | `character varying(50)` | Không |  |  |  |
| `title` | `character varying(255)` | Không |  |  | Tiêu đề |
| `summary` | `character varying(500)` | Có |  |  |  |
| `image_url` | `character varying(500)` | Có |  |  | Đường dẫn ảnh |
| `published_on` | `date` | Không |  |  | Ngày đăng |
| `status` | `character varying(20)` | Không | `'VISIBLE'::character varying` |  | Trạng thái |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |
| `updated_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm cập nhật |

**Ràng buộc**

- `ck_news_status`: `CHECK (((status)::text = ANY ((ARRAY['VISIBLE'::character varying, 'HIDDEN'::character varying])::text[])))`

**Index**

- `ix_news_published`: `btree (published_on DESC)`
- `news_pkey`: `btree (id)` (unique)

## news_paragraphs

Các đoạn văn của tin

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `news_id` | `bigint` | Không |  | FK → `news(id)` (cascade), PK | Tin tức |
| `sort_order` | `integer` | Không |  | PK | Thứ tự |
| `content` | `text` | Không |  |  | Nội dung |

**Index**

- `news_paragraphs_pkey`: `btree (news_id, sort_order)` (unique)

## contact_messages

Tin nhắn liên hệ

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `full_name` | `character varying(120)` | Không |  |  |  |
| `email` | `character varying(255)` | Không |  |  |  |
| `subject` | `character varying(120)` | Có |  |  |  |
| `message` | `text` | Không |  |  |  |
| `handled` | `boolean` | Không | `false` |  | Cờ đã xử lý; chưa có API nào cập nhật |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |

**Index**

- `contact_messages_pkey`: `btree (id)` (unique)

## refresh_tokens

Refresh token

| Cột | Kiểu | NULL | Mặc định | Khóa | Mô tả |
|---|---|---|---|---|---|
| `id` | `bigint` | Không | identity | PK | Khóa chính |
| `user_id` | `bigint` | Không |  | FK → `users(id)` (cascade) | Người dùng |
| `token_hash` | `character varying(64)` | Không |  | UQ | SHA-256 hex |
| `expires_at` | `timestamp with time zone` | Không |  |  |  |
| `revoked_at` | `timestamp with time zone` | Có |  |  | NULL = còn hiệu lực |
| `created_at` | `timestamp with time zone` | Không | `now()` |  | Thời điểm tạo |

**Ràng buộc**

- `uq_refresh_tokens_hash`: `UNIQUE (token_hash)`

**Index**

- `ix_refresh_tokens_user`: `btree (user_id)`
- `refresh_tokens_pkey`: `btree (id)` (unique)
- `uq_refresh_tokens_hash`: `btree (token_hash)` (unique)

---

[⬅️ Kiến trúc hệ thống](../02-architecture/system-architecture.md) · [Sơ đồ thực thể - quan hệ (ERD) ➡️](erd.md)

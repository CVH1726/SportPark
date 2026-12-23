# SportPark — Nền tảng kết nối công viên, hoạt động và nhóm thể thao tại Hà Nội

[![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![Leaflet](https://img.shields.io/badge/Leaflet-Map-199900?logo=leaflet&logoColor=white)](https://leafletjs.com/)
[![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](.github/workflows/ci.yml)

**SportPark** là ứng dụng web full-stack hỗ trợ người dân và cộng đồng thể thao tại Hà Nội tìm kiếm công viên, tra cứu bản đồ tương tác, tham gia các hoạt động/sự kiện thể thao và kết nối nhóm theo môn thể thao yêu thích. Hệ thống đi kèm phân hệ quản trị (Admin) đầy đủ và bộ tài liệu kỹ thuật, kiểm thử, triển khai chuẩn hóa.

---

## Mục lục

1. [Mục tiêu đề tài](#1-mục-tiêu-đề-tài)
2. [Vai trò người dùng & Tính năng chính](#2-vai-trò-người-dùng--tính-năng-chính)
3. [Công nghệ sử dụng](#3-công-nghệ-sử-dụng)
4. [Kiến trúc & Cấu trúc thư mục](#4-kiến-trúc--cấu-trúc-thư-mục)
5. [Hướng dẫn cài đặt & Chạy Local](#5-hướng-dẫn-cài-đặt--chạy-local)
6. [Tài khoản mẫu (môi trường `dev`)](#6-tài-khoản-mẫu-môi-trường-dev)
7. [Triển khai Production & Biến môi trường](#7-triển-khai-production--biến-môi-trường)
8. [Kiểm thử & Tích hợp liên tục (CI)](#8-kiểm-thử--tích-hợp-liên-tục-ci)
9. [Hệ thống tài liệu dự án (`docs/`)](#9-hệ-thống-tài-liệu-dự-án-docs)
10. [Lưu ý kỹ thuật & Bảo trì](#10-lưu-ý-kỹ-thuật--bảo-trì)
11. [Thông tin tác giả](#11-thông-tin-tác-giả)

---

## 1. Mục tiêu đề tài

- **Số hóa thông tin không gian thể thao công cộng:** Cung cấp dữ liệu công viên, mức độ đông đúc, vị trí địa lý và môn thể thao phù hợp trên bản đồ số.
- **Kết nối cộng đồng người tập:** Cho phép người dùng tạo/tham gia hoạt động, quản lý nhóm thể thao và nhận thông báo cập nhật.
- **Xây dựng kiến trúc full-stack chuẩn mực:** Tách biệt frontend và backend REST API, bảo mật bằng JWT (access token + refresh token xoay vòng), quản lý schema bằng Flyway, kiểm thử tích hợp với Testcontainers và đóng gói bằng Docker.

---

## 2. Vai trò người dùng & Tính năng chính

| Vai trò | Các chức năng chính |
|---|---|
| **Khách (Guest)** | Xem trang chủ, duyệt danh sách và chi tiết công viên, xem bản đồ tương tác (Leaflet), xem hoạt động, nhóm thể thao, tin tức, gửi liên hệ. |
| **Thành viên (USER)** | Đăng ký/đăng nhập, quản lý hồ sơ & đổi mật khẩu, đăng ký/hủy tham gia hoạt động, tạo/tham gia nhóm thể thao, xem thông báo cá nhân và thống kê. |
| **Quản trị viên (ADMIN)** | Toàn bộ chức năng thành viên và truy cập bảng điều khiển quản trị (`frontend/admin/`): quản lý công viên, hoạt động, nhóm, tin tức, người dùng và xem số liệu tổng quan. |

### Các module chính của Backend (`com.sportpark`)
- `auth`: Đăng ký, đăng nhập, làm mới token, đăng xuất, băm refresh token (SHA-256) và giới hạn đăng nhập sai (`LoginAttemptService`).
- `user`: Quản lý hồ sơ cá nhân, đổi mật khẩu, thống kê (`MeController`, `StatsController`).
- `park`: Tra cứu, lọc công viên (`ParkSpecifications`), mức độ đông đúc (`CrowdLevel`).
- `activity`: Quản lý hoạt động, bộ lọc động (`ActivitySpecifications`), đăng ký tham gia (`ActivityRegistration`).
- `group`: Nhóm thể thao, chính sách tham gia (`JoinPolicy`), phân quyền thành viên, thông báo nhóm (`GroupAnnouncement`).
- `sport`: Danh mục môn thể thao.
- `map`: Cung cấp dữ liệu marker bản đồ (`MapController`).
- `news`: Tin tức và bài viết chi tiết.
- `notification`: Thông báo người dùng.
- `contact`: Tiếp nhận liên hệ kèm giới hạn tần suất (`ContactRateLimiter`).
- `admin`: API quản trị tổng hợp (`AdminController`, `AdminService`).
- `security` & `config`: Cấu hình Spring Security, CORS, JWT, OpenAPI/Swagger (chỉ bật ở `dev`), seed dữ liệu dev (`DevDataSeeder`) và bootstrap admin production (`ProductionBootstrap`).

---

## 3. Công nghệ sử dụng

- **Backend:** Java 21, Spring Boot 3.5.0, Spring Web, Spring Data JPA, Spring Security, Spring Validation, JWT (`jjwt` 0.12.6), Flyway, Springdoc OpenAPI.
- **Cơ sở dữ liệu:** PostgreSQL 16 (migration tự động qua Flyway: `V1__init_schema.sql`, `V2__auth_and_profile.sql`, `V3__notification_category.sql`).
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (Fetch API), Leaflet.js (bản đồ tương tác).
- **Kiểm thử & CI:** JUnit 5, Spring Boot Test, Testcontainers (Docker), GitHub Actions (`mvn -B verify` & `node --check`).
- **Triển khai:** Docker, Docker Compose, Nginx (reverse proxy `/api/` về backend và phục vụ file tĩnh frontend).

---

## 4. Kiến trúc & Cấu trúc thư mục

```text
SportPark/
├── .github/workflows/
│   └── ci.yml                  # Pipeline CI kiểm tra backend (Maven) & cú pháp JS
├── backend/
│   ├── src/main/java/com/sportpark/
│   │   ├── activity/           # Hoạt động & đăng ký tham gia
│   │   ├── admin/              # Quản trị hệ thống
│   │   ├── auth/               # Xác thực JWT & refresh token
│   │   ├── common/             # Exception, pagination, enum dùng chung
│   │   ├── config/             # OpenAPI, seed dev, bootstrap prod
│   │   ├── contact/            # Form liên hệ & rate limiter
│   │   ├── group/              # Nhóm thể thao & thông báo nhóm
│   │   ├── map/                # API marker bản đồ
│   │   ├── news/               # Tin tức
│   │   ├── notification/       # Thông báo người dùng
│   │   ├── park/               # Công viên
│   │   ├── security/           # SecurityConfig, JWT filter, CORS
│   │   ├── sport/              # Danh mục môn thể thao
│   │   └── user/               # Hồ sơ, đổi mật khẩu, thống kê
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   ├── application-prod.yml
│   │   └── db/
│   │       ├── bootstrap/      # Dữ liệu khởi tạo tối thiểu (sports.sql)
│   │       ├── migration/      # Flyway migrations (V1, V2, V3)
│   │       └── seed/           # Dữ liệu mẫu dev (dev-seed.sql)
│   ├── src/test/               # Integration tests (Auth, Public API, User Flow, Admin, Postgres, Smoke)
│   ├── tools/generate-seed.js  # Script sinh dữ liệu mẫu
│   ├── docker-compose.yml      # Compose chạy DB hoặc cả DB + backend (dev)
│   ├── Dockerfile
│   ├── pom.xml
│   ├── .env.example
│   └── README.md               # Hướng dẫn chi tiết backend
├── frontend/
│   ├── admin/                  # Giao diện quản trị (dashboard, parks, activities, groups, news, users)
│   ├── css/                    # main.css, admin.css
│   ├── js/                     # api.js, auth.js, common.js, home.js, map.js, admin.js, news.js, ...
│   ├── vendor/leaflet/         # Thư viện bản đồ Leaflet
│   ├── index.html
│   ├── map.html
│   ├── park.html
│   ├── activity.html
│   ├── group.html
│   ├── news.html
│   ├── account.html
│   └── login.html
├── deploy/
│   ├── docker-compose.prod.yml # Compose production (db, app, web/nginx)
│   ├── nginx.conf              # Reverse proxy /api/ -> http://app:8080
│   ├── web.Dockerfile
│   └── .env.example
├── docs/                       # Hệ thống tài liệu đầy đủ 6 phần
│   ├── 01-requirements/        # SRS, Use Cases, User Stories, Sitemap
│   ├── 02-architecture/        # Kiến trúc hệ thống, Bảo mật/Auth, Cấu trúc thư mục
│   ├── 03-database/            # ERD, Database Schema, Hướng dẫn Migration
│   ├── 04-api-and-flows/       # API Endpoints, Sequence Diagrams, Activity Diagrams
│   ├── 05-testing/             # Test Plan, Test Cases, Postman Collection
│   └── 06-deployment-and-usage/# Hướng dẫn cài đặt Local, Deployment, User Guide
├── img/                        # Thư mục lưu ảnh minh họa / screenshot (bổ sung sau)
├── DEPLOY.md                   # Hướng dẫn triển khai production
└── README.md
```

---

## 5. Hướng dẫn cài đặt & Chạy Local

### Yêu cầu môi trường
- **Cách 1 (Khuyên dùng - chỉ cần Docker):** Docker & Docker Compose.
- **Cách 2 (Chạy thủ công để code/debug):** JDK 21, Maven 3.9+, Docker (chạy PostgreSQL) và VS Code Live Server (hoặc web server tĩnh bất kỳ).

### Cách 1: Chạy toàn bộ bằng Docker Compose (nhanh nhất)
```bash
cd backend
docker compose --profile full up --build
```
- Backend API: `http://localhost:8080`
- Kiểm tra trạng thái: `http://localhost:8080/actuator/health`
- Swagger UI (môi trường `dev`): `http://localhost:8080/swagger-ui.html`

### Cách 2: Chạy riêng PostgreSQL + Spring Boot (profile `dev`)
```bash
cd backend
cp .env.example .env                # Tùy chọn; đổi DB_PORT nếu máy đã dùng cổng 5432
docker compose up -d db             # Khởi động PostgreSQL 16 tại localhost:5432
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
Khi khởi động ở profile `dev`:
1. Flyway tự động chạy migration từ `src/main/resources/db/migration/`.
2. Hibernate kiểm tra schema khớp với entity (`ddl-auto: validate`).
3. `DevDataSeeder` tự động nạp dữ liệu mẫu nếu bảng `users` còn trống.

### Chạy Frontend
Mở thư mục `frontend/` bằng **Live Server** trong VS Code (cổng `5500` hoặc `5501` đều được cấu hình sẵn trong CORS mặc định).
- Nếu frontend chạy trên tên miền/cổng khác, bổ sung origin vào biến `CORS_ALLOWED_ORIGINS` trong `backend/.env`.
- Nếu backend không chạy tại `http://localhost:8080`, khai báo `window.SPORTPARK_API_BASE` trước khi nạp `frontend/js/api.js`.

### Làm mới CSDL từ đầu (Local)
```bash
cd backend
docker compose down -v && docker compose up -d db
```
> **Lưu ý:** Không sử dụng lệnh `down -v` trên môi trường production vì sẽ xóa toàn bộ dữ liệu.

---

## 6. Tài khoản mẫu (môi trường `dev`)

| Email | Mật khẩu | Vai trò |
|---|---|---|
| `haochuvan@example.com` | `123456` | `USER` |
| `admin@sportpark.vn` | `admin123` | `ADMIN` |

Các tài khoản người dùng mẫu khác trong `dev-seed.sql` sử dụng mật khẩu `123456`. **Tuyệt đối không chạy profile `dev` trên production.**

---

## 7. Triển khai Production & Biến môi trường

Cấu hình production nằm tại `deploy/docker-compose.prod.yml` gồm 3 container: `web` (Nginx), `app` (Spring Boot, profile `prod`) và `db` (PostgreSQL, không mở cổng ra ngoài).

```bash
cd deploy
cp .env.example .env
# Điền đầy đủ PUBLIC_URL, HTTP_PORT, DB_PASSWORD, JWT_SECRET, ADMIN_EMAIL, ADMIN_PASSWORD
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

Sau lần chạy đầu tiên:
1. Đăng nhập bằng `ADMIN_EMAIL` / `ADMIN_PASSWORD`, đổi mật khẩu và xóa hai biến này khỏi `deploy/.env`.
2. Vào **Quản trị → Công viên** để tạo dữ liệu công viên (production bắt đầu với CSDL trống, chỉ có danh mục môn thể thao).
3. Đặt lớp TLS/HTTPS (Caddy, Traefik hoặc Load Balancer) phía trước Nginx khi mở ra Internet.

Xem chi tiết sao lưu, cập nhật và cấu hình reverse proxy tại [`DEPLOY.md`](DEPLOY.md).

---

## 8. Kiểm thử & Tích hợp liên tục (CI)

- **Chạy kiểm thử Backend (yêu cầu Docker cho Testcontainers):**
  ```bash
  cd backend
  mvn -B verify
  ```
- **Kiểm tra cú pháp JavaScript Frontend:**
  ```bash
  for f in frontend/js/*.js; do node --check "$f" || exit 1; done
  ```
- **GitHub Actions (`.github/workflows/ci.yml`):** Tự động chạy cả hai bước trên khi có `push` hoặc `pull_request`.

---

## 9. Hệ thống tài liệu dự án (`docs/`)

Dự án được tài liệu hóa theo cấu trúc chuẩn phục vụ báo cáo, kiểm thử và chuyển giao:

| Nhóm tài liệu | Thư mục / Tệp chính |
|---|---|
| **01. Yêu cầu (Requirements)** | [`SRS.md`](docs/01-requirements/SRS.md) · [`use-cases.md`](docs/01-requirements/use-cases.md) · [`user-stories.md`](docs/01-requirements/user-stories.md) · [`sitemap.md`](docs/01-requirements/sitemap.md) |
| **02. Kiến trúc (Architecture)** | [`system-architecture.md`](docs/02-architecture/system-architecture.md) · [`security-and-auth.md`](docs/02-architecture/security-and-auth.md) · [`folder-structure.md`](docs/02-architecture/folder-structure.md) |
| **03. Cơ sở dữ liệu (Database)** | [`erd.md`](docs/03-database/erd.md) · [`database-schema.md`](docs/03-database/database-schema.md) · [`migration-guide.md`](docs/03-database/migration-guide.md) |
| **04. API & Luồng xử lý** | [`api-endpoints.md`](docs/04-api-and-flows/api-endpoints.md) · [`sequence-diagrams.md`](docs/04-api-and-flows/sequence-diagrams.md) · [`activity-diagrams.md`](docs/04-api-and-flows/activity-diagrams.md) |
| **05. Kiểm thử (Testing)** | [`test-plan.md`](docs/05-testing/test-plan.md) · [`test-cases.md`](docs/05-testing/test-cases.md) · [`postman-collection.json`](docs/05-testing/postman-collection.json) |
| **06. Triển khai & Sử dụng** | [`setup-local.md`](docs/06-deployment-and-usage/setup-local.md) · [`deployment.md`](docs/06-deployment-and-usage/deployment.md) · [`user-guide.md`](docs/06-deployment-and-usage/user-guide.md) |

Ngoài ra có thể tham khảo trực tiếp: [`DEPLOY.md`](DEPLOY.md) và [`backend/README.md`](backend/README.md).

---

## 10. Lưu ý kỹ thuật & Bảo trì

- **Đồng bộ tên thư mục frontend:** Các ghi chú cũ (`CAI-DAT-PHAN-2.md`, một số đoạn trong `backend/README.md`) còn nhắc tới `src/`; thư mục frontend hiện tại của dự án là `frontend/`.
- **Swagger UI:** Chỉ bật ở môi trường `dev` (`http://localhost:8080/swagger-ui.html`) và tự động tắt ở `prod`.
- **Dọn dẹp repo:** Nên bổ sung `.idea/` và `.vscode/` vào `.gitignore` gốc để tránh commit cấu hình IDE cá nhân.

---

## 11. Thông tin tác giả

- **Tác giả:** Chu Văn Hào
- **Đơn vị:** Trường Công nghệ Thông tin và Truyền thông (SoICT), Đại học Bách khoa Hà Nội (HUST)
- **Mục đích:** Đồ án / Dự án web full-stack cá nhân

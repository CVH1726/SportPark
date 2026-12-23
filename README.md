<div align="center">

<!-- Banner / Logo (Thay bằng ảnh thực tế trong thư mục img/ khi có) -->
<img src="https://img.shields.io/badge/SportPark-H%C3%A0%20N%E1%BB%99i-16A34A?style=for-the-badge&logo=leaflet&logoColor=white" alt="SportPark Banner" height="52"/>

# 🌳 SportPark — Nền tảng kết nối công viên, hoạt động & nhóm thể thao tại Hà Nội

<p>
  <strong>Tìm công viên • Khám phá bản đồ tương tác • Tham gia hoạt động • Kết nối cộng đồng thể thao</strong>
</p>

<!-- Badges công nghệ & trạng thái -->
<p>
  <a href="https://adoptium.net/"><img src="https://img.shields.io/badge/Java-21-007396?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21"/></a>
  <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 3.5.0"/></a>
  <a href="https://www.postgresql.org/"><img src="https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white" alt="PostgreSQL 16"/></a>
  <a href="https://flywaydb.org/"><img src="https://img.shields.io/badge/Flyway-Migration-CC0200?style=flat-square&logo=flyway&logoColor=white" alt="Flyway"/></a>
  <a href="https://jwt.io/"><img src="https://img.shields.io/badge/JWT-Auth-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" alt="JWT"/></a>
  <br/>
  <a href="https://developer.mozilla.org/docs/Web/HTML"><img src="https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white" alt="HTML5"/></a>
  <a href="https://developer.mozilla.org/docs/Web/CSS"><img src="https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white" alt="CSS3"/></a>
  <a href="https://developer.mozilla.org/docs/Web/JavaScript"><img src="https://img.shields.io/badge/JavaScript-ES6+-F7DF1E?style=flat-square&logo=javascript&logoColor=black" alt="JavaScript"/></a>
  <a href="https://leafletjs.com/"><img src="https://img.shields.io/badge/Leaflet-Map-199900?style=flat-square&logo=leaflet&logoColor=white" alt="Leaflet"/></a>
  <a href="https://www.docker.com/"><img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white" alt="Docker"/></a>
  <a href="https://nginx.org/"><img src="https://img.shields.io/badge/Nginx-Reverse%20Proxy-009639?style=flat-square&logo=nginx&logoColor=white" alt="Nginx"/></a>
  <a href=".github/workflows/ci.yml"><img src="https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?style=flat-square&logo=githubactions&logoColor=white" alt="GitHub Actions"/></a>
</p>

<p>
  <a href="#-mục-tiêu-đề-tài">Mục tiêu</a> •
  <a href="#-kiến-trúc-hệ-thống">Kiến trúc</a> •
  <a href="#-cài-đặt--chạy-local">Cài đặt Local</a> •
  <a href="#-triển-khai-production">Deploy</a> •
  <a href="#-hệ-thống-tài-liệu-docs">Tài liệu (docs/)</a>
</p>

</div>

---

## 📑 Mục lục

| # | Mục | Nội dung tóm tắt |
|---|---|---|
| 1 | [🎯 Mục tiêu đề tài](#1--mục-tiêu-đề-tài) | Bài toán, giải pháp và định hướng kỹ thuật |
| 2 | [👥 Vai trò & Tính năng](#2--vai-trò--phân-quyền-tính-năng) | Ma trận quyền `Guest` / `USER` / `ADMIN` |
| 3 | [🧰 Công nghệ sử dụng](#3--công-nghệ-sử-dụng) | Bảng tech stack kèm logo và vai trò từng thành phần |
| 4 | [🏗️ Kiến trúc hệ thống](#4-%EF%B8%8F-kiến-trúc-hệ-thống) | Sơ đồ Mermaid luồng Request & luồng xác thực JWT |
| 5 | [🧩 Module Backend](#5--các-module-chính-của-backend) | Bảng 13 package trong `com.sportpark` |
| 6 | [📂 Cấu trúc thư mục](#6--cấu-trúc-thư-mục-dự-án) | Cây thư mục thực tế `backend/`, `frontend/`, `deploy/`, `docs/` |
| 7 | [🚀 Cài đặt & Chạy Local](#7--cài-đặt--chạy-local) | 2 cách chạy nhanh (Docker / thủ công) & xử lý lỗi |
| 8 | [🔐 Tài khoản mẫu (`dev`)](#8--tài-khoản-mẫu-môi-trường-dev) | Thông tin đăng nhập kiểm thử cục bộ |
| 9 | [🌐 Triển khai Production](#9--triển-khai-production) | Docker Compose prod, biến môi trường & HTTPS |
| 10 | [🧪 Kiểm thử & CI](#10--kiểm-thử--tích-hợp-liên-tục-ci) | Bộ Integration Test & GitHub Actions |
| 11 | [📚 Hệ thống tài liệu (`docs/`)](#11--hệ-thống-tài-liệu-dự-án-docs) | Điều hướng nhanh 6 nhóm tài liệu chuẩn báo cáo |
| 12 | [📸 Ảnh minh họa giao diện](#12--ảnh-minh-họa-giao-diện) | Khung chờ ảnh chụp màn hình trong `img/` |
| 13 | [👨‍💻 Thông tin tác giả](#13-%E2%80%8D-thông-tin-tác-giả) | Thông tin sinh viên & đơn vị |

---

## 1. 🎯 Mục tiêu đề tài

- **Số hóa thông tin không gian thể thao công cộng:** Cung cấp dữ liệu công viên, mức độ đông đúc (`CrowdLevel`), vị trí địa lý và môn thể thao phù hợp trên bản đồ số Leaflet.
- **Kết nối cộng đồng người tập:** Cho phép người dùng tạo/đăng ký hoạt động thể thao, tham gia nhóm theo môn yêu thích và nhận thông báo cập nhật.
- **Xây dựng kiến trúc full-stack chuẩn mực:** Tách biệt hoàn toàn Frontend & Backend REST API, xác thực JWT (access token + refresh token xoay vòng), quản lý schema bằng Flyway, kiểm thử tích hợp với Testcontainers và đóng gói triển khai bằng Docker + Nginx.

---

## 2. 👥 Vai trò & Phân quyền tính năng

| Tính năng | Khách (`Guest`) | Thành viên (`USER`) | Quản trị viên (`ADMIN`) |
|---|:---:|:---:|:---:|
| Xem trang chủ, công viên, bản đồ Leaflet | ✅ | ✅ | ✅ |
| Xem hoạt động, nhóm thể thao, tin tức | ✅ | ✅ | ✅ |
| Gửi biểu mẫu liên hệ (có Rate Limiter) | ✅ | ✅ | ✅ |
| Đăng ký / Đăng nhập / Làm mới token JWT | — | ✅ | ✅ |
| Quản lý hồ sơ cá nhân & đổi mật khẩu | — | ✅ | ✅ |
| Đăng ký / Hủy tham gia hoạt động thể thao | — | ✅ | ✅ |
| Tạo / Tham gia nhóm & xem thông báo nhóm | — | ✅ | ✅ |
| Xem thông báo & thống kê cá nhân | — | ✅ | ✅ |
| Truy cập Admin Dashboard (`frontend/admin/`) | — | — | ✅ |
| CRUD Công viên, Hoạt động, Nhóm, Tin tức, User | — | — | ✅ |

---

## 3. 🧰 Công nghệ sử dụng

| Lớp (Layer) | Công nghệ | Phiên bản / Thư viện | Vai trò chính |
|---|---|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java-007396?style=flat-square&logo=openjdk&logoColor=white) | Java `21` | Ngôn ngữ lập trình chính |
| **Framework** | ![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white) | `3.5.0` | REST API, JPA, Security, Validation |
| **Bảo mật** | ![JWT](https://img.shields.io/badge/JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white) | `jjwt 0.12.6` | Access token (15m) & Refresh token (7d, SHA-256) |
| **Cơ sở dữ liệu** | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white) | `16-alpine` | Hệ quản trị CSDL quan hệ |
| **Migration** | ![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white) | `V1` → `V3` | Quản lý phiên bản schema tự động |
| **Frontend** | ![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white) ![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white) ![JS](https://img.shields.io/badge/JS-F7DF1E?style=flat-square&logo=javascript&logoColor=black) | Vanilla JS (Fetch API) | Giao diện người dùng & trang quản trị |
| **Bản đồ** | ![Leaflet](https://img.shields.io/badge/Leaflet-199900?style=flat-square&logo=leaflet&logoColor=white) | Bundled (`vendor/leaflet/`) | Bản đồ tương tác & hiển thị marker công viên |
| **Tài liệu API** | ![Swagger](https://img.shields.io/badge/Swagger_UI-85EA2D?style=flat-square&logo=swagger&logoColor=black) | Springdoc OpenAPI | Giao diện thử API (chỉ bật ở `dev`) |
| **Kiểm thử** | ![JUnit5](https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white) | Testcontainers + Docker | Integration test với PostgreSQL thật |
| **Triển khai & CI** | ![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white) ![Nginx](https://img.shields.io/badge/Nginx-009639?style=flat-square&logo=nginx&logoColor=white) | Docker Compose + GH Actions | Đóng gói 3 container & tự động hóa CI |

---

## 4. 🏗️ Kiến trúc hệ thống

### 4.1 Sơ đồ triển khai tổng thể (Production)

```mermaid
flowchart LR
    U[🌐 Trình duyệt\nNgười dùng / Admin] -->|HTTP / HTTPS| N[🟩 Nginx Container\nweb:80]
    N -->|Static Files\nHTML / CSS / JS / Leaflet| U
    N -->|/api/* Proxy| B[☕ Spring Boot Container\napp:8080 - profile: prod]
    B -->|JDBC + Flyway| D[(🐘 PostgreSQL 16\ndb:5432 - Nội bộ)]
```

### 4.2 Luồng xác thực JWT (Access & Refresh Token)

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant FE as Frontend (api.js)
    participant BE as Backend (AuthController)
    participant DB as PostgreSQL

    User->>FE: Nhập email & mật khẩu
    FE->>BE: POST /api/auth/login
    BE->>DB: Kiểm tra user & giới hạn đăng nhập sai
    BE-->>FE: Access Token (15m) + Refresh Token (7d)
    FE->>BE: Gọi API kèm Authorization: Bearer <token>
    alt Access Token hết hạn (401)
        FE->>BE: POST /api/auth/refresh
        BE->>DB: Xoay vòng & xác thực SHA-256 hash
        BE-->>FE: Cặp token mới
    end
```

---

## 5. 🧩 Các module chính của Backend

| Package (`com.sportpark.*`) | Thành phần tiêu biểu | Chức năng chính |
|---|---|---|
| `auth` | `AuthController`, `AuthService`, `LoginAttemptService`, `TokenHasher` | Đăng ký, đăng nhập, refresh token xoay vòng, đăng xuất, khóa tạm khi sai nhiều lần |
| `user` | `MeController`, `StatsController`, `UserService` | Hồ sơ cá nhân, đổi mật khẩu, thống kê hoạt động |
| `park` | `ParkController`, `ParkSpecifications`, `CrowdLevel` | Tra cứu, lọc công viên, mức độ đông đúc |
| `activity` | `ActivityController`, `ActivityUserController`, `ActivitySpecifications` | Quản lý hoạt động thể thao, bộ lọc động & đăng ký tham gia |
| `group` | `GroupController`, `GroupService`, `GroupAnnouncement` | Nhóm thể thao, chính sách tham gia (`JoinPolicy`), thông báo nhóm |
| `sport` | `SportController`, `Sport` | Danh mục môn thể thao |
| `map` | `MapController`, `MapMarkerDto` | Cung cấp dữ liệu marker cho bản đồ Leaflet |
| `news` | `NewsController`, `NewsDetailDto` | Danh sách & chi tiết tin tức thể thao |
| `notification` | `NotificationController`, `NotificationService` | Quản lý thông báo cá nhân |
| `contact` | `ContactController`, `ContactRateLimiter` | Tiếp nhận liên hệ kèm giới hạn tần suất gửi |
| `admin` | `AdminController`, `AdminService` | API quản trị tổng hợp (dashboard & CRUD) |
| `security` | `SecurityConfig`, `JwtAuthenticationFilter`, `CorsProperties` | Spring Security, xác thực JWT & cấu hình CORS |
| `config` | `OpenApiConfig`, `DevDataSeeder`, `ProductionBootstrap` | Swagger UI (dev), nạp dữ liệu mẫu & tạo admin đầu tiên |

---

## 6. 📂 Cấu trúc thư mục dự án

```text
SportPark/
├── .github/workflows/ci.yml        # Pipeline CI (Maven verify + JS syntax check)
├── backend/
│   ├── src/main/java/com/sportpark/# 13 module nghiệp vụ & cấu hình Spring Boot
│   ├── src/main/resources/
│   │   ├── application*.yml        # Cấu hình chung, profile dev & prod
│   │   └── db/
│   │       ├── bootstrap/          # Dữ liệu khởi tạo tối thiểu (sports.sql)
│   │       ├── migration/          # Flyway SQL: V1, V2, V3
│   │       └── seed/               # Dữ liệu mẫu môi trường dev (dev-seed.sql)
│   ├── src/test/                   # 6 bộ Integration Test (Auth, Public, UserFlow, Admin, Postgres, Smoke)
│   ├── tools/generate-seed.js      # Script hỗ trợ sinh dữ liệu mẫu
│   ├── docker-compose.yml          # Compose chạy DB hoặc cả DB + App (dev)
│   ├── Dockerfile                  # Đóng gói backend JAR
│   ├── pom.xml                     # Quản lý dependency Maven
│   └── README.md                   # Tài liệu chi tiết riêng cho backend
├── frontend/
│   ├── admin/                      # dashboard, parks, activities, groups, news, users
│   ├── css/                        # main.css, admin.css
│   ├── js/                         # api.js, auth.js, common.js, home.js, map.js, admin.js, news.js...
│   ├── vendor/leaflet/             # Thư viện bản đồ Leaflet cục bộ
│   └── *.html                      # index, map, park, activity, group, news, account, login
├── deploy/
│   ├── docker-compose.prod.yml     # 3 container: db, app, web (nginx)
│   ├── nginx.conf                  # Reverse proxy /api/ -> http://app:8080
│   ├── web.Dockerfile              # Build ảnh Nginx phục vụ frontend
│   └── .env.example                # Mẫu biến môi trường production
├── docs/                           # Bộ tài liệu kỹ thuật 6 phần (chi tiết ở mục 11)
├── img/                            # Thư mục lưu ảnh chụp màn hình / banner
├── DEPLOY.md                       # Hướng dẫn triển khai chi tiết
└── README.md                       # Tài liệu tổng quan dự án
```

---

## 7. 🚀 Cài đặt & Chạy Local

### 7.1 So sánh 2 cách chạy

| Tiêu chí | Cách 1: Docker Compose (`full`) | Cách 2: Chạy thủ công (`dev`) |
|---|---|---|
| **Yêu cầu cài đặt** | Chỉ cần **Docker & Docker Compose** | JDK 21 + Maven 3.9+ + Docker |
| **Độ phù hợp** | Chạy thử nhanh, demo | Code, debug trực tiếp trên IntelliJ/VS Code |
| **Cơ sở dữ liệu** | Tự động khởi chạy + seed mẫu | Tự động qua Flyway + seed mẫu |

### 7.2 Các bước thực hiện

**Cách 1 — Chạy toàn bộ Backend & DB bằng Docker:**
```bash
cd backend
docker compose --profile full up --build
```

**Cách 2 — Chạy riêng PostgreSQL + Spring Boot:**
```bash
cd backend
cp .env.example .env                             # Tùy chọn
docker compose up -d db                          # PostgreSQL 16 tại localhost:5432
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Khởi chạy Frontend:**
Mở thư mục `frontend/` bằng **Live Server** (VS Code) — cổng `5500` hoặc `5501` đã được cho phép sẵn trong CORS mặc định.

### 7.3 Bảng địa chỉ truy cập nhanh

| Dịch vụ | URL | Ghi chú |
|---|---|---|
| **Backend API** | `http://localhost:8080` | Khai báo `window.SPORTPARK_API_BASE` nếu đổi cổng |
| **Health Check** | `http://localhost:8080/actuator/health` | Kiểm tra backend đã sẵn sàng |
| **Swagger UI** | `http://localhost:8080/swagger-ui.html` | Chỉ bật ở profile `dev` |
| **Frontend (Live Server)** | `http://127.0.0.1:5501/index.html` | Trang chủ người dùng |

### 7.4 Xử lý nhanh lỗi thường gặp

| Hiện tượng | Cách khắc phục |
|---|---|
| Cổng `5432` đã bị chiếm | Sửa `DB_PORT=5433` trong `backend/.env` và cập nhật `DB_URL` tương ứng |
| Lỗi schema / muốn reset dữ liệu dev | Chạy `cd backend && docker compose down -v && docker compose up -d db` |
| Frontend bị chặn CORS | Thêm origin vào `CORS_ALLOWED_ORIGINS` trong `backend/.env` |

---

## 8. 🔐 Tài khoản mẫu (môi trường `dev`)

| Email | Mật khẩu | Vai trò | Quyền hạn |
|---|---|---|---|
| `haochuvan@example.com` | `123456` | `USER` | Thành viên chuẩn |
| `admin@sportpark.vn` | `admin123` | `ADMIN` | Toàn quyền quản trị hệ thống |

> ⚠️ **Cảnh báo:** Các tài khoản mẫu khác trong `dev-seed.sql` cũng dùng mật khẩu `123456`. **Không bao giờ chạy profile `dev` trên môi trường production.**

---

## 9. 🌐 Triển khai Production

### 9.1 Khởi động nhanh
```bash
cd deploy
cp .env.example .env
# Điền các giá trị bảo mật vào file .env
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

### 9.2 Bảng biến môi trường bắt buộc (`deploy/.env`)

| Biến | Bắt buộc | Mô tả |
|---|:---:|---|
| `PUBLIC_URL` | ✅ | Tên miền chính thức của website (cấu hình CORS) |
| `HTTP_PORT` | ✅ | Cổng mở ra (nên đặt `127.0.0.1:8081` nếu đứng sau Caddy/Traefik) |
| `DB_PASSWORD` | ✅ | Mật khẩu PostgreSQL (tạo bằng `openssl rand -hex 24`) |
| `JWT_SECRET` | ✅ | Khóa ký JWT ≥ 32 ký tự (tạo bằng `openssl rand -base64 48`) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Lần đầu | Tạo tài khoản Admin đầu tiên, **xóa sau khi đăng nhập & đổi mật khẩu** |

Xem thêm hướng dẫn sao lưu, cập nhật và cấu hình HTTPS tại [`DEPLOY.md`](DEPLOY.md).

---

## 10. 🧪 Kiểm thử & Tích hợp liên tục (CI)

| Thành phần | Lệnh thực thi | Công cụ |
|---|---|---|
| **Backend Integration Tests** | `cd backend && mvn -B verify` | JUnit 5 + Testcontainers (cần Docker) |
| **Frontend JS Syntax Check** | `for f in frontend/js/*.js; do node --check "$f" || exit 1; done` | Node.js 22 |
| **GitHub Actions CI** | Tự động khi `push` / `pull_request` | [`.github/workflows/ci.yml`](.github/workflows/ci.yml) |

Các bộ kiểm thử tích hợp hiện có trong `backend/src/test/`:
`AuthIntegrationTest` • `PublicApiIntegrationTest` • `UserFlowIntegrationTest` • `AdminIntegrationTest` • `PostgresIntegrationTest` • `SchemaAndSeedSmokeTest`.

---

## 11. 📚 Hệ thống tài liệu dự án (`docs/`)

| Nhóm tài liệu | Nội dung | Liên kết nhanh |
|---|---|---|
| **01. Yêu cầu (Requirements)** | Đặc tả, Use Case, User Story, Sitemap | [`SRS.md`](docs/01-requirements/SRS.md) · [`use-cases.md`](docs/01-requirements/use-cases.md) · [`user-stories.md`](docs/01-requirements/user-stories.md) · [`sitemap.md`](docs/01-requirements/sitemap.md) |
| **02. Kiến trúc (Architecture)** | Kiến trúc tổng thể, bảo mật, thư mục | [`system-architecture.md`](docs/02-architecture/system-architecture.md) · [`security-and-auth.md`](docs/02-architecture/security-and-auth.md) · [`folder-structure.md`](docs/02-architecture/folder-structure.md) |
| **03. Cơ sở dữ liệu (Database)** | Sơ đồ ERD, Schema, Migration | [`erd.md`](docs/03-database/erd.md) · [`database-schema.md`](docs/03-database/database-schema.md) · [`migration-guide.md`](docs/03-database/migration-guide.md) |
| **04. API & Luồng xử lý** | Danh sách Endpoint, Sequence, Activity | [`api-endpoints.md`](docs/04-api-and-flows/api-endpoints.md) · [`sequence-diagrams.md`](docs/04-api-and-flows/sequence-diagrams.md) · [`activity-diagrams.md`](docs/04-api-and-flows/activity-diagrams.md) |
| **05. Kiểm thử (Testing)** | Kế hoạch, Test Case, Postman | [`test-plan.md`](docs/05-testing/test-plan.md) · [`test-cases.md`](docs/05-testing/test-cases.md) · [`postman-collection.json`](docs/05-testing/postman-collection.json) |
| **06. Triển khai & Sử dụng** | Setup local, Deployment, HDSD | [`setup-local.md`](docs/06-deployment-and-usage/setup-local.md) · [`deployment.md`](docs/06-deployment-and-usage/deployment.md) · [`user-guide.md`](docs/06-deployment-and-usage/user-guide.md) |

---

## 12. 📸 Ảnh minh họa giao diện

> Lưu ảnh chụp màn hình vào thư mục `img/` với đúng tên bên dưới để tự động hiển thị trên GitHub:

| Trang chủ (`img/home.png`) | Bản đồ công viên (`img/map.png`) |
| :---: | :---: |
| `![Trang chủ](img/home.png)` | `![Bản đồ](img/map.png)` |
| **Chi tiết hoạt động (`img/activity.png`)** | **Trang quản trị (`img/admin.png`)** |
| `![Hoạt động](img/activity.png)` | `![Admin Dashboard](img/admin.png)` |

---

## 13. 👨‍💻 Thông tin tác giả

| Thông tin | Chi tiết |
|---|---|
| **Họ và tên** | Chu Văn Hào |
| **Đơn vị** | Trường Công nghệ Thông tin và Truyền thông (SoICT) — Đại học Bách khoa Hà Nội (HUST) |
| **Loại dự án** | Đồ án / Dự án web full-stack cá nhân |

---

<div align="center">
  <sub>Xây dựng bằng ☕ Spring Boot, 🐘 PostgreSQL, 🗺️ Leaflet và 🐳 Docker</sub>
</div>

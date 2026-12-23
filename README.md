<div align="center">

# SportPark

**Nền tảng khám phá công viên, bản đồ tương tác, nhóm và hoạt động thể thao tại Hà Nội**

![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Docker-4169E1?logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migrations-CC0200?logo=flyway&logoColor=white)
![Frontend](https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JS-F7DF1E?logo=javascript&logoColor=black)
![Leaflet](https://img.shields.io/badge/Map-Leaflet-199900?logo=leaflet&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)

> ⚠️ *Thông tin giấy phép (`LICENSE`), đường dẫn demo trực tuyến và ảnh chụp màn hình chưa được cung cấp trong repository hiện tại.*

</div>

---

## Mục lục

- [Tổng quan](#tổng-quan)
- [Tính năng](#tính-năng)
- [Ảnh chụp màn hình / Demo](#ảnh-chụp-màn-hình--demo)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
- [Cấu trúc thư mục](#cấu-trúc-thư-mục)
- [Bắt đầu nhanh (Getting Started)](#bắt-đầu-nhanh-getting-started)
- [Biến môi trường](#biến-môi-trường)
- [Tài liệu API](#tài-liệu-api)
- [Thiết kế cơ sở dữ liệu](#thiết-kế-cơ-sở-dữ-liệu)
- [Hướng dẫn sử dụng](#hướng-dẫn-sử-dụng)
- [Kiểm thử](#kiểm-thử)
- [Triển khai (Deployment)](#triển-khai-deployment)
- [Quy chuẩn phát triển](#quy-chuẩn-phát-triển)
- [Lộ trình phát triển (Roadmap)](#lộ-trình-phát-triển-roadmap)
- [Đóng góp (Contributing)](#đóng-góp-contributing)
- [Giấy phép](#giấy-phép)
- [Tác giả & Tài liệu liên quan](#tác-giả--tài-liệu-liên-quan)
- [Liên hệ](#liên-hệ)

---

## Tổng quan

**SportPark** là ứng dụng web full-stack hỗ trợ người dân khám phá công viên, tra cứu bản đồ tương tác, tham gia các nhóm thể thao và đăng ký hoạt động ngoài trời tại Hà Nội. Hệ thống cung cấp đầy đủ luồng nghiệp vụ cho **người dùng cuối (USER)** và **quản trị viên (ADMIN)**.

- **Vấn đề giải quyết:** Thông tin về công viên, sân bãi, nhóm tập luyện và các hoạt động thể thao cộng đồng thường phân tán, khó tìm kiếm và đăng ký tập trung.
- **Mục tiêu:** Xây dựng nền tảng tập trung với REST API bảo mật (JWT), cơ sở dữ liệu quan hệ quản lý phiên bản bằng Flyway, giao diện web đa trang kết hợp bản đồ Leaflet và khả năng đóng gói/triển khai qua Docker.
- **Đối tượng người dùng:**
  - Người dân / người yêu thể thao tìm kiếm công viên, nhóm và hoạt động tại Hà Nội.
  - Quản trị viên hệ thống quản lý công viên, hoạt động, nhóm, tin tức và người dùng.
- **Điểm nổi bật:**
  - Xác thực & phân quyền chặt chẽ bằng **Spring Security + JWT** (access token & refresh token có băm `TokenHasher` và giới hạn đăng nhập `LoginAttemptService`).
  - Lọc và truy vấn động phía backend thông qua JPA Specifications (`ParkSpecifications`, `ActivitySpecifications`).
  - Tài liệu kỹ thuật đầy đủ đi kèm trong thư mục `docs/` (SRS, Use Case, ERD, Sequence/Activity Diagrams, Postman Collection, hướng dẫn triển khai).

---

## Tính năng

Phân nhóm theo các module đã xác minh từ cấu trúc mã nguồn (`backend/src/main/java/com/sportpark/` và `frontend/`):

| Module | Tính năng chính | Trạng thái |
| :--- | :--- | :---: |
| **Auth & Security** | Đăng ký, đăng nhập, làm mới token (refresh token), đăng xuất, giới hạn số lần đăng nhập sai, phân quyền `USER` / `ADMIN` | ✅ |
| **User & Profile** | Xem/cập nhật hồ sơ cá nhân (`MeController`), đổi mật khẩu, xem thống kê cá nhân (`StatsController`) | ✅ |
| **Parks** | Danh sách công viên, tìm kiếm/lọc động (`ParkSpecifications`), xem chi tiết công viên và mức độ đông đúc (`CrowdLevel`) | ✅ |
| **Map** | Bản đồ tương tác dùng thư viện Leaflet cục bộ (`frontend/vendor/leaflet/`), API trả về marker (`MapController`) | ✅ |
| **Activities** | Duyệt và lọc hoạt động thể thao (`ActivitySpecifications`), đăng ký/hủy đăng ký tham gia (`ActivityUserController`) | ✅ |
| **Groups** | Quản lý nhóm thể thao (`SportGroup`), chính sách tham gia (`JoinPolicy`), thành viên (`GroupMember`), thông báo nhóm (`GroupAnnouncement`) | ✅ |
| **Sports** | Danh mục môn thể thao (`SportController`) được nạp dữ liệu khởi tạo (`db/bootstrap/sports.sql`) | ✅ |
| **News** | Xem danh sách và chi tiết tin tức (`NewsController`) theo trạng thái xuất bản (`PublishStatus`) | ✅ |
| **Notifications** | Xem và quản lý thông báo người dùng (`NotificationController`), có migration phân loại thông báo (`V3__notification_category.sql`) | ✅ |
| **Contact** | Gửi liên hệ/phản hồi (`ContactController`) có giới hạn tần suất gửi (`ContactRateLimiter`) | ✅ |
| **Admin Portal** | Bảng điều khiển quản trị công viên, hoạt động, nhóm, tin tức, người dùng (`AdminController`, `frontend/admin/*.html`) | ✅ |

---

## Ảnh chụp màn hình / Demo

> **Chưa được cung cấp:** Thư mục `img/` trong repository hiện đang trống và chưa có đường dẫn video/live demo xác thực. Sau khi bổ sung ảnh chụp màn hình vào `img/`, hãy cập nhật mục này với đường dẫn tương đối chính xác.

---

## Công nghệ sử dụng

| Nhóm | Công nghệ | Mục đích | Ghi chú |
| :--- | :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, JavaScript (ES6+) | Xây dựng giao diện đa trang và giao tiếp REST API | Dùng `fetch` qua `frontend/js/api.js` |
| **Bản đồ** | Leaflet | Hiển thị bản đồ công viên tương tác | Đóng gói sẵn tại `frontend/vendor/leaflet/` |
| **Backend** | Java 21, Spring Boot 3.5.0 | Xây dựng REST API và xử lý nghiệp vụ | Quản lý build bằng Apache Maven (`backend/pom.xml`) |
| **Database** | PostgreSQL | Lưu trữ dữ liệu quan hệ | Chạy trong Docker Compose |
| **Migration** | Flyway | Quản lý phiên bản schema tự động | `V1__init_schema.sql` → `V3__notification_category.sql` |
| **Auth & Security** | Spring Security, JWT | Xác thực không trạng thái (stateless) và phân quyền | Access token, refresh token, CORS |
| **API Docs** | OpenAPI / Swagger UI | Sinh tài liệu và thử nghiệm API trực tiếp | Cấu hình tại `OpenApiConfig.java` |
| **Testing** | JUnit 5 (Integration Tests) | Kiểm thử tích hợp và smoke test | Xem thư mục `backend/src/test/java/com/sportpark/` |
| **DevOps & Deploy** | Docker, Docker Compose, Nginx, GitHub Actions | Đóng gói, reverse proxy và CI | `deploy/` và `.github/workflows/ci.yml` |

---

## Kiến trúc hệ thống

SportPark được tổ chức theo kiến trúc **Client–Server phân lớp** với Frontend tĩnh tách biệt hoàn toàn khỏi Backend REST API. Trong môi trường production (`deploy/`), **Nginx** phục vụ các tệp tĩnh của `frontend/` đồng thời làm reverse proxy chuyển tiếp các request API vào container `api`.

```mermaid
flowchart LR
    Client["Trình duyệt người dùng"] -->|"HTTP/HTTPS"| Web["Nginx Web Server\n(deploy/nginx.conf + frontend/)"]
    Web -->|"Static files (HTML/CSS/JS/Leaflet)"| Client
    Web -->|"Reverse Proxy (/api/*)"| API["Spring Boot REST API\n(backend/ - Java 21)"]
    API -->|"Spring Security + JWT"| Sec["Auth / CORS / Rate Limit"]
    API -->|"JPA / Flyway"| DB[("PostgreSQL Database")]
```

### Luồng xử lý chính tại Backend

Mỗi domain (như `park`, `activity`, `group`, `auth`, `admin`) được module hóa rõ ràng theo mô hình:
- **Controller:** Tiếp nhận HTTP request, validate đầu vào và trả về DTO / `PageResponse`.
- **Service:** Thực thi nghiệp vụ, kiểm tra quyền và giao dịch (transaction).
- **Repository / Specifications:** Truy vấn PostgreSQL qua Spring Data JPA.
- **Exception Handling:** Chuẩn hóa lỗi tập trung qua `GlobalExceptionHandler` và `ProblemResponseWriter`.

Tài liệu chi tiết về kiến trúc được lưu tại:
- [`docs/02-architecture/system-architecture.md`](docs/02-architecture/system-architecture.md)
- [`docs/02-architecture/security-and-auth.md`](docs/02-architecture/security-and-auth.md)
- [`docs/02-architecture/folder-structure.md`](docs/02-architecture/folder-structure.md)

---

## Cấu trúc thư mục

```text
SportPark/
├── .github/
│   └── workflows/
│       └── ci.yml                       # Pipeline kiểm tra CI trên GitHub Actions
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/sportpark/
│   │   │   │   ├── activity/            # Quản lý hoạt động & đăng ký tham gia
│   │   │   │   ├── admin/               # API quản trị hệ thống
│   │   │   │   ├── auth/                # Xác thực, refresh token, login attempt
│   │   │   │   ├── common/              # Exception handler, phân trang, enum dùng chung
│   │   │   │   ├── config/              # OpenAPI, DevDataSeeder, ProductionBootstrap
│   │   │   │   ├── contact/             # Liên hệ & rate limiter
│   │   │   │   ├── group/               # Nhóm thể thao, thành viên, thông báo nhóm
│   │   │   │   ├── map/                 # API marker cho bản đồ
│   │   │   │   ├── news/                # Tin tức
│   │   │   │   ├── notification/        # Thông báo người dùng
│   │   │   │   ├── park/                # Công viên & bộ lọc Specifications
│   │   │   │   ├── security/            # Spring Security, JWT filter, CORS
│   │   │   │   ├── sport/               # Danh mục môn thể thao
│   │   │   │   ├── user/                # Hồ sơ cá nhân, đổi mật khẩu, thống kê
│   │   │   │   └── SportParkApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml      # Cấu hình chung
│   │   │       ├── application-dev.yml  # Cấu hình môi trường dev
│   │   │       ├── application-prod.yml # Cấu hình môi trường production
│   │   │       └── db/
│   │   │           ├── bootstrap/       # Dữ liệu khởi tạo bắt buộc (sports.sql)
│   │   │           ├── migration/       # Flyway migrations (V1 → V3)
│   │   │           └── seed/            # Dữ liệu mẫu dev (dev-seed.sql)
│   │   └── test/java/com/sportpark/     # Bộ kiểm thử tích hợp & smoke tests
│   ├── tools/
│   │   └── generate-seed.js             # Script sinh dữ liệu mẫu
│   ├── .env.example                     # Mẫu biến môi trường cho backend
│   ├── Dockerfile                       # Image build backend
│   ├── docker-compose.yml               # Chạy PostgreSQL / dịch vụ local
│   ├── pom.xml                          # Cấu hình dependencies Maven
│   └── README.md                        # Tài liệu kỹ thuật riêng của backend
├── deploy/
│   ├── .env.example                     # Mẫu biến môi trường cho production
│   ├── docker-compose.prod.yml          # Orchestration db + api + web
│   ├── nginx.conf                       # Cấu hình Nginx reverse proxy & static files
│   └── web.Dockerfile                   # Image build frontend + Nginx
├── docs/
│   ├── 01-requirements/                 # SRS, User Stories, Use Cases, Sitemap
│   ├── 02-architecture/                 # Kiến trúc hệ thống, bảo mật, cấu trúc thư mục
│   ├── 03-database/                     # ERD, schema, hướng dẫn migration
│   ├── 04-api-and-flows/                # Danh sách API, Sequence & Activity diagrams
│   ├── 05-testing/                      # Test plan, test cases, Postman collection
│   └── 06-deployment-and-usage/         # Hướng dẫn setup local, deploy, sử dụng
├── frontend/
│   ├── admin/                           # Giao diện quản trị (dashboard, parks, groups, activities, news, users)
│   ├── css/                             # Stylesheet (main.css, admin.css)
│   ├── js/                              # Logic client (api.js, auth.js, map.js, admin.js, ...)
│   ├── vendor/leaflet/                  # Thư viện bản đồ Leaflet cục bộ
│   └── *.html                           # Các trang chính (index, map, park, activity, group, news, login, account)
├── img/                                 # Thư mục chứa ảnh (hiện đang trống)
├── DEPLOY.md                            # Hướng dẫn triển khai nhanh
└── README.md                            # Tài liệu tổng quan dự án (file này)
```

---

## Bắt đầu nhanh (Getting Started)

### 1. Yêu cầu tiên quyết (Prerequisites)

- **Docker Desktop** (Windows/macOS) hoặc **Docker Engine + Compose plugin** (Linux).
- **Trình duyệt hiện đại** (Chrome, Edge, Firefox...).
- *(Tùy chọn, nếu chạy trực tiếp không qua Docker cho backend)*: **Java 21 (JDK 21)** và **Apache Maven**.

### 2. Clone repository

```bash
git clone <URL-REPOSITORY-CUA-BAN>
cd SportPark
```

> *Lưu ý: Do URL repository GitHub chính thức chưa được cung cấp trong mã nguồn, vui lòng thay `<URL-REPOSITORY-CUA-BAN>` bằng đường dẫn repo thực tế của bạn.*

### 3. Cấu hình biến môi trường

Sao chép file mẫu cho môi trường phát triển cục bộ:

```bash
cp backend/.env.example backend/.env
```

Mở `backend/.env` và cập nhật các giá trị phù hợp (không commit file `.env` lên Git).

### 4. Khởi động Database & Backend bằng Docker Compose

Tại thư mục gốc dự án:

```bash
cd backend
docker compose up -d
```

Flyway sẽ tự động chạy các script migration (`V1__init_schema.sql`, `V2__auth_and_profile.sql`, `V3__notification_category.sql`) khi ứng dụng khởi động. Ở profile `dev`, dữ liệu mẫu sẽ được nạp qua `DevDataSeeder` / `db/seed/dev-seed.sql`.

### 5. Mở Frontend

- **Cách nhanh nhất:** Mở trực tiếp file `frontend/index.html` bằng trình duyệt.
- **Cách khuyên dùng (tránh lỗi CORS/path):** Cài extension **Live Server** trong Visual Studio Code, chuột phải vào `frontend/index.html` và chọn **Open with Live Server**.

### 6. Build production & Chạy kiểm thử

Nếu đã cài Java 21 và Maven tại thư mục `backend/`:

```bash
# Chạy toàn bộ test
mvn test

# Đóng gói file JAR production (bỏ qua test nếu chỉ cần build nhanh)
mvn clean package -DskipTests
```

---

## Biến môi trường

Các biến môi trường được quản lý qua tệp mẫu `backend/.env.example` (local) và `deploy/.env.example` (production). Tuyệt đối không đưa mật khẩu hoặc khóa bí mật thật vào Git.

| Biến môi trường | Mục đích | Ví dụ an toàn | Mức độ |
| :--- | :--- | :--- | :---: |
| `POSTGRES_DB` | Tên cơ sở dữ liệu PostgreSQL | `sportpark` | Bắt buộc |
| `POSTGRES_USER` | Tài khoản kết nối PostgreSQL | `sportpark_user` | Bắt buộc |
| `POSTGRES_PASSWORD` | Mật khẩu kết nối PostgreSQL | `<strong-password>` | Bắt buộc |
| `JWT_SECRET` | Khóa bí mật ký JWT (tối thiểu 32 ký tự) | `<random-32+-char-secret>` | Bắt buộc |
| `CORS_ALLOWED_ORIGINS` | Danh sách origin frontend được phép gọi API | `http://localhost:5500` hoặc `https://your-domain.com` | Tùy chọn / Khuyến nghị |

> *Ghi chú: Vui lòng đối chiếu đầy đủ danh sách khóa và giá trị mặc định trong `backend/.env.example` và `deploy/.env.example` trước khi chạy trên môi trường thực tế.*

---

## Tài liệu API

Backend cung cấp tài liệu API tương tác thông qua **OpenAPI / Swagger UI** (cấu hình tại `OpenApiConfig.java`). Ngoài ra, toàn bộ endpoint chi tiết đã được tài liệu hóa trong:
- [`docs/04-api-and-flows/api-endpoints.md`](docs/04-api-and-flows/api-endpoints.md)
- [`docs/05-testing/postman-collection.json`](docs/05-testing/postman-collection.json)

### Tổng quan các nhóm Controller

| Module | Controller | Chức năng chính |
| :--- | :--- | :--- |
| Auth | `AuthController` | Đăng ký, đăng nhập, refresh token, đăng xuất |
| User | `MeController`, `StatsController` | Quản lý hồ sơ cá nhân, đổi mật khẩu, thống kê |
| Parks | `ParkController` | Tra cứu danh sách và chi tiết công viên |
| Map | `MapController` | Cung cấp dữ liệu marker cho bản đồ |
| Activities | `ActivityController`, `ActivityUserController` | Danh sách hoạt động và luồng đăng ký tham gia |
| Groups | `GroupController` | Quản lý nhóm thể thao, thành viên và thông báo |
| Sports | `SportController` | Danh mục các môn thể thao |
| News | `NewsController` | Danh sách và chi tiết tin tức |
| Notifications | `NotificationController` | Thông báo của người dùng |
| Contact | `ContactController` | Gửi form liên hệ (có rate limit) |
| Admin | `AdminController` | Các API quản trị dành cho `ADMIN` |

*Do không tự suy diễn path/status code khi chưa đọc từng annotation trong từng Controller, vui lòng xem chi tiết request/response body và HTTP status codes trong [`docs/04-api-and-flows/api-endpoints.md`](docs/04-api-and-flows/api-endpoints.md) hoặc Swagger UI khi chạy backend.*

---

## Thiết kế cơ sở dữ liệu

Cơ sở dữ liệu sử dụng **PostgreSQL**, được quản lý schema theo phiên bản bằng **Flyway**:
- `V1__init_schema.sql` — Khởi tạo schema cốt lõi.
- `V2__auth_and_profile.sql` — Bổ sung các trường xác thực và hồ sơ người dùng.
- `V3__notification_category.sql` — Bổ sung phân loại thông báo.

Các thực thể (entity) chính đã xác minh từ mã nguồn:
- `User`, `RefreshToken`
- `Sport`, `Park`
- `Activity`, `ActivityRegistration`
- `SportGroup`, `GroupMember`, `GroupAnnouncement`
- `News`, `Notification`, `ContactMessage`

Tài liệu chi tiết & ERD đầy đủ xem tại:
- [`docs/03-database/erd.md`](docs/03-database/erd.md)
- [`docs/03-database/database-schema.md`](docs/03-database/database-schema.md)
- [`docs/03-database/migration-guide.md`](docs/03-database/migration-guide.md)

---

## Hướng dẫn sử dụng

1. Khởi động hệ thống theo hướng dẫn ở mục [Bắt đầu nhanh](#bắt-đầu-nhanh-getting-started).
2. Truy cập `index.html` để xem trang chủ hoặc `map.html` để khám phá công viên trên bản đồ Leaflet.
3. Đăng ký hoặc đăng nhập tại `login.html`, sau đó quản lý hồ sơ tại `account.html`.
4. Khám phá và đăng ký hoạt động tại `activity.html` hoặc tham gia nhóm tại `group.html`.
5. Người dùng có quyền `ADMIN` có thể truy cập bảng điều khiển tại `frontend/admin/dashboard.html`.

Chi tiết từng luồng thao tác được ghi trong [`docs/06-deployment-and-usage/user-guide.md`](docs/06-deployment-and-usage/user-guide.md).

---

## Kiểm thử

Dự án có sẵn các lớp kiểm thử tích hợp (Integration Tests) và smoke test tại `backend/src/test/java/com/sportpark/`:
- `AuthIntegrationTest.java`
- `PublicApiIntegrationTest.java`
- `UserFlowIntegrationTest.java`
- `AdminIntegrationTest.java`
- `SchemaAndSeedSmokeTest.java`
- `PostgresIntegrationTest.java`

Chạy kiểm thử từ thư mục `backend/`:

```bash
mvn test
```

> *Số liệu test coverage (ví dụ JaCoCo %) chưa được cung cấp trong repository.*

Tài liệu kiểm thử chi tiết:
- [`docs/05-testing/test-plan.md`](docs/05-testing/test-plan.md)
- [`docs/05-testing/test-cases.md`](docs/05-testing/test-cases.md)
- [`docs/05-testing/postman-collection.json`](docs/05-testing/postman-collection.json)

---

## Triển khai (Deployment)

Dự án đã có sẵn cấu hình Docker Compose production tại thư mục `deploy/` (gồm `db`, `api`, `web` chạy Nginx).

```bash
# 1. Tạo file môi trường production
cp deploy/.env.example deploy/.env
# Chỉnh sửa các mật khẩu mạnh và JWT_SECRET trong deploy/.env

# 2. Build và khởi chạy toàn bộ stack
docker compose -f deploy/docker-compose.prod.yml --env-file deploy/.env up -d --build

# 3. Kiểm tra trạng thái container
docker compose -f deploy/docker-compose.prod.yml ps
```

Xem hướng dẫn chi tiết từng bước (dành cả cho người mới) tại [`DEPLOY.md`](DEPLOY.md) và [`docs/06-deployment-and-usage/deployment.md`](docs/06-deployment-and-usage/deployment.md).

---

## Quy chuẩn phát triển

- **Kiến trúc backend:** Tuân thủ cấu trúc phân module theo domain (`controller`, `service`, `repository`, `dto`/`model`).
- **Thay đổi database:** Luôn tạo file migration Flyway mới (`V{n}__{mo_ta}.sql`), không chỉnh sửa file migration cũ đã chạy.
- **Bảo mật:** Không commit file `.env`, API key, mật khẩu hoặc token thật lên repository.
- **CI:** Đảm bảo pipeline trong `.github/workflows/ci.yml` vượt qua trước khi hợp nhất nhánh.

---

## Lộ trình phát triển (Roadmap)

- [x] Khởi tạo kiến trúc backend Spring Boot, PostgreSQL và Flyway migrations (`V1` → `V3`).
- [x] Xác thực JWT (access/refresh token) và phân quyền `USER` / `ADMIN`.
- [x] Hệ thống API công khai cho công viên, hoạt động, nhóm, tin tức và bản đồ.
- [x] Giao diện người dùng đa trang tích hợp bản đồ Leaflet và trang quản trị Admin.
- [x] Đóng gói Docker Compose cho môi trường local và production (Nginx).
- [x] Bộ kiểm thử tích hợp và bộ tài liệu `docs/`.
- [ ] Bổ sung ảnh chụp màn hình giao diện thực tế vào `img/` và đường dẫn live demo.
- [ ] Bổ sung tệp `LICENSE` xác định rõ giấy phép mã nguồn mở.

---

## Đóng góp (Contributing)

1. Fork repository.
2. Tạo nhánh tính năng mới: `git checkout -b feature/<ten-tinh-nang>`.
3. Commit thay đổi rõ ràng: `git commit -m "feat: mô tả ngắn gọn"`.
4. Đẩy nhánh lên remote: `git push origin feature/<ten-tinh-nang>`.
5. Mở **Pull Request** kèm mô tả thay đổi và cách kiểm thử.

---

## Giấy phép

> **Chưa được cung cấp:** Repository hiện tại chưa có tệp `LICENSE`. Vui lòng xác nhận loại giấy phép mong muốn trước khi phân phối công khai.

---

## Tác giả & Tài liệu liên quan

- **Repository:** SportPark (Full-stack Web Application).
- **Tài liệu nội bộ:**
  - [`backend/README.md`](backend/README.md)
  - [`DEPLOY.md`](DEPLOY.md)
  - [`docs/01-requirements/SRS.md`](docs/01-requirements/SRS.md)

---

## Liên hệ

Thông tin liên hệ của tác giả / đường dẫn GitHub chính thức chưa được khai báo trong mã nguồn. Vui lòng cập nhật tại mục này trước khi công khai repository.

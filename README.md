<p align="center"><img src="docs/assets/logo.svg" alt="SportPark" width="420"></p>

<h1 align="center">SportPark</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F" alt="Spring Boot 3.5">
  <img src="https://img.shields.io/badge/PostgreSQL-16-4169E1" alt="PostgreSQL 16">
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED" alt="Docker Compose">
</p>

**SportPark** là website giúp người dân tìm công viên, hoạt động và nhóm thể thao phong trào gần mình. Người chơi có thể đăng ký tham gia hoạt động và gia nhập câu lạc bộ, còn quản trị viên quản lý toàn bộ nội dung trên một khu vực riêng. Điểm nổi bật là tìm kiếm tiếng Việt không cần gõ dấu và bản đồ hoạt động tương tác.

![Trang chủ SportPark](docs/assets/screenshots/index.png)

---

## ✨ Tính năng chính

- 🔐 **Tài khoản:** đăng ký, đăng nhập bằng JWT, phân quyền người dùng và quản trị, sửa hồ sơ, đổi mật khẩu.
- 🌳 **Công viên:** xem địa chỉ (theo đơn vị hành chính 2 cấp), mô tả, hình ảnh, cơ sở vật chất, giờ mở cửa.
- 🏃 **Hoạt động:** tìm, lọc theo môn, địa điểm, trình độ, chi phí, thời gian và đăng ký tham gia.
- 👥 **Nhóm / CLB:** xem thông tin, xin gia nhập, quản lý thành viên.
- 🗺️ **Bản đồ tương tác:** hiển thị hoạt động theo vị trí công viên (Leaflet).
- 📰 **Tin tức:** đọc và tìm kiếm bài viết.
- 🔎 **Tìm kiếm không dấu:** gõ `cau giay` vẫn ra *Cầu Giấy*.
- 🛠️ **Quản trị:** thêm, sửa, ẩn, xóa công viên, hoạt động, nhóm, tin tức và người dùng.

### 🧭 Roadmap (định hướng, chưa thực hiện)

- [ ] Thư viện nhiều ảnh cho mỗi công viên
- [ ] Lọc công viên theo cơ sở vật chất và giờ đang mở cửa
- [ ] Người dùng đánh giá công viên

---

## 🧰 Công nghệ sử dụng

| Lớp | Công nghệ |
|---|---|
| **Frontend** | HTML, CSS, JavaScript thuần, Leaflet |
| **Backend** | Java 21, Spring Boot 3.5 (Web, Security, Data JPA) |
| **Database** | PostgreSQL 16, Flyway |
| **Xác thực** | JWT (access token và refresh token) |
| **Công cụ** | Maven, Docker Compose, Swagger UI, Testcontainers |

---

## 📁 Cấu trúc thư mục

```
SportPark/
├── backend/              # REST API Spring Boot và docker-compose.yml để chạy local
│   ├── src/main/java/    # Mã nguồn Java, chia theo chức năng (park, activity, group...)
│   ├── src/main/resources/db/  # Migration Flyway và dữ liệu mẫu
│   └── src/test/         # Kiểm thử
├── frontend/             # Giao diện người dùng (HTML, CSS, JS)
│   └── admin/            # Trang quản trị
├── deploy/               # Cấu hình triển khai production (Nginx, Docker)
├── docs/                 # Tài liệu yêu cầu, kiến trúc, CSDL, API, kiểm thử
└── img/                  # Hình ảnh của dự án
```

---

## 🚀 Cài đặt và chạy dự án

### 1. Cài sẵn 3 phần mềm

| Phần mềm | Dùng để |
|---|---|
| [Git](https://git-scm.com/downloads) | Tải mã nguồn |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Chạy database và backend |
| [VS Code](https://code.visualstudio.com/) + extension **Live Server** | Chạy giao diện web |

> 💡 **Không cần** cài Java, Maven, Node.js hay PostgreSQL. Docker lo phần này.

### 2. Tải mã nguồn

```bash
git clone https://github.com/CVH1726/SportPark.git
cd SportPark
```

Nếu bạn nhận file `.zip` thì giải nén rồi mở thư mục `SportPark`.

### 3. Chạy database và backend

Mở **Docker Desktop**, đợi đến khi hiện *Engine running*, rồi chạy:

```bash
cd backend
docker compose --profile full up -d --build
```

Lần đầu cần Internet và có thể mất vài phút. Kiểm tra bằng cách mở <http://localhost:8080/actuator/health>. Thấy `"status":"UP"` là backend đã sẵn sàng (khởi động mất khoảng vài chục giây).

Database được tạo bảng và nạp dữ liệu mẫu tự động.

### 4. Chạy giao diện

1. Trong VS Code, chọn **File → Open Folder** và mở thư mục `SportPark`.
2. Mở file `frontend/index.html`.
3. Bấm **Go Live** ở góc dưới bên phải.

Trang web sẽ mở tại <http://127.0.0.1:5500/frontend/index.html> (cổng có thể là 5501).

<details>
<summary>Không dùng VS Code? (cần có Python)</summary>

```bash
cd frontend
python -m http.server 5500
```

Rồi mở <http://localhost:5500>.
</details>

> ⚠️ Đừng nhấp đúp để mở file HTML. Trang cần được chạy qua web server thì mới gọi được backend.

### 5. Đăng nhập thử

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Quản trị | `admin@sportpark.vn` | `admin123` |
| Người dùng | `haochuvan@example.com` | `123456` |

Trang quản trị: mở `frontend/admin/dashboard.html` sau khi đăng nhập bằng tài khoản quản trị.

> Các tài khoản này chỉ dành cho chạy thử trên máy cá nhân.

### ⚙️ Biến môi trường (không bắt buộc)

Dự án chạy được ngay với giá trị mặc định. Chỉ tạo `.env` khi cần đổi, ví dụ cổng database bị trùng:

```bash
cd backend
cp .env.example .env
```

| Biến | Ý nghĩa |
|---|---|
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | Thông tin database |
| `DB_PORT` | Cổng PostgreSQL trên máy, đổi thành `5433` nếu `5432` đã bị chiếm |
| `JWT_SECRET` | Khóa ký token, tối thiểu 32 ký tự, **bắt buộc đổi khi triển khai thật** |
| `CORS_ALLOWED_ORIGINS` | Địa chỉ frontend được phép gọi API |

Khi chạy bằng Docker, backend tự nối database qua mạng nội bộ nên không cần khai báo database URL. Nếu chạy backend bằng Maven và đã đổi cổng, đặt biến môi trường `DB_URL=jdbc:postgresql://localhost:5433/sportpark`.

### 🧯 Lệnh thường dùng và lỗi hay gặp

Chạy trong thư mục `backend`:

| Việc cần làm | Lệnh |
|---|---|
| Xem log backend | `docker compose logs -f app` |
| Tắt (giữ dữ liệu) | `docker compose --profile full down` |
| Chạy lại sau khi sửa code | `docker compose --profile full up -d --build` |
| Xóa sạch dữ liệu để nạp lại | `docker compose --profile full down -v` ⚠️ |

| Hiện tượng | Cách xử lý |
|---|---|
| `port is already allocated` | Tắt chương trình đang dùng cổng 8080, hoặc đổi `DB_PORT` nếu trùng cổng database |
| Web hiện dữ liệu cũ hoặc không đăng nhập được | Kiểm tra backend ở bước 3, rồi bấm `Ctrl + F5` |

---

## 📚 Tài liệu và API

| Nội dung | Đường dẫn |
|---|---|
| Mục lục tài liệu | [docs/README.md](docs/README.md) |
| Yêu cầu phần mềm (SRS) | [docs/01-requirements/SRS.md](docs/01-requirements/SRS.md) |
| Kiến trúc hệ thống | [docs/02-architecture/system-architecture.md](docs/02-architecture/system-architecture.md) |
| Sơ đồ ERD | [docs/03-database/erd.md](docs/03-database/erd.md) |
| Danh sách API | [docs/04-api-and-flows/api-endpoints.md](docs/04-api-and-flows/api-endpoints.md) |
| Kế hoạch kiểm thử | [docs/05-testing/test-plan.md](docs/05-testing/test-plan.md) |
| Hướng dẫn sử dụng | [docs/06-deployment-and-usage/user-guide.md](docs/06-deployment-and-usage/user-guide.md) |
| Hướng dẫn backend | [backend/README.md](backend/README.md) |
| Swagger UI (khi đang chạy) | <http://localhost:8080/swagger-ui.html> |

---

## 👨‍💻 Thành viên thực hiện

Nhóm **SE_19**, học phần Công nghệ phần mềm (IT3180), Đại học Bách khoa Hà Nội.

| Họ tên | MSSV | Vai trò | GitHub |
|---|---|---|---|
| Chu Văn Hào | 202416482 | *(cập nhật)* | [CVH1726](https://github.com/CVH1726) |
| *(thành viên khác)* | | | |

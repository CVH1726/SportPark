<p align="center"><img src="../assets/banners/setup-local.svg" alt="Cài đặt và chạy local" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Cài đặt và chạy local

## Dữ liệu mẫu

![Dữ liệu mẫu](../assets/charts/kpi-sample.svg)

<p align="center"><img src="../assets/charts/sample-sport.svg" alt="Hoạt động theo môn" width="80%"></p>
<p align="center"><img src="../assets/charts/sample-park.svg" alt="Hoạt động theo công viên" width="80%"></p>

*Số liệu đếm từ `frontend/js/data.js`.*

## 1. Cần có

| Công cụ | Phiên bản |
|---|---|
| JDK | 21 |
| Maven | 3.9+ (dự án **không** kèm Maven Wrapper) |
| Docker + Docker Compose | bản hiện hành |
| Trình duyệt, và Live Server (VS Code) hoặc server tĩnh khác | |

## 2. File `.env` (tùy chọn)

```bash
cd backend
cp .env.example .env     # PowerShell: Copy-Item .env.example .env
```

`.env` được **Docker Compose** đọc. Khi chạy bằng `mvn` hoặc IDE, Spring Boot **không tự đọc** file này: hãy đặt biến môi trường trong terminal hoặc cấu hình chạy. Xem các biến trong `backend/.env.example`.

| Biến | Mặc định |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/sportpark` |
| `DB_USERNAME` / `DB_PASSWORD` | `sportpark` / `sportpark` |
| `PORT` | `8080` |
| `JWT_SECRET` | chuỗi chỉ dùng cho dev |
| `CORS_ALLOWED_ORIGINS` | Live Server cổng 5500/5501 |

## 3. Chạy database

```bash
docker compose up -d db
```

Cổng 5432 đã bị chiếm: đặt `DB_PORT=5433` trong `.env` và `DB_URL=jdbc:postgresql://localhost:5433/sportpark` khi chạy backend.

## 4. Chạy backend (profile `dev`)

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Kiểm tra: <http://localhost:8080/actuator/health> trả `{"status":"UP"}`. Swagger: <http://localhost:8080/swagger-ui.html>.

Hoặc chạy cả backend bằng Docker: `docker compose --profile full up --build`.

## 5. Chạy frontend

Mở thư mục **`frontend/`** bằng Live Server rồi vào `index.html`. Không mở trực tiếp bằng `file://`. Nếu backend ở địa chỉ khác, đặt `window.SPORTPARK_API_BASE` trước khi nạp `js/api.js`.

## 6. Tài khoản mẫu (chỉ profile `dev`)

| Email | Mật khẩu | Vai trò |
|---|---|---|
| `haochuvan@example.com` | `123456` | USER |
| `admin@sportpark.vn` | `admin123` | ADMIN |
| `baongoc@example.com` | `123456` | USER (bị khóa) |

Dữ liệu mẫu chỉ nạp khi bảng `users` trống. Muốn nạp lại: `docker compose down -v` (**xóa toàn bộ dữ liệu**).

## 7. Test

```bash
mvn verify      # cần Docker đang chạy, nếu không test bị bỏ qua
```

## 8. Sự cố thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| "Không kết nối được máy chủ" | Kiểm tra health; xem Console/Network (F12) |
| Lỗi CORS | Thêm origin vào `CORS_ALLOWED_ORIGINS` |
| `password authentication failed` | Có PostgreSQL khác trên cổng 5432, xem mục 3 |
| Không đăng nhập được tài khoản mẫu | Backend chưa chạy profile `dev` |
| 429 khi đăng nhập | Chờ 15 phút hoặc khởi động lại backend |
| Ứng dụng không khởi động, lỗi Flyway/validate | Database cũ không khớp: ở dev chạy `docker compose down -v` |

`README.md` và `CAI-DAT-PHAN-2.md` ở gốc dự án có vài chỗ đã cũ (nhắc thư mục `src/`, nói dữ liệu còn đọc từ `data.js`); tài liệu này phản ánh code hiện tại.

---

[⬅️ Triển khai production](deployment.md) · [Hướng dẫn sử dụng ➡️](user-guide.md)

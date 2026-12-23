# Triển khai SportPark

Gồm 3 container: `web` (nginx, phục vụ frontend và chuyển `/api` sang backend), `app` (Spring Boot, profile `prod`), `db` (PostgreSQL, không mở cổng ra ngoài).

## Lần đầu

1. Máy chủ cần Docker và Docker Compose.
2. `cd deploy && cp .env.example .env`, rồi điền các giá trị.
3. `docker compose -f docker-compose.prod.yml --env-file .env up -d --build`
4. Đăng nhập bằng `ADMIN_EMAIL` / `ADMIN_PASSWORD`, đổi mật khẩu, rồi xóa hai biến này khỏi `.env`.
5. Vào **Quản trị → Công viên** tạo công viên (nhập vĩ độ, kinh độ để hiện trên bản đồ). Database production bắt đầu trống, chỉ có sẵn danh mục môn thể thao.

## HTTPS (bắt buộc khi mở ra Internet)

Compose này chỉ phục vụ HTTP. Đặt phía trước một lớp TLS (Caddy, Traefik, load balancer...) và đặt `HTTP_PORT` thành cổng nội bộ, ví dụ `127.0.0.1:8081`.
Khi có thêm proxy, mọi người dùng sẽ mang IP của proxy trong giới hạn đăng nhập sai; cấu hình `set_real_ip_from` / `real_ip_header` trong `nginx.conf` cho đúng proxy đó.

## Cập nhật và sao lưu

- Cập nhật: lấy mã mới rồi chạy lại lệnh ở bước 3. Flyway tự nâng schema.
- Sao lưu: `docker compose -f docker-compose.prod.yml --env-file .env exec -T db pg_dump -U sportpark sportpark > backup.sql`
- Không dùng `down -v` ở production: lệnh này xóa toàn bộ dữ liệu.

## Lưu ý

- Swagger UI chỉ bật ở môi trường dev (`http://localhost:8080/swagger-ui.html`).
- Frontend vẫn tải font, icon, bản đồ từ CDN bên ngoài.
- `frontend/js/data.js` còn chứa dữ liệu mẫu dùng làm dự phòng khi không gọi được API; nên kiểm tra lại trước khi công khai trang.

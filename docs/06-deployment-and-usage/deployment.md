<p align="center"><img src="../assets/banners/deployment.svg" alt="Triển khai production" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Triển khai production

Dựa trên thư mục `deploy/` và `DEPLOY.md`. `[CẦN XÁC NHẬN]` Cấu hình này chưa được build và chạy thử khi lập tài liệu.

## 1. Thành phần

| Service | Nguồn | Ghi chú |
|---|---|---|
| `db` | `postgres:16-alpine` | Volume `pgdata`, không mở cổng |
| `app` | `backend/Dockerfile` | Profile `prod` |
| `web` | `deploy/web.Dockerfile` (nginx 1.27) | Cổng `${HTTP_PORT:-80}`; chuyển `/api/` sang `app` |

## 2. Biến môi trường (`deploy/.env`)

| Biến | Bắt buộc | Ghi chú |
|---|---|---|
| `PUBLIC_URL` | Có | Dùng làm `CORS_ALLOWED_ORIGINS` |
| `DB_PASSWORD` | Có | `openssl rand -hex 24` |
| `JWT_SECRET` | Có | `openssl rand -base64 48` (tối thiểu 32 byte) |
| `HTTP_PORT` | Không | Mặc định 80 |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Lần đầu | Mật khẩu ≥ 12 ký tự; chỉ tạo nếu email chưa tồn tại |

## 3. Các bước

```bash
cd deploy
cp .env.example .env          # điền giá trị
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
docker compose -f docker-compose.prod.yml --env-file .env logs -f app
```

Sau đó:

1. Đăng nhập admin, đổi mật khẩu, xóa `ADMIN_EMAIL`/`ADMIN_PASSWORD` khỏi `.env`.
2. Tạo công viên (có vĩ độ, kinh độ) trước khi người dùng tạo hoạt động hoặc nhóm.

## 4. HTTPS

Compose chỉ phục vụ HTTP. Đặt Caddy, Traefik hoặc load balancer phía trước. Khi đó cấu hình `set_real_ip_from`/`real_ip_header` trong `deploy/nginx.conf`, nếu không mọi người dùng chung một IP trong giới hạn tần suất.

## 5. Vận hành

```bash
# Cập nhật
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
# Sao lưu
docker compose -f docker-compose.prod.yml --env-file .env exec -T db pg_dump -U sportpark sportpark > backup.sql
```

**Không** dùng `down -v` ở production.

## 6. Trước khi công khai

- [ ] `mvn verify` đạt, không test bị bỏ qua
- [ ] Có HTTPS
- [ ] Không chạy profile `dev`
- [ ] Đã thử khôi phục từ bản sao lưu
- [ ] Rà soát dữ liệu mẫu trong `frontend/js/data.js` (hiện dùng làm dự phòng khi API lỗi)

`[CẦN XÁC NHẬN]` Tên miền, hạ tầng đích, giám sát, lịch sao lưu.

---

[⬅️ Kế hoạch kiểm thử](../05-testing/test-plan.md) · [Cài đặt và chạy local ➡️](setup-local.md)

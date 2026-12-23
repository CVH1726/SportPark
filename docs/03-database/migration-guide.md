<p align="center"><img src="../assets/banners/migration-guide.svg" alt="Migration với Flyway" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Hướng dẫn migration (Flyway)

## File hiện có (`backend/src/main/resources/db/migration`)

| Phiên bản | File | Nội dung |
|---|---|---|
| V1 | `V1__init_schema.sql` | Lược đồ khởi tạo: người dùng, môn, công viên, nhóm, hoạt động, đăng ký, thông báo, tin tức, liên hệ |
| V2 | `V2__auth_and_profile.sql` | Bảng `refresh_tokens`; thêm `birth_date`, `address`, `bio`, `favorite_sport_id` vào `users` |
| V3 | `V3__notification_category.sql` | Thêm `notifications.category` |

Cả ba đã chạy thành công trên PostgreSQL 16 khi lập tài liệu này.

## Script không thuộc Flyway

| File | Chạy khi | Điều kiện |
|---|---|---|
| `db/seed/dev-seed.sql` | `DevDataSeeder`, `sportpark.seed.enabled=true` (profile `dev`) | Bảng `users` trống. Sau khi nạp, ngày của hoạt động không thuộc nhóm được dời theo số tuần nguyên |
| `db/bootstrap/sports.sql` | `ProductionBootstrap`, seed tắt | Bảng `sports` trống |

## Cách Flyway chạy

- Tự chạy khi ứng dụng khởi động (`spring.flyway.enabled: true`).
- Hibernate `ddl-auto: validate`: entity lệch schema thì ứng dụng không khởi động.

## Thêm migration mới

1. Tạo `V4__mo_ta_ngan.sql` (hai dấu gạch dưới).
2. **Không sửa** file đã chạy: Flyway so checksum và sẽ báo lỗi.
3. Cập nhật entity tương ứng.
4. Nếu đổi cột mà dữ liệu mẫu dùng, cập nhật `backend/tools/generate-seed.js` rồi sinh lại: `node tools/generate-seed.js ../frontend/js/data.js`.
5. Chạy `mvn verify`.

## Lệnh hữu ích

```bash
# Xem lịch sử migration
docker compose exec db psql -U sportpark -d sportpark -c "select version, description, success from flyway_schema_history order by installed_rank"

# CHỈ ở dev: xóa toàn bộ dữ liệu và dựng lại
docker compose down -v && docker compose up -d db

# Sao lưu trước khi nâng cấp
docker compose exec -T db pg_dump -U sportpark sportpark > backup.sql
```

Không có script rollback. Muốn hoàn tác: khôi phục từ bản sao lưu hoặc viết migration mới.

---

[⬅️ Sơ đồ thực thể - quan hệ (ERD)](erd.md) · [Sơ đồ hoạt động và trạng thái ➡️](../04-api-and-flows/activity-diagrams.md)

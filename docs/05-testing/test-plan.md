<p align="center"><img src="../assets/banners/test-plan.svg" alt="Kế hoạch kiểm thử" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Kế hoạch kiểm thử

<p align="center"><img src="../assets/charts/test-cases.svg" alt="Test case theo nhóm" width="80%"></p>

## 1. Mục tiêu và phạm vi

Kiểm tra REST API, phân quyền, quy tắc nghiệp vụ và các trang giao diện chính. Ngoài phạm vi: kiểm thử tải, kiểm thử xâm nhập chuyên sâu.

## 2. Hiện trạng

`[CẦN XÁC NHẬN]` **Các test Java chưa được chạy** khi lập tài liệu này (môi trường không tải được thư viện Maven). Đã kiểm được: migration, seed và bootstrap SQL chạy trên PostgreSQL 16; danh sách endpoint khớp controller. Hãy chạy `mvn verify` trước khi dùng kết quả nào làm căn cứ phát hành.

## 3. Test tự động có sẵn (`backend/src/test/java`)

| Lớp | Phạm vi |
|---|---|
| `SchemaAndSeedSmokeTest` | Schema khớp entity, dữ liệu mẫu |
| `AuthIntegrationTest` | Đăng ký, đăng nhập, refresh, đăng xuất, hồ sơ, đổi mật khẩu |
| `PublicApiIntegrationTest` | API công khai, đường dẫn cần bảo vệ |
| `UserFlowIntegrationTest` | Đăng ký hoạt động, duyệt, gia nhập nhóm |
| `AdminIntegrationTest` | Phân quyền admin, ẩn tin, khóa tài khoản |

Dùng Testcontainers (`postgres:16-alpine`, profile `dev`). **Lưu ý:** không có Docker thì các test bị **bỏ qua** chứ không báo lỗi; hãy xem số test `Skipped`.

```bash
cd backend
mvn verify
```

CI (`.github/workflows/ci.yml`): `mvn -B verify` và `node --check frontend/js/*.js`.

## 4. Kiểm thử thủ công và API

- Profile `dev` với dữ liệu mẫu mới (`docker compose down -v`).
- Import [`postman-collection.json`](postman-collection.json), chạy lần lượt theo thư mục (Collection Runner).
- Theo [test-cases.md](test-cases.md).

## 5. Tiêu chí đạt

| Mức | Tiêu chí |
|---|---|
| Bắt đầu | Backend khởi động, `/actuator/health` = `UP` |
| Kết thúc | `mvn verify` đạt, không test nào bị bỏ qua; mọi test case mức Cao đạt; không còn lỗi nghiêm trọng |

## 6. Khoảng trống cần bổ sung

- Không có test tự động cho frontend.
- Chưa có test cho `POST /api/contact` và giới hạn tần suất của nó, thông báo nhóm, phân vai, thống kê, phần lớn thao tác CRUD admin, `ProductionBootstrap`.
- Chưa có test cạnh tranh đồng thời cho sức chứa.

---

[⬅️ Test Cases](test-cases.md) · [Triển khai production ➡️](../06-deployment-and-usage/deployment.md)

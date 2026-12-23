<p align="center"><img src="../assets/banners/security-and-auth.svg" alt="Bảo mật và xác thực" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Bảo mật và xác thực

## 1. Token

| | Access token | Refresh token |
|---|---|---|
| Dạng | JWT ký HS256 | Chuỗi ngẫu nhiên 32 byte, Base64 URL |
| Thời hạn | 15 phút (`sportpark.jwt.access-token-minutes`) | 7 ngày (`refresh-token-days`) |
| Claims | `iss=sportpark`, `sub=<userId>`, `role`, `iat`, `exp` | — |
| Lưu phía server | Không | Bảng `refresh_tokens`, chỉ lưu SHA-256 |

`JWT_SECRET` phải ≥ 32 byte, nếu không ứng dụng không khởi động. Profile `prod` không có giá trị mặc định.

## 2. Xử lý mỗi request

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    A["Request"] --> B{"Có header Bearer?"}
    B -- Không --> G["Xử lý như khách"]
    B -- Có --> C{"Token hợp lệ?"}
    C -- Không --> G
    C -- Có --> D["Đọc user từ DB"]
    D --> E{"Tồn tại và ACTIVE?"}
    E -- Không --> G
    E -- Có --> F["SecurityContext: ROLE_USER / ROLE_ADMIN"]
    F --> H{"Luật của đường dẫn"}
    G --> H
    H -- "Công khai" --> OK["Controller"]
    H -- "Cần đăng nhập, là khách" --> X["401"]
    H -- "/api/admin/**, không phải ADMIN" --> Y["403"]
    H -- "Đủ quyền" --> OK
```

Vai trò được đọc **từ database** ở mỗi request (không tin claim `role` trong token), nên khóa hoặc đổi quyền có hiệu lực ngay.

## 3. Luật trong `SecurityConfig` (theo thứ tự)

| Đường dẫn | Quyền |
|---|---|
| `OPTIONS /**` | Công khai |
| `/api/auth/**` | Công khai |
| `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html` | Công khai (springdoc tắt ở `prod`) |
| `/actuator/health`, `/actuator/health/**`, `/actuator/info` | Công khai |
| `GET /api/parks`, `/api/parks/{slug}`, `/api/activities`, `/api/activities/{id}`, `/api/news`, `/api/news/{id}`, `/api/map/markers` | Công khai |
| `GET /api/sports`, `/api/groups`, `/api/groups/{id}`, `/api/site-info` | Công khai |
| `POST /api/contact` | Công khai |
| `/api/admin/**` | `hasRole("ADMIN")` |
| Còn lại | Đã đăng nhập |

## 4. Phân quyền theo ngữ cảnh (kiểm trong service)

| Thao tác | Ai được làm |
|---|---|
| Sửa, hủy hoạt động; xem và duyệt đăng ký | Người tổ chức, hoặc nhóm trưởng nếu hoạt động thuộc nhóm |
| Tạo hoạt động cho nhóm | Nhóm trưởng |
| Sửa/giải tán nhóm, duyệt, phân vai, loại thành viên, thông báo nhóm | Nhóm trưởng |
| Xem `/api/groups/{id}/workspace` | Thành viên `ACTIVE` (chỉ trưởng nhóm thấy yêu cầu chờ) |
| Đọc thông báo | Chủ thông báo |

Admin **không** tự động có quyền ở các API người dùng; admin thao tác qua `/api/admin/**`.

## 5. CORS

Áp dụng cho `/api/**`. Method: `GET, POST, PUT, PATCH, DELETE, OPTIONS`. Header: `Authorization, Content-Type, Accept`. `maxAge` 3600 giây.

| Profile | `allowed-origins` | `allowed-origin-patterns` |
|---|---|---|
| Mặc định / dev | `http://127.0.0.1:5500`, `http://localhost:5500`, `:5501` | `http://localhost:[*]`, `http://127.0.0.1:[*]` |
| `prod` | `CORS_ALLOWED_ORIGINS` (bắt buộc) | `CORS_ALLOWED_ORIGIN_PATTERNS` (mặc định rỗng) |

## 6. Vòng đời phiên

- **Làm mới:** token cũ bị thu hồi, cấp cặp mới. Dùng lại token đã thu hồi quá 10 giây → thu hồi mọi phiên của người đó.
- **Đổi mật khẩu:** thu hồi mọi phiên, cấp cặp mới cho thiết bị đang dùng.
- **Admin đặt lại mật khẩu người khác hoặc khóa tài khoản:** thu hồi refresh token.
- **Đăng xuất:** thu hồi refresh token. Access token đã cấp vẫn còn hiệu lực tới khi hết hạn.
- **Frontend:** `api.js` gặp 401 thì tự làm mới một lần rồi gửi lại; thất bại thì xóa phiên và chuyển về `login.html?need=expired`.

## 7. Biện pháp khác

- BCrypt; kiểm tra mật khẩu ≤ 72 byte khi đăng ký, đổi mật khẩu, admin đặt mật khẩu.
- Đăng nhập với email không tồn tại vẫn so khớp một hash giả để giảm chênh lệch thời gian.
- Tìm kiếm thoát ký tự `%`, `_`, `\` của `LIKE`.
- Frontend escape dữ liệu trước khi chèn `innerHTML`; xuất CSV chặn công thức.
- nginx production: `X-Content-Type-Options`, `X-Frame-Options: DENY`, `Referrer-Policy`, ghi đè `X-Forwarded-For`.

## 8. Điểm cần lưu ý

- Token lưu trong `localStorage`/`sessionStorage`: script độc hại (XSS) có thể đọc. Chưa có `Content-Security-Policy`.
- Compose production chỉ phục vụ HTTP.
- Tài khoản mẫu có mật khẩu yếu; **không chạy profile `dev` trên production**.
- `[CẦN XÁC NHẬN]` Chính sách xoay vòng `JWT_SECRET`, lưu giữ log, dọn `refresh_tokens` hết hạn (code chưa có tác vụ dọn).

---

[⬅️ Cấu trúc thư mục](folder-structure.md) · [Kiến trúc hệ thống ➡️](system-architecture.md)

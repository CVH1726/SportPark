<p align="center"><img src="../assets/banners/folder-structure.svg" alt="Cấu trúc thư mục" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Cấu trúc thư mục

```text
SportPark/
├── README.md, CAI-DAT-PHAN-2.md, DEPLOY.md
├── .github/workflows/ci.yml      # CI: mvn verify + node --check
├── .idea/, .vscode/              # cấu hình IDE
├── img/
├── backend/
│   ├── pom.xml, Dockerfile, docker-compose.yml, .env.example, README.md
│   ├── tools/generate-seed.js    # sinh dev-seed.sql từ frontend/js/data.js
│   └── src/
│       ├── main/java/com/sportpark/
│       ├── main/resources/
│       └── test/java/com/sportpark/
├── deploy/                       # compose production, nginx, .env.example
├── frontend/
│   ├── *.html, admin/*.html
│   ├── css/  (main.css, admin.css)
│   ├── js/
│   └── vendor/leaflet/
└── docs/
```

## Package Java (`com.sportpark`)

| Package | Trách nhiệm |
|---|---|
| (gốc) | `SportParkApplication` |
| `activity` | Hoạt động, đăng ký; API công khai (`ActivityController`) và thao tác người dùng (`ActivityUserController`); lọc (`ActivityFilter`, `ActivitySpecifications`) |
| `admin` | `AdminController`, `AdminService`, `AdminModels` |
| `auth` | Đăng ký, đăng nhập, refresh token, chống dò mật khẩu |
| `common`, `common.web` | `AuditedEntity`, enum chung, `Labels`; lỗi, phân trang, đọc tham số |
| `config` | `DevDataSeeder`, `ProductionBootstrap`, `OpenApiConfig` |
| `contact` | Liên hệ và giới hạn tần suất |
| `group` | Nhóm, thành viên, thông báo nhóm |
| `map` | Điểm đánh dấu bản đồ |
| `news` | Tin tức |
| `notification` | Thông báo cá nhân |
| `park` | Công viên |
| `security` | `SecurityConfig`, filter JWT, `JwtService`, xử lý 401/403, thuộc tính CORS/JWT |
| `sport` | Danh mục môn |
| `user` | Hồ sơ (`MeController`), thống kê (`StatsController`), entity `User` |

## `src/main/resources`

| Đường dẫn | Nội dung |
|---|---|
| `application.yml`, `-dev.yml`, `-prod.yml` | Cấu hình |
| `db/migration/` | Flyway |
| `db/seed/dev-seed.sql` | Dữ liệu mẫu (dev) |
| `db/bootstrap/sports.sql` | Danh mục môn cho môi trường không nạp dữ liệu mẫu |

## `frontend/js`

| File | Vai trò |
|---|---|
| `api.js` | Client REST, token, lỗi |
| `auth.js` | Đăng nhập, kiểm tra vai trò phía giao diện |
| `common.js` | Header, footer, thông báo, modal, `UserSettings` |
| `public-data.js` | Nạp và chuyển đổi dữ liệu công khai |
| `data.js` | Dữ liệu mẫu, `sportCatalog` |
| `home.js`, `map.js`, `news.js` | Trang tương ứng |
| `range-slider.js` | Thanh chọn khoảng |
| `admin.js` | Khung trang quản trị |

---

[⬅️ User Stories](../01-requirements/user-stories.md) · [Bảo mật và xác thực ➡️](security-and-auth.md)

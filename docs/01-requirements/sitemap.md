<p align="center"><img src="../assets/banners/sitemap.svg" alt="Sơ đồ trang web" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Sitemap

Frontend là các trang HTML tĩnh trong `frontend/`. Menu chính nằm trong `js/common.js`; mục **Quản Trị** chỉ hiện khi phiên có `role = admin`.

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    ROOT["index.html – Trang chủ"]
    ROOT --> MAP["map.html – Bản đồ"]
    ROOT --> PARK["park.html – Công viên"]
    ROOT --> ACT["activity.html – Hoạt động"]
    ROOT --> GRP["group.html – Nhóm"]
    ROOT --> NEWS["news.html – Tin tức"]
    ROOT --> LOGIN["login.html – Đăng nhập / Đăng ký"]
    ROOT --> ACC["account.html – Tài khoản (cần đăng nhập)"]
    ROOT --> ADM["admin/dashboard.html – Tổng quan (ADMIN)"]
    ACT --> A1["#created: hoạt động đã tạo"]
    ACT --> A2["#joined: hoạt động đã đăng ký"]
    GRP --> G1["#joined: nhóm đã tham gia"]
    ACC --> P1["#profile-info"]
    ACC --> P2["#activity-stats"]
    ACC --> P3["#joined-activities"]
    ACC --> P4["#account-settings"]
    ADM --> AD1["admin/activities.html"]
    ADM --> AD2["admin/parks.html"]
    ADM --> AD3["admin/groups.html"]
    ADM --> AD4["admin/news.html"]
    ADM --> AD5["admin/users.html"]
```

| Trang | Quyền truy cập (phía giao diện) | API chính |
|---|---|---|
| `index.html` | Công khai (có các neo `#about`, `#contact`, `#terms`) | activities, parks, news, `POST /api/contact` |
| `map.html` | Công khai | `GET /api/map/markers` |
| `park.html` | Công khai | `GET /api/parks` |
| `activity.html` | Công khai; thao tác cần đăng nhập | activities, `/api/me/activities` |
| `group.html` | Công khai; thao tác cần đăng nhập | groups, `/api/me/groups` |
| `news.html` | Công khai | `GET /api/news`, `/api/news/{id}` |
| `login.html` | Công khai | `/api/auth/**` |
| `account.html` | `Auth.requireLogin()` | `/api/me`, `/api/me/stats` |
| `admin/*.html` | `Auth.requireAdmin()` | `/api/admin/**` |

Kiểm tra ở giao diện chỉ để ẩn/hiện; quyền thật do backend quyết định.

## Giao diện chính

<p align="center"><img src="../assets/screenshots/index.png" alt="Trang chủ" width="80%"><br><em>Trang chủ (dữ liệu mẫu, chụp khi không chạy backend)</em></p>

<p align="center"><img src="../assets/screenshots/activity.png" alt="Trang Hoạt động" width="80%"><br><em>Trang Hoạt động (dữ liệu mẫu, chụp khi không chạy backend)</em></p>

<p align="center"><img src="../assets/screenshots/park.png" alt="Trang Công viên" width="80%"><br><em>Trang Công viên (dữ liệu mẫu, chụp khi không chạy backend)</em></p>

---

[⬅️ Đặc tả yêu cầu phần mềm](SRS.md) · [Use Case ➡️](use-cases.md)

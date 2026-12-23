# Sitemap

Frontend là các trang HTML tĩnh trong `frontend/`. Menu chính nằm trong `js/common.js`; mục **Quản Trị** chỉ hiện khi phiên có `role = admin`.

```mermaid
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

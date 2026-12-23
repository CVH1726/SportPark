<p align="center"><img src="../assets/banners/api-endpoints.svg" alt="Tài liệu REST API" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# REST API

Tổng cộng **65 endpoint**. Base URL dev: `http://localhost:8080`. Nội dung JSON (UTF-8). Endpoint cần đăng nhập dùng header `Authorization: Bearer <accessToken>`.

> JSON mẫu minh họa cấu trúc theo DTO trong code; giá trị là ví dụ, không phải dữ liệu chụp từ server.

## Thống kê

<p align="center"><img src="../assets/charts/api-method.svg" alt="Theo phương thức" width="70%"></p>
<p align="center"><img src="../assets/charts/api-group.svg" alt="Theo nhóm" width="80%"></p>
<p align="center"><img src="../assets/charts/api-access.svg" alt="Theo quyền" width="70%"></p>

> 🟢 GET · 🔵 POST · 🟠 PUT · 🟣 PATCH · 🔴 DELETE

## Quy ước lỗi

Định dạng `ProblemDetail` (`application/problem+json`):

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Dữ liệu không hợp lệ.",
  "instance": "/api/auth/register",
  "errors": {
    "email": "Email không hợp lệ."
  }
}
```

`errors` chỉ có với lỗi `@Valid`. Lỗi 401/403 ghi từ tầng filter không nhất thiết có `instance`.

| Mã | Ý nghĩa |
|---|---|
| 400 | Dữ liệu/tham số không hợp lệ |
| 401 | Chưa đăng nhập hoặc token không hợp lệ |
| 403 | Không đủ quyền |
| 404 | Không tìm thấy |
| 409 | Xung đột trạng thái |
| 429 | Quá nhiều yêu cầu |
| 405 / 415 | Sai method / Content-Type |
| 500 | Lỗi không mong đợi |

Ghi chú: vi phạm ràng buộc database trả 409. Đường dẫn không tồn tại trả 401 nếu chưa đăng nhập, 404 nếu đã đăng nhập.

Ngoài ra có endpoint hạ tầng: `GET /actuator/health`, `GET /actuator/info`, và ở dev `/swagger-ui.html`, `/v3/api-docs`.

## Mục lục

| Method | Path | Quyền |
|---|---|---|
| 🔵 POST | `/api/auth/register` | Công khai |
| 🔵 POST | `/api/auth/login` | Công khai |
| 🔵 POST | `/api/auth/refresh` | Công khai |
| 🔵 POST | `/api/auth/logout` | Công khai |
| 🟢 GET | `/api/me` | Đăng nhập |
| 🟣 PATCH | `/api/me` | Đăng nhập |
| 🔵 POST | `/api/me/change-password` | Đăng nhập |
| 🟢 GET | `/api/me/stats` | Đăng nhập |
| 🟢 GET | `/api/sports` | Công khai |
| 🟢 GET | `/api/parks` | Công khai |
| 🟢 GET | `/api/parks/{slug}` | Công khai |
| 🟢 GET | `/api/activities` | Công khai |
| 🟢 GET | `/api/activities/{id}` | Công khai |
| 🟢 GET | `/api/map/markers` | Công khai |
| 🟢 GET | `/api/news` | Công khai |
| 🟢 GET | `/api/news/{id}` | Công khai |
| 🔵 POST | `/api/contact` | Công khai |
| 🟢 GET | `/api/me/activities` | Đăng nhập |
| 🔵 POST | `/api/activities` | Đăng nhập |
| 🟣 PATCH | `/api/activities/{id}` | Người tổ chức / trưởng nhóm |
| 🔴 DELETE | `/api/activities/{id}` | Người tổ chức / trưởng nhóm |
| 🔵 POST | `/api/activities/{id}/registrations` | Đăng nhập |
| 🔴 DELETE | `/api/activities/{id}/registrations/me` | Đăng nhập |
| 🟢 GET | `/api/activities/{id}/registrations` | Người tổ chức / trưởng nhóm |
| 🔵 POST | `/api/activities/{id}/registrations/decision` | Người tổ chức / trưởng nhóm |
| 🔵 POST | `/api/activities/{id}/registrations/remove` | Người tổ chức / trưởng nhóm |
| 🟢 GET | `/api/groups` | Công khai |
| 🟢 GET | `/api/groups/{id}` | Công khai |
| 🟢 GET | `/api/me/groups` | Đăng nhập |
| 🔵 POST | `/api/groups` | Đăng nhập |
| 🟠 PUT | `/api/groups/{id}` | Trưởng nhóm |
| 🟠 PUT | `/api/groups/{id}/recruiting` | Trưởng nhóm |
| 🔴 DELETE | `/api/groups/{id}` | Trưởng nhóm |
| 🔵 POST | `/api/groups/{id}/members` | Đăng nhập |
| 🔴 DELETE | `/api/groups/{id}/members/me` | Đăng nhập |
| 🟢 GET | `/api/groups/{id}/workspace` | Thành viên ACTIVE |
| 🔵 POST | `/api/groups/{id}/requests/decision` | Trưởng nhóm |
| 🟠 PUT | `/api/groups/{id}/members/{memberId}/role` | Trưởng nhóm |
| 🔴 DELETE | `/api/groups/{id}/members/{memberId}` | Trưởng nhóm |
| 🔵 POST | `/api/groups/{id}/announcements` | Trưởng nhóm |
| 🟠 PUT | `/api/groups/{id}/announcements/{announcementId}/pinned` | Trưởng nhóm |
| 🔴 DELETE | `/api/groups/{id}/announcements/{announcementId}` | Trưởng nhóm |
| 🟢 GET | `/api/me/notifications` | Đăng nhập |
| 🔵 POST | `/api/me/notifications/{id}/read` | Đăng nhập |
| 🔵 POST | `/api/me/notifications/read-all` | Đăng nhập |
| 🟢 GET | `/api/admin/activities` | ADMIN |
| 🔵 POST | `/api/admin/activities` | ADMIN |
| 🟠 PUT | `/api/admin/activities/{id}` | ADMIN |
| 🟣 PATCH | `/api/admin/activities/status` | ADMIN |
| 🟢 GET | `/api/admin/parks` | ADMIN |
| 🔵 POST | `/api/admin/parks` | ADMIN |
| 🟠 PUT | `/api/admin/parks/{id}` | ADMIN |
| 🟣 PATCH | `/api/admin/parks/status` | ADMIN |
| 🟢 GET | `/api/admin/groups` | ADMIN |
| 🔵 POST | `/api/admin/groups` | ADMIN |
| 🟠 PUT | `/api/admin/groups/{id}` | ADMIN |
| 🟣 PATCH | `/api/admin/groups/status` | ADMIN |
| 🟢 GET | `/api/admin/news` | ADMIN |
| 🔵 POST | `/api/admin/news` | ADMIN |
| 🟠 PUT | `/api/admin/news/{id}` | ADMIN |
| 🟣 PATCH | `/api/admin/news/status` | ADMIN |
| 🟢 GET | `/api/admin/users` | ADMIN |
| 🔵 POST | `/api/admin/users` | ADMIN |
| 🟠 PUT | `/api/admin/users/{id}` | ADMIN |
| 🟣 PATCH | `/api/admin/users/status` | ADMIN |

## Xác thực

### POST `/api/auth/register`

Đăng ký và đăng nhập luôn. **Quyền:** Công khai. **Thành công:** 201.

Request:

```json
{
  "fullName": "Người Mới",
  "email": "moi@example.com",
  "password": "matkhau123"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<chuỗi ngẫu nhiên>",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "fullName": "Hào Chu Văn",
    "email": "haochuvan@example.com",
    "phone": "0912 345 678",
    "avatarUrl": null,
    "skillLevel": null,
    "birthDate": "2000-01-01",
    "address": "Cầu Giấy, Hà Nội",
    "bio": "...",
    "favoriteSport": "cầu lông",
    "role": "USER",
    "createdAt": "2026-08-31T17:00:00Z"
  }
}
```

Lỗi: **400** Họ tên 2–120, email hợp lệ, mật khẩu 8–72 (≤ 72 byte); **409** Email đã dùng.

### POST `/api/auth/login`

Đăng nhập. **Quyền:** Công khai. **Thành công:** 200.

Request:

```json
{
  "email": "haochuvan@example.com",
  "password": "123456"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<chuỗi ngẫu nhiên>",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "fullName": "Hào Chu Văn",
    "email": "haochuvan@example.com",
    "phone": "0912 345 678",
    "avatarUrl": null,
    "skillLevel": null,
    "birthDate": "2000-01-01",
    "address": "Cầu Giấy, Hà Nội",
    "bio": "...",
    "favoriteSport": "cầu lông",
    "role": "USER",
    "createdAt": "2026-08-31T17:00:00Z"
  }
}
```

Lỗi: **400** Thiếu email/mật khẩu; **401** Sai email hoặc mật khẩu; **403** Tài khoản bị khóa; **429** Sai quá nhiều lần.

### POST `/api/auth/refresh`

Đổi refresh token lấy cặp mới. **Quyền:** Công khai. **Thành công:** 200.

Request:

```json
{
  "refreshToken": "<refreshToken>"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<chuỗi ngẫu nhiên>",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "fullName": "Hào Chu Văn",
    "email": "haochuvan@example.com",
    "phone": "0912 345 678",
    "avatarUrl": null,
    "skillLevel": null,
    "birthDate": "2000-01-01",
    "address": "Cầu Giấy, Hà Nội",
    "bio": "...",
    "favoriteSport": "cầu lông",
    "role": "USER",
    "createdAt": "2026-08-31T17:00:00Z"
  }
}
```

Lỗi: **400** Thiếu refreshToken; **401** Token sai, đã thu hồi hoặc hết hạn; **403** Tài khoản bị khóa.

### POST `/api/auth/logout`

Thu hồi refresh token (body tùy chọn). **Quyền:** Công khai. **Thành công:** 204.

Request:

```json
{
  "refreshToken": "<refreshToken>"
}
```

## Hồ sơ

### GET `/api/me`

Hồ sơ của tôi. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "id": 1,
  "fullName": "Hào Chu Văn",
  "email": "haochuvan@example.com",
  "phone": "0912 345 678",
  "avatarUrl": null,
  "skillLevel": null,
  "birthDate": "2000-01-01",
  "address": "Cầu Giấy, Hà Nội",
  "bio": "...",
  "favoriteSport": "cầu lông",
  "role": "USER",
  "createdAt": "2026-08-31T17:00:00Z"
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

### PATCH `/api/me`

Sửa hồ sơ; chỉ trường được gửi mới đổi, chuỗi rỗng xóa giá trị (trừ `fullName`). **Quyền:** Đăng nhập. **Thành công:** 200.

Request:

```json
{
  "fullName": "Hào Chu Văn",
  "phone": "0912345678",
  "bio": "Thích chạy bộ",
  "favoriteSport": "chạy bộ"
}
```

Response:

```json
{
  "id": 1,
  "fullName": "Hào Chu Văn",
  "email": "haochuvan@example.com",
  "phone": "0912 345 678",
  "avatarUrl": null,
  "skillLevel": null,
  "birthDate": "2000-01-01",
  "address": "Cầu Giấy, Hà Nội",
  "bio": "...",
  "favoriteSport": "cầu lông",
  "role": "USER",
  "createdAt": "2026-08-31T17:00:00Z"
}
```

Lỗi: **400** SĐT, ngày sinh, môn không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ.

### POST `/api/me/change-password`

Đổi mật khẩu, thu hồi phiên cũ. **Quyền:** Đăng nhập. **Thành công:** 200.

Request:

```json
{
  "currentPassword": "123456",
  "newPassword": "matkhaumoi123"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<chuỗi ngẫu nhiên>",
  "expiresIn": 900,
  "user": {
    "id": 1,
    "fullName": "Hào Chu Văn",
    "email": "haochuvan@example.com",
    "phone": "0912 345 678",
    "avatarUrl": null,
    "skillLevel": null,
    "birthDate": "2000-01-01",
    "address": "Cầu Giấy, Hà Nội",
    "bio": "...",
    "favoriteSport": "cầu lông",
    "role": "USER",
    "createdAt": "2026-08-31T17:00:00Z"
  }
}
```

Lỗi: **400** Sai mật khẩu hiện tại, trùng cũ hoặc không đạt độ dài; **401** Chưa đăng nhập hoặc token không hợp lệ; **429** Quá nhiều yêu cầu.

### GET `/api/me/stats`

Thống kê 365 ngày. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "joined": [
    {
      "activityId": 1,
      "title": "...",
      "sport": "cầu lông",
      "park": "Công viên Thống Nhất",
      "date": "2026-12-01",
      "costAmount": 0
    }
  ],
  "created": [
    "2026-12-02"
  ]
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

## Dữ liệu công khai

### GET `/api/sports`

Danh mục môn. **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
[
  {
    "code": "cầu lông",
    "name": "Cầu lông",
    "icon": "fa-table-tennis-paddle-ball",
    "color": "#10b981"
  }
]
```

### GET `/api/parks`

Danh sách công viên đang hiển thị (không phân trang). **Quyền:** Công khai. **Thành công:** 200.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `q` | string | Tên hoặc địa chỉ |
| `sport` | string, lặp được | Có ít nhất một môn |
| `district` | string |  |
| `ward` | string |  |
| `lat, lng` | number | Có cả hai thì tính `distanceKm` |
| `sort` | name / rating / distance | Mặc định name |

Response:

```json
[
  {
    "slug": "thong-nhat",
    "name": "Công viên Thống Nhất",
    "district": "Hai Bà Trưng",
    "ward": "Lê Đại Hành",
    "address": "354 Lê Duẩn",
    "openHours": "05:00 - 22:00",
    "areaSize": "50 ha",
    "crowdLevel": "MODERATE",
    "crowdLabel": "Trung bình",
    "rating": 4.5,
    "description": "...",
    "imageUrl": null,
    "latitude": 21.0167,
    "longitude": 105.8445,
    "sports": [
      {
        "code": "cầu lông",
        "name": "Cầu lông",
        "icon": "fa-table-tennis-paddle-ball",
        "color": "#10b981"
      }
    ],
    "facilities": [
      "..."
    ],
    "distanceKm": null
  }
]
```

Lỗi: **400** `sort` hoặc tọa độ sai.

### GET `/api/parks/{slug}`

Chi tiết công viên. **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
{
  "slug": "thong-nhat",
  "name": "Công viên Thống Nhất",
  "district": "Hai Bà Trưng",
  "ward": "Lê Đại Hành",
  "address": "354 Lê Duẩn",
  "openHours": "05:00 - 22:00",
  "areaSize": "50 ha",
  "crowdLevel": "MODERATE",
  "crowdLabel": "Trung bình",
  "rating": 4.5,
  "description": "...",
  "imageUrl": null,
  "latitude": 21.0167,
  "longitude": 105.8445,
  "sports": [
    {
      "code": "cầu lông",
      "name": "Cầu lông",
      "icon": "fa-table-tennis-paddle-ball",
      "color": "#10b981"
    }
  ],
  "facilities": [
    "..."
  ],
  "distanceKm": null
}
```

Lỗi: **404** Không có hoặc bị ẩn.

### GET `/api/activities`

Tìm hoạt động `VISIBLE`. **Quyền:** Công khai. **Thành công:** 200.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `q` | string | Từ khóa trong tiêu đề, tên công viên, tên/mã môn (phân biệt dấu) |
| `sport` | string, lặp được | Mã môn: `?sport=cầu lông&sport=chạy bộ` |
| `park` | string, lặp được | Slug công viên |
| `district` | string | Quận (không phân biệt hoa thường) |
| `level` | enum | BEGINNER, INTERMEDIATE, ADVANCED, ALL_LEVELS; kết quả luôn gồm cả ALL_LEVELS |
| `minCost, maxCost` | int ≥ 0 | Khoảng chi phí (VND) |
| `from, to` | yyyy-MM-dd | Khoảng ngày bắt đầu, gồm cả `to` |
| `timeFrom, timeTo` | HH:mm | Giờ bắt đầu ≥ timeFrom, giờ kết thúc ≤ timeTo (giờ Việt Nam; 24:00 = hết ngày) |
| `minPeople, maxPeople` | int ≥ 0 | Lọc theo `maxParticipants` |
| `upcoming` | boolean, mặc định false | Chỉ hoạt động chưa kết thúc |
| `sort` | startTime / cost / title / maxParticipants | Mặc định startTime |
| `order` | asc / desc | Mặc định asc |
| `page` | int, mặc định 0 | Trang, từ 0 |
| `size` | int, mặc định 12 | 1–100 |

Response:

```json
{
  "items": [
    {
      "id": 1,
      "title": "Giao lưu cầu lông",
      "sport": {
        "code": "cầu lông",
        "name": "Cầu lông",
        "icon": "fa-table-tennis-paddle-ball",
        "color": "#10b981"
      },
      "park": {
        "slug": "thong-nhat",
        "name": "Công viên Thống Nhất",
        "district": "Hai Bà Trưng",
        "ward": "Lê Đại Hành",
        "address": "354 Lê Duẩn"
      },
      "group": null,
      "meetingPoint": "Cổng chính",
      "organizerName": "Hào Chu Văn",
      "organizerLabel": null,
      "startTime": "2027-01-09T10:00:00Z",
      "endTime": "2027-01-09T12:00:00Z",
      "scheduleText": "Thứ 7, 17:00 - 19:00",
      "costAmount": 0,
      "level": "ALL_LEVELS",
      "levelLabel": "Mọi trình độ",
      "currentParticipants": 1,
      "maxParticipants": 12,
      "full": false,
      "registrationOpen": true,
      "equipmentNote": null,
      "description": "...",
      "imageUrl": null,
      "status": "VISIBLE"
    }
  ],
  "page": 0,
  "size": 12,
  "totalItems": 1,
  "totalPages": 1
}
```

Lỗi: **400** Tham số sai.

### GET `/api/activities/{id}`

Chi tiết (gồm cả hoạt động đã hủy). **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
{
  "id": 1,
  "title": "Giao lưu cầu lông",
  "sport": {
    "code": "cầu lông",
    "name": "Cầu lông",
    "icon": "fa-table-tennis-paddle-ball",
    "color": "#10b981"
  },
  "park": {
    "slug": "thong-nhat",
    "name": "Công viên Thống Nhất",
    "district": "Hai Bà Trưng",
    "ward": "Lê Đại Hành",
    "address": "354 Lê Duẩn"
  },
  "group": null,
  "meetingPoint": "Cổng chính",
  "organizerName": "Hào Chu Văn",
  "organizerLabel": null,
  "startTime": "2027-01-09T10:00:00Z",
  "endTime": "2027-01-09T12:00:00Z",
  "scheduleText": "Thứ 7, 17:00 - 19:00",
  "costAmount": 0,
  "level": "ALL_LEVELS",
  "levelLabel": "Mọi trình độ",
  "currentParticipants": 1,
  "maxParticipants": 12,
  "full": false,
  "registrationOpen": true,
  "equipmentNote": null,
  "description": "...",
  "imageUrl": null,
  "status": "VISIBLE"
}
```

Lỗi: **404** Không có hoặc bị ẩn.

### GET `/api/map/markers`

Điểm trên bản đồ, tối đa 500. **Quyền:** Công khai. **Thành công:** 200.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `q` | string | Từ khóa trong tiêu đề, tên công viên, tên/mã môn (phân biệt dấu) |
| `sport` | string, lặp được | Mã môn: `?sport=cầu lông&sport=chạy bộ` |
| `park` | string, lặp được | Slug công viên |
| `district` | string | Quận (không phân biệt hoa thường) |
| `level` | enum | BEGINNER, INTERMEDIATE, ADVANCED, ALL_LEVELS; kết quả luôn gồm cả ALL_LEVELS |
| `minCost, maxCost` | int ≥ 0 | Khoảng chi phí (VND) |
| `from, to` | yyyy-MM-dd | Khoảng ngày bắt đầu, gồm cả `to` |
| `timeFrom, timeTo` | HH:mm | Giờ bắt đầu ≥ timeFrom, giờ kết thúc ≤ timeTo (giờ Việt Nam; 24:00 = hết ngày) |
| `minPeople, maxPeople` | int ≥ 0 | Lọc theo `maxParticipants` |
| `upcoming` | boolean, mặc định false | Chỉ hoạt động chưa kết thúc |

Response:

```json
{
  "markers": [
    {
      "activityId": 1,
      "title": "...",
      "sportCode": "cầu lông",
      "sportName": "Cầu lông",
      "icon": "fa-table-tennis-paddle-ball",
      "color": "#10b981",
      "parkSlug": "thong-nhat",
      "parkName": "Công viên Thống Nhất",
      "district": "Hai Bà Trưng",
      "address": "354 Lê Duẩn",
      "latitude": 21.0167,
      "longitude": 105.8445,
      "startTime": "2027-01-09T10:00:00Z",
      "endTime": "2027-01-09T12:00:00Z",
      "scheduleText": "...",
      "costAmount": 0,
      "level": "ALL_LEVELS",
      "currentParticipants": 1,
      "maxParticipants": 12
    }
  ],
  "total": 1,
  "truncated": false
}
```

Lỗi: **400** Tham số sai.

### GET `/api/news`

Tin đang hiển thị, mới nhất trước. **Quyền:** Công khai. **Thành công:** 200.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `category` | string | Khớp chính xác |
| `q` | string | Trong tiêu đề |
| `page` | int, mặc định 0 | Trang, từ 0 |
| `size` | int, mặc định 12 | 1–100 |

Response:

```json
{
  "items": [
    {
      "id": 1,
      "category": "Sự kiện",
      "title": "...",
      "summary": "...",
      "imageUrl": null,
      "publishedOn": "2026-12-01"
    }
  ],
  "page": 0,
  "size": 12,
  "totalItems": 1,
  "totalPages": 1
}
```

Lỗi: **400** page/size sai.

### GET `/api/news/{id}`

Chi tiết tin. **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
{
  "id": 1,
  "category": "Sự kiện",
  "title": "...",
  "summary": "...",
  "imageUrl": null,
  "publishedOn": "2026-12-01",
  "paragraphs": [
    "..."
  ]
}
```

Lỗi: **404** Không tìm thấy.

### POST `/api/contact`

Gửi liên hệ. **Quyền:** Công khai. **Thành công:** 201.

Request:

```json
{
  "fullName": "Nguyễn Văn A",
  "email": "a@example.com",
  "subject": "Góp ý",
  "message": "Nội dung góp ý của tôi"
}
```

Response:

```json
{
  "message": "Cảm ơn bạn! Chúng tôi đã nhận được tin nhắn và sẽ phản hồi sớm."
}
```

Lỗi: **400** Nội dung 5–2000 ký tự; **429** Quá 5 lần/10 phút/IP.

## Hoạt động của người dùng

### GET `/api/me/activities`

Đã tạo (đang `VISIBLE`) và đã đăng ký (sắp/đang diễn ra). **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "created": [
    {
      "activity": {
        "id": 1,
        "title": "Giao lưu cầu lông",
        "sport": {
          "code": "cầu lông",
          "name": "Cầu lông",
          "icon": "fa-table-tennis-paddle-ball",
          "color": "#10b981"
        },
        "park": {
          "slug": "thong-nhat",
          "name": "Công viên Thống Nhất",
          "district": "Hai Bà Trưng",
          "ward": "Lê Đại Hành",
          "address": "354 Lê Duẩn"
        },
        "group": null,
        "meetingPoint": "Cổng chính",
        "organizerName": "Hào Chu Văn",
        "organizerLabel": null,
        "startTime": "2027-01-09T10:00:00Z",
        "endTime": "2027-01-09T12:00:00Z",
        "scheduleText": "Thứ 7, 17:00 - 19:00",
        "costAmount": 0,
        "level": "ALL_LEVELS",
        "levelLabel": "Mọi trình độ",
        "currentParticipants": 1,
        "maxParticipants": 12,
        "full": false,
        "registrationOpen": true,
        "equipmentNote": null,
        "description": "...",
        "imageUrl": null,
        "status": "VISIBLE"
      },
      "pendingCount": 0
    }
  ],
  "registered": [
    {
      "activity": {
        "id": 1,
        "title": "Giao lưu cầu lông",
        "sport": {
          "code": "cầu lông",
          "name": "Cầu lông",
          "icon": "fa-table-tennis-paddle-ball",
          "color": "#10b981"
        },
        "park": {
          "slug": "thong-nhat",
          "name": "Công viên Thống Nhất",
          "district": "Hai Bà Trưng",
          "ward": "Lê Đại Hành",
          "address": "354 Lê Duẩn"
        },
        "group": null,
        "meetingPoint": "Cổng chính",
        "organizerName": "Hào Chu Văn",
        "organizerLabel": null,
        "startTime": "2027-01-09T10:00:00Z",
        "endTime": "2027-01-09T12:00:00Z",
        "scheduleText": "Thứ 7, 17:00 - 19:00",
        "costAmount": 0,
        "level": "ALL_LEVELS",
        "levelLabel": "Mọi trình độ",
        "currentParticipants": 1,
        "maxParticipants": 12,
        "full": false,
        "registrationOpen": true,
        "equipmentNote": null,
        "description": "...",
        "imageUrl": null,
        "status": "VISIBLE"
      },
      "status": "PENDING"
    }
  ]
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

### POST `/api/activities`

Tạo hoạt động; thêm `groupId` cho hoạt động nhóm (`park` khi đó tùy chọn). **Quyền:** Đăng nhập. **Thành công:** 201.

Request:

```json
{
  "title": "Giao lưu cầu lông",
  "sport": "cầu lông",
  "park": "thong-nhat",
  "date": "2027-01-09",
  "startTime": "17:00",
  "endTime": "19:00",
  "maxParticipants": 12,
  "costAmount": 0,
  "level": "ALL_LEVELS",
  "description": "Mang theo vợt",
  "meetingPoint": "Cổng chính"
}
```

Response:

```json
{
  "id": 1,
  "title": "Giao lưu cầu lông",
  "sport": {
    "code": "cầu lông",
    "name": "Cầu lông",
    "icon": "fa-table-tennis-paddle-ball",
    "color": "#10b981"
  },
  "park": {
    "slug": "thong-nhat",
    "name": "Công viên Thống Nhất",
    "district": "Hai Bà Trưng",
    "ward": "Lê Đại Hành",
    "address": "354 Lê Duẩn"
  },
  "group": null,
  "meetingPoint": "Cổng chính",
  "organizerName": "Hào Chu Văn",
  "organizerLabel": null,
  "startTime": "2027-01-09T10:00:00Z",
  "endTime": "2027-01-09T12:00:00Z",
  "scheduleText": "Thứ 7, 17:00 - 19:00",
  "costAmount": 0,
  "level": "ALL_LEVELS",
  "levelLabel": "Mọi trình độ",
  "currentParticipants": 1,
  "maxParticipants": 12,
  "full": false,
  "registrationOpen": true,
  "equipmentNote": null,
  "description": "...",
  "imageUrl": null,
  "status": "VISIBLE"
}
```

Lỗi: **400** Thiếu trường, thời gian không hợp lệ, môn/công viên không tồn tại; maxParticipants 2–500, costAmount 0–10.000.000; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải trưởng nhóm; **404** Nhóm không tồn tại.

### PATCH `/api/activities/{id}`

Sửa (trường null giữ nguyên). **Quyền:** Người tổ chức / trưởng nhóm. **Thành công:** 200.

Request:

```json
{
  "title": "Tên mới",
  "maxParticipants": 16,
  "costAmount": 30000,
  "level": "BEGINNER",
  "description": "...",
  "registrationOpen": false
}
```

Response:

```json
{
  "id": 1,
  "title": "Giao lưu cầu lông",
  "sport": {
    "code": "cầu lông",
    "name": "Cầu lông",
    "icon": "fa-table-tennis-paddle-ball",
    "color": "#10b981"
  },
  "park": {
    "slug": "thong-nhat",
    "name": "Công viên Thống Nhất",
    "district": "Hai Bà Trưng",
    "ward": "Lê Đại Hành",
    "address": "354 Lê Duẩn"
  },
  "group": null,
  "meetingPoint": "Cổng chính",
  "organizerName": "Hào Chu Văn",
  "organizerLabel": null,
  "startTime": "2027-01-09T10:00:00Z",
  "endTime": "2027-01-09T12:00:00Z",
  "scheduleText": "Thứ 7, 17:00 - 19:00",
  "costAmount": 0,
  "level": "ALL_LEVELS",
  "levelLabel": "Mọi trình độ",
  "currentParticipants": 1,
  "maxParticipants": 12,
  "full": false,
  "registrationOpen": true,
  "equipmentNote": null,
  "description": "...",
  "imageUrl": null,
  "status": "VISIBLE"
}
```

Lỗi: **400** Sức chứa nhỏ hơn số đã duyệt; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### DELETE `/api/activities/{id}`

Hủy (`CANCELLED`). **Quyền:** Người tổ chức / trưởng nhóm. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### POST `/api/activities/{id}/registrations`

Đăng ký tham gia. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "status": "PENDING"
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **404** Không tìm thấy; **409** Kết thúc, đóng, đủ người, đã đăng ký hoặc đã bị từ chối.

### DELETE `/api/activities/{id}/registrations/me`

Hủy đăng ký của tôi. **Quyền:** Đăng nhập. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **404** Chưa đăng ký; **409** Là người tổ chức, hoặc đã kết thúc.

### GET `/api/activities/{id}/registrations`

Yêu cầu chờ và người tham gia. **Quyền:** Người tổ chức / trưởng nhóm. **Thành công:** 200.

Response:

```json
{
  "requests": [
    {
      "id": 7,
      "name": "Minh Tuấn",
      "level": null,
      "at": "2026-12-20T03:00:00Z"
    }
  ],
  "members": []
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### POST `/api/activities/{id}/registrations/decision`

Duyệt (`approve=true`) hoặc từ chối; `ids` là id đăng ký. **Quyền:** Người tổ chức / trưởng nhóm. **Thành công:** 204.

Request:

```json
{
  "ids": [
    7
  ],
  "approve": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy; **409** Không đủ chỗ.

### POST `/api/activities/{id}/registrations/remove`

Loại người đã duyệt. **Quyền:** Người tổ chức / trưởng nhóm. **Thành công:** 204.

Request:

```json
{
  "ids": [
    7
  ]
}
```

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

## Nhóm

### GET `/api/groups`

Danh sách nhóm (không phân trang, không lọc phía server). **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "name": "Nhóm chạy bộ",
    "sport": {
      "code": "chạy bộ",
      "name": "Chạy bộ",
      "icon": "fa-person-running",
      "color": "#f97316"
    },
    "parkSlug": "thong-nhat",
    "parkName": "Công viên Thống Nhất",
    "joinPolicy": "APPROVAL",
    "members": 2,
    "maxMembers": 50,
    "recruiting": true,
    "schedule": "Thứ 3, 5",
    "description": "...",
    "imageUrl": null,
    "leaderName": "Hào Chu Văn",
    "foundedOn": "2026-12-01",
    "level": null,
    "fee": null,
    "meetingPoint": null
  }
]
```

### GET `/api/groups/{id}`

Chi tiết; `memberPreview` tối đa 6 tên. **Quyền:** Công khai. **Thành công:** 200.

Response:

```json
{
  "group": {
    "id": 1,
    "name": "Nhóm chạy bộ",
    "sport": {
      "code": "chạy bộ",
      "name": "Chạy bộ",
      "icon": "fa-person-running",
      "color": "#f97316"
    },
    "parkSlug": "thong-nhat",
    "parkName": "Công viên Thống Nhất",
    "joinPolicy": "APPROVAL",
    "members": 2,
    "maxMembers": 50,
    "recruiting": true,
    "schedule": "Thứ 3, 5",
    "description": "...",
    "imageUrl": null,
    "leaderName": "Hào Chu Văn",
    "foundedOn": "2026-12-01",
    "level": null,
    "fee": null,
    "meetingPoint": null
  },
  "highlights": [],
  "rules": [],
  "memberPreview": [
    "Hào Chu Văn"
  ],
  "activities": [
    {
      "id": 1,
      "title": "Giao lưu cầu lông",
      "sport": {
        "code": "cầu lông",
        "name": "Cầu lông",
        "icon": "fa-table-tennis-paddle-ball",
        "color": "#10b981"
      },
      "park": {
        "slug": "thong-nhat",
        "name": "Công viên Thống Nhất",
        "district": "Hai Bà Trưng",
        "ward": "Lê Đại Hành",
        "address": "354 Lê Duẩn"
      },
      "group": null,
      "meetingPoint": "Cổng chính",
      "organizerName": "Hào Chu Văn",
      "organizerLabel": null,
      "startTime": "2027-01-09T10:00:00Z",
      "endTime": "2027-01-09T12:00:00Z",
      "scheduleText": "Thứ 7, 17:00 - 19:00",
      "costAmount": 0,
      "level": "ALL_LEVELS",
      "levelLabel": "Mọi trình độ",
      "currentParticipants": 1,
      "maxParticipants": 12,
      "full": false,
      "registrationOpen": true,
      "equipmentNote": null,
      "description": "...",
      "imageUrl": null,
      "status": "VISIBLE"
    }
  ]
}
```

Lỗi: **404** Không tìm thấy.

### GET `/api/me/groups`

Nhóm tôi làm trưởng và nhóm đã tham gia/đang chờ. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "created": [
    {
      "id": 1,
      "name": "Nhóm chạy bộ",
      "sport": {
        "code": "chạy bộ",
        "name": "Chạy bộ",
        "icon": "fa-person-running",
        "color": "#f97316"
      },
      "parkSlug": "thong-nhat",
      "parkName": "Công viên Thống Nhất",
      "joinPolicy": "APPROVAL",
      "members": 2,
      "maxMembers": 50,
      "recruiting": true,
      "schedule": "Thứ 3, 5",
      "description": "...",
      "imageUrl": null,
      "leaderName": "Hào Chu Văn",
      "foundedOn": "2026-12-01",
      "level": null,
      "fee": null,
      "meetingPoint": null
    }
  ],
  "joined": [
    {
      "group": {
        "id": 1,
        "name": "Nhóm chạy bộ",
        "sport": {
          "code": "chạy bộ",
          "name": "Chạy bộ",
          "icon": "fa-person-running",
          "color": "#f97316"
        },
        "parkSlug": "thong-nhat",
        "parkName": "Công viên Thống Nhất",
        "joinPolicy": "APPROVAL",
        "members": 2,
        "maxMembers": 50,
        "recruiting": true,
        "schedule": "Thứ 3, 5",
        "description": "...",
        "imageUrl": null,
        "leaderName": "Hào Chu Văn",
        "foundedOn": "2026-12-01",
        "level": null,
        "fee": null,
        "meetingPoint": null
      },
      "status": "ACTIVE"
    }
  ]
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

### POST `/api/groups`

Tạo nhóm. **Quyền:** Đăng nhập. **Thành công:** 201.

Request:

```json
{
  "name": "Nhóm chạy bộ",
  "sport": "chạy bộ",
  "park": "thong-nhat",
  "joinPolicy": "APPROVAL",
  "schedule": "Thứ 3, 5",
  "description": "Chạy bộ buổi tối",
  "maxMembers": 50
}
```

Response:

```json
{
  "id": 1,
  "name": "Nhóm chạy bộ",
  "sport": {
    "code": "chạy bộ",
    "name": "Chạy bộ",
    "icon": "fa-person-running",
    "color": "#f97316"
  },
  "parkSlug": "thong-nhat",
  "parkName": "Công viên Thống Nhất",
  "joinPolicy": "APPROVAL",
  "members": 2,
  "maxMembers": 50,
  "recruiting": true,
  "schedule": "Thứ 3, 5",
  "description": "...",
  "imageUrl": null,
  "leaderName": "Hào Chu Văn",
  "foundedOn": "2026-12-01",
  "level": null,
  "fee": null,
  "meetingPoint": null
}
```

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ.

### PUT `/api/groups/{id}`

Sửa thông tin (gửi đủ trường). **Quyền:** Trưởng nhóm. **Thành công:** 200.

Request:

```json
{
  "name": "Nhóm chạy bộ",
  "sport": "chạy bộ",
  "park": "thong-nhat",
  "joinPolicy": "APPROVAL",
  "schedule": "Thứ 3, 5",
  "description": "Chạy bộ buổi tối",
  "maxMembers": 50
}
```

Response:

```json
{
  "id": 1,
  "name": "Nhóm chạy bộ",
  "sport": {
    "code": "chạy bộ",
    "name": "Chạy bộ",
    "icon": "fa-person-running",
    "color": "#f97316"
  },
  "parkSlug": "thong-nhat",
  "parkName": "Công viên Thống Nhất",
  "joinPolicy": "APPROVAL",
  "members": 2,
  "maxMembers": 50,
  "recruiting": true,
  "schedule": "Thứ 3, 5",
  "description": "...",
  "imageUrl": null,
  "leaderName": "Hào Chu Văn",
  "foundedOn": "2026-12-01",
  "level": null,
  "fee": null,
  "meetingPoint": null
}
```

Lỗi: **400** Sức chứa nhỏ hơn số thành viên; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### PUT `/api/groups/{id}/recruiting`

Mở/tạm dừng nhận thành viên. **Quyền:** Trưởng nhóm. **Thành công:** 204.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `value` | boolean, bắt buộc |  |

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### DELETE `/api/groups/{id}`

Giải tán (ẩn) và hủy hoạt động sắp tới. **Quyền:** Trưởng nhóm. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### POST `/api/groups/{id}/members`

Xin tham gia. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
{
  "status": "PENDING"
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **404** Không tìm thấy; **409** Tạm dừng nhận, đủ người, đã tham gia/đã gửi.

### DELETE `/api/groups/{id}/members/me`

Rời nhóm hoặc hủy yêu cầu. **Quyền:** Đăng nhập. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **404** Không tìm thấy; **409** Trưởng nhóm không thể rời.

### GET `/api/groups/{id}/workspace`

Nội dung nội bộ; `requests` chỉ có với trưởng nhóm; hoạt động từ 1 ngày trước đến 60 ngày tới. **Quyền:** Thành viên ACTIVE. **Thành công:** 200.

Response:

```json
{
  "group": {
    "id": 1,
    "name": "Nhóm chạy bộ",
    "sport": {
      "code": "chạy bộ",
      "name": "Chạy bộ",
      "icon": "fa-person-running",
      "color": "#f97316"
    },
    "parkSlug": "thong-nhat",
    "parkName": "Công viên Thống Nhất",
    "joinPolicy": "APPROVAL",
    "members": 2,
    "maxMembers": 50,
    "recruiting": true,
    "schedule": "Thứ 3, 5",
    "description": "...",
    "imageUrl": null,
    "leaderName": "Hào Chu Văn",
    "foundedOn": "2026-12-01",
    "level": null,
    "fee": null,
    "meetingPoint": null
  },
  "myRole": "LEADER",
  "members": [
    {
      "id": 5,
      "name": "Minh Tuấn",
      "level": null,
      "role": "MEMBER",
      "joinedAt": "2026-12-20T03:00:00Z"
    }
  ],
  "requests": [],
  "announcements": [
    {
      "id": 1,
      "title": "...",
      "body": "...",
      "pinned": false,
      "createdAt": "2026-12-20T03:00:00Z"
    }
  ],
  "activities": [
    {
      "activity": {
        "id": 1,
        "title": "Giao lưu cầu lông",
        "sport": {
          "code": "cầu lông",
          "name": "Cầu lông",
          "icon": "fa-table-tennis-paddle-ball",
          "color": "#10b981"
        },
        "park": {
          "slug": "thong-nhat",
          "name": "Công viên Thống Nhất",
          "district": "Hai Bà Trưng",
          "ward": "Lê Đại Hành",
          "address": "354 Lê Duẩn"
        },
        "group": null,
        "meetingPoint": "Cổng chính",
        "organizerName": "Hào Chu Văn",
        "organizerLabel": null,
        "startTime": "2027-01-09T10:00:00Z",
        "endTime": "2027-01-09T12:00:00Z",
        "scheduleText": "Thứ 7, 17:00 - 19:00",
        "costAmount": 0,
        "level": "ALL_LEVELS",
        "levelLabel": "Mọi trình độ",
        "currentParticipants": 1,
        "maxParticipants": 12,
        "full": false,
        "registrationOpen": true,
        "equipmentNote": null,
        "description": "...",
        "imageUrl": null,
        "status": "VISIBLE"
      },
      "myStatus": null
    }
  ]
}
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải thành viên; **404** Không tìm thấy.

### POST `/api/groups/{id}/requests/decision`

Duyệt/từ chối; `ids` là id thành viên. **Quyền:** Trưởng nhóm. **Thành công:** 204.

Request:

```json
{
  "ids": [
    5
  ],
  "approve": true
}
```

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy; **409** Đủ người.

### PUT `/api/groups/{id}/members/{memberId}/role`

Đặt DEPUTY hoặc MEMBER. **Quyền:** Trưởng nhóm. **Thành công:** 204.

Request:

```json
{
  "role": "DEPUTY"
}
```

Lỗi: **400** Không hỗ trợ chuyển LEADER; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy; **409** Quá 3 nhóm phó.

### DELETE `/api/groups/{id}/members/{memberId}`

Loại thành viên. **Quyền:** Trưởng nhóm. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### POST `/api/groups/{id}/announcements`

Đăng thông báo (không có response body). **Quyền:** Trưởng nhóm. **Thành công:** 201.

Request:

```json
{
  "title": "Lịch tuần này",
  "body": "Tập trung lúc 18h",
  "pinned": true
}
```

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### PUT `/api/groups/{id}/announcements/{announcementId}/pinned`

Ghim/bỏ ghim. **Quyền:** Trưởng nhóm. **Thành công:** 204.

| Query param | Kiểu | Mô tả |
|---|---|---|
| `value` | boolean, bắt buộc |  |

Lỗi: **400** Dữ liệu/tham số không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

### DELETE `/api/groups/{id}/announcements/{announcementId}`

Xóa thông báo. **Quyền:** Trưởng nhóm. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không đủ quyền; **404** Không tìm thấy.

## Thông báo cá nhân

### GET `/api/me/notifications`

30 thông báo mới nhất. **Quyền:** Đăng nhập. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "title": "...",
    "message": "...",
    "icon": "fa-bell",
    "category": "activity",
    "unread": true,
    "createdAt": "2026-12-20T03:00:00Z"
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

### POST `/api/me/notifications/{id}/read`

Đánh dấu đã đọc. **Quyền:** Đăng nhập. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **404** Không có hoặc của người khác.

### POST `/api/me/notifications/read-all`

Đọc tất cả. **Quyền:** Đăng nhập. **Thành công:** 204.

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ.

## Quản trị: hoạt động

### GET `/api/admin/activities`

Toàn bộ hoạt động, gồm mục đã ẩn/khóa (không phân trang). **Quyền:** ADMIN. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "title": "Giải giao hữu",
    "sport": "cầu lông",
    "parkSlug": "thong-nhat",
    "meetingPoint": "Cổng chính",
    "date": "2027-01-10",
    "startTime": "08:00",
    "endTime": "10:00",
    "schedule": "",
    "level": "ALL_LEVELS",
    "organizer": "BTC",
    "costAmount": 0,
    "maxParticipants": 30,
    "equipmentNote": "",
    "description": "",
    "image": "",
    "currentParticipants": 0,
    "status": "visible",
    "park": "Công viên Thống Nhất",
    "levelLabel": "Mọi trình độ"
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### POST `/api/admin/activities`

Thêm hoạt động. **Quyền:** ADMIN. **Thành công:** 201.

Request:

```json
{
  "title": "Giải giao hữu",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "meetingPoint": "Cổng chính",
  "date": "2027-01-10",
  "startTime": "08:00",
  "endTime": "10:00",
  "schedule": "",
  "level": "ALL_LEVELS",
  "organizer": "BTC",
  "costAmount": 0,
  "maxParticipants": 30,
  "equipmentNote": "",
  "description": "",
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "title": "Giải giao hữu",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "meetingPoint": "Cổng chính",
  "date": "2027-01-10",
  "startTime": "08:00",
  "endTime": "10:00",
  "schedule": "",
  "level": "ALL_LEVELS",
  "organizer": "BTC",
  "costAmount": 0,
  "maxParticipants": 30,
  "equipmentNote": "",
  "description": "",
  "image": "",
  "currentParticipants": 0,
  "status": "visible",
  "park": "Công viên Thống Nhất",
  "levelLabel": "Mọi trình độ"
}
```

Lỗi: **400** Giờ sai, môn/công viên không tồn tại; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### PUT `/api/admin/activities/{id}`

Sửa hoạt động. **Quyền:** ADMIN. **Thành công:** 200.

Request:

```json
{
  "title": "Giải giao hữu",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "meetingPoint": "Cổng chính",
  "date": "2027-01-10",
  "startTime": "08:00",
  "endTime": "10:00",
  "schedule": "",
  "level": "ALL_LEVELS",
  "organizer": "BTC",
  "costAmount": 0,
  "maxParticipants": 30,
  "equipmentNote": "",
  "description": "",
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "title": "Giải giao hữu",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "meetingPoint": "Cổng chính",
  "date": "2027-01-10",
  "startTime": "08:00",
  "endTime": "10:00",
  "schedule": "",
  "level": "ALL_LEVELS",
  "organizer": "BTC",
  "costAmount": 0,
  "maxParticipants": 30,
  "equipmentNote": "",
  "description": "",
  "image": "",
  "currentParticipants": 0,
  "status": "visible",
  "park": "Công viên Thống Nhất",
  "levelLabel": "Mọi trình độ"
}
```

Lỗi: **400** Dữ liệu không hợp lệ; sức chứa nhỏ hơn số đã duyệt; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **404** Không tìm thấy.

### PATCH `/api/admin/activities/status`

Ẩn (`off=true`) / hiện. **Quyền:** ADMIN. **Thành công:** 204.

Request:

```json
{
  "ids": [
    1
  ],
  "off": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

Hoạt động đã `CANCELLED` bị bỏ qua.

## Quản trị: công viên

### GET `/api/admin/parks`

Toàn bộ công viên, gồm mục đã ẩn/khóa (không phân trang). **Quyền:** ADMIN. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "name": "Công viên Thử",
    "ward": "Phường A",
    "district": "Quận B",
    "address": "Số 1",
    "openHours": "05:00 - 22:00",
    "areaSize": "2 ha",
    "crowdLevel": "MODERATE",
    "rating": 4.0,
    "latitude": 21.0,
    "longitude": 105.8,
    "description": "",
    "facilities": [
      "Bãi gửi xe"
    ],
    "sports": [
      "cầu lông"
    ],
    "image": "",
    "slug": "thu",
    "status": "visible"
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### POST `/api/admin/parks`

Thêm công viên. **Quyền:** ADMIN. **Thành công:** 201.

Request:

```json
{
  "name": "Công viên Thử",
  "ward": "Phường A",
  "district": "Quận B",
  "address": "Số 1",
  "openHours": "05:00 - 22:00",
  "areaSize": "2 ha",
  "crowdLevel": "MODERATE",
  "rating": 4.0,
  "latitude": 21.0,
  "longitude": 105.8,
  "description": "",
  "facilities": [
    "Bãi gửi xe"
  ],
  "sports": [
    "cầu lông"
  ],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "name": "Công viên Thử",
  "ward": "Phường A",
  "district": "Quận B",
  "address": "Số 1",
  "openHours": "05:00 - 22:00",
  "areaSize": "2 ha",
  "crowdLevel": "MODERATE",
  "rating": 4.0,
  "latitude": 21.0,
  "longitude": 105.8,
  "description": "",
  "facilities": [
    "Bãi gửi xe"
  ],
  "sports": [
    "cầu lông"
  ],
  "image": "",
  "slug": "thu",
  "status": "visible"
}
```

Lỗi: **400** Trường không hợp lệ, môn không tồn tại; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### PUT `/api/admin/parks/{id}`

Sửa công viên. **Quyền:** ADMIN. **Thành công:** 200.

Request:

```json
{
  "name": "Công viên Thử",
  "ward": "Phường A",
  "district": "Quận B",
  "address": "Số 1",
  "openHours": "05:00 - 22:00",
  "areaSize": "2 ha",
  "crowdLevel": "MODERATE",
  "rating": 4.0,
  "latitude": 21.0,
  "longitude": 105.8,
  "description": "",
  "facilities": [
    "Bãi gửi xe"
  ],
  "sports": [
    "cầu lông"
  ],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "name": "Công viên Thử",
  "ward": "Phường A",
  "district": "Quận B",
  "address": "Số 1",
  "openHours": "05:00 - 22:00",
  "areaSize": "2 ha",
  "crowdLevel": "MODERATE",
  "rating": 4.0,
  "latitude": 21.0,
  "longitude": 105.8,
  "description": "",
  "facilities": [
    "Bãi gửi xe"
  ],
  "sports": [
    "cầu lông"
  ],
  "image": "",
  "slug": "thu",
  "status": "visible"
}
```

Lỗi: **400** Dữ liệu không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **404** Không tìm thấy.

### PATCH `/api/admin/parks/status`

Ẩn (`off=true`) / hiện. **Quyền:** ADMIN. **Thành công:** 204.

Request:

```json
{
  "ids": [
    1
  ],
  "off": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

Id không tồn tại bị bỏ qua, vẫn trả 204.

## Quản trị: nhóm

### GET `/api/admin/groups`

Toàn bộ nhóm, gồm mục đã ẩn/khóa (không phân trang). **Quyền:** ADMIN. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "name": "Nhóm Admin tạo",
    "sport": "cầu lông",
    "parkSlug": "thong-nhat",
    "leaderEmail": "haochuvan@example.com",
    "foundedOn": "2026-12-01",
    "maxMembers": 50,
    "joinPolicy": "OPEN",
    "schedule": "",
    "level": "",
    "fee": "",
    "meetingPoint": "",
    "description": "",
    "highlights": [],
    "rules": [],
    "image": "",
    "leader": "Hào Chu Văn",
    "members": 1,
    "park": "Công viên Thống Nhất",
    "status": "visible"
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### POST `/api/admin/groups`

Thêm nhóm. **Quyền:** ADMIN. **Thành công:** 201.

Request:

```json
{
  "name": "Nhóm Admin tạo",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "leaderEmail": "haochuvan@example.com",
  "foundedOn": "2026-12-01",
  "maxMembers": 50,
  "joinPolicy": "OPEN",
  "schedule": "",
  "level": "",
  "fee": "",
  "meetingPoint": "",
  "description": "",
  "highlights": [],
  "rules": [],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "name": "Nhóm Admin tạo",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "leaderEmail": "haochuvan@example.com",
  "foundedOn": "2026-12-01",
  "maxMembers": 50,
  "joinPolicy": "OPEN",
  "schedule": "",
  "level": "",
  "fee": "",
  "meetingPoint": "",
  "description": "",
  "highlights": [],
  "rules": [],
  "image": "",
  "leader": "Hào Chu Văn",
  "members": 1,
  "park": "Công viên Thống Nhất",
  "status": "visible"
}
```

Lỗi: **400** Email trưởng nhóm/môn/công viên không tồn tại; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### PUT `/api/admin/groups/{id}`

Sửa nhóm. **Quyền:** ADMIN. **Thành công:** 200.

Request:

```json
{
  "name": "Nhóm Admin tạo",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "leaderEmail": "haochuvan@example.com",
  "foundedOn": "2026-12-01",
  "maxMembers": 50,
  "joinPolicy": "OPEN",
  "schedule": "",
  "level": "",
  "fee": "",
  "meetingPoint": "",
  "description": "",
  "highlights": [],
  "rules": [],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "name": "Nhóm Admin tạo",
  "sport": "cầu lông",
  "parkSlug": "thong-nhat",
  "leaderEmail": "haochuvan@example.com",
  "foundedOn": "2026-12-01",
  "maxMembers": 50,
  "joinPolicy": "OPEN",
  "schedule": "",
  "level": "",
  "fee": "",
  "meetingPoint": "",
  "description": "",
  "highlights": [],
  "rules": [],
  "image": "",
  "leader": "Hào Chu Văn",
  "members": 1,
  "park": "Công viên Thống Nhất",
  "status": "visible"
}
```

Lỗi: **400** Dữ liệu không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **404** Không tìm thấy.

### PATCH `/api/admin/groups/status`

Ẩn (`off=true`) / hiện. **Quyền:** ADMIN. **Thành công:** 204.

Request:

```json
{
  "ids": [
    1
  ],
  "off": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

Id không tồn tại bị bỏ qua, vẫn trả 204.

## Quản trị: tin tức

### GET `/api/admin/news`

Toàn bộ tin tức, gồm mục đã ẩn/khóa (không phân trang). **Quyền:** ADMIN. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "title": "Tin thử",
    "category": "Sự kiện",
    "date": "2026-12-23",
    "summary": "Tóm tắt",
    "content": [
      "Đoạn 1"
    ],
    "image": "",
    "status": "visible"
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### POST `/api/admin/news`

Thêm tin tức. **Quyền:** ADMIN. **Thành công:** 201.

Request:

```json
{
  "title": "Tin thử",
  "category": "Sự kiện",
  "date": "2026-12-23",
  "summary": "Tóm tắt",
  "content": [
    "Đoạn 1"
  ],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "title": "Tin thử",
  "category": "Sự kiện",
  "date": "2026-12-23",
  "summary": "Tóm tắt",
  "content": [
    "Đoạn 1"
  ],
  "image": "",
  "status": "visible"
}
```

Lỗi: **400** Thiếu title/category/date; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### PUT `/api/admin/news/{id}`

Sửa tin tức. **Quyền:** ADMIN. **Thành công:** 200.

Request:

```json
{
  "title": "Tin thử",
  "category": "Sự kiện",
  "date": "2026-12-23",
  "summary": "Tóm tắt",
  "content": [
    "Đoạn 1"
  ],
  "image": ""
}
```

Response:

```json
{
  "id": 1,
  "title": "Tin thử",
  "category": "Sự kiện",
  "date": "2026-12-23",
  "summary": "Tóm tắt",
  "content": [
    "Đoạn 1"
  ],
  "image": "",
  "status": "visible"
}
```

Lỗi: **400** Dữ liệu không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **404** Không tìm thấy.

### PATCH `/api/admin/news/status`

Ẩn (`off=true`) / hiện. **Quyền:** ADMIN. **Thành công:** 204.

Request:

```json
{
  "ids": [
    1
  ],
  "off": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

Id không tồn tại bị bỏ qua, vẫn trả 204.

## Quản trị: người dùng

### GET `/api/admin/users`

Toàn bộ người dùng, gồm mục đã ẩn/khóa (không phân trang). **Quyền:** ADMIN. **Thành công:** 200.

Response:

```json
[
  {
    "id": 1,
    "name": "Người Dùng Mới",
    "email": "nguoimoi@example.com",
    "role": "USER",
    "status": "active",
    "joined": "2026-12-23",
    "joinedCount": 0,
    "createdCount": 0,
    "groupCount": 0,
    "lastActiveDays": 0
  }
]
```

Lỗi: **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN.

### POST `/api/admin/users`

Thêm người dùng. **Quyền:** ADMIN. **Thành công:** 201.

Request:

```json
{
  "name": "Người Dùng Mới",
  "email": "nguoimoi@example.com",
  "role": "USER",
  "password": "matkhau123"
}
```

Response:

```json
{
  "id": 1,
  "name": "Người Dùng Mới",
  "email": "nguoimoi@example.com",
  "role": "USER",
  "status": "active",
  "joined": "2026-12-23",
  "joinedCount": 0,
  "createdCount": 0,
  "groupCount": 0,
  "lastActiveDays": 0
}
```

Lỗi: **400** Thiếu trường; mật khẩu bắt buộc, 8–72; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **409** Email đã dùng.

### PUT `/api/admin/users/{id}`

Sửa người dùng. **Quyền:** ADMIN. **Thành công:** 200.

Request:

```json
{
  "name": "Người Dùng Mới",
  "email": "nguoimoi@example.com",
  "role": "USER",
  "password": "matkhau123"
}
```

Response:

```json
{
  "id": 1,
  "name": "Người Dùng Mới",
  "email": "nguoimoi@example.com",
  "role": "USER",
  "status": "active",
  "joined": "2026-12-23",
  "joinedCount": 0,
  "createdCount": 0,
  "groupCount": 0,
  "lastActiveDays": 0
}
```

Lỗi: **400** Dữ liệu không hợp lệ; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **404** Không tìm thấy; **409** Email đã dùng hoặc tự bỏ quyền admin.

### PATCH `/api/admin/users/status`

Khóa (`off=true`) / mở khóa. **Quyền:** ADMIN. **Thành công:** 204.

Request:

```json
{
  "ids": [
    1
  ],
  "off": true
}
```

Lỗi: **400** ids rỗng; **401** Chưa đăng nhập hoặc token không hợp lệ; **403** Không phải ADMIN; **409** Tự khóa chính mình.

Id không tồn tại bị bỏ qua, vẫn trả 204.

---

[⬅️ Sơ đồ hoạt động và trạng thái](activity-diagrams.md) · [Sơ đồ tuần tự ➡️](sequence-diagrams.md)

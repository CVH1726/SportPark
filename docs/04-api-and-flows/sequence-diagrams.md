# Sequence Diagram

## 1. Đăng nhập

```mermaid
sequenceDiagram
    actor U as Người dùng
    participant FE as login.html / api.js
    participant C as AuthController
    participant S as AuthService
    participant L as LoginAttemptService
    participant DB as PostgreSQL
    U->>FE: Email, mật khẩu
    FE->>C: POST /api/auth/login
    C->>S: login(request, ip)
    S->>L: checkAllowed(email, ip)
    alt Vượt giới hạn
        S-->>FE: 429
    else Được phép
        S->>DB: findByEmailIgnoreCase
        S->>S: BCrypt matches (hash giả nếu không có user)
        alt Sai thông tin
            S->>L: recordFailure
            S-->>FE: 401
        else Tài khoản LOCKED
            S-->>FE: 403
        else Thành công
            S->>L: recordSuccess
            S->>DB: INSERT refresh_tokens (SHA-256)
            S-->>FE: 200 accessToken, refreshToken, user
            FE->>FE: lưu localStorage hoặc sessionStorage
        end
    end
```

## 2. Tự làm mới token

```mermaid
sequenceDiagram
    participant FE as api.js
    participant API as Backend
    participant DB as PostgreSQL
    FE->>API: Request với access token hết hạn
    API-->>FE: 401
    FE->>API: POST /api/auth/refresh
    API->>DB: tìm theo token_hash
    alt Hợp lệ
        API->>DB: revoked_at = now, tạo token mới
        API-->>FE: 200 cặp token mới
        FE->>API: Gửi lại request ban đầu
        API-->>FE: Kết quả
    else Đã thu hồi quá 10 giây (nghi bị lộ)
        API->>DB: thu hồi mọi token của user
        API-->>FE: 401
        FE->>FE: xóa phiên, về login.html?need=expired
    else Sai hoặc hết hạn
        API-->>FE: 401
        FE->>FE: xóa phiên, về login.html?need=expired
    end
```

## 3. Đăng ký và duyệt tham gia hoạt động

```mermaid
sequenceDiagram
    actor M as Thành viên
    actor O as Người tổ chức
    participant API as ActivityUserController / Service
    participant DB as PostgreSQL
    M->>API: POST /api/activities/{id}/registrations
    API->>DB: SELECT activity FOR UPDATE
    API->>DB: đếm APPROVED, tìm đăng ký cũ
    alt Không đủ điều kiện
        API-->>M: 404 hoặc 409
    else Hợp lệ
        API->>DB: lưu đăng ký PENDING (hoặc APPROVED nếu là thành viên nhóm)
        opt PENDING
            API->>DB: notification cho người tổ chức
        end
        API-->>M: 200 status
    end
    O->>API: GET /api/activities/{id}/registrations
    API-->>O: requests, members
    O->>API: POST .../registrations/decision {ids, approve}
    API->>DB: khóa activity, cập nhật trạng thái
    alt approve và vượt sức chứa
        API-->>O: 409 (rollback toàn bộ)
    else
        API->>DB: notification cho người được xử lý
        API-->>O: 204
    end
```

## 4. Tạo hoạt động

```mermaid
sequenceDiagram
    actor U as Thành viên
    participant API as ActivityUserService
    participant DB as PostgreSQL
    U->>API: POST /api/activities
    API->>DB: tìm sport, park (và group nếu có groupId)
    alt Có groupId nhưng không phải trưởng nhóm
        API-->>U: 403
    else Giờ sai hoặc bắt đầu trong quá khứ
        API-->>U: 400
    else Hợp lệ
        API->>DB: INSERT activities
        API->>DB: INSERT activity_registrations (APPROVED cho người tổ chức)
        API-->>U: 201 ActivityDto
    end
```

## 5. Gia nhập nhóm cần duyệt

```mermaid
sequenceDiagram
    actor M as Thành viên
    actor L as Nhóm trưởng
    participant API as GroupService
    participant DB as PostgreSQL
    M->>API: POST /api/groups/{id}/members
    API->>DB: khóa dòng nhóm
    API->>DB: group_members = PENDING
    API->>DB: notification cho trưởng nhóm
    API-->>M: 200 PENDING
    L->>API: GET /api/groups/{id}/workspace
    API-->>L: members, requests
    L->>API: POST /api/groups/{id}/requests/decision
    API->>DB: ACTIVE hoặc REJECTED, gửi notification
    API-->>L: 204
```

## 6. Admin khóa tài khoản

```mermaid
sequenceDiagram
    actor A as Admin
    participant API as AdminService
    participant DB as PostgreSQL
    actor U as Người bị khóa
    A->>API: PATCH /api/admin/users/status {ids, off: true}
    alt ids chứa chính admin
        API-->>A: 409
    else
        API->>DB: users.status = LOCKED
        API->>DB: thu hồi refresh token
        API-->>A: 204
        U->>API: Request bất kỳ cần đăng nhập
        API->>DB: filter đọc user, thấy LOCKED
        API-->>U: 401
    end
```

<p align="center"><img src="../assets/banners/system-architecture.svg" alt="Kiến trúc hệ thống" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Kiến trúc hệ thống

## 1. Tổng quan

Ứng dụng nguyên khối (monolith) ba lớp: frontend tĩnh, REST API Spring Boot, PostgreSQL.

| Thành phần | Công nghệ |
|---|---|
| Frontend | HTML, CSS, JavaScript thuần (không build step); Leaflet (đóng gói trong `vendor/`); Font Awesome, Google Fonts qua CDN |
| Backend | Java 21, Spring Boot 3.5.0: Web, Data JPA, Validation, Security, Actuator; JJWT 0.12.6; Lombok; springdoc-openapi 2.8.9 |
| Database | PostgreSQL 16, Flyway |
| Test | JUnit 5, MockMvc, Testcontainers |
| Triển khai | Docker Compose, nginx (production) |

## 2. Môi trường development

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart LR
    B["Trình duyệt"] -->|"HTML/CSS/JS :5500 hoặc :5501"| LS["Live Server"]
    B -->|"REST JSON :8080, Bearer token"| API["Spring Boot (profile dev)"]
    API -->|"JDBC :5432"| DB[("PostgreSQL 16 (Docker)")]
    API -.->|"nạp khi bảng users trống"| SEED["db/seed/dev-seed.sql"]
```

## 3. Môi trường production (`deploy/docker-compose.prod.yml`)

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart LR
    U["Người dùng"] -->|HTTPS| TLS["Lớp TLS (tự bổ sung)"]
    TLS -.->|HTTP| WEB
    subgraph COMPOSE["Docker Compose: sportpark-prod"]
        WEB["web: nginx<br/>phục vụ frontend"] -->|"/api/"| APP["app: Spring Boot (prod)"]
        APP --> DB[("db: PostgreSQL<br/>volume pgdata")]
    end
```

Compose không chứa lớp TLS.

## 4. Phân lớp backend

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    REQ["HTTP request"] --> F["CORS + JwtAuthenticationFilter + SecurityConfig"]
    F --> C["Controller: nhận tham số, @Valid"]
    C --> S["Service: nghiệp vụ, quyền theo ngữ cảnh, transaction"]
    S --> R["Repository (Spring Data JPA, Specification)"]
    R --> D[("PostgreSQL")]
    C -.->|lỗi| H["GlobalExceptionHandler → ProblemDetail"]
    S -.->|ApiException| H
```

- Package được chia **theo tính năng** (`activity`, `group`, `park`...), không chia theo lớp.
- DTO là Java `record`; entity không trả thẳng ra API.
- `spring.jpa.open-in-view: false`: mọi truy cập quan hệ lazy nằm trong transaction.
- Ngoại lệ: `SportController` gọi thẳng repository; `StatsController` chứa luôn logic.

## 5. Kiến trúc frontend

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart LR
    API_JS["api.js<br/>gọi API, token"] --> AUTH["auth.js"]
    API_JS --> PUB["public-data.js<br/>nạp dữ liệu công khai"]
    DATA["data.js<br/>dữ liệu mẫu dự phòng, sportCatalog"] --> PUB
    PUB --> PAGES["Script từng trang"]
    AUTH --> COMMON["common.js<br/>header, thông báo, modal"]
    COMMON --> PAGES
    API_JS --> ADMIN["admin.js<br/>AdminStore, bảng CRUD"]
```

## 6. Quyết định đáng chú ý

| Quyết định | Hệ quả |
|---|---|
| Stateless, token trong header, tắt CSRF | Không dùng cookie; token nằm trong Web Storage nên phải chống XSS |
| Số người tham gia tính từ `activity_registrations` | Không có cột đếm; danh sách dùng truy vấn gộp |
| "Ẩn" thay vì xóa | Giữ lịch sử |
| Giới hạn tần suất trong bộ nhớ | Chỉ đúng khi chạy một instance |

---

[⬅️ Bảo mật và xác thực](security-and-auth.md) · [Từ điển dữ liệu ➡️](../03-database/database-schema.md)

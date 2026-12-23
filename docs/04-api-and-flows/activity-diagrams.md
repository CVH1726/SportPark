<p align="center"><img src="../assets/banners/activity-diagrams.svg" alt="Sơ đồ hoạt động và trạng thái" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Activity Diagram

## 1. Đăng ký tham gia hoạt động

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    S([Bấm tham gia]) --> L{Đã đăng nhập?}
    L -- Không --> LG[Chuyển tới login.html] --> E([Kết thúc])
    L -- Có --> V{Hoạt động VISIBLE?}
    V -- Không --> N[404] --> E
    V -- Có --> T{Chưa kết thúc, đang mở, còn chỗ?}
    T -- Không --> C[409] --> E
    T -- Có --> R{Đã có đăng ký?}
    R -- "PENDING / APPROVED / REJECTED" --> C
    R -- "Chưa có / CANCELLED" --> G{Là thành viên ACTIVE của nhóm tổ chức?}
    G -- Có --> AP[APPROVED] --> E
    G -- Không --> PE[PENDING và báo người tổ chức] --> E
```

## 2. Vòng đời đăng ký

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
stateDiagram-v2
    [*] --> PENDING: đăng ký
    [*] --> APPROVED: thành viên nhóm / người tổ chức
    PENDING --> APPROVED: chấp nhận
    PENDING --> REJECTED: từ chối
    PENDING --> CANCELLED: tự hủy
    APPROVED --> CANCELLED: tự hủy, rời hoặc bị loại khỏi nhóm
    APPROVED --> REJECTED: bị loại khỏi hoạt động
    CANCELLED --> PENDING: đăng ký lại
    CANCELLED --> APPROVED: đăng ký lại (thành viên nhóm)
```

## 3. Vòng đời hoạt động

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
stateDiagram-v2
    [*] --> VISIBLE: tạo
    VISIBLE --> CANCELLED: người tổ chức hủy
    VISIBLE --> HIDDEN: admin ẩn
    HIDDEN --> VISIBLE: admin hiện
```

## 4. Vòng đời thành viên nhóm

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
stateDiagram-v2
    [*] --> ACTIVE: vào nhóm OPEN hoặc tạo nhóm
    [*] --> PENDING: xin vào nhóm APPROVAL
    PENDING --> ACTIVE: trưởng nhóm duyệt
    PENDING --> REJECTED: từ chối
    PENDING --> LEFT: tự hủy yêu cầu
    ACTIVE --> LEFT: rời hoặc bị loại
    LEFT --> PENDING: xin lại
    LEFT --> ACTIVE: vào lại nhóm OPEN
    REJECTED --> PENDING: xin lại
```

## 5. Tạo và quản lý nhóm

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    A([Tạo nhóm]) --> B{Dữ liệu hợp lệ?}
    B -- Không --> X[400]
    B -- Có --> C[Lưu nhóm, người tạo là LEADER]
    C --> D{Thao tác của trưởng nhóm}
    D --> E[Duyệt yêu cầu]
    D --> F["Đặt nhóm phó (tối đa 3)"]
    D --> G[Đăng thông báo, báo mọi thành viên]
    D --> H[Thêm hoạt động nhóm]
    D --> I["Giải tán: nhóm HIDDEN, hủy hoạt động sắp tới"]
```

## 6. Khởi động backend

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart TD
    A([Khởi động]) --> B[Flyway migrate] --> C[Hibernate validate]
    C --> D{sportpark.seed.enabled?}
    D -- Có --> E{users trống?}
    E -- Có --> F[Nạp dev-seed.sql, dời ngày hoạt động]
    E -- Không --> Z([Sẵn sàng])
    F --> Z
    D -- Không --> G{sports trống?}
    G -- Có --> H[Nạp sports.sql] --> I
    G -- Không --> I{Có ADMIN_EMAIL chưa tồn tại?}
    I -- Không --> Z
    I -- Có --> J{Mật khẩu ≥ 12 ký tự?}
    J -- Có --> K[Tạo admin] --> Z
    J -- Không --> Q[Dừng với lỗi]
```

---

[⬅️ Migration với Flyway](../03-database/migration-guide.md) · [Tài liệu REST API ➡️](api-endpoints.md)

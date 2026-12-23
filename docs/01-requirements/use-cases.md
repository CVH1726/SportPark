<p align="center"><img src="../assets/banners/use-cases.svg" alt="Use Case" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Use Case

## Sơ đồ tổng quát

```mermaid
%%{init: {"theme":"base","themeVariables":{"primaryColor":"#ccfbf1","primaryBorderColor":"#0d9488","primaryTextColor":"#0f1923","lineColor":"#f97316","secondaryColor":"#ffedd5","tertiaryColor":"#eff6ff","actorBkg":"#1b2d3d","actorTextColor":"#f1f5f9","actorBorder":"#2dd4bf","noteBkgColor":"#ffedd5","textColor":"#0f1923","actorLineColor":"#94a3b8","signalColor":"#f97316","signalTextColor":"#f97316","labelTextColor":"#0f1923","loopTextColor":"#f97316"}}}%%
flowchart LR
    G(["Khách"])
    M(["Thành viên"])
    O(["Người tổ chức / Nhóm trưởng"])
    A(["Quản trị viên"])
    subgraph S["Hệ thống SportPark"]
        UC01(["UC-01 Đăng ký / đăng nhập"])
        UC02(["UC-02 Tìm kiếm hoạt động"])
        UC03(["UC-03 Tạo hoạt động"])
        UC04(["UC-04 Đăng ký tham gia"])
        UC05(["UC-05 Duyệt yêu cầu tham gia"])
        UC06(["UC-06 Tạo nhóm"])
        UC07(["UC-07 Tham gia nhóm"])
        UC08(["UC-08 Quản lý nhóm"])
        UC09(["UC-09 Gửi liên hệ"])
        UC10(["UC-10 Quản trị nội dung"])
        UC11(["UC-11 Quản lý người dùng"])
    end
    G --- UC01 & UC02 & UC09
    M --- UC03 & UC04 & UC06 & UC07
    O --- UC05 & UC08
    A --- UC10 & UC11
    M -. kế thừa .-> G
    O -. kế thừa .-> M
    A -. kế thừa .-> M
```

## UC-01 – Đăng ký / đăng nhập

- **Tác nhân:** Khách
- **Tiền điều kiện:** Chưa đăng nhập

**Luồng chính**

1. Mở `login.html`, nhập thông tin
2. Frontend gọi `/api/auth/register` hoặc `/api/auth/login`
3. Backend kiểm tra, cấp access token và refresh token
4. Frontend lưu phiên (localStorage nếu "Ghi nhớ đăng nhập", ngược lại sessionStorage)

**Luồng ngoại lệ**

- E1: Email trùng → 409
- E2: Sai thông tin → 401
- E3: Tài khoản khóa → 403
- E4: Sai quá nhiều → 429

## UC-02 – Tìm kiếm hoạt động

- **Tác nhân:** Khách, Thành viên
- **Tiền điều kiện:** —

**Luồng chính**

1. Mở trang Hoạt động hoặc Bản đồ
2. Hệ thống tải dữ liệu từ API công khai
3. Người dùng lọc, sắp xếp, mở chi tiết

**Luồng ngoại lệ**

- E1: Không gọi được API → giao diện dùng dữ liệu mẫu trong `data.js` và báo lỗi
- E2: Tham số API sai → 400

## UC-03 – Tạo hoạt động

- **Tác nhân:** Thành viên
- **Tiền điều kiện:** Đã đăng nhập

**Luồng chính**

1. Nhập tên, môn, công viên, ngày, giờ, sức chứa, chi phí, trình độ
2. Gửi `POST /api/activities`
3. Hệ thống tạo hoạt động và đăng ký `APPROVED` cho người tổ chức

**Luồng ngoại lệ**

- E1: Chưa đăng nhập → chuyển tới trang đăng nhập
- E2: Thời gian trong quá khứ / giờ sai → 400
- E3: Công viên hoặc môn không tồn tại → 400

## UC-04 – Đăng ký tham gia

- **Tác nhân:** Thành viên
- **Tiền điều kiện:** Hoạt động `VISIBLE`

**Luồng chính**

1. Bấm tham gia
2. Hệ thống khóa dòng hoạt động, kiểm tra điều kiện
3. Tạo/cập nhật đăng ký `PENDING` (hoặc `APPROVED` nếu là thành viên nhóm)
4. Thông báo cho người tổ chức

**Luồng ngoại lệ**

- E1: Đã kết thúc / đóng / đủ người → 409
- E2: Đã đăng ký hoặc đã bị từ chối → 409
- E3: Hoạt động không còn hiển thị → 404

## UC-05 – Duyệt yêu cầu tham gia

- **Tác nhân:** Người tổ chức, Nhóm trưởng
- **Tiền điều kiện:** Có yêu cầu `PENDING`

**Luồng chính**

1. Mở cửa sổ Quản lý
2. Chọn yêu cầu, chấp nhận hoặc từ chối
3. Hệ thống đổi trạng thái và gửi thông báo

**Luồng ngoại lệ**

- E1: Không có quyền → 403
- E2: Vượt sức chứa → 409

## UC-06 – Tạo nhóm

- **Tác nhân:** Thành viên
- **Tiền điều kiện:** Đã đăng nhập

**Luồng chính**

1. Nhập thông tin nhóm
2. Gửi `POST /api/groups`
3. Người tạo thành `LEADER`

**Luồng ngoại lệ**

- E1: Thiếu dữ liệu → 400

## UC-07 – Tham gia nhóm

- **Tác nhân:** Thành viên
- **Tiền điều kiện:** Nhóm `VISIBLE`

**Luồng chính**

1. Bấm tham gia
2. Nhóm mở: vào ngay; cần duyệt: chờ
3. Nhóm trưởng nhận thông báo

**Luồng ngoại lệ**

- E1: Tạm dừng nhận / đủ người / đã có yêu cầu → 409

## UC-08 – Quản lý nhóm

- **Tác nhân:** Nhóm trưởng
- **Tiền điều kiện:** Là trưởng nhóm

**Luồng chính**

1. Mở không gian nhóm
2. Duyệt, phân vai, loại thành viên, đăng thông báo, thêm hoạt động, sửa hoặc giải tán

**Luồng ngoại lệ**

- E1: Không phải trưởng nhóm → 403
- E2: Nhóm phó thứ 4 → 409
- E3: Sức chứa nhỏ hơn số hiện có → 400

## UC-09 – Gửi liên hệ

- **Tác nhân:** Khách
- **Tiền điều kiện:** —

**Luồng chính**

1. Điền form ở trang chủ
2. Gửi `POST /api/contact`
3. Nhận lời cảm ơn

**Luồng ngoại lệ**

- E1: Dữ liệu sai → 400
- E2: Gửi quá nhiều → 429

## UC-10 – Quản trị nội dung

- **Tác nhân:** Quản trị viên
- **Tiền điều kiện:** Vai trò `ADMIN`

**Luồng chính**

1. Mở trang quản trị
2. Thêm, sửa, ẩn hoặc hiện mục

**Luồng ngoại lệ**

- E1: Không phải admin → 403
- E2: Dữ liệu sai → 400
- E3: Hoạt động đã hủy không hiện lại được (bị bỏ qua)

## UC-11 – Quản lý người dùng

- **Tác nhân:** Quản trị viên
- **Tiền điều kiện:** Vai trò `ADMIN`

**Luồng chính**

1. Mở trang Người dùng
2. Tạo, sửa, đặt lại mật khẩu, khóa/mở khóa

**Luồng ngoại lệ**

- E1: Email trùng → 409
- E2: Tự khóa / tự hạ quyền → 409
- E3: Mật khẩu ngắn → 400

---

[⬅️ Sơ đồ trang web](sitemap.md) · [User Stories ➡️](user-stories.md)

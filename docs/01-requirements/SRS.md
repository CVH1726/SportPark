<p align="center"><img src="../assets/banners/SRS.svg" alt="Đặc tả yêu cầu phần mềm" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Đặc tả yêu cầu phần mềm (SRS) – SportPark

> Tài liệu này được dựng ngược (reverse-engineering) từ mã nguồn. Chỗ nào mã nguồn không trả lời được được đánh dấu `[CẦN XÁC NHẬN]`.

## Tổng quan bằng số

![Chỉ số dự án](../assets/charts/kpi.svg)

<p align="center"><img src="../assets/charts/code-loc.svg" alt="Quy mô mã nguồn" width="80%"></p>

## 1. Bài toán

SportPark là ứng dụng web giúp người dân tìm công viên có chỗ chơi thể thao, tìm và tổ chức hoạt động thể thao, lập nhóm/CLB, đọc tin tức và gửi liên hệ. Quản trị viên quản lý nội dung và tài khoản. Dữ liệu mẫu tập trung vào khu vực Hà Nội; giờ tính theo `Asia/Ho_Chi_Minh`.

## 2. Đối tượng người dùng

| Vai trò | Xác định trong code | Mô tả |
|---|---|---|
| Khách (Guest) | Request không có token hợp lệ | Xem công viên, hoạt động, bản đồ, nhóm, tin tức; gửi liên hệ; đăng ký tài khoản |
| Thành viên | `users.role = USER` | Mọi quyền của khách, thêm: hồ sơ, tạo/đăng ký hoạt động, tạo/tham gia nhóm, thông báo, thống kê |
| Quản trị viên | `users.role = ADMIN` | Mọi quyền của thành viên, thêm khu vực `/api/admin/**` |

Vai trò **theo ngữ cảnh** (không phải quyền hệ thống):

- **Người tổ chức** (`activities.organizer_id`): quản lý hoạt động của mình.
- **Nhóm trưởng** (`sport_groups.leader_id`): quản lý nhóm và hoạt động của nhóm.
- **Nhóm phó** (`group_members.role = DEPUTY`): hiện chỉ là chức danh, **không có quyền quản lý** nào.

## 3. Yêu cầu chức năng

| Mã | Nhóm | Yêu cầu |
|---|---|---|
| FR-01 | Tài khoản | Đăng ký, đăng nhập, làm mới phiên, đăng xuất |
| FR-02 | Tài khoản | Xem/sửa hồ sơ, đổi mật khẩu |
| FR-03 | Công viên | Danh sách (lọc theo từ khóa, môn, quận, phường; sắp xếp theo tên, đánh giá, khoảng cách) và chi tiết |
| FR-04 | Hoạt động | Danh sách có lọc, sắp xếp, phân trang; chi tiết |
| FR-05 | Bản đồ | Đánh dấu hoạt động theo tọa độ công viên (tối đa 500 điểm) |
| FR-06 | Hoạt động | Tạo, sửa, đóng/mở đăng ký, hủy |
| FR-07 | Đăng ký | Đăng ký, hủy đăng ký, duyệt/từ chối, loại người tham gia |
| FR-08 | Nhóm | Danh sách, chi tiết, tạo, sửa, giải tán, xin tham gia, rời nhóm |
| FR-09 | Nhóm | Duyệt thành viên, bổ nhiệm nhóm phó (tối đa 3), loại thành viên, thông báo nhóm, hoạt động nhóm |
| FR-10 | Thông báo | Xem (30 mục mới nhất), đánh dấu đã đọc |
| FR-11 | Thống kê | Hoạt động đã tham gia / đã tạo trong 365 ngày |
| FR-12 | Tin tức | Danh sách phân trang, chi tiết |
| FR-13 | Liên hệ | Gửi tin nhắn không cần đăng nhập |
| FR-14 | Quản trị | Thêm, sửa, ẩn/hiện hoạt động, công viên, nhóm, tin tức |
| FR-15 | Quản trị | Thêm, sửa người dùng; khóa/mở khóa; đặt lại mật khẩu |
| FR-16 | Quản trị | Trang tổng quan, lọc, sắp xếp, phân trang, xuất CSV (xử lý ở trình duyệt) |

## 4. Yêu cầu phi chức năng (theo hiện trạng code)

| Mã | Loại | Nội dung |
|---|---|---|
| NFR-01 | Bảo mật | Mật khẩu băm BCrypt; access token JWT HS256 sống 15 phút; refresh token sống 7 ngày, chỉ lưu SHA-256 |
| NFR-02 | Bảo mật | Chống dò mật khẩu: 5 lần sai/15 phút/email, 20 lần sai/15 phút/IP. Liên hệ: 5 lần/10 phút/IP |
| NFR-03 | Toàn vẹn | Khóa bi quan (`PESSIMISTIC_WRITE`) khi đăng ký/duyệt hoạt động và khi thao tác trên nhóm để không vượt sức chứa |
| NFR-04 | Dữ liệu | Không xóa cứng nội dung qua API: dùng `HIDDEN`, `CANCELLED`, `LOCKED` (riêng thông báo nhóm bị xóa thật) |
| NFR-05 | Lỗi | Trả `ProblemDetail` (RFC 7807), thông báo tiếng Việt |
| NFR-06 | Hiệu năng | Phân trang mặc định 12, tối đa 100; `default_batch_fetch_size = 50` |
| NFR-07 | Triển khai | Docker; schema do Flyway quản lý, Hibernate `ddl-auto: validate` |
| NFR-08 | Khả chuyển | Java 21, Spring Boot 3.5.0, PostgreSQL 16 (image dùng trong compose) |

`[CẦN XÁC NHẬN]` Mã nguồn không quy định chỉ tiêu thời gian phản hồi, số người dùng đồng thời, độ sẵn sàng, chính sách sao lưu hay trình duyệt được hỗ trợ.

## 5. Giới hạn đã biết

- Chưa có "Quên mật khẩu" (liên kết trên `login.html` chỉ là chỗ giữ chỗ), chưa xác thực email, chưa gửi email.
- Cài đặt ở trang Tài khoản lưu trong `localStorage`; các mục quyền riêng tư (`profileVisibility`, `showContact`, `showStats`) **không được backend thực thi**.
- Tin nhắn liên hệ chỉ lưu vào `contact_messages`; không có API/trang để admin đọc.
- Bộ đếm giới hạn tần suất nằm trong bộ nhớ, mất khi khởi động lại và không chia sẻ giữa nhiều instance.
- Công viên bị ẩn không làm ẩn các hoạt động tại công viên đó.
- `GET /api/activities/{id}` vẫn trả hoạt động đã `CANCELLED` (chỉ chặn `HIDDEN`).
- `/api/site-info` được mở công khai trong `SecurityConfig` nhưng không có controller. `[CẦN XÁC NHẬN]` có dự định làm hay bỏ.
- Mã nguồn backend mới nhất `[CẦN XÁC NHẬN]` đã biên dịch và chạy test thành công hay chưa (xem [test-plan](../05-testing/test-plan.md)).

---

[Sơ đồ trang web ➡️](sitemap.md)

<p align="center"><img src="../assets/banners/user-guide.svg" alt="Hướng dẫn sử dụng" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Hướng dẫn sử dụng

<p align="center"><img src="../assets/screenshots/login.png" alt="Màn hình đăng nhập" width="80%"><br><em>Màn hình đăng nhập (dữ liệu mẫu, chụp khi không chạy backend)</em></p>

<p align="center"><img src="../assets/screenshots/news.png" alt="Trang Tin tức" width="80%"><br><em>Trang Tin tức (dữ liệu mẫu, chụp khi không chạy backend)</em></p>

## Người dùng

### Tài khoản
- Vào **Đăng nhập**, chọn đăng ký, nhập họ tên, email, mật khẩu (từ 8 ký tự).
- Chọn **Ghi nhớ đăng nhập** để giữ phiên sau khi đóng trình duyệt.
- Chưa có chức năng quên mật khẩu; hãy nhờ quản trị viên đặt lại.

### Khám phá
- **Công Viên**: xem thông tin, tiện ích, môn chơi.
- **Hoạt Động**: tìm và lọc, bấm vào thẻ để xem chi tiết.
- **Bản Đồ**: xem hoạt động theo vị trí.
- **Tin Tức**: đọc bài viết. Form **Liên hệ** ở cuối trang chủ.

### Hoạt động
- **Tạo:** ở trang Hoạt Động, nhập thông tin, chọn ngày giờ trong tương lai.
- **Tham gia:** bấm tham gia rồi chờ người tổ chức duyệt. Hoạt động của nhóm bạn là thành viên thì được duyệt ngay.
- **Quản lý:** mở tab quản lý → **Quản lý** để duyệt yêu cầu, loại người tham gia, đóng/mở đăng ký, sửa thông tin. Xóa hoạt động sẽ hủy và báo cho người đã đăng ký.

### Nhóm
- **Tạo nhóm**, chọn công khai (vào ngay) hoặc cần phê duyệt.
- **Trưởng nhóm:** duyệt thành viên, đặt tối đa 3 nhóm phó (chỉ là chức danh), đăng và ghim thông báo, thêm hoạt động (giờ dạng `06:00 - 07:30`), tạm dừng nhận thành viên, giải tán.
- **Thành viên:** xem tổng quan, danh sách, thông báo, hoạt động; rời nhóm.

### Trang Tài Khoản
Thông tin cá nhân; thống kê hoạt động; hoạt động đã tham gia; nhóm đã tham gia; cài đặt tài khoản; đổi mật khẩu. Các cài đặt thông báo, riêng tư, mặc định **chỉ lưu trên trình duyệt đang dùng**; phần riêng tư hiện chưa có tác dụng phía máy chủ.

Chuông thông báo ở đầu trang hiển thị tối đa 30 thông báo mới nhất.

## Quản trị viên

Đăng nhập bằng tài khoản admin, chọn **Quản Trị**.

| Trang | Việc làm được |
|---|---|
| Tổng quan | Số liệu và biểu đồ |
| Hoạt động | Thêm, sửa, ẩn/hiện. Ngày `dd/mm/yyyy`, giờ `HH:MM`. Hoạt động đã hủy không hiện lại được |
| Công viên | Thêm, sửa, ẩn/hiện; nhập vĩ độ, kinh độ để lên bản đồ |
| Nhóm | Thêm, sửa (chọn trưởng nhóm bằng email), ẩn/hiện |
| Tin tức | Thêm, sửa, ẩn/hiện |
| Người dùng | Thêm (cần mật khẩu), sửa, đặt lại mật khẩu, khóa/mở khóa |

Lưu ý:
- Không có xóa vĩnh viễn.
- Không thể tự khóa hoặc tự bỏ quyền admin.
- Khóa tài khoản có hiệu lực ngay.
- Lọc, sắp xếp và xuất CSV thực hiện trên dữ liệu đã tải về trình duyệt.
- Tin nhắn liên hệ chưa có trang xem; đọc trực tiếp bảng `contact_messages`.

---

[⬅️ Cài đặt và chạy local](setup-local.md)

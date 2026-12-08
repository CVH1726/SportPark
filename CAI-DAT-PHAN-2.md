# Phần 2 (đăng nhập, phân quyền): đã hoàn chỉnh cả backend và frontend

Bản zip này đã gộp sẵn mọi thay đổi, không cần giải nén đè thêm gì.

## Chạy thử

    cd backend
    docker compose down -v          # bắt buộc vì có migration V2 và seed mới
    docker compose up -d db
    # chạy ứng dụng bằng IntelliJ với profile dev (SPRING_PROFILES_ACTIVE=dev), hoặc:
    mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
    # hoặc chạy toàn bộ bằng Docker: docker compose --profile full up --build

Mở thư mục `src/` bằng Live Server (cổng 5500), vào `login.html`:

    haochuvan@example.com / 123456      (thành viên)
    admin@sportpark.vn / admin123       (quản trị)

Frontend chạy cổng khác 5500: thêm origin đó vào `CORS_ALLOWED_ORIGINS` (xem `backend/.env.example`).
Backend không ở `http://localhost:8080`: đặt `window.SPORTPARK_API_BASE` trước khi nạp `js/api.js`.

## Phần frontend đã làm

- `js/api.js`: gọi API, gắn token, tự làm mới token khi gặp 401, chuẩn hóa lỗi. Đã nạp vào cả 14 trang.
- `js/auth.js`: viết lại, đăng nhập/đăng ký/đăng xuất qua backend (không còn tài khoản demo trong trình duyệt).
- `login.html`: đăng nhập thật, có form đăng ký, hiện lỗi từ backend (sai thông tin, bị khóa, sai quá nhiều lần, mất kết nối).
  "Ghi nhớ đăng nhập" bật: phiên giữ sau khi đóng trình duyệt; tắt: chỉ trong tab hiện tại.
- `account.html`: bắt buộc đăng nhập, hồ sơ lấy từ `GET /api/me`, lưu bằng `PATCH /api/me`, thêm thẻ "Đổi mật khẩu".
  Email chỉ đọc (là tên đăng nhập). Biểu đồ thống kê hoạt động vẫn dùng dữ liệu mẫu (thuộc Phần 4).
- `js/common.js`: header hiện tên và ảnh của người đăng nhập (đã escape), chưa đăng nhập thì hiện "Đăng nhập".
- Trang admin: `Auth.requireAdmin()` vẫn ẩn/hiện giao diện; quyền thật do backend (`/api/admin/**` chỉ ADMIN).

## Còn lại cho các phần sau

- Dữ liệu công viên, hoạt động, nhóm, tin tức vẫn đọc từ `data.js` (Phần 3).
- Trang admin vẫn lưu dữ liệu ở localStorage (Phần 5).
- Chưa có "Quên mật khẩu" qua email.
- Ngày sinh đã nhập chưa xóa được (API hiện coi giá trị trống là giữ nguyên).

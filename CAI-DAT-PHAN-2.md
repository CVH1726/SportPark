# Phần 2 (đăng nhập, phân quyền): đã hoàn chỉnh cả backend và frontend

Bản zip này đã gộp sẵn mọi thay đổi, không cần giải nén đè thêm gì.

## Chạy thử

    cd backend
    docker compose down -v          # bắt buộc vì có migration V2 và seed mới
    docker compose up -d db
    # chạy ứng dụng bằng IntelliJ với profile dev (SPRING_PROFILES_ACTIVE=dev), hoặc:
    mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
    # hoặc chạy toàn bộ bằng Docker: docker compose --profile full up --build

Mở thư mục `src/` bằng Live Server (cổng 5500 hoặc 5501 đều được; dự án này đang đặt 5501 trong `.vscode/settings.json`), vào `login.html`:

    haochuvan@example.com / 123456      (thành viên)
    admin@sportpark.vn / admin123       (quản trị)

Backend mặc định cho phép mọi cổng của `localhost` và `127.0.0.1` (CORS), nên đổi cổng Live Server không cần cấu hình lại.
Chạy frontend ở tên miền/IP khác: thêm origin đó vào `CORS_ALLOWED_ORIGINS` (xem `backend/.env.example`).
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


## Xử lý sự cố đăng nhập / không kết nối backend

Thông báo "Không kết nối được máy chủ" nghĩa là trình duyệt không gọi được API. Kiểm tra theo thứ tự:

1. Mở <http://localhost:8080/actuator/health>. Phải thấy `{"status":"UP"}`. Không mở được: backend chưa chạy hoặc bị lỗi khi khởi động (đọc log ở IntelliJ/terminal).
2. Backend báo lỗi kết nối CSDL (`Connection refused`, `password authentication failed`): chạy `docker compose up -d db` trong `backend/`.
   Máy đã có PostgreSQL khác chiếm cổng 5432: đặt `DB_PORT=5433` trong `backend/.env` và thêm biến môi trường `DB_URL=jdbc:postgresql://localhost:5433/sportpark` khi chạy backend.
3. Backend chạy được mà vẫn lỗi: bấm F12, tab Console. Dòng `[SportPark] Không gọi được ...` cho biết địa chỉ trang đang dùng. Nếu tab Network báo lỗi CORS, thêm origin đó vào `CORS_ALLOWED_ORIGINS`.
4. Báo "Email hoặc mật khẩu không đúng" với tài khoản mẫu: backend chưa chạy bằng profile `dev` nên CSDL trống. Chạy lại với `SPRING_PROFILES_ACTIVE=dev`, và `docker compose down -v` trước để tạo CSDL mới.
5. Báo "đăng nhập sai quá nhiều lần" (429): chờ 15 phút hoặc khởi động lại backend (bộ đếm nằm trong bộ nhớ).
6. Không mở trang bằng cách bấm đúp file `.html` (địa chỉ `file://`); hãy dùng Live Server.

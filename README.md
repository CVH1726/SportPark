# SportPark — Nền tảng Khám phá Công viên & Hoạt động Thể thao Hà Nội

Chào mừng bạn đến với **SportPark**! Đây là ứng dụng web giúp người dân tìm kiếm công viên, xem bản đồ tương tác, tham gia các nhóm thể thao và đăng ký hoạt động ngoài trời tại Hà Nội. Dự án cũng bao gồm trang Quản trị viên (Admin) để quản lý toàn bộ dữ liệu.

Tài liệu này được viết dành cho **người mới bắt đầu hoàn toàn** (chưa từng biết về lập trình hay cách cài đặt phần mềm). Bạn chỉ cần làm theo đúng từng bước dưới đây là có thể mở và sử dụng trang web ngay trên máy tính của mình.

---

## 1. Dự án này gồm những gì? (Hiểu đơn giản)

Hãy tưởng tượng SportPark giống như một nhà hàng:
* **Giao diện (`frontend/`) — Phòng ăn:** Là những trang web đẹp mắt, nút bấm, bản đồ mà bạn nhìn thấy trên trình duyệt (Chrome, Edge...).
* **Hệ thống xử lý (`backend/`) — Nhà bếp:** Chạy ngầm ở phía sau bằng công nghệ Java (Spring Boot) để xử lý đăng nhập, đăng ký, tìm kiếm và tính toán.
* **Cơ sở dữ liệu (`PostgreSQL`) — Kho nguyên liệu:** Nơi lưu trữ toàn bộ thông tin về công viên, tài khoản người dùng, nhóm thể thao và lịch hoạt động.
* **Docker — Hộp đóng gói thông minh:** Thay vì bạn phải tự cài đặt thủ công hàng loạt phần mềm phức tạp, Docker sẽ tự động gom "Nhà bếp" và "Kho nguyên liệu" vào các hộp chứa gọn gàng và chạy chúng chỉ với **1 câu lệnh**.

---

## 2. Những phần mềm bạn cần cài đặt trước (Chỉ làm 1 lần duy nhất)

Để chạy được SportPark trên máy tính Windows/Mac, bạn chỉ cần cài **2 phần mềm miễn phí** sau:

### Bước 2.1: Cài đặt Docker Desktop (Quan trọng nhất)
1. Truy cập trang chủ: https://www.docker.com/products/docker-desktop/
2. Nhấn nút **Download** tương ứng với máy của bạn (Windows hoặc Mac).
3. Mở file vừa tải về để cài đặt (cứ nhấn *Next* / *OK* liên tục là được).
4. **Khởi động lại máy tính** nếu phần mềm yêu cầu.
5. Mở ứng dụng **Docker Desktop** lên và chờ đến khi góc dưới bên trái hiện biểu tượng **màu xanh lá cây (Engine running)** là thành công.
> *Lưu ý: Luôn để Docker Desktop chạy ngầm trong suốt quá trình bạn sử dụng SportPark.*

### Bước 2.2: Cài đặt công cụ mở mã nguồn (Khuyên dùng)
* Tải **Visual Studio Code** tại: https://code.visualstudio.com/ (Giúp bạn xem và chỉnh sửa file dễ dàng, đồng thời có sẵn cửa sổ gõ lệnh Terminal).

---

## 3. Hướng dẫn chạy SportPark trên máy tính cá nhân (Từng bước)

### Bước 1: Giải nén dự án
Nếu bạn đang có file `SportPark-with-docs.zip`, hãy nhấn chuột phải vào file đó -> chọn **Extract All...** (Giải nén tất cả) ra một nơi dễ tìm (ví dụ: ổ `D:\SportPark` hoặc màn hình Desktop).

### Bước 2: Mở cửa sổ gõ lệnh (Terminal) tại thư mục dự án
1. Mở ứng dụng **Visual Studio Code**.
2. Trên thanh menu trên cùng, chọn **File** -> **Open Folder...** -> chọn đúng thư mục `SportPark` vừa giải nén.
3. Trên thanh menu, chọn **Terminal** -> **New Terminal**. Một khung màu đen để gõ lệnh sẽ hiện ra ở phía dưới màn hình.

### Bước 3: Bật Cơ sở dữ liệu (PostgreSQL) và Backend (API) bằng Docker
Trong khung Terminal màu đen, bạn copy và dán từng dòng lệnh sau (nhấn **Enter** sau mỗi dòng):

```bash
cd backend
docker compose up -d
```
*Giải thích:*
* `cd backend`: Đi vào thư mục "nhà bếp".
* `docker compose up -d`: Ra lệnh cho Docker tự động tải và bật Cơ sở dữ liệu cùng hệ thống xử lý chạy ngầm.
* *Lần đầu tiên chạy sẽ mất khoảng 2–5 phút để Docker tải dữ liệu từ mạng về. Những lần sau chỉ mất vài giây.*

### Bước 4: Kiểm tra xem hệ thống đã chạy chưa
Đợi khoảng 30 giây sau khi lệnh trên chạy xong, bạn mở trình duyệt web (Chrome, Edge...) và truy cập thử đường link:
* **Trang tài liệu API (Swagger):** http://localhost:8080/swagger-ui.html
Nếu trang web hiện ra giao diện màu xanh lá với danh sách các mục như `auth`, `parks`, `activities`... nghĩa là **Backend đã chạy thành công!**

### Bước 5: Mở giao diện web (Frontend)
Bạn có 2 cách rất dễ để mở trang web:
* **Cách 1 (Đơn giản nhất):** Vào thư mục `SportPark/frontend/`, nhấn đúp chuột vào file **`index.html`** để mở bằng trình duyệt.
* **Cách 2 (Khuyên dùng để mọi tính năng bản đồ & đăng nhập mượt mà nhất):**
  1. Trong Visual Studio Code, nhấn vào biểu tượng **Extensions** (4 ô vuông ở thanh dọc bên trái).
  2. Gõ tìm **`Live Server`** (của tác giả Ritwick Dey) và nhấn **Install**.
  3. Mở file `frontend/index.html`, nhấn chuột phải vào khoảng trống -> chọn **Open with Live Server**.

---

## 4. Danh sách các trang web & Tài khoản dùng thử

Khi hệ thống đã chạy, bạn có thể khám phá các trang sau:
* **Trang chủ:** `index.html`
* **Bản đồ công viên tương tác:** `map.html`
* **Chi tiết công viên / Hoạt động / Nhóm:** `park.html`, `activity.html`, `group.html`
* **Tin tức & Đăng nhập:** `news.html`, `login.html`
* **Trang cá nhân:** `account.html`
* **Trang Quản trị (Admin):** `admin/dashboard.html`

> *Mẹo: Trong chế độ chạy thử trên máy (dev), hệ thống đã tự động nạp sẵn dữ liệu mẫu (công viên, hoạt động, tin tức) từ file `backend/src/main/resources/db/seed/dev-seed.sql`. Bạn cũng có thể tự bấm **Đăng ký** một tài khoản mới ngay trên trang `login.html` để trải nghiệm.*

---

## 5. Cách tắt dự án khi không dùng nữa

Để máy tính nhẹ nhàng và tiết kiệm pin/RAM khi nghỉ:
1. Mở lại khung Terminal trong Visual Studio Code (đang ở thư mục `backend`).
2. Gõ lệnh sau rồi nhấn **Enter**:
   ```bash
   docker compose down
   ```
*(Dữ liệu của bạn vẫn được lưu lại an toàn, không bị mất. Lần sau muốn dùng lại chỉ cần mở Docker Desktop và gõ `docker compose up -d`).*

---

## 6. Xử lý các lỗi thường gặp cho người mới

* **Lỗi `docker is not recognized` hoặc không kết nối được Docker:**
  * *Nguyên nhân:* Bạn chưa mở ứng dụng **Docker Desktop** hoặc chưa chờ nó chuyển sang màu xanh lá.
  * *Cách sửa:* Mở Docker Desktop lên, đợi 1 phút rồi gõ lại lệnh.
* **Lỗi `port is already allocated` (Trùng cổng 8080 hoặc 5432/5433):**
  * *Nguyên nhân:* Máy tính của bạn đang có một phần mềm khác dùng chung "cửa" (port) đó.
  * *Cách sửa:* Đóng các ứng dụng lập trình/database khác đang chạy (như PostgreSQL cài trực tiếp trên Windows hoặc các project khác), sau đó chạy lại `docker compose up -d`.
* **Trang web mở lên nhưng không thấy danh sách công viên / không đăng nhập được:**
  * *Cách sửa:* Kiểm tra lại xem đường link http://localhost:8080/swagger-ui.html có mở được không. Nếu không mở được, nghĩa là Backend chưa chạy xong (đợi thêm 30 giây hoặc chạy lại Bước 3).

---

## 7. Cấu trúc thư mục dành cho người muốn tìm hiểu thêm

* `frontend/`: Toàn bộ giao diện HTML, CSS, JavaScript và thư viện bản đồ Leaflet.
* `backend/`: Mã nguồn Java Spring Boot, cấu hình Docker và các script tạo dữ liệu mẫu.
* `deploy/`: Cấu hình đóng gói chuyên nghiệp bằng Nginx và Docker Compose để đưa web lên mạng Internet (xem file **`DEPLOY.md`**).
* `docs/`: Bộ tài liệu đầy đủ gồm phân tích yêu cầu (SRS, Use Case), kiến trúc hệ thống, thiết kế cơ sở dữ liệu (ERD), tài liệu API và kịch bản kiểm thử.

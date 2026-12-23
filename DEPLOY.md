# Hướng dẫn Triển khai SportPark (Deploy) từ A đến Z

Tài liệu này hướng dẫn bạn cách đưa **SportPark** từ máy tính cá nhân lên **máy chủ trên mạng Internet (VPS/Cloud)** để mọi người ở bất cứ đâu đều có thể truy cập được thông qua tên miền hoặc địa chỉ IP.

Mọi thứ đã được cấu hình sẵn trong thư mục `deploy/` (`docker-compose.prod.yml`, `nginx.conf`, `web.Dockerfile`, `.env.example`) nên bạn không cần phải cài đặt Java, PostgreSQL hay Nginx thủ công.

---

## 1. Hiểu đơn giản về quy trình Deploy

Khi đưa web lên mạng Internet (môi trường Production), hệ thống sẽ chạy đồng thời **3 thành phần** thông qua Docker:
1. **`db` (PostgreSQL):** Lưu trữ dữ liệu thật.
2. **`api` (Spring Boot Backend):** Xử lý logic, bảo mật, JWT.
3. **`web` (Nginx + Frontend):** Đóng vai trò "lễ tân" — hiển thị giao diện HTML/CSS/JS cho khách và tự động chuyển tiếp các yêu cầu dữ liệu (API) vào trong `api`.

---

## 2. Chuẩn bị trước khi triển khai

Bạn cần có:
1. **Một máy chủ (VPS / Cloud Server):** Thuê tại DigitalOcean, AWS, Google Cloud, Vultr, hoặc nhà cung cấp tại Việt Nam (chọn hệ điều hành **Ubuntu 22.04 hoặc 24.04**, RAM tối thiểu **2GB**).
2. **Thông tin đăng nhập máy chủ:** Gồm Địa chỉ IP (ví dụ: `103.xxx.xxx.xxx`), tài khoản (`root`) và mật khẩu (hoặc SSH Key).
3. *(Tùy chọn)* **Một tên miền riêng** (ví dụ: `sportpark.vn`) đã trỏ bản ghi DNS `A` về địa chỉ IP của máy chủ.

---

## 3. Các bước triển khai chi tiết

### Bước 1: Kết nối vào máy chủ từ máy tính của bạn
Mở ứng dụng **Terminal** (trên Mac) hoặc **PowerShell / Windows Terminal** (trên Windows), gõ lệnh sau (thay IP bằng IP thật của máy chủ):
```bash
ssh root@103.xxx.xxx.xxx
```
Nhập mật khẩu khi được hỏi (khi gõ mật khẩu trên màn hình sẽ không hiện dấu `*`, cứ gõ đúng rồi nhấn **Enter**).

### Bước 2: Cài đặt Docker trên máy chủ (Chỉ làm 1 lần)
Copy và chạy lần lượt các lệnh sau trên máy chủ để cài đặt Docker tự động:
```bash
sudo apt update && sudo apt upgrade -y
curl -fsSL https://get.docker.com | sh
sudo systemctl enable --now docker
```
Kiểm tra lại xem Docker đã cài thành công chưa:
```bash
docker --version
docker compose version
```

### Bước 3: Tải mã nguồn dự án lên máy chủ
Nếu bạn đã đẩy dự án lên GitHub:
```bash
git clone <DUONG-DAN-GITHUB-CUA-BAN> SportPark
cd SportPark
```
*(Nếu bạn chỉ có file `.zip`, hãy dùng phần mềm miễn phí như **WinSCP** hoặc **FileZilla** để kéo thả thư mục `SportPark` từ máy tính lên máy chủ, sau đó dùng lệnh `cd SportPark` để đi vào trong).*

### Bước 4: Thiết lập mật khẩu và biến môi trường bảo mật
Đây là bước quan trọng nhất để bảo vệ trang web của bạn.
1. Tạo file cấu hình `.env` từ file mẫu có sẵn:
   ```bash
   cp deploy/.env.example deploy/.env
   ```
2. Mở file `deploy/.env` để chỉnh sửa:
   ```bash
   nano deploy/.env
   ```
3. Thay đổi toàn bộ các giá trị mẫu thành mật khẩu mạnh của riêng bạn:
   * `POSTGRES_DB`: Tên cơ sở dữ liệu (giữ nguyên `sportpark` hoặc đổi tùy ý).
   * `POSTGRES_USER`: Tài khoản quản trị cơ sở dữ liệu.
   * `POSTGRES_PASSWORD`: **Bắt buộc đổi** sang mật khẩu khó đoán.
   * `JWT_SECRET`: **Bắt buộc đổi** sang một chuỗi ký tự ngẫu nhiên dài (ít nhất 32 ký tự).
   * `CORS_ALLOWED_ORIGINS`: Điền địa chỉ web của bạn (ví dụ: `http://103.xxx.xxx.xxx` hoặc `https://sportpark.vn`).
4. Để lưu lại trong trình soạn thảo `nano`: Nhấn tổ hợp phím **`Ctrl + O`** -> nhấn **`Enter`** -> nhấn **`Ctrl + X`** để thoát.

### Bước 5: Khởi động toàn bộ hệ thống SportPark
Vẫn tại thư mục gốc `SportPark/`, chạy duy nhất 1 lệnh sau:
```bash
docker compose -f deploy/docker-compose.prod.yml --env-file deploy/.env up -d --build
```
*Giải thích:*
* Docker sẽ tự động đọc cấu hình từ `deploy/docker-compose.prod.yml`, sử dụng mật khẩu từ `deploy/.env`, đóng gói Frontend vào Nginx, đóng gói Backend Java và bật Cơ sở dữ liệu.
* Lần đầu chạy sẽ mất khoảng 3–7 phút để biên dịch mã nguồn và tải các gói cần thiết.

### Bước 6: Kiểm tra trạng thái hoạt động
Chạy lệnh sau để xem cả 3 thành phần (`db`, `api`, `web`) đã lên xanh/hoạt động hết chưa:
```bash
docker compose -f deploy/docker-compose.prod.yml ps
```
Nếu cột `STATE` đều hiển thị **`Up`** hoặc **`running`** là thành công! Bây giờ bạn chỉ cần mở trình duyệt trên điện thoại hoặc máy tính và truy cập vào địa chỉ IP máy chủ (`http://103.xxx.xxx.xxx`) là có thể sử dụng SportPark ngay lập tức.

---

## 4. Các thao tác bảo trì thường dùng (Bỏ túi)

Khi cần quản lý trang web sau này, bạn chỉ cần vào lại thư mục `SportPark/` trên máy chủ và dùng các lệnh sau:

* **Xem nhật ký hoạt động (Logs) để kiểm tra lỗi:**
  ```bash
  docker compose -f deploy/docker-compose.prod.yml logs -f api
  ```
  *(Nhấn `Ctrl + C` để thoát chế độ xem log).*

* **Cập nhật phiên bản mới (khi bạn sửa code trên GitHub):**
  ```bash
  git pull
  docker compose -f deploy/docker-compose.prod.yml --env-file deploy/.env up -d --build
  ```

* **Tạm dừng toàn bộ hệ thống:**
  ```bash
  docker compose -f deploy/docker-compose.prod.yml down
  ```
  *(Tuyệt đối KHÔNG thêm chữ `-v` vào cuối lệnh nếu bạn không muốn xóa toàn bộ dữ liệu trong Database).*

* **Mở cổng tường lửa (Firewall) nếu không truy cập được từ ngoài:**
  ```bash
  sudo ufw allow 22/tcp
  sudo ufw allow 80/tcp
  sudo ufw allow 443/tcp
  sudo ufw enable
  ```

---

## 5. Khuyến nghị bảo mật khi chạy thực tế
* **Cài đặt HTTPS (ổ khóa xanh bảo mật):** Nếu bạn đã có tên miền riêng, hãy cài đặt chứng chỉ SSL miễn phí bằng **Certbot (Let's Encrypt)** hoặc sử dụng **Caddy / Cloudflare** đứng trước cổng 80/443.
* **Không bao giờ đưa file `deploy/.env` lên GitHub công khai**, vì nó chứa mật khẩu cơ sở dữ liệu và khóa bảo mật JWT của bạn.

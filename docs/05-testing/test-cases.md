<p align="center"><img src="../assets/banners/test-cases.svg" alt="Test Cases" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# Test Cases

Ưu tiên: C = Cao, TB = Trung bình. Cột **Kết quả** để người kiểm thử điền Đạt/Không đạt. Kết quả mong đợi suy ra từ code, chưa được chạy xác nhận.

<p align="center"><img src="../assets/charts/test-cases.svg" alt="Test case theo nhóm" width="80%"></p>

## Xác thực

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-AUTH-01 | Đăng ký hợp lệ | POST /api/auth/register | 201, có token | 🔴 Cao | |
| TC-AUTH-02 | Đăng ký email trùng | register với haochuvan@example.com | 409 | 🔴 Cao | |
| TC-AUTH-03 | Đăng ký mật khẩu 5 ký tự | register | 400, `errors.password` | 🟠 TB | |
| TC-AUTH-04 | Đăng nhập đúng | login tài khoản mẫu | 200 | 🟠 TB | |
| TC-AUTH-05 | Đăng nhập thiếu mật khẩu | login | 400 | 🟠 TB | |
| TC-AUTH-06 | Đăng nhập sai mật khẩu | login | 401 | 🔴 Cao | |
| TC-AUTH-07 | Đăng nhập tài khoản khóa | login baongoc@example.com / 123456 | 403 | 🔴 Cao | |
| TC-AUTH-08 | Sai 5 lần rồi thử tiếp | login ×6 cùng email | 429 | 🟠 TB | |
| TC-AUTH-09 | Refresh hợp lệ | refresh | 200, token mới | 🟠 TB | |
| TC-AUTH-10 | Refresh chuỗi rác | refresh | 401 | 🔴 Cao | |
| TC-AUTH-11 | Đăng xuất rồi refresh | logout, refresh | 204 rồi 401 | 🔴 Cao | |

## Hồ sơ

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-ME-01 | Xem hồ sơ | GET /api/me | 200 | 🟠 TB | |
| TC-ME-02 | Không token | GET /api/me | 401 | 🔴 Cao | |
| TC-ME-03 | Sửa SĐT sai | PATCH /api/me {phone:'abc'} | 400 | 🟠 TB | |
| TC-ME-04 | Ngày sinh tương lai | PATCH /api/me | 400 | 🟠 TB | |
| TC-ME-05 | Đổi mật khẩu sai mật khẩu cũ | change-password | 400 | 🟠 TB | |

## Công khai

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-PUB-01 | Danh sách hoạt động | GET /api/activities | 200, có `items` | 🟠 TB | |
| TC-PUB-02 | size=0 | GET /api/activities?size=0 | 400 | 🟠 TB | |
| TC-PUB-03 | sort lạ | GET /api/activities?sort=abc | 400 | 🟠 TB | |
| TC-PUB-04 | to trước from | ?from=2027-01-02&to=2027-01-01 | 400 | 🟠 TB | |
| TC-PUB-05 | Hoạt động không tồn tại | GET /api/activities/999999 | 404 | 🟠 TB | |
| TC-PUB-06 | Công viên bị ẩn | GET /api/parks/{slug ẩn} | 404 | 🟠 TB | |
| TC-PUB-07 | Tin không tồn tại | GET /api/news/999999 | 404 | 🟠 TB | |
| TC-PUB-08 | Marker có tọa độ | GET /api/map/markers | 200 | 🟠 TB | |
| TC-PUB-09 | Liên hệ hợp lệ | POST /api/contact | 201 | 🔴 Cao | |
| TC-PUB-10 | Liên hệ nội dung quá ngắn | POST /api/contact | 400 | 🟠 TB | |
| TC-PUB-11 | Liên hệ lần thứ 6 trong 10 phút | POST /api/contact | 429 | 🟠 TB | |

## Hoạt động

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-ACT-01 | Tạo hợp lệ | POST /api/activities | 201, currentParticipants = 1 | 🔴 Cao | |
| TC-ACT-02 | Tạo khi chưa đăng nhập | POST /api/activities | 401 | 🔴 Cao | |
| TC-ACT-03 | Ngày quá khứ | POST /api/activities | 400 | 🟠 TB | |
| TC-ACT-04 | Giờ kết thúc ≤ bắt đầu | POST /api/activities | 400 | 🟠 TB | |
| TC-ACT-05 | Đăng ký tham gia | user khác đăng ký | 200 PENDING | 🟠 TB | |
| TC-ACT-06 | Đăng ký hai lần | lặp lại | 409 | 🔴 Cao | |
| TC-ACT-07 | Người lạ xem danh sách đăng ký | GET .../registrations | 403 | 🔴 Cao | |
| TC-ACT-08 | Chủ duyệt | POST .../decision | 204; người được duyệt có thông báo | 🟠 TB | |
| TC-ACT-09 | Đăng ký khi đã đủ người | maxParticipants đã đạt | 409 | 🔴 Cao | |
| TC-ACT-10 | Người lạ sửa | PATCH | 403 | 🔴 Cao | |
| TC-ACT-11 | Sửa sức chứa < đã duyệt | PATCH | 400 | 🟠 TB | |
| TC-ACT-12 | Chủ hủy đăng ký của mình | DELETE .../registrations/me | 409 | 🔴 Cao | |
| TC-ACT-13 | Hủy hoạt động | DELETE | 204; không còn trong danh sách công khai | 🟠 TB | |
| TC-ACT-14 | Đăng ký id không tồn tại | POST /api/activities/999999/registrations | 404 | 🟠 TB | |

## Nhóm

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-GRP-01 | Tạo nhóm | POST /api/groups | 201 | 🔴 Cao | |
| TC-GRP-02 | Tạo thiếu mô tả | POST /api/groups | 400 | 🟠 TB | |
| TC-GRP-03 | Xin vào nhóm APPROVAL | POST .../members | 200 PENDING | 🟠 TB | |
| TC-GRP-04 | Người ngoài xem workspace | GET .../workspace | 403 | 🔴 Cao | |
| TC-GRP-05 | Người thường duyệt | POST .../requests/decision | 403 | 🔴 Cao | |
| TC-GRP-06 | Trưởng nhóm duyệt | POST .../requests/decision | 204 | 🟠 TB | |
| TC-GRP-07 | Nhóm phó thứ 4 | PUT .../role | 409 | 🔴 Cao | |
| TC-GRP-08 | Chuyển LEADER | PUT .../role {LEADER} | 400 | 🟠 TB | |
| TC-GRP-09 | Trưởng nhóm rời nhóm | DELETE .../members/me | 409 | 🔴 Cao | |
| TC-GRP-10 | Nhóm không tồn tại | GET /api/groups/999999 | 404 | 🟠 TB | |
| TC-GRP-11 | Giải tán | DELETE /api/groups/{id} | 204; không còn trong danh sách | 🟠 TB | |

## Thông báo

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-NOT-01 | Đọc thông báo của mình | POST .../{id}/read | 204 | 🟠 TB | |
| TC-NOT-02 | Đọc thông báo người khác | POST .../{id}/read | 404 | 🟠 TB | |

## Quản trị

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-ADM-01 | Khách gọi admin | GET /api/admin/users | 401 | 🔴 Cao | |
| TC-ADM-02 | USER gọi admin | GET /api/admin/users | 403 | 🔴 Cao | |
| TC-ADM-03 | Admin xem danh sách | GET /api/admin/{entity} | 200 | 🟠 TB | |
| TC-ADM-04 | Tạo tin | POST /api/admin/news | 201 | 🔴 Cao | |
| TC-ADM-05 | Ẩn tin | PATCH .../status | 204; GET /api/news/{id} → 404 | 🟠 TB | |
| TC-ADM-06 | Sửa id không tồn tại | PUT /api/admin/news/999999 | 404 | 🟠 TB | |
| TC-ADM-07 | Tạo user thiếu mật khẩu | POST /api/admin/users | 400 | 🟠 TB | |
| TC-ADM-08 | Email trùng | POST /api/admin/users | 409 | 🔴 Cao | |
| TC-ADM-09 | Tự khóa | PATCH /api/admin/users/status | 409 | 🔴 Cao | |
| TC-ADM-10 | Khóa người khác | PATCH | 204; token của họ → 401 | 🔴 Cao | |
| TC-ADM-11 | Email trưởng nhóm sai | POST /api/admin/groups | 400 | 🟠 TB | |

## Giao diện

| Mã | Tên | Bước / Request | Mong đợi | Ưu tiên | Kết quả |
|---|---|---|---|---|---|
| TC-UI-01 | Trang cần đăng nhập | Mở account.html khi là khách | Chuyển tới login.html | 🟠 TB | |
| TC-UI-02 | USER mở trang admin | admin/dashboard.html | Chuyển tới login.html | 🟠 TB | |
| TC-UI-03 | Backend tắt | Mở activity.html | Báo lỗi, không trắng trang | 🟠 TB | |
| TC-UI-04 | Chuỗi HTML trong tiêu đề | Tạo hoạt động tên `&lt;img src=x onerror=alert(1)>` | Hiện dạng chữ, không chạy script | 🟠 TB | |

---

[⬅️ Sơ đồ tuần tự](../04-api-and-flows/sequence-diagrams.md) · [Kế hoạch kiểm thử ➡️](test-plan.md)

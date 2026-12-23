<p align="center"><img src="../assets/banners/user-stories.svg" alt="User Stories" width="100%"></p>

[🏠 Mục lục tài liệu](../README.md)

# User Stories

Mỗi tiêu chí chấp nhận (AC) là một phép kiểm **Đạt/Không đạt**. Mã HTTP là hành vi của backend.

## US-01
**Là** khách, **tôi muốn** đăng ký tài khoản **để** sử dụng các chức năng thành viên.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-01.1 | Họ tên 2–120 ký tự, email hợp lệ, mật khẩu 8–72 ký tự (≤ 72 byte) → 201 kèm token, tự đăng nhập | ☐ | ☐ |
| US-01.2 | Email đã tồn tại (không phân biệt hoa thường) → 409 | ☐ | ☐ |
| US-01.3 | Dữ liệu sai định dạng → 400 kèm `errors` | ☐ | ☐ |

## US-02
**Là** người dùng, **tôi muốn** đăng nhập **để** truy cập dữ liệu của mình.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-02.1 | Đúng email/mật khẩu → 200 kèm `accessToken`, `refreshToken` | ☐ | ☐ |
| US-02.2 | Sai email hoặc mật khẩu → 401, cùng một thông báo | ☐ | ☐ |
| US-02.3 | Tài khoản `LOCKED` và mật khẩu đúng → 403 | ☐ | ☐ |
| US-02.4 | Sau 5 lần sai trong 15 phút → 429 | ☐ | ☐ |

## US-03
**Là** thành viên, **tôi muốn** cập nhật hồ sơ và đổi mật khẩu **để** giữ thông tin đúng và an toàn.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-03.1 | `PATCH /api/me` chỉ đổi các trường được gửi | ☐ | ☐ |
| US-03.2 | Ngày sinh ở tương lai hoặc SĐT sai → 400 | ☐ | ☐ |
| US-03.3 | Đổi mật khẩu đúng → nhận token mới, các phiên cũ bị thu hồi | ☐ | ☐ |
| US-03.4 | Sai mật khẩu hiện tại hoặc mật khẩu mới trùng cũ → 400 | ☐ | ☐ |

## US-04
**Là** khách, **tôi muốn** tìm công viên và hoạt động **để** chọn nơi và giờ chơi phù hợp.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-04.1 | Lọc theo môn, công viên, trình độ, chi phí, ngày, khung giờ, số người | ☐ | ☐ |
| US-04.2 | Danh sách trả `items`, `page`, `size`, `totalItems`, `totalPages` | ☐ | ☐ |
| US-04.3 | Tham số sai (ví dụ `size=0`, `sort=abc`) → 400 | ☐ | ☐ |
| US-04.4 | Hoạt động `HIDDEN`/`CANCELLED` không có trong danh sách | ☐ | ☐ |

## US-05
**Là** thành viên, **tôi muốn** tạo hoạt động **để** rủ người khác cùng chơi.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-05.1 | Thời điểm bắt đầu ở tương lai, giờ kết thúc sau giờ bắt đầu, sức chứa 2–500 → 201 | ☐ | ☐ |
| US-05.2 | Người tạo được tính là người tham gia đầu tiên | ☐ | ☐ |
| US-05.3 | Vi phạm điều kiện → 400 | ☐ | ☐ |

## US-06
**Là** thành viên, **tôi muốn** đăng ký tham gia hoạt động **để** giữ chỗ.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-06.1 | Hoạt động còn mở, chưa đủ người, chưa kết thúc → `PENDING` và người tổ chức nhận thông báo | ☐ | ☐ |
| US-06.2 | Thành viên nhóm đăng ký hoạt động của nhóm → `APPROVED` ngay | ☐ | ☐ |
| US-06.3 | Đã đăng ký, đã bị từ chối, đủ người, đóng đăng ký hoặc đã kết thúc → 409 | ☐ | ☐ |
| US-06.4 | Hủy đăng ký rồi có thể đăng ký lại | ☐ | ☐ |

## US-07
**Là** người tổ chức, **tôi muốn** duyệt yêu cầu tham gia **để** kiểm soát danh sách.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-07.1 | Chấp nhận/từ chối nhiều yêu cầu cùng lúc → 204, người được xử lý nhận thông báo | ☐ | ☐ |
| US-07.2 | Chấp nhận vượt sức chứa → 409, không thay đổi gì | ☐ | ☐ |
| US-07.3 | Người không quản lý hoạt động → 403 | ☐ | ☐ |

## US-08
**Là** người tổ chức, **tôi muốn** sửa hoặc hủy hoạt động **để** phản ánh kế hoạch thực tế.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-08.1 | Sức chứa mới không nhỏ hơn số đã duyệt, nếu không → 400 | ☐ | ☐ |
| US-08.2 | Hủy → trạng thái `CANCELLED`, người đăng ký nhận thông báo | ☐ | ☐ |

## US-09
**Là** thành viên, **tôi muốn** tạo nhóm **để** tập hợp người cùng sở thích.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-09.1 | Đủ tên, môn, công viên, chính sách, mô tả → 201, người tạo là `LEADER` | ☐ | ☐ |
| US-09.2 | Thiếu trường bắt buộc → 400 | ☐ | ☐ |

## US-10
**Là** thành viên, **tôi muốn** tham gia hoặc rời nhóm **để** sinh hoạt cùng cộng đồng.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-10.1 | Nhóm `OPEN` → `ACTIVE` ngay; `APPROVAL` → `PENDING` | ☐ | ☐ |
| US-10.2 | Nhóm tạm dừng nhận, đã đủ người hoặc đã gửi yêu cầu → 409 | ☐ | ☐ |
| US-10.3 | Nhóm trưởng rời nhóm → 409 | ☐ | ☐ |

## US-11
**Là** nhóm trưởng, **tôi muốn** quản lý thành viên và thông báo **để** vận hành nhóm.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-11.1 | Duyệt yêu cầu; bổ nhiệm tối đa 3 nhóm phó (người thứ 4 → 409) | ☐ | ☐ |
| US-11.2 | Đăng thông báo → mọi thành viên khác nhận thông báo | ☐ | ☐ |
| US-11.3 | Người không phải nhóm trưởng → 403 | ☐ | ☐ |

## US-12
**Là** nhóm trưởng, **tôi muốn** tạo hoạt động cho nhóm **để** thành viên đăng ký nhanh.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-12.1 | Gửi `groupId` → hoạt động gắn với nhóm, `organizerLabel` là tên nhóm | ☐ | ☐ |
| US-12.2 | Không phải nhóm trưởng → 403 | ☐ | ☐ |

## US-13
**Là** thành viên, **tôi muốn** xem thông báo và thống kê **để** theo dõi hoạt động của mình.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-13.1 | Chỉ thấy thông báo của chính mình; đánh dấu của người khác → 404 | ☐ | ☐ |
| US-13.2 | Thống kê gồm hoạt động đã kết thúc đã được duyệt (không tính hoạt động mình tổ chức) và hoạt động đã tạo, trong 365 ngày | ☐ | ☐ |

## US-14
**Là** khách, **tôi muốn** gửi liên hệ **để** hỏi ban quản lý.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-14.1 | Nội dung 5–2000 ký tự → 201 | ☐ | ☐ |
| US-14.2 | Quá 5 lần trong 10 phút từ một IP → 429 | ☐ | ☐ |

## US-15
**Là** quản trị viên, **tôi muốn** quản lý nội dung **để** giữ trang đúng và sạch.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-15.1 | Thêm/sửa hoạt động, công viên, nhóm, tin | ☐ | ☐ |
| US-15.2 | Ẩn mục → biến mất khỏi API công khai; hiện lại được | ☐ | ☐ |
| US-15.3 | `USER` gọi `/api/admin/**` → 403; khách → 401 | ☐ | ☐ |

## US-16
**Là** quản trị viên, **tôi muốn** quản lý người dùng **để** bảo vệ hệ thống.

| AC | Tiêu chí | Đạt | Không đạt |
|---|---|---|---|
| US-16.1 | Tạo tài khoản phải có mật khẩu | ☐ | ☐ |
| US-16.2 | Khóa tài khoản → token hiện tại hết hiệu lực ngay | ☐ | ☐ |
| US-16.3 | Tự khóa hoặc tự bỏ quyền admin → 409 | ☐ | ☐ |

---

[⬅️ Use Case](use-cases.md) · [Cấu trúc thư mục ➡️](../02-architecture/folder-structure.md)

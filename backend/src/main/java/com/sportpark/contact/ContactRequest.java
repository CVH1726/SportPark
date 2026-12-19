package com.sportpark.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Nội dung form liên hệ ở trang chủ. Giới hạn độ dài khớp cột trong bảng contact_messages. */
public record ContactRequest(
        @NotBlank(message = "Vui lòng nhập họ và tên.")
        @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
        String fullName,

        @NotBlank(message = "Vui lòng nhập email.")
        @Email(message = "Email không hợp lệ.")
        @Size(max = 255, message = "Email quá dài.")
        String email,

        @Size(max = 120, message = "Chủ đề tối đa 120 ký tự.")
        String subject,

        @NotBlank(message = "Vui lòng nhập nội dung.")
        @Size(min = 5, max = 2000, message = "Nội dung phải từ 5 đến 2000 ký tự.")
        String message) {
}

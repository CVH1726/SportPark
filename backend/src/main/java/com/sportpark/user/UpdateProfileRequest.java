package com.sportpark.user;

import com.sportpark.common.SkillLevel;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Cập nhật một phần: trường null = giữ nguyên; chuỗi rỗng "" = xóa giá trị (với phone, avatarUrl, address, bio, favoriteSport).
 * Email không đổi được qua API này vì đó là tên đăng nhập.
 */
public record UpdateProfileRequest(
        @Size(min = 2, max = 120, message = "Họ và tên phải từ 2 đến 120 ký tự.")
        String fullName,

        @Pattern(regexp = "^$|^[0-9+()\\-\\s.]{8,20}$", message = "Số điện thoại không hợp lệ.")
        String phone,

        @Size(max = 500, message = "Đường dẫn ảnh quá dài.")
        String avatarUrl,

        SkillLevel skillLevel,

        @PastOrPresent(message = "Ngày sinh không được ở tương lai.")
        LocalDate birthDate,

        @Size(max = 255, message = "Địa chỉ quá dài.")
        String address,

        @Size(max = 1000, message = "Phần giới thiệu tối đa 1000 ký tự.")
        String bio,

        @Size(max = 50, message = "Mã môn thể thao không hợp lệ.")
        String favoriteSport) {
}

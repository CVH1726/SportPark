package com.sportpark.user;

import com.sportpark.common.SkillLevel;

import java.time.Instant;
import java.time.LocalDate;

/** Thông tin người dùng trả về cho client (không bao giờ có mật khẩu). favoriteSport là mã môn, ví dụ "cầu lông". */
public record UserDto(
        Long id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        SkillLevel skillLevel,
        LocalDate birthDate,
        String address,
        String bio,
        String favoriteSport,
        Role role,
        Instant createdAt) {

    /** Gọi trong transaction vì favoriteSport là quan hệ lazy. */
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getSkillLevel(),
                user.getBirthDate(),
                user.getAddress(),
                user.getBio(),
                user.getFavoriteSport() == null ? null : user.getFavoriteSport().getCode(),
                user.getRole(),
                user.getCreatedAt());
    }
}

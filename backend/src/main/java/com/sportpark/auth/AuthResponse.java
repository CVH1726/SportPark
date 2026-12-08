package com.sportpark.auth;

import com.sportpark.user.UserDto;

/** accessToken dùng trong header Authorization; expiresIn tính bằng giây. */
public record AuthResponse(String accessToken, String refreshToken, long expiresIn, UserDto user) {
}

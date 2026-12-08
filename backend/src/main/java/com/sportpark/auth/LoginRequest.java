package com.sportpark.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Vui lòng nhập email.")
        @Size(max = 255, message = "Email quá dài.")
        String email,

        @NotBlank(message = "Vui lòng nhập mật khẩu.")
        @Size(max = 200, message = "Mật khẩu quá dài.")
        String password) {
}

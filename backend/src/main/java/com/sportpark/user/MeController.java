package com.sportpark.user;

import com.sportpark.auth.AuthResponse;
import com.sportpark.auth.AuthService;
import com.sportpark.security.AppUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Hồ sơ của người đang đăng nhập. Mọi endpoint ở đây yêu cầu access token hợp lệ. */
@RestController
@RequestMapping("/api/me")
public class MeController {

    private final UserService userService;
    private final AuthService authService;

    public MeController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    public UserDto me(@AuthenticationPrincipal AppUserPrincipal principal) {
        return userService.getProfile(principal.id());
    }

    @PatchMapping
    public UserDto update(@AuthenticationPrincipal AppUserPrincipal principal,
                          @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(principal.id(), request);
    }

    /** Trả cặp token mới vì mọi refresh token cũ (kể cả của thiết bị này) đã bị thu hồi. */
    @PostMapping("/change-password")
    public AuthResponse changePassword(@AuthenticationPrincipal AppUserPrincipal principal,
                                       @Valid @RequestBody ChangePasswordRequest request,
                                       HttpServletRequest http) {
        return authService.changePassword(principal.id(), request, http.getRemoteAddr());
    }
}

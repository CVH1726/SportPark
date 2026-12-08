package com.sportpark.auth;

import com.sportpark.common.web.ApiException;
import com.sportpark.security.JwtProperties;
import com.sportpark.security.JwtService;
import com.sportpark.user.ChangePasswordRequest;
import com.sportpark.user.User;
import com.sportpark.user.UserDto;
import com.sportpark.user.UserRepository;
import com.sportpark.user.UserStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();
    /** Hai request làm mới song song với cùng một token (ví dụ mở nhiều tab) không bị coi là tấn công. */
    private static final Duration REUSE_GRACE = Duration.ofSeconds(10);
    private static final String INVALID_SESSION = "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại.";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final LoginAttemptService loginAttempts;
    /** Băm giả để thời gian phản hồi khi email không tồn tại gần giống khi email tồn tại (chống dò email). */
    private final String dummyHash;

    public AuthService(UserRepository userRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       JwtProperties jwtProperties,
                       LoginAttemptService loginAttempts) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.loginAttempts = loginAttempts;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String fullName = request.fullName().trim();
        if (fullName.length() < 2) {
            throw ApiException.badRequest("Họ và tên phải từ 2 đến 120 ký tự.");
        }
        ensurePasswordBytes(request.password());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email này đã được sử dụng.");
        }

        User user = new User();
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("Email này đã được sử dụng.");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String clientIp) {
        String email = normalizeEmail(request.email());
        loginAttempts.checkAllowed(email, clientIp);

        Optional<User> found = userRepository.findByEmailIgnoreCase(email);
        String hash = found.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordOk = passwordEncoder.matches(request.password(), hash);
        if (found.isEmpty() || !passwordOk) {
            loginAttempts.recordFailure(email, clientIp);
            // Một thông báo chung cho cả "sai email" và "sai mật khẩu" để không lộ email nào đã đăng ký
            throw ApiException.unauthorized("Email hoặc mật khẩu không đúng.");
        }

        User user = found.get();
        if (user.getStatus() != UserStatus.ACTIVE) {
            // Chỉ báo "bị khóa" sau khi mật khẩu đúng
            throw ApiException.forbidden("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        loginAttempts.recordSuccess(email);
        return issueTokens(user);
    }

    /**
     * Đổi refresh token lấy cặp token mới (xoay vòng: token cũ bị thu hồi ngay).
     * Dùng lại token đã thu hồi (ngoài khoảng ân hạn) bị coi là token đã lộ: thu hồi mọi phiên của người dùng đó.
     * noRollbackFor để việc thu hồi vẫn được lưu dù sau đó ném lỗi 401.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse refresh(String rawToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(TokenHasher.sha256Hex(rawToken))
                .orElseThrow(() -> ApiException.unauthorized(INVALID_SESSION));
        Instant now = Instant.now();

        if (token.getRevokedAt() != null) {
            if (token.getRevokedAt().isBefore(now.minus(REUSE_GRACE))) {
                refreshTokenRepository.revokeAllForUser(token.getUser().getId(), now);
            }
            throw ApiException.unauthorized(INVALID_SESSION);
        }
        if (token.getExpiresAt().isBefore(now)) {
            throw ApiException.unauthorized("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
        }

        User user = token.getUser();
        if (user.getStatus() != UserStatus.ACTIVE) {
            refreshTokenRepository.revokeAllForUser(user.getId(), now);
            throw ApiException.forbidden("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }

        token.setRevokedAt(now);
        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256Hex(rawToken)).ifPresent(token -> {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(Instant.now());
            }
        });
    }

    /**
     * Đổi mật khẩu: thu hồi mọi phiên cũ và trả cặp token mới cho thiết bị đang dùng.
     * Sai mật khẩu hiện tại trả 400 (không phải 401) để frontend không nhầm với token hết hạn.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse changePassword(Long userId, ChangePasswordRequest request, String clientIp) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized(INVALID_SESSION));
        String attemptKey = "pwchange:" + userId;
        loginAttempts.checkAllowed(attemptKey, clientIp);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            loginAttempts.recordFailure(attemptKey, clientIp);
            throw ApiException.badRequest("Mật khẩu hiện tại không đúng.");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw ApiException.badRequest("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        ensurePasswordBytes(request.newPassword());

        loginAttempts.recordSuccess(attemptKey);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.revokeAllForUser(userId, Instant.now());
        return issueTokens(user);
    }

    private AuthResponse issueTokens(User user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawRefresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(TokenHasher.sha256Hex(rawRefresh));
        token.setExpiresAt(Instant.now().plus(Duration.ofDays(jwtProperties.refreshTokenDays())));
        refreshTokenRepository.save(token);

        return new AuthResponse(jwtService.createAccessToken(user), rawRefresh,
                jwtService.accessTokenSeconds(), UserDto.from(user));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** BCrypt chỉ dùng 72 byte đầu; mật khẩu tiếng Việt có dấu có thể vượt 72 byte dù ít hơn 72 ký tự. */
    private static void ensurePasswordBytes(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw ApiException.badRequest("Mật khẩu quá dài (tối đa 72 byte, ký tự có dấu tính nhiều hơn 1 byte).");
        }
    }
}

package com.sportpark.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpark.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử luồng xác thực/phân quyền trên PostgreSQL thật. Không kiểm tra nội dung tiếng Việt của thông báo lỗi
 * (MockMvc đọc phản hồi theo ISO-8859-1), chỉ kiểm tra mã trạng thái và cấu trúc JSON.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest extends PostgresIntegrationTest {

    private static final String PASSWORD = "matkhau-12345";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;

    // ---------- tiện ích ----------

    private ResultActions postJson(String url, Object body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private JsonNode body(ResultActions result) throws Exception {
        MvcResult mvcResult = result.andReturn();
        return json.readTree(mvcResult.getResponse().getContentAsString());
    }

    private String uniqueEmail() {
        return "t" + UUID.randomUUID().toString().substring(0, 8) + "@test.vn";
    }

    private JsonNode register(String email) throws Exception {
        return body(postJson("/api/auth/register",
                Map.of("fullName", "Người Dùng Thử", "email", email, "password", PASSWORD)).andExpect(status().isCreated()));
    }

    private JsonNode login(String email, String password) throws Exception {
        return body(postJson("/api/auth/login", Map.of("email", email, "password", password)).andExpect(status().isOk()));
    }

    // ---------- đăng nhập ----------

    @Test
    void loginSeedUser() throws Exception {
        postJson("/api/auth/login", Map.of("email", "haochuvan@example.com", "password", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("haochuvan@example.com"))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist());
    }

    @Test
    void loginIsCaseInsensitiveOnEmail() throws Exception {
        postJson("/api/auth/login", Map.of("email", "  ADMIN@SportPark.vn ", "password", "admin123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("ADMIN"));
    }

    @Test
    void wrongPasswordAndUnknownEmailLookTheSame() throws Exception {
        String wrongPassword = body(postJson("/api/auth/login",
                Map.of("email", "thuha@example.com", "password", "sai-mat-khau")).andExpect(status().isUnauthorized()))
                .get("detail").asText();
        String unknownEmail = body(postJson("/api/auth/login",
                Map.of("email", uniqueEmail(), "password", "sai-mat-khau")).andExpect(status().isUnauthorized()))
                .get("detail").asText();
        assertThat(wrongPassword).isEqualTo(unknownEmail);
    }

    @Test
    void lockedAccountIsRejected() throws Exception {
        // baongoc@example.com là tài khoản mẫu đã bị khóa
        postJson("/api/auth/login", Map.of("email", "baongoc@example.com", "password", "123456"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginValidatesInput() throws Exception {
        postJson("/api/auth/login", Map.of("email", "", "password", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void tooManyFailuresLockTheEmailTemporarily() throws Exception {
        String email = uniqueEmail();
        register(email);
        for (int i = 0; i < 5; i++) {
            postJson("/api/auth/login", Map.of("email", email, "password", "sai-mat-khau"))
                    .andExpect(status().isUnauthorized());
        }
        // Lần thứ 6 bị chặn dù mật khẩu đúng
        postJson("/api/auth/login", Map.of("email", email, "password", PASSWORD))
                .andExpect(status().isTooManyRequests());
    }

    // ---------- đăng ký ----------

    @Test
    void registerThenLogin() throws Exception {
        String email = uniqueEmail();
        JsonNode created = register(email);
        assertThat(created.get("user").get("role").asText()).isEqualTo("USER");
        assertThat(created.get("accessToken").asText()).isNotBlank();

        login(email, PASSWORD);
    }

    @Test
    void registerRejectsDuplicateEmailIgnoringCase() throws Exception {
        String email = uniqueEmail();
        register(email);
        postJson("/api/auth/register",
                Map.of("fullName", "Người Khác", "email", email.toUpperCase(), "password", PASSWORD))
                .andExpect(status().isConflict());
    }

    @Test
    void registerValidatesInput() throws Exception {
        postJson("/api/auth/register", Map.of("fullName", "A", "email", "khong-phai-email", "password", "ngan"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    // ---------- truy cập /api/me ----------

    @Test
    void meRequiresValidToken() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/me").header("Authorization", "Bearer khong.phai.token")).andExpect(status().isUnauthorized());

        String token = login("haochuvan@example.com", "123456").get("accessToken").asText();
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("haochuvan@example.com"));
    }

    @Test
    void tokenOfLockedUserStopsWorkingImmediately() throws Exception {
        String email = uniqueEmail();
        String token = register(email).get("accessToken").asText();
        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token)).andExpect(status().isOk());

        jdbc.update("update users set status = 'LOCKED' where lower(email) = ?", email);

        mvc.perform(get("/api/me").header("Authorization", "Bearer " + token)).andExpect(status().isUnauthorized());
    }

    // ---------- refresh / logout ----------

    @Test
    void refreshRotatesTokens() throws Exception {
        JsonNode first = register(uniqueEmail());
        String oldRefresh = first.get("refreshToken").asText();

        JsonNode second = body(postJson("/api/auth/refresh", Map.of("refreshToken", oldRefresh)).andExpect(status().isOk()));
        assertThat(second.get("refreshToken").asText()).isNotEqualTo(oldRefresh);

        // Token cũ đã bị thu hồi
        postJson("/api/auth/refresh", Map.of("refreshToken", oldRefresh)).andExpect(status().isUnauthorized());
        // Token mới (chưa bị coi là bị lộ trong khoảng ân hạn) vẫn dùng được
        postJson("/api/auth/refresh", Map.of("refreshToken", second.get("refreshToken").asText())).andExpect(status().isOk());
    }

    @Test
    void reusingAnOldRefreshTokenRevokesTheWholeSession() throws Exception {
        JsonNode first = register(uniqueEmail());
        String oldRefresh = first.get("refreshToken").asText();
        JsonNode second = body(postJson("/api/auth/refresh", Map.of("refreshToken", oldRefresh)).andExpect(status().isOk()));

        // Giả lập token cũ đã bị thu hồi từ lâu (ngoài khoảng ân hạn 10 giây)
        jdbc.update("update refresh_tokens set revoked_at = now() - interval '1 minute' where token_hash = ?",
                TokenHasher.sha256Hex(oldRefresh));

        postJson("/api/auth/refresh", Map.of("refreshToken", oldRefresh)).andExpect(status().isUnauthorized());
        // Dùng lại token cũ bị coi là bị lộ: token mới cũng bị thu hồi
        postJson("/api/auth/refresh", Map.of("refreshToken", second.get("refreshToken").asText()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevokesRefreshToken() throws Exception {
        String refresh = register(uniqueEmail()).get("refreshToken").asText();
        postJson("/api/auth/logout", Map.of("refreshToken", refresh)).andExpect(status().isNoContent());
        postJson("/api/auth/refresh", Map.of("refreshToken", refresh)).andExpect(status().isUnauthorized());
    }

    @Test
    void refreshRejectsGarbage() throws Exception {
        postJson("/api/auth/refresh", Map.of("refreshToken", "khong-ton-tai")).andExpect(status().isUnauthorized());
    }

    // ---------- phân quyền ----------

    @Test
    void adminAreaIsRestrictedToAdmins() throws Exception {
        mvc.perform(get("/api/admin/anything")).andExpect(status().isUnauthorized());

        String userToken = login("haochuvan@example.com", "123456").get("accessToken").asText();
        mvc.perform(get("/api/admin/anything").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        String adminToken = login("admin@sportpark.vn", "admin123").get("accessToken").asText();
        // Admin qua được lớp bảo mật; endpoint cụ thể chưa có nên là 404 (được bổ sung ở phần 5)
        mvc.perform(get("/api/admin/anything").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    // ---------- hồ sơ ----------

    @Test
    void updateProfile() throws Exception {
        String token = register(uniqueEmail()).get("accessToken").asText();

        mvc.perform(patch("/api/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "fullName", "Tên Mới", "phone", "0912 345 678", "birthDate", "2000-01-01",
                                "address", "Cầu Giấy, Hà Nội", "favoriteSport", "cầu lông"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("0912 345 678"))
                .andExpect(jsonPath("$.birthDate").value("2000-01-01"))
                .andExpect(jsonPath("$.favoriteSport").value("cầu lông"));

        // Chuỗi rỗng = xóa giá trị; trường vắng mặt = giữ nguyên
        mvc.perform(patch("/api/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("phone", ""))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.birthDate").value("2000-01-01"));
    }

    @Test
    void updateProfileValidatesInput() throws Exception {
        String token = register(uniqueEmail()).get("accessToken").asText();
        mvc.perform(patch("/api/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("phone", "abc"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists());
        mvc.perform(patch("/api/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("favoriteSport", "mon-khong-ton-tai"))))
                .andExpect(status().isBadRequest());
    }

    // ---------- đổi mật khẩu ----------

    @Test
    void changePasswordRevokesOldSessionsAndIssuesNewOnes() throws Exception {
        String email = uniqueEmail();
        JsonNode session = register(email);
        String accessToken = session.get("accessToken").asText();
        String oldRefresh = session.get("refreshToken").asText();

        // Sai mật khẩu hiện tại: 400 (không phải 401)
        mvc.perform(post("/api/me/change-password").header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", "sai-roi", "newPassword", "mat-khau-moi-123"))))
                .andExpect(status().isBadRequest());

        JsonNode renewed = body(mvc.perform(post("/api/me/change-password").header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("currentPassword", PASSWORD, "newPassword", "mat-khau-moi-123"))))
                .andExpect(status().isOk()));
        assertThat(renewed.get("refreshToken").asText()).isNotBlank();

        postJson("/api/auth/refresh", Map.of("refreshToken", oldRefresh)).andExpect(status().isUnauthorized());
        postJson("/api/auth/login", Map.of("email", email, "password", PASSWORD)).andExpect(status().isUnauthorized());
        login(email, "mat-khau-moi-123");
    }
}

package com.sportpark;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportpark.user.Role;
import com.sportpark.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Phần 5: phân quyền admin, ẩn thay vì xóa, khóa tài khoản. */
@SpringBootTest
@AutoConfigureMockMvc
class AdminIntegrationTest extends PostgresIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;

    private JsonNode call(MockHttpServletRequestBuilder request, String token, String body, int expected) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.contentType("application/json").content(body);
        }
        var response = mvc.perform(request).andReturn().getResponse();
        String text = response.getContentAsString(StandardCharsets.UTF_8);
        assertThat(response.getStatus()).as(text).isEqualTo(expected);
        return text.isEmpty() ? null : json.readTree(text);
    }

    private JsonNode register() throws Exception {
        return call(post("/api/auth/register"), null, """
                {"fullName":"Người Thử","email":"%s@example.com","password":"matkhau123"}
                """.formatted(UUID.randomUUID()), 201);
    }

    @Test
    void adminHidesNewsAndLocksUsers() throws Exception {
        JsonNode admin = register();
        JsonNode member = register();
        var entity = users.findById(admin.get("user").get("id").asLong()).orElseThrow();
        entity.setRole(Role.ADMIN);
        users.save(entity);
        String token = admin.get("accessToken").asText();
        String other = member.get("accessToken").asText();
        long memberId = member.get("user").get("id").asLong();

        call(get("/api/admin/users"), null, null, 401);
        call(get("/api/admin/users"), other, null, 403);
        for (String path : new String[]{"activities", "parks", "groups", "news", "users"}) {
            call(get("/api/admin/" + path), token, null, 200);
        }

        long newsId = call(post("/api/admin/news"), token, """
                {"title":"Tin thử","category":"Sự kiện","date":"2026-12-01","content":["Đoạn 1"]}
                """, 201).get("id").asLong();
        call(get("/api/news/" + newsId), null, null, 200);
        call(patch("/api/admin/news/status"), token, "{\"ids\":[" + newsId + "],\"off\":true}", 204);
        call(get("/api/news/" + newsId), null, null, 404);

        call(patch("/api/admin/users/status"), token,
                "{\"ids\":[" + entity.getId() + "],\"off\":true}", 409);
        call(patch("/api/admin/users/status"), token, "{\"ids\":[" + memberId + "],\"off\":true}", 204);
        call(get("/api/me"), other, null, 401);
    }
}

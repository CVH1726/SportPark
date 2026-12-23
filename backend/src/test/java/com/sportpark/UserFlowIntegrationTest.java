package com.sportpark;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/** Luồng phần 4: tạo hoạt động, đăng ký, duyệt; tạo nhóm, gia nhập, duyệt; thông báo. */
@SpringBootTest
@AutoConfigureMockMvc
class UserFlowIntegrationTest extends PostgresIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String newUser() throws Exception {
        String body = """
                {"fullName":"Người Thử","email":"%s@example.com","password":"matkhau123"}
                """.formatted(UUID.randomUUID());
        return call(post("/api/auth/register"), null, body, 201).get("accessToken").asText();
    }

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

    @Test
    void activityRegistrationNeedsOrganizerApproval() throws Exception {
        String owner = newUser();
        String guest = newUser();
        long id = call(post("/api/activities"), owner, """
                {"title":"Thử","sport":"cầu lông","park":"thong-nhat","date":"%s",
                 "startTime":"17:00","endTime":"19:00","maxParticipants":2,"costAmount":0}
                """.formatted(LocalDate.now().plusDays(3)), 201).get("id").asLong();
        String url = "/api/activities/" + id + "/registrations";

        assertThat(call(post(url), guest, null, 200).get("status").asText()).isEqualTo("PENDING");
        call(post(url), guest, null, 409);
        call(get(url), guest, null, 403);
        long requestId = call(get(url), owner, null, 200).get("requests").get(0).get("id").asLong();
        call(post(url + "/decision"), owner, "{\"ids\":[" + requestId + "],\"approve\":true}", 204);
        call(post(url), newUser(), null, 409); // đã đủ người
        assertThat(call(get("/api/me/notifications"), guest, null, 200).size()).isEqualTo(1);
        call(delete("/api/activities/" + id), guest, null, 403);
        call(delete("/api/activities/" + id), owner, null, 204);
    }

    @Test
    void approvalGroupFlow() throws Exception {
        String leader = newUser();
        String guest = newUser();
        long id = call(post("/api/groups"), leader, """
                {"name":"Nhóm thử","sport":"chạy bộ","park":"thong-nhat","joinPolicy":"APPROVAL","description":"Thử"}
                """, 201).get("id").asLong();
        String base = "/api/groups/" + id;

        assertThat(call(post(base + "/members"), guest, null, 200).get("status").asText()).isEqualTo("PENDING");
        call(get(base + "/workspace"), guest, null, 403);
        long requestId = call(get(base + "/workspace"), leader, null, 200).get("requests").get(0).get("id").asLong();
        call(post(base + "/requests/decision"), guest, "{\"ids\":[" + requestId + "],\"approve\":true}", 403);
        call(post(base + "/requests/decision"), leader, "{\"ids\":[" + requestId + "],\"approve\":true}", 204);
        assertThat(call(get(base + "/workspace"), guest, null, 200).get("members").size()).isEqualTo(2);
        call(delete(base + "/members/me"), leader, null, 409);
        call(delete(base + "/members/me"), guest, null, 204);
    }
}

package com.sportpark;

import com.fasterxml.jackson.databind.JsonNode;
import com.sportpark.contact.ContactMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Kiểm thử các API đọc công khai (parks, activities, news, map) trên PostgreSQL thật với dữ liệu mẫu dev.
 * Mọi request đều KHÔNG gửi token, trừ test nói rõ. Nội dung phản hồi được đọc theo UTF-8
 * (MockMvc mặc định đọc ISO-8859-1 nên chuỗi tiếng Việt sẽ sai nếu so sánh bằng jsonPath).
 */
@SpringBootTest
@AutoConfigureMockMvc
class PublicApiIntegrationTest extends PostgresIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ContactMessageRepository contactMessages;

    /** Gọi GET không token, kỳ vọng 200 và trả JSON. */
    private JsonNode getOk(String url) throws Exception {
        String body = mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return json.readTree(body);
    }

    private int statusOf(String url) throws Exception {
        return mvc.perform(get(url)).andReturn().getResponse().getStatus();
    }

    // ---------- parks ----------

    @Test
    void parksListAndDetail() throws Exception {
        JsonNode parks = getOk("/api/parks");
        assertThat(parks.isArray()).isTrue();
        assertThat(parks.size()).isGreaterThan(0);
        for (JsonNode p : parks) {
            assertThat(p.get("slug").asText()).isNotIn("bach-thao", "tuoi-tre"); // công viên HIDDEN
        }

        JsonNode park = getOk("/api/parks/thong-nhat");
        assertThat(park.get("name").asText()).isEqualTo("Công viên Thống Nhất");
        assertThat(park.get("facilities").size()).isGreaterThan(0);
        assertThat(park.get("sports").size()).isGreaterThan(0);

        assertThat(statusOf("/api/parks/khong-ton-tai")).isEqualTo(404);
        assertThat(statusOf("/api/parks/bach-thao")).isEqualTo(404); // HIDDEN
    }

    // ---------- activities ----------

    @Test
    void activitiesListAndDetail() throws Exception {
        JsonNode list = getOk("/api/activities");
        assertThat(list.isArray()).isTrue();
        assertThat(list.size()).isGreaterThan(0);

        JsonNode first = list.get(0);
        assertThat(first.get("sport").get("code").asText()).isNotBlank();
        assertThat(first.get("park").get("slug").asText()).isNotBlank();
        assertThat(first.has("organizerName")).isTrue();
        assertThat(first.has("email")).isFalse(); // không lộ thông tin liên hệ của người tổ chức

        long id = first.get("id").asLong();
        JsonNode detail = getOk("/api/activities/" + id);
        assertThat(detail.get("id").asLong()).isEqualTo(id);
        assertThat(detail.get("currentParticipants").asInt()).isLessThanOrEqualTo(detail.get("maxParticipants").asInt());

        assertThat(statusOf("/api/activities/99999999")).isEqualTo(404);
        assertThat(statusOf("/api/activities/abc")).isEqualTo(400);
    }

    // ---------- news ----------

    @Test
    void newsListNewestFirstAndDetail() throws Exception {
        JsonNode list = getOk("/api/news");
        assertThat(list.size()).isGreaterThan(1);
        LocalDate previous = LocalDate.MAX;
        for (JsonNode n : list) {
            LocalDate date = LocalDate.parse(n.get("publishedOn").asText());
            assertThat(date).isBeforeOrEqualTo(previous);
            previous = date;
            assertThat(n.has("paragraphs")).as("danh sách không kèm nội dung bài").isFalse();
        }

        JsonNode detail = getOk("/api/news/" + list.get(0).get("id").asLong());
        assertThat(detail.get("paragraphs").size()).isGreaterThan(0);

        assertThat(statusOf("/api/news/99999999")).isEqualTo(404);
    }

    // ---------- map ----------

    @Test
    void mapMarkersHaveCoordinates() throws Exception {
        JsonNode markers = getOk("/api/map/markers");
        assertThat(markers.isArray()).isTrue();
        assertThat(markers.size()).isGreaterThan(0);
        for (JsonNode m : markers) {
            assertThat(m.get("latitude").isNumber()).isTrue();
            assertThat(m.get("longitude").isNumber()).isTrue();
            assertThat(m.get("parkSlug").asText()).isNotBlank();
        }
    }

    // ---------- sports ----------

    @Test
    void sportsCatalogIsPublic() throws Exception {
        JsonNode sports = getOk("/api/sports");
        assertThat(sports.isArray()).isTrue();
        assertThat(sports.size()).isGreaterThanOrEqualTo(8);
        boolean hasBadminton = false;
        for (JsonNode s : sports) {
            assertThat(s.get("code").asText()).isNotBlank();
            assertThat(s.get("name").asText()).isNotBlank();
            assertThat(s.get("icon").asText()).startsWith("fa-");
            assertThat(s.get("color").asText()).startsWith("#");
            hasBadminton |= s.get("code").asText().equals("cầu lông");
        }
        assertThat(hasBadminton).isTrue();
    }

    // ---------- contact ----------

    private int postContact(String ip, String body) throws Exception {
        return mvc.perform(post("/api/contact").contentType("application/json").content(body)
                        .with(request -> {
                            request.setRemoteAddr(ip); // mỗi test dùng IP riêng để bộ giới hạn không ảnh hưởng nhau
                            return request;
                        }))
                .andReturn().getResponse().getStatus();
    }

    private static String contactJson(String name, String email, String message) {
        return "{\"fullName\":\"" + name + "\",\"email\":\"" + email + "\",\"subject\":\"Góp ý về trang web\","
                + "\"message\":\"" + message + "\"}";
    }

    @Test
    void contactStoresValidMessageWithoutLogin() throws Exception {
        long before = contactMessages.count();
        assertThat(postContact("10.20.0.1", contactJson("Nguyễn Văn A", "a@example.com", "Xin chào, trang rất hữu ích."))).isEqualTo(201);
        assertThat(contactMessages.count()).isEqualTo(before + 1);
    }

    @Test
    void contactRejectsInvalidInput() throws Exception {
        long before = contactMessages.count();
        assertThat(postContact("10.20.0.2", contactJson("A", "a@example.com", "Nội dung hợp lệ"))).isEqualTo(400);   // tên quá ngắn
        assertThat(postContact("10.20.0.2", contactJson("Nguyễn Văn A", "khong-phai-email", "Nội dung hợp lệ"))).isEqualTo(400);
        assertThat(postContact("10.20.0.2", contactJson("Nguyễn Văn A", "a@example.com", "ngắn"))).isEqualTo(400);     // < 5 ký tự
        assertThat(postContact("10.20.0.2", "{}")).isEqualTo(400);
        assertThat(contactMessages.count()).isEqualTo(before);                                                       // không lưu gì
    }

    @Test
    void contactIsRateLimitedPerIp() throws Exception {
        String ip = "10.20.0.3";
        for (int i = 0; i < 5; i++) {
            assertThat(postContact(ip, contactJson("Nguyễn Văn A", "a@example.com", "Tin nhắn số " + i))).isEqualTo(201);
        }
        assertThat(postContact(ip, contactJson("Nguyễn Văn A", "a@example.com", "Tin nhắn thứ sáu"))).isEqualTo(429);
        // IP khác không bị ảnh hưởng
        assertThat(postContact("10.20.0.4", contactJson("Nguyễn Văn A", "a@example.com", "Tin nhắn từ nơi khác"))).isEqualTo(201);
    }

    // ---------- bảo mật ----------

    @Test
    void publicEndpointsIgnoreInvalidToken() throws Exception {
        // Frontend luôn gắn token nếu có; token hết hạn/sai không được làm hỏng trang công khai
        mvc.perform(get("/api/parks").header("Authorization", "Bearer token.khong.hop.le"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/activities").header("Authorization", "Bearer token.khong.hop.le"))
                .andExpect(status().isOk());
    }

    @Test
    void nonPublicPathsStayProtected() throws Exception {
        // Đường dẫn con và các endpoint khác của cùng tài nguyên không bị mở theo
        assertThat(statusOf("/api/activities/1/registrations")).isEqualTo(401);
        assertThat(statusOf("/api/me")).isEqualTo(401);
        assertThat(statusOf("/api/admin/users")).isEqualTo(401);
        // Phương thức ghi lên đường dẫn công khai vẫn cần đăng nhập
        mvc.perform(post("/api/activities").contentType("application/json").content("{}"))
                .andExpect(status().isUnauthorized());
    }
}

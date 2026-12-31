package com.sportpark;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AvatarIntegrationTest extends PostgresIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void uploadViewAndRemoveAvatar() throws Exception {
        String registered = mvc.perform(post("/api/auth/register").contentType("application/json").content("""
                {"fullName":"Người Thử","email":"%s@example.com","password":"matkhau123"}
                """.formatted(UUID.randomUUID()))).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = "Bearer " + json.readTree(registered).get("accessToken").asText();

        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB), "png", png);
        String body = "{\"image\":\"data:image/png;base64," + Base64.getEncoder().encodeToString(png.toByteArray()) + "\"}";

        mvc.perform(put("/api/me/avatar").contentType("application/json").content(body))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/me/avatar").header("Authorization", token).contentType("application/json")
                .content("{\"image\":\"data:image/png;base64,aGVsbG8=\"}")).andExpect(status().isBadRequest());

        String saved = mvc.perform(put("/api/me/avatar").header("Authorization", token)
                .contentType("application/json").content(body)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String url = json.readTree(saved).get("avatarUrl").asText();

        byte[] image = mvc.perform(get(url)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertThat(ImageIO.read(new ByteArrayInputStream(image)).getWidth()).isEqualTo(256);

        mvc.perform(delete("/api/me/avatar").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }
}

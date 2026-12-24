package com.sportpark.user;

import com.sportpark.common.web.ApiException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import java.util.Optional;
import java.util.UUID;

/** Nhận ảnh JPEG/PNG, vẽ lại thành JPEG 256x256 (bỏ metadata, chặn file giả ảnh) rồi lưu vào database. */
@Service
@Transactional
public class AvatarService {

    private static final int SIZE = 256;
    private static final int MAX_BYTES = 1_000_000;
    private static final int MAX_SIDE = 4000;

    private final JdbcTemplate jdbc;
    private final UserRepository users;

    public AvatarService(JdbcTemplate jdbc, UserRepository users) {
        this.jdbc = jdbc;
        this.users = users;
    }

    /** image: data URL, ví dụ "data:image/jpeg;base64,...". */
    public void save(Long userId, String image) {
        byte[] jpeg = toSquareJpeg(decode(image));
        User user = find(userId);
        UUID key = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO user_avatars (user_id, image_key, data) VALUES (?, ?, ?)
                ON CONFLICT (user_id) DO UPDATE SET image_key = EXCLUDED.image_key, data = EXCLUDED.data, updated_at = NOW()
                """, userId, key, jpeg);
        user.setAvatarUrl("/api/avatars/" + key);
    }

    public void delete(Long userId) {
        jdbc.update("DELETE FROM user_avatars WHERE user_id = ?", userId);
        find(userId).setAvatarUrl(null);
    }

    @Transactional(readOnly = true)
    public Optional<byte[]> load(UUID key) {
        return jdbc.query("SELECT data FROM user_avatars WHERE image_key = ?",
                (rs, row) -> rs.getBytes("data"), key).stream().findFirst();
    }

    private User find(Long userId) {
        return users.findById(userId).orElseThrow(() -> ApiException.notFound("Không tìm thấy người dùng."));
    }

    private static byte[] decode(String image) {
        if (!image.startsWith("data:image/jpeg;base64,") && !image.startsWith("data:image/png;base64,")) {
            throw ApiException.badRequest("Chỉ hỗ trợ ảnh JPEG hoặc PNG.");
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(image.substring(image.indexOf(',') + 1));
            if (bytes.length > MAX_BYTES) {
                throw ApiException.badRequest("Ảnh quá lớn (tối đa 1 MB).");
            }
            return bytes;
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Dữ liệu ảnh không hợp lệ.");
        }
    }

    private static byte[] toSquareJpeg(byte[] bytes) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw ApiException.badRequest("Dữ liệu ảnh không hợp lệ.");
            }
            ImageReader reader = readers.next();
            BufferedImage source;
            try {
                reader.setInput(in);
                // Kiểm tra kích thước trước khi giải nén để tránh ảnh "bom" làm hết bộ nhớ
                if (reader.getWidth(0) > MAX_SIDE || reader.getHeight(0) > MAX_SIDE) {
                    throw ApiException.badRequest("Kích thước ảnh quá lớn.");
                }
                source = reader.read(0);
            } finally {
                reader.dispose();
            }
            int side = Math.min(source.getWidth(), source.getHeight());
            int x = (source.getWidth() - side) / 2;
            int y = (source.getHeight() - side) / 2;
            BufferedImage target = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = target.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, SIZE, SIZE);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, SIZE, SIZE, x, y, x + side, y + side, null);
            g.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(target, "jpg", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw ApiException.badRequest("Không đọc được ảnh.");
        }
    }
}

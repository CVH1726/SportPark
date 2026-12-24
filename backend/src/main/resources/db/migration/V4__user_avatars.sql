-- Ảnh đại diện lưu trong database (đã thu nhỏ còn 256x256), không cần thêm volume khi triển khai.
CREATE TABLE user_avatars (
    user_id    BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    image_key  UUID         NOT NULL UNIQUE,
    data       BYTEA        NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

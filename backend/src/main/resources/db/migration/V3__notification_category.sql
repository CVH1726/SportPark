-- Phần 4: phân loại thông báo để áp dụng cài đặt thông báo của người dùng.
ALTER TABLE notifications ADD COLUMN category VARCHAR(20) NOT NULL DEFAULT 'activity';

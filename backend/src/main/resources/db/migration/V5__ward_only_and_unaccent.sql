-- Tìm kiếm không dấu (tiếng Việt)
CREATE EXTENSION IF NOT EXISTS unaccent;

-- Chính quyền 2 cấp từ 01/07/2025: bỏ cấp quận/huyện, chỉ còn phường/xã
ALTER TABLE parks DROP COLUMN district;

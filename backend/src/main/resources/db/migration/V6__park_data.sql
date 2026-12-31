-- Dữ liệu công viên theo địa chỉ 2 cấp. Chỉ cập nhật bản ghi đã có (CSDL mới được nạp bằng dev-seed).
-- Lưu ý: ghi đè thông tin các công viên dưới đây nếu đã chỉnh sửa tay.

UPDATE parks SET
    name = 'Công viên Thống Nhất',
    ward = 'Phường Hai Bà Trưng',
    address = '354A đường Lê Duẩn, Phường Hai Bà Trưng, Hà Nội',
    open_hours = '05:00 - 22:00 hàng ngày',
    area_size = 'Khoảng 50 ha (hồ Bảy Mẫu khoảng 28 ha)',
    description = 'Công viên lớn nhất trong nội đô, giáp các phố Trần Nhân Tông, Nguyễn Đình Chiểu, Đại Cồ Việt và Lê Duẩn. Giữa công viên là hồ Bảy Mẫu với đảo Thống Nhất và đảo Hòa Bình; đường ven hồ rợp cây là nơi đi bộ, chạy bộ quen thuộc. Vào cửa miễn phí.',
    image_url = 'https://statics.vinpearl.com/cong-vien-thong-nhat-1_1688014222.jpg'
WHERE slug = 'thong-nhat';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'thong-nhat');
INSERT INTO park_facilities SELECT id, 0, 'Đường dạo, chạy bộ ven hồ Bảy Mẫu' FROM parks WHERE slug = 'thong-nhat';
INSERT INTO park_facilities SELECT id, 1, 'Khoảng sân tập cầu lông, đá cầu và khu xà tập thể lực' FROM parks WHERE slug = 'thong-nhat';
INSERT INTO park_facilities SELECT id, 2, 'Đảo Thống Nhất với vườn hoa, không gian dã ngoại' FROM parks WHERE slug = 'thong-nhat';
INSERT INTO park_facilities SELECT id, 3, 'Khu vui chơi trẻ em và đạp vịt trên hồ' FROM parks WHERE slug = 'thong-nhat';
INSERT INTO park_facilities SELECT id, 4, 'Bãi gửi xe (có thu phí)' FROM parks WHERE slug = 'thong-nhat';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'thong-nhat' AND s.code IN ('chạy bộ', 'cầu lông', 'gym', 'đá cầu') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Cầu Giấy',
    ward = 'Phường Cầu Giấy',
    address = 'Phố Thành Thái, Khu đô thị mới Cầu Giấy, Phường Cầu Giấy, Hà Nội',
    open_hours = '05:00 - 22:30 hàng ngày',
    area_size = 'Khoảng 6.500 m²',
    description = 'Công viên trong khu đô thị mới Cầu Giấy, được cải tạo và mở lại năm 2025. Khuôn viên có hồ nước, cây xanh và ba khu chính: vui chơi trẻ em, tập thể dục thể thao và quảng trường. Buổi sáng và chiều tối rất đông người tập.',
    image_url = 'https://mia.vn/media/uploads/blog-du-lich/cong-vien-cau-giay-mot-trong-nhung-cong-vien-dep-nhat-long-thu-do-ha-noi-1639320557.jpg'
WHERE slug = 'cau-giay';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'cau-giay');
INSERT INTO park_facilities SELECT id, 0, 'Khu vui chơi trẻ em' FROM parks WHERE slug = 'cau-giay';
INSERT INTO park_facilities SELECT id, 1, 'Khu tập thể dục, cầu lông, đá cầu' FROM parks WHERE slug = 'cau-giay';
INSERT INTO park_facilities SELECT id, 2, 'Quảng trường cho aerobic, dân vũ, trượt patin' FROM parks WHERE slug = 'cau-giay';
INSERT INTO park_facilities SELECT id, 3, 'Đường dạo quanh hồ và ghế đá' FROM parks WHERE slug = 'cau-giay';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'cau-giay' AND s.code IN ('chạy bộ', 'cầu lông', 'aerobic', 'yoga') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Nghĩa Đô',
    ward = 'Phường Nghĩa Đô',
    address = 'Đường Nguyễn Văn Huyên, Phường Nghĩa Đô, Hà Nội',
    open_hours = '05:00 - 22:00 hàng ngày',
    area_size = 'Khoảng 4,2 ha',
    description = 'Công viên cây xanh nằm giữa phố Nguyễn Văn Huyên và Tô Hiệu, đối diện Bảo tàng Dân tộc học Việt Nam. Hồ điều hòa ở giữa cùng nhiều bóng cây tạo không gian đi bộ, tập dưỡng sinh mát mẻ.',
    image_url = 'https://static.vinwonders.com/production/cong-vien-nghia-do-2.jpg'
WHERE slug = 'nghia-do';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'nghia-do');
INSERT INTO park_facilities SELECT id, 0, 'Đường dạo bộ quanh hồ điều hòa' FROM parks WHERE slug = 'nghia-do';
INSERT INTO park_facilities SELECT id, 1, 'Sân lát gạch cho cầu lông, đá cầu, dưỡng sinh' FROM parks WHERE slug = 'nghia-do';
INSERT INTO park_facilities SELECT id, 2, 'Khu vui chơi trẻ em' FROM parks WHERE slug = 'nghia-do';
INSERT INTO park_facilities SELECT id, 3, 'Cổng chính đường Nguyễn Văn Huyên, cổng phụ đường Tô Hiệu' FROM parks WHERE slug = 'nghia-do';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'nghia-do' AND s.code IN ('chạy bộ', 'cầu lông', 'gym', 'đi bộ') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Hòa Bình',
    ward = 'Phường Xuân Đỉnh',
    address = 'Đường Phạm Văn Đồng, Phường Xuân Đỉnh, Hà Nội',
    open_hours = '05:30 - 21:30 hàng ngày',
    area_size = 'Khoảng 20 ha (hồ điều hòa 5,4 ha)',
    description = 'Công viên khánh thành năm 2010 nhân 1.000 năm Thăng Long - Hà Nội. Điểm nhấn là tượng đài Hòa Bình cao khoảng 30 m, cổng chính tạo hình chim hạc và hồ điều hòa rộng. Đường nội bộ dài, thoáng, hợp chạy bộ và đạp xe.',
    image_url = 'https://static.vinwonders.com/production/cong-vien-hoa-binh-1.jpg'
WHERE slug = 'hoa-binh';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'hoa-binh');
INSERT INTO park_facilities SELECT id, 0, 'Đường nội bộ rộng cho chạy bộ, đạp xe' FROM parks WHERE slug = 'hoa-binh';
INSERT INTO park_facilities SELECT id, 1, 'Sân cầu lông, bóng rổ, tennis, bóng đá' FROM parks WHERE slug = 'hoa-binh';
INSERT INTO park_facilities SELECT id, 2, 'Quảng trường tượng đài Hòa Bình' FROM parks WHERE slug = 'hoa-binh';
INSERT INTO park_facilities SELECT id, 3, 'Khu vui chơi trẻ em' FROM parks WHERE slug = 'hoa-binh';
INSERT INTO park_facilities SELECT id, 4, 'Chòi nghỉ, nhà vệ sinh, bãi đỗ xe' FROM parks WHERE slug = 'hoa-binh';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'hoa-binh' AND s.code IN ('chạy bộ', 'đạp xe', 'cầu lông', 'bóng rổ') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Yên Sở',
    ward = 'Phường Yên Sở',
    address = 'Khu vực đường Vành đai 3, gần nút giao Pháp Vân, Phường Yên Sở, Hà Nội',
    open_hours = '05:00 - 19:00 hàng ngày',
    area_size = 'Khoảng 323 ha (tổng khuôn viên)',
    description = 'Công viên lớn ở cửa ngõ phía Nam thành phố, gồm hồ điều hòa, đồi cỏ và nhiều cây xanh. Không gian rộng phù hợp đạp xe, chạy bộ, cắm trại và hoạt động đội nhóm. Vào cổng miễn phí, gửi xe có thu phí.',
    image_url = 'https://mia.vn/media/uploads/blog-du-lich/trai-nghiem-thu-vi-cam-trai-tai-cong-vien-yen-so-1639941386.jpg'
WHERE slug = 'yen-so';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'yen-so');
INSERT INTO park_facilities SELECT id, 0, 'Cung đường chạy bộ, đạp xe ven hồ' FROM parks WHERE slug = 'yen-so';
INSERT INTO park_facilities SELECT id, 1, 'Bãi cỏ rộng cho cắm trại, yoga, hoạt động nhóm' FROM parks WHERE slug = 'yen-so';
INSERT INTO park_facilities SELECT id, 2, 'Cho thuê xe đạp, đạp vịt, chèo thuyền' FROM parks WHERE slug = 'yen-so';
INSERT INTO park_facilities SELECT id, 3, 'Bãi đỗ xe' FROM parks WHERE slug = 'yen-so';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'yen-so' AND s.code IN ('đạp xe', 'chạy bộ', 'yoga') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Bách Thảo',
    ward = 'Phường Ngọc Hà',
    address = 'Số 3 đường Hoàng Hoa Thám, Phường Ngọc Hà, Hà Nội',
    open_hours = '05:30 - 22:00 hàng ngày',
    area_size = 'Khoảng 10 ha',
    description = 'Vườn thực vật lâu đời nhất Hà Nội, có từ thời Pháp thuộc, nằm phía sau Phủ Chủ tịch. Vườn có nhiều cây cổ thụ, hồ nước, núi Nùng và đền Núi Sưa; thích hợp đi bộ, chạy nhẹ và tập dưỡng sinh.',
    image_url = 'https://cdn.xanhsm.com/2024/12/8ee6051b-vuon-bach-thao.jpg',
    crowd_level = 'MODERATE',
    latitude = 21.0405,
    longitude = 105.8335,
    rating = 4.7,
    status = 'VISIBLE'
WHERE slug = 'bach-thao';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'bach-thao');
INSERT INTO park_facilities SELECT id, 0, 'Đường dạo một vòng khoảng 1,1 km, quanh co' FROM parks WHERE slug = 'bach-thao';
INSERT INTO park_facilities SELECT id, 1, 'Bãi cỏ, ghế đá dưới tán cây' FROM parks WHERE slug = 'bach-thao';
INSERT INTO park_facilities SELECT id, 2, 'Khoảng sân tập dưỡng sinh' FROM parks WHERE slug = 'bach-thao';
INSERT INTO park_facilities SELECT id, 3, 'Bãi gửi xe cổng Hoàng Hoa Thám (có thu phí)' FROM parks WHERE slug = 'bach-thao';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'bach-thao' AND s.code IN ('đi bộ', 'chạy bộ', 'yoga') ON CONFLICT DO NOTHING;

UPDATE parks SET
    name = 'Công viên Võ Thị Sáu',
    ward = 'Phường Bạch Mai',
    address = 'Phố Võ Thị Sáu, Phường Bạch Mai, Hà Nội',
    open_hours = '05:00 - 22:00 hàng ngày',
    area_size = 'Khoảng 26 ha (theo quy hoạch)',
    description = 'Tên cũ là Công viên Tuổi trẻ Thủ đô, đổi tên tháng 8/2025. Công viên đã được chỉnh trang, có Nhà tưởng niệm Anh hùng Võ Thị Sáu; quy hoạch chi tiết đang được điều chỉnh.',
    image_url = NULL,
    crowd_level = 'MODERATE',
    latitude = 21.0035,
    longitude = 105.8535
WHERE slug = 'tuoi-tre';
DELETE FROM park_facilities WHERE park_id IN (SELECT id FROM parks WHERE slug = 'tuoi-tre');
INSERT INTO park_facilities SELECT id, 0, 'Đường dạo và không gian cây xanh' FROM parks WHERE slug = 'tuoi-tre';
INSERT INTO park_facilities SELECT id, 1, 'Nhà tưởng niệm Anh hùng Võ Thị Sáu' FROM parks WHERE slug = 'tuoi-tre';
INSERT INTO park_sports SELECT p.id, s.id FROM parks p, sports s WHERE p.slug = 'tuoi-tre' AND s.code IN ('đi bộ', 'chạy bộ') ON CONFLICT DO NOTHING;

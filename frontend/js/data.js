// Danh sách các địa điểm thể thao trên bản đồ tại Hà Nội
const sportLocations = [
    {
        id: 1,
        name: "Công viên Thống Nhất - Sân Cầu Lông",
        sport: "cầu lông",
        park: "Thống Nhất",
        date: "2026-11-24",
        startHour: "18:00",
        endHour: "20:00",
        time: "tối",
        cost: "miễn phí",
        costAmount: 0,
        level: "mới bắt đầu",
        maxPeople: 12,
        lat: 21.0135,
        lng: 105.8450,
        address: "Hồ Bảy Mẫu, Phường Hai Bà Trưng, Hà Nội",
        color: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 2,
        name: "Công viên Thống Nhất - Đường Chạy Bộ",
        sport: "chạy bộ",
        park: "Thống Nhất",
        date: "2026-11-23",
        startHour: "06:00",
        endHour: "08:00",
        time: "sáng",
        cost: "miễn phí",
        costAmount: 0,
        level: "mọi trình độ",
        maxPeople: 30,
        lat: 21.0150,
        lng: 105.8430,
        address: "Đường chạy quanh hồ Bảy Mẫu, Phường Hai Bà Trưng",
        color: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 3,
        name: "Công viên Cầu Giấy - Khu Chạy Bộ",
        sport: "chạy bộ",
        park: "Cầu Giấy",
        date: "2026-11-25",
        startHour: "06:30",
        endHour: "08:30",
        time: "sáng",
        cost: "miễn phí",
        costAmount: 0,
        level: "trung bình",
        maxPeople: 25,
        lat: 21.0227,
        lng: 105.7937,
        address: "Khu thể thao công viên, Phường Cầu Giấy",
        color: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 4,
        name: "Sân Bóng Rổ Công viên Cầu Giấy",
        sport: "bóng rổ",
        park: "Cầu Giấy",
        date: "2026-11-26",
        startHour: "16:00",
        endHour: "18:00",
        time: "chiều",
        cost: "có phí",
        costAmount: 50000,
        level: "nâng cao",
        maxPeople: 10,
        lat: 21.0240,
        lng: 105.7950,
        address: "Sân bóng rổ tiêu chuẩn, Công viên Cầu Giấy",
        color: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 5,
        name: "Công viên Nghĩa Đô - Khu Calisthenics",
        sport: "gym",
        park: "Nghĩa Đô",
        date: "2026-11-24",
        startHour: "07:00",
        endHour: "09:00",
        time: "sáng",
        cost: "có phí",
        costAmount: 30000,
        level: "mới bắt đầu",
        maxPeople: 15,
        lat: 21.0422,
        lng: 105.7985,
        address: "Khu Calisthenics Nghĩa Đô, Nguyễn Văn Huyên, Phường Nghĩa Đô",
        color: "#8b5cf6",
        icon: "fa-dumbbell"
    },
    {
        id: 6,
        name: "Công viên Hòa Bình - Đường Đạp Xe & Chạy",
        sport: "đạp xe",
        park: "Hòa Bình",
        date: "2026-11-28",
        startHour: "06:00",
        endHour: "09:00",
        time: "sáng",
        cost: "miễn phí",
        costAmount: 0,
        level: "mọi trình độ",
        maxPeople: 20,
        lat: 21.0645,
        lng: 105.7872,
        address: "Đường Phạm Văn Đồng, Phường Xuân Đỉnh",
        color: "#0d9488",
        icon: "fa-bicycle"
    },
    {
        id: 7,
        name: "Công viên Yên Sở - Bãi Cỏ Yoga & Bóng Đá",
        sport: "yoga",
        park: "Yên Sở",
        date: "2026-11-29",
        startHour: "16:30",
        endHour: "18:30",
        time: "chiều",
        cost: "có phí",
        costAmount: 80000,
        level: "mới bắt đầu",
        maxPeople: 18,
        lat: 20.9628,
        lng: 105.8458,
        address: "Quốc lộ 1A, Gamuda Central, Phường Yên Sở",
        color: "#ec4899",
        icon: "fa-spa"
    }
];

// Danh sách các thẻ địa điểm nổi bật ở thanh trượt Trang chủ
const featuredSpots = [
    {
        parkSlug: "thong-nhat",
        parkKey: "Thống Nhất",
        sportKey: "cầu lông",
        title: "Công viên Thống Nhất",
        subtitle: "Sân Cầu Lông ngoài trời",
        image: "https://baomoi-photo-fbcrawler.bmcdn.me/w1200_r3x2/2025_04_18_294_52008334/3cca165f4c11a54ffc00.jpg",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        parkSlug: "thong-nhat",
        parkKey: "Thống Nhất",
        sportKey: "chạy bộ",
        title: "Công viên Thống Nhất",
        subtitle: "Đường Chạy hồ Bảy Mẫu",
        image: "https://baomoi-photo-fbcrawler.bmcdn.me/w1200_r3x2/2025_04_18_294_52008334/3cca165f4c11a54ffc00.jpg",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        parkSlug: "cau-giay",
        parkKey: "Cầu Giấy",
        sportKey: "chạy bộ",
        title: "Công viên Cầu Giấy",
        subtitle: "Khu tập thể thao đa năng",
        image: "https://cdn-images.vtv.vn/thumb_w/730/66349b6076cb4dee98746cf1/2025/11/02/z7143901566081-45254a2e5361b66613c51d0c05c82022-46954429118544025859239-16207647683828488864725.jpg",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        parkSlug: "cau-giay",
        parkKey: "Cầu Giấy",
        sportKey: "bóng rổ",
        title: "Sân Bóng Rổ Cầu Giấy",
        subtitle: "Sân bóng rổ tiêu chuẩn",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    }
];

// Danh sách các hoạt động thể thao
const activitiesList = [
    {
        id: 1,
        title: "Cầu lông & Cộng Đồng",
        sport: "cầu lông",
        park: "Công viên Thống Nhất",
        meetingPoint: "Cổng Trần Nhân Tông - Khu sân cầu lông ven hồ Bảy Mẫu",
        date: "24/11/2026",
        schedule: "Thứ 3 & 5, 18:00 - 20:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Người mới",
        currentParticipants: 8,
        maxParticipants: 12,
        organizer: "Minh Tuấn (CLB Cầu Lông Thống Nhất)",
        equipmentNote: "Tự chuẩn bị vợt cầu lông và giày đế mềm; nhóm hỗ trợ cầu tập.",
        description: "Buổi giao lưu đánh đôi và rèn luyện kỹ thuật cơ bản dành cho người mới bắt đầu. Không khí vui vẻ, cởi mở, có người hướng dẫn luật và cách di chuyển sân.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 2,
        title: "CLB Chạy Bộ Hoàng Thành",
        sport: "chạy bộ",
        park: "Công viên Nghĩa Đô",
        meetingPoint: "Cổng chính đường Nguyễn Văn Huyên - Đài phun nước",
        date: "23/11/2026",
        schedule: "Thứ 7 & CN, 06:00 - 08:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "badge-blue",
        level: "Mọi trình độ",
        currentParticipants: 19,
        maxParticipants: 30,
        organizer: "Lan Anh (Runner Hà Nội)",
        equipmentNote: "Trang phục chạy bộ thoáng khí, bình nước cá nhân.",
        description: "Chạy bền cự ly 5km - 10km theo các nhóm tốc độ (pace 5:30, 6:30 và nhóm đi bộ nhanh). Có phần khởi động chung và giãn cơ cuối buổi.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 3,
        title: "Giao Lưu Bóng Rổ Cuối Tuần",
        sport: "bóng rổ",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Sân bóng rổ số 2 - Gần khu vui chơi trẻ em",
        date: "26/11/2026",
        schedule: "Chủ Nhật, 16:00 - 18:00",
        costLabel: "Có phí (50k)",
        costAmount: 50000,
        badgeStyle: "badge-paid",
        level: "Trung bình",
        currentParticipants: 7,
        maxParticipants: 10,
        organizer: "Hoàng Nam (Cầu Giấy Basketball)",
        equipmentNote: "Chi phí 50.000đ/người bao gồm tiền nước uống, bóng thi đấu và áo bib chia đội.",
        description: "Chia đội thi đấu giao hữu 3x3 và 5x5 nửa sân. Yêu cầu nắm vững luật cơ bản và tinh thần fair-play, không va chạm nguy hiểm.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 4,
        title: "Bóng Đá Mini Giao Hữu",
        sport: "bóng đá",
        park: "Công viên Hòa Bình",
        meetingPoint: "Bãi cỏ phía cổng Phạm Văn Đồng",
        date: "28/11/2026",
        schedule: "Thứ 7, 16:00 - 18:00",
        costLabel: "Có phí (30k)",
        costAmount: 30000,
        badgeStyle: "badge-paid",
        level: "Trung bình",
        currentParticipants: 14,
        maxParticipants: 20,
        organizer: "Quốc Việt (FC Hòa Bình)",
        equipmentNote: "Mang giày đá bóng đế bằng và bọc ống đồng; phí 30.000đ/người gồm nước uống và áo chia đội.",
        description: "Đá bóng mini 5 người, chia đội cân bằng trình độ, tinh thần giao hữu là chính.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#16a34a",
        icon: "fa-futbol"
    },
    {
        id: 5,
        title: "Đá Cầu Buổi Sáng",
        sport: "đá cầu",
        park: "Công viên Thống Nhất",
        meetingPoint: "Khu sân gạch gần cổng Đại Cồ Việt",
        date: "25/11/2026",
        schedule: "Thứ 4, 06:00 - 07:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Mọi trình độ",
        currentParticipants: 9,
        maxParticipants: 16,
        organizer: "Bác Hùng (CLB Đá Cầu Bảy Mẫu)",
        equipmentNote: "Mang giày thể thao; cầu do nhóm chuẩn bị sẵn.",
        description: "Buổi đá cầu nhẹ nhàng đầu ngày, có người hướng dẫn kỹ thuật cho người mới.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#f97316",
        icon: "fa-feather"
    },
    {
        id: 6,
        title: "Aerobic & Nhảy Dân Vũ Buổi Tối",
        sport: "aerobic",
        park: "Công viên Nghĩa Đô",
        meetingPoint: "Quảng trường trung tâm công viên",
        date: "27/11/2026",
        schedule: "Thứ 6, 18:30 - 20:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Mọi trình độ",
        currentParticipants: 32,
        maxParticipants: 50,
        organizer: "Thu Hương (Nhóm Aerobic Nghĩa Đô)",
        equipmentNote: "Mặc trang phục thoải mái, mang theo khăn và nước uống.",
        description: "Tập aerobic và nhảy dân vũ theo nhạc cùng huấn luyện viên, phù hợp mọi lứa tuổi.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d946ef",
        icon: "fa-music"
    },
    {
        id: 7,
        title: "Thái Cực Quyền Dưỡng Sinh",
        sport: "thái cực quyền",
        park: "Công viên Bách Thảo",
        meetingPoint: "Khoảng sân dưới tán cây gần hồ nước",
        date: "24/11/2026",
        schedule: "Thứ 3 & 5, 05:30 - 07:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Người mới",
        currentParticipants: 15,
        maxParticipants: 25,
        organizer: "Thầy Bình (CLB Dưỡng Sinh Bách Thảo)",
        equipmentNote: "Mặc đồ rộng thoải mái, giày đế mềm.",
        description: "Các bài tập thái cực quyền và dưỡng sinh nhẹ nhàng, giúp thư giãn và cải thiện thăng bằng.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#94a3b8",
        icon: "fa-yin-yang"
    },
    {
        id: 8,
        title: "Pickleball Giao Lưu Cuối Tuần",
        sport: "pickleball",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Khu sân đa năng cạnh sân bóng rổ số 1",
        date: "29/11/2026",
        schedule: "Chủ Nhật, 17:00 - 19:00",
        costLabel: "Có phí (40k)",
        costAmount: 40000,
        badgeStyle: "badge-paid",
        level: "Người mới",
        currentParticipants: 6,
        maxParticipants: 12,
        organizer: "Hải Đăng (Pickleball Cầu Giấy)",
        equipmentNote: "Vợt và bóng có thể mượn tại chỗ; phí 40.000đ/người gồm thuê sân.",
        description: "Làm quen luật chơi và đánh đôi pickleball, thích hợp cho người mới bắt đầu.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#06b6d4",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 9,
        title: "Đạp Xe Cuối Tuần Quanh Hồ Yên Sở",
        sport: "đạp xe",
        park: "Công viên Yên Sở",
        meetingPoint: "Điểm cho thuê xe đạp tại cổng chính",
        date: "28/11/2026",
        schedule: "Thứ 7, 06:00 - 09:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Trung bình",
        currentParticipants: 11,
        maxParticipants: 20,
        organizer: "Đức Mạnh (Hà Nội Cycling)",
        equipmentNote: "Đội mũ bảo hiểm, mang theo nước; có thể thuê xe tại cổng.",
        description: "Đạp xe đường dài ven hồ, tốc độ vừa phải, dừng nghỉ giữa chặng để chụp ảnh và giao lưu.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#0d9488",
        icon: "fa-bicycle"
    },
    {
        id: 10,
        title: "Yoga Buổi Sáng Bên Hồ",
        sport: "yoga",
        park: "Công viên Võ Thị Sáu",
        meetingPoint: "Bãi cỏ phía hồ trung tâm",
        date: "26/11/2026",
        schedule: "Thứ 5, 06:00 - 07:30",
        costLabel: "Có phí (80k)",
        costAmount: 80000,
        badgeStyle: "badge-paid",
        level: "Người mới",
        currentParticipants: 12,
        maxParticipants: 18,
        organizer: "Ngọc Mai (Yoga Xanh)",
        equipmentNote: "Tự mang thảm yoga và nước uống; phí 80.000đ/người.",
        description: "Lớp yoga nhẹ nhàng đón bình minh, tập trung vào hơi thở và các tư thế cơ bản.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#ec4899",
        icon: "fa-spa"
    },
    {
        id: 11,
        title: "Cầu Lông Đôi Nam Nữ Giao Hữu",
        sport: "cầu lông",
        park: "Công viên Thống Nhất",
        meetingPoint: "Khu sân cầu lông ven hồ Bảy Mẫu",
        date: "06/12/2026",
        schedule: "Chủ Nhật, 08:00 - 10:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Trung b\u00ecnh",
        currentParticipants: 10,
        maxParticipants: 12,
        organizer: "Minh Tuấn (CLB Cầu Lông Thống Nhất)",
        equipmentNote: "Tự mang vợt; nhóm chuẩn bị cầu và chia cặp theo trình độ.",
        description: "Giao lưu đánh đôi nam nữ, luân phiên đổi cặp sau mỗi set để làm quen nhiều người.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 12,
        title: "Cầu Lông Sáng Sớm Cho Người Đi Làm",
        sport: "cầu lông",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Sân đa năng cạnh cổng Trần Thái Tông",
        date: "08/12/2026",
        schedule: "Thứ 3 & 5, 05:45 - 07:15",
        costLabel: "Có phí (20k)",
        costAmount: 20000,
        badgeStyle: "badge-paid",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 14,
        maxParticipants: 16,
        organizer: "Hải Long (Cầu Giấy Badminton)",
        equipmentNote: "Phí 20.000đ/người gồm tiền cầu và nước uống.",
        description: "Buổi tập sáng sớm trước giờ làm, có khởi động và bài tập di chuyển ngắn.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 13,
        title: "Lớp Kỹ Thuật Cầu Lông Cho Người Mới",
        sport: "cầu lông",
        park: "Công viên Nghĩa Đô",
        meetingPoint: "Quảng trường trung tâm công viên",
        date: "09/12/2026",
        schedule: "Thứ 4, 18:00 - 19:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Ng\u01b0\u1eddi m\u1edbi",
        currentParticipants: 6,
        maxParticipants: 10,
        organizer: "Thu Trang (HLV tình nguyện)",
        equipmentNote: "Có vợt cho mượn; mang giày thể thao đế mềm.",
        description: "Hướng dẫn cầm vợt, phát cầu và các bước di chuyển cơ bản cho người mới bắt đầu.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 14,
        title: "Giải Cầu Lông Nội Bộ Cuối Tháng",
        sport: "cầu lông",
        park: "Công viên Hòa Bình",
        meetingPoint: "Khu sân cầu lông gần cổng Phạm Văn Đồng",
        date: "13/12/2026",
        schedule: "Thứ 7, 14:00 - 18:00",
        costLabel: "Có phí (30k)",
        costAmount: 30000,
        badgeStyle: "badge-paid",
        level: "N\u00e2ng cao",
        currentParticipants: 15,
        maxParticipants: 16,
        organizer: "Quang Dũng (BTC giải)",
        equipmentNote: "Phí 30.000đ/người; thi đấu đơn theo bảng, có giải nhất nhì ba.",
        description: "Giải đấu giao hữu nội bộ theo thể thức vòng bảng, phù hợp người chơi đã quen luật.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 15,
        title: "Cầu Lông Tối Thứ Sáu",
        sport: "cầu lông",
        park: "Công viên Thống Nhất",
        meetingPoint: "Cổng Trần Nhân Tông - Khu sân ven hồ",
        date: "11/12/2026",
        schedule: "Thứ 6, 19:00 - 21:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 9,
        maxParticipants: 14,
        organizer: "Minh Tuấn (CLB Cầu Lông Thống Nhất)",
        equipmentNote: "Mang vợt và khăn lau mồ hôi cá nhân.",
        description: "Chơi tự do kết hợp đánh đôi, không khí vui vẻ kết thúc tuần làm việc.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 16,
        title: "Chạy Bộ 5km Quanh Hồ Tây Công Viên",
        sport: "chạy bộ",
        park: "Công viên Nghĩa Đô",
        meetingPoint: "Cổng chính đường Nguyễn Văn Huyên",
        date: "06/12/2026",
        schedule: "Chủ Nhật, 05:30 - 07:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 22,
        maxParticipants: 30,
        organizer: "Lan Anh (Runner Hà Nội)",
        equipmentNote: "Mang giày chạy bộ và chai nước nhỏ.",
        description: "Chạy nhẹ 5km theo nhóm pace, có người dẫn đầu và người đóng đoàn.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 17,
        title: "Chạy Tempo Tối Giữa Tuần",
        sport: "chạy bộ",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Đài phun nước trung tâm",
        date: "09/12/2026",
        schedule: "Thứ 4, 18:00 - 19:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Trung b\u00ecnh",
        currentParticipants: 11,
        maxParticipants: 20,
        organizer: "Phương Anh (Cầu Giấy Runners)",
        equipmentNote: "Nên có đồng hồ theo dõi nhịp tim; mang đèn đeo trán.",
        description: "Bài chạy tempo 20-30 phút xen kẽ giãn cơ, tập sức bền cho người đã chạy đều.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 18,
        title: "Chạy Địa Hình Nhẹ Cuối Tuần",
        sport: "chạy bộ",
        park: "Công viên Yên Sở",
        meetingPoint: "Bãi cỏ phía hồ trung tâm",
        date: "12/12/2026",
        schedule: "Thứ 7, 05:30 - 07:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Trung b\u00ecnh",
        currentParticipants: 8,
        maxParticipants: 18,
        organizer: "Đức Mạnh (Hà Nội Trail)",
        equipmentNote: "Giày bám đường tốt, mang theo nước và gel năng lượng.",
        description: "Chạy 8km trên đường đất và bãi cỏ quanh hồ, nghỉ giãn cơ tập thể cuối buổi.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 19,
        title: "Giải Chạy Gây Quỹ 10km",
        sport: "chạy bộ",
        park: "Công viên Hòa Bình",
        meetingPoint: "Cổng chính đường Phạm Văn Đồng",
        date: "20/12/2026",
        schedule: "Chủ Nhật, 05:30 - 08:30",
        costLabel: "Có phí (50k)",
        costAmount: 50000,
        badgeStyle: "badge-paid",
        level: "N\u00e2ng cao",
        currentParticipants: 27,
        maxParticipants: 40,
        organizer: "Hội Chạy Bộ Hà Nội",
        equipmentNote: "Phí 50.000đ/người gồm áo, số báo danh và huy chương hoàn thành.",
        description: "Giải chạy 10km gây quỹ hỗ trợ trẻ em, có điểm tiếp nước dọc đường.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 20,
        title: "Bóng Rổ 3x3 Tối Thứ Năm",
        sport: "bóng rổ",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Sân bóng rổ số 1",
        date: "10/12/2026",
        schedule: "Thứ 5, 18:30 - 20:30",
        costLabel: "Có phí (30k)",
        costAmount: 30000,
        badgeStyle: "badge-paid",
        level: "Trung b\u00ecnh",
        currentParticipants: 8,
        maxParticipants: 12,
        organizer: "Hoàng Nam (Cầu Giấy Basketball)",
        equipmentNote: "Phí 30.000đ/người gồm nước uống và áo bib chia đội.",
        description: "Chia đội thi đấu 3x3 theo thể thức loại trực tiếp, tinh thần fair-play.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 21,
        title: "Bóng Rổ Cho Người Mới",
        sport: "bóng rổ",
        park: "Công viên Nghĩa Đô",
        meetingPoint: "Sân bóng rổ khu Calisthenics",
        date: "13/12/2026",
        schedule: "Thứ 7, 08:00 - 10:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Ng\u01b0\u1eddi m\u1edbi",
        currentParticipants: 7,
        maxParticipants: 12,
        organizer: "Tuấn Kiệt (CLB Bóng Rổ Nghĩa Đô)",
        equipmentNote: "Mang giày thể thao có độ bám; bóng do nhóm chuẩn bị.",
        description: "Học dẫn bóng, chuyền bóng và ném rổ cơ bản qua các trò chơi nhỏ.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 22,
        title: "Bóng Rổ 5x5 Giao Hữu Chủ Nhật",
        sport: "bóng rổ",
        park: "Công viên Hòa Bình",
        meetingPoint: "Sân bóng rổ gần khu vui chơi",
        date: "06/12/2026",
        schedule: "Chủ Nhật, 16:00 - 18:00",
        costLabel: "Có phí (40k)",
        costAmount: 40000,
        badgeStyle: "badge-paid",
        level: "N\u00e2ng cao",
        currentParticipants: 18,
        maxParticipants: 20,
        organizer: "Quốc Bảo (Hòa Bình Hoops)",
        equipmentNote: "Phí 40.000đ/người; yêu cầu nắm vững luật 5x5.",
        description: "Giao hữu hai đội 5x5 toàn sân, thi đấu 4 hiệp 10 phút.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 23,
        title: "Yoga Chiều Cuối Tuần Bên Hồ",
        sport: "yoga",
        park: "Công viên Võ Thị Sáu",
        meetingPoint: "Bãi cỏ phía hồ trung tâm",
        date: "12/12/2026",
        schedule: "Thứ 7, 16:30 - 18:00",
        costLabel: "Có phí (60k)",
        costAmount: 60000,
        badgeStyle: "badge-paid",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 11,
        maxParticipants: 20,
        organizer: "Ngọc Mai (Yoga Xanh)",
        equipmentNote: "Mang thảm yoga và khăn nhỏ; phí 60.000đ/người.",
        description: "Chuỗi động tác nhẹ nhàng kết hợp thiền thở khi hoàng hôn bên hồ.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#ec4899",
        icon: "fa-spa"
    },
    {
        id: 24,
        title: "Yoga Phục Hồi Tối Thứ Ba",
        sport: "yoga",
        park: "Công viên Thống Nhất",
        meetingPoint: "Khu sân gạch gần cổng Đại Cồ Việt",
        date: "08/12/2026",
        schedule: "Thứ 3, 19:00 - 20:15",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Ng\u01b0\u1eddi m\u1edbi",
        currentParticipants: 9,
        maxParticipants: 15,
        organizer: "Bích Ngọc (Yoga Bảy Mẫu)",
        equipmentNote: "Mang thảm yoga; mặc đồ rộng thoải mái.",
        description: "Các tư thế giãn cơ và thở sâu giúp thư giãn sau ngày làm việc.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#ec4899",
        icon: "fa-spa"
    },
    {
        id: 25,
        title: "Đạp Xe Vòng Hồ Tây Sáng Chủ Nhật",
        sport: "đạp xe",
        park: "Công viên Yên Sở",
        meetingPoint: "Điểm cho thuê xe đạp tại cổng chính",
        date: "06/12/2026",
        schedule: "Chủ Nhật, 06:00 - 08:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 16,
        maxParticipants: 25,
        organizer: "Đức Mạnh (Hà Nội Cycling)",
        equipmentNote: "Xe đạp cá nhân hoặc thuê tại điểm cho thuê; đội mũ bảo hiểm.",
        description: "Đạp xe 25km tốc độ nhẹ, dừng nghỉ cà phê giữa chặng.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#0d9488",
        icon: "fa-bicycle"
    },
    {
        id: 26,
        title: "Đạp Xe Đêm Thứ Sáu",
        sport: "đạp xe",
        park: "Công viên Hòa Bình",
        meetingPoint: "Cổng chính đường Phạm Văn Đồng",
        date: "11/12/2026",
        schedule: "Thứ 6, 19:30 - 21:30",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "Trung b\u00ecnh",
        currentParticipants: 10,
        maxParticipants: 20,
        organizer: "Thành Công (Night Riders)",
        equipmentNote: "Bắt buộc có đèn trước, đèn sau và mũ bảo hiểm.",
        description: "Đạp xe đêm theo đoàn quanh các tuyến đường ven công viên, có xe hỗ trợ.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#0d9488",
        icon: "fa-bicycle"
    },
    {
        id: 27,
        title: "Bóng Đá Sân 7 Cuối Tuần",
        sport: "bóng đá",
        park: "Công viên Yên Sở",
        meetingPoint: "Sân cỏ nhân tạo khu thể thao",
        date: "13/12/2026",
        schedule: "Thứ 7, 17:00 - 19:00",
        costLabel: "Có phí (40k)",
        costAmount: 40000,
        badgeStyle: "badge-paid",
        level: "Trung b\u00ecnh",
        currentParticipants: 17,
        maxParticipants: 20,
        organizer: "Quốc Việt (FC Hòa Bình)",
        equipmentNote: "Phí 40.000đ/người gồm thuê sân và nước uống; mang giày đế bằng.",
        description: "Ghép đội thi đấu sân 7, xoay đội sau mỗi trận 25 phút.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#16a34a",
        icon: "fa-futbol"
    },
    {
        id: 28,
        title: "Pickleball Cho Người Mới Chiều Thứ Năm",
        sport: "pickleball",
        park: "Công viên Cầu Giấy",
        meetingPoint: "Khu sân đa năng cạnh sân bóng rổ số 1",
        date: "10/12/2026",
        schedule: "Thứ 5, 17:00 - 18:30",
        costLabel: "Có phí (40k)",
        costAmount: 40000,
        badgeStyle: "badge-paid",
        level: "Ng\u01b0\u1eddi m\u1edbi",
        currentParticipants: 8,
        maxParticipants: 12,
        organizer: "Hải Đăng (Pickleball Cầu Giấy)",
        equipmentNote: "Vợt cho mượn; phí 40.000đ/người gồm bóng và nước.",
        description: "Hướng dẫn luật và kỹ thuật cơ bản, chơi đôi luân phiên.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#06b6d4",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 29,
        title: "Aerobic Sáng Thứ Bảy",
        sport: "aerobic",
        park: "Công viên Thống Nhất",
        meetingPoint: "Quảng trường trung tâm công viên",
        date: "12/12/2026",
        schedule: "Thứ 7, 06:00 - 07:00",
        costLabel: "Miễn phí",
        costAmount: 0,
        badgeStyle: "",
        level: "M\u1ecdi tr\u00ecnh \u0111\u1ed9",
        currentParticipants: 25,
        maxParticipants: 40,
        organizer: "Thu Hương (Nhóm Aerobic Nghĩa Đô)",
        equipmentNote: "Mặc đồ thoải mái, mang khăn và nước uống.",
        description: "Bài aerobic nhịp nhanh theo nhạc, phù hợp mọi lứa tuổi.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        badgeColor: "#d946ef",
        icon: "fa-music"
    }
];

// Danh sách các công viên tại Hà Nội
const parksList = [
    {
        "slug": "thong-nhat",
        "ward": "Phường Hai Bà Trưng",
        "name": "Công viên Thống Nhất",
        "address": "354A đường Lê Duẩn, Phường Hai Bà Trưng, Hà Nội",
        "openHours": "05:00 - 22:00 hàng ngày",
        "areaSize": "Khoảng 50 ha (hồ Bảy Mẫu khoảng 28 ha)",
        "crowdLevel": "trung bình",
        "crowdLabel": "Trung bình",
        "distanceKm": 2.4,
        "rating": 4.8,
        "description": "Công viên lớn nhất trong nội đô, giáp các phố Trần Nhân Tông, Nguyễn Đình Chiểu, Đại Cồ Việt và Lê Duẩn. Giữa công viên là hồ Bảy Mẫu với đảo Thống Nhất và đảo Hòa Bình; đường ven hồ rợp cây là nơi đi bộ, chạy bộ quen thuộc. Vào cửa miễn phí.",
        "facilities": [
            "Đường dạo, chạy bộ ven hồ Bảy Mẫu",
            "Khoảng sân tập cầu lông, đá cầu và khu xà tập thể lực",
            "Đảo Thống Nhất với vườn hoa, không gian dã ngoại",
            "Khu vui chơi trẻ em và đạp vịt trên hồ",
            "Bãi gửi xe (có thu phí)"
        ],
        "image": "https://statics.vinpearl.com/cong-vien-thong-nhat-1_1688014222.jpg",
        "sports": [
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "cầu lông",
                "name": "Cầu lông",
                "icon": "fa-table-tennis-paddle-ball",
                "color": "#10b981"
            },
            {
                "key": "gym",
                "name": "Gym / Calisthenics",
                "icon": "fa-dumbbell",
                "color": "#8b5cf6"
            },
            {
                "key": "đá cầu",
                "name": "Đá cầu",
                "icon": "fa-feather",
                "color": "#f97316"
            }
        ]
    },
    {
        "slug": "cau-giay",
        "ward": "Phường Cầu Giấy",
        "name": "Công viên Cầu Giấy",
        "address": "Phố Thành Thái, Khu đô thị mới Cầu Giấy, Phường Cầu Giấy, Hà Nội",
        "openHours": "05:00 - 22:30 hàng ngày",
        "areaSize": "Khoảng 6.500 m²",
        "crowdLevel": "đông đúc",
        "crowdLabel": "Đông đúc",
        "distanceKm": 5.1,
        "rating": 4.7,
        "description": "Công viên trong khu đô thị mới Cầu Giấy, được cải tạo và mở lại năm 2025. Khuôn viên có hồ nước, cây xanh và ba khu chính: vui chơi trẻ em, tập thể dục thể thao và quảng trường. Buổi sáng và chiều tối rất đông người tập.",
        "facilities": [
            "Khu vui chơi trẻ em",
            "Khu tập thể dục, cầu lông, đá cầu",
            "Quảng trường cho aerobic, dân vũ, trượt patin",
            "Đường dạo quanh hồ và ghế đá"
        ],
        "image": "https://mia.vn/media/uploads/blog-du-lich/cong-vien-cau-giay-mot-trong-nhung-cong-vien-dep-nhat-long-thu-do-ha-noi-1639320557.jpg",
        "sports": [
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "cầu lông",
                "name": "Cầu lông",
                "icon": "fa-table-tennis-paddle-ball",
                "color": "#10b981"
            },
            {
                "key": "aerobic",
                "name": "Aerobic & Nhảy dân vũ",
                "icon": "fa-music",
                "color": "#d946ef"
            },
            {
                "key": "yoga",
                "name": "Yoga ngoài trời",
                "icon": "fa-spa",
                "color": "#ec4899"
            }
        ]
    },
    {
        "slug": "nghia-do",
        "ward": "Phường Nghĩa Đô",
        "name": "Công viên Nghĩa Đô",
        "address": "Đường Nguyễn Văn Huyên, Phường Nghĩa Đô, Hà Nội",
        "openHours": "05:00 - 22:00 hàng ngày",
        "areaSize": "Khoảng 4,2 ha",
        "crowdLevel": "thoáng đãng",
        "crowdLabel": "Thoáng đãng",
        "distanceKm": 6.3,
        "rating": 4.6,
        "description": "Công viên cây xanh nằm giữa phố Nguyễn Văn Huyên và Tô Hiệu, đối diện Bảo tàng Dân tộc học Việt Nam. Hồ điều hòa ở giữa cùng nhiều bóng cây tạo không gian đi bộ, tập dưỡng sinh mát mẻ.",
        "facilities": [
            "Đường dạo bộ quanh hồ điều hòa",
            "Sân lát gạch cho cầu lông, đá cầu, dưỡng sinh",
            "Khu vui chơi trẻ em",
            "Cổng chính đường Nguyễn Văn Huyên, cổng phụ đường Tô Hiệu"
        ],
        "image": "https://static.vinwonders.com/production/cong-vien-nghia-do-2.jpg",
        "sports": [
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "cầu lông",
                "name": "Cầu lông",
                "icon": "fa-table-tennis-paddle-ball",
                "color": "#10b981"
            },
            {
                "key": "gym",
                "name": "Gym / Calisthenics",
                "icon": "fa-dumbbell",
                "color": "#8b5cf6"
            },
            {
                "key": "đi bộ",
                "name": "Đi bộ nhanh",
                "icon": "fa-person-walking",
                "color": "#84cc16"
            }
        ]
    },
    {
        "slug": "hoa-binh",
        "ward": "Phường Xuân Đỉnh",
        "name": "Công viên Hòa Bình",
        "address": "Đường Phạm Văn Đồng, Phường Xuân Đỉnh, Hà Nội",
        "openHours": "05:30 - 21:30 hàng ngày",
        "areaSize": "Khoảng 20 ha (hồ điều hòa 5,4 ha)",
        "crowdLevel": "thoáng đãng",
        "crowdLabel": "Thoáng đãng",
        "distanceKm": 8.9,
        "rating": 4.5,
        "description": "Công viên khánh thành năm 2010 nhân 1.000 năm Thăng Long - Hà Nội. Điểm nhấn là tượng đài Hòa Bình cao khoảng 30 m, cổng chính tạo hình chim hạc và hồ điều hòa rộng. Đường nội bộ dài, thoáng, hợp chạy bộ và đạp xe.",
        "facilities": [
            "Đường nội bộ rộng cho chạy bộ, đạp xe",
            "Sân cầu lông, bóng rổ, tennis, bóng đá",
            "Quảng trường tượng đài Hòa Bình",
            "Khu vui chơi trẻ em",
            "Chòi nghỉ, nhà vệ sinh, bãi đỗ xe"
        ],
        "image": "https://static.vinwonders.com/production/cong-vien-hoa-binh-1.jpg",
        "sports": [
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "đạp xe",
                "name": "Đạp xe",
                "icon": "fa-bicycle",
                "color": "#0d9488"
            },
            {
                "key": "cầu lông",
                "name": "Cầu lông",
                "icon": "fa-table-tennis-paddle-ball",
                "color": "#10b981"
            },
            {
                "key": "bóng rổ",
                "name": "Bóng rổ",
                "icon": "fa-basketball",
                "color": "#d97706"
            }
        ]
    },
    {
        "slug": "yen-so",
        "ward": "Phường Yên Sở",
        "name": "Công viên Yên Sở",
        "address": "Khu vực đường Vành đai 3, gần nút giao Pháp Vân, Phường Yên Sở, Hà Nội",
        "openHours": "05:00 - 19:00 hàng ngày",
        "areaSize": "Khoảng 323 ha (tổng khuôn viên)",
        "crowdLevel": "trung bình",
        "crowdLabel": "Trung bình",
        "distanceKm": 7.5,
        "rating": 4.9,
        "description": "Công viên lớn ở cửa ngõ phía Nam thành phố, gồm hồ điều hòa, đồi cỏ và nhiều cây xanh. Không gian rộng phù hợp đạp xe, chạy bộ, cắm trại và hoạt động đội nhóm. Vào cổng miễn phí, gửi xe có thu phí.",
        "facilities": [
            "Cung đường chạy bộ, đạp xe ven hồ",
            "Bãi cỏ rộng cho cắm trại, yoga, hoạt động nhóm",
            "Cho thuê xe đạp, đạp vịt, chèo thuyền",
            "Bãi đỗ xe"
        ],
        "image": "https://mia.vn/media/uploads/blog-du-lich/trai-nghiem-thu-vi-cam-trai-tai-cong-vien-yen-so-1639941386.jpg",
        "sports": [
            {
                "key": "đạp xe",
                "name": "Đạp xe",
                "icon": "fa-bicycle",
                "color": "#0d9488"
            },
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "yoga",
                "name": "Yoga ngoài trời",
                "icon": "fa-spa",
                "color": "#ec4899"
            }
        ]
    },
    {
        "slug": "bach-thao",
        "ward": "Phường Ngọc Hà",
        "name": "Công viên Bách Thảo",
        "address": "Số 3 đường Hoàng Hoa Thám, Phường Ngọc Hà, Hà Nội",
        "openHours": "05:30 - 22:00 hàng ngày",
        "areaSize": "Khoảng 10 ha",
        "crowdLevel": "trung bình",
        "crowdLabel": "Trung bình",
        "distanceKm": 2.0,
        "rating": 4.7,
        "description": "Vườn thực vật lâu đời nhất Hà Nội, có từ thời Pháp thuộc, nằm phía sau Phủ Chủ tịch. Vườn có nhiều cây cổ thụ, hồ nước, núi Nùng và đền Núi Sưa; thích hợp đi bộ, chạy nhẹ và tập dưỡng sinh.",
        "facilities": [
            "Đường dạo một vòng khoảng 1,1 km, quanh co",
            "Bãi cỏ, ghế đá dưới tán cây",
            "Khoảng sân tập dưỡng sinh",
            "Bãi gửi xe cổng Hoàng Hoa Thám (có thu phí)"
        ],
        "image": "https://cdn.xanhsm.com/2024/12/8ee6051b-vuon-bach-thao.jpg",
        "sports": [
            {
                "key": "đi bộ",
                "name": "Đi bộ nhanh",
                "icon": "fa-person-walking",
                "color": "#84cc16"
            },
            {
                "key": "chạy bộ",
                "name": "Chạy bộ",
                "icon": "fa-person-running",
                "color": "#2563eb"
            },
            {
                "key": "yoga",
                "name": "Yoga ngoài trời",
                "icon": "fa-spa",
                "color": "#ec4899"
            }
        ]
    }
];

// Danh mục các môn thể thao (dùng để gắn môn vào công viên). Muốn thêm môn mới: thêm một dòng ở đây.
const sportCatalog = {
    "cầu lông":      { key: "cầu lông",      name: "Cầu lông",              icon: "fa-table-tennis-paddle-ball", color: "#10b981" },
    "chạy bộ":       { key: "chạy bộ",       name: "Chạy bộ",               icon: "fa-person-running",           color: "#2563eb" },
    "bóng rổ":       { key: "bóng rổ",       name: "Bóng rổ",               icon: "fa-basketball",               color: "#d97706" },
    "gym":           { key: "gym",           name: "Gym / Calisthenics",    icon: "fa-dumbbell",                 color: "#8b5cf6" },
    "đạp xe":        { key: "đạp xe",        name: "Đạp xe",                icon: "fa-bicycle",                  color: "#0d9488" },
    "yoga":          { key: "yoga",          name: "Yoga ngoài trời",       icon: "fa-spa",                      color: "#ec4899" },
    "bóng đá":       { key: "bóng đá",       name: "Bóng đá",               icon: "fa-futbol",                   color: "#16a34a" },
    "bóng chuyền":   { key: "bóng chuyền",   name: "Bóng chuyền",           icon: "fa-volleyball",               color: "#eab308" },
    "đá cầu":        { key: "đá cầu",        name: "Đá cầu",                icon: "fa-feather",                  color: "#f97316" },
    "bóng bàn":      { key: "bóng bàn",      name: "Bóng bàn",              icon: "fa-table-tennis-paddle-ball", color: "#ef4444" },
    "pickleball":    { key: "pickleball",    name: "Pickleball",            icon: "fa-table-tennis-paddle-ball", color: "#06b6d4" },
    "aerobic":       { key: "aerobic",       name: "Aerobic & Nhảy dân vũ", icon: "fa-music",                    color: "#d946ef" },
    "thái cực quyền":{ key: "thái cực quyền",name: "Thái cực quyền",        icon: "fa-yin-yang",                 color: "#94a3b8" },
    "đi bộ":         { key: "đi bộ",         name: "Đi bộ nhanh",           icon: "fa-person-walking",           color: "#84cc16" },
    "trượt patin":   { key: "trượt patin",   name: "Trượt patin",           icon: "fa-person-skating",           color: "#3b82f6" },
    "cờ tướng":      { key: "cờ tướng",      name: "Cờ tướng / Cờ vua",     icon: "fa-chess",                    color: "#a16207" }
};

// Các môn thể thao bổ sung cho từng công viên (ngoài các môn đã khai báo trong parksList)
const parkExtraSports = {
    "thong-nhat": ["đi bộ", "thái cực quyền", "đá cầu", "cờ tướng"],
    "cau-giay":   ["bóng đá", "bóng chuyền", "pickleball", "aerobic"],
    "nghia-do":   ["đá cầu", "aerobic", "thái cực quyền", "trượt patin"],
    "hoa-binh":   ["bóng đá", "bóng chuyền", "đi bộ", "trượt patin"],
    "yen-so":     ["bóng đá", "đi bộ", "thái cực quyền", "pickleball"]
};

parksList.forEach(function (park) {
    (parkExtraSports[park.slug] || []).forEach(function (sportKey) {
        const info = sportCatalog[sportKey];
        const alreadyHas = park.sports.some(function (sp) { return sp.key === sportKey; });
        if (info && !alreadyHas) {
            park.sports.push({ key: info.key, name: info.name, icon: info.icon, color: info.color });
        }
    });
});

// Danh sách các nhóm và câu lạc bộ thể thao
const groupsList = [
    {
        id: 1,
        name: "CLB Cầu Lông Thống Nhất",
        sport: "cầu lông",
        statusLabel: "Hoạt động công khai",
        badgeStyle: "",
        members: 35,
        park: "Công viên Thống Nhất",
        schedule: "Thứ 3, 5, 7 (17:30 - 19:30)",
        description: "Nhóm quy tụ những người yêu thích môn cầu lông, giao lưu định kỳ vào các buổi chiều tối trong tuần.",
        leader: "Minh Tuấn",
        founded: "03/2024",
        level: "Người mới – Trung bình",
        fee: "Miễn phí (đóng quỹ cầu tự nguyện)",
        meetingPoint: "Cổng Trần Nhân Tông - Khu sân cầu lông ven hồ Bảy Mẫu",
        highlights: [
            "Chia cặp đánh đôi theo trình độ, ai cũng có sân để chơi",
            "Có người hướng dẫn luật và kỹ thuật di chuyển cho người mới",
            "Giao lưu giao hữu với các CLB lân cận mỗi tháng một lần"
        ],
        rules: [
            "Đến đúng giờ, báo trước trong nhóm nếu vắng mặt",
            "Tôn trọng thành viên mới, không chê bai trình độ",
            "Tự giác dọn dẹp sân và giữ vệ sinh chung"
        ],
        memberPreview: ["Minh Tuấn", "Thu Hà", "Quang Huy", "Bảo Ngọc", "Đức Anh"],
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#10b981",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 2,
        name: "CLB Chạy Bộ Hoàng Thành",
        sport: "chạy bộ",
        statusLabel: "Hoạt động công khai",
        badgeStyle: "badge-blue",
        members: 120,
        park: "Công viên Nghĩa Đô",
        schedule: "Thứ 7 & CN (06:00 - 08:00)",
        description: "Chuyên tổ chức các buổi chạy dài vào cuối tuần, rèn luyện sức khỏe và chinh phục các giải chạy phong trào.",
        leader: "Lan Anh",
        founded: "09/2023",
        level: "Mọi trình độ",
        fee: "Miễn phí",
        meetingPoint: "Cổng chính đường Nguyễn Văn Huyên - Đài phun nước",
        highlights: [
            "Chia nhóm theo pace (5:30, 6:30) và nhóm đi bộ nhanh",
            "Khởi động chung đầu buổi và giãn cơ cuối buổi",
            "Cùng đăng ký các giải chạy phong trào trong năm"
        ],
        rules: [
            "Mang đủ nước uống và trang phục chạy bộ phù hợp",
            "Chạy sát nhóm pace đã chọn, không bỏ lại thành viên",
            "Báo ngay cho trưởng nhóm nếu thấy không khỏe khi chạy"
        ],
        memberPreview: ["Lan Anh", "Hoàng Long", "Mai Phương", "Tuấn Kiệt", "Thanh Vân"],
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#2563eb",
        icon: "fa-person-running"
    },
    {
        id: 3,
        name: "Cầu Giấy Basketball Group",
        sport: "bóng rổ",
        statusLabel: "Cần phê duyệt",
        badgeStyle: "badge-paid",
        members: 48,
        park: "Công viên Cầu Giấy",
        schedule: "Chiều Thứ 4 & CN (16:00 - 18:30)",
        description: "Giao lưu bóng rổ 3x3 và 5x5 vào các buổi chiều tối, rèn luyện kỹ thuật và thi đấu cọ xát.",
        leader: "Hoàng Nam",
        founded: "06/2024",
        level: "Trung bình – Nâng cao",
        fee: "50.000đ/buổi (nước uống, bóng, áo bib)",
        meetingPoint: "Sân bóng rổ số 2 - Gần khu vui chơi trẻ em",
        highlights: [
            "Chia đội cân bằng trình độ cho các trận 3x3 và 5x5 nửa sân",
            "Có buổi tập kỹ thuật cơ bản trước giờ thi đấu",
            "Tổ chức mini-tournament cuối mỗi tháng"
        ],
        rules: [
            "Nắm vững luật cơ bản, chơi fair-play, không va chạm nguy hiểm",
            "Nhóm cần phê duyệt: trưởng nhóm sẽ xem hồ sơ trước khi nhận",
            "Đóng phí đúng hạn để duy trì sân và dụng cụ"
        ],
        memberPreview: ["Hoàng Nam", "Gia Bảo", "Minh Khoa", "Việt Hùng", "Phúc An"],
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#d97706",
        icon: "fa-basketball"
    },
    {
        id: 4,
        name: "CLB Yoga Xanh Hồ Tuổi Trẻ",
        sport: "yoga",
        statusLabel: "Hoạt động công khai",
        badgeStyle: "",
        members: 62,
        park: "Công viên Võ Thị Sáu",
        schedule: "Thứ 3, 5 (06:00 - 07:15) & Thứ 7 (16:30)",
        description: "Cộng đồng yoga ngoài trời bên hồ, tập các chuỗi động tác nhẹ nhàng và thiền thở mỗi sáng.",
        leader: "Ngọc Mai",
        founded: "02/2024",
        level: "Người mới – Trung bình",
        fee: "Miễn phí (đóng quỹ thảm tự nguyện)",
        meetingPoint: "Bãi cỏ phía hồ trung tâm",
        highlights: [
            "Tập theo chuỗi động tác có người hướng dẫn",
            "Có buổi thiền thở cuối tuần",
            "Hỗ trợ cho mượn thảm với người mới"
        ],
        rules: [
            "Đến sớm 10 phút để trải thảm",
            "Giữ yên lặng trong giờ thiền",
            "Mang theo nước uống cá nhân"
        ],
        memberPreview: ["Ngọc Mai", "Bích Ngọc", "Thu Trang", "Mỹ Linh", "Hà My"],
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#ec4899",
        icon: "fa-spa"
    },
    {
        id: 5,
        name: "Hà Nội Cycling Club",
        sport: "đạp xe",
        statusLabel: "Cần phê duyệt",
        badgeStyle: "badge-paid",
        members: 85,
        park: "Công viên Yên Sở",
        schedule: "Thứ 7 & CN (06:00 - 08:30)",
        description: "CLB đạp xe đường trường, tổ chức các chuyến đi quanh hồ và các tuyến ngoại thành cuối tuần.",
        leader: "Đức Mạnh",
        founded: "09/2023",
        level: "Mọi trình độ",
        fee: "Miễn phí (tự túc xe và đồ bảo hộ)",
        meetingPoint: "Điểm cho thuê xe đạp tại cổng chính",
        highlights: [
            "Chia nhóm theo tốc độ trung bình",
            "Có xe hỗ trợ trên các tuyến dài",
            "Tổ chức chuyến đi xa mỗi tháng một lần"
        ],
        rules: [
            "Bắt buộc đội mũ bảo hiểm",
            "Đi đúng làn, giữ khoảng cách an toàn",
            "Nhóm cần phê duyệt trước khi tham gia"
        ],
        memberPreview: ["Đức Mạnh", "Thành Công", "Quang Vinh", "Hải Nam", "Tuấn Phong"],
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#0d9488",
        icon: "fa-bicycle"
    },
    {
        id: 6,
        name: "FC Hòa Bình Mini",
        sport: "bóng đá",
        statusLabel: "Cần phê duyệt",
        badgeStyle: "badge-paid",
        members: 44,
        park: "Công viên Yên Sở",
        schedule: "Thứ 7 (17:00 - 19:00)",
        description: "Nhóm bóng đá sân 7 giao hữu cuối tuần, ghép đội cân bằng trình độ và giao lưu với các đội bạn.",
        leader: "Quốc Việt",
        founded: "05/2024",
        level: "Trung bình",
        fee: "40.000đ/buổi (thuê sân, nước uống)",
        meetingPoint: "Sân cỏ nhân tạo khu thể thao",
        highlights: [
            "Ghép đội cân bằng trình độ mỗi buổi",
            "Giao hữu với CLB lân cận hàng tháng",
            "Có nhóm chat báo vắng trước buổi tập"
        ],
        rules: [
            "Mang giày đế bằng, bọc ống đồng",
            "Báo vắng trước ít nhất 3 giờ",
            "Không nói tục, tôn trọng trọng tài"
        ],
        memberPreview: ["Quốc Việt", "Văn Toàn", "Đức Chinh", "Tiến Dũng", "Công Phượng"],
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#16a34a",
        icon: "fa-futbol"
    },
    {
        id: 7,
        name: "Pickleball Cầu Giấy",
        sport: "pickleball",
        statusLabel: "Hoạt động công khai",
        badgeStyle: "",
        members: 38,
        park: "Công viên Cầu Giấy",
        schedule: "Thứ 5 (17:00 - 18:30) & CN (17:00 - 19:00)",
        description: "Cộng đồng pickleball thân thiện, hướng dẫn luật và kỹ thuật cho người mới, chơi đôi luân phiên.",
        leader: "Hải Đăng",
        founded: "01/2025",
        level: "Người mới – Trung bình",
        fee: "40.000đ/buổi (bóng, nước uống)",
        meetingPoint: "Khu sân đa năng cạnh sân bóng rổ số 1",
        highlights: [
            "Cho mượn vợt với người mới",
            "Chơi đôi luân phiên đổi cặp",
            "Mini-game cuối buổi"
        ],
        rules: [
            "Đến đúng giờ để chia sân",
            "Tôn trọng người mới, không chê trình độ",
            "Giữ gìn dụng cụ chung"
        ],
        memberPreview: ["Hải Đăng", "Minh Châu", "Anh Thư", "Bảo Long", "Gia Hân"],
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#06b6d4",
        icon: "fa-table-tennis-paddle-ball"
    },
    {
        id: 8,
        name: "Nhóm Aerobic Thống Nhất",
        sport: "aerobic",
        statusLabel: "Hoạt động công khai",
        badgeStyle: "",
        members: 27,
        park: "Công viên Thống Nhất",
        schedule: "Thứ 7 (06:00 - 07:00) & Thứ 3 (18:30 - 19:30)",
        description: "Nhóm aerobic và nhảy dân vũ theo nhạc, phù hợp mọi lứa tuổi, vừa tập vừa giao lưu.",
        leader: "Thu Hương",
        founded: "08/2024",
        level: "Mọi trình độ",
        fee: "Miễn phí",
        meetingPoint: "Quảng trường trung tâm công viên",
        highlights: [
            "Bài tập theo nhạc có người dẫn nhảy",
            "Phù hợp nhiều lứa tuổi",
            "Biểu diễn nhỏ vào các dịp lễ"
        ],
        rules: [
            "Mặc đồ thoải mái, mang khăn và nước",
            "Giữ âm lượng nhạc vừa phải",
            "Tôn trọng các nhóm tập khác trong công viên"
        ],
        memberPreview: ["Thu Hương", "Lan Phương", "Kim Oanh", "Thanh Hà", "Hồng Nhung"],
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=400",
        badgeColor: "#d946ef",
        icon: "fa-music"
    }
];

// Danh sách thông báo mẫu cho chuông thông báo trên Header
// category: reminder = nhắc lịch/mục tiêu, activity = hoạt động, group = nhóm, news = tin tức & cập nhật công viên (dùng cho Cài đặt thông báo ở trang Tài khoản)
const notificationsList = [
    {
        id: 1,
        category: "reminder",
        title: "Lịch tập cầu lông sắp diễn ra",
        message: "Hoạt động 'Cầu lông & Cộng Đồng' tại Công viên Thống Nhất bắt đầu lúc 18:00 hôm nay.",
        time: "10 phút trước",
        icon: "fa-table-tennis-paddle-ball",
        unread: true
    },
    {
        id: 2,
        category: "activity",
        title: "Xác nhận tham gia hoạt động",
        message: "Bạn đã đăng ký thành công 'CLB Chạy Bộ Hoàng Thành' tại Công viên Nghĩa Đô.",
        time: "1 giờ trước",
        icon: "fa-circle-check",
        unread: true
    },
    {
        id: 3,
        category: "group",
        title: "Thành viên mới trong CLB",
        message: "CLB Cầu Lông Thống Nhất vừa có thêm 2 thành viên mới tham gia giao lưu tuần này.",
        time: "3 giờ trước",
        icon: "fa-users",
        unread: false
    },
    {
        id: 4,
        category: "news",
        title: "Cập nhật sân bãi Công viên Cầu Giấy",
        message: "Khu sân bóng rổ số 2 đã hoàn tất bảo trì hệ thống đèn chiếu sáng buổi tối.",
        time: "Hôm qua",
        icon: "fa-tree",
        unread: false
    },
    {
        id: 5,
        category: "reminder",
        title: "Nhắc nhở mục tiêu tuần",
        message: "Bạn đã hoàn thành 2/3 buổi tập luyện thể thao ngoài trời trong tuần này!",
        time: "2 ngày trước",
        icon: "fa-medal",
        unread: false
    }
];


// Thông tin liên hệ & giới thiệu trang web (hiển thị ở Trang chủ + Footer). Sửa tại đây khi có thông tin thật.
const siteInfo = {
    email: "lienhe@sportpark.vn",
    phone: "0900 000 000",
    address: "Hà Nội, Việt Nam",
    workingHours: "08:00 - 17:30, Thứ 2 đến Thứ 6"
};

// Danh sách tin tức hiển thị ở Trang chủ (dữ liệu mẫu, thay bằng tin thật khi triển khai)
const newsList = [
    {
        id: 1,
        category: "Công viên",
        date: "20/11/2026",
        title: "Công viên Cầu Giấy hoàn tất bảo trì hệ thống đèn sân bóng rổ",
        summary: "Khu sân bóng rổ số 2 đã sáng đèn trở lại, thuận tiện cho các buổi tập sau giờ làm.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        content: [
            "Hệ thống đèn chiếu sáng tại khu sân bóng rổ số 2 của Công viên Cầu Giấy đã được bảo trì xong và đưa vào sử dụng trở lại.",
            "Nhờ đó, các nhóm tập luyện có thể sử dụng sân đến khoảng 22:00 mỗi ngày. Người chơi nên đến sớm vào giờ cao điểm cuối tuần để có sân.",
            "Bạn có thể xem các hoạt động bóng rổ đang mở đăng ký ở mục Hoạt Động."
        ]
    },
    {
        id: 2,
        category: "Sự kiện",
        date: "18/11/2026",
        title: "Chạy bộ cộng đồng cuối tuần tại công viên Nghĩa Đô",
        summary: "CLB Chạy Bộ Hoàng Thành mở thêm nhóm pace mới và nhóm đi bộ nhanh cho người mới.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        content: [
            "Buổi chạy cộng đồng vào sáng Thứ 7 và Chủ nhật tại công viên Nghĩa Đô tiếp tục chào đón thành viên mới.",
            "Các nhóm được chia theo tốc độ, có phần khởi động chung và giãn cơ cuối buổi. Người mới nên chọn nhóm đi bộ nhanh hoặc pace chậm để làm quen.",
            "Hãy mang theo bình nước cá nhân và trang phục thoáng khí."
        ]
    },
    {
        id: 3,
        category: "Sức khỏe",
        date: "15/11/2026",
        title: "5 lưu ý khởi động trước khi tập thể thao buổi sáng",
        summary: "Khởi động đúng cách giúp giảm nguy cơ chấn thương khi chạy bộ, đánh cầu lông hay tập calisthenics.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        content: [
            "Buổi sáng cơ thể còn cứng, vì vậy hãy dành 8–10 phút khởi động nhẹ trước khi vào tập chính.",
            "Bắt đầu bằng đi bộ nhanh hoặc chạy chậm, sau đó xoay các khớp cổ, vai, hông, gối và cổ chân. Tăng dần cường độ thay vì vào tập nặng ngay.",
            "Uống đủ nước và dừng tập nếu thấy đau bất thường. Với người có bệnh nền, nên hỏi ý kiến bác sĩ trước khi tập."
        ]
    },
    {
        id: 4,
        category: "Hướng dẫn",
        date: "12/11/2026",
        title: "Cách tạo nhóm và hoạt động trên SportPark",
        summary: "Chỉ với vài bước, bạn có thể lập câu lạc bộ riêng và đăng lịch tập để mọi người cùng tham gia.",
        image: "https://baomoi-photo-fbcrawler.bmcdn.me/w1200_r3x2/2025_04_18_294_52008334/3cca165f4c11a54ffc00.jpg",
        content: [
            "Vào mục Nhóm hoặc Hoạt Động, chọn tab Quản lý rồi bấm nút tạo mới.",
            "Điền tên, môn thể thao, công viên, lịch sinh hoạt và mô tả. Bạn có thể chọn chế độ công khai hoặc cần phê duyệt đối với nhóm.",
            "Sau khi tạo, nhóm/hoạt động sẽ xuất hiện trong danh sách để mọi người tìm thấy và đăng ký."
        ]
    },
    {
        id: 5,
        category: "Sự kiện",
        date: "21/11/2026",
        title: "Lịch hoạt động tuần 23–29/11 tại các công viên",
        summary: "Tổng hợp các buổi tập, giao lưu và chạy bộ cộng đồng sắp diễn ra trong tuần tới.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        content: [
            "Tuần này có nhiều hoạt động mới ở các công viên: bóng đá mini, đá cầu, aerobic, yoga, đạp xe và pickleball.",
            "Bạn có thể lọc theo môn, công viên, chi phí, ngày giờ và số lượng người ở trang Hoạt Động để chọn buổi phù hợp.",
            "Một số hoạt động có số chỗ giới hạn nên hãy đăng ký sớm."
        ]
    },
    {
        id: 6,
        category: "Sức khỏe",
        date: "10/11/2026",
        title: "Chọn giày chạy bộ phù hợp cho người mới bắt đầu",
        summary: "Vài tiêu chí đơn giản giúp bạn chọn đôi giày vừa chân, êm và hạn chế chấn thương.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        content: [
            "Hãy thử giày vào buổi chiều khi bàn chân hơi nở, chừa khoảng một đốt ngón tay ở mũi giày.",
            "Ưu tiên giày có đế êm, ôm gót và thoáng khí. Không cần chọn giày quá đắt tiền khi mới tập.",
            "Thay giày sau khoảng 600–800 km chạy hoặc khi đế mòn rõ rệt."
        ]
    },
    {
        id: 7,
        category: "Hướng dẫn",
        date: "08/11/2026",
        title: "Quy tắc ứng xử khi tập thể thao chung ở công viên",
        summary: "Một vài lưu ý nhỏ giúp mọi người cùng tập luyện thoải mái và giữ công viên sạch đẹp.",
        image: "https://baomoi-photo-fbcrawler.bmcdn.me/w1200_r3x2/2025_04_18_294_52008334/3cca165f4c11a54ffc00.jpg",
        content: [
            "Công viên là không gian chung, vì vậy hãy nhường lối cho người đi bộ và chú ý khi chạy hoặc đạp xe đông người.",
            "Giữ vệ sinh, mang rác về hoặc bỏ đúng nơi quy định, và hạn chế mở nhạc quá lớn.",
            "Tuân thủ nội quy của từng công viên và hướng dẫn của ban quản lý."
        ]
    },
    {
        id: 8,
        category: "Công viên",
        date: "05/11/2026",
        title: "Gợi ý cung đường đạp xe ven hồ ở công viên Yên Sở",
        summary: "Không gian rộng, ít khói bụi và có điểm cho thuê xe ngay tại cổng chính.",
        image: "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600",
        content: [
            "Công viên Yên Sở có các tuyến đường ven hồ phù hợp cho cả người mới đạp xe lẫn người muốn tập đường dài.",
            "Bạn nên đi vào sáng sớm hoặc chiều muộn để tránh nắng, mang đủ nước và đội mũ bảo hiểm.",
            "Xem các hoạt động đạp xe đang mở ở trang Hoạt Động."
        ]
    },
    {
        id: 9,
        category: "Sức khỏe",
        date: "02/11/2026",
        title: "Ăn gì trước và sau buổi tập ngoài trời?",
        summary: "Những gợi ý ăn uống nhẹ nhàng giúp bạn đủ năng lượng và phục hồi nhanh hơn.",
        image: "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600",
        content: [
            "Trước buổi tập khoảng 1–2 giờ, nên ăn nhẹ với tinh bột dễ tiêu như chuối, bánh mì hoặc yến mạch.",
            "Sau buổi tập, bổ sung nước và thực phẩm giàu đạm kết hợp tinh bột để phục hồi cơ bắp.",
            "Nhu cầu dinh dưỡng khác nhau ở mỗi người; nếu có vấn đề sức khỏe hãy hỏi ý kiến chuyên gia."
        ]
    },
    {
        id: 10,
        category: "Thông báo",
        date: "30/10/2026",
        title: "SportPark ra mắt bản đồ và bộ lọc thông minh",
        summary: "Tìm địa điểm tập theo môn, chi phí, ngày giờ, trình độ và số người chỉ với vài thao tác.",
        image: "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&q=80&w=600",
        content: [
            "Trang Bản Đồ nay phủ toàn màn hình, kèm thanh bộ lọc bên trái có thể đóng mở khi cần.",
            "Bộ lọc gồm môn thể thao, địa điểm, chi phí, ngày và khung giờ, trình độ và số lượng người.",
            "Chúng tôi sẽ tiếp tục bổ sung thêm công viên và môn thể thao mới."
        ]
    }
];


// Nhật ký hoạt động của người dùng, dùng để vẽ biểu đồ thống kê ở trang Tài khoản (dữ liệu mẫu).
// daysAgo = cách hôm nay bao nhiêu ngày; joined = số hoạt động đã tham gia; created = số hoạt động đã tạo trong ngày đó.
// Khi có backend, thay bằng dữ liệu thật dạng { date: "yyyy-mm-dd", joined, created }.
const activityLog = [
    { daysAgo: 8,   joined: 1, created: 0 },
    { daysAgo: 15,  joined: 2, created: 0 },
    { daysAgo: 22,  joined: 1, created: 1 },
    { daysAgo: 31,  joined: 1, created: 0 },
    { daysAgo: 44,  joined: 1, created: 0 },
    { daysAgo: 67,  joined: 2, created: 1 },
    { daysAgo: 95,  joined: 1, created: 0 },
    { daysAgo: 118, joined: 1, created: 0 },
    { daysAgo: 150, joined: 1, created: 1 },
    { daysAgo: 201, joined: 1, created: 0 }
];

// Lịch sử các hoạt động người dùng đã từng tham gia (dữ liệu mẫu, hiển thị ở mục "Hoạt động đã tham gia" trang Tài khoản).
// daysAgo = cách hôm nay bao nhiêu ngày; số lượng mỗi ngày khớp với activityLog phía trên.
// Khi có backend, thay bằng dữ liệu thật dạng { activityId, title, sport, park, date: "yyyy-mm-dd", costLabel }.
const joinedActivityHistory = [
    { daysAgo: 8,   activityId: 15, title: "Cầu Lông Tối Thứ Sáu",                    sport: "cầu lông",   park: "Công viên Thống Nhất", costLabel: "Miễn phí" },
    { daysAgo: 15,  activityId: 16, title: "Chạy Bộ 5km Quanh Hồ Tây Công Viên",      sport: "chạy bộ",    park: "Công viên Nghĩa Đô",   costLabel: "Miễn phí" },
    { daysAgo: 15,  activityId: 23, title: "Yoga Chiều Cuối Tuần Bên Hồ",             sport: "yoga",       park: "Công viên Võ Thị Sáu",   costLabel: "Có phí (60k)" },
    { daysAgo: 22,  activityId: 8,  title: "Pickleball Giao Lưu Cuối Tuần",           sport: "pickleball", park: "Công viên Cầu Giấy",   costLabel: "Có phí (40k)" },
    { daysAgo: 31,  activityId: 20, title: "Bóng Rổ 3x3 Tối Thứ Năm",                 sport: "bóng rổ",    park: "Công viên Cầu Giấy",   costLabel: "Có phí (30k)" },
    { daysAgo: 44,  activityId: 9,  title: "Đạp Xe Cuối Tuần Quanh Hồ Yên Sở",        sport: "đạp xe",     park: "Công viên Yên Sở",     costLabel: "Miễn phí" },
    { daysAgo: 67,  activityId: 4,  title: "Bóng Đá Mini Giao Hữu",                   sport: "bóng đá",    park: "Công viên Hòa Bình",   costLabel: "Có phí (30k)" },
    { daysAgo: 67,  activityId: 1,  title: "Cầu lông & Cộng Đồng",                    sport: "cầu lông",   park: "Công viên Thống Nhất", costLabel: "Miễn phí" },
    { daysAgo: 95,  activityId: 29, title: "Aerobic Sáng Thứ Bảy",                    sport: "aerobic",    park: "Công viên Thống Nhất", costLabel: "Miễn phí" },
    { daysAgo: 118, activityId: 2,  title: "CLB Chạy Bộ Hoàng Thành",                 sport: "chạy bộ",    park: "Công viên Nghĩa Đô",   costLabel: "Miễn phí" },
    { daysAgo: 150, activityId: 7,  title: "Thái Cực Quyền Dưỡng Sinh",               sport: "thái cực quyền", park: "Công viên Bách Thảo", costLabel: "Miễn phí" },
    { daysAgo: 201, activityId: 19, title: "Giải Chạy Gây Quỹ 10km",                  sport: "chạy bộ",    park: "Công viên Hòa Bình",   costLabel: "Có phí (50k)" }
];

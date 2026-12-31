#!/usr/bin/env node
/*
 * Sinh file dữ liệu mẫu cho môi trường dev từ dữ liệu của frontend (frontend/js/data.js).
 *
 *   node tools/generate-seed.js [đường-dẫn-data.js] [đường-dẫn-output.sql]
 *
 * Mặc định:  <repo>/frontend/js/data.js  ->  src/main/resources/db/seed/dev-seed.sql
 * (giả định thư mục backend nằm ngay trong repo SportPark: SportPark/backend)
 *
 * Chỉ dùng cho DEV. Mọi tài khoản mẫu đều có mật khẩu đã biết:
 *   - admin@sportpark.vn  / admin123
 *   - các tài khoản còn lại / 123456
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const DATA_JS = process.argv[2] || path.resolve(__dirname, '..', '..', 'frontend', 'js', 'data.js');
const OUT_SQL = process.argv[3] || path.resolve(__dirname, '..', 'src', 'main', 'resources', 'db', 'seed', 'dev-seed.sql');

// BCrypt (cost 12) của "123456" và "admin123" — chỉ dùng cho dev
const HASH_USER = '$2b$12$jw/tRr2C3ScExHbQG4Pbx.V/1Sg0o7TZcO1YqQwZPlWUwESavlryq';
const HASH_ADMIN = '$2b$12$Onv5KvubrFhqTxcouS6V7epwIbNm7toD/GMPYwHSCG/eHcrjbvBny';

// ---------- Nạp data.js ----------
const code = fs.readFileSync(DATA_JS, 'utf8') +
    '\n;({ sportCatalog, parksList, sportLocations, activitiesList, groupsList, notificationsList, newsList })';
const store = {};
const D = vm.runInNewContext(code, {
    localStorage: {
        getItem: function (k) { return store[k] === undefined ? null : store[k]; },
        setItem: function (k, v) { store[k] = String(v); },
        removeItem: function (k) { delete store[k]; }
    }
});

// ---------- Tiện ích ----------
const q = function (s) { return s === null || s === undefined ? 'NULL' : "'" + String(s).replace(/'/g, "''") + "'"; };
const num = function (v) { return v === null || v === undefined ? 'NULL' : String(v); };
const bool = function (b) { return b ? 'TRUE' : 'FALSE'; };
const slug = function (s) {
    return s.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D')
        .toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
};
const isoDate = function (dmy) {
    const p = dmy.split('/');
    return p[2] + '-' + p[1].padStart(2, '0') + '-' + p[0].padStart(2, '0');
};
const hhmm = function (t) { return t.padStart(5, '0'); };
const TZ = 'Asia/Ho_Chi_Minh';
const tsAbs = function (dmy, hm) { return "'" + isoDate(dmy) + ' ' + hhmm(hm) + ":00+07'"; };
// Thời điểm tương đối so với "hôm nay" (giờ Việt Nam), để tab "7 ngày tới" luôn có dữ liệu khi chạy dev
const tsRel = function (offsetDays, hm) {
    return "(((NOW() AT TIME ZONE '" + TZ + "')::date + " + offsetDays + ") + TIME '" + hhmm(hm) + "') AT TIME ZONE '" + TZ + "'";
};
const ago = function (amount, unit) { return "NOW() - INTERVAL '" + amount + ' ' + unit + "'"; };
const timeRange = function (text) {
    const m = /(\d{1,2}:\d{2})\s*-\s*(\d{1,2}:\d{2})/.exec(text);
    if (!m) { throw new Error('Không đọc được khung giờ: ' + text); }
    return { start: m[1], end: m[2] };
};
const LEVEL = { 'Người mới': 'BEGINNER', 'Mọi trình độ': 'ALL_LEVELS', 'Trung bình': 'INTERMEDIATE', 'Nâng cao': 'ADVANCED' };
const CROWD = { 'thoáng đãng': 'QUIET', 'trung bình': 'MODERATE', 'đông đúc': 'CROWDED' };

function insert(table, columns, rows, chunk) {
    const out = [];
    const size = chunk || 100;
    for (let i = 0; i < rows.length; i += size) {
        out.push('INSERT INTO ' + table + ' (' + columns.join(', ') + ') VALUES\n    ' +
            rows.slice(i, i + size).map(function (r) { return '(' + r.join(', ') + ')'; }).join(',\n    ') + ';');
    }
    return out.join('\n');
}

// ---------- Dữ liệu mẫu bổ sung (lấy từ activity.html / group.html) ----------
const EXTRA_ACTIVITY = {
    id: 30, title: 'Giao lưu cầu lông chiều Thứ 3', sport: 'cầu lông', park: 'Công viên Thống Nhất',
    meetingPoint: 'Sân cầu lông số 2 - Ven hồ Bảy Mẫu', date: '24/11/2026', schedule: 'Thứ 3, 17:30 - 19:30',
    level: 'Người mới', maxParticipants: 10,
    description: 'Buổi đánh cầu lông giao lưu sau giờ học, chào đón tất cả các bạn mới tập.',
    image: 'https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&q=80&w=600',
    members: [['Nguyễn Minh Anh', 'Người mới'], ['Trần Quốc Bảo', 'Trung bình'], ['Lê Thu Hà', 'Người mới'],
        ['Phạm Gia Huy', 'Trung bình'], ['Đỗ Khánh Linh', 'Người mới'], ['Vũ Hoàng Nam', 'Nâng cao'], ['Bùi Ngọc Mai', 'Trung bình']],
    requests: [['Hoàng Đức Thịnh', 'Người mới'], ['Ngô Thanh Tâm', 'Nâng cao'], ['Đặng Hải Yến', 'Trung bình']]
};
const EXTRA_GROUP = {
    id: 9, name: 'Nhóm Chạy Bộ Sáng Cuối Tuần', sport: 'chạy bộ', park: 'Công viên Thống Nhất', policy: 'APPROVAL',
    schedule: 'Thứ 7 & CN (06:00 - 07:30)', maxMembers: 30,
    description: 'Nhóm chạy bộ nhẹ nhàng quanh hồ Bảy Mẫu vào sáng cuối tuần, phù hợp cho sinh viên và người đi làm.',
    image: 'https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=400',
    members: [['Vũ Hoàng Nam', 'Nâng cao', 'DEPUTY'], ['Bùi Ngọc Mai', 'Trung bình', 'DEPUTY'], ['Nguyễn Minh Anh', 'Người mới', 'MEMBER'],
        ['Trần Quốc Bảo', 'Trung bình', 'MEMBER'], ['Lê Thu Hà', 'Người mới', 'MEMBER'], ['Phạm Gia Huy', 'Trung bình', 'MEMBER'],
        ['Đỗ Khánh Linh', 'Người mới', 'MEMBER'], ['Đinh Tuấn Kiệt', 'Nâng cao', 'MEMBER'], ['Lý Bảo Châu', 'Trung bình', 'MEMBER'],
        ['Trịnh Văn Long', 'Trung bình', 'MEMBER'], ['Phan Thảo Nhi', 'Người mới', 'MEMBER'], ['Mai Anh Tuấn', 'Nâng cao', 'MEMBER'],
        ['Cao Thị Hồng', 'Trung bình', 'MEMBER']],
    requests: [['Hoàng Đức Thịnh', 'Người mới'], ['Ngô Thanh Tâm', 'Nâng cao'], ['Đặng Hải Yến', 'Trung bình'], ['Kiều Minh Quân', 'Người mới']],
    announcements: [
        { title: 'Nội quy buổi chạy', body: 'Có mặt trước giờ chạy 10 phút, khởi động chung, mang theo nước và không bỏ rác tại công viên.', pinned: true, ago: [3, 'days'] },
        { title: 'Đổi điểm tập trung Chủ nhật này', body: 'Điểm tập trung chuyển sang cổng phía hồ Bảy Mẫu do sân chính đang sửa.', pinned: false, ago: [1, 'day'] }
    ],
    activities: [
        { id: 31, title: 'Chạy bộ sáng quanh hồ Bảy Mẫu', offset: 1, time: '06:00 - 07:30', current: 9, max: 20, description: 'Chạy nhẹ 5-6km quanh hồ, tốc độ thoải mái, phù hợp mọi trình độ.' },
        { id: 32, title: 'Chạy tempo & giãn cơ tập thể', offset: 3, time: '17:30 - 19:00', current: 6, max: 15, description: 'Bài tempo 30 phút xen kẽ giãn cơ tập thể sau buổi chạy.' },
        { id: 33, title: 'Giải chạy giao hữu 5km', offset: 6, time: '06:00 - 08:00', current: 12, max: 30, description: 'Giải chạy giao hữu 5km nội bộ, có tính giờ và quà lưu niệm.' },
        { id: 34, title: 'Buổi chạy dài cuối tháng', offset: 12, time: '05:45 - 08:00', current: 3, max: 20, description: 'Chạy dài 12-15km, có điểm tiếp nước dọc đường.' }
    ]
};

// ---------- Người dùng ----------
const users = []; // { id, name, email, level, role, status, created, hash }
const byName = new Map();
const emails = new Set();
function addUser(u) {
    if (emails.has(u.email)) { throw new Error('Trùng email: ' + u.email); }
    emails.add(u.email);
    users.push(u);
    byName.set(u.name, u);
    return u;
}
[
    [1, 'Hào Chu Văn', 'haochuvan@example.com', 'USER', 'ACTIVE', '01/09/2026'],
    [2, 'Quản trị viên', 'admin@sportpark.vn', 'ADMIN', 'ACTIVE', '01/08/2026'],
    [3, 'Minh Tuấn', 'minhtuan@example.com', 'USER', 'ACTIVE', '12/09/2026'],
    [4, 'Thu Hà', 'thuha@example.com', 'USER', 'ACTIVE', '20/09/2026'],
    [5, 'Quang Huy', 'quanghuy@example.com', 'USER', 'ACTIVE', '02/10/2026'],
    [6, 'Bảo Ngọc', 'baongoc@example.com', 'USER', 'LOCKED', '15/10/2026'],
    [7, 'Đức Anh', 'ducanh@example.com', 'USER', 'ACTIVE', '28/10/2026']
].forEach(function (r) {
    addUser({ id: r[0], name: r[1], email: r[2], role: r[3], status: r[4], created: isoDate(r[5]), level: null,
        hash: r[3] === 'ADMIN' ? HASH_ADMIN : HASH_USER });
});
let nextUserId = 8;
function getUser(name, levelVi) {
    let u = byName.get(name);
    if (!u) {
        u = addUser({ id: nextUserId++, name: name, email: slug(name).replace(/-/g, '') + '@example.com',
            role: 'USER', status: 'ACTIVE', created: null, level: null, hash: HASH_USER });
    }
    if (levelVi && !u.level) { u.level = LEVEL[levelVi]; }
    return u;
}
const USER1 = byName.get('Hào Chu Văn');
// Hồ sơ mẫu của tài khoản demo (lấy từ defaultProfile trong account.html)
USER1.profile = {
    phone: '0912 345 678', birthDate: '2000-01-01', address: 'Cầu Giấy, Hà Nội', favoriteSport: 'cầu lông',
    bio: 'Đam mê cầu lông và chạy bộ tại các công viên khu vực Hà Nội. Mong muốn kết nối cộng đồng thể thao lành mạnh.'
};
const ADMIN = byName.get('Quản trị viên');

// ---------- Môn thể thao ----------
const sportList = Object.keys(D.sportCatalog).map(function (k, i) { return Object.assign({ id: i + 1 }, D.sportCatalog[k]); });
const sportId = {};
sportList.forEach(function (s) { sportId[s.key] = s.id; });

// ---------- Công viên ----------
const parkCoords = {};
D.sportLocations.forEach(function (l) { if (!parkCoords[l.park]) { parkCoords[l.park] = [l.lat, l.lng]; } });
const parks = D.parksList.map(function (p, i) {
    const short = p.name.replace(/^Công viên\s+/, '');
    const c = parkCoords[short] || (p.slug === 'bach-thao' ? [21.0405, 105.8335] : [null, null]);
    return { id: i + 1, slug: p.slug, name: p.name, ward: p.ward, address: p.address, openHours: p.openHours,
        areaSize: p.areaSize, crowd: CROWD[p.crowdLevel], rating: p.rating, description: p.description, image: p.image,
        lat: c[0], lng: c[1], status: 'VISIBLE', facilities: p.facilities, sports: p.sports.map(function (s) { return s.key; }) };
});
const parkId = {};
parks.forEach(function (p) { parkId[p.name] = p.id; });
// Công viên chỉ xuất hiện trong hoạt động/nhóm mà không có trong parksList: tạo bản ghi tối thiểu, ẩn khỏi danh sách công khai
const referencedParks = new Set();
D.activitiesList.forEach(function (a) { referencedParks.add(a.park); });
D.groupsList.forEach(function (g) { referencedParks.add(g.park); });
referencedParks.forEach(function (name) {
    if (!parkId[name]) {
        const p = Object.assign({ id: parks.length + 1, slug: slug(name.replace(/^Công viên\s+/, '')), name: name, status: 'HIDDEN', facilities: [], sports: [] },
            name === 'Công viên Võ Thị Sáu' ? {"slug": "tuoi-tre", "ward": "Phường Bạch Mai", "address": "Phố Võ Thị Sáu, Phường Bạch Mai, Hà Nội", "openHours": "05:00 - 22:00 hàng ngày", "areaSize": "Khoảng 26 ha (theo quy hoạch)", "crowd": "MODERATE", "description": "Tên cũ là Công viên Tuổi trẻ Thủ đô, đổi tên tháng 8/2025. Công viên đã được chỉnh trang, có Nhà tưởng niệm Anh hùng Võ Thị Sáu; quy hoạch chi tiết đang được điều chỉnh.", "lat": 21.0035, "lng": 105.8535, "facilities": ["Đường dạo và không gian cây xanh", "Nhà tưởng niệm Anh hùng Võ Thị Sáu"], "sports": ["đi bộ", "chạy bộ"]} : {});
        parks.push(p);
        parkId[name] = p.id;
    }
});

// ---------- Nhóm ----------
const groups = D.groupsList.map(function (g) {
    return { id: g.id, name: g.name, sport: g.sport, parkName: g.park, leader: g.leader, policy: g.statusLabel === 'Cần phê duyệt' ? 'APPROVAL' : 'OPEN',
        schedule: g.schedule, description: g.description, level: g.level, fee: g.fee, meetingPoint: g.meetingPoint,
        founded: g.founded ? '01/' + g.founded : null, image: g.image, highlights: g.highlights, rules: g.rules,
        preview: g.memberPreview, members: g.members };
});

// ---------- Hoạt động ----------
function parseOrganizer(text) {
    const m = /^(.*?)\s*\((.*)\)$/.exec(text);
    return m ? { person: m[1], label: m[2] } : { person: null, label: text };
}
const activities = D.activitiesList.map(function (a) {
    const org = parseOrganizer(a.organizer);
    const t = timeRange(a.schedule);
    return { id: a.id, title: a.title, sport: a.sport, parkName: a.park, organizer: org.person ? getUser(org.person) : ADMIN, label: org.label,
        groupId: null, meetingPoint: a.meetingPoint, start: tsAbs(a.date, t.start), end: tsAbs(a.date, t.end), schedule: a.schedule,
        cost: a.costAmount, level: LEVEL[a.level], max: a.maxParticipants, current: a.currentParticipants, equipment: a.equipmentNote,
        description: a.description, image: a.image, known: [], pending: [] };
});
// Hoạt động do người dùng 1 tạo (mẫu)
(function () {
    const e = EXTRA_ACTIVITY;
    const t = timeRange(e.schedule);
    const known = e.members.map(function (m) { return getUser(m[0], m[1]); });
    const pending = e.requests.map(function (m) { return getUser(m[0], m[1]); });
    activities.push({ id: e.id, title: e.title, sport: e.sport, parkName: e.park, organizer: USER1, label: null, groupId: null,
        meetingPoint: e.meetingPoint, start: tsAbs(e.date, t.start), end: tsAbs(e.date, t.end), schedule: e.schedule, cost: 0,
        level: LEVEL[e.level], max: e.maxParticipants, current: 1 + known.length, equipment: null, description: e.description,
        image: e.image, known: known, pending: pending });
})();
// Nhóm do người dùng 1 tạo (mẫu) + hoạt động của nhóm
const extraGroupMembers = [];
(function () {
    const e = EXTRA_GROUP;
    groups.push({ id: e.id, name: e.name, sport: e.sport, parkName: e.park, leader: 'Hào Chu Văn', policy: e.policy, schedule: e.schedule,
        description: e.description, level: null, fee: null, meetingPoint: null, founded: null, image: e.image, highlights: [], rules: [],
        preview: [], members: 1 + e.members.length, maxMembers: e.maxMembers, extra: true });
    e.members.forEach(function (m) { extraGroupMembers.push({ user: getUser(m[0], m[1]), role: m[2], status: 'ACTIVE' }); });
    e.requests.forEach(function (m) { extraGroupMembers.push({ user: getUser(m[0], m[1]), role: 'MEMBER', status: 'PENDING' }); });
    e.activities.forEach(function (a) {
        const t = timeRange(a.time);
        activities.push({ id: a.id, title: a.title, sport: e.sport, parkName: e.park, organizer: USER1, label: null, groupId: e.id,
            meetingPoint: e.park, start: tsRel(a.offset, t.start), end: tsRel(a.offset, t.end), schedule: null, cost: 0, level: 'ALL_LEVELS',
            max: a.max, current: a.current, equipment: null, description: a.description, image: null, known: [], pending: [] });
    });
})();

// Gắn người dùng cho nhóm (trưởng nhóm + thành viên xem trước)
groups.forEach(function (g) {
    g.leaderUser = getUser(g.leader);
    g.known = [];
    (g.preview || []).forEach(function (name) {
        const u = getUser(name);
        if (u.id !== g.leaderUser.id) { g.known.push(u); }
    });
    if (g.id === 1 && g.known.every(function (u) { return u.id !== USER1.id; })) { g.known.push(USER1); } // người dùng 1 đã tham gia nhóm 1
});

// ---------- Người dùng "thành viên mẫu" để số lượng khớp với bản prototype ----------
let fillerNeeded = 0;
activities.forEach(function (a) {
    const base = new Set([a.organizer.id]);
    a.known.forEach(function (u) { base.add(u.id); });
    if (a.id === 2) { base.add(USER1.id); }
    a.baseIds = Array.from(base);
    a.fill = Math.max(0, a.current - base.size);
    fillerNeeded = Math.max(fillerNeeded, a.fill);
});
groups.forEach(function (g) {
    const base = new Set([g.leaderUser.id]);
    g.known.forEach(function (u) { base.add(u.id); });
    if (g.extra) { extraGroupMembers.forEach(function (m) { if (m.status === 'ACTIVE') { base.add(m.user.id); } }); }
    g.baseCount = base.size;
    g.fill = Math.max(0, g.members - base.size);
    fillerNeeded = Math.max(fillerNeeded, g.fill);
});
const fillers = [];
for (let i = 1; i <= fillerNeeded; i++) {
    const tag = String(i).padStart(3, '0');
    fillers.push(addUser({ id: nextUserId++, name: 'Thành viên mẫu ' + tag, email: 'member' + tag + '@sportpark.test',
        role: 'USER', status: 'ACTIVE', created: null, level: null, hash: HASH_USER }));
}
function pickFillers(count, salt) {
    const out = [];
    for (let j = 0; j < count; j++) { out.push(fillers[(salt * 7 + j) % fillers.length]); }
    return out;
}

// ---------- Ghi SQL ----------
const sql = [];
sql.push('-- DỮ LIỆU MẪU CHO DEV — được sinh tự động bởi tools/generate-seed.js từ src/js/data.js. KHÔNG chỉnh tay.');
sql.push('-- Chỉ nạp khi bật profile "dev" (sportpark.seed.enabled=true) và bảng users đang trống.');
sql.push('-- Tài khoản: admin@sportpark.vn / admin123, haochuvan@example.com và các tài khoản khác / 123456.\n');

// users được chèn sau khi đã biết id của các môn (favorite_sport_id tham chiếu bảng sports nên sports phải được chèn trước)
const usersSql = insert('users', ['id', 'email', 'password_hash', 'full_name', 'skill_level', 'role', 'status', 'created_at',
    'phone', 'birth_date', 'address', 'bio', 'favorite_sport_id'],
    users.map(function (u) {
        const pr = u.profile || {};
        return [u.id, q(u.email), q(u.hash), q(u.name), q(u.level), q(u.role), q(u.status), u.created ? q(u.created + ' 00:00:00+07') : 'NOW()',
            q(pr.phone), pr.birthDate ? q(pr.birthDate) : 'NULL', q(pr.address), q(pr.bio), pr.favoriteSport ? sportId[pr.favoriteSport] : 'NULL'];
    }), 200);

sql.push(insert('sports', ['id', 'code', 'name', 'icon', 'color'],
    sportList.map(function (s) { return [s.id, q(s.key), q(s.name), q(s.icon), q(s.color)]; })));
sql.push(usersSql);

sql.push(insert('parks', ['id', 'slug', 'name', 'ward', 'address', 'open_hours', 'area_size', 'crowd_level', 'rating',
    'description', 'image_url', 'latitude', 'longitude', 'status'],
    parks.map(function (p) {
        return [p.id, q(p.slug), q(p.name), q(p.ward), q(p.address), q(p.openHours), q(p.areaSize), q(p.crowd),
            num(p.rating), q(p.description), q(p.image), num(p.lat), num(p.lng), q(p.status)];
    })));

const parkSportRows = [];
const facilityRows = [];
parks.forEach(function (p) {
    p.sports.forEach(function (key) { parkSportRows.push([p.id, sportId[key]]); });
    p.facilities.forEach(function (f, i) { facilityRows.push([p.id, i, q(f)]); });
});
sql.push(insert('park_sports', ['park_id', 'sport_id'], parkSportRows));
sql.push(insert('park_facilities', ['park_id', 'sort_order', 'content'], facilityRows));

sql.push(insert('sport_groups', ['id', 'name', 'sport_id', 'park_id', 'leader_id', 'join_policy', 'schedule_text', 'description',
    'level_text', 'fee_text', 'meeting_point', 'founded_on', 'max_members', 'recruiting', 'image_url'],
    groups.map(function (g) {
        return [g.id, q(g.name), sportId[g.sport], parkId[g.parkName], g.leaderUser.id, q(g.policy), q(g.schedule), q(g.description),
            q(g.level), q(g.fee), q(g.meetingPoint), g.founded ? q(isoDate(g.founded)) : 'NULL', num(g.maxMembers), 'TRUE', q(g.image)];
    })));
const hlRows = [];
const ruleRows = [];
groups.forEach(function (g) {
    g.highlights.forEach(function (h, i) { hlRows.push([g.id, i, q(h)]); });
    g.rules.forEach(function (r, i) { ruleRows.push([g.id, i, q(r)]); });
});
sql.push(insert('group_highlights', ['group_id', 'sort_order', 'content'], hlRows));
sql.push(insert('group_rules', ['group_id', 'sort_order', 'content'], ruleRows));

const memberRows = [];
groups.forEach(function (g, gi) {
    memberRows.push([g.id, g.leaderUser.id, q('LEADER'), q('ACTIVE')]);
    if (g.extra) {
        extraGroupMembers.forEach(function (m) { memberRows.push([g.id, m.user.id, q(m.role), q(m.status)]); });
    }
    g.known.forEach(function (u) { memberRows.push([g.id, u.id, q('MEMBER'), q('ACTIVE')]); });
    pickFillers(g.fill, gi + 1).forEach(function (u) { memberRows.push([g.id, u.id, q('MEMBER'), q('ACTIVE')]); });
});
sql.push(insert('group_members', ['group_id', 'user_id', 'role', 'status'], memberRows, 200));

const annRows = [];
EXTRA_GROUP.announcements.forEach(function (a) {
    annRows.push([EXTRA_GROUP.id, q(a.title), q(a.body), bool(a.pinned), ago(a.ago[0], a.ago[1])]);
});
sql.push(insert('group_announcements', ['group_id', 'title', 'body', 'pinned', 'created_at'], annRows));

sql.push(insert('activities', ['id', 'title', 'sport_id', 'park_id', 'organizer_id', 'organizer_label', 'group_id', 'meeting_point',
    'start_time', 'end_time', 'schedule_text', 'cost_amount', 'level', 'max_participants', 'equipment_note', 'description', 'image_url'],
    activities.map(function (a) {
        return [a.id, q(a.title), sportId[a.sport], parkId[a.parkName], a.organizer.id, q(a.label), num(a.groupId), q(a.meetingPoint),
            a.start, a.end, q(a.schedule), a.cost, q(a.level), a.max, q(a.equipment), q(a.description), q(a.image)];
    }), 50));

const regRows = [];
activities.forEach(function (a) {
    a.baseIds.forEach(function (uid) { regRows.push([a.id, uid, q('APPROVED')]); });
    a.pending.forEach(function (u) { regRows.push([a.id, u.id, q('PENDING')]); });
    pickFillers(a.fill, a.id).forEach(function (u) { regRows.push([a.id, u.id, q('APPROVED')]); });
});
sql.push(insert('activity_registrations', ['activity_id', 'user_id', 'status'], regRows, 200));

const notiRows = D.notificationsList.map(function (n) {
    let created;
    let m;
    if ((m = /(\d+)\s*phút/.exec(n.time))) { created = ago(m[1], 'minutes'); }
    else if ((m = /(\d+)\s*giờ/.exec(n.time))) { created = ago(m[1], 'hours'); }
    else if ((m = /(\d+)\s*ngày/.exec(n.time))) { created = ago(m[1], 'days'); }
    else if (/Hôm qua/.test(n.time)) { created = ago(1, 'day'); }
    else { created = 'NOW()'; }
    return [USER1.id, q(n.title), q(n.message), q(n.icon), n.unread ? 'NULL' : created, created];
});
sql.push(insert('notifications', ['user_id', 'title', 'message', 'icon', 'read_at', 'created_at'], notiRows));

sql.push(insert('news', ['id', 'category', 'title', 'summary', 'image_url', 'published_on'],
    D.newsList.map(function (n) { return [n.id, q(n.category), q(n.title), q(n.summary), q(n.image), q(isoDate(n.date))]; })));
const paraRows = [];
D.newsList.forEach(function (n) { n.content.forEach(function (c, i) { paraRows.push([n.id, i, q(c)]); }); });
sql.push(insert('news_paragraphs', ['news_id', 'sort_order', 'content'], paraRows));

// Các bảng đã chèn id tường minh: đặt lại bộ đếm identity để lần chèn sau không trùng khóa
['users', 'sports', 'parks', 'sport_groups', 'activities', 'news'].forEach(function (t) {
    sql.push("SELECT setval(pg_get_serial_sequence('" + t + "', 'id'), (SELECT MAX(id) FROM " + t + '));');
});

fs.mkdirSync(path.dirname(OUT_SQL), { recursive: true });
fs.writeFileSync(OUT_SQL, sql.join('\n\n') + '\n', 'utf8');

console.log('Đã ghi ' + OUT_SQL);
console.log({ users: users.length, namedUsers: users.length - fillers.length, fillers: fillers.length, sports: sportList.length, parks: parks.length,
    groups: groups.length, activities: activities.length, registrations: regRows.length, groupMembers: memberRows.length,
    news: D.newsList.length, notifications: notiRows.length });

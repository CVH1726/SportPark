// Nạp dữ liệu CÔNG KHAI (công viên, hoạt động, tin tức, điểm trên bản đồ) từ backend thay cho data.js.
//
// Cách hoạt động: gọi API (không cần đăng nhập) rồi đổi dữ liệu sang đúng hình dạng mà các trang đang dùng,
// và THAY NỘI DUNG tại chỗ của các mảng parksList / activitiesList / newsList / sportLocations (khai báo trong data.js).
// Nhờ vậy mã giao diện hiện có (lọc, vẽ thẻ, modal chi tiết...) gần như không phải sửa.
//
// Cách dùng trong một trang (nạp SAU api.js và data.js, TRƯỚC common.js):
//   PublicData.whenReady(["parks", "activities"], function (ok) { ...vẽ trang... });
// whenReady chờ cả DOMContentLoaded lẫn dữ liệu. Nếu không gọi được máy chủ, các mảng giữ nguyên dữ liệu mẫu
// của data.js (trang vẫn dùng được) và hiện thông báo; callback vẫn được gọi với ok = false.
//
// Điểm xuất phát tính khoảng cách công viên (km): mặc định trung tâm Hà Nội (Hồ Hoàn Kiếm). Đổi bằng cách khai báo
// TRƯỚC khi nạp file này: window.SPORTPARK_REFERENCE_POINT = { lat: 21.03, lng: 105.80 };
const PublicData = (function () {
    "use strict";

    const VN_TZ = "Asia/Ho_Chi_Minh";
    const REFERENCE_POINT = window.SPORTPARK_REFERENCE_POINT || { lat: 21.0285, lng: 105.8542 };
    const PAGE_SIZE = 100;      // tối đa của backend
    const MAX_PAGES = 20;       // chặn vòng lặp phân trang vô hạn nếu backend trả dữ liệu bất thường
    const FALLBACK_IMAGE = "https://images.unsplash.com/photo-1552674605-db6ffd4facb5?auto=format&fit=crop&q=80&w=600";

    // ------------------------------------------------------------------
    // Tiện ích
    // ------------------------------------------------------------------

    // Các trang chèn dữ liệu vào HTML bằng innerHTML, nên thoát ký tự đặc biệt ngay khi nhận từ API.
    // Cố ý KHÔNG thoát dấu nháy đơn: mã cũ tự xử lý nó khi đưa tên vào onclick (xem handleJoinFromDetailModal).
    function esc(value) {
        if (value === null || value === undefined) {
            return "";
        }
        return String(value)
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;");
    }

    const dateTimeFormat = new Intl.DateTimeFormat("en-GB", {
        timeZone: VN_TZ, year: "numeric", month: "2-digit", day: "2-digit",
        hour: "2-digit", minute: "2-digit", hourCycle: "h23"
    });

    // Tách một thời điểm ISO (UTC từ backend) thành ngày/giờ theo giờ Việt Nam
    function vnParts(iso) {
        const date = new Date(iso);
        if (isNaN(date.getTime())) {
            return null;
        }
        const parts = {};
        dateTimeFormat.formatToParts(date).forEach(function (p) { parts[p.type] = p.value; });
        return {
            viDate: parts.day + "/" + parts.month + "/" + parts.year,   // dd/mm/yyyy (activity.html, news)
            isoDate: parts.year + "-" + parts.month + "-" + parts.day,  // yyyy-mm-dd (bản đồ)
            time: parts.hour + ":" + parts.minute,                       // HH:mm
            hour: parseInt(parts.hour, 10)
        };
    }

    // "2026-11-24" -> "24/11/2026" (ngày đăng tin là ngày thuần, không đổi múi giờ)
    function isoToViDate(iso) {
        const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(iso || "");
        return m ? m[3] + "/" + m[2] + "/" + m[1] : "";
    }

    function costLabel(amount) {
        if (!amount) {
            return "Miễn phí";
        }
        return amount % 1000 === 0 ? "Có phí (" + (amount / 1000) + "k)" : "Có phí (" + amount.toLocaleString("vi-VN") + "đ)";
    }

    // ------------------------------------------------------------------
    // Đổi dữ liệu API sang hình dạng cũ của data.js
    // ------------------------------------------------------------------

    const CROWD_LEVEL = { QUIET: "thoáng đãng", MODERATE: "trung bình", CROWDED: "đông đúc" };

    function toPark(dto) {
        return {
            slug: dto.slug,
            district: esc(dto.district),
            ward: esc(dto.ward),
            name: esc(dto.name),
            address: esc(dto.address),
            openHours: esc(dto.openHours),
            areaSize: esc(dto.areaSize),
            crowdLevel: CROWD_LEVEL[dto.crowdLevel] || "",
            crowdLabel: esc(dto.crowdLabel),
            distanceKm: typeof dto.distanceKm === "number" ? dto.distanceKm : null,
            rating: dto.rating === null || dto.rating === undefined ? 0 : Number(dto.rating),
            description: esc(dto.description),
            facilities: (dto.facilities || []).map(esc),
            image: dto.imageUrl || FALLBACK_IMAGE,
            sports: (dto.sports || []).map(function (s) {
                return { key: s.code, name: esc(s.name), icon: s.icon, color: s.color };
            }),
            latitude: dto.latitude,
            longitude: dto.longitude
        };
    }

    function toActivity(dto) {
        const start = vnParts(dto.startTime);
        const end = vnParts(dto.endTime);
        const organizer = dto.organizerLabel ? dto.organizerName + " (" + dto.organizerLabel + ")" : dto.organizerName;
        return {
            id: dto.id,
            title: esc(dto.title),
            sport: dto.sport.code,
            park: esc(dto.park.name),
            parkSlug: dto.park.slug,
            meetingPoint: esc(dto.meetingPoint),
            date: start ? start.viDate : "",
            schedule: esc(dto.scheduleText || (start && end ? start.time + " - " + end.time : "")),
            costLabel: costLabel(dto.costAmount),
            costAmount: dto.costAmount,
            badgeStyle: dto.costAmount > 0 ? "badge-paid" : "",
            level: esc(dto.levelLabel),
            currentParticipants: dto.currentParticipants,
            maxParticipants: dto.maxParticipants,
            organizer: esc(organizer),
            equipmentNote: esc(dto.equipmentNote),
            description: esc(dto.description),
            image: dto.imageUrl || FALLBACK_IMAGE,
            badgeColor: dto.sport.color,
            icon: dto.sport.icon,
            registrationOpen: dto.registrationOpen,
            groupId: dto.group ? dto.group.id : null
        };
    }

    // Danh sách chỉ có bản tin rút gọn; nội dung các đoạn (content) nạp khi mở bài (loadNewsDetail)
    function toNews(dto) {
        return {
            id: dto.id,
            category: esc(dto.category),
            date: isoToViDate(dto.publishedOn),
            title: esc(dto.title),
            summary: esc(dto.summary),
            image: dto.imageUrl || FALLBACK_IMAGE,
            content: null
        };
    }

    // Bản đồ dùng mã trình độ viết thường của riêng nó
    const MAP_LEVEL = { BEGINNER: "mới bắt đầu", INTERMEDIATE: "trung bình", ADVANCED: "nâng cao", ALL_LEVELS: "mọi trình độ" };

    function toLocation(marker) {
        const start = vnParts(marker.startTime);
        const end = vnParts(marker.endTime);
        let period = "";
        if (start) {
            period = start.hour < 12 ? "sáng" : (start.hour < 18 ? "chiều" : "tối");
        }
        return {
            id: marker.activityId,
            name: esc(marker.parkName + " - " + marker.title),
            sport: marker.sportCode,
            park: esc(marker.parkName),
            district: esc(marker.district),
            date: start ? start.isoDate : "",
            startHour: start ? start.time : "",
            endHour: end ? end.time : "",
            time: period,
            cost: marker.costAmount === 0 ? "miễn phí" : "có phí",
            costAmount: marker.costAmount,
            level: MAP_LEVEL[marker.level] || "mọi trình độ",
            maxPeople: marker.maxParticipants,
            lat: marker.latitude,
            lng: marker.longitude,
            address: esc(marker.address || marker.parkName),
            color: marker.color,
            icon: marker.icon
        };
    }

    // Nhiều hoạt động cùng công viên có CÙNG tọa độ nên marker sẽ chồng lên nhau và chỉ thấy cái trên cùng.
    // Xếp các marker trùng tọa độ thành vòng tròn nhỏ (~20 m) quanh điểm gốc để bấm được từng cái.
    function spreadOverlapping(locations) {
        const groups = {};
        locations.forEach(function (loc) {
            const key = loc.lat.toFixed(6) + "," + loc.lng.toFixed(6);
            (groups[key] = groups[key] || []).push(loc);
        });
        Object.keys(groups).forEach(function (key) {
            const group = groups[key];
            if (group.length < 2) {
                return;
            }
            const radius = 0.00018 * (1 + Math.floor(group.length / 8));
            group.forEach(function (loc, index) {
                const angle = (2 * Math.PI * index) / group.length;
                loc.lat += radius * Math.sin(angle);
                loc.lng += radius * Math.cos(angle) / Math.cos(loc.lat * Math.PI / 180);
            });
        });
        return locations;
    }

    // ------------------------------------------------------------------
    // Gọi API
    // ------------------------------------------------------------------

    // Mọi lời gọi dùng auth:false: dữ liệu công khai không cần token, và token hết hạn không làm hỏng trang.
    function getPublic(path) {
        return Api.get(path, { auth: false });
    }

    // Đọc hết các trang của API phân trang
    async function fetchAllPages(path, extraParams) {
        const items = [];
        let page = 0;
        let totalPages = 1;
        while (page < totalPages && page < MAX_PAGES) {
            const query = new URLSearchParams(extraParams || {});
            query.set("page", page);
            query.set("size", PAGE_SIZE);
            const data = await getPublic(path + "?" + query.toString());
            items.push.apply(items, data.items);
            totalPages = data.totalPages;
            page += 1;
        }
        return items;
    }

    const DATASETS = {
        parks: {
            target: function () { return typeof parksList !== "undefined" ? parksList : null; },
            fetch: async function () {
                const query = new URLSearchParams({ lat: REFERENCE_POINT.lat, lng: REFERENCE_POINT.lng });
                return (await getPublic("/parks?" + query.toString())).map(toPark);
            }
        },
        activities: {
            target: function () { return typeof activitiesList !== "undefined" ? activitiesList : null; },
            fetch: async function () {
                return (await fetchAllPages("/activities", { sort: "startTime" })).map(toActivity);
            }
        },
        news: {
            target: function () { return typeof newsList !== "undefined" ? newsList : null; },
            fetch: async function () {
                return (await fetchAllPages("/news")).map(toNews);
            }
        },
        map: {
            target: function () { return typeof sportLocations !== "undefined" ? sportLocations : null; },
            fetch: async function () {
                const data = await getPublic("/map/markers");
                return spreadOverlapping(data.markers.map(toLocation));
            }
        }
    };

    const inFlight = {};

    // Nạp một bộ dữ liệu (mỗi trang chỉ gọi mạng một lần cho mỗi bộ); trả về true nếu thành công
    function loadOne(name) {
        if (!inFlight[name]) {
            const dataset = DATASETS[name];
            inFlight[name] = dataset.fetch().then(function (items) {
                const target = dataset.target();
                if (target) {
                    target.splice(0, target.length);
                    items.forEach(function (item) { target.push(item); });
                }
                return true;
            }).catch(function (error) {
                console.warn("[SportPark] Không nạp được '" + name + "' từ máy chủ, dùng dữ liệu mẫu trong data.js.", error);
                return false;
            });
        }
        return inFlight[name];
    }

    // Trả về mảng tên các bộ dữ liệu bị lỗi (rỗng nếu tất cả thành công)
    function load(names) {
        return Promise.all(names.map(function (name) {
            if (!DATASETS[name]) {
                return Promise.reject(new Error("Bộ dữ liệu không tồn tại: " + name));
            }
            return loadOne(name).then(function (ok) { return ok ? null : name; });
        })).then(function (results) {
            return results.filter(function (name) { return name !== null; });
        });
    }

    function whenReady(names, callback) {
        const domReady = document.readyState === "loading"
            ? new Promise(function (resolve) { document.addEventListener("DOMContentLoaded", resolve, { once: true }); })
            : Promise.resolve();
        return Promise.all([domReady, load(names)]).then(function (results) {
            const failed = results[1];
            if (failed.length > 0 && typeof showToast === "function") {
                showToast("Không kết nối được máy chủ — đang hiển thị dữ liệu mẫu.");
            }
            callback(failed.length === 0);
        }).catch(function (error) {
            console.error("[SportPark] Lỗi khi dựng trang:", error);
        });
    }

    // Nạp các đoạn nội dung của một bài tin (danh sách chỉ có bản rút gọn); lỗi thì từ chối để nơi gọi báo người dùng
    function loadNewsDetail(id) {
        return getPublic("/news/" + encodeURIComponent(id)).then(function (dto) {
            const paragraphs = (dto.paragraphs || []).map(esc);
            const item = (typeof newsList !== "undefined") ? newsList.find(function (n) { return n.id === id; }) : null;
            if (item) {
                item.content = paragraphs;
            }
            return paragraphs;
        });
    }

    // Nạp lại sau khi dữ liệu thay đổi (đăng ký, tạo, sửa...)
    function reload(names) {
        names.forEach(function (name) { delete inFlight[name]; });
        return load(names);
    }

    return { load: load, reload: reload, whenReady: whenReady, loadNewsDetail: loadNewsDetail, toActivity: toActivity };
})();

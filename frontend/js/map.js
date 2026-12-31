let fullMap = null;
let fullMarkersLayer = null;

// Trạng thái lịch mini trên trang Bản đồ
const MAP_TODAY = new Date();
let mapCalYear = MAP_TODAY.getFullYear();
let mapCalMonth = MAP_TODAY.getMonth(); // 0-indexed, mặc định là tháng hiện tại
let mapSelectedDateISO = "";

document.addEventListener("DOMContentLoaded", function () {
    fitMapToViewport();
    try {
        initFullMap();
    } catch (err) {
        console.error("[SportPark] Không khởi tạo được bản đồ:", err);
        showMapNotice("Không khởi tạo được bản đồ. Hãy tải lại trang (Ctrl+F5); nếu vẫn lỗi, mở Console (F12) để xem chi tiết.");
    }
    renderMapMiniCalendar();
    setupMapSearch();
    setupMapFilterEvents();
    loadKeywordFromUrl();

    // Điểm đánh dấu lấy từ backend (GET /api/map/markers): vẽ lần đầu sau khi dữ liệu về
    PublicData.whenReady(["map"], function () {
        applyMapFilters(false);
        focusActivityFromUrl();
    });

    // Trên màn hình nhỏ, mặc định thu gọn thanh bên để thấy bản đồ
    if (window.innerWidth < 768) {
        setMapSidebarOpen(false);
    }
});

window.addEventListener("resize", function () {
    fitMapToViewport();
    if (fullMap) {
        fullMap.invalidateSize();
    }
});

// Đo chiều cao header thật để bản đồ phủ đúng phần còn lại của màn hình
function fitMapToViewport() {
    const header = document.querySelector("header");
    const headerHeight = header ? header.offsetHeight : 0;
    document.documentElement.style.setProperty("--header-h", headerHeight + "px");
}


// ===== Chỉ hiện tên địa danh trong lãnh thổ Việt Nam =====
// Nền toàn cầu (Esri Light Gray Base) KHÔNG có nhãn chữ. Bản đồ OpenStreetMap đầy đủ (có tên địa danh tiếng Việt)
// được cắt theo đường bao gần đúng của Việt Nam (đất liền + vùng biển ven bờ + quần đảo Hoàng Sa, Trường Sa)
// rồi đặt đè lên nền, nên các nước khác không hiện tên địa danh.
// Cả hai nguồn ô bản đồ đều không cần khóa API (CARTO đã chuyển sang bắt buộc khóa API nên không dùng nữa).
// Mỗi điểm là [kinh độ, vĩ độ]. Có thể chỉnh các điểm này để cắt chính xác hơn.
const VN_LABEL_AREAS = [
    // Đất liền + vùng biển ven bờ và các đảo gần bờ (Cát Bà, Bạch Long Vĩ, Lý Sơn, Côn Đảo, Phú Quốc...)
    [
        [102.00, 22.50],
        [102.50, 22.90],
        [103.10, 22.75],
        [103.60, 22.85],
        [104.10, 22.95],
        [104.50, 22.95],
        [104.90, 23.18],
        [105.35, 23.55],
        [105.85, 23.45],
        [106.20, 23.15],
        [106.55, 23.05],
        [106.90, 22.95],
        [106.98, 22.55],
        [106.80, 22.15],
        [106.72, 22.03],
        [107.05, 21.93],
        [107.40, 21.68],
        [108.05, 21.65],
        [108.60, 21.60],
        [108.40, 20.90],
        [108.10, 20.20],
        [107.80, 19.60],
        [107.40, 18.80],
        [107.30, 18.00],
        [108.00, 17.30],
        [108.70, 16.70],
        [109.40, 16.20],
        [109.90, 15.40],
        [109.70, 14.20],
        [109.80, 13.20],
        [110.00, 12.50],
        [109.70, 11.40],
        [109.40, 10.30],
        [108.30, 9.80],
        [107.50, 8.30],
        [106.00, 8.00],
        [104.90, 8.15],
        [104.20, 8.35],
        [103.50, 8.90],
        [103.20, 9.40],
        [103.30, 10.30],
        [103.70, 10.65],
        [104.30, 10.55],
        [104.60, 10.55],
        [105.10, 10.90],
        [105.60, 11.00],
        [106.00, 11.20],
        [106.15, 11.55],
        [106.00, 11.95],
        [106.50, 12.00],
        [106.75, 12.25],
        [107.25, 12.45],
        [107.55, 12.30],
        [107.65, 12.95],
        [107.50, 13.55],
        [107.45, 14.30],
        [107.55, 14.80],
        [107.30, 15.30],
        [107.30, 15.90],
        [107.00, 16.35],
        [106.55, 16.65],
        [106.40, 17.10],
        [106.10, 17.55],
        [105.80, 17.90],
        [105.40, 18.30],
        [104.80, 18.65],
        [104.20, 19.10],
        [103.90, 19.55],
        [104.00, 20.10],
        [104.35, 20.40],
        [103.85, 20.65],
        [103.45, 20.95],
        [102.70, 21.12],
        [102.55, 21.55],
        [102.20, 21.90],
        [101.95, 22.30]
    ],
    // Quần đảo Hoàng Sa
    [
        [111.00, 15.50],
        [113.20, 15.50],
        [113.20, 17.50],
        [111.00, 17.50]
    ],
    // Quần đảo Trường Sa
    [
        [111.00, 12.00],
        [115.50, 12.00],
        [116.30, 10.00],
        [116.00, 8.00],
        [114.50, 6.40],
        [111.00, 7.00]
    ]
];

const VN_LABEL_BBOX = (function () {
    let minLng = 999, maxLng = -999, minLat = 999, maxLat = -999;
    VN_LABEL_AREAS.forEach(function (poly) {
        poly.forEach(function (pt) {
            minLng = Math.min(minLng, pt[0]); maxLng = Math.max(maxLng, pt[0]);
            minLat = Math.min(minLat, pt[1]); maxLat = Math.max(maxLat, pt[1]);
        });
    });
    return { minLng: minLng, maxLng: maxLng, minLat: minLat, maxLat: maxLat };
})();

// Lớp ô bản đồ tự vẽ: tải ô bản đồ OpenStreetMap rồi chỉ giữ phần nằm trong ranh giới Việt Nam
// (tạo khi cần, để thiếu Leaflet cũng không làm hỏng cả tệp map.js)
let VietnamLabelLayerClass = null;
function getVietnamLabelLayerClass() {
    if (!VietnamLabelLayerClass) {
        VietnamLabelLayerClass = buildVietnamLabelLayerClass();
    }
    return VietnamLabelLayerClass;
}

function buildVietnamLabelLayerClass() {
    return L.GridLayer.extend({
    createTile: function (coords, done) {
        const size = this.getTileSize();
        const ratio = window.devicePixelRatio > 1 ? 2 : 1;
        const tile = document.createElement("canvas");
        tile.width = size.x * ratio;
        tile.height = size.y * ratio;

        // Ô nằm hoàn toàn ngoài khung bao của Việt Nam thì bỏ qua, không cần tải
        const nw = this._map.unproject(coords.scaleBy(size), coords.z);
        const se = this._map.unproject(coords.add([1, 1]).scaleBy(size), coords.z);
        if (se.lng < VN_LABEL_BBOX.minLng || nw.lng > VN_LABEL_BBOX.maxLng ||
            nw.lat < VN_LABEL_BBOX.minLat || se.lat > VN_LABEL_BBOX.maxLat) {
            setTimeout(function () { done(null, tile); }, 0);
            return tile;
        }

        const ctx = tile.getContext("2d");
        ctx.scale(ratio, ratio);
        const origin = coords.scaleBy(size);
        const map = this._map;
        ctx.beginPath();
        VN_LABEL_AREAS.forEach(function (poly) {
            poly.forEach(function (pt, i) {
                const p = map.project(L.latLng(pt[1], pt[0]), coords.z).subtract(origin);
                if (i === 0) { ctx.moveTo(p.x, p.y); } else { ctx.lineTo(p.x, p.y); }
            });
            ctx.closePath();
        });
        ctx.clip();

        const img = new Image();
        img.onload = function () { ctx.drawImage(img, 0, 0, size.x, size.y); done(null, tile); };
        img.onerror = function () { done(new Error("Không tải được ô bản đồ"), tile); };
        img.src = L.Util.template(this.options.urlTemplate, {
            z: coords.z, x: coords.x, y: coords.y
        });
        return tile;
    }
    });
}

// Bản đồ chỉ cho xem địa phận Hà Nội: khung bao gần đúng của thành phố, [[vĩ độ Nam, kinh độ Tây], [vĩ độ Bắc, kinh độ Đông]].
// Muốn mở rộng hoặc thu hẹp vùng xem thì chỉnh hai điểm này.
const HANOI_BOUNDS = [[20.55, 105.27], [21.40, 106.04]];
const HANOI_CENTER = [21.0285, 105.8542];

// Khởi tạo bản đồ lớn trên trang map.html (nút zoom đặt bên phải để không bị thanh bên che)
function initFullMap() {
    if (typeof L === "undefined") {
        throw new Error("Thư viện Leaflet chưa được nạp (kiểm tra thư mục vendor/leaflet)");
    }
    fullMap = L.map("map", {
        zoomControl: false,
        maxBounds: HANOI_BOUNDS,      // không kéo ra khỏi Hà Nội được
        maxBoundsViscosity: 1.0       // chạm biên là dừng hẳn, không "nảy" ra ngoài
    }).setView(HANOI_CENTER, 12);

    // Mức thu nhỏ tối thiểu: vừa đủ để khung nhìn không vượt khỏi Hà Nội (tính lại khi đổi kích thước cửa sổ)
    function limitMapToHanoi() {
        const fitZoom = fullMap.getBoundsZoom(HANOI_BOUNDS, true);
        if (isFinite(fitZoom)) {
            fullMap.setMinZoom(fitZoom);
        }
    }
    limitMapToHanoi();
    fullMap.on("resize", limitMapToHanoi);
    L.control.zoom({ position: "topright" }).addTo(fullMap);

    // Nền toàn cầu không có tên địa danh (Esri Light Gray Base, không cần khóa API)
    const ESRI_BASE_URL = "https://server.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Light_Gray_Base/MapServer/tile/{z}/{y}/{x}";
    const OSM_URL = "https://tile.openstreetmap.org/{z}/{x}/{y}.png";
    const OSM_ATTRIBUTION = '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>';

    // Báo cho người dùng biết khi không tải được ô bản đồ (mất mạng, bị chặn...) thay vì để khung trống
    function watchTileErrors(layer) {
        let consecutiveErrors = 0;
        layer.on("tileerror", function () {
            consecutiveErrors += 1;
            if (consecutiveErrors === 3) {
                showMapNotice("Không tải được nền bản đồ. Hãy kiểm tra kết nối Internet rồi tải lại trang; các điểm đánh dấu vẫn hiển thị.");
            }
        });
        layer.on("tileload", function () {
            if (consecutiveErrors > 0) {
                consecutiveErrors = 0;
                clearMapNotice();
            }
        });
    }

    let baseLayer = L.tileLayer(ESRI_BASE_URL, {
        maxZoom: 19,
        maxNativeZoom: 16,
        noWrap: true,
        zIndex: 1,
        attribution: "Tiles &copy; Esri &mdash; Esri, DeLorme, NAVTEQ"
    }).addTo(fullMap);

    // Nếu nền Esri không tải được ô nào (bị chặn mạng...), chuyển sang bản đồ OpenStreetMap đầy đủ
    // (có tên địa danh cả nước ngoài nhưng ít nhất bản đồ vẫn dùng được)
    let baseLoaded = 0;
    let baseErrors = 0;
    let usedFallback = false;
    baseLayer.on("tileload", function () { baseLoaded += 1; });
    baseLayer.on("tileerror", function () {
        baseErrors += 1;
        if (!usedFallback && baseLoaded === 0 && baseErrors >= 4) {
            usedFallback = true;
            console.warn("[SportPark] Không tải được nền Esri, chuyển sang OpenStreetMap.");
            fullMap.removeLayer(baseLayer);
            baseLayer = L.tileLayer(OSM_URL, { maxZoom: 19, noWrap: true, zIndex: 1, attribution: OSM_ATTRIBUTION }).addTo(fullMap);
            watchTileErrors(baseLayer);
        }
    });
    watchTileErrors(baseLayer);

    // Lớp bản đồ có tên địa danh: chỉ giữ phần thuộc Việt Nam
    const vietnamLayer = new (getVietnamLabelLayerClass())({
        urlTemplate: OSM_URL,
        maxZoom: 19,
        noWrap: true,
        tileSize: 256,
        zIndex: 2,
        attribution: OSM_ATTRIBUTION
    }).addTo(fullMap);
    watchTileErrors(vietnamLayer);

    fullMarkersLayer = L.layerGroup().addTo(fullMap);

    // Kích thước khung bản đồ có thể đổi sau khi trang tải xong (nạp font, đóng/mở thanh bên, xoay màn hình...)
    window.addEventListener("load", function () { fullMap.invalidateSize(); limitMapToHanoi(); });
    if (window.ResizeObserver) {
        new ResizeObserver(function () { fullMap.invalidateSize(); }).observe(document.getElementById("map"));
    }
}

// Thông báo nhỏ trên bản đồ (dùng chung ô đếm địa điểm ở giữa phía trên)
function showMapNotice(message) {
    const counter = document.getElementById("mapCounter");
    if (counter) {
        counter.dataset.notice = "1";
        counter.innerText = message;
    }
}

function clearMapNotice() {
    const counter = document.getElementById("mapCounter");
    if (counter && counter.dataset.notice) {
        delete counter.dataset.notice;
        applyMapFilters(false);
    }
}

// Đóng / mở thanh bên chứa bộ lọc
function toggleMapSidebar() {
    const sidebar = document.getElementById("mapSidebar");
    setMapSidebarOpen(sidebar.classList.contains("collapsed"));
}

function setMapSidebarOpen(isOpen) {
    const sidebar = document.getElementById("mapSidebar");
    const toggle = document.getElementById("mapSidebarToggle");
    const icon = document.getElementById("mapSidebarToggleIcon");
    if (!sidebar || !toggle || !icon) {
        return;
    }
    sidebar.classList.toggle("collapsed", !isOpen);
    toggle.classList.toggle("collapsed", !isOpen);
    icon.className = isOpen ? "fa-solid fa-chevron-left" : "fa-solid fa-sliders";
}

// Nếu đi từ ô tìm kiếm ở Trang chủ sang (map.html?q=...), điền sẵn từ khóa vào ô tìm kiếm header
function loadKeywordFromUrl() {
    const params = new URLSearchParams(window.location.search);
    const keyword = params.get("q");
    const searchInput = document.getElementById("globalSearchInput");
    if (keyword && searchInput) {
        searchInput.value = keyword;
    }
}

// Marker đang vẽ, tra theo id hoạt động
let markersByActivityId = {};

// Đi từ trang Hoạt động sang (map.html?activity=<id>): phóng tới đúng điểm và mở khung thông tin
function focusActivityFromUrl() {
    const id = parseInt(new URLSearchParams(window.location.search).get("activity"), 10);
    if (!id || !fullMap) {
        return;
    }
    const marker = markersByActivityId[id];
    if (!marker) {
        showToast("Hoạt động này chưa có vị trí trên bản đồ.");
        return;
    }
    fullMap.setView(marker.getLatLng(), 17, { animate: false });
    marker.openPopup();
}

// Hiển thị các điểm đánh dấu lên bản đồ
function drawFullMapMarkers(locationItems, shouldFit) {
    if (!fullMap || !fullMarkersLayer) {
        return;
    }

    fullMarkersLayer.clearLayers();
    markersByActivityId = {};
    const bounds = [];

    locationItems.forEach(function (spot) {
        const markerIcon = L.divIcon({
            className: "custom-div-icon",
            html: `<div class="marker-pin" style="background:${spot.color};"><i class="fa-solid ${spot.icon}"></i></div>`,
            iconSize: [32, 42],
            iconAnchor: [16, 42]
        });

        const costText = spot.costAmount === 0 ? "Miễn phí" : spot.costAmount.toLocaleString("vi-VN") + "đ";
        const marker = L.marker([spot.lat, spot.lng], { icon: markerIcon });
        marker.bindPopup(`
            <div style="min-width:185px; line-height:1.5;">
                <strong>${spot.name}</strong><br>
                <span>${spot.address}</span><br>
                <small>Môn: <b>${spot.sport}</b> • ${costText}</small><br>
                <small>Giờ: ${spot.startHour} - ${spot.endHour} • Tối đa ${spot.maxPeople} người</small><br>
                <a href="activity.html#activity-${spot.id}" class="map-popup-link">Xem hoạt động <i class="fa-solid fa-arrow-right"></i></a>
            </div>
        `);

        fullMarkersLayer.addLayer(marker);
        markersByActivityId[spot.id] = marker;
        bounds.push([spot.lat, spot.lng]);
    });

    // Tự thu phóng để thấy hết các điểm vừa lọc được
    if (shouldFit && bounds.length > 0) {
        fullMap.fitBounds(bounds, { padding: [60, 60], maxZoom: 15 });
    }

    const counterElement = document.getElementById("mapCounter");
    if (counterElement && !counterElement.dataset.notice) {
        counterElement.innerText = "Hiển thị " + locationItems.length + " địa điểm thể thao";
    }
}

// ---------- Lịch mini ----------
function toggleMapMiniCalendar() {
    const calBox = document.getElementById("mapMiniCalendar");
    if (calBox) {
        calBox.classList.toggle("hidden");
    }
}

function changeMapCalMonth(offset) {
    mapCalMonth += offset;
    if (mapCalMonth < 0) {
        mapCalMonth = 11;
        mapCalYear -= 1;
    } else if (mapCalMonth > 11) {
        mapCalMonth = 0;
        mapCalYear += 1;
    }
    renderMapMiniCalendar();
}

function renderMapMiniCalendar() {
    const label = document.getElementById("mapCalMonthLabel");
    const grid = document.getElementById("mapCalDaysGrid");
    if (!label || !grid) {
        return;
    }

    label.innerText = "Tháng " + (mapCalMonth + 1) + " / " + mapCalYear;

    const firstDay = new Date(mapCalYear, mapCalMonth, 1).getDay();
    const startOffset = (firstDay === 0) ? 6 : (firstDay - 1); // Bắt đầu từ Thứ 2
    const daysInMonth = new Date(mapCalYear, mapCalMonth + 1, 0).getDate();

    let html = "";
    for (let i = 0; i < startOffset; i++) {
        html += `<span class="cal-day empty"></span>`;
    }

    for (let d = 1; d <= daysInMonth; d++) {
        const mm = String(mapCalMonth + 1).padStart(2, "0");
        const dd = String(d).padStart(2, "0");
        const isoDate = `${mapCalYear}-${mm}-${dd}`;
        const isSelected = (mapSelectedDateISO === isoDate);
        const isToday = (mapCalYear === MAP_TODAY.getFullYear() && mapCalMonth === MAP_TODAY.getMonth() && d === MAP_TODAY.getDate());

        html += `
            <button type="button"
                class="cal-day ${isToday ? 'today' : ''} ${isSelected ? 'selected' : ''}"
                onclick="selectMapCalendarDate('${isoDate}', '${dd}/${mm}/${mapCalYear}')">
                ${d}
            </button>
        `;
    }

    grid.innerHTML = html;
}

function selectMapCalendarDate(isoDate, displayDate) {
    mapSelectedDateISO = isoDate;
    const dateInput = document.getElementById("mapDateInput");
    if (dateInput) {
        dateInput.value = displayDate;
    }
    renderMapMiniCalendar();
    const calBox = document.getElementById("mapMiniCalendar");
    if (calBox) {
        calBox.classList.add("hidden");
    }
    applyMapFilters(false);
}

// Chuyển chuỗi giờ "HH:MM" thành số phút để so sánh min/max
function timeToMinutes(timeStr) {
    if (!timeStr || !timeStr.includes(":")) {
        return null;
    }
    const parts = timeStr.split(":");
    return parseInt(parts[0], 10) * 60 + parseInt(parts[1], 10);
}

// ---------- Bộ lọc ----------
// Lọc ngay khi người dùng đổi một tiêu chí (không cần bấm nút Áp Dụng)
function setupMapFilterEvents() {
    const ids = ["mapSportSelect", "mapLocationSelect", "mapTimeMin", "mapTimeMax", "mapLevelSelect"];
    ids.forEach(function (id) {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener("change", function () { applyMapFilters(false); });
        }
    });

    ["mapCostMin", "mapCostMax", "mapPeopleInput"].forEach(function (id) {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener("input", function () { applyMapFilters(false); });
        }
    });
}

// Lọc danh sách địa điểm theo đầy đủ 6 tiêu chí + từ khóa ở header
// showToastMsg = true khi người dùng chủ động bấm nút "Áp Dụng Bộ Lọc"
function applyMapFilters(showToastMsg) {
    const keywordInput = document.getElementById("globalSearchInput");
    const keyword = keywordInput ? keywordInput.value.trim().toLowerCase() : "";

    const selectedSport = document.getElementById("mapSportSelect").value;
    const selectedLocation = document.getElementById("mapLocationSelect").value;
    const minCostRaw = document.getElementById("mapCostMin").value.trim();
    const maxCostRaw = document.getElementById("mapCostMax").value.trim();
    const timeMinVal = document.getElementById("mapTimeMin").value;
    const timeMaxVal = document.getElementById("mapTimeMax").value;
    const selectedLevel = document.getElementById("mapLevelSelect").value;
    const peopleRaw = document.getElementById("mapPeopleInput").value.trim();

    const minCost = minCostRaw !== "" ? parseFloat(minCostRaw) : null;
    const maxCost = maxCostRaw !== "" ? parseFloat(maxCostRaw) : null;
    const minMinutes = timeToMinutes(timeMinVal);
    const maxMinutes = timeToMinutes(timeMaxVal);
    const minPeople = peopleRaw !== "" ? parseInt(peopleRaw, 10) : null;

    const matchedLocations = sportLocations.filter(function (spot) {
        const matchSport = (selectedSport === "all") || (spot.sport === selectedSport);
        const matchLocation = (selectedLocation === "all") || spot.park.toLowerCase().includes(selectedLocation.toLowerCase());

        const spotCost = typeof spot.costAmount === "number" ? spot.costAmount : 0;
        const matchMinCost = (minCost === null || isNaN(minCost)) || (spotCost >= minCost);
        const matchMaxCost = (maxCost === null || isNaN(maxCost)) || (spotCost <= maxCost);

        const matchDate = (mapSelectedDateISO === "") || (spot.date === mapSelectedDateISO);

        const spotStartMin = timeToMinutes(spot.startHour);
        const spotEndMin = timeToMinutes(spot.endHour);
        const matchTimeMin = (minMinutes === null || spotStartMin === null) || (spotStartMin >= minMinutes);
        const matchTimeMax = (maxMinutes === null || spotEndMin === null) || (spotEndMin <= maxMinutes);

        const matchLevel =
            (selectedLevel === "all") ||
            (spot.level === selectedLevel) ||
            (spot.level === "mọi trình độ");

        const spotPeople = spot.maxPeople || 10;
        const matchPeople = (minPeople === null || isNaN(minPeople)) || (spotPeople >= minPeople);

        const matchKeyword =
            (keyword === "") ||
            vnNorm(spot.name).includes(vnNorm(keyword)) ||
            vnNorm(spot.sport).includes(vnNorm(keyword)) ||
            vnNorm(spot.address).includes(vnNorm(keyword));

        return (
            matchSport && matchLocation && matchMinCost && matchMaxCost &&
            matchDate && matchTimeMin && matchTimeMax && matchLevel &&
            matchPeople && matchKeyword
        );
    });

    drawFullMapMarkers(matchedLocations, showToastMsg === true);

    if (showToastMsg === true) {
        showToast("Đã lọc được " + matchedLocations.length + " địa điểm phù hợp!");
    }
}

// Đưa tất cả bộ lọc và ô tìm kiếm về mặc định
function resetMapFilters() {
    document.getElementById("mapSportSelect").value = "all";
    document.getElementById("mapLocationSelect").value = "all";
    document.getElementById("mapCostMin").value = "";
    document.getElementById("mapCostMax").value = "";
    document.getElementById("mapDateInput").value = "";
    document.getElementById("mapTimeMin").value = "";
    document.getElementById("mapTimeMax").value = "";
    document.getElementById("mapLevelSelect").value = "all";
    document.getElementById("mapPeopleInput").value = "";

    mapSelectedDateISO = "";
    renderMapMiniCalendar();

    const calBox = document.getElementById("mapMiniCalendar");
    if (calBox) {
        calBox.classList.add("hidden");
    }

    const searchInput = document.getElementById("globalSearchInput");
    if (searchInput) {
        searchInput.value = "";
    }

    applyMapFilters(false);
    if (fullMap) {
        fullMap.setView(HANOI_CENTER, 12);
    }
    showToast("Đã đặt lại bộ lọc bản đồ!");
}

// Tìm kiếm địa điểm ngay khi gõ từ khóa vào ô tìm kiếm trên header
function setupMapSearch() {
    const searchInput = document.getElementById("globalSearchInput");
    if (!searchInput) {
        return;
    }

    searchInput.addEventListener("keyup", function () {
        applyMapFilters(false);
    });
}

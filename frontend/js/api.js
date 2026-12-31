// Máy khách gọi REST API của SportPark: gắn access token, tự làm mới token khi hết hạn, chuẩn hóa lỗi.
//
// Địa chỉ backend mặc định là http://localhost:8080. Muốn đổi, khai báo TRƯỚC khi nạp file này:
//   <script>window.SPORTPARK_API_BASE = "https://api.ten-mien-cua-ban.vn";</script>
//
// Lưu ý bảo mật: token được lưu ở localStorage/sessionStorage nên script độc hại chạy trên trang (XSS) có thể đọc được.
// Vì vậy không chèn dữ liệu người dùng vào HTML bằng innerHTML nếu chưa escape.
const Api = (function () {
    "use strict";

    // Mặc định: backend ở cổng 8080 cùng tên máy với trang web (localhost hoặc 127.0.0.1), tránh lệch localhost/127.0.0.1.
    // Mở trang bằng file:// hoặc tên máy khác thì dùng http://localhost:8080.
    function defaultApiBase() {
        const host = window.location.hostname;
        if (/^https?:$/.test(window.location.protocol) && (host === "localhost" || host === "127.0.0.1")) {
            return window.location.protocol + "//" + host + ":8080";
        }
        return "http://localhost:8080";
    }
    const BASE = (window.SPORTPARK_API_BASE || defaultApiBase()).replace(/\/+$/, "") + "/api";
    const TOKENS_KEY = "sportpark_tokens";
    const SESSION_KEY = "sportpark_session";

    class ApiError extends Error {
        constructor(status, message, errors) {
            super(message);
            this.name = "ApiError";
            this.status = status;       // 0 = không kết nối được máy chủ
            this.errors = errors || null; // lỗi theo từng trường, ví dụ { password: "..." }
        }
    }

    // ------------------------------------------------------------------
    // Lưu trữ: "Ghi nhớ đăng nhập" -> localStorage (còn sau khi đóng trình duyệt), ngược lại -> sessionStorage
    // ------------------------------------------------------------------
    function storageOf(name) {
        try { return window[name]; } catch (e) { return null; }
    }
    function readFrom(storage, key) {
        try {
            const raw = storage && storage.getItem(key);
            return raw ? JSON.parse(raw) : null;
        } catch (e) { return null; }
    }
    function writeTo(storage, key, value) {
        try { storage.setItem(key, JSON.stringify(value)); } catch (e) { /* bỏ qua: chỉ mất phiên khi tải lại trang */ }
    }
    function removeFrom(storage, key) {
        try { storage && storage.removeItem(key); } catch (e) { /* bỏ qua */ }
    }

    function activeStorage() {
        const local = storageOf("localStorage");
        const session = storageOf("sessionStorage");
        if (readFrom(local, TOKENS_KEY)) { return local; }
        if (readFrom(session, TOKENS_KEY)) { return session; }
        return null;
    }
    function isPersistent() {
        const active = activeStorage();
        return !!active && active === storageOf("localStorage");
    }
    function getTokens() {
        const s = activeStorage();
        return s ? readFrom(s, TOKENS_KEY) : null;
    }
    // Phiên người dùng (để các trang đọc đồng bộ): { id, email, name, role: "user" | "admin", avatarUrl }
    function getSession() {
        const s = activeStorage();
        return s ? readFrom(s, SESSION_KEY) : null;
    }
    function toSession(user) {
        return {
            id: user.id,
            email: user.email,
            name: user.fullName,
            role: String(user.role).toLowerCase(),
            avatarUrl: user.avatarUrl || null
        };
    }
    // Lưu kết quả của /auth/login, /auth/register, /auth/refresh, /me/change-password
    function storeAuthResponse(data, persist) {
        const target = persist ? storageOf("localStorage") : storageOf("sessionStorage");
        const other = persist ? storageOf("sessionStorage") : storageOf("localStorage");
        removeFrom(other, TOKENS_KEY);
        removeFrom(other, SESSION_KEY);
        writeTo(target, TOKENS_KEY, {
            accessToken: data.accessToken,
            refreshToken: data.refreshToken,
            expiresAt: Date.now() + data.expiresIn * 1000
        });
        writeTo(target, SESSION_KEY, toSession(data.user));
    }
    function updateSessionUser(user) {
        const s = activeStorage();
        if (s) { writeTo(s, SESSION_KEY, toSession(user)); }
    }
    function clearAuth() {
        ["localStorage", "sessionStorage"].forEach(function (name) {
            removeFrom(storageOf(name), TOKENS_KEY);
            removeFrom(storageOf(name), SESSION_KEY);
        });
    }

    // ------------------------------------------------------------------
    // Gửi request
    // ------------------------------------------------------------------
    async function rawFetch(path, options, token) {
        const headers = { "Accept": "application/json" };
        if (options.body !== undefined) { headers["Content-Type"] = "application/json"; }
        if (token) { headers["Authorization"] = "Bearer " + token; }
        try {
            return await fetch(BASE + path, {
                method: options.method || "GET",
                headers: headers,
                body: options.body !== undefined ? JSON.stringify(options.body) : undefined
            });
        } catch (e) {
            // fetch chỉ báo lỗi chung chung cho cả "backend chưa chạy" lẫn "bị chặn CORS": ghi chi tiết ra Console (F12) để dễ tìm nguyên nhân
            console.error("[SportPark] Không gọi được " + BASE + path + " từ trang " + window.location.origin +
                ". Kiểm tra: (1) backend đang chạy (" + BASE.replace(/\/api$/, "") + "/actuator/health); " +
                "(2) origin " + window.location.origin + " nằm trong CORS_ALLOWED_ORIGINS của backend.", e);
            throw new ApiError(0, "Không kết nối được máy chủ (" + BASE.replace(/\/api$/, "") + "). " +
                "Hãy kiểm tra backend đã chạy chưa; nếu rồi, mở Console (F12) để xem chi tiết.");
        }
    }

    async function parse(response) {
        if (response.status === 204) { return null; }
        let data = null;
        const text = await response.text();
        if (text) {
            try { data = JSON.parse(text); } catch (e) { data = null; }
        }
        if (!response.ok) {
            throw new ApiError(response.status, (data && data.detail) || ("Lỗi " + response.status), data && data.errors);
        }
        return data;
    }

    // Chỉ một lần làm mới token tại một thời điểm trong cùng trang (nhiều request cùng gặp 401 sẽ chờ chung)
    let refreshing = null;
    function refreshTokens() {
        if (refreshing) { return refreshing; }
        const used = getTokens();
        if (!used || !used.refreshToken) {
            return Promise.reject(new ApiError(401, "Bạn chưa đăng nhập."));
        }
        refreshing = (async function () {
            try {
                const response = await rawFetch("/auth/refresh", { method: "POST", body: { refreshToken: used.refreshToken } }, null);
                const data = await parse(response);
                storeAuthResponse(data, isPersistent());
                return data.accessToken;
            } catch (e) {
                // Một tab khác có thể đã làm mới xong trước: dùng token mới của họ nếu có
                const latest = getTokens();
                if (latest && latest.refreshToken !== used.refreshToken) { return latest.accessToken; }
                if (e instanceof ApiError && (e.status === 401 || e.status === 403)) {
                    clearAuth();
                    window.dispatchEvent(new CustomEvent("sportpark:session-expired"));
                    throw new ApiError(401, "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
                }
                throw e;
            } finally {
                refreshing = null;
            }
        })();
        return refreshing;
    }

    // options: { method, body, auth }  (auth = false: không gắn token, không tự làm mới, dùng cho đăng nhập/đăng ký)
    async function request(path, options) {
        options = options || {};
        const useAuth = options.auth !== false;
        const tokens = useAuth ? getTokens() : null;

        let response = await rawFetch(path, options, tokens ? tokens.accessToken : null);
        if (response.status === 401 && tokens && tokens.refreshToken) {
            const newToken = await refreshTokens();
            response = await rawFetch(path, options, newToken);
        }
        return parse(response);
    }

    // Báo máy chủ thu hồi refresh token (không chờ kết quả; keepalive để request vẫn đi dù trang đang chuyển hướng)
    function logoutRequest(refreshToken) {
        if (!refreshToken) { return; }
        try {
            fetch(BASE + "/auth/logout", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ refreshToken: refreshToken }),
                keepalive: true
            }).catch(function () { /* bỏ qua */ });
        } catch (e) { /* bỏ qua */ }
    }

    return {
        BASE: BASE,
        ApiError: ApiError,
        get: function (path, opts) { return request(path, Object.assign({ method: "GET" }, opts)); },
        post: function (path, body, opts) { return request(path, Object.assign({ method: "POST", body: body }, opts)); },
        put: function (path, body, opts) { return request(path, Object.assign({ method: "PUT", body: body }, opts)); },
        patch: function (path, body, opts) { return request(path, Object.assign({ method: "PATCH", body: body }, opts)); },
        del: function (path, opts) { return request(path, Object.assign({ method: "DELETE" }, opts)); },
        getTokens: getTokens,
        getSession: getSession,
        isPersistent: isPersistent,
        storeAuthResponse: storeAuthResponse,
        updateSessionUser: updateSessionUser,
        clearAuth: clearAuth,
        logoutRequest: logoutRequest
    };
})();

// So khớp chuỗi không phân biệt hoa thường và dấu tiếng Việt: "cau giay" khớp "Cầu Giấy"
function vnNorm(text) {
    return String(text || "").normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/[đĐ]/g, "d").toLowerCase();
}

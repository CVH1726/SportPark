// Đăng nhập và phân quyền phía giao diện, dựa trên REST API của backend (xem js/api.js).
// Lưu ý: kiểm tra vai trò ở đây chỉ để ẩn/hiện giao diện. Quyền thật sự do backend quyết định
// (SecurityConfig: /api/admin/** chỉ ADMIN), nên sửa localStorage trên trình duyệt không giúp vượt quyền.
//
// Phải nạp js/api.js TRƯỚC file này.
const Auth = (function () {
    "use strict";

    // Đường dẫn tới login.html, tính theo vị trí trang hiện tại (trang admin nằm trong thư mục admin/)
    function loginPageUrl() {
        return (window.location.pathname.indexOf("/admin/") !== -1 ? "../" : "") + "login.html";
    }

    // Đăng nhập. remember = true: giữ phiên sau khi đóng trình duyệt (localStorage), ngược lại chỉ trong tab (sessionStorage).
    // Trả về Promise<session>; lỗi là Api.ApiError (status 401 sai thông tin, 403 bị khóa, 429 sai quá nhiều, 0 mất kết nối).
    async function login(email, password, remember) {
        const data = await Api.post("/auth/login", { email: String(email).trim(), password: password }, { auth: false });
        Api.storeAuthResponse(data, !!remember);
        return Api.getSession();
    }

    // Đăng ký và đăng nhập luôn (backend trả cặp token như khi đăng nhập)
    async function register(fullName, email, password, remember) {
        const data = await Api.post("/auth/register",
            { fullName: String(fullName).trim(), email: String(email).trim(), password: password }, { auth: false });
        Api.storeAuthResponse(data, !!remember);
        return Api.getSession();
    }

    // Phiên hiện tại: { id, email, name, role: "user" | "admin", avatarUrl } hoặc null
    function getSession() {
        return Api.getSession();
    }

    // Đăng xuất: báo backend thu hồi refresh token rồi xóa phiên cục bộ
    function logout() {
        const tokens = Api.getTokens();
        if (tokens && tokens.refreshToken) {
            Api.logoutRequest(tokens.refreshToken);
        }
        Api.clearAuth();
    }

    function isLoggedIn() {
        return !!getSession();
    }

    function isAdmin() {
        const s = getSession();
        return !!s && s.role === "admin";
    }

    // Gọi ở đầu trang cần đăng nhập: chưa đăng nhập thì chuyển về trang đăng nhập
    function requireLogin() {
        if (!isLoggedIn()) {
            window.location.replace(loginPageUrl() + "?need=login");
        }
    }

    // Gọi ở đầu mọi trang admin: không phải admin thì chuyển về trang đăng nhập
    function requireAdmin() {
        if (!isAdmin()) {
            window.location.replace(loginPageUrl() + "?need=admin");
        }
    }

    // Làm mới token thất bại (hết hạn 7 ngày, bị thu hồi, tài khoản bị khóa): về trang đăng nhập
    window.addEventListener("sportpark:session-expired", function () {
        window.location.replace(loginPageUrl() + "?need=expired");
    });

    return {
        login: login,
        register: register,
        getSession: getSession,
        logout: logout,
        isLoggedIn: isLoggedIn,
        isAdmin: isAdmin,
        requireLogin: requireLogin,
        requireAdmin: requireAdmin
    };
})();

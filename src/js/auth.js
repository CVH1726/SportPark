// Quản lý đăng nhập và phân quyền (user / admin) cho bản prototype.
// Lưu ý: đây là kiểm tra phía trình duyệt để demo giao diện. Khi có Spring Boot,
// việc xác thực và phân quyền phải làm ở backend (JWT/session + @PreAuthorize).
const Auth = (function () {
    const SESSION_KEY = "sportpark_session";

    // Tài khoản mẫu (thay bằng API đăng nhập khi có backend)
    const DEMO_ACCOUNTS = [
        { email: "haochuvan@example.com", password: "123456",   name: "Hào Chu Văn",   role: "user" },
        { email: "admin@sportpark.vn",    password: "admin123", name: "Quản trị viên", role: "admin" }
    ];

    function login(email, password) {
        const found = DEMO_ACCOUNTS.find(function (a) {
            return a.email.toLowerCase() === String(email).toLowerCase() && a.password === password;
        });
        if (!found) { return null; }
        const session = { email: found.email, name: found.name, role: found.role };
        localStorage.setItem(SESSION_KEY, JSON.stringify(session));
        return session;
    }

    function getSession() {
        try {
            return JSON.parse(localStorage.getItem(SESSION_KEY));
        } catch (e) {
            return null;
        }
    }

    function logout() {
        localStorage.removeItem(SESSION_KEY);
    }

    function isAdmin() {
        const s = getSession();
        return !!s && s.role === "admin";
    }

    // Gọi ở đầu mọi trang admin: không phải admin thì chuyển về trang đăng nhập
    function requireAdmin() {
        if (!isAdmin()) {
            window.location.replace("../login.html?need=admin");
        }
    }

    return { login: login, getSession: getSession, logout: logout, isAdmin: isAdmin, requireAdmin: requireAdmin, DEMO_ACCOUNTS: DEMO_ACCOUNTS };
})();

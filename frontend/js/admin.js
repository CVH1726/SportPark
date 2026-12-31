// Bộ khung dùng chung cho các trang quản trị: menu, lưu trữ, bảng CRUD, form popup.
// Dữ liệu quản trị lấy và ghi qua /api/admin/**. get() trả bản đã nạp bằng load().
const AdminStore = (function () {
    const cache = {};
    const CROWD = { QUIET: "Thoáng đãng", MODERATE: "Trung bình", CROWDED: "Đông đúc" };
    const POLICY = { OPEN: "Hoạt động công khai", APPROVAL: "Cần phê duyệt" };
    const LEVEL = { BEGINNER: "Người mới", INTERMEDIATE: "Trung bình", ADVANCED: "Nâng cao", ALL_LEVELS: "Mọi trình độ" };

    function codeOf(map, label) {
        return Object.keys(map).find(function (k) { return map[k] === label; });
    }
    function viDate(iso) { return iso ? iso.split("-").reverse().join("/") : ""; }
    function isoDate(vi) {
        if (!vi) { return null; }
        const p = String(vi).match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
        if (!p) { throw new Error("Ngày phải theo định dạng dd/mm/yyyy."); }
        return p[3] + "-" + p[2].padStart(2, "0") + "-" + p[1].padStart(2, "0");
    }
    function sportView(code) {
        const s = sportCatalog[code] || { name: code, icon: "fa-medal", color: "#64748b" };
        return { key: code, name: s.name, icon: s.icon, color: s.color };
    }

    // Đổi dữ liệu máy chủ sang dạng các trang quản trị đang dùng
    const toView = {
        activities: function (a) {
            const s = sportView(a.sport);
            return Object.assign({}, a, { date: viDate(a.date), level: a.levelLabel, icon: s.icon, badgeColor: s.color,
                costLabel: a.costAmount ? "Có phí (" + a.costAmount.toLocaleString("vi-VN") + "đ)" : "Miễn phí" });
        },
        parks: function (p) {
            const label = CROWD[p.crowdLevel] || "Trung bình";
            return Object.assign({}, p, { crowdLabel: label, crowdLevel: label.toLowerCase(), sports: p.sports.map(sportView) });
        },
        groups: function (g) {
            return Object.assign({}, g, { founded: viDate(g.foundedOn), statusLabel: POLICY[g.joinPolicy] });
        },
        news: function (n) { return Object.assign({}, n, { date: viDate(n.date) }); },
        users: function (u) {
            return Object.assign({}, u, { role: u.role.toLowerCase(), joined: viDate(u.joined), password: "" });
        }
    };

    const toPayload = {
        activities: function (a) {
            return Object.assign({}, a, { date: isoDate(a.date), level: codeOf(LEVEL, a.level) });
        },
        parks: function (p) {
            const num = function (v) { return v === "" || v === null || v === undefined ? null : Number(v); };
            return Object.assign({}, p, { crowdLevel: codeOf(CROWD, p.crowdLabel), rating: num(p.rating),
                latitude: num(p.latitude), longitude: num(p.longitude),
                sports: (p.sports || []).map(function (s) { return s.key; }) });
        },
        groups: function (g) {
            return Object.assign({}, g, { foundedOn: isoDate(g.founded), joinPolicy: codeOf(POLICY, g.statusLabel) });
        },
        news: function (n) { return Object.assign({}, n, { date: isoDate(n.date) }); },
        users: function (u) { return Object.assign({}, u, { role: u.role.toUpperCase() }); }
    };

    function load(entities) {
        return Promise.all(entities.map(function (e) {
            return Api.get("/admin/" + e).then(function (rows) { cache[e] = rows.map(toView[e]); });
        }));
    }

    return {
        load: load,
        get: function (entity) { return cache[entity] || []; },
        save: async function (entity, item, isNew) {
            const body = toPayload[entity](item);
            if (isNew) {
                await Api.post("/admin/" + entity, body);
            } else {
                await Api.put("/admin/" + entity + "/" + item.id, body);
            }
            await load([entity]);
        },
        // Xóa lần lượt; mục nào bị máy chủ từ chối thì trả về lý do
        remove: async function (entity, ids) {
            const errors = [];
            for (const id of ids) {
                try { await Api.del("/admin/" + entity + "/" + Number(id)); }
                catch (error) { errors.push({ id: String(id), message: error.message }); }
            }
            await load([entity]);
            return errors;
        },
        setStatus: async function (entity, ids, off) {
            await Api.patch("/admin/" + entity + "/status", { ids: ids.map(Number), off: off });
            await load([entity]);
        }
    };
})();

const AdminUI = (function () {
    const MENU = [
        { href: "dashboard.html",  icon: "fa-gauge-high",       label: "Tổng quan" },
        { href: "activities.html", icon: "fa-person-running",   label: "Hoạt động" },
        { href: "parks.html",      icon: "fa-tree",             label: "Công viên" },
        { href: "groups.html",     icon: "fa-users",            label: "Nhóm / CLB" },
        { href: "news.html",       icon: "fa-newspaper",        label: "Tin tức" },
        { href: "users.html",      icon: "fa-user-gear",        label: "Người dùng" }
    ];

    function esc(value) {
        return String(value === undefined || value === null ? "" : value)
            .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
    }

    function toast(message) {
        const el = document.getElementById("toast");
        const msg = document.getElementById("toastMsg");
        if (!el || !msg) { return; }
        msg.innerText = message;
        el.classList.add("show");
        setTimeout(function () { el.classList.remove("show"); }, 2500);
    }

    // Vẽ thanh bên + thanh trên cùng
    function renderShell(title, icon) {
        const session = Auth.getSession();
        const current = window.location.pathname.split("/").pop();
        document.getElementById("adminSidebar").innerHTML = `
            <div class="admin-brand">
                <div class="logo-icon"><i class="fa-solid fa-leaf"></i></div>
                <div>Sport<em>Park</em><small>Khu vực quản trị</small></div>
            </div>
            <nav class="admin-menu">
                ${MENU.map(function (m) {
                    return `<a href="${m.href}" class="${m.href === current ? "active" : ""}"><i class="fa-solid ${m.icon}"></i><span>${m.label}</span></a>`;
                }).join("")}
                <div class="menu-sep"></div>
                <a href="../index.html"><i class="fa-solid fa-arrow-up-right-from-square"></i><span>Xem trang người dùng</span></a>
            </nav>
            <div class="admin-side-foot">SportPark Admin</div>`;
        document.getElementById("adminTopbar").innerHTML = `
            <h1><i class="fa-solid ${icon}"></i> ${esc(title)}</h1>
            <div class="admin-user">
                <span class="admin-role-chip"><i class="fa-solid fa-user-shield"></i> Admin</span>
                <span>${esc(session ? session.name : "")}</span>
                <a href="#" class="ad-btn sm" onclick="AdminUI.logout(event)"><i class="fa-solid fa-right-from-bracket"></i> Đăng xuất</a>
            </div>`;
    }

    function logout(e) {
        e.preventDefault();
        Promise.resolve(Auth.logout()).finally(function () { window.location.href = "../login.html"; });
    }

    function showError(error) {
        const field = error && error.errors ? Object.values(error.errors)[0] : null;
        toast(field || (error && error.message) || "Đã có lỗi xảy ra.");
    }


    // ---------- Bảng CRUD tổng quát (bộ lọc nâng cao, sắp xếp, phân trang, thao tác hàng loạt, xuất CSV) ----------
    function viDateToISO(str) {
        const m = String(str || "").match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
        return m ? m[3] + "-" + m[2].padStart(2, "0") + "-" + m[1].padStart(2, "0") : "";
    }

    // "06:30" -> 390 phút; rỗng -> null; sai định dạng -> NaN
    function parseHHMM(text) {
        const t = String(text || "").trim();
        if (t === "") { return null; }
        const m = t.match(/^(\d{1,2}):?(\d{2})$/);
        if (!m) { return NaN; }
        const h = Number(m[1]), mi = Number(m[2]);
        return (h > 23 || mi > 59) ? NaN : h * 60 + mi;
    }

    // Nạp dữ liệu từ máy chủ rồi mới dựng trang
    function crudPage(cfg) {
        document.getElementById("adminContent").innerHTML = "<p>Đang tải dữ liệu…</p>";
        AdminStore.load([cfg.entity].concat(cfg.needs || [])).then(function () { buildCrud(cfg); }).catch(function (error) {
            document.getElementById("adminContent").innerHTML = "<p>Không tải được dữ liệu: " + esc(error.message) + "</p>";
        });
    }

    function buildCrud(cfg) {
        const idKey = "id";
        const toggle = cfg.toggle || { off: "hidden", on: "visible", offLabel: "Đã ẩn", onLabel: "Hiển thị", offIcon: "fa-eye", onIcon: "fa-eye-slash", offTip: "Hiện lại", onTip: "Ẩn" };
        const filters = cfg.filters || [];
        const sorts = cfg.sorts || [{ label: "Mặc định", cmp: function () { return 0; } }];
        const state = { keyword: "", status: "all", sort: 0, page: 1, pageSize: 10, selected: new Set(), editing: null, values: {} };
        const root = document.getElementById("adminContent");

        function list() { return AdminStore.get(cfg.entity); }
        function isOff(item) { return item.status === toggle.off || item.status === "cancelled"; }
        function idOf(item) { return String(item[idKey]); }

        function filterControl(f) {
            const id = "flt_" + f.id;
            const icon = f.icon ? `<i class="fa-solid ${f.icon}"></i> ` : "";
            if (f.type === "select") {
                const opts = typeof f.options === "function" ? f.options() : f.options;
                return `<div class="ad-field"><label for="${id}">${icon}${esc(f.label)}</label>
                    <select id="${id}" data-flt="${f.id}"><option value="">${esc(f.allLabel || "Tất cả")}</option>${opts.map(function (o) {
                        const v = typeof o === "object" ? o.value : o, l = typeof o === "object" ? o.label : o;
                        return `<option value="${esc(v)}">${esc(l)}</option>`;
                    }).join("")}</select></div>`;
            }
            if (f.type === "range") {
                return `<div class="ad-field"><label>${icon}${esc(f.label)}</label><div class="ad-pair">
                    <input type="number" min="0" step="${f.step || 1}" data-flt="${f.id}" data-part="min" placeholder="${esc(f.minPlaceholder || "Tối thiểu")}">
                    <input type="number" min="0" step="${f.step || 1}" data-flt="${f.id}" data-part="max" placeholder="${esc(f.maxPlaceholder || "Tối đa")}"></div></div>`;
            }
            if (f.type === "date") {
                return `<div class="ad-field"><label for="${id}">${icon}${esc(f.label)}</label>
                    <input type="date" id="${id}" data-flt="${f.id}"></div>`;
            }
            if (f.type === "time") {
                return `<div class="ad-field"><label>${icon}${esc(f.label)}</label><div class="ad-pair">
                    <input type="text" maxlength="5" inputmode="numeric" data-flt="${f.id}" data-part="min" placeholder="Từ (HH:MM)">
                    <input type="text" maxlength="5" inputmode="numeric" data-flt="${f.id}" data-part="max" placeholder="Đến (HH:MM)"></div>
                    <span class="hint ad-time-err" data-err="${f.id}" style="color:#f87171;display:none;">Giờ không hợp lệ (00:00 - 23:59)</span></div>`;
            }
            return "";
        }

        root.innerHTML = `
            <div class="ad-status-tabs" id="adTabs"></div>

            <section class="ad-filter-panel">
                <div class="ad-field ad-field-wide"><label for="adSearch"><i class="fa-solid fa-magnifying-glass"></i> Từ khóa</label>
                    <input type="search" id="adSearch" placeholder="Tìm theo ${esc(cfg.searchHint || "tên")}..."></div>
                ${filters.map(filterControl).join("")}
                <div class="ad-field"><label for="adSort"><i class="fa-solid fa-arrow-down-wide-short"></i> Sắp xếp</label>
                    <select id="adSort">${sorts.map(function (o, i) { return `<option value="${i}">${esc(o.label)}</option>`; }).join("")}</select></div>
                <div class="ad-field ad-field-actions"><label>&nbsp;</label>
                    <button type="button" class="ad-btn" id="adReset"><i class="fa-solid fa-rotate-left"></i> Đặt lại bộ lọc</button></div>
            </section>

            <div class="ad-toolbar">
                <span id="adCount" class="ad-count"></span>
                <span class="spacer"></span>
                <button class="ad-btn" id="adExport"><i class="fa-solid fa-file-csv"></i> Xuất CSV</button>
                ${cfg.noCreate ? "" : `<button class="ad-btn primary" id="adNew"><i class="fa-solid fa-plus"></i> Thêm ${esc(cfg.singular)}</button>`}
            </div>

            <div class="ad-bulkbar" id="adBulk" style="display:none;"></div>

            <div class="table-wrap"><table class="ad-table">
                <thead><tr><th style="width:36px;"><input type="checkbox" id="adCheckAll" title="Chọn tất cả trên trang"></th>
                    ${cfg.columns.map(function (c) { return `<th>${esc(c.label)}</th>`; }).join("")}<th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody id="adBody"></tbody>
            </table></div>
            <div class="ad-pager" id="adPager"></div>

            <div class="ad-modal-backdrop" id="adModal"><div class="ad-modal">
                <header><h3 id="adModalTitle"></h3><button class="close-x" type="button" id="adClose">&times;</button></header>
                <form id="adForm" novalidate>
                    <div class="ad-form-body" id="adFormBody"></div>
                    <div class="ad-form-foot">
                        <button type="button" class="ad-btn" id="adCancel">Hủy</button>
                        <button type="submit" class="ad-btn primary"><i class="fa-solid fa-floppy-disk"></i> Lưu</button>
                    </div>
                </form>
            </div></div>`;

        // ----- Lọc / sắp xếp -----
        function passesFilters(item) {
            const q = state.keyword.trim().toLowerCase();
            if (q && !vnNorm(cfg.searchText(item)).includes(vnNorm(q))) { return false; }
            if (state.status === "visible" && isOff(item)) { return false; }
            if (state.status === "off" && !isOff(item)) { return false; }
            for (const f of filters) {
                const v = state.values[f.id];
                if (v === undefined) { continue; }
                if (f.type === "select") {
                    if (v !== "" && !f.test(item, v)) { return false; }
                } else if (f.type === "range") {
                    const val = Number(f.get(item));
                    if (v.min !== "" && val < Number(v.min)) { return false; }
                    if (v.max !== "" && val > Number(v.max)) { return false; }
                } else if (f.type === "date") {
                    if (v !== "" && viDateToISO(f.get(item)) !== v) { return false; }
                } else if (f.type === "time") {
                    const lo = parseHHMM(v.min), hi = parseHHMM(v.max), t = f.get(item);
                    if (lo !== null && !isNaN(lo) && t.start !== null && t.start < lo) { return false; }
                    if (hi !== null && !isNaN(hi) && t.end !== null && t.end > hi) { return false; }
                }
            }
            return true;
        }

        function filteredRows() {
            const rows = list().filter(passesFilters);
            rows.sort(sorts[state.sort].cmp);
            return rows;
        }

        function activeFilterCount() {
            let n = state.keyword.trim() ? 1 : 0;
            if (state.status !== "all") { n++; }
            filters.forEach(function (f) {
                const v = state.values[f.id];
                if (v === undefined) { return; }
                if (typeof v === "string") { if (v !== "") { n++; } }
                else if (v.min !== "" || v.max !== "") { n++; }
            });
            return n;
        }

        // ----- Vẽ giao diện -----
        function renderTabs() {
            const all = list();
            const off = all.filter(isOff).length;
            const tabs = [["all", "Tất cả", all.length], ["visible", toggle.onLabel, all.length - off], ["off", toggle.offLabel, off]];
            document.getElementById("adTabs").innerHTML = tabs.map(function (t) {
                return `<button type="button" class="ad-tab ${state.status === t[0] ? "active" : ""}" data-status="${t[0]}">${t[1]} <span>${t[2]}</span></button>`;
            }).join("");
        }

        function renderBulk() {
            const bar = document.getElementById("adBulk");
            const n = state.selected.size;
            if (n === 0) { bar.style.display = "none"; return; }
            bar.style.display = "flex";
            bar.innerHTML = `<strong>Đã chọn ${n} ${esc(cfg.singular)}</strong><span class="spacer"></span>
                <button class="ad-btn sm" data-bulk="on"><i class="fa-solid ${toggle.offIcon}"></i> ${esc(toggle.offTip)}</button>
                <button class="ad-btn sm" data-bulk="off"><i class="fa-solid ${toggle.onIcon}"></i> ${esc(toggle.onTip)}</button>
                ${cfg.deletable ? '<button class="ad-btn sm" data-bulk="delete" style="color:#f87171;"><i class="fa-solid fa-trash"></i> Xóa</button>' : ""}
                <button class="ad-btn sm" data-bulk="clear">Bỏ chọn</button>`;
        }

        function renderPager(total) {
            const pages = Math.max(1, Math.ceil(total / state.pageSize));
            if (state.page > pages) { state.page = pages; }
            const from = total === 0 ? 0 : (state.page - 1) * state.pageSize + 1;
            const to = Math.min(total, state.page * state.pageSize);
            let nums = "";
            const start = Math.max(1, Math.min(state.page - 2, pages - 4)), end = Math.min(pages, start + 4);
            for (let i = start; i <= end; i++) {
                nums += `<button type="button" class="ad-page ${i === state.page ? "active" : ""}" data-page="${i}">${i}</button>`;
            }
            document.getElementById("adPager").innerHTML = `
                <span>Hiển thị ${from}–${to} / ${total}</span><span class="spacer"></span>
                <label style="display:flex;align-items:center;gap:6px;">Dòng/trang
                    <select id="adPageSize">${[10, 20, 50].map(function (n) { return `<option ${n === state.pageSize ? "selected" : ""}>${n}</option>`; }).join("")}</select></label>
                <button type="button" class="ad-page" data-page="${state.page - 1}" ${state.page <= 1 ? "disabled" : ""}><i class="fa-solid fa-chevron-left"></i></button>
                ${nums}
                <button type="button" class="ad-page" data-page="${state.page + 1}" ${state.page >= pages ? "disabled" : ""}><i class="fa-solid fa-chevron-right"></i></button>`;
        }

        function render() {
            renderTabs();
            const rows = filteredRows();
            const total = rows.length;
            const nActive = activeFilterCount();
            document.getElementById("adCount").innerHTML = `<strong>${total}</strong> / ${list().length} ${esc(cfg.singular)}` +
                (nActive ? ` · <span class="ad-filter-badge">${nActive} bộ lọc đang bật</span>` : "");
            const pageRows = rows.slice((state.page - 1) * state.pageSize, state.page * state.pageSize);
            const body = document.getElementById("adBody");
            if (pageRows.length === 0) {
                body.innerHTML = `<tr><td class="empty-row" colspan="${cfg.columns.length + 3}">Không có dữ liệu phù hợp với bộ lọc.</td></tr>`;
            } else {
                body.innerHTML = pageRows.map(function (item) {
                    const off = isOff(item), id = esc(idOf(item));
                    return `<tr class="${state.selected.has(idOf(item)) ? "selected" : ""}">
                        <td><input type="checkbox" data-sel="${id}" ${state.selected.has(idOf(item)) ? "checked" : ""}></td>
                        ${cfg.columns.map(function (c) { return `<td>${c.render(item)}</td>`; }).join("")}
                        <td><span class="tag ${off ? "off" : "ok"}">${item.status === "cancelled" ? "Đã hủy" : (off ? toggle.offLabel : toggle.onLabel)}</span></td>
                        <td><div class="actions">
                            <button class="ad-btn sm" data-act="edit" data-id="${id}" title="Sửa"><i class="fa-solid fa-pen"></i></button>
                            ${item.status === "cancelled" ? "" : `<button class="ad-btn sm" data-act="toggle" data-id="${id}" title="${off ? toggle.offTip : toggle.onTip}"><i class="fa-solid ${off ? toggle.offIcon : toggle.onIcon}"></i></button>`}
                            ${cfg.deletable ? `<button class="ad-btn sm" data-act="delete" data-id="${id}" title="Xóa" style="color:#f87171;"><i class="fa-solid fa-trash"></i></button>` : ""}
                        </div></td></tr>`;
                }).join("");
            }
            const checkAll = document.getElementById("adCheckAll");
            checkAll.checked = pageRows.length > 0 && pageRows.every(function (r) { return state.selected.has(idOf(r)); });
            renderBulk();
            renderPager(total);
        }

        // ----- Xuất CSV (theo kết quả đang lọc) -----
        function exportCsv() {
            const rows = filteredRows();
            const cell = function (v) { let text = String(Array.isArray(v) ? v.join(" | ") : (v === undefined || v === null ? "" : v));
                if (/^[=+\-@\t\r]/.test(text)) { text = "'" + text; }
                return '"' + text.replace(/"/g, '""') + '"'; };
            const fields = cfg.fields.filter(function (f) { return f.type !== "sports" && f.type !== "password"; });
            const head = fields.map(function (f) { return cell(f.label); }).concat([cell("Trạng thái")]).join(",");
            const lines = rows.map(function (item) {
                return fields.map(function (f) { return cell(item[f.csvKey || f.name]); }).concat([cell(isOff(item) ? toggle.offLabel : toggle.onLabel)]).join(",");
            });
            const blob = new Blob(["\uFEFF" + [head].concat(lines).join("\r\n")], { type: "text/csv;charset=utf-8;" });
            const a = document.createElement("a");
            a.href = URL.createObjectURL(blob);
            a.download = cfg.entity + "_" + new Date().toISOString().slice(0, 10) + ".csv";
            document.body.appendChild(a); a.click(); a.remove();
            toast("Đã xuất " + rows.length + " dòng");
        }

        // ----- Form thêm / sửa -----
        function fieldHtml(f, value) {
            const id = "f_" + f.name;
            const label = `<label for="${id}">${esc(f.label)}${f.required ? ' <span class="req">*</span>' : ""}</label>`;
            const hint = f.hint ? `<span class="hint">${esc(f.hint)}</span>` : "";
            let input = "";
            if (f.type === "textarea") {
                input = `<textarea id="${id}" name="${f.name}">${esc(value)}</textarea>`;
            } else if (f.type === "lines") {
                input = `<textarea id="${id}" name="${f.name}">${esc((value || []).join("\n"))}</textarea>`;
            } else if (f.type === "select") {
                const opts = (typeof f.options === "function" ? f.options() : f.options);
                input = `<select id="${id}" name="${f.name}">${opts.map(function (o) {
                    const v = typeof o === "object" ? o.value : o;
                    const l = typeof o === "object" ? o.label : o;
                    return `<option value="${esc(v)}" ${String(v) === String(value) ? "selected" : ""}>${esc(l)}</option>`;
                }).join("")}</select>`;
            } else if (f.type === "sports") {
                const chosen = (value || []).map(function (s) { return s.key; });
                input = `<div style="display:flex;flex-wrap:wrap;gap:8px 14px;">${Object.keys(sportCatalog).map(function (k) {
                    return `<label style="font-weight:500;color:var(--text-main);font-size:13px;display:flex;gap:6px;align-items:center;"><input type="checkbox" name="${f.name}" value="${esc(k)}" ${chosen.includes(k) ? "checked" : ""}> ${esc(sportCatalog[k].name)}</label>`;
                }).join("")}</div>`;
            } else {
                input = `<input id="${id}" name="${f.name}" type="${f.type === "number" || f.type === "password" ? f.type : "text"}" ${f.type === "password" ? 'autocomplete="new-password"' : ""} ${f.step ? `step="${f.step}"` : ""} value="${esc(value)}">`;
            }
            return `<div class="ad-field ${f.full ? "full" : ""}">${label}${input}${hint}</div>`;
        }

        function openForm(item) {
            state.editing = item;
            const data = item || cfg.defaults();
            document.getElementById("adModalTitle").innerText = (item ? "Sửa " : "Thêm ") + cfg.singular;
            document.getElementById("adFormBody").innerHTML = cfg.fields.map(function (f) { return fieldHtml(f, data[f.name]); }).join("");
            document.getElementById("adModal").classList.add("open");
        }
        function closeForm() { document.getElementById("adModal").classList.remove("open"); }

        function readForm() {
            const out = {};
            const form = document.getElementById("adForm");
            for (const f of cfg.fields) {
                if (f.type === "sports") {
                    out[f.name] = Array.from(form.querySelectorAll(`input[name="${f.name}"]:checked`)).map(function (c) {
                        const s = sportCatalog[c.value];
                        return { key: s.key, name: s.name, icon: s.icon, color: s.color };
                    });
                    continue;
                }
                let v = form.elements[f.name].value;
                if (f.type === "number") { v = v === "" ? 0 : Number(v); }
                else if (f.type === "lines") { v = v.split("\n").map(function (x) { return x.trim(); }).filter(Boolean); }
                else if (f.type !== "password") { v = v.trim(); }
                if (f.required && (v === "" || (Array.isArray(v) && v.length === 0))) {
                    toast("Vui lòng nhập: " + f.label);
                    form.elements[f.name].focus();
                    return null;
                }
                out[f.name] = v;
            }
            return out;
        }

        async function onSubmit(e) {
            e.preventDefault();
            const values = readForm();
            if (!values) { return; }
            const isNew = !state.editing;
            const item = Object.assign({}, state.editing || cfg.defaults(), values);
            const button = document.querySelector('#adForm button[type="submit"]');
            button.disabled = true;
            try {
                await AdminStore.save(cfg.entity, item, isNew);
                toast((isNew ? "Đã thêm " : "Đã cập nhật ") + cfg.singular);
                closeForm();
                render();
            } catch (error) {
                showError(error);
            } finally {
                button.disabled = false;
            }
        }

        function changeStatus(ids, off, message) {
            AdminStore.setStatus(cfg.entity, ids, off).then(function () {
                state.selected = new Set();
                toast(message);
                render();
            }).catch(showError);
        }

        async function removeItems(ids) {
            const one = ids.length === 1 ? list().find(function (x) { return idOf(x) === String(ids[0]); }) : null;
            const what = one ? cfg.singular + ' "' + (one.name || one.title) + '"' : ids.length + " " + cfg.singular;
            if (!window.confirm("Xóa vĩnh viễn " + what + "? Thao tác này không thể hoàn tác.")) { return; }
            try {
                const errors = await AdminStore.remove(cfg.entity, ids);
                state.selected = new Set();
                render();
                const done = ids.length - errors.length;
                if (errors.length === 0) { toast("Đã xóa " + done + " " + cfg.singular); }
                else { window.alert("Đã xóa " + done + "/" + ids.length + ".\n" + errors.map(function (e) { return e.message; }).join("\n")); }
            } catch (error) {
                showError(error);
            }
        }

        // ----- Sự kiện -----
        function setValue(el) {
            const id = el.dataset.flt;
            const f = filters.find(function (x) { return x.id === id; });
            if (!f) { return; }
            if (f.type === "range" || f.type === "time") {
                const cur = state.values[id] || { min: "", max: "" };
                cur[el.dataset.part] = el.value.trim();
                state.values[id] = cur;
                if (f.type === "time") {
                    const bad = isNaN(parseHHMM(cur.min)) || isNaN(parseHHMM(cur.max));
                    const err = root.querySelector(`[data-err="${id}"]`);
                    if (err) { err.style.display = bad ? "block" : "none"; }
                }
            } else {
                state.values[id] = el.value;
            }
        }

        function bulkChange(act) {
            if (act === "clear") { state.selected = new Set(); render(); return; }
            const ids = Array.from(state.selected);
            if (act === "delete") { removeItems(ids); return; }
            changeStatus(ids, act === "off", "Đã cập nhật " + ids.length + " " + cfg.singular);
        }

        root.addEventListener("input", function (e) {
            if (e.target.id === "adSearch") { state.keyword = e.target.value; state.page = 1; render(); }
            else if (e.target.dataset && e.target.dataset.flt) { setValue(e.target); state.page = 1; render(); }
        });
        root.addEventListener("change", function (e) {
            if (e.target.id === "adSort") { state.sort = Number(e.target.value); render(); }
            else if (e.target.id === "adPageSize") { state.pageSize = Number(e.target.value); state.page = 1; render(); }
            else if (e.target.id === "adCheckAll") {
                const rows = filteredRows().slice((state.page - 1) * state.pageSize, state.page * state.pageSize);
                rows.forEach(function (r) { if (e.target.checked) { state.selected.add(idOf(r)); } else { state.selected.delete(idOf(r)); } });
                render();
            } else if (e.target.dataset && e.target.dataset.sel !== undefined) {
                if (e.target.checked) { state.selected.add(e.target.dataset.sel); } else { state.selected.delete(e.target.dataset.sel); }
                render();
            }
        });
        root.addEventListener("click", function (e) {
            const tab = e.target.closest("[data-status]");
            if (tab) { state.status = tab.dataset.status; state.page = 1; render(); return; }
            const pg = e.target.closest("[data-page]");
            if (pg && !pg.disabled) { state.page = Number(pg.dataset.page); render(); return; }
            const bulk = e.target.closest("[data-bulk]");
            if (bulk) { bulkChange(bulk.dataset.bulk); return; }
            const btn = e.target.closest("button[data-act]");
            if (!btn) { return; }
            const all = list();
            const item = all.find(function (x) { return idOf(x) === btn.dataset.id; });
            if (!item) { return; }
            if (btn.dataset.act === "edit") { openForm(item); }
            if (btn.dataset.act === "delete") { removeItems([item.id]); }
            if (btn.dataset.act === "toggle") {
                const off = !isOff(item);
                changeStatus([item.id], off, "Đã chuyển sang: " + (off ? toggle.offLabel : toggle.onLabel));
            }
        });
        document.getElementById("adReset").addEventListener("click", function () {
            state.keyword = ""; state.status = "all"; state.values = {}; state.page = 1; state.sort = 0;
            root.querySelectorAll("[data-flt]").forEach(function (el) { el.value = ""; });
            root.querySelectorAll("[data-err]").forEach(function (el) { el.style.display = "none"; });
            document.getElementById("adSearch").value = "";
            document.getElementById("adSort").value = "0";
            render();
        });
        document.getElementById("adExport").addEventListener("click", exportCsv);
        if (!cfg.noCreate) { document.getElementById("adNew").addEventListener("click", function () { openForm(null); }); }
        document.getElementById("adClose").addEventListener("click", closeForm);
        document.getElementById("adCancel").addEventListener("click", closeForm);
        document.getElementById("adModal").addEventListener("click", function (e) { if (e.target.id === "adModal") { closeForm(); } });
        document.getElementById("adForm").addEventListener("submit", onSubmit);
        render();
    }

    function slugify(text) {
        return String(text).toLowerCase()
            .normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/đ/g, "d")
            .replace(/[^a-z0-9]+/g, "-").replace(/^-+|-+$/g, "");
    }

    return { renderShell: renderShell, crudPage: crudPage, parseHHMM: parseHHMM, esc: esc, toast: toast, logout: logout, showError: showError, slugify: slugify };
})();

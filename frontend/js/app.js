/* ============================================================
   HOSTEL-MESS – APP LOGIC
   Single page app: Student, Kitchen and Admin dashboards.
   All data comes from the Spring Boot REST API (see api.js).
   ============================================================ */

/* ---------- CONSTANTS & STATE ---------- */
const MEALS = ["BREAKFAST", "LUNCH", "DINNER"];
const MEAL_LABEL = { BREAKFAST: "Breakfast", LUNCH: "Lunch", DINNER: "Dinner" };
const MEAL_ICON = { BREAKFAST: "☕", LUNCH: "🍛", DINNER: "🌙" };
const STATUS_LABEL = { PENDING: "Pending", COOKING: "Cooking", READY: "Ready", SERVED: "Served", SKIPPED: "Skipped" };
const KITCHEN_STATUSES = ["PENDING", "COOKING", "READY", "SERVED"];

const state = {
  user: null,
  meta: null,
  tab: null,
  date: null // selected date (YYYY-MM-DD)
};

const TABS = {
  STUDENT: [["meals", "My Meals"], ["history", "History"], ["profile", "Profile"]],
  KITCHEN: [["dashboard", "Dashboard"], ["menu", "Menu Planner"], ["orders", "Orders"], ["feedback", "Feedback"], ["notices", "Notices"], ["profile", "Profile"]],
  ADMIN: [["reports", "Reports"], ["users", "Users"], ["dashboard", "Kitchen"], ["menu", "Menu Planner"], ["orders", "Orders"], ["feedback", "Feedback"], ["notices", "Notices"], ["profile", "Profile"]]
};

/* ---------- SMALL HELPERS ---------- */
const $ = id => document.getElementById(id);
const view = () => $("appView");

function escapeHtml(s) {
  return String(s ?? "").replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function toast(msg, type = "ok") {
  const t = $("toast");
  t.textContent = msg;
  t.className = "toast show " + type;
  clearTimeout(toast._t);
  toast._t = setTimeout(() => (t.className = "toast"), 3000);
}

function addDays(iso, n) {
  const d = new Date(iso + "T00:00:00");
  d.setDate(d.getDate() + n);
  return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
}

function fmtDate(iso, opts = { weekday: "short", day: "numeric", month: "short" }) {
  return new Date(iso + "T00:00:00").toLocaleDateString("en-IN", opts);
}

function fmtDateTime(instant) {
  return instant ? new Date(instant).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" }) : "";
}

function today() { return state.meta.today; }

function stars(n) {
  return n ? "★".repeat(n) + "☆".repeat(5 - n) : "—";
}

function pill(status) {
  return status ? `<span class="pill ${status.toLowerCase()}">${STATUS_LABEL[status]}</span>` : "";
}

async function run(fn, okMsg) {
  try {
    const r = await fn();
    if (okMsg) toast(okMsg);
    return r;
  } catch (e) {
    toast(e.message, "err");
    throw e;
  }
}

function dateInput(id, value, onchange) {
  return `<input type="date" id="${id}" value="${value}" onchange="${onchange}">`;
}

/* ============================================================
   STARTUP & AUTH
   ============================================================ */
async function init() {
  window.addEventListener("hm:logout", () => { toast("Session expired, please log in again", "err"); showLogin(); });
  try {
    state.meta = await Api.get("/api/meta");
  } catch (e) {
    $("loading").textContent = e.message;
    return;
  }
  $("loading").classList.add("hidden");
  state.date = today();

  if (Api.token()) {
    try {
      state.user = await Api.get("/api/auth/me");
      return startApp();
    } catch { Api.clearSession(); }
  }
  showLogin();
}

function showLogin() {
  state.user = null;
  $("appView").classList.add("hidden");
  $("nav").classList.add("hidden");
  $("logoutBtn").classList.add("hidden");
  $("loginView").classList.remove("hidden");
  $("topUser").textContent = "Online Food Managing System";
}

function showAuthTab(tab) {
  $("signinTab").classList.toggle("active", tab === "signin");
  $("registerTab").classList.toggle("active", tab === "register");
  $("signinForm").classList.toggle("hidden", tab !== "signin");
  $("registerForm").classList.toggle("hidden", tab !== "register");
  $("loginError").textContent = "";
}

function fillDemo(username) {
  $("username").value = username;
  $("password").value = "1234";
}

async function login(e) {
  e.preventDefault();
  $("loginError").textContent = "";
  try {
    const auth = await Api.post("/api/auth/login", {
      username: $("username").value.trim(),
      password: $("password").value
    });
    Api.saveSession(auth);
    state.user = auth.user;
    $("password").value = "";
    startApp();
  } catch (err) {
    $("loginError").textContent = err.message;
  }
}

async function register(e) {
  e.preventDefault();
  $("loginError").textContent = "";
  try {
    const auth = await Api.post("/api/auth/register", {
      name: $("regName").value.trim(),
      username: $("regUsername").value.trim(),
      roomNumber: $("regRoom").value.trim(),
      email: $("regEmail").value.trim() || null,
      password: $("regPassword").value
    });
    Api.saveSession(auth);
    state.user = auth.user;
    $("registerForm").reset();
    toast("Account created. Welcome, " + auth.user.name + "!");
    startApp();
  } catch (err) {
    $("loginError").textContent = err.message;
  }
}

function logout() {
  Api.clearSession();
  showLogin();
}

function startApp() {
  const u = state.user;
  $("loginView").classList.add("hidden");
  $("appView").classList.remove("hidden");
  $("logoutBtn").classList.remove("hidden");
  $("topUser").textContent = u.name + " · " + u.role.charAt(0) + u.role.slice(1).toLowerCase();
  const tabs = TABS[u.role];
  $("nav").innerHTML = tabs.map(([k, label]) =>
    `<button data-tab="${k}" onclick="go('${k}')">${label}</button>`).join("");
  $("nav").classList.remove("hidden");
  const fromHash = location.hash.slice(1);
  go(tabs.some(t => t[0] === fromHash) ? fromHash : tabs[0][0]);
}

function go(tab) {
  state.tab = tab;
  history.replaceState(null, "", "#" + tab);
  document.querySelectorAll("#nav button").forEach(b => b.classList.toggle("active", b.dataset.tab === tab));
  const pages = {
    meals: renderStudentMeals, history: renderHistory, profile: renderProfile,
    dashboard: renderKitchenDashboard, menu: renderMenuPlanner, orders: renderOrders,
    feedback: renderFeedback, notices: renderNotices, reports: renderReports, users: renderUsers
  };
  view().innerHTML = `<div class="loading">Loading…</div>`;
  pages[tab]().catch(e => { view().innerHTML = `<div class="card error">${escapeHtml(e.message)}</div>`; });
}

function pageHead(title, subtitle, right = "") {
  return `<div class="welcome">
    <div><h1>${title}</h1><p class="muted">${subtitle}</p></div>
    <div class="head-actions">${right}</div>
  </div>`;
}

/* ============================================================
   NOTICES (shown on dashboards)
   ============================================================ */
async function noticesBox(limit = 3) {
  const list = await Api.get("/api/notices");
  if (!list.length) return "";
  return `<div class="notices">${list.slice(0, limit).map(n => `
    <div class="notice ${n.important ? "important" : ""}">
      <b>${n.important ? "📢 " : ""}${escapeHtml(n.title)}</b>
      <span>${escapeHtml(n.message)}</span>
      <small class="muted">${escapeHtml(n.createdBy || "")} · ${fmtDateTime(n.createdAt)}</small>
    </div>`).join("")}</div>`;
}

/* ============================================================
   STUDENT
   ============================================================ */
async function renderStudentMeals() {
  const date = state.date;
  const [day, notices] = await Promise.all([
    Api.get("/api/student/day?date=" + date),
    noticesBox(2)
  ]);

  const days = [];
  for (let i = 0; i <= state.meta.bookingDaysAhead; i++) days.push(addDays(today(), i));
  if (!days.includes(date)) days.unshift(date);

  const strip = days.map(d => `
    <button class="day ${d === date ? "active" : ""}" onclick="pickDate('${d}')">
      <small>${d === today() ? "Today" : fmtDate(d, { weekday: "short" })}</small>
      <b>${fmtDate(d, { day: "numeric" })}</b>
      <small>${fmtDate(d, { month: "short" })}</small>
    </button>`).join("");

  const cutoffNote = state.meta.cutoffEnabled
    ? `Booking closes for today at: Breakfast ${state.meta.cutoffs.BREAKFAST}, Lunch ${state.meta.cutoffs.LUNCH}, Dinner ${state.meta.cutoffs.DINNER}.`
    : "You can change your choice until the kitchen starts cooking.";

  const cards = day.meals.map(m => {
    const items = m.items ? escapeHtml(m.items) : `<i class="muted">Menu not updated yet</i>`;
    let body;
    if (m.response) {
      const label = m.response === "ORDER" ? "Ordered · " + STATUS_LABEL[m.status] : "Skipped";
      body = `<span class="status ${m.response === "SKIP" ? "skipped" : ""}">${label}</span>`;
      if (!m.locked) {
        body += `<div class="actions">${m.response === "ORDER"
          ? `<button class="skip" onclick="respond('${m.mealType}','SKIP')">Cancel &amp; Skip</button>`
          : `<button class="primary" onclick="respond('${m.mealType}','ORDER')">Order instead</button>`}</div>`;
      }
    } else if (!m.locked) {
      body = `<div class="actions">
        <button class="primary" onclick="respond('${m.mealType}','ORDER')">Order</button>
        <button class="skip" onclick="respond('${m.mealType}','SKIP')">Skip</button>
      </div>`;
    } else {
      body = `<span class="status skipped">No response</span>`;
    }
    if (m.locked && m.lockReason) body += `<p class="lock">🔒 ${escapeHtml(m.lockReason)}</p>`;

    const canRate = m.response === "ORDER" && date <= today();
    const rating = canRate ? `
      <div class="rate">
        <span class="muted">Rate this meal:</span>
        <span class="stars">${[1, 2, 3, 4, 5].map(i =>
          `<button class="${m.myRating >= i ? "on" : ""}" title="${i} star" onclick="rate('${m.mealType}',${i})">★</button>`).join("")}</span>
        ${m.myComment ? `<small class="muted">“${escapeHtml(m.myComment)}”</small>` : ""}
      </div>` : "";

    return `<article class="meal ${m.mealType.toLowerCase()}">
      <h3>${MEAL_ICON[m.mealType]} ${MEAL_LABEL[m.mealType]}</h3>
      <p>${items}</p>
      ${body}
      ${rating}
    </article>`;
  }).join("");

  const counted = day.meals.filter(m => m.response);
  const summary = counted.length
    ? counted.map(m => `<p><b>${MEAL_LABEL[m.mealType]}:</b> ${m.response === "ORDER" ? "Ordered" : "Skipped"} ${m.response === "ORDER" ? "· " + STATUS_LABEL[m.status] : ""}</p>`).join("")
    : "No activity yet. Choose Order or Skip above.";

  view().innerHTML = `
    ${pageHead(date === today() ? "Today's Menu" : "Menu for " + fmtDate(date, { weekday: "long", day: "numeric", month: "long" }),
      "Choose your meals. " + cutoffNote)}
    ${notices}
    <div class="day-strip">${strip}</div>
    <div class="meal-grid">${cards}</div>
    <div class="card">
      <h3>My meal activity · ${fmtDate(date)}</h3>
      <div class="muted">${summary}</div>
    </div>`;
}

function pickDate(d) {
  state.date = d;
  go(state.tab);
}

async function respond(mealType, response) {
  await run(() => Api.post("/api/orders", { date: state.date, mealType, response }),
    MEAL_LABEL[mealType] + (response === "ORDER" ? " ordered" : " skipped"));
  renderStudentMeals();
}

async function rate(mealType, rating) {
  const comment = prompt("Any comment for the kitchen? (optional)") ?? "";
  await run(() => Api.post("/api/feedback", { date: state.date, mealType, rating, comment }), "Thanks for your feedback!");
  renderStudentMeals();
}

async function renderHistory() {
  const list = await Api.get("/api/student/history?days=30");
  const ordered = list.filter(h => h.response === "ORDER").length;
  const skipped = list.length - ordered;
  view().innerHTML = `
    ${pageHead("My History", "Your meals in the last 30 days and upcoming plan")}
    <div class="stats">
      <div class="stat">Meals ordered<b>${ordered}</b></div>
      <div class="stat">Meals skipped<b>${skipped}</b></div>
      <div class="stat">Food saved<b>${skipped}</b><small class="muted">plates not wasted</small></div>
    </div>
    <div class="card">${list.length ? `
      <div class="table-wrap"><table>
        <thead><tr><th>Date</th><th>Meal</th><th>Response</th><th>Status</th><th>My rating</th></tr></thead>
        <tbody>${list.map(h => `<tr>
          <td>${fmtDate(h.date)}</td><td>${MEAL_LABEL[h.mealType]}</td>
          <td>${h.response === "ORDER" ? "Ordered" : "Skipped"}</td>
          <td>${pill(h.status)}</td><td class="gold">${stars(h.rating)}</td></tr>`).join("")}
        </tbody></table></div>` : `<p class="muted">No meals yet.</p>`}
    </div>`;
}

/* ============================================================
   PROFILE (all roles)
   ============================================================ */
async function renderProfile() {
  const u = await Api.get("/api/auth/me");
  view().innerHTML = `
    ${pageHead("My Profile", "Update your details and password")}
    <div class="grid-2">
      <form class="card" onsubmit="saveProfile(event)">
        <h2>Details</h2>
        <label>Username</label><input value="${escapeHtml(u.username)}" disabled>
        <label for="pName">Full name</label><input id="pName" required maxlength="100" value="${escapeHtml(u.name)}">
        <label for="pEmail">Email</label><input id="pEmail" type="email" value="${escapeHtml(u.email || "")}">
        ${u.role === "STUDENT" ? `<label for="pRoom">Room number</label><input id="pRoom" required maxlength="10" value="${escapeHtml(u.roomNumber || "")}">` : ""}
        <button class="primary full" type="submit">Save details</button>
      </form>
      <form class="card" onsubmit="changePassword(event)">
        <h2>Change password</h2>
        <label for="pCur">Current password</label><input id="pCur" type="password" required>
        <label for="pNew">New password</label><input id="pNew" type="password" required minlength="6">
        <button class="primary full" type="submit">Update password</button>
      </form>
    </div>`;
}

async function saveProfile(e) {
  e.preventDefault();
  const u = await run(() => Api.put("/api/profile", {
    name: $("pName").value.trim(),
    email: $("pEmail").value.trim() || null,
    roomNumber: $("pRoom") ? $("pRoom").value.trim() : null
  }), "Profile updated");
  state.user = u;
  localStorage.setItem(USER_KEY, JSON.stringify(u));
  $("topUser").textContent = u.name + " · " + u.role.charAt(0) + u.role.slice(1).toLowerCase();
}

async function changePassword(e) {
  e.preventDefault();
  await run(() => Api.put("/api/profile/password", {
    currentPassword: $("pCur").value, newPassword: $("pNew").value
  }), "Password changed");
  e.target.reset();
}

/* ============================================================
   KITCHEN
   ============================================================ */
async function renderKitchenDashboard() {
  const date = state.date;
  const [s, notices] = await Promise.all([Api.get("/api/kitchen/summary?date=" + date), noticesBox(2)]);

  const cards = s.meals.map(m => {
    const prepared = m.ordered ? Math.round(100 * (m.ready + m.served) / m.ordered) : 0;
    return `<div class="stat meal-stat ${m.mealType.toLowerCase()}">
      <div class="stat-head">${MEAL_ICON[m.mealType]} ${MEAL_LABEL[m.mealType]}</div>
      <b>${m.ordered}</b>
      <small class="muted">plates to cook</small>
      <p class="menu-line">${m.items ? escapeHtml(m.items) : "<i>Menu not set</i>"}</p>
      <div class="mini">
        <span>Skipped <b>${m.skipped}</b></span>
        <span>No reply <b>${m.noResponse}</b></span>
        <span>Rating <b>${m.avgRating ?? "—"}</b></span>
      </div>
      <div class="progress" title="${prepared}% ready or served"><div style="width:${prepared}%"></div></div>
      <div class="mini">
        <span>${pill("PENDING")} ${m.pending}</span><span>${pill("COOKING")} ${m.cooking}</span>
        <span>${pill("READY")} ${m.ready}</span><span>${pill("SERVED")} ${m.served}</span>
      </div>
      <div class="bulk">
        ${["COOKING", "READY", "SERVED"].map(st =>
          `<button class="small-btn" ${m.ordered ? "" : "disabled"} onclick="bulkStatus('${m.mealType}','${st}')">All ${STATUS_LABEL[st]}</button>`).join("")}
      </div>
    </div>`;
  }).join("");

  view().innerHTML = `
    ${pageHead("Kitchen Dashboard", `Meal count and preparation for ${fmtDate(date, { weekday: "long", day: "numeric", month: "long" })} · ${s.totalStudents} active students`,
      dateInput("kDate", date, "pickDate(this.value)") +
      `<button class="outline" onclick="go('dashboard')">↻ Refresh</button>`)}
    ${notices}
    <div class="stats">${cards}</div>`;
}

async function bulkStatus(mealType, status) {
  if (!confirm(`Mark all ${MEAL_LABEL[mealType]} orders as ${STATUS_LABEL[status]}?`)) return;
  const r = await run(() => Api.patch("/api/kitchen/orders/bulk-status", { date: state.date, mealType, status }));
  toast(r.updated + " orders updated");
  go(state.tab);
}

async function renderMenuPlanner() {
  const start = state.date;
  const week = await Api.get("/api/menus/week?start=" + start);
  view().innerHTML = `
    ${pageHead("Menu Planner", "Plan the menu for the next 7 days. Students see changes instantly.",
      dateInput("mDate", start, "pickDate(this.value)"))}
    <div class="week">${week.map(d => `
      <div class="card day-card ${d.date === today() ? "is-today" : ""}">
        <h3>${fmtDate(d.date, { weekday: "long", day: "numeric", month: "short" })} ${d.date === today() ? '<span class="pill ready">Today</span>' : ""}</h3>
        ${d.meals.map(m => `
          <div class="menu-row">
            <label>${MEAL_ICON[m.mealType]} ${MEAL_LABEL[m.mealType]}</label>
            <div class="form-row">
              <input id="menu-${d.date}-${m.mealType}" maxlength="500" placeholder="e.g. Poha, Tea, Banana" value="${escapeHtml(m.items || "")}">
              <button class="primary" onclick="saveMenu('${d.date}','${m.mealType}')">Save</button>
            </div>
            ${m.updatedBy ? `<small class="muted">Updated by ${escapeHtml(m.updatedBy)} · ${fmtDateTime(m.updatedAt)}</small>` : ""}
          </div>`).join("")}
      </div>`).join("")}
    </div>`;
}

async function saveMenu(date, mealType) {
  const items = $(`menu-${date}-${mealType}`).value.trim();
  if (!items) return toast("Please enter menu items", "err");
  await run(() => Api.put("/api/menus", { date, mealType, items }), MEAL_LABEL[mealType] + " menu saved for " + fmtDate(date));
}

async function renderOrders() {
  const date = state.date;
  const meal = renderOrders.meal || "";
  const status = renderOrders.status || "";
  let q = "/api/kitchen/orders?date=" + date;
  if (meal) q += "&mealType=" + meal;
  if (status) q += "&status=" + status;
  const list = await Api.get(q);

  const opts = (values, labels, sel) => values.map(v => `<option value="${v}" ${v === sel ? "selected" : ""}>${labels[v] || "All"}</option>`).join("");

  view().innerHTML = `
    ${pageHead("Orders and status", `${list.length} responses on ${fmtDate(date, { weekday: "long", day: "numeric", month: "long" })}`,
      dateInput("oDate", date, "pickDate(this.value)") +
      `<button class="outline" onclick="exportCsv()">⬇ Export CSV</button>`)}
    <div class="card">
      <div class="filters">
        <select onchange="renderOrders.meal=this.value; go('orders')">${opts(["", ...MEALS], MEAL_LABEL, meal)}</select>
        <select onchange="renderOrders.status=this.value; go('orders')">${opts(["", ...KITCHEN_STATUSES, "SKIPPED"], STATUS_LABEL, status)}</select>
        <input id="oSearch" placeholder="Search student or room…" oninput="filterRows(this.value)">
      </div>
      ${list.length ? `<div class="table-wrap"><table id="ordersTable">
        <thead><tr><th>Student</th><th>Room</th><th>Meal</th><th>Response</th><th>Status</th><th>Update</th></tr></thead>
        <tbody>${list.map(o => `<tr>
          <td>${escapeHtml(o.studentName)}<br><small class="muted">@${escapeHtml(o.username)}</small></td>
          <td>${escapeHtml(o.roomNumber || "—")}</td>
          <td>${MEAL_LABEL[o.mealType]}</td>
          <td>${o.response === "ORDER" ? "Order" : "Skip"}</td>
          <td>${pill(o.status)}</td>
          <td>${o.response === "ORDER"
            ? KITCHEN_STATUSES.filter(s => s !== o.status).map(s =>
                `<button class="small-btn" onclick="setStatus(${o.id},'${s}')">${STATUS_LABEL[s]}</button>`).join("")
            : "—"}</td></tr>`).join("")}
        </tbody></table></div>` : `<p class="muted">No meal responses for this filter.</p>`}
    </div>`;
}

function filterRows(text) {
  const t = text.toLowerCase();
  document.querySelectorAll("#ordersTable tbody tr").forEach(tr => {
    tr.style.display = tr.textContent.toLowerCase().includes(t) ? "" : "none";
  });
}

async function setStatus(id, status) {
  await run(() => Api.patch(`/api/kitchen/orders/${id}/status`, { status }), "Status updated to " + STATUS_LABEL[status]);
  renderOrders();
}

async function exportCsv() {
  await run(() => Api.download("/api/kitchen/orders/export?date=" + state.date, `hostel-mess-orders-${state.date}.csv`), "CSV downloaded");
}

async function renderFeedback() {
  const date = state.date;
  const list = await Api.get("/api/kitchen/feedback?date=" + date);
  const avg = meal => {
    const r = list.filter(f => f.mealType === meal);
    return r.length ? (r.reduce((a, f) => a + f.rating, 0) / r.length).toFixed(1) : "—";
  };
  view().innerHTML = `
    ${pageHead("Student Feedback", "Ratings and comments for " + fmtDate(date, { weekday: "long", day: "numeric", month: "long" }),
      dateInput("fDate", date, "pickDate(this.value)"))}
    <div class="stats">${MEALS.map(m => `<div class="stat">${MEAL_ICON[m]} ${MEAL_LABEL[m]}<b class="gold">${avg(m)}</b>
      <small class="muted">${list.filter(f => f.mealType === m).length} ratings</small></div>`).join("")}</div>
    <div class="card">${list.length ? list.map(f => `
      <div class="feedback">
        <div><b>${escapeHtml(f.studentName)}</b> <small class="muted">Room ${escapeHtml(f.roomNumber || "—")} · ${MEAL_LABEL[f.mealType]}</small></div>
        <div class="gold">${stars(f.rating)}</div>
        ${f.comment ? `<p>${escapeHtml(f.comment)}</p>` : ""}
      </div>`).join("") : `<p class="muted">No feedback for this day yet. Try an earlier date.</p>`}
    </div>`;
}

async function renderNotices() {
  const list = await Api.get("/api/notices");
  view().innerHTML = `
    ${pageHead("Notices", "Announcements shown to every student")}
    <form class="card" onsubmit="postNotice(event)">
      <h2>Post a notice</h2>
      <input id="nTitle" required maxlength="120" placeholder="Title, e.g. Holi Special Lunch">
      <textarea id="nMsg" required maxlength="1000" rows="3" placeholder="Message"></textarea>
      <label class="check"><input type="checkbox" id="nImp"> Mark as important</label>
      <button class="primary" type="submit">Post notice</button>
    </form>
    <div class="card">${list.length ? list.map(n => `
      <div class="notice ${n.important ? "important" : ""}">
        <b>${n.important ? "📢 " : ""}${escapeHtml(n.title)}</b>
        <span>${escapeHtml(n.message)}</span>
        <small class="muted">${escapeHtml(n.createdBy || "")} · ${fmtDateTime(n.createdAt)}
          · <a href="#" onclick="deleteNotice(${n.id}); return false;">Delete</a></small>
      </div>`).join("") : `<p class="muted">No notices yet.</p>`}
    </div>`;
}

async function postNotice(e) {
  e.preventDefault();
  await run(() => Api.post("/api/notices", {
    title: $("nTitle").value.trim(), message: $("nMsg").value.trim(), important: $("nImp").checked
  }), "Notice posted");
  renderNotices();
}

async function deleteNotice(id) {
  if (!confirm("Delete this notice?")) return;
  await run(() => Api.del("/api/notices/" + id), "Notice deleted");
  renderNotices();
}

/* ============================================================
   ADMIN
   ============================================================ */
async function renderReports() {
  const days = renderReports.days || 7;
  const r = await Api.get("/api/admin/reports?days=" + days);
  const max = Math.max(1, ...r.daily.map(d => d.breakfast + d.lunch + d.dinner + d.skipped));

  const bars = r.daily.map(d => {
    const h = v => (100 * v / max).toFixed(1) + "%";
    return `<div class="bar-col" title="${fmtDate(d.date)}: B ${d.breakfast}, L ${d.lunch}, D ${d.dinner}, skipped ${d.skipped}">
      <div class="bar">
        <div class="seg skip" style="height:${h(d.skipped)}"></div>
        <div class="seg dinner" style="height:${h(d.dinner)}"></div>
        <div class="seg lunch" style="height:${h(d.lunch)}"></div>
        <div class="seg breakfast" style="height:${h(d.breakfast)}"></div>
      </div>
      <small>${fmtDate(d.date, { day: "numeric", month: "short" })}</small>
    </div>`;
  }).join("");

  view().innerHTML = `
    ${pageHead("Reports", `${fmtDate(r.from)} – ${fmtDate(r.to)}`,
      `<select onchange="renderReports.days=+this.value; go('reports')">
        ${[7, 14, 30].map(d => `<option value="${d}" ${d === days ? "selected" : ""}>Last ${d} days</option>`).join("")}
      </select>`)}
    <div class="stats four">
      <div class="stat">Active students<b>${r.totalStudents}</b></div>
      <div class="stat">Meals ordered<b>${r.totalOrders}</b></div>
      <div class="stat">Meals skipped<b>${r.totalSkips}</b><small class="muted">${r.skipRate}% of responses</small></div>
      <div class="stat">Average rating<b class="gold">${r.avgRating ?? "—"}</b><small class="muted">out of 5</small></div>
    </div>
    <div class="card">
      <h2>Daily meal count</h2>
      <div class="legend">
        <span><i class="breakfast"></i>Breakfast</span><span><i class="lunch"></i>Lunch</span>
        <span><i class="dinner"></i>Dinner</span><span><i class="skip"></i>Skipped</span>
      </div>
      <div class="chart">${bars}</div>
    </div>
    <div class="card">
      <h2>By meal</h2>
      <div class="table-wrap"><table>
        <thead><tr><th>Meal</th><th>Orders</th><th>Average rating</th></tr></thead>
        <tbody>${MEALS.map(m => `<tr><td>${MEAL_ICON[m]} ${MEAL_LABEL[m]}</td><td>${r.ordersByMeal[m]}</td>
          <td class="gold">${r.ratingByMeal[m] ?? "—"}</td></tr>`).join("")}</tbody>
      </table></div>
    </div>`;
}

async function renderUsers() {
  const role = renderUsers.role || "";
  const list = await Api.get("/api/admin/users" + (role ? "?role=" + role : ""));
  view().innerHTML = `
    ${pageHead("Users", list.length + " accounts",
      `<select onchange="renderUsers.role=this.value; go('users')">
        ${["", "STUDENT", "KITCHEN", "ADMIN"].map(r => `<option value="${r}" ${r === role ? "selected" : ""}>${r ? r.charAt(0) + r.slice(1).toLowerCase() : "All roles"}</option>`).join("")}
      </select>`)}
    <form class="card" onsubmit="createUser(event)">
      <h2>Add user</h2>
      <div class="form-grid">
        <input id="uName" required maxlength="100" placeholder="Full name">
        <input id="uUsername" required pattern="[a-zA-Z0-9._]{3,30}" placeholder="Username">
        <input id="uEmail" type="email" maxlength="120" placeholder="Email (optional)">
        <input id="uPassword" type="password" required minlength="6" placeholder="Password (6+)">
        <select id="uRole"><option value="STUDENT">Student</option><option value="KITCHEN">Kitchen</option><option value="ADMIN">Admin</option></select>
        <input id="uRoom" maxlength="10" placeholder="Room (required for students)">
        <button class="primary" type="submit">Add user</button>
      </div>
    </form>
    <div class="card"><div class="table-wrap"><table>
      <thead><tr><th>Name</th><th>Username</th><th>Role</th><th>Room</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>${list.map(u => `<tr class="${u.active ? "" : "inactive"}">
        <td>${escapeHtml(u.name)}</td><td>@${escapeHtml(u.username)}</td>
        <td><span class="pill role-${u.role.toLowerCase()}">${u.role}</span></td>
        <td>${escapeHtml(u.roomNumber || "—")}</td>
        <td>${u.active ? "Active" : "Inactive"}</td>
        <td>
          <button class="small-btn" onclick="editUser(${u.id})">Edit details</button>
          <button class="small-btn" onclick="toggleUser(${u.id}, ${!u.active})">${u.active ? "Deactivate" : "Activate"}</button>
          <button class="small-btn" onclick="resetPassword(${u.id}, '${escapeHtml(u.username)}')">Reset password</button>
        </td></tr>`).join("")}
      </tbody></table></div></div>`;
}

async function createUser(e) {
  e.preventDefault();
  await run(() => Api.post("/api/admin/users", {
    name: $("uName").value.trim(),
    username: $("uUsername").value.trim(),
    email: $("uEmail").value.trim() || null,
    password: $("uPassword").value,
    role: $("uRole").value,
    roomNumber: $("uRoom").value.trim() || null
  }), "User created");
  renderUsers();
}

async function editUser(id) {
  const list = await Api.get("/api/admin/users");
  const user = list.find(u => u.id === id);
  if (!user) return toast("User not found. Refresh and try again.", "err");

  const name = prompt("Full name:", user.name);
  if (name === null) return;
  if (!name.trim()) return toast("Name cannot be empty", "err");

  const room = prompt("Room number (required for students):", user.roomNumber || "");
  if (room === null) return;
  if (user.role === "STUDENT" && !room.trim()) return toast("Room number is required for students", "err");

  const email = prompt("Email (optional):", user.email || "");
  if (email === null) return;

  await run(() => Api.put("/api/admin/users/" + id, {
    name: name.trim(),
    roomNumber: room.trim() || null,
    email: email.trim() || null
  }), "User details updated");
  renderUsers();
}

async function toggleUser(id, active) {
  await run(() => Api.patch(`/api/admin/users/${id}/active`, { active }), active ? "User activated" : "User deactivated");
  renderUsers();
}

async function resetPassword(id, username) {
  const pw = prompt(`New password for @${username} (min 6 characters):`);
  if (pw === null || !pw) return;
  if (pw.length < 6) return toast("Password must be at least 6 characters", "err");
  await run(() => Api.put(`/api/admin/users/${id}/password`, { newPassword: pw }), "Password reset");
}

/* ---------- GO ---------- */
init();

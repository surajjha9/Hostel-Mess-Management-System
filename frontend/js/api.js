/* ============================================================
   API CLIENT – thin wrapper around fetch() with JWT auth
   ============================================================ */
const TOKEN_KEY = "hm_token";
const USER_KEY = "hm_user";

const Api = {
  base: (window.HM_CONFIG && window.HM_CONFIG.API_BASE || "").replace(/\/$/, ""),

  token() { return localStorage.getItem(TOKEN_KEY); },

  saveSession(auth) {
    localStorage.setItem(TOKEN_KEY, auth.token);
    localStorage.setItem(USER_KEY, JSON.stringify(auth.user));
  },

  clearSession() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },

  async request(method, path, body, { raw = false } = {}) {
    const headers = {};
    if (body !== undefined) headers["Content-Type"] = "application/json";
    const t = this.token();
    if (t) headers["Authorization"] = "Bearer " + t;

    let res;
    try {
      res = await fetch(this.base + path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
    } catch (e) {
      throw new Error("Cannot reach the server. Is the backend running?");
    }

    if (res.status === 401 && t) {
      this.clearSession();
      window.dispatchEvent(new Event("hm:logout"));
    }
    if (!res.ok) {
      let msg = "Request failed (" + res.status + ")";
      try { msg = (await res.json()).message || msg; } catch { /* not JSON */ }
      throw new Error(msg);
    }
    if (raw) return res;
    if (res.status === 204) return null;
    const text = await res.text();
    return text ? JSON.parse(text) : null;
  },

  get(path) { return this.request("GET", path); },
  post(path, body) { return this.request("POST", path, body ?? {}); },
  put(path, body) { return this.request("PUT", path, body ?? {}); },
  patch(path, body) { return this.request("PATCH", path, body ?? {}); },
  del(path) { return this.request("DELETE", path); },

  async download(path, filename) {
    const res = await this.request("GET", path, undefined, { raw: true });
    const blob = await res.blob();
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    setTimeout(() => URL.revokeObjectURL(a.href), 1000);
  }
};

// src/api/client.js
// Central API client — all calls to the Spring Boot backend go through here.

const BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080/api";

function getHeaders() {
  const token = localStorage.getItem("sl_token");
  return {
    "Content-Type": "application/json",
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function request(method, path, body) {
  const res = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: getHeaders(),
    ...(body ? { body: JSON.stringify(body) } : {}),
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: "Request failed" }));
    throw new Error(err.message || `HTTP ${res.status}`);
  }

  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  // ── Salaries ──────────────────────────────────────────────────────────────
  getSalaries: (params) => {
    const q = new URLSearchParams(Object.fromEntries(
      Object.entries(params).filter(([_, v]) => v !== undefined && v !== "")
    )).toString();
    return request("GET", `/salaries?${q}`);
  },
  getByCompany:    (id)  => request("GET",    `/salaries/by-company/${id}`),
  getStats:        ()    => request("GET",    "/salaries/stats"),
  getFilterOptions:()    => request("GET",    "/salaries/filters"),
  getComparison:   (ids) => request("GET",    `/salaries/compare?ids=${ids.join(",")}`),
  submitSalary:    (body)=> request("POST",   "/salaries", body),

  // ── Companies ─────────────────────────────────────────────────────────────
  getCompanies:    ()    => request("GET",    "/companies"),
  getCompany:      (id)  => request("GET",    `/companies/${id}`),

  // ── Admin ─────────────────────────────────────────────────────────────────
  getPending:      ()    => request("GET",    "/salaries/admin/pending"),
  approve:         (id)  => request("PATCH",  `/salaries/admin/approve/${id}`),
  reject:          (id)  => request("DELETE", `/salaries/admin/reject/${id}`),
  editSalary:      (id, body) => request("PATCH", `/salaries/admin/edit/${id}`, body),

  // ── Auth ──────────────────────────────────────────────────────────────────
  login:    (body) => request("POST", "/auth/login",    body),
  register: (body) => request("POST", "/auth/register", body),

  // ── CSV export ────────────────────────────────────────────────────────────
  exportCsv: () => {
    const token = localStorage.getItem("sl_token");
    window.open(`${BASE_URL}/salaries/export`, "_blank");
  },
};

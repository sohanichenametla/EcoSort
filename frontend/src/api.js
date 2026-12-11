const API_URL = (import.meta.env.VITE_API_URL || "http://localhost:8080/api").replace(/\/$/, "");

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers: {
        Accept: "application/json",
        ...(options.body ? { "Content-Type": "application/json" } : {}),
        ...options.headers,
      },
    });
  } catch {
    throw new Error("Can't reach EcoSort right now. Check that the backend is running and try again.");
  }

  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.message || `Request failed (${response.status}). Please try again.`);
  }
  if (response.status === 204) return null;
  return response.json();
}

export const api = {
  classify(itemName) {
    return request("/waste/classify", {
      method: "POST",
      body: JSON.stringify({ itemName }),
    });
  },
  history({ q = "", category = "" } = {}) {
    const params = new URLSearchParams();
    if (q) params.set("q", q);
    if (category) params.set("category", category);
    const query = params.toString();
    return request(`/waste/history${query ? `?${query}` : ""}`);
  },
  stats() {
    return request("/waste/stats");
  },
  categories() {
    return request("/waste/categories");
  },
  analytics(period = "7d") {
    return request(`/waste/analytics?period=${encodeURIComponent(period)}`);
  },
  guide() {
    return request("/waste/guide");
  },
  tip() {
    return request("/waste/tip");
  },
  deleteRecord(id) {
    return request(`/waste/${encodeURIComponent(id)}`, { method: "DELETE" });
  },
};

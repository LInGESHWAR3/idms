import api from "./axiosInstance";

export const searchService = {
  search: (q, params = {}) =>
    api.get("/search", { params: { q, ...params } }),
};

export const analyticsService = {
  getSummary: () => api.get("/analytics/summary"),
};

export const adminService = {
  getUsers:     (page = 0) => api.get(`/admin/users?page=${page}`),
  changeRole:   (id, role) => api.put(`/admin/users/${id}/role`,   { role }),
  toggleStatus: (id)       => api.put(`/admin/users/${id}/status`),
  getAuditLog:  (page = 0) => api.get(`/admin/audit?page=${page}`),
};

export const categoryService = {
  getAll: () => api.get("/categories"),
};

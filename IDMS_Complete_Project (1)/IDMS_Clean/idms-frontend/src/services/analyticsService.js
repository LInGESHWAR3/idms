import api from "./axiosInstance";

const analyticsService = {
  getSummary: ()               => api.get("/analytics/summary"),
  getTrends:  (days = 30)      => api.get(`/analytics/trends?days=${days}`),
  getReport:  ()               => api.get("/analytics/report", { responseType: "blob" }),
};

export default analyticsService;

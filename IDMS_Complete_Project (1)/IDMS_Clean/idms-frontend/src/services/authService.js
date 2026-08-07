import api from "./axiosInstance";

const authService = {
  register: (data) => api.post("/auth/register", data),
  login:    (data) => api.post("/auth/login",    data),
  refresh:  (rt)   => api.post("/auth/refresh",  { refreshToken: rt }),
  forgotPassword: (email)     => api.post("/auth/forgot-password",  { email }),
  resetPassword:  (data)      => api.post("/auth/reset-password",   data),

  saveSession(authData) {
    localStorage.setItem("accessToken",  authData.accessToken);
    localStorage.setItem("refreshToken", authData.refreshToken);
    localStorage.setItem("user",         JSON.stringify(authData.user));
  },

  clearSession() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    localStorage.removeItem("user");
  },

  getUser()  { return JSON.parse(localStorage.getItem("user") || "null"); },
  isLoggedIn(){ return !!localStorage.getItem("accessToken"); },
};

export default authService;

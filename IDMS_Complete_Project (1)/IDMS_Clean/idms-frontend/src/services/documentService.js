import api from "./axiosInstance";

const documentService = {
  upload(file, description = "", onProgress) {
    const fd = new FormData();
    fd.append("file", file);
    if (description) fd.append("description", description);
    return api.post("/documents/upload", fd, {
      headers: { "Content-Type": "multipart/form-data" },
      onUploadProgress: (e) => onProgress && onProgress(Math.round((e.loaded * 100) / e.total)),
    });
  },

  list:     (page = 0, size = 20, sort = "uploadedAt") =>
    api.get(`/documents?page=${page}&size=${size}&sort=${sort}`),

  getById:  (id)  => api.get(`/documents/${id}`),
  update:   (id, body) => api.put(`/documents/${id}`, body),
  delete:   (id)  => api.delete(`/documents/${id}`),
  override: (id, categoryId) => api.put(`/documents/${id}/classify`, { categoryId }),
  getOcr:   (id)  => api.get(`/documents/${id}/ocr`),
};

export default documentService;

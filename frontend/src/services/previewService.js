import api from "./api";

export const startPreview = async (repoUrl) => {
  const response = await api.post("/preview/start", { repoUrl });
  return response.data;
};

export const stopPreview = async (previewId) => {
  const response = await api.post(`/preview/${previewId}/stop`);
  return response.data;
};

export const getPreviewStatus = async (previewId) => {
  const response = await api.get(`/preview/${previewId}/status`);
  return response.data;
};

export const getPreviewLogs = async (previewId) => {
  const response = await api.get(`/preview/${previewId}/logs`);
  return response.data;
};

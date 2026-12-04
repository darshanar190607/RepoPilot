import api from "./api";

export const getRepositoryHistory = async () => {
  const response = await api.get("/analysis/history");
  return response.data;
};

export const getRepositoryAnalysisById = async (id) => {
  const response = await api.get(`/analysis/${id}`);
  return response.data;
};

export const deleteRepositoryAnalysis = async (id) => {
  await api.delete(`/analysis/${id}`);
};

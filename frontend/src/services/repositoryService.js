import api from "./api";

export const ingestRepository = async (repoUrl, branch) => {
  const payload = branch ? { repoUrl, branch } : { repoUrl };
  const response = await api.post("/repository/ingest", payload);
  return response.data;
};

export const extractRepositoryContent = async (repoUrl, branch) => {
  const payload = branch ? { repoUrl, branch } : { repoUrl };
  const response = await api.post("/repository/extract", payload);
  return response.data;
};

export const prepareRepositoryContext = async (repoUrl, branch) => {
  const payload = branch ? { repoUrl, branch } : { repoUrl };
  const response = await api.post("/repository/context", payload);
  return response.data;
};

export const analyzeRepository = async (repoUrl) => {
  const response = await api.post("/repository/analyze", { repoUrl });
  return response.data;
};

export const getAnalysisHistory = async () => {
  const response = await api.get("/analysis/history");
  return response.data;
};

export const getAnalysisById = async (id) => {
  const response = await api.get(`/analysis/${id}`);
  return response.data;
};

export const deleteAnalysisById = async (id) => {
  await api.delete(`/analysis/${id}`);
};

export const getRepositoryTree = async (owner, repo, branch = "main") => {
  const response = await api.get(`/api/repositories/${owner}/${repo}/tree`, {
    baseURL: "",
    params: branch ? { branch } : undefined
  });
  return response.data;
};

export const getRepositoryFile = async (owner, repo, path, branch = "main") => {
  const response = await api.get(`/api/repositories/${owner}/${repo}/file`, {
    baseURL: "",
    params: branch ? { path, branch } : { path }
  });
  return response.data;
};

export const getRepositoryFramework = async (owner, repo, branch) => {
  const response = await api.get(
    `/api/repositories/${owner}/${repo}/framework`,
    {
      baseURL: "",
      params: branch ? { branch } : undefined
    }
  );
  return response.data;
};

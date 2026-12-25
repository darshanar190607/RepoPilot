import api from "./api";

export const securityService = {
  async runScan({ repoUrl, owner, repo, branch }) {
    const response = await api.post("/security/scan", {
      repoUrl,
      owner,
      repo,
      branch: branch || undefined
    });
    return response.data;
  },

  async getScan(scanId) {
    const response = await api.get(`/security/scan/${scanId}`);
    return response.data;
  },

  async getFindings(scanId) {
    const response = await api.get(`/security/scan/${scanId}/findings`);
    return response.data;
  },

  async getDependencies(scanId) {
    const response = await api.get(`/security/scan/${scanId}/dependencies`);
    return response.data;
  },

  async getHistory() {
    const response = await api.get("/security/history");
    return response.data;
  }
};

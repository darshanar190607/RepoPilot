import api from "./api";

export const testingService = {
  async getFrameworks() {
    const response = await api.get("/testing/frameworks");
    return response.data;
  },

  async detectFramework({ repoUrl, branch }) {
    const response = await api.post("/testing/detect", {
      repoUrl,
      branch: branch || undefined
    });
    return response.data;
  },

  async runTests({ repoUrl, branch }) {
    const response = await api.post("/testing/run", {
      repoUrl,
      branch: branch || undefined
    });
    return response.data;
  },

  async getRuns() {
    const response = await api.get("/testing/runs");
    return response.data;
  },

  async getRun(runId) {
    const response = await api.get(`/testing/runs/${runId}`);
    return response.data;
  }
};

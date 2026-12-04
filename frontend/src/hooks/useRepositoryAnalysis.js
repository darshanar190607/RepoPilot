import { useState } from "react";
import { analyzeRepository } from "../services/repositoryService";

const GITHUB_REPO_REGEX =
  /^https:\/\/(www\.)?github\.com\/[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+(\.git)?\/?$/;

export function isValidGitHubUrl(url) {
  return GITHUB_REPO_REGEX.test((url || "").trim());
}

function normalizeErrorMessage(err) {
  if (err?.code === "ECONNABORTED") {
    return "Request timed out. The repository may be large or the AI service is busy—please retry.";
  }
  if (!err?.response) {
    return "Backend service is unavailable. Ensure Spring Boot is running on port 8080.";
  }
  const status = err.response.status;
  const serverMsg =
    err.response.data?.message || err.response.data?.error || "";

  if (status === 400) {
    return serverMsg || "Invalid GitHub repository URL.";
  }
  if (status === 404) {
    return serverMsg || "Repository not found on GitHub.";
  }
  if (status === 429) {
    return serverMsg || "GitHub or AI rate limit reached. Please try again shortly.";
  }
  return serverMsg || err.message || "Unable to analyze repository.";
}

export default function useRepositoryAnalysis() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  const analyze = async (repoUrl) => {
    const trimmed = (repoUrl || "").trim();
    if (!isValidGitHubUrl(trimmed)) {
      setError(
        "Enter a valid public GitHub repository URL (e.g., https://github.com/owner/repository)."
      );
      return null;
    }

    setLoading(true);
    setError(null);
    setResult(null);

    try {
      const data = await analyzeRepository(trimmed);
      if (!data || typeof data !== "object") {
        throw new Error("Unexpected response structure received from backend.");
      }
      setResult(data);
      return data;
    } catch (err) {
      setError(normalizeErrorMessage(err));
      return null;
    } finally {
      setLoading(false);
    }
  };

  return {
    loading,
    result,
    error,
    analyze
  };
}

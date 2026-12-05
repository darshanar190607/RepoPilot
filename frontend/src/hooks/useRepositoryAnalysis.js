import { useState } from "react";
import { ingestRepository } from "../services/githubService";
import { analyzeRepository } from "../services/repositoryService";

const GITHUB_REPO_REGEX =
  /^https?:\/\/(www\.)?github\.com\/[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+(\.git)?\/?$/;

export function validateGitHubUrl(url) {
  const trimmed = (url || "").trim();
  if (!trimmed) {
    return "Please enter a GitHub repository URL.";
  }
  if (!/^https?:\/\/(www\.)?github\.com\//i.test(trimmed)) {
    return "URL must belong to GitHub (https://github.com/owner/repository).";
  }
  if (!GITHUB_REPO_REGEX.test(trimmed)) {
    return "Invalid GitHub URL format. Include both owner and repository name (e.g., https://github.com/spring-projects/spring-petclinic).";
  }
  return null;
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
  const [loadingMessage, setLoadingMessage] = useState("");
  const [ingestResult, setIngestResult] = useState(null);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  const validate = async (repoUrl, branch) => {
    const trimmed = (repoUrl || "").trim();
    const validationError = validateGitHubUrl(trimmed);
    if (validationError) {
      setError(validationError);
      return null;
    }

    setLoading(true);
    setError(null);
    setIngestResult(null);

    try {
      setLoadingMessage("Validating GitHub repository and fetching metadata...");
      const ingested = await ingestRepository(trimmed, (branch || "").trim());
      setIngestResult(ingested);
      return ingested;
    } catch (err) {
      setError(normalizeErrorMessage(err));
      return null;
    } finally {
      setLoading(false);
      setLoadingMessage("");
    }
  };

  const analyze = async (repoUrl, branch) => {
    const trimmed = (repoUrl || "").trim();
    const validationError = validateGitHubUrl(trimmed);
    if (validationError) {
      setError(validationError);
      return null;
    }

    setLoading(true);
    setError(null);
    setIngestResult(null);
    setResult(null);

    try {
      setLoadingMessage("Fetching repository metadata and file tree from GitHub...");
      const ingested = await ingestRepository(trimmed, (branch || "").trim());
      setIngestResult(ingested);

      setLoadingMessage("Generating AI repository insights...");
      const analysis = await analyzeRepository(trimmed);
      if (!analysis || typeof analysis !== "object") {
        throw new Error("Unexpected response structure received from backend.");
      }
      setResult(analysis);
      return analysis;
    } catch (err) {
      setError(normalizeErrorMessage(err));
      return null;
    } finally {
      setLoading(false);
      setLoadingMessage("");
    }
  };

  return {
    loading,
    loadingMessage,
    ingestResult,
    result,
    error,
    validate,
    analyze
  };
}

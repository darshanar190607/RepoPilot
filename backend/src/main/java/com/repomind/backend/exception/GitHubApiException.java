package com.repomind.backend.exception;

import org.springframework.http.HttpStatusCode;

/**
 * Represents errors returned by or encountered while communicating with the GitHub API.
 */
public class GitHubApiException extends RuntimeException {

    private final HttpStatusCode status;

    public GitHubApiException(HttpStatusCode status, String message) {
        super(message);
        this.status = status;
    }

    public GitHubApiException(HttpStatusCode status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatusCode getStatus() {
        return status;
    }
}

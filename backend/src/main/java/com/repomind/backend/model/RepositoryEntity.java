package com.repomind.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Persisted GitHub repository metadata stored in {@code app.repositories}.
 */
@Entity
@Table(name = "repositories", schema = "app")
@Getter
@Setter
public class RepositoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "repo_url", nullable = false, unique = true, columnDefinition = "text")
    private String repoUrl;

    @Column(name = "repo_name", nullable = false, length = 255)
    private String repoName;

    @Column(name = "owner", length = 255)
    private String owner;

    @Column(name = "default_branch", length = 255)
    private String defaultBranch;

    @Column(name = "language", length = 100)
    private String language;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}

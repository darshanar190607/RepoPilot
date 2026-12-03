package com.repomind.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Persisted AI repository analysis record stored in {@code app.repo_analyses}.
 */
@Entity
@Table(name = "repo_analyses", schema = "app")
@Getter
@Setter
public class RepoAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "repo_url", nullable = false, unique = true, columnDefinition = "text")
    private String repoUrl;

    @Column(name = "repo_name", columnDefinition = "text")
    private String repoName;

    @Column(name = "analysis_status")
    private String status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "analysis_result", columnDefinition = "jsonb")
    private String result;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}

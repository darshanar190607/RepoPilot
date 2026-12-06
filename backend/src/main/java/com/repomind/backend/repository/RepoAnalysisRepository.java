package com.repomind.backend.repository;

import com.repomind.backend.model.RepoAnalysis;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RepoAnalysis} entities.
 */
@Repository
public interface RepoAnalysisRepository extends JpaRepository<RepoAnalysis, UUID> {

    Optional<RepoAnalysis> findFirstByRepoUrlOrderByCreatedAtDesc(String repoUrl);

    Optional<RepoAnalysis> findFirstByRepositoryIdOrderByCreatedAtDesc(UUID repositoryId);

    @EntityGraph(attributePaths = "repository")
    List<RepoAnalysis> findAllByOrderByCreatedAtDesc();

    @Override
    @EntityGraph(attributePaths = "repository")
    Optional<RepoAnalysis> findById(UUID id);
}

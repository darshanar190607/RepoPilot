package com.repomind.backend.repository;

import com.repomind.backend.model.RepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RepositoryEntity} records.
 */
@Repository
public interface RepositoryEntityRepository extends JpaRepository<RepositoryEntity, UUID> {

    Optional<RepositoryEntity> findByRepoUrl(String repoUrl);
}

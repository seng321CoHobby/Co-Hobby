package com.cohobby.repository;

import com.cohobby.domain.Project;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    /**
     * The project, with its row locked (SELECT ... FOR UPDATE) until the transaction ends. Stage
     * changes take this lock first, so two requests cannot both advance the same project from the
     * same stage (NFR-R-01).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Project p WHERE p.id = :id")
    Optional<Project> findByIdForUpdate(@Param("id") UUID id);

    /** The public feed: shared projects, the most recently shared first (index ix_project_feed). */
    @Query("SELECT p FROM Project p WHERE p.shared = true ORDER BY p.sharedAt DESC, p.id")
    List<Project> findSharedFeed();
}

package com.cohobby.repository;

import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HobbyGroupRepository extends JpaRepository<HobbyGroup, UUID> {

    /**
     * Groups of this category that still have an open vacancy (a role slot without a member),
     * for this role when one is given, ordered by name. Used by listAvailableGroups (US-03).
     */
    @Query("""
            SELECT DISTINCT g FROM HobbyGroup g JOIN g.roleSlots s
            WHERE g.category = :category
              AND s.member IS NULL
              AND (:role IS NULL OR s.skillRole = :role)
            ORDER BY g.name, g.id""")
    List<HobbyGroup> findWithOpenRole(@Param("category") TagCategory category, @Param("role") SkillRole role);

    /**
     * The group, with its row locked (SELECT ... FOR UPDATE) until the transaction ends. Changes
     * to a group's members take this lock first, so two requests for the same group run one after
     * the other and cannot both fill the same role slot (NFR-R-01).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT g FROM HobbyGroup g WHERE g.id = :id")
    Optional<HobbyGroup> findByIdForUpdate(@Param("id") UUID id);
}

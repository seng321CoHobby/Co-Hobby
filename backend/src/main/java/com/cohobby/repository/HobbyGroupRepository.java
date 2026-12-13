package com.cohobby.repository;

import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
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
}

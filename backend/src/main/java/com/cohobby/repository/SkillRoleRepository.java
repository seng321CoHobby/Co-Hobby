package com.cohobby.repository;

import com.cohobby.domain.SkillRole;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRoleRepository extends JpaRepository<SkillRole, Long> {

    /** The role with this name in this category, matched exactly as getTags returns them. */
    @EntityGraph(attributePaths = "category")
    Optional<SkillRole> findByCategoryNameAndName(String categoryName, String name);
}

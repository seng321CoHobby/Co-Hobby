package com.cohobby.repository;

import com.cohobby.domain.TagCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagCategoryRepository extends JpaRepository<TagCategory, Long> {

    /** All categories with their roles, loaded in one query. */
    @EntityGraph(attributePaths = "roles")
    List<TagCategory> findAllByOrderByIdAsc();

    /** The category with this exact name and its roles, loaded in one query. */
    @EntityGraph(attributePaths = "roles")
    Optional<TagCategory> findByName(String name);
}

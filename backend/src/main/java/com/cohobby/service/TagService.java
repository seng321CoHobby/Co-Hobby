package com.cohobby.service;

import com.cohobby.domain.SkillRole;
import com.cohobby.dto.TagCategoryResponse;
import com.cohobby.repository.TagCategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The predefined hobby categories and skill roles (FR-1.1). */
@Service
public class TagService {

    private final TagCategoryRepository tagCategoryRepository;

    public TagService(TagCategoryRepository tagCategoryRepository) {
        this.tagCategoryRepository = tagCategoryRepository;
    }

    @Transactional(readOnly = true)
    public List<TagCategoryResponse> getTags() {
        return tagCategoryRepository.findAllByOrderByIdAsc().stream()
                .map(category -> new TagCategoryResponse(
                        category.getName(),
                        category.getRoles().stream().map(SkillRole::getName).toList()))
                .toList();
    }
}

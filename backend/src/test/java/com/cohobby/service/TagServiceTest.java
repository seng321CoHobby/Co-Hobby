package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import com.cohobby.dto.TagCategoryResponse;
import com.cohobby.repository.TagCategoryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class TagServiceTest {

    @Test
    void mapsCategoriesAndTheirRoles() {
        TagCategory music = mock(TagCategory.class);
        when(music.getName()).thenReturn("Music");
        when(music.getRoles()).thenReturn(List.of(new SkillRole(music, "Guitarist"), new SkillRole(music, "Drummer")));
        TagCategoryRepository repository = mock(TagCategoryRepository.class);
        when(repository.findAllByOrderByIdAsc()).thenReturn(List.of(music));

        assertThat(new TagService(repository).getTags())
                .containsExactly(new TagCategoryResponse("Music", List.of("Guitarist", "Drummer")));
    }
}

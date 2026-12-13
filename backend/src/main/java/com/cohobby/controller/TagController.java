package com.cohobby.controller;

import com.cohobby.dto.TagCategoryResponse;
import com.cohobby.service.TagService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** getTags: GET /api/v1/tags, public. */
@RestController
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /** The operation takes no parameters; unknown ones (cache busters, tracking) are ignored. */
    @GetMapping("/tags")
    public List<TagCategoryResponse> getTags() {
        return tagService.getTags();
    }
}

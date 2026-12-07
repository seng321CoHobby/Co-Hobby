package com.cohobby.controller;

import com.cohobby.dto.TagCategoryResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.service.TagService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** getTags: GET /api/v1/tags, public. */
@RestController
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /** The operation takes no parameters, so a request that sends one is invalid (400). */
    @GetMapping("/tags")
    public List<TagCategoryResponse> getTags(@RequestParam Map<String, String> parameters) {
        if (!parameters.isEmpty()) {
            throw new BadRequestException("GET /tags does not accept query parameters.");
        }
        return tagService.getTags();
    }
}

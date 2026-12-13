package com.cohobby.dto;

import java.util.List;

/** The TagCategory schema in api/openapi.yaml. */
public record TagCategoryResponse(String category, List<String> roles) {
}

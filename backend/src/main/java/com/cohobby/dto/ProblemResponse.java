package com.cohobby.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Error body for every failed request, sent as application/problem+json.
 * Mirrors the Problem schema in api/openapi.yaml: title, status and code are required.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProblemResponse(String title, int status, String code, String detail) {
}

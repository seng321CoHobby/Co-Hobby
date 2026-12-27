package com.cohobby.dto;

/** The JoinRequestSummary schema in api/openapi.yaml. */
public record JoinRequestSummaryResponse(long pendingReceived, long unreadAnswers) {
}

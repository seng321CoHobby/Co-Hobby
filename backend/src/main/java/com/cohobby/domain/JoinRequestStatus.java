package com.cohobby.domain;

/**
 * PENDING until it is answered. CLOSED means that the request can no longer succeed: the role was
 * filled, or the requester joined the group in another role.
 */
public enum JoinRequestStatus {
    PENDING,
    APPROVED,
    DENIED,
    CLOSED
}

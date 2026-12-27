# UML Sequence — Join Request (requestToJoin, approveJoinRequest)

A hobbyist asks for an open role and the group's owner approves. `denyJoinRequest` follows the same
checks as the approval and only sets the status to DENIED.
PNG export: `uml-seq-join-request.png`.

```mermaid
sequenceDiagram
    actor H as Hobbyist
    actor PO as Project Owner
    participant API as Collabio REST API
    participant DB as Database

    H->>API: POST /groups/{groupId}/join-requests<br/>{skillRole, message}
    API->>DB: find group and lock its row
    alt Group not found
        API-->>H: 404 Not Found
    else skillRole is not a needed role
        API-->>H: 400 Bad Request (INVALID_INPUT)
    else No profile, already a member,<br/>role filled or same request pending
        API-->>H: 409 Conflict (PROFILE_REQUIRED, ALREADY_MEMBER,<br/>ROLE_SLOT_FULL or REQUEST_PENDING)
    else Role is open
        API->>DB: insert JoinRequest (PENDING)
        API-->>H: 201 Created JoinRequest
    end

    PO->>API: GET /join-requests/summary
    API-->>PO: 200 OK {pendingReceived: 1, unreadAnswers: 0}
    PO->>API: GET /join-requests/received
    API-->>PO: 200 OK requests with the requesters' profiles

    PO->>API: POST /join-requests/{requestId}/approve
    API->>DB: find the request's group and lock its row
    alt Request not found
        API-->>PO: 404 Not Found
    else Caller is not the OWNER of the group
        API-->>PO: 403 Forbidden
    else Request is no longer pending
        API-->>PO: 409 Conflict (REQUEST_ANSWERED)
    else Request is pending
        API->>DB: insert GroupMember, fill the role slot
        API->>DB: this request: APPROVED<br/>requests that can no longer succeed: CLOSED
        API-->>PO: 200 OK JoinRequest (APPROVED)
    end

    H->>API: GET /join-requests/sent
    API-->>H: 200 OK requests with their answers
    H->>API: POST /join-requests/sent/read
    API-->>H: 204 No Content
```

## Notes

- Every operation needs a Bearer JWT; a missing or invalid one is a `401`. An invalid body or ID is a
  `400`. Both are left out of the diagram.
- **One transaction:** the new member, the filled slot and the answers to all affected requests are
  stored together. The lock on the group row makes parallel answers run one after the other.
- **Also without an approval:** `addGroupMember` answers the affected requests in the same way, because
  the approval calls the same service method ([`uml-seq-add-member.md`](uml-seq-add-member.md)).
- **No push:** the web app reads the summary when a page opens or the browser tab gets the focus again.

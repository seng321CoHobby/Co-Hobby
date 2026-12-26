# UML Sequence — POST /groups/{groupId}/members (addGroupMember)

Owner assigns a member to an open skill role. Covers 400, 401, 403, 404, and 409 from
`api/openapi.yaml`.
PNG export: `uml-seq-add-member.png`.

```mermaid
sequenceDiagram
    actor PO as Project Owner
    participant API as Collabio REST API
    participant DB as Database

    PO->>API: POST /groups/{groupId}/members<br/>{userId, skillRole}
    alt Missing or invalid bearer token
        API-->>PO: 401 Unauthorized
    else Invalid payload (field missing, not a UUID)
        API-->>PO: 400 Bad Request (INVALID_INPUT or MALFORMED_BODY)
    else Authenticated, payload valid
        API->>DB: find group by groupId and lock its row
        alt Group not found
            DB-->>API: none
            API-->>PO: 404 Not Found
        else Group found
            DB-->>API: group (members, role slots)
            alt Requester is not the OWNER of the group
                API-->>PO: 403 Forbidden
            else skillRole is not a needed role of this group
                API-->>PO: 400 Bad Request (INVALID_INPUT)
            else Requester is OWNER, role is needed
                API->>DB: does a profile exist for userId?
                alt No profile for this user
                    DB-->>API: no
                    API-->>PO: 404 Not Found
                else User found
                    DB-->>API: yes
                    alt userId already a member
                        API-->>PO: 409 Conflict (ALREADY_MEMBER)
                    else Role vacancy full
                        API-->>PO: 409 Conflict (ROLE_SLOT_FULL)
                    else Vacancy open
                        API->>DB: insert GroupMember(userId, MEMBER, skillRole),<br/>fill the role slot
                        DB-->>API: saved group
                        API-->>PO: 200 OK GroupListingResponse
                    end
                end
            end
        end
    end
```

## Response mapping

| Status | Condition | OpenAPI |
|---|---|---|
| 200 | Member assigned, returns `GroupListingResponse` | `addGroupMember` `'200'` |
| 400 | Invalid payload, or `skillRole` is not a needed role of this group | `BadRequest` |
| 401 | Missing/invalid auth | `'401'` |
| 403 | Caller is not the Project Owner | `'403'` |
| 404 | Group not found, or no profile exists for `userId` | `'404'` |
| 409 | Duplicate member (`ALREADY_MEMBER`) or filled vacancy (`ROLE_SLOT_FULL`) | `'409'` |

Note: the group row stays locked (`SELECT ... FOR UPDATE`) until the transaction ends. Two requests
for the same vacancy run one after the other, and the second one gets `ROLE_SLOT_FULL`.

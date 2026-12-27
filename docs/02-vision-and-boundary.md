## 3 System vision

> For solo hobbyists and group creators who need dependable partner discovery and project follow-through, **Co-Hobby** provides skill profiles, category-and-role group filtering, and milestone-driven project tracking. The first release supports web users and exposes an OpenAPI contract for implementation and testing.

---

## 4 System boundary

### Inside software responsibility
- Accounts, sign-in and token issuing (`/auth`, added for the final release);
- Hobby category and skill role catalogue (`/tags`);
- Hobbyist profiles and portfolio URL references (`/profiles`);
- Group creation, search, and member assignment (`/groups`);
- Join requests with the owner's answer, and a count of new ones inside the web app (`/join-requests`, added after `v1.1.0`);
- Project milestones and the public completed-project feed (`/projects`, `/feed/projects`).

### Outside or deferred
- Sign-in through external providers (such as Google) and password reset by email;
- Raw media hosting by external media services;
- Chat, email and push notifications, payments, swipe matching, and administration panels.

### System context diagram

```mermaid
flowchart LR
    Hobbyist[Solo Hobbyist] -->|profile, group search, and feed requests| System[Co-Hobby Platform]
    Owner[Project Owner] -->|group, member, and project requests| System
    Hobbyist -->|uploads portfolio media| Media[External Media Host]
    Media -->|media URLs referenced by| System
```

### Constraints and operational assumptions

- **Interface:** Requests and responses use JSON. Validation and domain errors use `application/problem+json`. Local development uses HTTP; deployed environments require HTTPS.
- **Security:** `GET /tags`, `GET /groups`, `GET /feed/projects`, and the `/auth` operations are public. The other operations, including the reads of join requests, require a Bearer JWT, and restricted mutations require the group's `OWNER`.
- **Domain:** Stages advance only as `PLANNING → WEEK_1 → WEEK_2 → COMPLETED`; only completed projects can be shared.
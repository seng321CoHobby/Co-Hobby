# UML Class Diagram — Persistent Entities

The JPA entities in `backend/src/main/java/com/cohobby/domain/` and how they relate. The API schemas
are a separate model, drawn in [`uml-class.md`](uml-class.md). Constructors and getters are left out.
PNG export: `uml-class-entities.png`.

```mermaid
classDiagram
    direction LR

    class User {
        -UUID id
        -String email
        -String passwordHash
    }

    class RefreshToken {
        -UUID id
        -UUID userId
        -UUID familyId
        -String tokenHash
        -Instant expiresAt
        -Instant revokedAt
        +isRevoked() boolean
        +isRevokedAfter(Instant) boolean
        +isExpired(Instant) boolean
        +revoke(Instant) void
    }

    class Profile {
        -UUID id
        -UUID userId
        -String displayName
        -String bio
        +addMediaUrl(String) void
    }

    class ProfileMediaUrl {
        -UUID id
        -String url
        -int position
    }

    class HobbyGroup {
        -UUID id
        -String name
        -String description
        +addOwner(UUID, SkillRole) GroupMember
        +addMember(UUID, GroupRoleSlot) GroupMember
        +addOpenRole(SkillRole) GroupRoleSlot
        +hasMember(UUID) boolean
        +isOwnedBy(UUID) boolean
    }

    class GroupMember {
        -UUID id
        -Long categoryId
        -UUID userId
        -MemberRole memberRole
    }

    class GroupRoleSlot {
        -UUID id
        -Long categoryId
        +isOpen() boolean
    }

    class JoinRequest {
        -UUID id
        -Long categoryId
        -UUID userId
        -String message
        -JoinRequestStatus status
        -Instant createdAt
        -Instant answeredAt
        -Instant readAt
        +answer(JoinRequestStatus) void
        +isPending() boolean
        +isUnread() boolean
    }

    class Project {
        -UUID id
        -String title
        -String description
        -ProgressStage progressStage
        -boolean shared
        -Instant sharedAt
        -Instant createdAt
        -Instant updatedAt
        +advanceTo(ProgressStage) void
        +share() void
    }

    class TagCategory {
        -Long id
        -String name
    }

    class SkillRole {
        -Long id
        -String name
    }

    class MemberRole {
        <<enumeration>>
        OWNER
        MEMBER
    }

    class JoinRequestStatus {
        <<enumeration>>
        PENDING
        APPROVED
        DENIED
        CLOSED
    }

    class ProgressStage {
        <<enumeration>>
        PLANNING
        WEEK_1
        WEEK_2
        COMPLETED
        +next() Optional~ProgressStage~
        +canAdvanceTo(ProgressStage) boolean
    }

    User "1" <-- "0..*" RefreshToken : userId
    User "0..1" <.. "0..1" Profile : userId
    User "0..1" <.. "0..*" GroupMember : userId
    User "0..1" <.. "0..*" JoinRequest : userId
    Profile "1" *-- "0..*" ProfileMediaUrl : mediaUrls
    HobbyGroup "1" *-- "1..*" GroupMember : members
    HobbyGroup "1" *-- "1..*" GroupRoleSlot : roleSlots
    GroupRoleSlot "0..1" --> "0..1" GroupMember : filled by
    HobbyGroup "1" <-- "0..*" Project : group
    HobbyGroup "1" <-- "0..*" JoinRequest : group
    TagCategory "1" o-- "0..*" SkillRole : roles
    Profile "0..*" --> "1" SkillRole : skillRole
    Profile "0..*" --> "1" TagCategory : category
    HobbyGroup "0..*" --> "1" TagCategory : category
    GroupMember "0..*" --> "1" SkillRole : skillRole
    GroupRoleSlot "0..*" --> "1" SkillRole : skillRole
    JoinRequest "0..*" --> "1" SkillRole : skillRole
    GroupMember --> MemberRole
    JoinRequest --> JoinRequestStatus
    Project --> ProgressStage
```

## Accounts and sessions

| Entity | Table | Rules |
|---|---|---|
| `User` | `users` | The email is unique and stored in lowercase. Only the BCrypt hash of the password is stored. `id` is the `sub` claim of the access token. |
| `RefreshToken` | `refresh_tokens` | Only the SHA-256 hash of the token is stored, and it is unique. Tokens of one login share a `familyId`. `revokedAt` is empty while the token can still be used. Deleting a user deletes their tokens. |

Access tokens are not stored: they are signed JWTs that the API verifies without the database.

## Notes

- **Solid and dotted links to `User`:** entities hold the user's ID, not a Java reference.
  `refresh_tokens.user_id` is a foreign key. `profile.user_id`, `group_member.user_id` and
  `join_request.user_id` (dotted) have no foreign key, because users who came from the JWT stub have no account
  (`V3__users_and_refresh_tokens.sql`).
- **Owner:** a group stores no owner field. The owner is the one `GroupMember` whose role is `OWNER`;
  a partial unique index allows only one per group.
- **`categoryId`** in `GroupMember`, `GroupRoleSlot` and `JoinRequest` copies the group's category, so that a foreign
  key can check that the skill role belongs to that category.
- **Vacancies:** a `GroupRoleSlot` without a member is an open role. The API returns the open slots as
  `neededRoles`.
- **Join requests:** a partial unique index allows one `PENDING` request per user and role of a group.
  `readAt` is empty until the requester has seen the answer.

# UML Domain Class Diagram — API Schemas

Source of truth: `api/openapi.yaml` component schemas. Every attribute below maps to an
OpenAPI property. The stored entities, with `User` and `RefreshToken`, are drawn in
[`uml-class-entities.md`](uml-class-entities.md). PNG export: `uml-class.png`.

```mermaid
classDiagram
    direction LR

    class RegisterRequest {
        +String email
        +String password
    }

    class LoginRequest {
        +String email
        +String password
    }

    class AuthResponse {
        +String accessToken
        +String tokenType
        +UUID userId
        +DateTime expiresAt
    }

    class TagCategory {
        +String category
        +String[] roles
    }

    class NewProfile {
        +String displayName
        +String bio
        +String primaryCategory
        +String skillRole
        +URI[] mediaUrls
    }

    class ProfileResponse {
        +UUID id
        +UUID userId
    }

    class NewGroupListing {
        +String groupName
        +String description
        +String category
        +String creatorSkillRole
        +String[] neededRoles
    }

    class GroupListingResponse {
        +UUID id
        +GroupMember[] members
    }

    class GroupMember {
        +UUID userId
        +MemberRole memberRole
        +String skillRole
    }

    class AddMemberRequest {
        +UUID userId
        +String skillRole
    }

    class NewJoinRequest {
        +String skillRole
        +String message
    }

    class JoinRequest {
        +UUID id
        +UUID groupId
        +String groupName
        +String category
        +String skillRole
        +String message
        +JoinRequestStatus status
        +DateTime createdAt
        +DateTime answeredAt
        +Boolean unread
        +ProfileResponse requester
    }

    class JoinRequestSummary {
        +Integer pendingReceived
        +Integer unreadAnswers
    }

    class NewProject {
        +UUID groupId
        +String title
        +String description
    }

    class ProjectResponse {
        +UUID id
        +ProgressStage progressStage
        +Boolean isShared
    }

    class ProgressUpdateRequest {
        +ProgressStage progressStage
    }

    class Problem {
        +String title
        +Integer status
        +String code
        +String detail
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
    }

    RegisterRequest ..> AuthResponse : register returns
    LoginRequest ..> AuthResponse : login returns
    ProfileResponse --|> NewProfile : allOf
    GroupListingResponse --|> NewGroupListing : allOf
    ProjectResponse --|> NewProject : allOf
    GroupListingResponse "1" *-- "0..*" GroupMember : members
    GroupMember --> MemberRole : memberRole
    ProjectResponse --> ProgressStage : progressStage
    ProgressUpdateRequest --> ProgressStage : progressStage
    NewProject "0..*" --> "1" GroupListingResponse : groupId references
    NewProfile ..> TagCategory : primaryCategory
    AddMemberRequest ..> GroupMember : creates
    NewJoinRequest ..> JoinRequest : creates
    JoinRequest --> JoinRequestStatus : status
    JoinRequest --> ProfileResponse : requester
    JoinRequest "0..*" --> "1" GroupListingResponse : groupId references
```

## Attribute cross-check

| Class | Attributes | OpenAPI schema |
|---|---|---|
| RegisterRequest | email, password | `RegisterRequest` |
| LoginRequest | email, password | `LoginRequest` |
| AuthResponse | accessToken, tokenType, userId, expiresAt | `AuthResponse` |
| NewProfile | displayName, bio, primaryCategory, skillRole, mediaUrls | `NewProfile` |
| ProfileResponse | id, userId (+ NewProfile) | `ProfileResponse` |
| NewGroupListing | groupName, description, category, creatorSkillRole, neededRoles | `NewGroupListing` |
| GroupListingResponse | id, members (+ NewGroupListing) | `GroupListingResponse` |
| GroupMember | userId, memberRole, skillRole | `GroupMember` |
| AddMemberRequest | userId, skillRole | `AddMemberRequest` |
| NewJoinRequest | skillRole, message | `NewJoinRequest` |
| JoinRequest | id, groupId, groupName, category, skillRole, message, status, createdAt, answeredAt, unread, requester | `JoinRequest` |
| JoinRequestSummary | pendingReceived, unreadAnswers | `JoinRequestSummary` |
| NewProject | groupId, title, description | `NewProject` |
| ProjectResponse | id, progressStage, isShared (+ NewProject) | `ProjectResponse` |
| ProgressUpdateRequest | progressStage | `ProgressUpdateRequest` |
| Problem | title, status, code, detail | `Problem` |
| TagCategory | category, roles | `TagCategory` |

Note: `ProfileResponse`, `GroupListingResponse`, and `ProjectResponse` inherit their base
attributes through `allOf`; the diagram shows this as generalization instead of repeating them.

The refresh token is not an attribute of `AuthResponse`: it is sent only as the `httpOnly` cookie
`cohobby_refresh`. `refreshSession` also returns `AuthResponse`, and has no request body.

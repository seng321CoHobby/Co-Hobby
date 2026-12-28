# UML Use-Case Diagram

Covers the seven first-release user stories (US-01 to US-07), the accounts added for the final
submission (US-08, US-09) and the join requests added after `v1.1.0` (US-10, US-11), and no other scope. Each use case is
tagged with its user story and the SRS use case that describes its flows (`docs/06-srs.md` §4).
PNG export: `uml-use-case.png`.

```mermaid
---
title: Collabio - UML Use-Case Diagram (US-01 to US-11)
config:
  flowchart:
    wrappingWidth: 340
---
flowchart LR
    hobbyist["<b>Hobbyist</b><br/>«actor»"]
    owner["<b>Project Owner</b><br/>«actor»"]

    owner -- "generalization<br/>(is a Hobbyist)" --> hobbyist

    subgraph system["Collabio Platform"]
        direction TB
        uc_register(["Register account<br/>US-08, US-09 · UC-06"])
        uc_login(["Log in<br/>US-08, US-09 · UC-06"])
        uc_refresh(["Stay signed in<br/>US-08, US-09 · UC-06"])
        uc_logout(["Log out<br/>US-08, US-09 · UC-06"])
        uc_tags(["View hobby tags<br/>US-01 · UC-01"])
        uc_profile(["Create profile<br/>US-01 · UC-01"])
        uc_group(["Create group<br/>US-02 · UC-02"])
        uc_search(["Search groups<br/>US-03 · UC-03"])
        uc_feed(["Browse public feed<br/>US-07 · UC-05"])
        uc_add(["Add member to open role<br/>US-04 · UC-04"])
        uc_ask(["Ask to join a group<br/>US-10 · UC-07"])
        uc_answers(["See answers to requests<br/>US-10 · UC-07"])
        uc_answer(["Approve or deny request<br/>US-11 · UC-07"])
        uc_start(["Start project<br/>US-05 · UC-05"])
        uc_adv(["Advance milestone<br/>US-06 · UC-05"])
        uc_share(["Share completed project<br/>US-07 · UC-05"])
        uc_auth(["Authenticate<br/>(verify Bearer JWT)"])
    end

    hobbyist --- uc_register
    hobbyist --- uc_login
    hobbyist --- uc_refresh
    hobbyist --- uc_logout
    hobbyist --- uc_tags
    hobbyist --- uc_profile
    hobbyist --- uc_group
    hobbyist --- uc_search
    hobbyist --- uc_feed
    hobbyist --- uc_ask
    hobbyist --- uc_answers

    owner --- uc_add
    owner --- uc_answer
    owner --- uc_start
    owner --- uc_adv
    owner --- uc_share

    uc_profile -. "«include»" .-> uc_auth
    uc_group -. "«include»" .-> uc_auth
    uc_add -. "«include»" .-> uc_auth
    uc_ask -. "«include»" .-> uc_auth
    uc_answers -. "«include»" .-> uc_auth
    uc_answer -. "«include»" .-> uc_auth
    uc_start -. "«include»" .-> uc_auth
    uc_adv -. "«include»" .-> uc_auth
    uc_share -. "«include»" .-> uc_auth

    classDef actor fill:#ffffff,stroke:#333333,color:#000000
    classDef usecase fill:#fff8dc,stroke:#8a6d00,color:#000000
    classDef shared fill:#e8f0fe,stroke:#1a56c4,color:#000000
    class hobbyist,owner actor
    class uc_register,uc_login,uc_refresh,uc_logout,uc_tags,uc_profile,uc_group,uc_search,uc_feed,uc_ask,uc_answers,uc_add,uc_answer,uc_start,uc_adv,uc_share usecase
    class uc_auth shared
```

## Actors

| Actor | Kind | Notes |
|---|---|---|
| Hobbyist | Primary | Has an account, or registers one. Viewing tags, searching groups and browsing the feed also work without login. |
| Project Owner | Primary | A Hobbyist who created a group (OWNER member role). Inherits every Hobbyist use case through the generalization. |

## Use cases

| Use case | Actor | User story | SRS use case | API operation |
|---|---|---|---|---|
| Register account | Hobbyist | US-08, US-09 | UC-06 | `register` |
| Log in | Hobbyist | US-08, US-09 | UC-06 | `login` |
| Stay signed in | Hobbyist (the web app does it for them) | US-08, US-09 | UC-06 | `refreshSession` |
| Log out | Hobbyist | US-08, US-09 | UC-06 | `logout` |
| View hobby tags | Hobbyist | US-01 | UC-01 | `getTags` |
| Create profile | Hobbyist | US-01 | UC-01 | `createProfile` |
| Create group | Hobbyist (becomes Project Owner) | US-02 | UC-02 | `createGroup` |
| Search groups | Hobbyist | US-03 | UC-03 | `listAvailableGroups` |
| Browse public feed | Hobbyist | US-07 | UC-05 | `getSharedProjectsFeed` |
| Add member to open role | Project Owner | US-04 | UC-04 | `addGroupMember` |
| Ask to join a group | Hobbyist | US-10 | UC-07 | `requestToJoin` |
| See answers to requests | Hobbyist | US-10 | UC-07 | `listSentJoinRequests`, `markJoinRequestAnswersRead`, `getJoinRequestSummary` |
| Approve or deny request | Project Owner | US-11 | UC-07 | `listReceivedJoinRequests`, `approveJoinRequest`, `denyJoinRequest`, `getJoinRequestSummary` |
| Start project | Project Owner | US-05 | UC-05 | `createProject` |
| Advance milestone | Project Owner | US-06 | UC-05 | `updateProjectProgress` |
| Share completed project | Project Owner | US-07 | UC-05 | `shareProject` |
| Authenticate («include») | — | Shared by US-01, US-02, US-04 to US-07, US-10, US-11 | "System authenticates the token" step of UC-01, UC-02, UC-04, UC-05, UC-07 | Bearer JWT check on every non-public operation |

## Notation notes

- **Generalization:** Project Owner is a Hobbyist. Mermaid flowcharts cannot draw the UML hollow
  triangle arrowhead, so the generalization is drawn as a labelled solid arrow from Project Owner
  to Hobbyist.
- **«include»:** every use case that needs a Bearer JWT always includes *Authenticate*. The three
  public use cases (view tags, search groups, browse feed) and the four account use cases do not
  include it, matching the `security: []` operations in `api/openapi.yaml`.
- **No identity provider:** until Sprint 3 the diagram had an External Identity Provider as a
  secondary actor. The system now issues and verifies its own tokens
  (DD-03 in `docs/08-architecture.md`), so no outside actor takes part in *Authenticate*.
- The Hobbyist who is added to a group is not linked to *Add member to open role*: the Project
  Owner performs the whole interaction and the added user takes no action in the system.
- Actors are drawn as boxes with the «actor» stereotype because Mermaid has no stick-figure shape.

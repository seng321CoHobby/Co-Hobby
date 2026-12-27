# C4 Level 2 — Container Diagram (standalone source)

Canonical copy lives in `docs/08-architecture.md` §3.2. Keep this file in sync when the diagram changes.

```mermaid
---
title: Container diagram for the Collabio Platform (C4 Level 2)
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Registers, creates a profile,<br/>searches groups, browses the feed"]
    owner["<b>Project Owner</b><br/>[Person]<br/>Creates groups, assigns members,<br/>manages project milestones"]

    subgraph collabio["Collabio Platform [Software System]"]
        web["<b>Web Frontend</b><br/>[Container: React, TypeScript, Vite]<br/>Single-page app: login, register, profile, group,<br/>milestone and feed screens;<br/>keeps the access token in memory only"]
        api["<b>REST API</b><br/>[Container: Java 21, Spring Boot]<br/>Implements api/openapi.yaml under /api/v1;<br/>registers users, issues and verifies tokens,<br/>enforces OWNER rules and sequential stages"]
        db[("<b>Database</b><br/>[Container: PostgreSQL 16]<br/>Accounts, refresh token hashes, tags, profiles,<br/>media URLs, groups, members,<br/>join requests, projects;<br/>schema versioned with Flyway")]
    end

    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>the platform stores URLs only"]

    hobbyist -- "Uses<br/>[HTTPS]" --> web
    owner -- "Uses<br/>[HTTPS]" --> web
    web -- "Registers, logs in,<br/>refreshes, logs out<br/>[HTTPS / JSON +<br/>httpOnly refresh cookie]" --> api
    web -- "Calls the other operations<br/>[HTTPS / JSON, Bearer JWT<br/>except on public reads]" --> api
    api -- "Reads and writes,<br/>migrates the schema<br/>[JDBC / SQL]" --> db
    hobbyist -- "Uploads portfolio media<br/>[HTTPS]" --> media
    api -. "References media<br/>by stored URL<br/>(no runtime call)" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef container fill:#438dd5,stroke:#2e6295,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class web,api,db container
    class media ext
    style collabio fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
```

PNG export: `c4-containers.png`, rendered from the block above with Mermaid (mermaid.live or mermaid-cli).

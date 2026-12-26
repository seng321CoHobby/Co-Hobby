# C4 Level 1 — System Context Diagram (standalone source)

Canonical copy lives in `docs/08-architecture.md` §3.1. Keep this file in sync when the diagram changes.

```mermaid
---
title: System Context diagram for the Collabio Platform (C4 Level 1)
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Registers, keeps a profile, finds groups<br/>by hobby category and open skill role"]
    owner["<b>Project Owner</b><br/>[Person]<br/>A hobbyist who created a group:<br/>assigns members to open roles,<br/>tracks project milestones"]
    system["<b>Collabio Platform</b><br/>[Software System]<br/>Accounts and sign-in, hobby profiles,<br/>group discovery, sequential milestones,<br/>completed-project sharing"]
    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>the platform stores URLs only"]

    hobbyist -- "Registers, logs in,<br/>creates profile, searches<br/>groups, browses feed<br/>[HTTPS]" --> system
    owner -- "Creates groups, assigns<br/>members, manages and<br/>shares projects<br/>[HTTPS]" --> system
    hobbyist -- "Uploads portfolio media<br/>[HTTPS]" --> media
    system -. "References media<br/>by stored URL<br/>(no runtime call)" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef sys fill:#1168bd,stroke:#0b4884,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class system sys
    class media ext
```

PNG export: `c4-context.png`, rendered from the block above with Mermaid (mermaid.live or mermaid-cli).

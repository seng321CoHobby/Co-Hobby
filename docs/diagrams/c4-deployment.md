# C4 Deployment Diagram (standalone source)

Canonical copy lives in `docs/08-architecture.md` §3.4. Keep this file in sync when the diagram,
`render.yaml` or `docker-compose.yml` changes.

```mermaid
---
title: Deployment diagram for the Collabio Platform
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    subgraph live["Live demo: Render, free plan (render.yaml)"]
        direction TB
        rbrowser["<b>Browser</b><br/>[any device]"]
        rweb["<b>collabio-hobby</b> and <b>cohobby-web</b><br/>[two Render static sites, same build]<br/>Each serves the built web app"]
        rapi["<b>cohobby-api</b><br/>[Render web service, Docker]<br/>Spring Boot API, demo profile"]
        rdb[("<b>cohobby-db</b><br/>[Render PostgreSQL 16]")]
        rbrowser -- "Web app and /api/*<br/>[HTTPS, one origin]" --> rweb
        rweb -- "Rewrites /api/*<br/>[HTTPS]" --> rapi
        rapi -- "[JDBC]" --> rdb
    end

    subgraph local["One machine: docker compose up --build (docker-compose.yml)"]
        direction TB
        lbrowser["<b>Browser</b><br/>[localhost:3000]"]
        lweb["<b>web</b><br/>[nginx container, port 3000 to 80]<br/>Serves the built web app"]
        lapi["<b>api</b><br/>[Java 21 container, port 8080]<br/>Spring Boot API, demo profile"]
        ldb[("<b>db</b><br/>[postgres:16-alpine container]<br/>Volume cohobby-pgdata")]
        lbrowser -- "Web app and /api/*<br/>[HTTP, one origin]" --> lweb
        lweb -- "Proxies /api/*<br/>[HTTP]" --> lapi
        lapi -- "[JDBC]" --> ldb
    end

    classDef client fill:#ffffff,stroke:#444444,color:#000000
    classDef container fill:#438dd5,stroke:#2e6295,color:#ffffff
    class rbrowser,lbrowser client
    class rweb,rapi,rdb,lweb,lapi,ldb container
    style live fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
    style local fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
```

PNG export: `c4-deployment.png`, rendered from the block above with Mermaid (mermaid.live or mermaid-cli).

# Co-Hobby

[![CI](https://github.com/seng321CoHobby/Co-Hobby/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/seng321CoHobby/Co-Hobby/actions/workflows/ci.yml?query=branch%3Adevelop)

**Course:** SENG 321  
**Team Number:** 19  
**Project Name:** Co-Hobby

Co-Hobby helps solo hobbyists find groups with suitable skill vacancies and helps formed groups track and share their projects through sequential milestones.

## Team members

| GitHub | Role |
|---|---|
| [@beyazitKRGL](https://github.com/beyazitKRGL) | Product Owner |
| [@xa1res](https://github.com/xa1res) | Scrum Master |
| [@Bruhun](https://github.com/Bruhun) | Architect |
| [@yigitozkaya07](https://github.com/yigitozkaya07) | QA Engineer |
| [@sengProje64](https://github.com/sengProje64) | DevOps Engineer |
| [@bakicanerdogan](https://github.com/bakicanerdogan) | Implementation Engineer |

Full role and RACI details: [docs/03-roles-and-raci.md](docs/03-roles-and-raci.md).

## Sprint 1 deliverables

| # | Deliverable | File | Issue |
|---|---|---|---|
| 1 | Project proposal and license decision | [docs/01-project-proposal.md](docs/01-project-proposal.md) | [#1](https://github.com/seng321CoHobby/Co-Hobby/issues/1) |
| 2 | System vision and boundary | [docs/02-vision-and-boundary.md](docs/02-vision-and-boundary.md) | [#2](https://github.com/seng321CoHobby/Co-Hobby/issues/2) |
| 3 | OpenAPI 3.1.0 contract | [api/openapi.yaml](api/openapi.yaml) | [#3](https://github.com/seng321CoHobby/Co-Hobby/issues/3) |
| 4 | Team roles and RACI matrix | [docs/03-roles-and-raci.md](docs/03-roles-and-raci.md) | [#4](https://github.com/seng321CoHobby/Co-Hobby/issues/4) |
| 5 | Git-Flow policy | [docs/04-git-flow-policy.md](docs/04-git-flow-policy.md) | [#5](https://github.com/seng321CoHobby/Co-Hobby/issues/5) |
| 6 | Open-source license (MIT) | [LICENSE](LICENSE) | [#5](https://github.com/seng321CoHobby/Co-Hobby/issues/5) |
| 7 | Product backlog and Definition of Ready | [docs/05-product-backlog.md](docs/05-product-backlog.md) | [#6](https://github.com/seng321CoHobby/Co-Hobby/issues/6) |
| 8 | Combined Sprint 1 submission report | [docs/seng_321_sprint_1_submission.md](docs/seng_321_sprint_1_submission.md) | [#6](https://github.com/seng321CoHobby/Co-Hobby/issues/6) |

## Sprint 2 deliverables

| # | Deliverable | File | Issue |
|---|---|---|---|
| 1 | Software Requirements Specification | [docs/06-srs.md](docs/06-srs.md) | [#26](https://github.com/seng321CoHobby/Co-Hobby/issues/26) |
| 2 | Refined product backlog and Definition of Done | [docs/05-product-backlog.md](docs/05-product-backlog.md) | [#27](https://github.com/seng321CoHobby/Co-Hobby/issues/27) |
| 3 | Non-functional requirements, quality measures and verification plan | [docs/07-nfr-quality-measures.md](docs/07-nfr-quality-measures.md) | [#28](https://github.com/seng321CoHobby/Co-Hobby/issues/28), [#29](https://github.com/seng321CoHobby/Co-Hobby/issues/29) |
| 4 | UI/UX: Figma prototypes and user flows | [docs/09-ui-ux.md](docs/09-ui-ux.md) | [#30](https://github.com/seng321CoHobby/Co-Hobby/issues/30), [#31](https://github.com/seng321CoHobby/Co-Hobby/issues/31) |
| 5 | Architecture: C4 models and design decisions | [docs/08-architecture.md](docs/08-architecture.md) | [#32](https://github.com/seng321CoHobby/Co-Hobby/issues/32) |
| 6 | UML diagrams (use case, state, class, sequence) | [docs/diagrams/](docs/diagrams/) | [#33](https://github.com/seng321CoHobby/Co-Hobby/issues/33), [#34](https://github.com/seng321CoHobby/Co-Hobby/issues/34) |
| 7 | Sprint 2 assessment checklist | [docs/10-sprint-2-assessment-checklist.md](docs/10-sprint-2-assessment-checklist.md) | [#24](https://github.com/seng321CoHobby/Co-Hobby/issues/24) |
| 8 | Combined Sprint 2 submission report | [docs/seng_321_sprint_2_submission.md](docs/seng_321_sprint_2_submission.md) | [#36](https://github.com/seng321CoHobby/Co-Hobby/issues/36) |

## Sprint 3 deliverables

| # | Deliverable | File | Issue |
|---|---|---|---|
| 1 | Sprint 3 assessment checklist | [docs/11-sprint-3-assessment-checklist.md](docs/11-sprint-3-assessment-checklist.md) | [#60](https://github.com/seng321CoHobby/Co-Hobby/issues/60) |
| 2 | MVP acceptance check and demo script | [docs/13-mvp-acceptance.md](docs/13-mvp-acceptance.md) | [#73](https://github.com/seng321CoHobby/Co-Hobby/issues/73) |

## Backend

The Spring Boot REST API lives in [`backend/`](backend/). See [backend/README.md](backend/README.md) for how to build, test, run it locally, and get a development token.

## Frontend

The React web app lives in [`frontend/`](frontend/). See [frontend/README.md](frontend/README.md) for how to install, run, lint, test, and build it.

## Project tracking

- [Issues](https://github.com/seng321CoHobby/Co-Hobby/issues)
- [Pull Requests](https://github.com/seng321CoHobby/Co-Hobby/pulls)
- [`sprint-1` release tag](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-1)
- [`sprint-2` release tag](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-2)

## Repository workflow

Work follows the lightweight Git-Flow model in [docs/04-git-flow-policy.md](docs/04-git-flow-policy.md): feature branches (`feature/<issue>-<short-name>`) merge into `develop` through reviewed pull requests, and assessed versions are released to `main` with a sprint tag.

## License

Original project code is released under the [MIT License](LICENSE).

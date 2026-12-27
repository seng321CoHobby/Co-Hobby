# SENG 321 – Individual Contributions (CONTRIBUTIONS.md)

- **Project Name:** Collabio (formerly Co-Hobby)
- **Team Number:** 19
- **GitHub Repository:** https://github.com/seng321CoHobby/Co-Hobby
- **Sprint 1 Release Tag:** [`sprint-1`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-1)
- **Sprint 2 Release Tag:** [`sprint-2`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-2)
- **Sprint 3 Release Tag:** [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3)
- **Final Release Tag:** [`v1.2.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.2.0) ([`v1.0.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.0.0) with the redesigned web UI and join requests)

Sprint 1 contributions are listed first. Sprint 2 contributions are in [Sprint 2 – Individual Contributions](#sprint-2--individual-contributions), Sprint 3 contributions in [Sprint 3 – Individual Contributions](#sprint-3--individual-contributions), and the final phase in [Final Submission – Individual Contributions](#final-submission--individual-contributions).


---

## Summary Table of Team Members


| Name & Surname | Student Number | GitHub Username | Project Role | Assigned Issue |
|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | 230201076 | [@beyazitKRGL](https://github.com/beyazitKRGL) | Product Owner | [Issue #1 (`DOC-01`)](https://github.com/seng321CoHobby/Co-Hobby/issues/1) |
| Mete Dugan | 240204029 | [@xa1res](https://github.com/xa1res) | Scrum Master | [Issue #4 (`DOC-03`)](https://github.com/seng321CoHobby/Co-Hobby/issues/4) |
| Enes Alp Erkmen | 240201009 | [@Bruhun](https://github.com/Bruhun) | Architect | [Issue #3 (`API-01`)](https://github.com/seng321CoHobby/Co-Hobby/issues/3) |
| Hüseyin Yiğit Özkaya | 240201052 | [@yigitozkaya07](https://github.com/yigitozkaya07) | QA Engineer | [Issue #6 (`DOC-04`)](https://github.com/seng321CoHobby/Co-Hobby/issues/6) |
| Abdullah Şar | 240201019 | [@sengProje64](https://github.com/sengProje64) | DevOps Engineer | [Issue #5 (`OPS-01`)](https://github.com/seng321CoHobby/Co-Hobby/issues/5) |
| Baki Can Erdoğan | 230201052 | [@bakicanerdogan](https://github.com/bakicanerdogan) | Implementation Engineer | [Issue #2 (`DOC-02`)](https://github.com/seng321CoHobby/Co-Hobby/issues/2) |


---


## Detailed Member Contributions


### 1. Yıldırım Beyazıt Köroğlu
- **Student Number:** 230201076
- **GitHub Username:** `@beyazitKRGL`
- **Role & Responsibilities:** **Product Owner** — Responsible for problem definition, stakeholder identification and analysis, defining the intended project outcome, first-release scope vs. deferred features, and assumptions/risks analysis.
- **Completed Work in Sprint 1:**
  - Authored the Project Proposal (`docs/01-project-proposal.md`) including problem evidence, stakeholder analysis table, feasibility assessment, first-release scope, and the assumptions/risks matrix.
  - Documented the MIT open-source license selection rationale and collaborated on user story prioritization (`US-02`).
- **GitHub Traceability Links:**
  - **Issue:** [Issue #1 – `[DOC-01]` Draft Co-Hobby Project Proposal and Open-Source License Decision](https://github.com/seng321CoHobby/Co-Hobby/issues/1)
  - **Pull Request:** [PR #10](https://github.com/seng321CoHobby/Co-Hobby/pull/10)
  - **Commits:** [Commits by `@beyazitKRGL`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=beyazitKRGL)


---


### 2. Baki Can Erdoğan
- **Student Number:** 230201052
- **GitHub Username:** `@bakicanerdogan`
- **Role & Responsibilities:** **Implementation Engineer** — Responsible for defining the system vision, software responsibility boundaries, external service interactions, domain schema modeling, and story effort estimation.
- **Completed Work in Sprint 1:**
  - Authored the System Vision and Boundary specification (`docs/02-vision-and-boundary.md`).
  - Created the labeled Mermaid system context diagram illustrating interactions between Solo Hobbyists, Project Owners, the Co-Hobby Platform, Identity Provider, and External Media Hosts.
  - Defined system interface, security, and domain constraints and contributed to `US-01` profile schema design.
- **GitHub Traceability Links:**
  - **Issue:** [Issue #2 – `[DOC-02]` Define System Vision and Labeled System Boundary Diagram](https://github.com/seng321CoHobby/Co-Hobby/issues/2)
  - **Pull Request:** [PR #16](https://github.com/seng321CoHobby/Co-Hobby/pull/16) *(final merge to `develop`; earlier PRs #8 and #13 were superseded during branch cleanup)*
  - **Reviewed PRs:** [PR Reviews by `@bakicanerdogan`](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+reviewed-by%3Abakicanerdogan) *(PRs #11, #12, #14)*
  - **Commits:** [Commits by `@bakicanerdogan`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=bakicanerdogan)


---


### 3. Enes Alp Erkmen
- **Student Number:** 240201009
- **GitHub Username:** `@Bruhun`
- **Role & Responsibilities:** **Architect** — Accountable for the overall system architecture, API-first contract design (`api/openapi.yaml`), system boundary alignment, and technical review of pull requests.
- **Completed Work in Sprint 1:**
  - Designed and validated the standalone OpenAPI 3.1.0 specification (`api/openapi.yaml`) covering `/tags`, `/profiles`, `/groups`, `/groups/{groupId}/members`, `/projects`, `/projects/{projectId}/progress`, `/projects/{projectId}/share`, and `/feed/projects`.
  - Modeled reusable component schemas separating `memberRole` (`OWNER`/`MEMBER`) from `skillRole`, and defined RFC 9457 `Problem` responses (`400`, `401`, `403`, `404`, `409`).
  - Initialized the GitHub organization issue structure and conducted peer reviews across feature pull requests.
- **GitHub Traceability Links:**
  - **Issue:** [Issue #3 – `[API-01]` Design Valid OpenAPI 3.1.0 Contract Draft](https://github.com/seng321CoHobby/Co-Hobby/issues/3)
  - **Pull Request:** [PR #7](https://github.com/seng321CoHobby/Co-Hobby/pull/7) *(plus cleanup PR #12 to revert the accidental merge into `main`)*
  - **Reviewed PRs:** [PR Reviews by `@Bruhun`](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+reviewed-by%3ABruhun) *(PRs #8, #10, #13, #16)*
  - **Commits:** [Commits by `@Bruhun`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=Bruhun)


---


### 4. Mete Dugan
- **Student Number:** 240204029
- **GitHub Username:** `@xa1res`
- **Role & Responsibilities:** **Scrum Master** — Accountable for team role definitions, RACI responsibility governance, Git-Flow process compliance, and repository documentation organization.
- **Completed Work in Sprint 1:**
  - Authored the Team Roles and RACI Matrix document (`docs/03-roles-and-raci.md`) ensuring single accountability (`A`) per deliverable row.
  - Structured the root `README.md` with project overview, team roster, and direct navigation links to all Sprint 1 deliverables.
  - Contributed to backlog refinement (`US-07`) and pull request coordination.
- **GitHub Traceability Links:**
  - **Issue:** [Issue #4 – `[DOC-03]` Document Team Roles, RACI Matrix, and Submission README](https://github.com/seng321CoHobby/Co-Hobby/issues/4)
  - **Pull Request:** [PR #9](https://github.com/seng321CoHobby/Co-Hobby/pull/9)
  - **Reviewed PRs:** [PR Reviews by `@xa1res`](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+reviewed-by%3Axa1res) *(PR #15)*
  - **Commits:** [Commits by `@xa1res`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=xa1res)


---


### 5. Abdullah Şar
- **Student Number:** 240201019
- **GitHub Username:** `@sengProje64`
- **Role & Responsibilities:** **DevOps Engineer** — Responsible for GitHub repository rulesets, branch protection on `main` and `develop`, open-source license configuration, CI workflow setup, and release tagging.
- **Completed Work in Sprint 1:**
  - Authored the Lightweight Git-Flow Policy document (`docs/04-git-flow-policy.md`) and added the root MIT `LICENSE` file.
  - Configured GitHub branch protection rulesets preventing direct pushes/deletions on `main` and `develop` and enforcing pull request reviews.
  - Added automated OpenAPI validation workflow and managed the `sprint-1` release tag.
- **GitHub Traceability Links:**
  - **Issue:** [Issue #5 – `[OPS-01]` Establish Git-Flow Policy, LICENSE File, and OpenAPI CI Check](https://github.com/seng321CoHobby/Co-Hobby/issues/5)
  - **Pull Request:** [PR #15](https://github.com/seng321CoHobby/Co-Hobby/pull/15)
  - **Commits:** [Commits by `@sengProje64`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=sengProje64)


---


### 6. Hüseyin Yiğit Özkaya
- **Student Number:** 240201052
- **GitHub Username:** `@yigitozkaya07`
- **Role & Responsibilities:** **QA Engineer** — Accountable for the Initial Product Backlog, Definition of Ready (DoR), testable acceptance criteria, OpenAPI contract verification, and Sprint 1 submission evidence validation.
- **Completed Work in Sprint 1:**
  - Authored the Initial Product Backlog (`docs/05-product-backlog.md`) structured into Epics, Features, and 7 prioritized User Stories (`US-01`–`US-07`) with story point estimates, dependencies, and owners.
  - Completed the Sprint 1 Peer-Review exercise and assembled the master Sprint 1 report (`docs/seng_321_sprint_1_submission.md`) and `CONTRIBUTIONS.md`.
- **GitHub Traceability Links:**
  - **Issue:** [Issue #6 – `[DOC-04]` Create Prioritized Initial Product Backlog and Definition of Ready](https://github.com/seng321CoHobby/Co-Hobby/issues/6)
  - **Pull Request:** [PR #14](https://github.com/seng321CoHobby/Co-Hobby/pull/14)
  - **Reviewed PRs:** [PR Reviews by `@yigitozkaya07`](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+reviewed-by%3Ayigitozkaya07) *(PRs #7, #9)*
  - **Commits:** [Commits by `@yigitozkaya07`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=yigitozkaya07)

---


## Sprint 2 – Individual Contributions

- **Sprint:** 2 – Requirements & Architecture (milestone due 2026-11-24)
- **Sprint 2 Release Tag:** [`sprint-2`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-2) (published from `main` through release PR [#54](https://github.com/seng321CoHobby/Co-Hobby/pull/54), OPS-04 #37)
- **Submission Report:** [`docs/seng_321_sprint_2_submission.md`](docs/seng_321_sprint_2_submission.md)

Each Sprint 2 issue names one Responsible author and one Reviewer, plus any Contributors. The table lists what each member authored and reviewed; the sections below link the evidence.

| Name & Surname | GitHub Username | Project Role | Sprint 2 Issues (Responsible) | Authored PRs | Reviewed PRs |
|---|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | [@beyazitKRGL](https://github.com/beyazitKRGL) | Product Owner | #26 | #42 | #44, #47 |
| Mete Dugan | [@xa1res](https://github.com/xa1res) | Scrum Master | #24, #36 | #49, #53, #56 | #54, #55, #57 |
| Enes Alp Erkmen | [@Bruhun](https://github.com/Bruhun) | Architect | #32, #33, #38 | #39, #41, #45, #46 | #40, #43, #44, #48, #49, #52 |
| Hüseyin Yiğit Özkaya | [@yigitozkaya07](https://github.com/yigitozkaya07) | QA Engineer | #27, #28, #35 | #43, #44, #57 | #42, #50, #51, #53, #56 |
| Abdullah Şar | [@sengProje64](https://github.com/sengProje64) | DevOps Engineer | #25, #29, #37 | #51, #52, #54, #55 | — |
| Baki Can Erdoğan | [@bakicanerdogan](https://github.com/bakicanerdogan) | Implementation Engineer | #30, #31, #34 | #40, #47, #48, #50 | #39, #41, #45, #46 |

*The QA sweep (#35, PR #57) and the release PR (#54, #37) were the last steps of the sprint; both were reviewed by @xa1res and merged before the `sprint-2` tag.*


---


### Sprint 2 — Yıldırım Beyazıt Köroğlu
- **Role & Responsibilities:** **Product Owner** — owns the requirements and represents the product view in the UI/UX work.
- **Completed Work in Sprint 2:**
  - Authored the Software Requirements Specification (`docs/06-srs.md`): eight functional requirements with rationale and acceptance criteria, use cases UC-01 to UC-05 with alternate and error flows, data and interface requirements aligned with `api/openapi.yaml`, and the requirements traceability matrix.
  - Gave product input to the Figma prototypes and reviewed them against the SRS use cases (#30).
  - Reviewed the refined backlog against the contract and the SRS error flows (#27).
- **GitHub Traceability Links:**
  - **Issue:** [Issue #26 – `[SRS-01]` Write the Detailed Software Requirements Specification](https://github.com/seng321CoHobby/Co-Hobby/issues/26)
  - **Pull Request:** [PR #42](https://github.com/seng321CoHobby/Co-Hobby/pull/42)
  - **Reviewed PRs:** [PR #44](https://github.com/seng321CoHobby/Co-Hobby/pull/44), [PR #47](https://github.com/seng321CoHobby/Co-Hobby/pull/47)
  - **Commits:** [Commits by `@beyazitKRGL`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=beyazitKRGL)


---


### Sprint 2 — Baki Can Erdoğan
- **Role & Responsibilities:** **Implementation Engineer** — owns the UI/UX deliverable and the structural UML models that Sprint 3 implementation follows.
- **Completed Work in Sprint 2:**
  - Designed the eight high-fidelity Figma screens for US-01 to US-07, exported them as PNGs (`docs/figma/`), and mapped each screen to its story, use case, FR and API operations (`docs/09-ui-ux.md` §1–§2).
  - Drew the three user-flow diagrams in Figma, with the error branches from the contract (`docs/09-ui-ux.md` §3, `docs/diagrams/user-flow-*.png`).
  - Drew the UML class diagram and the sequence diagrams for `addGroupMember` and `updateProjectProgress` (`docs/diagrams/uml-class.*`, `uml-seq-*.*`).
  - Contributed to and reviewed the C4 container diagram and design decisions (#32).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #30 – `[UX-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/30), [Issue #31 – `[UX-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/31), [Issue #34 – `[ARCH-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/34)
  - **Pull Requests:** [PR #40](https://github.com/seng321CoHobby/Co-Hobby/pull/40), [PR #47](https://github.com/seng321CoHobby/Co-Hobby/pull/47), [PR #48](https://github.com/seng321CoHobby/Co-Hobby/pull/48), [PR #50](https://github.com/seng321CoHobby/Co-Hobby/pull/50)
  - **Reviewed PRs:** [PR #39](https://github.com/seng321CoHobby/Co-Hobby/pull/39), [PR #41](https://github.com/seng321CoHobby/Co-Hobby/pull/41), [PR #45](https://github.com/seng321CoHobby/Co-Hobby/pull/45), [PR #46](https://github.com/seng321CoHobby/Co-Hobby/pull/46)
  - **Commits:** [Commits by `@bakicanerdogan`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=bakicanerdogan)


---


### Sprint 2 — Enes Alp Erkmen
- **Role & Responsibilities:** **Architect** — accountable for the architecture documentation and for keeping every document consistent with the API contract.
- **Completed Work in Sprint 2:**
  - Prepared the Sprint 2 document skeletons (`docs/06`–`09`, `docs/diagrams/README.md`) and drew the C4 Level 1 system context diagram (#38).
  - Authored `docs/08-architecture.md`: the C4 Level 2 container diagram, the architecture overview, and design decisions DD-01 to DD-04 linked to their NFRs.
  - Drew the UML use-case diagram and the milestone state diagram, and linked them from the SRS and the architecture document (#33).
  - Clarified the `403` response of `updateProjectProgress` as owner-only in `api/openapi.yaml` (PR #41).
  - Updated the repository description and topics (#25) and reviewed most Sprint 2 pull requests.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #32 – `[ARCH-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/32), [Issue #33 – `[ARCH-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/33), [Issue #38 – `[DOC-08]`](https://github.com/seng321CoHobby/Co-Hobby/issues/38)
  - **Pull Requests:** [PR #39](https://github.com/seng321CoHobby/Co-Hobby/pull/39), [PR #41](https://github.com/seng321CoHobby/Co-Hobby/pull/41), [PR #45](https://github.com/seng321CoHobby/Co-Hobby/pull/45), [PR #46](https://github.com/seng321CoHobby/Co-Hobby/pull/46)
  - **Reviewed PRs:** [PR #40](https://github.com/seng321CoHobby/Co-Hobby/pull/40), [PR #43](https://github.com/seng321CoHobby/Co-Hobby/pull/43), [PR #44](https://github.com/seng321CoHobby/Co-Hobby/pull/44), [PR #48](https://github.com/seng321CoHobby/Co-Hobby/pull/48), [PR #49](https://github.com/seng321CoHobby/Co-Hobby/pull/49), [PR #52](https://github.com/seng321CoHobby/Co-Hobby/pull/52)
  - **Commits:** [Commits by `@Bruhun`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=Bruhun)


---


### Sprint 2 — Mete Dugan
- **Role & Responsibilities:** **Scrum Master** — accountable for Sprint 2 planning, the assessment checklist, the submission report, and reviews of the QA sweep and the release.
- **Completed Work in Sprint 2:**
  - Built the Sprint 2 assessment checklist (`docs/10-sprint-2-assessment-checklist.md`), since no official rubric was shared. It covers deliverables D1–D4, the submission requirements, process and consistency checks, the report structure, and a contribution-balance check.
  - Confirmed the Sprint 2 milestone and labels on all Sprint 2 issues (#24).
  - Assembled this Sprint 2 submission report (`docs/seng_321_sprint_2_submission.md`) and the Sprint 2 section of `CONTRIBUTIONS.md` (#36).
  - Reviewer of the final QA sweep (#35) and the Sprint 2 release (#37).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #24 – `[PROC-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/24), [Issue #36 – `[DOC-07]`](https://github.com/seng321CoHobby/Co-Hobby/issues/36)
  - **Pull Requests:** [PR #49](https://github.com/seng321CoHobby/Co-Hobby/pull/49), [PR #53](https://github.com/seng321CoHobby/Co-Hobby/pull/53), [PR #56](https://github.com/seng321CoHobby/Co-Hobby/pull/56)
  - **Reviewed PRs:** [PR #55](https://github.com/seng321CoHobby/Co-Hobby/pull/55), [PR #57](https://github.com/seng321CoHobby/Co-Hobby/pull/57); release PR [#54](https://github.com/seng321CoHobby/Co-Hobby/pull/54)
  - **Commits:** [Commits by `@xa1res`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=xa1res)


---


### Sprint 2 — Abdullah Şar
- **Role & Responsibilities:** **DevOps Engineer** — owns the verification tooling, the CI plan, repository hygiene, and the Sprint 2 release.
- **Completed Work in Sprint 2:**
  - Authored the quality-verification section of `docs/07-nfr-quality-measures.md` (§3): a verification tool, CI location and evidence for every NFR, the Sprint 3 CI plan, the demo-day load-test scenario, and the PR quality-gate checklist.
  - Removed the remaining demo template files (`index.html`, `package.json`) and recorded the clarification of the `@xekone1` commit author in `CONTRIBUTIONS.md` (#25).
  - Responsible for the Sprint 2 release: the `develop` → `main` release PR, the `sprint-2` tag and the GitHub Release (#37).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #25 – `[OPS-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/25), [Issue #29 – `[NFR-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/29), [Issue #37 – `[OPS-04]`](https://github.com/seng321CoHobby/Co-Hobby/issues/37)
  - **Pull Requests:** [PR #51](https://github.com/seng321CoHobby/Co-Hobby/pull/51), [PR #52](https://github.com/seng321CoHobby/Co-Hobby/pull/52), [PR #54](https://github.com/seng321CoHobby/Co-Hobby/pull/54) (release), [PR #55](https://github.com/seng321CoHobby/Co-Hobby/pull/55)
  - **Commits:** [Commits by `@sengProje64`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=sengProje64)


---


### Sprint 2 — Hüseyin Yiğit Özkaya
- **Role & Responsibilities:** **QA Engineer** — accountable for measurable quality targets, backlog readiness, and the final Sprint 2 QA sweep.
- **Completed Work in Sprint 2:**
  - Authored the NFR catalogue (`docs/07-nfr-quality-measures.md` §1–§2, §4): fourteen NFRs across performance, security, usability, reliability, maintainability and accessibility. Each has a measurable validation target and a verification method.
  - Refined the product backlog (`docs/05-product-backlog.md`): re-validated estimates (26 SP), acceptance criteria extended with the SRS error flows, the Definition of Done, the Sprint 3 implementation order, and scope control.
  - Contributed to and reviewed the SRS (#26); reviewed the verification-tooling section (#29), the user-flow diagrams (#31), and the submission report (#36).
  - Responsible for the final QA sweep and the Sprint 2 peer-review exercise (#35); contributor to and reviewer of the submission report (#36).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #27 – `[DOC-06]`](https://github.com/seng321CoHobby/Co-Hobby/issues/27), [Issue #28 – `[NFR-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/28), [Issue #35 – `[QA-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/35)
  - **Pull Requests:** [PR #43](https://github.com/seng321CoHobby/Co-Hobby/pull/43), [PR #44](https://github.com/seng321CoHobby/Co-Hobby/pull/44), [PR #57](https://github.com/seng321CoHobby/Co-Hobby/pull/57)
  - **Reviewed PRs:** [PR #42](https://github.com/seng321CoHobby/Co-Hobby/pull/42), [PR #50](https://github.com/seng321CoHobby/Co-Hobby/pull/50), [PR #51](https://github.com/seng321CoHobby/Co-Hobby/pull/51), [PR #53](https://github.com/seng321CoHobby/Co-Hobby/pull/53), [PR #56](https://github.com/seng321CoHobby/Co-Hobby/pull/56)
  - **Commits:** [Commits by `@yigitozkaya07`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=yigitozkaya07)


---


## Sprint 3 – Individual Contributions

- **Sprint:** 3 – MVP, CI and Tests (due 2026-12-14)
- **Sprint 3 Release Tag:** [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3) (published from `main` through release PR [#97](https://github.com/seng321CoHobby/Co-Hobby/pull/97), OPS-07 #74)
- **Live demo:** <https://cohobby-web.onrender.com>

Each Sprint 3 issue names one Responsible member and one Reviewer. The table lists what each member was responsible for, authored and reviewed, counted up to PR #99 (2026-12-13); the sections below link the evidence.

| Name & Surname | GitHub Username | Project Role | Sprint 3 Issues (Responsible) | Authored PRs | Reviewed PRs |
|---|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | [@beyazitKRGL](https://github.com/beyazitKRGL) | Product Owner | #65, #73 | #81, #89, #93, #98 | #83, #91, #95 |
| Baki Can Erdoğan | [@bakicanerdogan](https://github.com/bakicanerdogan) | Implementation Engineer | #62, #64 | #78, #79 | #77, #85, #86 |
| Enes Alp Erkmen | [@Bruhun](https://github.com/Bruhun) | Architect | #61, #67, #72 | #77, #85, #86, #94, #96 | #78, #80, #81, #88, #97 |
| Mete Dugan | [@xa1res](https://github.com/xa1res) | Scrum Master | #60, #70, #75 | #80, #91 | #87 |
| Abdullah Şar | [@sengProje64](https://github.com/sengProje64) | DevOps Engineer | #63, #68, #69, #74 | #87, #88, #97 | #82, #84, #90, #92, #94, #96, #99 |
| Hüseyin Yiğit Özkaya | [@yigitozkaya07](https://github.com/yigitozkaya07) | QA Engineer | #66, #71, #76 | #82, #83, #84, #90, #92, #95, #99 | #79, #89, #93, #98 |

*Notes:*

- *OPS-05 (#63) was planned for @sengProje64. @yigitozkaya07 implemented it (PR #82) and @sengProje64 reviewed it.*
- *PRs #58 and #59 (@sengProje64, reviewed by @xa1res) corrected Sprint 2 documents after the `sprint-2` release, so they are not counted here.*


---


### Sprint 3 — Yıldırım Beyazıt Köroğlu
- **Role & Responsibilities:** **Product Owner** — owns the MVP acceptance and the demo, and implemented one user story.
- **Completed Work in Sprint 3:**
  - Implemented group creation with open roles (US-02): `POST /groups`, which stores the group, its OWNER and the open role slots in one transaction, and the Create Group screen, with tests (PR #81).
  - Ran the MVP acceptance check for US-01 to US-07 and recorded it in `docs/13-mvp-acceptance.md`: all 50 API checks and the browser walk-through passed on the final run (PRs #89, #93).
  - Updated the implementation status in the SRS traceability matrix (`docs/06-srs.md` §8).
  - Wrote the 5-minute demo script and updated it for the live demo (PR #98).
  - Reviewed US-03, US-07 and the first part of the QA sweep.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #65 – `[US-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/65), [Issue #73 – `[PO-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/73)
  - **Pull Requests:** [PR #81](https://github.com/seng321CoHobby/Co-Hobby/pull/81), [PR #89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [PR #93](https://github.com/seng321CoHobby/Co-Hobby/pull/93), [PR #98](https://github.com/seng321CoHobby/Co-Hobby/pull/98)
  - **Reviewed PRs:** [PR #83](https://github.com/seng321CoHobby/Co-Hobby/pull/83), [PR #91](https://github.com/seng321CoHobby/Co-Hobby/pull/91), [PR #95](https://github.com/seng321CoHobby/Co-Hobby/pull/95)
  - **Commits:** [Commits by `@beyazitKRGL`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=beyazitKRGL)


---


### Sprint 3 — Baki Can Erdoğan
- **Role & Responsibilities:** **Implementation Engineer** — set up the web frontend and implemented the first user story.
- **Completed Work in Sprint 3:**
  - Set up the React and Vite frontend: routes for the eight prototype screens, the shared API client with Problem error handling, the dev sign-in, and the styles from the Figma prototypes (PR #78).
  - Implemented hobby tags and profile creation (US-01): `GET /tags`, `POST /profiles`, the tag seed data, and the Profile Creation screen (PR #79).
  - Made the media link check run in linear time (`047efe9`).
  - Reviewed the backend skeleton, US-04 (including a live test with parallel requests for one role), and the additional US-01 tests.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #62 – `[ARCH-05]`](https://github.com/seng321CoHobby/Co-Hobby/issues/62), [Issue #64 – `[US-01]`](https://github.com/seng321CoHobby/Co-Hobby/issues/64)
  - **Pull Requests:** [PR #78](https://github.com/seng321CoHobby/Co-Hobby/pull/78), [PR #79](https://github.com/seng321CoHobby/Co-Hobby/pull/79)
  - **Reviewed PRs:** [PR #77](https://github.com/seng321CoHobby/Co-Hobby/pull/77), [PR #85](https://github.com/seng321CoHobby/Co-Hobby/pull/85), [PR #86](https://github.com/seng321CoHobby/Co-Hobby/pull/86)
  - **Commits:** [Commits by `@bakicanerdogan`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=bakicanerdogan)


---


### Sprint 3 — Enes Alp Erkmen
- **Role & Responsibilities:** **Architect** — set up the backend, implemented one user story, and deployed the MVP.
- **Completed Work in Sprint 3:**
  - Set up the Spring Boot backend: the layered structure, the Flyway schema, JWT security, and `application/problem+json` error handling (PR #77).
  - Implemented owner-only member assignment to open roles (US-04): `POST /groups/{groupId}/members` with row locking, so two parallel requests cannot fill the same role, and the Member Assignment screen (PR #85).
  - Added more backend and frontend tests for US-01 (PR #86).
  - Deployed the MVP: Dockerfiles, `docker compose` for the whole system, the Render blueprint, the demo seed data, and the live demo links in `README.md` (PRs #94, #96).
  - Opened the Sprint 3 issues (#60 to #76), and reviewed and merged the release PR (#97).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #61 – `[ARCH-04]`](https://github.com/seng321CoHobby/Co-Hobby/issues/61), [Issue #67 – `[US-04]`](https://github.com/seng321CoHobby/Co-Hobby/issues/67), [Issue #72 – `[OPS-06]`](https://github.com/seng321CoHobby/Co-Hobby/issues/72)
  - **Pull Requests:** [PR #77](https://github.com/seng321CoHobby/Co-Hobby/pull/77), [PR #85](https://github.com/seng321CoHobby/Co-Hobby/pull/85), [PR #86](https://github.com/seng321CoHobby/Co-Hobby/pull/86), [PR #94](https://github.com/seng321CoHobby/Co-Hobby/pull/94), [PR #96](https://github.com/seng321CoHobby/Co-Hobby/pull/96)
  - **Reviewed PRs:** [PR #78](https://github.com/seng321CoHobby/Co-Hobby/pull/78), [PR #80](https://github.com/seng321CoHobby/Co-Hobby/pull/80), [PR #81](https://github.com/seng321CoHobby/Co-Hobby/pull/81), [PR #88](https://github.com/seng321CoHobby/Co-Hobby/pull/88), [PR #97](https://github.com/seng321CoHobby/Co-Hobby/pull/97) (release)
  - **Commits:** [Commits by `@Bruhun`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=Bruhun)


---


### Sprint 3 — Mete Dugan
- **Role & Responsibilities:** **Scrum Master** — accountable for the Sprint 3 plan and the submission report, and implemented one user story.
- **Completed Work in Sprint 3:**
  - Built the Sprint 3 assessment checklist (`docs/11-sprint-3-assessment-checklist.md`) with the mid-sprint check, and confirmed the milestone, owner and reviewer of every Sprint 3 issue (PR #80).
  - Implemented sharing completed projects and the public feed (US-07): `POST /projects/{projectId}/share`, `GET /feed/projects`, and the Share Project and Feed screens, with tests (PR #91).
  - Reviewed US-05 against the API contract and its acceptance criteria.
  - Responsible for the Sprint 3 submission report (#75).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #60 – `[PROC-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/60), [Issue #70 – `[US-07]`](https://github.com/seng321CoHobby/Co-Hobby/issues/70), [Issue #75 – `[DOC-10]`](https://github.com/seng321CoHobby/Co-Hobby/issues/75)
  - **Pull Requests:** [PR #80](https://github.com/seng321CoHobby/Co-Hobby/pull/80), [PR #91](https://github.com/seng321CoHobby/Co-Hobby/pull/91)
  - **Reviewed PRs:** [PR #87](https://github.com/seng321CoHobby/Co-Hobby/pull/87)
  - **Commits:** [Commits by `@xa1res`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=xa1res)


---


### Sprint 3 — Abdullah Şar
- **Role & Responsibilities:** **DevOps Engineer** — implemented two user stories, reviewed the CI and test work, and published the release.
- **Completed Work in Sprint 3:**
  - Implemented project creation in the PLANNING stage (US-05): `POST /projects` and the project form on the Milestones screen (PR #87).
  - Implemented sequential milestone stages (US-06): `PATCH /projects/{projectId}/progress`, with the stage rules in one domain class and tests for every stage transition (PR #88).
  - Published the Sprint 3 release: the `develop` → `main` release PR, the `sprint-3` tag, and the GitHub Release with the CI test and coverage reports (PR #97).
  - Reviewed the CI pipeline, the test suite, the test report and the deployment. The review of PR #84 found a problem in the shared test setup, which was fixed before the merge.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #63 – `[OPS-05]`](https://github.com/seng321CoHobby/Co-Hobby/issues/63), [Issue #68 – `[US-05]`](https://github.com/seng321CoHobby/Co-Hobby/issues/68), [Issue #69 – `[US-06]`](https://github.com/seng321CoHobby/Co-Hobby/issues/69), [Issue #74 – `[OPS-07]`](https://github.com/seng321CoHobby/Co-Hobby/issues/74)
  - **Pull Requests:** [PR #87](https://github.com/seng321CoHobby/Co-Hobby/pull/87), [PR #88](https://github.com/seng321CoHobby/Co-Hobby/pull/88), [PR #97](https://github.com/seng321CoHobby/Co-Hobby/pull/97) (release)
  - **Reviewed PRs:** [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82), [PR #84](https://github.com/seng321CoHobby/Co-Hobby/pull/84), [PR #90](https://github.com/seng321CoHobby/Co-Hobby/pull/90), [PR #92](https://github.com/seng321CoHobby/Co-Hobby/pull/92), [PR #94](https://github.com/seng321CoHobby/Co-Hobby/pull/94), [PR #96](https://github.com/seng321CoHobby/Co-Hobby/pull/96), [PR #99](https://github.com/seng321CoHobby/Co-Hobby/pull/99)
  - **Commits:** [Commits by `@sengProje64`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=sengProje64)


---


### Sprint 3 — Hüseyin Yiğit Özkaya
- **Role & Responsibilities:** **QA Engineer** — implemented one user story and the CI pipeline, and is accountable for the test suite, the test report and the final QA sweep.
- **Completed Work in Sprint 3:**
  - Implemented group search by category and role (US-03): `GET /groups` and the Group Search and Group Detail screens, with tests (PR #83).
  - Built the GitHub Actions CI pipeline with the 50% coverage gate (PR #82, for #63).
  - Added the shared test fixtures, the 401 and 403 role matrices for the write endpoints, and the checks of the Problem error format (PRs #84, #90).
  - Wrote the test report (`docs/12-test-report.md`): 342 backend and 141 frontend tests, with 94.1% and 97.25% line coverage (PRs #90, #92, #99).
  - Did the first part of the final QA sweep and recorded its findings in the assessment checklist (PRs #95, #99).
  - Reviewed US-01 and added the fixes from that review to PR #79; reviewed the MVP acceptance documents.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #66 – `[US-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/66), [Issue #71 – `[QA-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/71), [Issue #76 – `[QA-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/76)
  - **Pull Requests:** [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82), [PR #83](https://github.com/seng321CoHobby/Co-Hobby/pull/83), [PR #84](https://github.com/seng321CoHobby/Co-Hobby/pull/84), [PR #90](https://github.com/seng321CoHobby/Co-Hobby/pull/90), [PR #92](https://github.com/seng321CoHobby/Co-Hobby/pull/92), [PR #95](https://github.com/seng321CoHobby/Co-Hobby/pull/95), [PR #99](https://github.com/seng321CoHobby/Co-Hobby/pull/99)
  - **Reviewed PRs:** [PR #79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [PR #89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [PR #93](https://github.com/seng321CoHobby/Co-Hobby/pull/93), [PR #98](https://github.com/seng321CoHobby/Co-Hobby/pull/98)
  - **Commits:** [Commits by `@yigitozkaya07`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=yigitozkaya07)


---


## Final Submission – Individual Contributions

- **Phase:** Final Submission (due 2026-12-27)
- **Final Release Tag:** [`v1.2.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.2.0) ([`v1.0.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.0.0) with the redesigned web UI and join requests)
- **Live system:** <https://collabio-hobby.onrender.com>

Each final issue (#108 to #122) names one Responsible member and one Reviewer. The table lists what each member was responsible for, authored and reviewed, counted from PR #123 up to PR #152 (2026-12-26); the sections below link the evidence. PR #126 is the one that adds this section.

| Name & Surname | GitHub Username | Project Role | Final Issues (Responsible) | Authored PRs | Reviewed PRs |
|---|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | [@beyazitKRGL](https://github.com/beyazitKRGL) | Product Owner | #112, #119 | #123, #124, #131, #135, #138, #139, #142, #146, #147, #151 | #128, #144, #145 |
| Baki Can Erdoğan | [@bakicanerdogan](https://github.com/bakicanerdogan) | Implementation Engineer | #110, #111 | #128, #137 | #144 |
| Enes Alp Erkmen | [@Bruhun](https://github.com/Bruhun) | Architect | #109, #117, #118 | #127, #141, #143, #144, #145, #149 | #125, #126, #129, #130, #131, #132, #133, #150, #152 |
| Mete Dugan | [@xa1res](https://github.com/xa1res) | Scrum Master | #108, #120, #122 | #125, #126 | #123, #130 |
| Abdullah Şar | [@sengProje64](https://github.com/sengProje64) | DevOps Engineer | #113, #115, #121 | #129, #130, #132, #133, #150, #152 | #127, #134, #136, #140 |
| Hüseyin Yiğit Özkaya | [@yigitozkaya07](https://github.com/yigitozkaya07) | QA Engineer | #114, #116 | #134, #136, #140 | #124, #126, #135, #137, #138, #139, #141, #142, #143, #146, #149, #151, #152 |

*Notes:*

- *PRs #100 to #107 finished the Sprint 3 report and release after the count in the Sprint 3 table, so they are not counted here: #101 and #102 (@xa1res), #100, #104 and #105 (@yigitozkaya07), #103 (@sengProje64), #106 and #107 (@Bruhun).*
- *The approval of PR #144 (@bakicanerdogan) was dismissed by a later push; @beyazitKRGL approved the new version.*


---


### Final Submission — Yıldırım Beyazıt Köroğlu
- **Role & Responsibilities:** **Product Owner** — owns the final acceptance check and the demo, and polished the web app.
- **Completed Work in the Final Phase:**
  - Polished the screens for the final demo: a usable phone layout, the same loading, empty and error states everywhere, the remaining differences from the Figma prototypes, and basic accessibility (PR #123).
  - Fixed the group search, which did not load the results again when the same search was repeated (PR #135).
  - Wrote the timed demo and defense plan with a backup plan (`docs/17-demo-and-defense.md`) and the final acceptance checklist (`docs/13-mvp-acceptance.md` §8), and kept both up to date (PRs #124, #139, #142, #146).
  - Added US-08 and US-09 to the product backlog and the SRS (PR #131).
  - Turned off the passwordless demo sign-in on the live site and in Docker Compose (PR #138, for #118).
  - Ran the acceptance checks that need no account on the live site (PRs #142, #146), then the live checks with accounts, and decided that the build is ready for the release (PR #151).
  - Reviewed US-09 and reported seven problems in the session handling, which were fixed before the merge (PR #128). Reviewed the final architecture documents and the new address in the documents (PRs #144, #145).
  - As contributor to #120, filled the finished work into the final report and drafted this section (PR #147).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #112 – `[UX-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/112), [Issue #119 – `[PO-02]`](https://github.com/seng321CoHobby/Co-Hobby/issues/119)
  - **Pull Requests:** [PR #123](https://github.com/seng321CoHobby/Co-Hobby/pull/123), [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124), [PR #131](https://github.com/seng321CoHobby/Co-Hobby/pull/131), [PR #135](https://github.com/seng321CoHobby/Co-Hobby/pull/135), [PR #138](https://github.com/seng321CoHobby/Co-Hobby/pull/138), [PR #139](https://github.com/seng321CoHobby/Co-Hobby/pull/139), [PR #142](https://github.com/seng321CoHobby/Co-Hobby/pull/142), [PR #146](https://github.com/seng321CoHobby/Co-Hobby/pull/146), [PR #147](https://github.com/seng321CoHobby/Co-Hobby/pull/147), [PR #151](https://github.com/seng321CoHobby/Co-Hobby/pull/151)
  - **Reviewed PRs:** [PR #128](https://github.com/seng321CoHobby/Co-Hobby/pull/128), [PR #144](https://github.com/seng321CoHobby/Co-Hobby/pull/144), [PR #145](https://github.com/seng321CoHobby/Co-Hobby/pull/145)
  - **Commits:** [Commits by `@beyazitKRGL`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=beyazitKRGL)


---


### Final Submission — Baki Can Erdoğan
- **Role & Responsibilities:** **Implementation Engineer** — implemented login and registration in the web app, and designed the brand.
- **Completed Work in the Final Phase:**
  - Implemented login, registration and token refresh in the web app (US-09): the access token is kept in memory only, the session survives a reload, a write request that gets a 401 refreshes the session once and is sent again, and protected pages bring the user back after login (PR #128).
  - Changed the API in the same PR, so that a refresh token replaced less than 30 seconds ago is still accepted when its answer got lost, and kept LF line endings in the shell scripts, so that the Docker stack starts on Windows.
  - Created the Collabio logo, app icon and favicon with usage notes (`docs/brand/`), and put the new name and logo into the web app (PR #137).
  - Reviewed the final architecture documents against the code (PR #144).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #110 – `[US-09]`](https://github.com/seng321CoHobby/Co-Hobby/issues/110), [Issue #111 – `[UX-04]`](https://github.com/seng321CoHobby/Co-Hobby/issues/111)
  - **Pull Requests:** [PR #128](https://github.com/seng321CoHobby/Co-Hobby/pull/128), [PR #137](https://github.com/seng321CoHobby/Co-Hobby/pull/137)
  - **Reviewed PRs:** [PR #144](https://github.com/seng321CoHobby/Co-Hobby/pull/144)
  - **Commits:** [Commits by `@bakicanerdogan`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=bakicanerdogan)


---


### Final Submission — Enes Alp Erkmen
- **Role & Responsibilities:** **Architect** — implemented the accounts and tokens of the API, and is responsible for the final architecture documents and the deployment.
- **Completed Work in the Final Phase:**
  - Implemented registration and JWT authentication (US-08): `/auth/register`, `/auth/login`, `/auth/refresh` and `/auth/logout`, BCrypt password hashes, and refresh tokens that are replaced on every use, with reuse detection (PR #127).
  - Added five hobby categories with ten demo accounts and five groups (PR #141), and a Collabio address for the live site (PR #143). Put the new address into the documents (PR #145).
  - Updated the architecture document and the diagrams to the final build (PRs #144, #149).
  - Reviewed the final plan, the Docker Compose, SonarQube and Render changes, and the backlog update. The reviews found that login failed on any address other than `http://localhost:3000` (PR #129) and that the backend tests were left out of the Sonar analysis (PR #130); both were fixed before the merge.
  - As contributor to US-09, found that a temporary server error signed the user out (PR #128).
  - Redesigned the web UI for `v1.1.0`: a new palette, fonts and navbar style on every screen (PR #156, after the count in the table).
  - Added join requests for `v1.2.0` (US-10, US-11): a hobbyist asks for an open role on the group page, and the owner approves or denies it on the new Requests page (PRs #160 to #164, after the count in the table).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #109 – `[US-08]`](https://github.com/seng321CoHobby/Co-Hobby/issues/109), [Issue #117 – `[ARCH-06]`](https://github.com/seng321CoHobby/Co-Hobby/issues/117), [Issue #118 – `[OPS-10]`](https://github.com/seng321CoHobby/Co-Hobby/issues/118), [Issue #155 – `[UX-05]`](https://github.com/seng321CoHobby/Co-Hobby/issues/155), [Issue #159 – `[US-10]`](https://github.com/seng321CoHobby/Co-Hobby/issues/159)
  - **Pull Requests:** [PR #127](https://github.com/seng321CoHobby/Co-Hobby/pull/127), [PR #141](https://github.com/seng321CoHobby/Co-Hobby/pull/141), [PR #143](https://github.com/seng321CoHobby/Co-Hobby/pull/143), [PR #144](https://github.com/seng321CoHobby/Co-Hobby/pull/144), [PR #145](https://github.com/seng321CoHobby/Co-Hobby/pull/145), [PR #149](https://github.com/seng321CoHobby/Co-Hobby/pull/149), [PR #156](https://github.com/seng321CoHobby/Co-Hobby/pull/156), [PR #160](https://github.com/seng321CoHobby/Co-Hobby/pull/160), [PR #161](https://github.com/seng321CoHobby/Co-Hobby/pull/161), [PR #162](https://github.com/seng321CoHobby/Co-Hobby/pull/162), [PR #163](https://github.com/seng321CoHobby/Co-Hobby/pull/163), [PR #164](https://github.com/seng321CoHobby/Co-Hobby/pull/164)
  - **Reviewed PRs:** [PR #125](https://github.com/seng321CoHobby/Co-Hobby/pull/125), [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126), [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129), [PR #130](https://github.com/seng321CoHobby/Co-Hobby/pull/130), [PR #131](https://github.com/seng321CoHobby/Co-Hobby/pull/131), [PR #132](https://github.com/seng321CoHobby/Co-Hobby/pull/132), [PR #133](https://github.com/seng321CoHobby/Co-Hobby/pull/133), [PR #150](https://github.com/seng321CoHobby/Co-Hobby/pull/150), [PR #152](https://github.com/seng321CoHobby/Co-Hobby/pull/152)
  - **Commits:** [Commits by `@Bruhun`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=Bruhun)


---


### Final Submission — Mete Dugan
- **Role & Responsibilities:** **Scrum Master** — is responsible for the final plan, the submission report and the final review sweep.
- **Completed Work in the Final Phase:**
  - Built the final assessment checklist (`docs/14-final-assessment-checklist.md`): every requirement with its issue, owner, reviewer and evidence, the risks and the release order. Recorded the mid-point check of 2026-12-23 (PR #125).
  - Wrote the final submission report (`docs/16-final-submission.md`, PR #126) and completed it after the release.
  - Reviewed the UI polish, with a local run of the build and the tests (PR #123), and the SonarQube job (PR #130).
  - Is responsible for the final review sweep and the upload to Microsoft Teams (#122).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #108 – `[PROC-03]`](https://github.com/seng321CoHobby/Co-Hobby/issues/108), [Issue #120 – `[DOC-11]`](https://github.com/seng321CoHobby/Co-Hobby/issues/120), [Issue #122 – `[QA-07]`](https://github.com/seng321CoHobby/Co-Hobby/issues/122)
  - **Pull Requests:** [PR #125](https://github.com/seng321CoHobby/Co-Hobby/pull/125), [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126)
  - **Reviewed PRs:** [PR #123](https://github.com/seng321CoHobby/Co-Hobby/pull/123), [PR #130](https://github.com/seng321CoHobby/Co-Hobby/pull/130)
  - **Commits:** [Commits by `@xa1res`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=xa1res)


---


### Final Submission — Abdullah Şar
- **Role & Responsibilities:** **DevOps Engineer** — is responsible for the Docker launch, the SonarQube analysis and the final release.
- **Completed Work in the Final Phase:**
  - Made the Docker Compose launch ready for the submission: health checks, all settings with defaults, demo accounts, a smoke test in the CI job `docker`, and the "Run with Docker" section of `README.md` (PR #129).
  - Added the SonarQube Cloud analysis of the backend and the frontend to CI, with the coverage of both and the quality gate (PRs #130, #132).
  - Put the API behind the address of the web app on Render, so that the refresh cookie works on the live site (PR #133, for #118), and checked the live site after the deployment of 2026-12-25 ([comment](https://github.com/seng321CoHobby/Co-Hobby/issues/118#issuecomment-8069505086)).
  - Reviewed US-08, the Sonar fixes with the technical debt report, the E2E tests and the final test figures.
  - Published the final release `v1.0.0`: the release PR to `main`, the annotated tag, and the GitHub Release with the reports (PRs #150, #152).
- **GitHub Traceability Links:**
  - **Issues:** [Issue #113 – `[OPS-08]`](https://github.com/seng321CoHobby/Co-Hobby/issues/113), [Issue #115 – `[OPS-09]`](https://github.com/seng321CoHobby/Co-Hobby/issues/115), [Issue #121 – `[OPS-11]`](https://github.com/seng321CoHobby/Co-Hobby/issues/121)
  - **Pull Requests:** [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129), [PR #130](https://github.com/seng321CoHobby/Co-Hobby/pull/130), [PR #132](https://github.com/seng321CoHobby/Co-Hobby/pull/132), [PR #133](https://github.com/seng321CoHobby/Co-Hobby/pull/133), [PR #150](https://github.com/seng321CoHobby/Co-Hobby/pull/150), [PR #152](https://github.com/seng321CoHobby/Co-Hobby/pull/152)
  - **Reviewed PRs:** [PR #127](https://github.com/seng321CoHobby/Co-Hobby/pull/127), [PR #134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [PR #136](https://github.com/seng321CoHobby/Co-Hobby/pull/136), [PR #140](https://github.com/seng321CoHobby/Co-Hobby/pull/140)
  - **Commits:** [Commits by `@sengProje64`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=sengProje64)


---


### Final Submission — Hüseyin Yiğit Özkaya
- **Role & Responsibilities:** **QA Engineer** — is responsible for the E2E tests, the test report and the technical debt report.
- **Completed Work in the Final Phase:**
  - Added nine Playwright E2E tests against the Docker Compose stack and the CI job `e2e` with its report (PR #136).
  - Fixed the three findings of the first SonarQube analysis and wrote the technical debt report (`docs/15-technical-debt-report.md`, PR #134).
  - Updated the test report (`docs/12-test-report.md`) with the final figures: 382 backend, 234 frontend and 9 E2E tests, with 94.9% and 97.58% line coverage (PRs #136, #140).
  - Ran the final acceptance check on Docker Compose: all 50 API calls, the login and session checks, and the demo script ([report](https://github.com/seng321CoHobby/Co-Hobby/issues/119#issuecomment-8074655095)).
  - Reviewed the demo plan and acceptance documents, the search fix, the logo, the demo sign-in change, the new categories, the new address and the recorded acceptance results. Tested PRs #135, #137, #138 and #139 together on the Docker stack before the merge.
- **GitHub Traceability Links:**
  - **Issues:** [Issue #114 – `[QA-04]`](https://github.com/seng321CoHobby/Co-Hobby/issues/114), [Issue #116 – `[QA-06]`](https://github.com/seng321CoHobby/Co-Hobby/issues/116)
  - **Pull Requests:** [PR #134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [PR #136](https://github.com/seng321CoHobby/Co-Hobby/pull/136), [PR #140](https://github.com/seng321CoHobby/Co-Hobby/pull/140)
  - **Reviewed PRs:** [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124), [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126), [PR #135](https://github.com/seng321CoHobby/Co-Hobby/pull/135), [PR #137](https://github.com/seng321CoHobby/Co-Hobby/pull/137), [PR #138](https://github.com/seng321CoHobby/Co-Hobby/pull/138), [PR #139](https://github.com/seng321CoHobby/Co-Hobby/pull/139), [PR #141](https://github.com/seng321CoHobby/Co-Hobby/pull/141), [PR #142](https://github.com/seng321CoHobby/Co-Hobby/pull/142), [PR #143](https://github.com/seng321CoHobby/Co-Hobby/pull/143), [PR #146](https://github.com/seng321CoHobby/Co-Hobby/pull/146), [PR #149](https://github.com/seng321CoHobby/Co-Hobby/pull/149), [PR #151](https://github.com/seng321CoHobby/Co-Hobby/pull/151), [PR #152](https://github.com/seng321CoHobby/Co-Hobby/pull/152)
  - **Commits:** [Commits by `@yigitozkaya07`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop?author=yigitozkaya07)


---

## Note on Commit Author Identities

The commit history of `develop` contains two commits that GitHub attributes to the external account [`@xekone1`](https://github.com/xekone1) instead of a team member's account:

| Commit | Author recorded in Git | Message |
|---|---|---|
| [`bfe7a31`](https://github.com/seng321CoHobby/Co-Hobby/commit/bfe7a31) | `Baki Can <bakican30@outlook.com.tr>` | `docs: add system vision and boundary (Refs #2)` |
| [`64838a6`](https://github.com/seng321CoHobby/Co-Hobby/commit/64838a6) | `Baki Can <bakican30@outlook.com.tr>` | `docs: add system vision and boundary (Refs #2)` |

**Clarification:** both commits were authored by **Baki Can Erdoğan** (`@bakicanerdogan`) from a secondary e-mail address (`bakican30@outlook.com.tr`) that is linked to the GitHub account `@xekone1`. They belong to Baki Can Erdoğan's `DOC-02` work (Issue #2, PRs #8, #13 and #16) and are not contributions from anyone outside Team 19. All later commits by this member use the `@bakicanerdogan` account.

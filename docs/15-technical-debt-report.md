# Technical Debt Report

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Phase:** Final Submission
**Status:** DRAFT of 2026-12-24. The debt register (§4) is filled in from code reviews and the known
limitations. The SonarQube Cloud figures (§1 to §3) are marked **TBD**: they come from the first
analysis, which needs #115 merged and the `SONAR_TOKEN` secret. Authored by @yigitozkaya07 (Issue
#116, QA-06); contributor @Bruhun; reviewer @sengProje64.

> Technical debt is work that was left out or done in a simpler way on purpose or by oversight, and
> that makes a later change slower or riskier. This report shows what the static analysis found,
> what was fixed, and what remains with the reason for it.

## 1. Summary

SonarQube Cloud analyses `backend/` (Java) and `frontend/` (TypeScript) as one project:
[dashboard](https://sonarcloud.io/project/overview?id=seng321CoHobby_Co-Hobby). The analysis runs in
the `sonar` job of `.github/workflows/ci.yml` with the quality gate "Sonar way".

| Measure | First analysis | Final build |
|---|---|---|
| Commit and CI run | TBD | TBD |
| Quality gate | TBD | TBD |
| Reliability rating (bugs) | TBD | TBD |
| Security rating (vulnerabilities) | TBD | TBD |
| Security hotspots reviewed | TBD | TBD |
| Maintainability rating (code smells) | TBD | TBD |
| Technical debt (time to fix the code smells) | TBD | TBD |
| Technical debt ratio | TBD | TBD |
| Coverage | TBD | TBD |
| Duplicated lines | TBD | TBD |

**How to read it.** The debt ratio compares the estimated time to fix all code smells with the
estimated time to write the code again. A ratio of 5% or less gets the best maintainability rating,
A. Sonar's coverage combines lines and branches of both modules, so it differs from the line
coverage in [`12-test-report.md`](12-test-report.md).

## 2. Issues before and after

| Severity | First analysis | Fixed | Accepted, with a reason in §3 | Final build |
|---|---|---|---|---|
| Blocker | TBD | TBD | TBD | TBD |
| Critical / High | TBD | TBD | TBD | TBD |
| Major / Medium | TBD | TBD | TBD | TBD |
| Minor / Low and Info | TBD | TBD | TBD | TBD |
| Security hotspots | TBD | TBD | TBD | TBD |

## 3. What was done with the findings

TBD: one row for each blocker and critical issue and each security hotspot, with the fix (commit) or
the reason why it is accepted.

| Finding | File | Decision | Commit or reason |
|---|---|---|---|
| TBD | | | |

## 4. Remaining debt

Static analysis does not find these items. They come from the code reviews, the acceptance check
([`13-mvp-acceptance.md`](13-mvp-acceptance.md) §5) and the test report
([`12-test-report.md`](12-test-report.md) §7). Each one was checked in the code on 2026-12-24, with
US-08 (PR #127) and US-09 (PR #128) included.

**Priority:** *High* before real users get access, *Medium* before the product grows, *Low* when the
code is changed anyway. **Effort** is our rough estimate: *S* up to half a day, *M* one to two days,
*L* more.

### 4.1 Security and operations

| ID | Debt | Effect | Why it was left | Proposed fix | Priority | Effort |
|---|---|---|---|---|---|---|
| TD-01 | `POST /auth/login` and `POST /auth/register` have no rate limit. | Somebody can try passwords without a limit, and every try costs the server a BCrypt hash. | Found in the review of PR #127. Accepted for the course demo. | Limit the attempts per IP address and account, for example `limit_req` in nginx or a filter in the API that answers 429; add the 429 to `api/openapi.yaml`. | High | M |
| TD-02 | Expired and revoked rows in `refresh_tokens` are never deleted. | The table only grows: every login and every refresh adds a row. Old rows cannot be used, so this is not a security problem. | Found in the review of PR #127. The table stays small in the demo. | A daily scheduled job that deletes a token family once all its tokens have expired. Deleting single old rows earlier would weaken the reuse detection, which has to recognise them while the family is still in use. | Medium | S |
| TD-03 | After a logout, an access token still works until it expires (at most 15 minutes). | A stolen access token cannot be stopped at once. | Accepted with stateless JWTs (DD-03): the lifetime is short, and the refresh token is revoked. | Keep it. A shorter lifetime reduces the effect. | Low | S |

### 4.2 API and performance

| ID | Debt | Effect | Why it was left | Proposed fix | Priority | Effort |
|---|---|---|---|---|---|---|
| TD-04 | `listAvailableGroups` loads the members and role slots of each group with separate queries (N+1). | The number of queries grows with the number of groups found. | Fine at demo size (review of PR #83, limitation L3). | Batch loading (`hibernate.default_batch_fetch_size`) or a fetch join, with a test that counts the queries. | Medium | S |
| TD-05 | `GET /groups` and `GET /feed/projects` return every result; there is no paging. | Answers get larger with every group and every shared project. | The first-release contract has no paging parameters. | Add a page size and a cursor to the contract, the API and the two screens. | Medium | M |
| TD-06 | There is no `GET` for one group or one project. | Group Detail does not survive a page reload, and a project is only remembered in the browser that created it, in `localStorage` (limitations L1 and L5). | The contract was fixed in Sprint 1 and not extended (scope control). | Add `GET /groups/{id}` and `GET /projects/{id}`, and remove the `localStorage` copy. | Medium | M |

### 4.3 Frontend code

| ID | Debt | Effect | Why it was left | Proposed fix | Priority | Effort |
|---|---|---|---|---|---|---|
| TD-07 | Create Profile and Create Group each have their own copy of the form helpers (`fieldErrorsFrom`, `invalid`, `message`, `inputClass`). | A change to the error handling must be made twice. The two pages are also the largest files of the frontend (298 and 284 lines). | The stories were built in parallel by different members. | Use the shared `TextField` of the Login and Register pages, and move the error handling into one hook. | Low | M |

### 4.4 Tests and tooling

| ID | Debt | Effect | Why it was left | Proposed fix | Priority | Effort |
|---|---|---|---|---|---|---|
| TD-08 | The load test (k6), Lighthouse and Schemathesis planned in [`07-nfr-quality-measures.md`](07-nfr-quality-measures.md) do not run. | The performance and accessibility targets (NFR-P-01, NFR-P-02, NFR-A-01) have not been measured in CI. | The time went into the user stories, login and the E2E tests. | Add the `contract` and load-test workflows described there. | Medium | L |
| TD-09 | One local frontend test run had 10 failures on 2026-12-13 that never came back; the cause is not known. | A real problem may be hidden, or CI may fail without a reason one day. | Nine more runs and every CI run passed, so there was nothing to debug. | Keep the full output if it happens again. | Low | S |

Assigning members by pasting their user ID (limitation L2) is not listed: it is the agreed scope of
the first release, not a shortcut in the code.

## 5. Plan

1. **Before real users:** TD-01.
2. **Next release:** TD-02 and TD-04, which are small, then TD-06 and TD-05, because both change the
   API contract.
3. **When the code is changed anyway:** TD-07.
4. **To keep new debt out:** the Sonar quality gate checks the new code of every pull request, and
   CI fails below 50% backend line coverage.

## 6. How to reproduce

- The `sonar` job runs on every pull request to `develop` and `main` and on every push to them.
- `07-nfr-quality-measures.md` §3.5 (added by #115) describes the setup and how to read the
  dashboard.

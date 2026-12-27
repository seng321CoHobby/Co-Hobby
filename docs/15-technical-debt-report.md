# Technical Debt Report

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Phase:** Final Submission
**Status:** 2026-12-25, with the analysis of the final code on `develop` at `cbfed50`. Authored by
@yigitozkaya07 (Issue #116, QA-06); contributor @Bruhun; reviewer @sengProje64.

> Technical debt is work that was left out or done in a simpler way on purpose or by oversight, and
> that makes a later change slower or riskier. This report shows what the static analysis found,
> what was fixed, and what remains with the reason for it.

## 1. Summary

SonarQube Cloud analyses `backend/` (Java) and `frontend/` (TypeScript) as one project:
[dashboard](https://sonarcloud.io/project/overview?id=seng321CoHobby_Co-Hobby). The analysis runs in
the `sonar` job of `.github/workflows/ci.yml` with the quality gate "Sonar way".

**Result:** the first analysis passed the quality gate with the best rating (A) in every category. It
found no bug, no vulnerability and no security hotspot, but three code smells. All three are fixed (§3),
and the final build has no open finding.

| Measure | First analysis | Final build |
|---|---|---|
| Commit and CI run | `ca065bc`, [run 51639105135](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/51639105135) | `cbfed50`, [run 51799680627](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/51799680627) |
| Lines of code | 4,404 (Java 2,146, TypeScript 2,019, CSS 239) | 4,900 (Java 2,153, TypeScript 2,499, CSS 248) |
| Quality gate | Passed | Passed |
| Reliability | A, 0 bugs | A, 0 bugs |
| Security | A, 0 vulnerabilities | A, 0 vulnerabilities |
| Security review | A, 0 security hotspots | A, 0 security hotspots |
| Maintainability | A, 3 code smells | A, 0 code smells |
| Technical debt (time to fix the code smells) | 45 minutes | 0 minutes |
| Technical debt ratio | 0.0% | 0.0% |
| Coverage | 95.0% (lines 96.2%, branches 92.6%) | 95.3% (lines 96.5%, branches 92.9%) |
| Duplicated lines | 0.0% | 0.0% |

![SonarQube Cloud overview of the final build](screenshots/sonarqube-final.png)

**How to read it.** The debt ratio compares the estimated time to fix all code smells with the
estimated time to write the code again. A ratio of 5% or less gets the best maintainability rating,
A. Sonar's coverage combines lines and branches of both modules, so it differs from the line
coverage in [`12-test-report.md`](12-test-report.md).

## 2. Issues before and after

| Severity | First analysis | Fixed | Accepted | Final build |
|---|---|---|---|---|
| Blocker | 1 | 1 | 0 | 0 |
| Critical | 0 | 0 | 0 | 0 |
| Major | 2 | 2 | 0 | 0 |
| Minor and Info | 0 | 0 | 0 | 0 |
| Security hotspots | 0 | 0 | 0 | 0 |

## 3. What was done with the findings

| Finding | File | Severity | Fix |
|---|---|---|---|
| `java:S2187`: a test class without tests | `backend/src/test/java/com/cohobby/security/DemoSignInSwitchTest.java` | Blocker | The class had tests only in two nested classes. They did run, but the rule does not count them. One of them is now a test of the class itself (`5d303a1`). |
| `typescript:S8786`: a regular expression with super-linear runtime | `frontend/src/api/client.ts` | Major | `/\/+$/` removed the slashes at the end of the API address. The function `withoutTrailingSlashes` now does it with a loop (`5d303a1`). |
| `typescript:S8786`: the same expression | `frontend/src/layout/activeTab.ts` | Major | Uses the same function (`5d303a1`). |

## 4. Remaining debt

Static analysis does not find these items. They come from the code reviews, the acceptance check
([`13-mvp-acceptance.md`](13-mvp-acceptance.md) §5) and the test report
([`12-test-report.md`](12-test-report.md) §7). Each one was checked in the code on 2026-12-25, with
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
| TD-07 | Create Profile and Create Group each have their own copy of the form helpers (`fieldErrorsFrom`, `invalid`, `message`, `inputClass`). | A change to the error handling must be made twice. The two pages are also the largest files of the frontend (298 and 284 lines). Sonar does not report it as duplication, because the copies are short. | The stories were built in parallel by different members. | Use the shared `TextField` of the Login and Register pages, and move the error handling into one hook. | Low | M |
| TD-11 | The log out request has no timeout, unlike the refresh request (10 seconds). | While the API on Render wakes up, **Log out** seems to do nothing for a while. | Found in the review of PR #128 and accepted there. | Give `requestLogout` the same timeout; the message for a failed log out exists already. | Low | S |

### 4.4 Tests and tooling

| ID | Debt | Effect | Why it was left | Proposed fix | Priority | Effort |
|---|---|---|---|---|---|---|
| TD-08 | The load test (k6), Lighthouse and Schemathesis planned in [`07-nfr-quality-measures.md`](07-nfr-quality-measures.md) do not run. | The performance and accessibility targets (NFR-P-01, NFR-P-02, NFR-A-01) have not been measured in CI. | The time went into the user stories, login and the E2E tests. | Add the `contract` and load-test workflows described there. | Medium | L |
| TD-09 | One local frontend test run had 10 failures on 2026-12-13 that never came back; the cause is not known. | A real problem may be hidden, or CI may fail without a reason one day. | Nine more runs and every CI run passed, so there was nothing to debug. | Keep the full output if it happens again. | Low | S |
| TD-10 | Sonar does not analyse pushes to `main`, and its check is not a required one: only `backend` and `frontend` are. | A pull request can be merged while the quality gate is red. The release merge itself is not analysed, only its pull request from `develop` to `main`. | The free SonarQube Cloud plan keeps no branch other than the main one, which is `develop` in our project. | Make the `sonar` check required in the repository rules. | Low | S |

Assigning members by pasting their user ID (limitation L2) is not listed: it was the agreed scope of
the first release, not a shortcut in the code. Since `v1.2.0` a hobbyist can send a join request instead (#159).

## 5. Plan

1. **Before real users:** TD-01.
2. **Next release:** TD-02 and TD-04, which are small, then TD-06 and TD-05, because both change the
   API contract.
3. **When the code is changed anyway:** TD-07 and TD-11.
4. **To keep new debt out:** CI runs the tests and the lint on every pull request and fails below 50%
   backend line coverage, and Sonar checks every pull request and every merge into `develop`
   (TD-10).

## 6. How to reproduce

- The `sonar` job runs on every pull request and every push to `develop`. The setup and how to read the dashboard are in
  [`07-nfr-quality-measures.md`](07-nfr-quality-measures.md) §3.5.
- The figures in §1 can be read without signing in, from the dashboard or from the
  [measures API](https://sonarcloud.io/api/measures/component?component=seng321CoHobby_Co-Hobby&metricKeys=alert_status,bugs,vulnerabilities,code_smells,security_hotspots,sqale_index,sqale_debt_ratio,coverage,duplicated_lines_density).

# UX-03 before/after screenshots

Evidence for [#112 UX-03](https://github.com/seng321CoHobby/Co-Hobby/issues/112): every first-release
screen before and after the final UI polish, on a 1280 px desktop and a 390 px phone.
The app has a new look since `v1.1.0`; see [`../ux-05/`](../ux-05/README.md).

- Each image has *before* (the `develop` branch at `dc17d11`) on the left and *after* on the right.
- `states.png` shows the loading, empty, error and signed-out states after the change.
- The app ran with `npm run dev` against a local stand-in for the API that returns the demo seed data
  (`backend/src/main/resources/db/demo`), so the screens show the same groups as the public demo.
  The Milestones and Share screens show an example project kept in the browser's local storage.

| Screen | Image |
|---|---|
| 01 Feed | [01-feed.png](01-feed.png) |
| 02 Profile Creation | [02-profile.png](02-profile.png) |
| 03 Group Search | [03-search.png](03-search.png) |
| 04 Group Detail | [04-detail-owner.png](04-detail-owner.png) |
| 05 Member Assignment | [05-assign.png](05-assign.png) |
| 06 Milestones | [06-milestones.png](06-milestones.png) |
| 07 Share Project | [07-share.png](07-share.png) |
| 08 Create Group | [08-create-errors.png](08-create-errors.png) |
| States | [states.png](states.png) |

## Follow-up: form errors and the last UI gaps

The images above are from PR #123, before the logo (#111), the account pages (#110) and the new
colours (#155). These are from PR #148, taken the same way with all three in place. *Before* is the
`develop` branch at `920445f`.

| Content | Image |
|---|---|
| Every screen, Log in and Register, desktop | [final-desktop.png](final-desktop.png) |
| Every screen, Log in and Register, phone (390 px) | [final-phone.png](final-phone.png) |
| Before/after: the first form error comes into view (320 px) | [follow-phone.png](follow-phone.png) |
| Before/after: Log in link for signed-out visitors | [follow-desktop.png](follow-desktop.png) |

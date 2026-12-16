# Legacy analysis — lrep-web (reference baseline)

> **Baseline**: Worklyn reference project `lrep-web` (`main`, last commit `5e92767`, 2026-12-14 08:28 +0700), taken as it is (CR-001, PM 2026-12-16)
> **Baseline SHA-256**: `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (665 files; method: [EGRESS-20261216-01 §5](../../../security/EGRESS-20261216-01.md))
> **Analysed**: 2026-12-16, by the Architect with six `legacy-analyst` agents (coach), read-only, under the S1 exception AMB-009
> **Scope**: 77 / 77 `src/app/api/**/route.ts` (65 MVP + 12 later) · 37 / 37 `src/app/**/page.tsx` · `lrep/lib` (73 modules) · `kit/` · the `lrep` CLI · Next.js behaviour
> **Status**: draft for G2 (REQ-F-COV-001, REQ-F-CONTRACT-001, RISK-001, RISK-012, RISK-019). Not accepted by any agent.
> **S1 conditions** (EGRESS-20261216-01 §2): this document cites `path:line` only. It holds no password, key, token, connection string, e-mail, phone or ID value. Field names, status codes and error message texts are quoted because the contracts must keep them. The fragments were scanned for secret-looking patterns before assembly; the only hits were a boolean field name (`demoPassword`) and a file name (`.env.example`).

All paths are relative to the reference root unless they start with `docs/`. `:N` after a file means the line in that file; a bare `:N` means the line in the file of the entry it sits in.

## Contents

This file holds §1–§2 and §9–§11. The detail parts §3–§8 are too large for one file (≈ 365 KB); they sit beside it in [`legacy-analysis/`](legacy-analysis/), each stamped with the same baseline.

1. Method and baseline check (below)
2. Route index: 77 route files → class, Epic, contract, operations (below)
3. [Routes, part A: guard, platform (JOB-008), starting (JOB-002)](legacy-analysis/3-routes-platform-starting.md)
4. [Routes, part B: understand (JOB-003), overview (JOB-001)](legacy-analysis/4-routes-understand-overview.md)
5. [Routes, part C: decide-specify (JOB-004), design (JOB-005)](legacy-analysis/5-routes-decide-design.md)
6. [Routes, part D: agents-runs (JOB-007), standard-check (JOB-006), the 12 later routes](legacy-analysis/6-routes-runs-harness-later.md)
7. `lrep/lib`, kit, CLI, Next.js:
   - 7 A. [`lrep/lib` modules and `src/lib/server`](legacy-analysis/7a-lrep-lib.md)
   - 7 B. [kit hooks, agents, skills and the `lrep` CLI](legacy-analysis/7b-kit-cli.md)
   - 7 C. [Next.js behaviour Spring Boot and React must reproduce](legacy-analysis/7c-nextjs-behaviour.md)
8. [Pages (37), including how `(app)/[slug]` serves screens](legacy-analysis/8-pages.md)
9. Cross-check against PROPOSAL appendix C and REQUIREMENTS-SPEC (below)
10. CR-001: baseline differences (below)
11. Open items (below)

# 1. Method and baseline check

- **Who**: six coach `legacy-analyst` agents, each on one slice (routes ×4, lib/kit/CLI/Next.js, pages), with one brief. The Architect merged the slices, re-checked the counts and checked the cross-references by file search.
- **Counts re-checked in this task** (file search on the reference, 2026-12-16): 77 `route.ts`, 37 `page.tsx`. Same as EGRESS-20261216-01 §5.
- **Hash**: the SHA-256 above is the recorded baseline value (EGRESS-20261216-01 §5, state file `legacy_baseline`). It was **not recomputed** in this task: this session could not run the hashing command (shell commands needed approval). The file counts and the absence of the CR-001 files match the record. The next task that can run shell commands should recompute it with the §5 method; if it differs, CR-001's re-check rule applies.
- **Classification**: MVP / later per PROPOSAL appendix C and REQUIREMENTS-SPEC §2.9. Epic / contract group per DEV-PLAN §5, with Files (`fs`, `files`) in **JOB-008 Platform** (task decision; JOB-008 lines 15, 49).
- **What "operation" means**: one exported HTTP method handler in a route file. The contracts carry one OpenAPI operation per handler.

# 2. Route index

77 route files, 108 operations: **65 MVP files / 86 operations** and **12 later files / 22 operations**. `build` (later, AMB-004) is not in the baseline (CR-001 item 1).
Line numbers are the line of the exported handler. "Detail" names the part of this document that has the full entry.

| # | Route (`/api/…`) | Methods (handler line) | Class | Epic | Contract | Detail |
|---|---|---|---|---|---|---|
| 1 | `fs` | GET :9 | MVP | JOB-008 | platform | §3 |
| 2 | `files` | GET :9 | MVP | JOB-008 | platform | §3 |
| 3 | `settings` | GET :9, POST :15 | MVP | JOB-008 | platform | §3 |
| 4 | `models` | GET :9, POST :16 | MVP | JOB-008 | platform | §3 |
| 5 | `health` | GET :7 | MVP | JOB-008 | platform | §3 |
| 6 | `agents` | GET :5 | MVP | JOB-008 | platform | §3 |
| 7 | `setup/create` | POST :6 | MVP | JOB-002 | starting | §3 |
| 8 | `setup/forget` | POST :6 | MVP | JOB-002 | starting | §3 |
| 9 | `setup/git` | POST :12 | MVP | JOB-002 | starting | §3 |
| 10 | `setup/git-init` | POST :6 | MVP | JOB-002 | starting | §3 |
| 11 | `setup/hook-install` | POST :7 | MVP | JOB-002 | starting | §3 |
| 12 | `setup/join` | POST :6 | MVP | JOB-002 | starting | §3 |
| 13 | `setup/open` | POST :6 | MVP | JOB-002 | starting | §3 |
| 14 | `setup/suggest` | GET :10 | MVP | JOB-002 | starting | §3 |
| 15 | `setup/tool` | POST :7 | MVP | JOB-002 | starting | §3 |
| 16 | `setup/trust` | POST :6 | MVP | JOB-002 | starting | §3 |
| 17 | `setup/update-tool` | POST :7 | MVP | JOB-002 | starting | §3 |
| 18 | `team` | GET :11, POST :27 | MVP | JOB-002 | starting | §3 |
| 19 | `legacy/asset` | GET :8 | MVP | JOB-003 | understand | §4 |
| 20 | `legacy/file` | GET :8 | MVP | JOB-003 | understand | §4 |
| 21 | `legacy/render` | GET :12 | MVP | JOB-003 | understand | §4 |
| 22 | `legacy/screen` | GET :8 | MVP | JOB-003 | understand | §4 |
| 23 | `legacy/search` | GET :8 | MVP | JOB-003 | understand | §4 |
| 24 | `groups/confirm` | POST :8 | MVP | JOB-003 | understand | §4 |
| 25 | `scope` | GET :8, POST :18 | MVP | JOB-003 | understand | §4 |
| 26 | `security` | GET :8, POST :15 | MVP | JOB-003 | understand | §4 |
| 27 | `security/leads` | GET :9, POST :17 | MVP | JOB-003 | understand | §4 |
| 28 | `protect` | GET :9, POST :16 | MVP | JOB-003 | understand | §4 |
| 29 | `start` | GET :9, POST :16 | MVP | JOB-001 | overview | §4 |
| 30 | `next` | GET :22, POST :29 | MVP | JOB-001 | overview | §4 |
| 31 | `activity` | GET :10 | MVP | JOB-001 | overview | §4 |
| 32 | `changes` | GET :10 | MVP | JOB-001 | overview | §4 |
| 33 | `my-work` | GET :7 | MVP | JOB-001 | overview | §4 |
| 34 | `decisions/[id]/advise` | GET :10, POST :19 | MVP | JOB-004 | decide-specify | §5 |
| 35 | `decisions/[id]/defer` | POST :8 | MVP | JOB-004 | decide-specify | §5 |
| 36 | `decisions/[id]/reopen` | POST :7 | MVP | JOB-004 | decide-specify | §5 |
| 37 | `decisions/[id]/resolve` | POST :9 | MVP | JOB-004 | decide-specify | §5 |
| 38 | `decisions/upcoming` | GET :8 | MVP | JOB-004 | decide-specify | §5 |
| 39 | `jobs/[id]` | GET :7 | MVP | JOB-004 | decide-specify | §5 |
| 40 | `jobs/[id]/ask` | POST :11 | MVP | JOB-004 | decide-specify | §5 |
| 41 | `jobs/[id]/check` | POST :8 | MVP | JOB-004 | decide-specify | §5 |
| 42 | `jobs/[id]/reopen` | POST :7 | MVP | JOB-004 | decide-specify | §5 |
| 43 | `jobs/[id]/sections` | POST :8 | MVP | JOB-004 | decide-specify | §5 |
| 44 | `jobs/[id]/status` | POST :9 | MVP | JOB-004 | decide-specify | §5 |
| 45 | `contracts/[group]` | GET :12, POST :20 | MVP | JOB-005 | design | §5 |
| 46 | `design` | GET :13, POST :22 | MVP | JOB-005 | design | §5 |
| 47 | `screens` | GET :19, POST :34 | MVP | JOB-005 | design | §5 |
| 48 | `screens/flows` | GET :9, POST :16 | MVP | JOB-005 | design | §5 |
| 49 | `screens/render` | GET :7 | MVP | JOB-005 | design | §5 |
| 50 | `screens/shot` | GET :9 | MVP | JOB-005 | design | §5 |
| 51 | `screens/style` | GET :12, POST :22 | MVP | JOB-005 | design | §5 |
| 52 | `screens/reference/[name]/[...path]` | GET :17 | MVP | JOB-005 | design | §5 |
| 53 | `prototype` | GET :16, POST :32 | MVP | JOB-005 | design | §5 |
| 54 | `gates` | GET :10, POST :17 | MVP | JOB-005 | design | §5 |
| 55 | `runs` | GET :9, POST :26 | MVP | JOB-007 | agents-runs | §6 |
| 56 | `runs/[id]` | GET :7 | MVP | JOB-007 | agents-runs | §6 |
| 57 | `runs/[id]/cancel` | POST :5 | MVP | JOB-007 | agents-runs | §6 |
| 58 | `runs/[id]/copy` | POST :14 | MVP | JOB-007 | agents-runs | §6 |
| 59 | `runs/[id]/diff` | GET :8 | MVP | JOB-007 | agents-runs | §6 |
| 60 | `runs/[id]/revert` | POST :10 | MVP | JOB-007 | agents-runs | §6 |
| 61 | `runs/[id]/share` | POST :9 | MVP | JOB-007 | agents-runs | §6 |
| 62 | `runs/by-group` | GET :8 | MVP | JOB-007 | agents-runs | §6 |
| 63 | `runs/queue` | GET :10, POST :17 | MVP | JOB-007 | agents-runs | §6 |
| 64 | `reviews` | GET :14, POST :30 | MVP | JOB-007 | agents-runs | §6 |
| 65 | `harness` | GET :7, POST :14 | MVP | JOB-006 | standard-check | §6 |
| 66 | `pieces` | GET :9, POST :16 | later | — | — | §6 |
| 67 | `pieces/accept` | POST :9 | later | — | — | §6 |
| 68 | `pieces/start` | GET :10, POST :17 | later | — | — | §6 |
| 69 | `gate-steps` | GET :22, POST :29 | later | — | — | §6 |
| 70 | `parity` | GET :12, POST :19 | later | — | — | §6 |
| 71 | `delivery` | GET :11, POST :22 | later | — | — | §6 |
| 72 | `release` | POST :7 | later | — | — | §6 |
| 73 | `app` | GET :22, POST :29 | later | — | — | §6 |
| 74 | `legacy-run` | GET :8, POST :14 | later | — | — | §6 |
| 75 | `preview` | GET :8, POST :16 | later | — | — | §6 |
| 76 | `schedule` | GET :9, POST :17 | later | — | — | §6 |
| 77 | `autopilot` | GET :10, POST :16 | later | — | — | §6 |
| — | `build` | — (not in baseline) | later | — | — | §10 |

**Operations per contract** (MVP): platform 8 · starting 13 · understand 14 · overview 7 · decide-specify 12 · design 17 · agents-runs 13 · standard-check 2 = **86**. Later: 22.
The W2 counts in DEV-PLAN §5 / §6.1 (platform 8, starting 13, understand 14 = 35) match.

**Shared by every route** (details in §3 "Guard" and §7 C):
- Every MVP handler calls `checkRequest` from `src/lib/server/guard.ts` (`false` on GET, `true` on writes), then `requireWorkspace` where the route needs a workspace, and `readBody` for JSON bodies. Spring: one filter/interceptor with the same status codes and messages (see §3 Guard).
- 53 of the 77 route files export `dynamic = 'force-dynamic'`; none sets `runtime`; only `parity` (later) sets `maxDuration = 600`. Spring: no response caching on any `/api` path.
- No route streams over HTTP. Agent output is polled (`GET /api/runs/[id]?after=<seq>`). Non-JSON responses: `legacy/render`, `screens/render` and `prototype?view=html|download` (HTML), `screens/shot` (PNG), `screens/reference/[name]/[...path]` and `legacy/asset` (by file type), `delivery?format=md` (later, `text/markdown` attachment). Some 404s on these are plain text, not JSON (§5).


---

# 9. Cross-check against PROPOSAL appendix C and REQUIREMENTS-SPEC

Result: **0 unexplained differences.** Every difference below has a stated cause. Items marked **→ PM** need a person's decision (questions-log); this task decides none of them.

## 9.1 Route files: PROPOSAL appendix C ↔ baseline

| Check | Appendix C | Baseline | Result |
|---|---|---|---|
| Route files | 78 (local legacy, 2026-12-16) | 77 | −1 = `build` → CR-001 item 1 (§10). Explained |
| MVP route files | 65 (14 areas) | 65, all present (§2 rows 1–65) | 0 missing, 0 extra |
| Later route files | 13 | 12 present; `build` absent | Explained by CR-001 item 1 |
| `protect` MVP, `autopilot` later (AMB-001) | yes | `protect` row 28 MVP; `autopilot` row 77 later | Match |
| Names and paths | appendix C rows 1–14 | §2 | Same path for every route; no renamed route |

## 9.2 Epic assignment: REQUIREMENTS-SPEC §5.1 ↔ DEV-PLAN §5 ↔ this analysis

This analysis follows DEV-PLAN §5, which says the final route-to-Epic mapping is fixed by the contracts, with Files in JOB-008 (task brief; JOB-008 lines 15, 49). REQUIREMENTS-SPEC §5.1 (G1-signed) groups four areas differently:

| Routes | REQUIREMENTS-SPEC §5.1 | DEV-PLAN §5 and this analysis | Cause |
|---|---|---|---|
| `fs`, `files` | E-03 Understand ("Files (2)") | JOB-008 Platform | JOB-008 owns the `platform` menu-group routes, Files included (JOB-008:15) |
| `team` | E-01 Overview ("Start and overview (6)") | JOB-002 Starting | Called by the Team & sharing screen, which is in 1 Starting (§8 `/team`; `workspace-adapter.ts` section "1 Starting") |
| `reviews` | E-04 Decide & specify | JOB-007 Agents & runs | Called by the run review screens (`/runs/[id]`, Epic detail); reviews are of agent runs (REQ-F-RUN-003) |
| `harness` | E-05 ("Gates and standard (2)"), shared with E-06 | JOB-006 Standard check | E-06 "shares Gates and standard"; DEV-PLAN gives `harness` its own contract |

Same routes, same count (65), only the Epic label differs. **→ PM (optional)**: whether REQUIREMENTS-SPEC §5.1 should be aligned with DEV-PLAN §5 at the next revision (questions-log Q-EPIC-MAP). It does not block contracts.

## 9.3 Operation counts: DEV-PLAN §5 ↔ this analysis

| Contract | DEV-PLAN | This analysis |
|---|---|---|
| platform | 6 files / 8 ops | 6 / 8 |
| starting | 12 / 13 | 12 / 13 |
| understand | 10 / 14 | 10 / 14 |
| overview | 5 / "W3" | 5 / 7 |
| decide-specify | 11 / "W3" | 11 / 12 |
| design | 10 / "W3" | 10 / 17 |
| agents-runs | 10 / "W3" | 10 / 13 |
| standard-check | 1 / "W3" | 1 / 2 |
| **MVP total** | **65 files** | **65 files / 86 operations** |

The W3 numbers in DEV-PLAN are placeholders; these counts fill them.

## 9.4 Screens: PROPOSAL §5.1 ↔ the 37 pages

| Check | PROPOSAL / REQUIREMENTS-SPEC | Baseline | Result |
|---|---|---|---|
| MVP screens | 21 | 20 have a page; **Legacy coverage** (`coverage`) has none and is served by the `[slug]` placeholder (§8) | CR-001 item 3 (§10). Explained |
| Later screens | 7 | 6 have a page; **Build** has none (`[slug]` placeholder) | CR-001 item 2. Explained |
| Page files | 39 (local, PROPOSAL §5.1 note) | 37 = 31 MVP (incl. `/`, `[slug]`, detail pages, `/setup`) + 6 later | −2 = `(app)/build`, `(app)/coverage`. Explained |
| Status report slug `project-dashboard` | menu item | served at `/status`: `hrefFor` maps the slug (`src/lib/routes.ts:1-3`) | Same screen, different URL. Screen specs and the React router must keep `/status` and the slug |
| Menu sections, names, order | `workspace-adapter.ts:166-204` | same file (§8) | Match |
| Evolve-mode label "Function coverage" | REQ-F-NAV-002 | `workspace-adapter.ts:184` | Match |

## 9.5 Screen ↔ route reachability (feeds `x-screen`)

- **MVP routes with no UI caller in the baseline**: `health`, `my-work`, `decisions/upcoming`. Their screens compute the same data on the server instead (`computeHealth` in `(app)/layout.tsx:19` and `settings/page.tsx`; the My work page and the Workflow page render server-side, §8). `/api/next` POST is called from `GatesBoard.tsx:49`. Contracts for these three routes carry `x-screen: none in baseline (server-rendered: <page file:line>)`. The missing `src/components/build/NextStep` (§10, D5) may call some of them; this is unknown until D5 is resolved.
- **Update (W2 contracts, 2026-12-16)**: six more W2 GETs have no browser caller either — `settings`, `models`, `team`, `security`, `security/leads`, `protect` (their pages compute the same data on the server). See [contract-legacy-parity-w2.md §5](contract-legacy-parity-w2.md). The W3 contract task should run the same caller search on its routes.
- **Update (W3 contracts, 2026-12-16)**: the W3 caller search found 8 W3 GETs whose pages compute the data on the server: `start`, `next`, `my-work`, `design`, `contracts/[group]`, `screens` (list), `screens/flows` and `harness`. **Correction**: `decisions/upcoming` is not rendered by the Workflow page or by any page. Nothing in `src/` calls the route or `upcomingDecisions` (Q-W3-UPCOMING-CALLER). See [contract-legacy-parity-w3.md §5](contract-legacy-parity-w3.md); the combined result is in [contract-legacy-parity-summary.md](contract-legacy-parity-summary.md) (65/65).
- **`legacy/asset`** has no direct page call: the HTML returned by `legacy/render` points at it (`lrep/lib/screenrender.mjs:96`).
- **MVP screens that call later routes** (difference from appendix C's "later routes are behind non-MVP screens"):
  - `GET`/`POST /api/preview`: Menu groups & scope (`/menu-groups`, ScreenPreview) and the Epic detail (`/business-jobs-explorer/[id]`, `ComparePopup.tsx:90-91,98`);
  - `POST /api/pieces` and `POST /api/pieces/accept`: Gates & signatures (`/gates`, `PiecesPanel.tsx:42,45,83`).

  Cause: these controls sit on MVP pages but drive later-cycle work (screen preview of the running app; build pieces). **→ PM**: keep the controls hidden/disabled in the MVP screen designs, or move these routes to MVP (questions-log Q-MVP-CALLS-LATER). Until answered, the screen specs show the control with a note and the contracts do not include these routes.
- **Later screen calling MVP routes**: Projects (`/projects`, later) calls `setup/open` and `setup/forget` (`ProjectsTable.tsx:17,22`); both are also called by the MVP Setup page. No effect.

## 9.6 REQUIREMENTS-SPEC statements checked against the code

| REQ | Statement | Baseline | Result |
|---|---|---|---|
| REQ-F-RUN-001 | the event stream is shown live | Claude's `stream-json` stdout is parsed on the server into `.lrep/runs/<id>.jsonl`; the browser polls `GET /api/runs/[id]?after=<seq>` (§6) | Consistent: "live" is by polling, not HTTP streaming. The contract keeps polling |
| REQ-F-API-002 | backend calls `lrep init` / `lrep analyze` / `lrep protect` | routes spawn `lrep/bin/lrep.mjs` (`src/lib/server/tool.ts:14`), which is **not in the baseline** | Explained by D4 (§10). CLI behaviour is reconstructed from callers (§7 B) |
| REQ-F-SETUP-003 | creating a workspace copies the kit as `lrep init` does | the writer of `.lrep/tool/**` and the `.claude/` kit is the missing CLI entry (§7 B open item) | Explained by D4 |
| REQ-F-COV-001 | Legacy coverage lists every function and where it is accounted for | no coverage page and no `/api/coverage`; `coverage(ws, group)` from `lrep/lib/coverage.mjs` feeds only the Epic banner (`business-jobs-explorer/[id]/page.tsx:9,30`) | Explained by CR-001 item 3; the screen design carries the CR-001 note |
| REQ-F-SEC-001 / -002 | masked copy, guard | `protect` route (§4), `kit/claude/hooks/guard.mjs` (§7 B) | Match |
| REQ-NF-SEC-001 | 127.0.0.1, loopback Host, same-origin JSON writes | `guard.ts:5,12-26` (§3 Guard) | Match. Spring filter must keep 403/403/415 and the 409 workspace error |
| REQ-F-GATE-001…003 | signing by role, hash, samePerson | `gates` route → `lrep/lib/signoff.mjs` (§5, §7 A) | Match |

# 10. CR-001: baseline differences

**CR-001 (PM, 2026-12-16)**: the baseline is the Worklyn reference as it is. The PM's local legacy (`D:\Real Projects COOCON\irep-web\lrep-web`, 78 routes, 39 pages) has 3 known extra files, re-checked when the reference is refreshed (questions-log CR-001; EGRESS-20261216-01 §5).

## 10.1 The 3 known differences

| # | File (local legacy only) | What it is | Effect here | How this analysis handles it |
|---|---|---|---|---|
| 1 | `src/app/api/build/route.ts` | later route (AMB-004) | none: later routes are out of scope | listed in §2 as "not in baseline"; no entry |
| 2 | `src/app/(app)/build/page.tsx` | later screen Build | none | nav slug `build` (`workspace-adapter.ts:190`) falls to the `[slug]` placeholder in the baseline (§8) |
| 3 | `src/app/(app)/coverage/page.tsx` | **MVP Legacy coverage screen** | the screen has no source page in the baseline | confirmed: in the baseline the slug `coverage` (`workspace-adapter.ts:184`) is served by `src/app/(app)/[slug]/page.tsx`, which renders only the card "This screen exists in the design demo only." (`[slug]/page.tsx:23`), with no data and no API call. The only data source is `coverage()` in `lrep/lib/coverage.mjs`, used by `business-jobs-explorer/[id]/page.tsx:9,30`; the link into the screen is `/coverage?group=<id>` (`business-jobs-explorer/[id]/page.tsx:38`). The Legacy coverage screen design must carry the CR-001 note; the PM accepts it only after the re-check |

## 10.2 New finding: the cause is probably a folder-name filter, not a newer legacy

Evidence (file search on the baseline, 2026-12-16):

1. The baseline holds **no folder** named `build`, `bin`, `dist`, `out` or `target` anywhere among its 665 files, and no folder named `coverage`.
2. The baseline's own route test imports the build route: `src/app/api/__tests__/screens-legacy.routes.test.ts:29` (`import * as build from '../build/route'`). So `src/app/api/build/route.ts` **existed at the baseline commit**; it is missing from the copy, not newer.
3. Two more folders referenced by baseline files are missing (new differences D4, D5 below).
4. The lrep tool itself treats folders named `build`, `dist`, `out`, `target` and `coverage` as build output (`lrep/lib/snapshots.mjs:19-20`, `lrep/lib/inventory.mjs:17`, `src/lib/server/legacysearch.ts:9`), so a copy step with the same kind of skip list would drop exactly these folders.

So CR-001 items 1–3 are most likely caused by the way the Worklyn reference copy was made (folders named like build output were skipped), not by later work in the legacy. For item 3 (`coverage`) there is no test that proves the page existed at the baseline commit, so that one stays "probable".

## 10.3 New differences (not in CR-001) → PM

CR-001's re-check rule says any other difference is a new change request for the PM (CQ3). Two were found:

| # | Missing from the baseline | Referenced by (baseline file:line) | Effect on the MVP |
|---|---|---|---|
| D4 | `lrep/bin/` — the `lrep` CLI entry `lrep/bin/lrep.mjs` | `package.json:22`; `src/lib/server/tool.ts:14,18,27`; `README.md:47,81`; `HANDOFF.md:22`; `lrep/test/helpers.mjs:12`; `scripts/demo-workspace.mjs:25` | **High.** Every route that runs `lrep` (setup create/join/hook-install/update-tool, analyze runs) spawns this file. Its argument parsing, dispatch, `help` and the writing of `.lrep/tool/**` and the `.claude/` kit cannot be read. §7 B lists 41 subcommands rebuilt from callers, 10 matched by export name only (`[inferred]`). REQ-F-API-002, REQ-F-SETUP-001/003 and the parity harness depend on it |
| D5 | `src/components/build/` (at least `NextStep.tsx`, `GateSteps.tsx`) | `src/app/(app)/renewal-start/page.tsx:6` (`NextStep`, MVP screen "12 start questions"); `src/app/(app)/ci-cd-pipelines/page.tsx:2` (`GateSteps`, later); `lrep/lib/snapshots.mjs:19` | **Medium.** The API calls of the NextStep widget on the MVP "12 start questions" screen cannot be read; the page would not compile as copied |

**Proposal for the PM (not decided here)**, recorded in questions-log as **Q-BASELINE-FILTER**:
- (A) Refresh the Worklyn reference with a copy that keeps folders named `build`, `bin` and `coverage`, then run the CR-001 re-check (new hash, list of differing files). Expected result: D4, D5 and CR-001 items 1–3 resolve together, and a new baseline replaces this one.
- (B) Keep this baseline and raise **CR-002** for D4 and D5: contracts and screens that depend on them carry an `x-open-question` until the files are readable.

Until the PM answers, contracts and screens proceed on this baseline, and anything that depends on D4/D5 carries an open question.

## 10.4 Re-check list for the next refresh

1. Recompute the baseline hash (EGRESS-20261216-01 §5 method); list every differing file.
2. CR-001 item 3 first: read `src/app/(app)/coverage/page.tsx` and its components; add its API calls to §8 and to the Legacy coverage screen spec; check whether a coverage route exists.
3. CR-001 items 1–2: `api/build` and `(app)/build` stay later; confirm they are not called by MVP screens.
4. D4: read `lrep/bin/lrep.mjs`; replace the `[inferred]` rows in §7 B.
5. D5: read `src/components/build/*`; add NextStep's API calls to the "12 start questions" page entry.
6. Re-stamp this document, the contracts and parity tables with the new hash only after the PM accepts the change.

# 11. Open items

Collected from the six analysis parts. "Contract" means the contract task must decide how to state it (`x-open-question` where the behaviour cannot be read). Rule for all of them: the renewal follows the legacy exactly; an inconsistency in the legacy is **kept**, not fixed, unless a person decides otherwise.

**Baseline (→ PM)**
- OI-01 D4 `lrep/bin/` missing; OI-02 D5 `src/components/build/` missing; OI-03 Legacy coverage page missing (CR-001 item 3) — §10.
- OI-04 MVP screens call later routes `preview`, `pieces`, `pieces/accept` — §9.5 (Q-MVP-CALLS-LATER).

**Status codes the contracts must keep as they are (legacy inconsistencies)**
- OI-05 "already running": 400 in `setup/create` (`create/route.ts:13`) and in `next` POST `gate`; 409 in `setup/tool` (`tool/route.ts:14`); `screens/style` never returns 409; a duplicate agent run gets 400 from `jobs/[id]/ask` but 200 `{existing:true}` from `decisions/[id]/advise`.
- OI-06 Library errors: 409 in `decisions/[id]/defer` and `/resolve`, 400 in `decisions/[id]/reopen` and `jobs/[id]/reopen`.
- OI-07 "Agents off": 403 in `runs` POST and `autopilot` POST, 400 in `runs/queue` POST.
- OI-08 Unhandled exceptions become framework 500s in `harness` GET, `gate-steps`, `autopilot` POST, `legacy/search` (unreadable file, `legacysearch.ts:38`), `files` (file removed between checks, `files/route.ts:16`), `health` (errors outside its try blocks), `screens/reference` (bad `%` escape, `route.ts:23`). Spring must return 500 in the same cases; the error body shape of a Next.js 500 is an open question for the contracts.
- OI-09 Some 404s are `text/plain` (`legacy/asset`, `screens/shot`, `screens/reference`), not JSON.

**Behaviour to keep, noted for the contracts**
- OI-10 GET handlers with side effects: `design` and `gates` GET refresh design docs (`design.ts:21`, `gates.ts:18`); the `/screens` page starts queued agent runs on render (`screens/page.tsx:30`); `/console` runs `claude --version` on each render (`console/page.tsx:15`); `checkRequest` on writes and `readBody` bump the view cache generation (`guard.ts:23,38`).
- OI-11 `jobs/[id]/check` ignores `[id]` (`check/route.ts:8`); `contracts/[group]` POST uses the unchecked `group` for an mtime check before `contract.mjs:131` validates it (`route.ts:31-32`); `runs/[id]/copy` treats any `action` other than `discard` (even missing) as merge.
- OI-12 Run cancel: SIGTERM then SIGKILL after 5 s to the `claude` process only, not the process tree (`runs.ts:360,560-561`); works only for runs started by the same server process (in-memory map), else 409 `run is not active`.
- OI-13 `screens` POST `signin` opens a visible browser, returns 202 at once, stores the sign-in session outside the workspace (`screencompare.mjs:386,692`); `compare` holds the request for the whole comparison.
- OI-14 `files`: on Windows, nested paths may always give 404 (`path.relative` gives `\`, the request path uses `/`, `files/route.ts:12-14`); `LREP_FS_ROOTS` is split on `:` (`fsbrowse.ts:14`), which breaks drive letters. Verify on Windows in the parity run (TC-001-02).
- OI-15 Process stop for app/legacy servers uses POSIX process-group kills and `ps`; the legacy has no Windows behaviour (later routes).
- OI-16 `costUsd` is summed as a float (`run-summary.ts:34`). It is spend, not money movement; whether STANDARD §5.6 (exact decimals) applies is for the contract/ADR to state.

**Not traced to the last line (contract tasks finish these)**
- OI-17 Response shapes: `scope` GET `coexistence()` (coexist.mjs), `changes` (`changedSince`), `my-work` items (`mywork.mjs:20`), `team` GET (`missingRoles`, runs, activity), `next` GET action kinds (`nextstep.mjs`).
- OI-18 Files written by: `scope` POST `createDecision`; the `next` POST actions (`fill-drafts`, `save-pieces`, `accept-contract`, `accept-screens`, `compare`, `parity`, `accept-piece`); `design.mjs`, `designdrafts.mjs`, `stackbrief.mjs`, `writeMenuManifest`; `loadMapAnalysis` (`runs/by-group`); `saveAccount` (`app`, later).
- OI-19 `legacy/render` "cannot draw" page inserts `reason` into HTML unescaped (`legacy/render/route.ts:19`); the value appears to come from analysis names only. Security review (skill 05) to confirm.
- OI-20 Demo mode (`LREP_DEMO`, `src/lib/data/dashboard.mock.json`): which demo nav slugs reach `[slug]`, and whether the renewal keeps demo scenarios.
- OI-21 `runGate` and `writeScan` have no non-test caller; `spend.mjs` is used only by pages; no module found for CLI `init`, `check`, `gates`, `parity cases/case`, `screens login`, `hooks install`, `help` (all D4).
- OI-22 The renewal's port is not fixed by the legacy (Next.js default 3000 or `PORT`, bound to 127.0.0.1).

---

*Evidence footer (STANDARD §5.9)*: produced by the task "Full legacy analysis of the reference (77 routes, 37 pages)", 2026-12-16; agents: coach `legacy-analyst` ×6 (+ helpers), merged by the Architect; source: Worklyn reference `lrep-web` at baseline `64e9c36b…d3c8` (hash recorded, not recomputed in this task, §1); S1 exception AMB-009 conditions applied; no person has accepted this document.

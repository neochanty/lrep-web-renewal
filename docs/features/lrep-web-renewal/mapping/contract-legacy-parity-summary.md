# Contract ↔ legacy parity — combined summary (W2 + W3)

> **Baseline**: Worklyn reference project `lrep-web` (`main`, last commit `5e92767`), CR-001. **SHA-256** `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (665 files; recorded value, state file `legacy_baseline`)
> **Detail**: [parity W2](contract-legacy-parity-w2.md) (operations 1–35) · [parity W3](contract-legacy-parity-w3.md) (operations 36–86)
> **Checked**: 2026-12-16 by the Architect (task "Contracts W3"), under the S1 exception AMB-009
> **Result**: **65 / 65 MVP route files, 86 / 86 operations: 0 missing, 0 extra, 0 differences**
> **Status**: draft for G2. Not accepted by anyone.

## 1. All eight contracts

| # | Contract (`design/contracts/`) | Epic | Wave | Route files (legacy / contract) | Operations (legacy / contract) | GET / POST | Missing | Extra | Differences |
|---|---|---|---|---|---|---|---|---|---|
| 1 | [`platform.json`](../design/contracts/platform.json) | JOB-008 | W2 | 6 / 6 | 8 / 8 | 6 / 2 | 0 | 0 | 0 |
| 2 | [`starting.json`](../design/contracts/starting.json) | JOB-002 | W2 | 12 / 12 | 13 / 13 | 2 / 11 | 0 | 0 | 0 |
| 3 | [`understand.json`](../design/contracts/understand.json) | JOB-003 | W2 | 10 / 10 | 14 / 14 | 9 / 5 | 0 | 0 | 0 |
| 4 | [`overview.json`](../design/contracts/overview.json) | JOB-001 | W3 | 5 / 5 | 7 / 7 | 5 / 2 | 0 | 0 | 0 |
| 5 | [`decide-specify.json`](../design/contracts/decide-specify.json) | JOB-004 | W3 | 11 / 11 | 12 / 12 | 3 / 9 | 0 | 0 | 0 |
| 6 | [`design.json`](../design/contracts/design.json) | JOB-005 | W3 | 10 / 10 | 17 / 17 | 10 / 7 | 0 | 0 | 0 |
| 7 | [`agents-runs.json`](../design/contracts/agents-runs.json) | JOB-007 | W3 | 10 / 10 | 13 / 13 | 6 / 7 | 0 | 0 | 0 |
| 8 | [`standard-check.json`](../design/contracts/standard-check.json) | JOB-006 | W3 | 1 / 1 | 2 / 2 | 1 / 1 | 0 | 0 | 0 |
| | **W2** | | | **28 / 28** | **35 / 35** | **17 / 18** | **0** | **0** | **0** |
| | **W3** | | | **37 / 37** | **51 / 51** | **25 / 26** | **0** | **0** | **0** |
| | **Total (MVP)** | | | **65 / 65** | **86 / 86** | **42 / 44** | **0** | **0** | **0** |

"Differences" counts places where a contract changes a legacy path, method, field name, JSON shape, status code or error text. There are none. The legacy's inconsistencies are kept as they are (W2 §4, W3 §4) and are not differences.

## 2. Route reconciliation against the baseline

| Set | Route files | Where |
|---|---|---|
| `src/app/api/**/route.ts` in the baseline | **77** | re-counted in this task |
| MVP, contracted | **65** | the table above |
| Later, in the baseline, not contracted (REQ-F-LATER) | **12** | `app`, `autopilot`, `delivery`, `gate-steps`, `legacy-run`, `parity`, `pieces`, `pieces/accept`, `pieces/start`, `preview`, `release`, `schedule` |
| Later, not in the baseline (CR-001) | 1 | `build` (AMB-004), in the PM's local copy only |
| **Check** | 65 + 12 = 77 in the baseline; 65 + 13 = 78 in all (DEV-PLAN §1) | balanced |

Every `route.ts` in the baseline falls into exactly one row, so no MVP route is uncontracted, and no contract path lacks a legacy route.

## 3. Same rules in all eight contracts

- **Guard.** All eight contracts carry the same `x-guard`. `LoopbackGuardFilter` returns 403 for a non-loopback Host (every method), 403 for a POST whose Origin is not the same origin, and 415 for a POST without a JSON body. `WorkspaceInterceptor` (`@RequiresWorkspace`) returns 409 when no workspace is open. The texts and codes are those of `src/lib/server/guard.ts:12-32`.
- **Every operation has**: `x-source` (handler file:line plus library lines), `x-target` (Spring `com.kosign.lrep.api.<pkg>.<Controller>#method`, guard, path variables, content type, no cache) and `x-screen`. That is 86 / 86 each.
- **Path variables.** `[id]`, `[group]` and `[name]` become `@PathVariable`. `[...path]` becomes a catch-all `/**`, and the legacy checks are kept.
- **Content types.** Binary (`files`, `screens/shot`, `screens/reference`, `legacy/asset`), HTML (`legacy/render`, `screens/render`, `prototype`) and text/plain 404s keep their content type and headers.
- **Caching.** None: every route has `force-dynamic` or is a request-reading handler.

## 4. Open items that are not differences

- **Server-rendered GETs.** 7 W2 GETs (W2 §5, including `health`) and 8 W3 GETs (W3 §5) have no browser caller in the baseline. In the React pages they become the load call. `decisions/upcoming` has no caller at all (Q-W3-UPCOMING-CALLER).
- **Open questions.**
  - From W2: Q-W2-500, Q-W2-WINPATH and Q-BASELINE-FILTER.
  - From W3: Q-W3-NEXTSTEP, -UPCOMING-CALLER, -MANIFEST, -CANCELTREE, -CMDNAME, -COSTSUM, -REFDECODE, -GROUPPROBE, -BODYSIZE and -DESIGNWRITES.
  - All of them are in the [questions-log](../../../requirements/questions-log.md). None changes a fixed path, method, field, status or error text. Where an option would bring a deliberate difference (Q-W2-WINPATH B, Q-W3-CANCELTREE B, Q-W3-REFDECODE B, Q-W3-COSTSUM B), it would be added to this table only after the PM decides it.
- **Hash.** Recorded value, not recomputed in W2 or W3. Recompute it on the next reference refresh (CR-001) and re-stamp both parity tables.

---

*Evidence footer (STANDARD §5.9)*: produced by the task "Contracts W3: remaining 37 route files + 65/65 summary", 2026-12-16, by the Architect agent; source: Worklyn reference `lrep-web` at baseline `64e9c36b…d3c8`; S1 exception AMB-009 conditions applied; no person has accepted this document.

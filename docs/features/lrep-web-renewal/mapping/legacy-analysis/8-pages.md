> Part of [legacy-analysis.md](../legacy-analysis.md) — §8 Pages (37), including how (app)/[slug] serves screens
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

---

# 8. Pages (37 `page.tsx`)

Reference root: the Worklyn baseline copy of lrep-web (read-only). All paths are relative to it. The navigation is defined in `src/lib/server/workspace-adapter.ts:166-204`.

## Conventions used below
- **Server component**: none of the 37 pages has a `'use client'` line (a Grep for `use client` across `src/app/**/page.tsx` finds no match). Every page is a server component. Interactivity comes from the client components it renders.
- **pageState()**: `src/lib/server/page-data.ts:8-12` returns `{ ws, st: workspaceState(ws) }`, or `null` when `workspacePath()` is unset. Most pages render `<NoWorkspace />` (`src/components/common/NoWorkspace.tsx`, server, no fetch) when it returns `null`.
- **Shared client widgets.** Each widget's API calls are counted on every page that renders it, directly or nested:
  - **AgentStepButton** (`src/components/agents/AgentStepButton.tsx`) → `GET /api/runs?latest=1` (:16, cached), `POST /api/runs` with body `{kind:'agent',agent,mode,prompt,ignoreLimit?}` (:50).
  - **RunCommandButton** (`src/components/pages/RunCommandButton.tsx`) → `POST /api/runs` (:16).
  - **RunTranscript** (`src/components/agents/RunTranscript.tsx`) → `GET /api/runs/{id}?after=n` (:53). It nests **DiffView** (`RunTranscript.tsx:8`), which calls `GET /api/runs/{id}/diff` (`DiffView.tsx:19`) and `POST /api/runs/{id}/revert` (`DiffView.tsx:23`).
  - **ChangesSince** (`src/components/reviews/ChangesSince.tsx`) → `GET /api/changes?kind=&target=&role=` (:20).
- **(app) shell.** Every page under `src/app/(app)/` is wrapped by the shell layout. The shell's calls are **not** repeated per page:
  - `TopBar` → `ActivityIndicator` → `GET /api/activity`, polled (`src/components/activity/ActivityIndicator.tsx:31`, imported at `src/components/shell/TopBar.tsx:7`).
  - `RunNotices` → `GET /api/runs?finished=<iso>` (`src/components/shell/RunNotices.tsx:29`). It is rendered only when a workspace exists (`src/app/(app)/layout.tsx:30`).
  - `TopBar` → `StatusChip` → `HealthList` (`src/components/setup/StatusChip.tsx:6`) → `POST /api/runs`, `/api/setup/git-init`, `/api/setup/update-tool`, `/api/setup/trust`, `/api/setup/hook-install` (`src/components/setup/HealthList.tsx:26-30`).
- **Sidebar links** use `hrefFor(slug)` (`src/components/shell/Sidebar.tsx:45,79`). It maps `project-dashboard` to `/status` and every other slug to `/<slug>` (`src/lib/routes.ts:1-3`).

## Root layout and redirect behaviour
- `src/app/layout.tsx:16-22`: the root HTML shell. Metadata title template `'%s · LREP'` (:9-12). There is no data loading.
- `src/app/(app)/layout.tsx`: `dynamic = 'force-dynamic'` (:13).
  - It calls `tryGetDashboard()` (:16). That calls `getDashboard()` (`src/lib/data/get-dashboard.ts:27-29`), which returns `null` on `NoWorkspaceError`.
  - `getDashboard` uses the demo mock when `demoMode()` is set (`get-dashboard.ts:20`). Otherwise it throws `NoWorkspaceError` when there is no workspace (`:21-22`), and if there is one it calls `loadWorkspaceDashboard(ws)` (`:23`).
  - **If the result is `null`, it runs `redirect('/setup')`** (`layout.tsx:17`): first run, or the saved workspace is gone.
  - Otherwise it computes `computeHealth(ws)` (:19) and `currentStep(journey(ws))` (:20, errors swallowed). It then renders `Sidebar nav={d.nav}` (:24), `TopBar` (:25), `<main>` (:26-28), `AutoRefresh` (:29) and `RunNotices` when a workspace exists (:30).
- `src/app/setup/page.tsx` is **outside** the `(app)` group. It therefore has no shell, no `/setup` redirect loop and no shell API calls.

---

## Page entries

### `/` — `src/app/(app)/page.tsx`
- Screen: outside the menu. It is the home route and goes to Workflow.
- Class: MVP (it follows Workflow).
- Server component: `redirect('/start-here')` (:4). It loads no data.
- Components: none.
- API calls: none.
- Redirects: always redirects to `/start-here` (:4). The `(app)` layout redirect to `/setup` runs first when there is no workspace (`layout.tsx:17`).

### `/[slug]` — `src/app/(app)/[slug]/page.tsx`
- Screen: the fallback for any nav slug that has no dedicated page. In this baseline that means `coverage` (`workspace-adapter.ts:184`), `build` (:190) and a direct visit to `/project-dashboard` (:169). See the dedicated section below.
- Class: MVP. It serves the MVP slug `coverage`; `build` is later.
- Server component. `dynamic = 'force-dynamic'` (:6).
  - `generateMetadata` (:8-11) calls `getNavItem(slug)`.
  - The page calls `getNavItem(slug)` (:15; defined at `src/lib/data/get-dashboard.ts:52-60`).
- Components: `Card`, `Icon`, `ButtonLink` from `src/components/ui`. The static text reads "This screen exists in the design demo only." (:23), followed by a link back to `/` (:24).
- API calls: none.
- `notFound()` is called when the slug is in no nav section (:16). It uses no searchParams.

### `/start-here` — `src/app/(app)/start-here/page.tsx`
- Screen: "Workflow", section Overview (pinned) (`workspace-adapter.ts:168`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:18). Data loaded:
  - `pageState()` (:86) and `journey(p.ws)` (:88, from `@/lib/server/journey`).
  - `liveWork(p.ws)` (:89, from `@/lib/server/activity`).
  - `readSettings()` (:96, from `@/lib/server/settings`).
  - `whoAmI(p.ws)` as a name fallback after `process.env.LREP_USER` and `s.userName` (:97).
- Components: `NoWorkspace` (:87), `AutoRefresh` (`src/components/common/AutoRefresh.tsx`, :101), `LiveChips` (`src/components/activity/LiveChips.tsx`, :129) and `StartAction` (`src/components/journey/StartAction.tsx`, :72,144).
- API calls, all from StartAction through `post()` = `api(path,{method:'POST'})` (`StartAction.tsx:24`):
  - `POST /api/setup/tool` (:25)
  - `POST /api/settings` (:34 profile, :43 agents-on)
  - `POST /api/setup/trust` (:44)
  - `POST /api/setup/git-init` (:45)
  - `POST /api/setup/git` with `{action:'identity'}` (:46) or `{action:'remote',url}` (:49)
  - `POST /api/setup/update-tool` (:55)
  - `POST /api/protect` with `{action:'on'}` and then `{action:'build'}` (:56)
  - `POST /api/runs` with `{kind:'command',command:'analyze'}` (:57)
- Redirects: none. After a run starts, the client calls `router.push('/runs/{id}')` (`StartAction.tsx:25,57`).

### `/status` — `src/app/(app)/status/page.tsx`
- Screen: "Status report", section Overview (`workspace-adapter.ts:169`, slug `project-dashboard`). The sidebar maps that slug to `/status` (`src/lib/routes.ts:3`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:21). Data loaded:
  - `parseScenario(searchParams.scenario)` (:24). This works in demo mode only (`get-dashboard.ts:31-34`).
  - `tryGetDashboard(scenario)` (:25), which calls `loadWorkspaceDashboard(ws)` (`get-dashboard.ts:23`). If that returns `null`, the page returns `null` (:26).
  - `decisionQueue(d)` and `metricCards(d)` from `@/lib/derive` (:27,47).
  - `computeSchedule(ws)` from `@lrep/lib/schedule.mjs` (:33). It is wrapped in try/catch (:32-35).
- Components, all from `src/components/dashboard/` unless noted:
  - `StaleNotice`, `GateAlertBanner`, `NextStepBar`, `ScheduleStrip` (:41-44)
  - `ScopeHero`, `PhasePipeline`, `MetricGrid` (:45-47)
  - `DecisionQueue`, `TestTelemetry`, `BusinessJobs`, `EvidenceList`, `FooterActionBar` (:52-66)
  - `SectionBoundary` from `src/components/shell/SectionBoundary.tsx`
- API calls:
  - `NextStepBar` → AgentStepButton (`src/components/dashboard/NextStepBar.tsx:3`): `GET /api/runs?latest=1` and `POST /api/runs`.
  - `EvidenceList` renders download links (`EvidenceList.tsx:41`) to `GET /api/files?path=<rel>`. The hrefs are built in `workspace-adapter.ts:135`.
- searchParams: `scenario` (:23-24). No redirect.

### `/my-work` — `src/app/(app)/my-work/page.tsx`
- Screen: "My work", section Overview (`workspace-adapter.ts:170`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:13). Data loaded:
  - `pageState()` (:20) and `whoAmI(p.ws)` (:22).
  - `myWorkNow(p.ws)` (:23, `@/lib/server/team`).
  - `memberOf`, `hasTeam` (:24,29, `@lrep/lib/team.mjs`).
  - `digest(...)` (:47) and `digestSchedule(...)` (:48), from `@lrep/lib/digest.mjs`.
- Components: `RunAllSteps` (`src/components/agents/RunAllSteps.tsx`, :30), `AgentStepButton` (:38), `Badge` and `Card`.
- API calls:
  - `GET /api/runs/queue` (`RunAllSteps.tsx:15`)
  - `POST /api/runs/queue` (`RunAllSteps.tsx:17`)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
- No redirect or searchParams.

### `/settings` — `src/app/(app)/settings/page.tsx`
- Screen: "Setup & settings", section Starting (`workspace-adapter.ts:173`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:14). Data loaded:
  - `workspacePath()` (:21) and `readSettings()` (:22).
  - `computeHealth(ws)` (:23, `@/lib/server/health`).
  - `authVarsPresent()` (:26) and `workspaceSource()` (:49).
  - Environment flags `LREP_USER`, `LREP_ENABLE_AGENTS`, `LREP_CLAUDE_BIN` and `LREP_RUN_BUDGET_USD` (:27). Only their presence is read.
  - `readModels(ws)` (:72, `@lrep/lib/models.mjs`) and `canCopy(ws)` (:79, `@lrep/lib/worktree.mjs`).
  - `settingsFile()` (:66).
- The page does not use `pageState()`. It renders with or without a workspace; the ws-only sections are guarded at :69 and :76.
- Components, all in `src/components/setup/`: `SettingsForm` (:43,65), `HealthList` (:52,87), `ModelTable` (:72) and `IsolateBuilds` (:79).
- API calls:
  - `POST /api/settings` (`SettingsForm.tsx:34`, `IsolateBuilds.tsx:26`)
  - `POST /api/models` (`ModelTable.tsx:26` clearUnavailable, `:51` steps)
  - `POST /api/runs` (`HealthList.tsx:26`)
  - `POST /api/setup/git-init` (:27), `POST /api/setup/update-tool` (:28), `POST /api/setup/trust` (:29), `POST /api/setup/hook-install` (:30), all in `HealthList.tsx`
- Links to `/setup` unless the workspace is fixed by env (:49-51). No redirect.

### `/team` — `src/app/(app)/team/page.tsx`
- Screen: "Team & sharing", section Starting (`workspace-adapter.ts:174`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:9). Data loaded:
  - `pageState()` (:14).
  - `teamView(p.ws)` (:21, `@/lib/server/team`).
  - `spend(p.ws)` (:22, `@lrep/lib/spend.mjs`).
- Components: `TeamBoard` (`src/components/team/TeamBoard.tsx`, :21) and `SpendCard` (`src/components/team/SpendCard.tsx`, :22).
- API calls: `POST /api/team` (`TeamBoard.tsx:29`).
- No redirect.

### `/projects` — `src/app/(app)/projects/page.tsx`
- Screen: "Projects", section Starting (`workspace-adapter.ts:175`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:5). Data loaded: `portfolio()` (:10, `@/lib/server/portfolio`). The page has no `pageState` guard.
- Components: `ProjectsTable` (`src/components/projects/ProjectsTable.tsx`, :16).
- API calls: `POST /api/setup/open` (`ProjectsTable.tsx:17`) and `POST /api/setup/forget` (`ProjectsTable.tsx:22`).
- No redirect.

### `/menu-groups` — `src/app/(app)/menu-groups/page.tsx`
- Screen: "Menu groups & scope", section Processing, part "Understand" (`workspace-adapter.ts:178`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:18). Data loaded:
  - `pageState()` (:21).
  - `loadMapAnalysis(p.ws)` (:23, `@lrep/lib/workspace.mjs`). If there are no groups, the page shows an "Analyze" card (:24-35).
  - `scopePage(p.ws)` (:63, `@lrep/lib/coexist.mjs`).
  - `groupStatus(p.ws)` (:68, `@lrep/lib/progress.mjs`) and `liveWork`/`liveIndex` (:68,75).
- Components:
  - `RunCommandButton` (:31,83)
  - `ScopePicker` (`src/components/pages/ScopePicker.tsx`, :64)
  - `GroupWorkTable` (`src/components/activity/GroupWorkTable.tsx`, :75)
  - `GroupEditor` (`src/components/pages/GroupEditor.tsx`, :81), which nests `ScreenPreview` (`GroupEditor.tsx:7`)
  - `AutoRefresh` and `Badge`/`Card`
- API calls:
  - `POST /api/runs` (RunCommandButton; AgentStepButton inside ScreenPreview, `ScreenPreview.tsx:7`)
  - `GET /api/runs?latest=1` (AgentStepButton)
  - `GET /api/scope?in=<ids>` (`ScopePicker.tsx:36`)
  - `POST /api/scope` (`ScopePicker.tsx:49`, `GroupEditor.tsx:80`)
  - `POST /api/groups/confirm` (`GroupEditor.tsx:68`)
  - ScreenPreview calls:
    - `GET /api/legacy/file?file=` (`ScreenPreview.tsx:22`)
    - `GET /api/preview` (:58)
    - `GET /api/legacy/screen?path=` (:61)
    - `GET /api/legacy/render?info=1&path=` (:63)
    - `POST /api/preview` with `{legacyUrl}` (:68)
    - iframe `GET /api/legacy/render?path=` (:101)
  - Note: `/api/preview` is a **later** route, called from this MVP screen.
- No redirect.

### `/menu-groups/[id]` — `src/app/(app)/menu-groups/[id]/page.tsx`
- Screen: detail page of "Menu groups & scope" (the measurement document).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:12). It reads the file `join(paths(ws).mapAnalysis,'measure','<id>.md')` with `readFileSync` (:18,23). The footer text names it `mapping/analysis/measure/{id}.md` (:24).
- Components: `Markdown` (`src/components/common/Markdown.tsx`, :23), `Card` and `Icon`.
- API calls: none.
- `notFound()` when there is no workspace or `id` does not match `^[a-z0-9-]{1,41}$` (:17), and when the file is missing (:19).

### `/renewal-start` — `src/app/(app)/renewal-start/page.tsx`
- Screen: "12 start questions", section Processing. It is in the nav only when the mode is not evolve (`workspace-adapter.ts:179`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:10). Data loaded:
  - `pageState()` (:14).
  - `shownNextStep(p.ws, whoAmI(p.ws))` (:21, `@/lib/server/views`).
  - `startView(p.ws)` (:22, `@lrep/lib/start.mjs`).
- Components: `NextStep` from `@/components/build/NextStep` (:6,21), and `StartQuestions` (`src/components/start/StartQuestions.tsx`, :22).
- API calls: `POST /api/start` (`StartQuestions.tsx:22`). NextStep's calls are unknown: `[open: src/components/build/ is absent in the baseline copy (Glob finds no files), so NextStep's API calls cannot be read]`.
- No redirect.

### `/legacy-analysis-results` — `src/app/(app)/legacy-analysis-results/page.tsx`
- Screen: "Routes & call chains", section Processing (`workspace-adapter.ts:180`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:13). Data loaded:
  - `pageState()` (:16) and `inventoryView(p.ws)` (:19, `@/lib/server/inventory-view`).
  - `legacyArchitecture(p.ws)` (:22, `@lrep/lib/design.mjs`).
  - The fallback uses the older scan data `p.st.analysis` (:18,44-79).
- Components:
  - analyze path: `LegacyArchitecture` (`src/components/inventory/LegacyArchitecture.tsx`, :34) and `InventoryExplorer` (`src/components/inventory/InventoryExplorer.tsx`, :35)
  - no-analysis path: `RunCommandButton` (:49) and a `ButtonLink` to `/menu-groups` (:51)
  - scan path: `RoutesExplorer` (`src/components/pages/RoutesExplorer.tsx`, :71)
- API calls:
  - `InventoryExplorer` and `RoutesExplorer` render AgentStepButton (`InventoryExplorer.tsx:4`, `RoutesExplorer.tsx:4`): `GET /api/runs?latest=1` and `POST /api/runs`.
  - RunCommandButton: `POST /api/runs`.
- No redirect.

### `/security-compliance-audit` — `src/app/(app)/security-compliance-audit/page.tsx`
- Screen: "Risks & security", section Processing (`workspace-adapter.ts:181`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:18). Data loaded:
  - `pageState()` (:45).
  - `legacyRisks(p.ws)` (:47, `@/lib/server/legacy-risks`).
  - `loadLatestFullGate` (:49) and `loadMapAnalysis` (:59,91).
  - `leadState(p.ws, SHARED)` (:59), `readSecurity` and `securityProblems` (:74), from `@lrep/lib/security.mjs`.
  - `protectView(p.ws)` (:68, `@/lib/server/protect`).
  - `agentsEnabled()` (:62).
- Components:
  - `SecurityLeads` (`src/components/security/SecurityLeads.tsx`, :62)
  - `DataProtection` (`src/components/security/DataProtection.tsx`, :68)
  - `FindingsBoard` (`src/components/security/FindingsBoard.tsx`, :74)
  - `RunCommandButton` with `command="gate"` and `only={['code-rules']}` (:80)
  - an inline `RiskTable` with an AgentStepButton per row (:22-42,35)
- API calls:
  - `POST /api/security/leads` (`SecurityLeads.tsx:70`)
  - `POST /api/protect` (`DataProtection.tsx:30`)
  - `POST /api/security` (`FindingsBoard.tsx:21`)
  - `POST /api/runs` (RunCommandButton and AgentStepButton)
  - `GET /api/runs?latest=1` (AgentStepButton)
- No redirect.

### `/unknowns-and-decisions` — `src/app/(app)/unknowns-and-decisions/page.tsx`
- Screen: "Owner decisions", section Processing, part "Decide & specify" (`workspace-adapter.ts:182`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:9). Data loaded:
  - `pageState()` (:12), `p.st.decisions` (:14) and `p.st.outOfScopeDecisions` (:16-17).
  - `answerProblem(d)` (:30,36, `@lrep/lib/decisionassist.mjs`).
  - `consoleHref('/raise-decision ', 'main', 'edit')` (:45, `@/lib/server/page-data`).
- Components: `Badge`, `ButtonLink` and `Card` only.
- API calls: none. The "Raise a decision" button is a link to `/console?...` (:45).
- No redirect.

### `/unknowns-and-decisions/[id]` — `src/app/(app)/unknowns-and-decisions/[id]/page.tsx`
- Screen: detail page of "Owner decisions".
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:11). Data loaded:
  - `pageState()` (:15).
  - The decision is looked up in `p.st.decisions` by `decodeURIComponent(id)` (:17).
  - `decisionImpact`, `answerProblem` and `suggestedAnswer` (:20,21,37, `@lrep/lib/decisionassist.mjs`).
  - `docBody(dec.file)` (:36) reads the decision markdown (`page-data.ts:14-16`).
- Components:
  - `DecisionWorkbench` (`src/components/pages/DecisionWorkbench.tsx`, :34). It nests `DecisionAdvisor` (`DecisionWorkbench.tsx:9`, which nests `RunTranscript`, `DecisionAdvisor.tsx:6`) and `ResolveDecisionForm` (`DecisionWorkbench.tsx:10`).
  - `ReopenDecision` (`src/components/pages/ReopenDecision.tsx`, :38)
  - `Markdown`
- API calls:
  - `GET /api/decisions/{id}/advise` (`DecisionAdvisor.tsx:26`)
  - `POST /api/decisions/{id}/advise` with `{question,parentId?}` (:40)
  - `POST /api/decisions/{id}/resolve` or `POST /api/decisions/{id}/defer` (`ResolveDecisionForm.tsx:25-28`)
  - `POST /api/decisions/{id}/reopen` (`ReopenDecision.tsx:19`)
  - RunTranscript: `GET /api/runs/{id}?after=`, `GET /api/runs/{id}/diff`, `POST /api/runs/{id}/revert`
- `notFound()` when there is no workspace or no decision (:18).

### `/business-jobs-explorer` — `src/app/(app)/business-jobs-explorer/page.tsx`
- Screen: "Epics & jobs", section Processing (`workspace-adapter.ts:183`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:17). Data loaded:
  - `pageState()` (:31).
  - `gateState(ws,'G2')` (:35, `@lrep/lib/signoff.mjs`).
  - `groupStatus(ws)` (:39).
  - `liveWork` and `liveIndex` (:45).
  - `loadMapAnalysis` (:48), plus `jobEvidence(ws,j)` and `JOB_PROGRESS` (:80,103, `@lrep/lib/workspace.mjs`).
- Components:
  - `AgentStepButton` for Trace and next step (:106-107)
  - `LiveChips` (:100) and `StageBadge` (`src/components/activity/StageBadge.tsx`, :99)
  - `AutoRefresh` (:55) and `ProgressBar` (:103)
- API calls: `GET /api/runs?latest=1` and `POST /api/runs` (AgentStepButton).
- No redirect.

### `/business-jobs-explorer/[id]` — `src/app/(app)/business-jobs-explorer/[id]/page.tsx`
- Screen: detail page of "Epics & jobs" (Epic workbench).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:19). Data loaded:
  - `pageState()` (:24) and `loadJobDoc(p.ws,id)` (:27, `@/lib/server/jobdoc`).
  - `outOfScopeMessage(loadMapAnalysis(...))` (:29).
  - `coverage(p.ws, group).groups[0]` (:30, `@lrep/lib/coverage.mjs`). The coverage banner links to `/coverage?group=` (:38).
  - `reviewView(p.ws,'spec'|'code',id)` (:42,46,47) and `runsOfEpic` (:55), from `@/lib/server/reviews`.
  - `leadState` (:52), `gateState(p.ws,'G2')` (:53) and `consoleHref` (:53).
- Components:
  - `ReviewPanel` (`src/components/reviews/ReviewPanel.tsx`, which nests ChangesSince at :8), at :42,46,47
  - `ChangeRequest` (`src/components/reviews/ChangeRequest.tsx`, :50) and `RaiseDecision` (`src/components/reviews/RaiseDecision.tsx`, which uses AgentStepButton, :51)
  - `SecurityLeads` (:52)
  - `JobWorkbench` (`src/components/jobs/JobWorkbench.tsx`, :53). It nests `AskClaude`, `ComparePopup` and `SectionCard` (`JobWorkbench.tsx:8-10`); SectionCard nests `RuleBuilder` (`SectionCard.tsx:9`).
- API calls:
  - `POST /api/reviews` (`ReviewPanel.tsx:34`) and `GET /api/reviews?kind=&target=` (:36)
  - `GET /api/changes` (ChangesSince)
  - `POST /api/jobs/{id}/reopen` (`ChangeRequest.tsx:22`)
  - `POST /api/security/leads` (`SecurityLeads.tsx:70`)
  - From `JobWorkbench.tsx`: `POST /api/jobs/{id}/sections` with `{...,mtimeMs}` (:53), `GET /api/jobs/{id}` (:54,55), `POST /api/jobs/{id}/status` with `{status,from}` (:56), and download `GET /api/files?path=` (:84)
  - `GET /api/runs/{id}?after=` (`AskClaude.tsx:26`) and `POST /api/jobs/{id}/ask` (`AskClaude.tsx:56`)
  - `GET /api/preview` (`ComparePopup.tsx:90-91`) and `POST /api/preview` (:98). This is a **later** route.
  - `POST /api/jobs/{id}/check` (`SectionCard.tsx:60`, `RuleBuilder.tsx:31`)
  - `GET /api/legacy/search?q=` (`RuleBuilder.tsx:39`)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
- `notFound()` when there is no workspace or no job with that id (:26).

### `/coverage` — served by `src/app/(app)/[slug]/page.tsx`
- Screen: "Legacy coverage" (or "Function coverage" in evolve mode), section Processing (`workspace-adapter.ts:184`).
- Class: MVP.
- **There is no dedicated `coverage/page.tsx`** (Glob). The URL is served by the `[slug]` placeholder. See the dedicated section below.

### `/screens` — `src/app/(app)/screens/page.tsx`
- Screen: "Screen designs", section Processing, part "Design" (`workspace-adapter.ts:185`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:18). Data loaded:
  - `pageState()` (:27).
  - **Side effect on GET:** when `agentsEnabled()` is true, the page calls `resumeScreenQueue(p.ws)`, which starts waiting screen runs (:30, `@/lib/server/screen-queue`).
  - `screensList(p.ws)` (:31, `@/lib/server/screens`) and `groupProgress` (:33).
  - `styleState(p.ws)` (:42, `@lrep/lib/stylekit.mjs`).
  - `screenStyle(p.ws, join(process.cwd(),'kit','templates'))` (:52, `@lrep/lib/screens.mjs`).
  - `parallelScreenRuns()` (:79).
- Components:
  - `BulkScreenActions` (`src/components/screens/BulkScreenActions.tsx`, :50)
  - `ModernStyleButton` (`src/components/screens/ModernStyleButton.tsx`, :56)
  - `DesignGroupButton` (`src/components/screens/DesignGroupButton.tsx`, :79)
  - `AutoRefresh` (:60)
  - `DESIGN_STATE` from `src/components/screens/state` (:91)
- API calls: `POST /api/screens` (`BulkScreenActions.tsx:16`, `DesignGroupButton.tsx:20`, `ModernStyleButton.tsx:19`).
- searchParams: `group` filter (:26,32,34). No redirect.

### `/screens/flow` — `src/app/(app)/screens/flow/page.tsx`
- Screen: detail page of "Screen designs" (flow map).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:7). Data loaded: `pageState()` (:12), plus `flowView(p.ws)` and `asIsFlows(p.ws)` (:14, `@lrep/lib/flows.mjs`).
- Components: `FlowMap` (`src/components/screens/FlowMap.tsx`, :14).
- API calls:
  - `POST /api/screens/flows` (`FlowMap.tsx:103`; layout save at :119)
  - iframe `GET /api/screens/render?path=&n=` (:233)
- No redirect.

### `/screens/prototype` — `src/app/(app)/screens/prototype/page.tsx`
- Screen: detail page of "Screen designs" (common design and mockup prototype).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded:
  - `pageState()` (:13).
  - `menuLinks(p.ws)` (:16, `@lrep/lib/prototype.mjs`).
  - `commonDesign` and `designGroups` (:16-17, `@lrep/lib/screens.mjs`).
- Components: `PrototypeWorkbench` (`src/components/screens/PrototypeWorkbench.tsx`, :19).
- API calls:
  - `GET /api/prototype` (`PrototypeWorkbench.tsx:43`)
  - `POST /api/prototype` (:51)
  - `GET /api/prototype?view=html` as a link and an iframe (:85,91)
  - `GET /api/prototype?view=download` (:87)
- No redirect.

### `/screens/style` — `src/app/(app)/screens/style/page.tsx`
- Screen: detail page of "Screen designs" (step 1, style and samples).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded: `pageState()` (:12) and `styleView(p.ws)` (:19, `@/lib/server/stylekit`).
- Components: `StyleStudio` (`src/components/screens/StyleStudio.tsx`, :19). It nests `StyleAssistant` and `StyleReferences` (`StyleStudio.tsx:10-11`); StyleReferences nests `FolderPicker` (`StyleReferences.tsx:6`).
- API calls:
  - `POST /api/screens/style` (`StyleStudio.tsx:46`, `StyleAssistant.tsx:32`, `StyleReferences.tsx:65`)
  - `GET /api/screens/style`, polled every 3 s (`StyleAssistant.tsx:26`)
  - `GET /api/screens/reference/{name}/{...path}` (`StyleReferences.tsx:12`)
  - `GET /api/fs?path=` (`FolderPicker.tsx:23`)
- No redirect.

### `/screens/view` — `src/app/(app)/screens/view/page.tsx`
- Screen: detail page of "Screen designs" (one screen).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:10). Data loaded:
  - `pageState()` (:15).
  - `screenWork(p.ws, path)` (:19). Its error message is rendered in a card (:19-25).
  - `screensList(p.ws).groups` (:27) and `agentsEnabled()` (:27).
- Components: `ScreenWorkbench` (`src/components/screens/ScreenWorkbench.tsx`, :27). It nests `BuiltPanel`, `MappingPanel` and `ScreenNavigator` (`ScreenWorkbench.tsx:9-11`), none of which fetch.
- API calls, all in `ScreenWorkbench.tsx`:
  - `GET /api/screens?path=` (:45)
  - `GET /api/runs/{id}?after=` (:54)
  - iframe `GET /api/legacy/render?path=`, used when there is no `legacyUrl` (:81)
  - `POST /api/screens` with `{path,...}` (:96)
  - iframe `GET /api/screens/render?path=&version=&n=` (:113)
  - img `GET /api/screens/shot?path=&which=&n=` (:152)
- searchParams: `path` (:14,17). No `notFound()`.

### `/contracts` — `src/app/(app)/contracts/page.tsx`
- Screen: "API contracts", section Processing (`workspace-adapter.ts:186`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:12). Data loaded:
  - `pageState()` (:17), which may be null; the page renders an empty list then.
  - `workOrder(p.ws)` (:19, `@lrep/lib/progress.mjs`).
  - `contractList(p.ws)` (:20, `@/lib/server/contracts`).
  - `liveWork` and `liveIndex` (:21-22).
- Components: `AgentStepButton` (:47), `LiveChips` (:46) and `AutoRefresh` (:29).
- API calls: `GET /api/runs?latest=1` and `POST /api/runs` (AgentStepButton).
- No redirect. There is no NoWorkspace branch.

### `/contracts/[group]` — `src/app/(app)/contracts/[group]/page.tsx`
- Screen: detail page of "API contracts".
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:11). Data loaded:
  - `pageState()` (:15).
  - `outOfScopeMessage(loadMapAnalysis(p.ws), group)` (:19).
  - `contractView(p.ws, group)` (:25, `@/lib/server/contracts`).
- Components: `AgentStepButton` (:29) and `ContractEditor` (`src/components/contracts/ContractEditor.tsx`, :31). ContractEditor nests ChangesSince (`ContractEditor.tsx:6`).
- API calls:
  - `POST /api/contracts/{group}` (`ContractEditor.tsx:59`; retried with `force:true` at :62 after `window.confirm`)
  - `GET /api/files?path=` download (:90)
  - `GET /api/changes` (ChangesSince)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
- `notFound()` when there is no workspace (:16) or `contractView` throws (:25). Out-of-scope groups get a message card (:20-24).

### `/design` — `src/app/(app)/design/page.tsx`
- Screen: "Stack & plans", section Processing (`workspace-adapter.ts:187`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded: `pageState()` (:12) and `designView(p.ws)` (:19, `@/lib/server/design`).
- Components: `AgentStepButton` with prompt `/design-plan` (:17), and `DesignWorkbench` (`src/components/design/DesignWorkbench.tsx`, :19). DesignWorkbench nests `DocSections` and `RiskRegister` (`DesignWorkbench.tsx:8-9`), which do not fetch.
- API calls:
  - `POST /api/design` (`DesignWorkbench.tsx:121`)
  - `GET /api/files?path=` download (`DesignWorkbench.tsx:265`)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
- No redirect.

### `/target-architecture-draft` — `src/app/(app)/target-architecture-draft/page.tsx`
- Screen: "Target architecture", section Processing (`workspace-adapter.ts:188`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:11). Data loaded:
  - `pageState()` (:14).
  - It reads the file `paths(ws).architecture` (:16; text says `docs/renewal/architecture.md`, :24) with `existsSync` and `docBody` (:26).
  - `p.st.arch?.status` (:22).
- Components: `AgentStepButton` (:25), `Markdown` (:26), and `Badge`/`Card`.
- API calls: `GET /api/runs?latest=1` and `POST /api/runs` (AgentStepButton).
- No redirect.

### `/gates` — `src/app/(app)/gates/page.tsx`
- Screen: "Gates & signatures", section Processing (`workspace-adapter.ts:189`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:10). Data loaded:
  - `pageState()` (:14) and `gatesView(p.ws)` (:21, `@/lib/server/gates`).
  - `loadMapAnalysis(p.ws)?.confirmed` (:22).
  - `piecesOverview(p.ws)` (:22, `@lrep/lib/pieces.mjs`).
- Components: `GatesBoard` (`src/components/design/GatesBoard.tsx`, :21), which nests ChangesSince and AgentStepButton (`GatesBoard.tsx:9-10`), and `PiecesPanel` (`src/components/design/PiecesPanel.tsx`, :22).
- API calls:
  - `GET /api/gates` (`GatesBoard.tsx:38`)
  - `POST /api/gates` with `{gate,role,note,hash}` (:43)
  - `POST /api/next` (:49)
  - `GET /api/changes` (ChangesSince)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
  - `POST /api/pieces` (`PiecesPanel.tsx:42,45`) and `POST /api/pieces/accept` (:83). These are **later** routes, called from this MVP screen when the groups are confirmed.
- No redirect.

### `/harness` — `src/app/(app)/harness/page.tsx`
- Screen: "Standard check", section Final (`workspace-adapter.ts:197`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:7). Data loaded: `pageState()` (:11) and `standardChecks(p.ws)` (:18, `@lrep/lib/harness.mjs`).
- Components: `StandardCheck` (`src/components/harness/StandardCheck.tsx`, :18).
- API calls: `POST /api/harness` (`StandardCheck.tsx:23`) and `GET /api/files?path=` downloads (:29).
- No redirect.

### `/console` — `src/app/(app)/console/page.tsx`
- Screen: "Agent console", section "Agents & runs" (tools) (`workspace-adapter.ts:200`).
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:10). Data loaded:
  - `workspacePath()` (:13). NoWorkspace is shown when it is unset.
  - `pageState()?.st.project.mode` (:14).
  - `claudeVersion()` (:15). This spawns a real `claude --version` probe (comment :15; `@/lib/server/health`).
  - `claudeBin()` (:16).
- Components: `AgentConsole` (`src/components/agents/AgentConsole.tsx`), wrapped in `Suspense` (:16). It nests `RunTranscript` (`AgentConsole.tsx:8`).
- API calls, all in `AgentConsole.tsx` unless noted:
  - `POST /api/settings` with `{agentsEnabled:true}` (:44)
  - `GET /api/runs` (:70)
  - `GET /api/agents` (:77)
  - `POST /api/runs` (:95)
  - `POST /api/runs/{id}/cancel` (:112)
  - RunTranscript: `GET /api/runs/{id}?after=`, `GET /api/runs/{id}/diff`, `POST /api/runs/{id}/revert`
- searchParams: client-side `useSearchParams().get('thread')` (`AgentConsole.tsx:55,59`). No redirect.

### `/runs` — `src/app/(app)/runs/page.tsx`
- Screen: "Runs monitor", section "Agents & runs" (`workspace-adapter.ts:201`).
- Class: MVP.
- Server component with no data loading (:5). It does not set `dynamic`; the layout is force-dynamic.
- Components: `RunsTable` (`src/components/runs/RunsTable.tsx`, :5).
- API calls, all in `RunsTable.tsx`:
  - `GET /api/runs` (:50)
  - `GET /api/runs/by-group` (:51)
  - `POST /api/runs` with `{kind:'command',command}` (:57)
- No redirect.

### `/runs/[id]` — `src/app/(app)/runs/[id]/page.tsx`
- Screen: detail page of "Runs monitor".
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:18). Data loaded:
  - `readMeta(ws,id)` (:24) and `readEvents(ws,id)` (:44), from `@/lib/server/runs`.
  - `runCopy(ws,id)` (:36, `@lrep/lib/worktree.mjs`).
  - `epicOfTarget` (:39).
  - `reviewOfRun` (:40, `@lrep/lib/reviews.mjs`).
  - `computeState(ws).next` (:41).
  - `readRunLog(ws)` (:43, `@lrep/lib/runlog.mjs`).
- Components:
  - `RunCopy` (`src/components/agents/RunCopy.tsx`, :36)
  - `RunTranscript` (:37)
  - `ShareRun` (`src/components/agents/ShareRun.tsx`, :45)
  - `RunReview` (`src/components/reviews/RunReview.tsx`, :46)
  - a `ButtonLink` to `/console?thread=` (:34)
- API calls:
  - `POST /api/runs/{id}/copy` (`RunCopy.tsx:16`)
  - RunTranscript: `GET /api/runs/{id}?after=`, `GET /api/runs/{id}/diff`, `POST /api/runs/{id}/revert`
  - `POST /api/runs/{id}/share` (`ShareRun.tsx:21`)
  - `POST /api/reviews` (`RunReview.tsx:29`)
- `notFound()` when there is no workspace or no run meta (:25).

### `/setup` — `src/app/setup/page.tsx`
- Screen: the Setup page, outside the menu and outside the `(app)` shell.
- Class: MVP.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded:
  - `readSettings()` (:13) and `isWorkspace(r.path)` for each recent entry (:14).
  - `gitUserName()` (:22, `@/lib/server/who`).
  - `process.env.LREP_USER` and `process.env.LREP_WORKSPACE` (:22, presence only).
  - `workspacePath()` (:22).
- Components: `SetupWizard` (`src/components/setup/SetupWizard.tsx`, :22). It nests `FolderPicker` (`SetupWizard.tsx:8`).
- API calls:
  - In `SetupWizard.tsx`:
    - `GET /api/runs/{id}?after=` (:31)
    - `POST /api/setup/join` (:83)
    - `GET /api/setup/suggest?source=` (:90)
    - `POST /api/setup/open` (:95)
    - `POST /api/settings` with `{userName}` (:95)
    - `POST /api/setup/create` with `{mode,source,workspace,name,userName}` (:101)
  - `GET /api/fs?path=` (`FolderPicker.tsx:23`)
- Redirects: none on the server. On the client, `router.push('/start-here')` follows a join (`SetupWizard.tsx:83`) and `router.push('/')` follows an open (:95).

### `/parity` — `src/app/(app)/parity/page.tsx`
- Screen: "Parity", section Processing (`workspace-adapter.ts:191`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded: `pageState()` (:12) and `parityView(p.ws)` (:19, `@/lib/server/parity`).
- Components: `AgentStepButton` with prompt `/parity` (:17), and `ParityBoard` (`src/components/parity/ParityBoard.tsx`, :19). ParityBoard nests `LegacyRunner` (`ParityBoard.tsx:8`).
- API calls:
  - `POST /api/parity` (`ParityBoard.tsx:46`)
  - `GET /api/legacy-run` (`LegacyRunner.tsx:21`) and `POST /api/legacy-run` with `{action:'start'|'stop'}` (:24)
  - AgentStepButton: `GET /api/runs?latest=1` and `POST /api/runs`
- No redirect.

### `/delivery` — `src/app/(app)/delivery/page.tsx`
- Screen: "Delivery & proof", section Final (`workspace-adapter.ts:194`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:10). Data loaded: `pageState()` (:14), plus `deliveryInfo(p.ws)` and `finalSteps(p.ws)` (:16-17, `@lrep/lib/delivery.mjs`).
- Components: `TagRelease` (`src/components/journey/TagRelease.tsx`, :43).
- API calls: `POST /api/delivery` (`TagRelease.tsx:17`) and a download link `GET /api/delivery?format=md` (page :44).
- No redirect.

### `/ci-cd-pipelines` — `src/app/(app)/ci-cd-pipelines/page.tsx`
- Screen: "Quality gates", section Final (`workspace-adapter.ts:195`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:11). Data loaded:
  - `pageState()` (:16) and `p.st.gate` (:18).
  - `prePushInstalled(p.ws)` (:19, `@lrep/lib/workspace.mjs`).
- Components: `RunCommandButton` with `command="gate"` (:26), and `GateSteps` from `@/components/build/GateSteps` (:2,29), which is not rendered in evolve mode.
- API calls: `POST /api/runs` (RunCommandButton). GateSteps' calls are unknown: `[open: src/components/build/GateSteps is absent in the baseline copy]`.
- No redirect.

### `/ship-quality-report` — `src/app/(app)/ship-quality-report/page.tsx`
- Screen: "Ship readiness & release", section Final (`workspace-adapter.ts:196`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:13). Data loaded:
  - `pageState()` (:16) and `p.st.phases` (:18).
  - `gateState(p.ws,'G3')` and `readReleases(p.ws)` (:21-22, `@lrep/lib/signoff.mjs`).
- Components: `ReleaseRecorder` (`src/components/pages/ReleaseRecorder.tsx`, :50) and `ProgressBar`.
- API calls: `POST /api/release` (`ReleaseRecorder.tsx:17`) and a release-notes link `GET /api/files?path=` (page :53).
- No redirect. The phase links map `project-dashboard` to `/status` inline (:41).

### `/schedule` — `src/app/(app)/schedule/page.tsx`
- Screen: "Schedule", section "Agents & runs" (tools) (`workspace-adapter.ts:202`).
- Class: later.
- Server component. `dynamic = 'force-dynamic'` (:8). Data loaded: `pageState()` (:13), and `computeSchedule(p.ws)` (:15) and `scheduleReport(p.ws,s)` (:23), from `@lrep/lib/schedule.mjs`.
- Components: `ScheduleBoard` (`src/components/schedule/ScheduleBoard.tsx`, :23).
- API calls: `POST /api/schedule` (`ScheduleBoard.tsx:52`; `{action:'snapshot'}` at :63).
- No redirect.

---

### How (app)/[slug]/page.tsx serves screens
- **File**: `src/app/(app)/[slug]/page.tsx`, 28 lines.
  - `export const dynamic = 'force-dynamic'` (:6).
  - There is **no `generateStaticParams`** and no `dynamicParams` or `revalidate` export.
  - `generateMetadata` (:8-11) sets the title to the nav label, or to `'Not found'`.
- **Single helper**: `getNavItem(slug)` (`src/lib/data/get-dashboard.ts:52-60`).
  - It calls `tryGetDashboard()` (:53), which builds the full dashboard (`loadWorkspaceDashboard(ws)`, `get-dashboard.ts:23`, or the demo mock at :20). It returns `null` when there is no workspace (:54).
  - It then scans `d.nav[].items[]` for `item.slug === slug` and returns `{section,item}` (:55-58).
  - The page therefore loads the whole dashboard just to resolve one label.
- **What it renders**: one generic placeholder for every slug it resolves. There is no per-slug component map.
  - Section label (:20), `Icon item.icon` and `item.label` (:21).
  - A Card reading "This screen exists in the design demo only." (:23).
  - A `ButtonLink href="/"` reading "Back to dashboard" (:24). That goes to `/`, which redirects to `/start-here`.
  - The code comment calls it the "Fallback for nav entries without a dedicated page (demo-mode slugs)" (:13).
- **Unknown slugs**: if the slug is in no nav section, `notFound()` runs (:16). Static folders such as `/status` and `/team` take precedence over `[slug]` (Next.js routing), so `[slug]` only receives slugs with no folder.
- **Real-workspace nav slugs without a page folder**, from comparing `workspace-adapter.ts:166-204` with the 37 pages. These are the only ones the placeholder renders:
  - `project-dashboard` (:169), reached only by typing `/project-dashboard`. The sidebar, route search and phase pipeline all use `hrefFor` → `/status` (`src/lib/routes.ts:3`; `Sidebar.tsx:45`; `RouteSearch.tsx:46`; `PhasePipeline.tsx:46`).
  - `coverage` (:184).
  - `build` (:190), a later screen.
  - In demo mode the nav comes from `src/lib/data/dashboard.mock.json`, so more demo slugs may resolve `[open: demo nav slugs not enumerated]`.
- **"Legacy coverage" (slug `coverage`; label "Function coverage" in evolve mode, `workspace-adapter.ts:184`)**:
  - In this baseline it is **only the placeholder card**. It loads no coverage data, makes **no API calls**, and ignores `?group=`.
  - The sole link carrying data is `/coverage?group=<id>` on the Epic page (`business-jobs-explorer/[id]/page.tsx:38`).
  - Coverage numbers exist server-side only: `coverage(ws, group)` from `@lrep/lib/coverage.mjs`, used in `business-jobs-explorer/[id]/page.tsx:9,30` for the banner.
  - There is no `/api/coverage` route in the baseline `[open: target needs both a coverage page and a contract; the per-function view is not in this copy]`.
- **"Status report" (slug `project-dashboard`)**:
  - It is served by the dedicated **`/status`** page (`src/app/(app)/status/page.tsx`), not by `[slug]`. The nav maps the slug through `hrefFor` (`src/lib/routes.ts:1-3`).
  - The `/status` page renders the dashboard from `tryGetDashboard(scenario)` (:25), which is the same `loadWorkspaceDashboard` the layout uses.
  - Its only API traffic:
    - `GET /api/runs?latest=1` and `POST /api/runs` (NextStepBar → AgentStepButton, `NextStepBar.tsx:3`)
    - `GET /api/files?path=` evidence downloads (`EvidenceList.tsx:41`; hrefs built at `workspace-adapter.ts:135`)
    - the shell's `GET /api/activity` and `GET /api/runs?finished=`
  - There is no `/api/dashboard` call; all data is server-rendered.
  - `/project-dashboard`, typed directly, shows the placeholder instead.
- **`/status` vs `project-dashboard`**:
  - `/status` is the URL; `project-dashboard` is the nav slug (`DASHBOARD_SLUG`, `routes.ts:1`).
  - The `ship-quality-report` page repeats the mapping inline (`ship-quality-report/page.tsx:41`).
  - `metadata.title = 'Status report'` (`status/page.tsx:20`).

---

## Summary table

API calls = distinct method + `/api` path made by the page and its nested client components. Shell calls (`GET /api/activity`, `GET /api/runs?finished=`, the HealthList POSTs) are excluded.

| url | file | screen | MVP/later | API calls |
|---|---|---|---|---|
| `/` | `src/app/(app)/page.tsx` | outside menu (redirect to Workflow) | MVP | 0 |
| `/[slug]` (coverage, build, project-dashboard typed) | `src/app/(app)/[slug]/page.tsx` | placeholder: Legacy coverage / Build | MVP (coverage) | 0 |
| `/start-here` | `src/app/(app)/start-here/page.tsx` | Workflow · Overview | MVP | 8 |
| `/status` | `src/app/(app)/status/page.tsx` | Status report · Overview | MVP | 3 |
| `/my-work` | `src/app/(app)/my-work/page.tsx` | My work · Overview | MVP | 4 |
| `/settings` | `src/app/(app)/settings/page.tsx` | Setup & settings · Starting | MVP | 7 |
| `/team` | `src/app/(app)/team/page.tsx` | Team & sharing · Starting | MVP | 1 |
| `/projects` | `src/app/(app)/projects/page.tsx` | Projects · Starting | later | 2 |
| `/menu-groups` | `src/app/(app)/menu-groups/page.tsx` | Menu groups & scope · Processing | MVP | 10 |
| `/menu-groups/[id]` | `src/app/(app)/menu-groups/[id]/page.tsx` | detail of Menu groups | MVP | 0 |
| `/renewal-start` | `src/app/(app)/renewal-start/page.tsx` | 12 start questions · Processing | MVP | 1 + [open NextStep] |
| `/legacy-analysis-results` | `src/app/(app)/legacy-analysis-results/page.tsx` | Routes & call chains · Processing | MVP | 2 |
| `/security-compliance-audit` | `src/app/(app)/security-compliance-audit/page.tsx` | Risks & security · Processing | MVP | 5 |
| `/unknowns-and-decisions` | `src/app/(app)/unknowns-and-decisions/page.tsx` | Owner decisions · Processing | MVP | 0 |
| `/unknowns-and-decisions/[id]` | `src/app/(app)/unknowns-and-decisions/[id]/page.tsx` | detail of Owner decisions | MVP | 8 |
| `/business-jobs-explorer` | `src/app/(app)/business-jobs-explorer/page.tsx` | Epics & jobs · Processing | MVP | 2 |
| `/business-jobs-explorer/[id]` | `src/app/(app)/business-jobs-explorer/[id]/page.tsx` | detail of Epics & jobs | MVP | 17 |
| `/screens` | `src/app/(app)/screens/page.tsx` | Screen designs · Processing | MVP | 1 (+ server side effect) |
| `/screens/flow` | `src/app/(app)/screens/flow/page.tsx` | detail of Screen designs | MVP | 2 |
| `/screens/prototype` | `src/app/(app)/screens/prototype/page.tsx` | detail of Screen designs | MVP | 2 (GET has view variants) |
| `/screens/style` | `src/app/(app)/screens/style/page.tsx` | detail of Screen designs | MVP | 4 |
| `/screens/view` | `src/app/(app)/screens/view/page.tsx` | detail of Screen designs | MVP | 6 |
| `/contracts` | `src/app/(app)/contracts/page.tsx` | API contracts · Processing | MVP | 2 |
| `/contracts/[group]` | `src/app/(app)/contracts/[group]/page.tsx` | detail of API contracts | MVP | 5 |
| `/design` | `src/app/(app)/design/page.tsx` | Stack & plans · Processing | MVP | 4 |
| `/target-architecture-draft` | `src/app/(app)/target-architecture-draft/page.tsx` | Target architecture · Processing | MVP | 2 |
| `/gates` | `src/app/(app)/gates/page.tsx` | Gates & signatures · Processing | MVP | 8 |
| `/harness` | `src/app/(app)/harness/page.tsx` | Standard check · Final | MVP | 2 |
| `/console` | `src/app/(app)/console/page.tsx` | Agent console · Agents & runs | MVP | 8 |
| `/runs` | `src/app/(app)/runs/page.tsx` | Runs monitor · Agents & runs | MVP | 3 |
| `/runs/[id]` | `src/app/(app)/runs/[id]/page.tsx` | detail of Runs monitor | MVP | 6 |
| `/setup` | `src/app/setup/page.tsx` | Setup page (outside shell) | MVP | 7 |
| `/parity` | `src/app/(app)/parity/page.tsx` | Parity · Processing | later | 5 |
| `/delivery` | `src/app/(app)/delivery/page.tsx` | Delivery & proof · Final | later | 2 |
| `/ci-cd-pipelines` | `src/app/(app)/ci-cd-pipelines/page.tsx` | Quality gates · Final | later | 1 + [open GateSteps] |
| `/ship-quality-report` | `src/app/(app)/ship-quality-report/page.tsx` | Ship readiness & release · Final | later | 2 |
| `/schedule` | `src/app/(app)/schedule/page.tsx` | Schedule · Agents & runs | later | 1 |

Totals: 37 pages. 31 MVP (including `/`, `[slug]` and the detail pages) and 6 later (projects, parity, delivery, ci-cd-pipelines, ship-quality-report, schedule). The nav slug `build` has no page and falls to `[slug]`.

## Open items
1. `[open]` `src/components/build/` is absent from the baseline copy. `NextStep` (imported at `renewal-start/page.tsx:6`) and `GateSteps` (`ci-cd-pipelines/page.tsx:2`) cannot be read, so the renewal-start and ci-cd-pipelines pages would not compile as copied.
2. `[open]` The MVP screen "Legacy coverage" (`/coverage`) is only the `[slug]` placeholder in the baseline. There is no page, view or API route for it; the data function `@lrep/lib/coverage.mjs` exists server-side.
3. `[open]` Some MVP screens call later routes:
   - `/api/preview` from `/menu-groups` (ScreenPreview) and `/business-jobs-explorer/[id]` (ComparePopup)
   - `/api/pieces` and `/api/pieces/accept` from `/gates` (PiecesPanel)
4. `[open]` `/screens` has a server-side side effect on a plain GET: `resumeScreenQueue` starts agent runs when agents are enabled (`screens/page.tsx:30`).
5. `[open]` `/console` spawns `claude --version` on every render (`console/page.tsx:15`).
6. `[open]` The demo-mode nav slugs in `src/lib/data/dashboard.mock.json` that would resolve through `[slug]` are not enumerated.

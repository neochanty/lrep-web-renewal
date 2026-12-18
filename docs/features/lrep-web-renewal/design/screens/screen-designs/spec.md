# Screen designs — screen spec

> **Slug**: `screen-designs` · **REQ-IDs**: REQ-F-SCREEN-001
> **URL**: `/screens` (list, optional `?group=`), `/screens/view?path=` (one screen), `/screens/style` (step 1, style and samples), `/screens/flow` (flow map), `/screens/prototype` (common design and mockup prototype)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `not-confirmed`, `no-workspace`, `loading`, `error`, `view`, `view-no-design`, `view-error`, `style`, `flow`, `prototype`)

## 1. Purpose and persona

- **Purpose**: show every renewed screen before anything is built. The agent draws each design from what the legacy screen shows, people look at it, ask for changes in chat, and accept it; G2 needs every screen in scope accepted. The page says so: "See every renewed screen before it is built: the agent draws it from the legacy screen, you ask for changes and accept it. The Design sign-off (G2) needs every screen in scope accepted." (`src/app/(app)/screens/page.tsx:39`; doc comment `:22-25`).
- **Persona**: the Team Lead / Tech Lead / Architect who settles the style and accepts designs (`src/components/screens/ModernStyleButton.tsx:8`), the PM and users who click through the prototype (`src/components/screens/PrototypeWorkbench.tsx:20-23`), and developers who confirm which screen each menu entry opens (`PrototypeWorkbench.tsx:22`). Agents draw; a person accepts (the accept actions record the person's name, `src/components/screens/BulkScreenActions.tsx:29`; `src/components/screens/StyleStudio.tsx:62`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Design** (part label shows `Design · done/total`); this item opens the part | `workspace-adapter.ts:160-163,185` |
| Label · order | **Screen designs**, 8th item of Processing (after Legacy coverage, before API contracts); first item of the Design part | `workspace-adapter.ts:178-191` |
| Icon | `web`; no adornment | `workspace-adapter.ts:185` |
| href | `/screens` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Active state on sub-routes | the item stays active on `/screens/view`, `/screens/style`, `/screens/flow`, `/screens/prototype` (`pathname.startsWith(href + '/')`) | `src/components/shell/Sidebar.tsx:80` |
| Other entries | LiveChips of a queued screen link to `/screens/view?path=` | `src/components/activity/LiveChips.tsx:28` |

## 3. Route and data loading

All five pages are MVP (legacy-analysis §8, `8-pages.md` rows `/screens`, `/screens/flow`, `/screens/prototype`, `/screens/style`, `/screens/view`). None is out of scope. The only later dependency is the preview settings that give `legacyUrl` (§7.9).

### 3.1 List — `src/app/(app)/screens/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:18); `<title>` "Screen designs · LREP" (:19; template `src/app/layout.tsx:9-12`).
- `pageState()` (:27); `null` → `<NoWorkspace />` (:28).
- **Side effect on GET**: when `agentsEnabled()`, `resumeScreenQueue(p.ws)` starts waiting screen runs; its `waiting` and `error` are shown by BulkScreenActions (:29-30, :50; `src/lib/server/screen-queue.ts:102-106`).
- Data: `screensList(p.ws)` (:31; `src/lib/server/screens.ts:34-58`: groups with screens, counts, total, scoped, confirmed, signedBefore, drawing, waiting); `groupProgress(p.ws)` when confirmed (:33; `screen-queue.ts:109-113`); `styleState(p.ws)` (:42; `lrep/lib/stylekit.mjs:57-63`); `screenStyle(p.ws, kit/templates)` (:52; `lrep/lib/screens.mjs:645-655`); `parallelScreenRuns()` (:79; `screen-queue.ts:13`).
- searchParams `group` filters the groups shown (:26,32,34). No redirect.

### 3.2 One screen — `src/app/(app)/screens/view/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:10); title "Screen design" (:11).
- `pageState()` (:15); `null` → `<NoWorkspace />` (:16). searchParams `path` (:14,17).
- `screenWork(p.ws, path)` (:19; `src/lib/server/screens.ts:76-100`); a thrown error is shown as a card with the message and "← Screen designs" (:19-25; messages `screens.ts:81`). No `notFound()`.
- `ScreenWorkbench` keyed by `work.path` with `agentsEnabled()` and `screensList(p.ws).groups` as `nav` (:26-27).

### 3.3 Style & samples — `src/app/(app)/screens/style/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:8); title "Style & samples" (:9). `pageState()` → NoWorkspace (:12-13). `styleView(p.ws)` (:19; `src/lib/server/stylekit.ts:12-32`).

### 3.4 Flow map — `src/app/(app)/screens/flow/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:7); title "Flow map" (:8). `pageState()` → NoWorkspace (:12-13). `{ ...flowView(p.ws), asis: asIsFlows(p.ws) }` (:14; `lrep/lib/flows.mjs`).

### 3.5 Mockup prototype — `src/app/(app)/screens/prototype/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:8); title "Mockup prototype" (:9). `pageState()` → NoWorkspace (:13-14). `menuLinks`, `commonDesign`, `designGroups` without the foundation group (:15-18).

## 4. Elements

### 4.1 List page (`screens/page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Design" | static | `page.tsx:37` |
| H1 "Screen designs" | static | `:38` |
| Link "Flow map: link screens →" (brand) → `/screens/flow` | only when groups are confirmed | `:38` |
| Link "Common design & mockup prototype →" (outline) → `/screens/prototype` | confirmed | `:38` |
| Intro | text of §1 | `:39` |
| Card "Confirm the menu groups and choose the renewal scope first; each screen of the groups in scope gets its design here." + link "Menu groups →" `/menu-groups` | not confirmed (the empty state) | `:40` |
| Warning card "G2 was signed before LREP had screen designs, so this renewal builds its screens from the Epics. Designs are optional here; …" | `signedBefore` | `:41`; `screens.ts:57` |
| **Step 1 card** (`data-testid="style-step"`, left border success/warning) | confirmed; see below | `:42-51` |
| **Modern style card** (left border info) | confirmed, `modernAvailable` and style ≠ `none`; see below | `:52-57` |
| Counts line: "n/total accepted" · "n drawing now" (when > 0) · "n waiting" (when > 0) · "n to review" · "n changed after acceptance" · "n without a design" | confirmed; dots are `aria-hidden` | `:59-66` |
| "Only the menu groups in the renewal scope (scope)." with link `/menu-groups` | `scoped` | `:67` |
| Link "Show every group" → `/screens` | `?group=` is set | `:68` |
| AutoRefresh every 5 s (server refresh) | `drawing + waiting > 0` | `:60`; `src/components/common/AutoRefresh.tsx:7-13` |
| Group sections (one `section` per group, `aria-labelledby`) | confirmed | `:70-103` |

**Step 1 card** (`:42-51`):

| Element | Shown when | Source |
|---|---|---|
| Title "Step 1 · Style & sample pages" + "— accepted by {by} on {at}" (success) / "— changed, accept again" / "— not done" (warning) | always | `:45` |
| Text: accepted → "Every screen is drawn from the accepted sample of its page type (public, system, common layout, popup, general, list)."; else "Before drawing screens: choose the style and accept six sample pages (…). The agent draws no screen until then." | — | `:46` |
| Link "Change the style →" (outline, accepted) or "Choose the style →" (brand) → `/screens/style` | — | `:48` |
| Note "A style change shows on every design at once and accepted designs stay accepted. To also move every design to the samples' layout, redraw them all in one go, then accept them all." | — | `:49` |
| **BulkScreenActions** | §4.2 | `:50` |

**BulkScreenActions** (`src/components/screens/BulkScreenActions.tsx`):

| Control | Shown when / behaviour | Source |
|---|---|---|
| **Redraw all n screens from the samples** (secondary, `smart_toy`; title "One agent run per screen, a few at a time; …") | samples accepted and some screen has a design; `window.confirm("Redraw all n screens from the accepted sample pages? …")` → POST `redraw-all`; message "Redrawing: n started, n waiting. The page updates as they finish." | `:21-26` |
| **Accept all n that pass the check** (primary, `done_all`) | `draft + changed > 0`; confirm "Accept every design waiting for acceptance (n) whose check passes? Your name is recorded on each; …" → POST `accept-all`; message "Accepted n. Not accepted (n): path — why; …" (first 5) | `:27-32` |
| Queue line "n screen(s) waiting to start (a few at a time)" or "— not started: {error}" + **Start now** (ghost, POST `pump`) + **Stop the waiting ones** (ghost, confirm, POST `clear-all`) | `queued > 0` (from `resumeScreenQueue`) | `:33-39` |
| Message (secondary text) / error `role="alert"` | after a call | `:40-41` |
| All buttons disabled while busy; `router.refresh()` after success | — | `:15-17` |

**Modern style card** (`:52-57`): text "The designs use LREP's first, plain shared style / the team's own shared style. LREP has a modern style (cards, filter panels, chips, icons, empty states) and screen patterns the agent builds from." (`:54`), note (`:55`), **ModernStyleButton** (`:56`): **Use the modern style** (primary compact, `web`) → inline **Switch every design now** (primary) + **Cancel** (ghost) → POST `use-modern-style`; result "Done. The style before is kept as {kept}. n accepted design(s) to accept again." `role="status"` (success) or error `role="alert"` (`ModernStyleButton.tsx:16-24`).

**Group section** (`:74-100`):

| Field / control | Shown when | Source |
|---|---|---|
| Icon `web` + H2 group title | always | `:76-77` |
| Mono line "{id} · {epic} · n screen(s)" | always | `:78` |
| **DesignGroupButton** (right) | some screen of the group has no design | `:79` |
| Text "This group has no screens (server routes only)." | group has 0 screens | `:81` |
| Screen row = link to `/screens/view?path=` (`prefetch={false}`): path (mono), design file (mono, muted), state badge, "by {acceptedBy} · {acceptedAt}" when accepted, chevron | per screen | `:84-95` |
| Badge: work `drawing` → "drawing…" / "changing…" (info solid); `waiting` → "waiting to be drawn" / "waiting to be redrawn" (info); else design state: "no design" (neutral), "to review" (warning), "changed — accept again" (warning), "accepted" (success) | — | `:89-91`; `src/components/screens/state.ts:2-7` |

**DesignGroupButton** (`src/components/screens/DesignGroupButton.tsx`): "n drawing now · n waiting" while active (`:29`); **Design n screen(s) with agent** (secondary compact, `smart_toy`; title "One agent run per screen, {parallel} at a time; each may write only its own design"; "Starting…" while busy) → POST `design-group` (`:30-35`); **Stop the waiting ones** (ghost) → POST `clear-queue` when queued (`:36`); error `role="alert"` (`:38`); refresh after success (`:20`).

### 4.2 One screen — ScreenWorkbench (`src/components/screens/ScreenWorkbench.tsx`)

Header (`:118-126`):

| Element | Source |
|---|---|
| Breadcrumb nav "Screen designs / {group title}" (group link → `/screens?group={id}`) | `:118` |
| H1 = screen path (mono) + design-state badge | `:120-121` |
| "accepted / last accepted by {name} on {date} — {note}" | `:122` |
| Design file (mono, muted) | `:123` |
| Link "Link it on the Flow map →" | accepted only, `:124` |
| **ScreenStepper**: Previous / "i / n" / Next links (disabled look at the ends), Alt+← / Alt+→ outside inputs | `:125`; `src/components/screens/ScreenNavigator.tsx:21-45` |

Screen column (`:130-174`); two columns from 1180 px (`minmax(0,1fr) 24rem`), one below (`:128`):

| Element | Behaviour | Source |
|---|---|---|
| Toggle group "Show": **New design** / **Legacy screen** (disabled for the `_foundation` group, title explains) / **Built vs design** (disabled until comparison shots exist) — `aria-pressed` | — | `:132-136` |
| Toggle group "Device width": Desktop 1280 / Tablet 768 / Mobile 390 | the frame is drawn at that width and scaled to fit (ResizeObserver) | `:18,137-139,85-92` |
| "Showing the version of {date}" + **Back to current** (link) | a kept version is shown | `:140` |
| **Show notes / Hide notes** (title "The designer's evidence and notes (file:line, defaults, questions): hidden on the screen itself") | design shown and exists; posts `{lrep:'notes'}` to the frame | `:141` |
| "Open in new tab" (design) / "Open legacy in new tab" (legacy) | — | `:142-143` |
| Frame: sandboxed iframe (`allow-scripts` for the design; legacy: none, or `allow-scripts allow-forms allow-same-origin` when an external legacy URL is set), 820 px high scaled | design or legacy | `:164-170` |
| Built vs design: two figures "Accepted design" / "Built: {url}" with screenshots (link to full size) | `show === 'built'` | `:146-155` |
| Empty frame: "No design yet. The agent reads the legacy screen (n elements to show, listed under Mapping) and draws it with the shared style." + **Draw this screen with the agent** (primary, `smart_toy`) + "Agent runs are off: turn them on in Settings." | no design | `:156-162` |
| Hint "Click an element in the design to name it in your change request. Mockup only: no real data, nothing is saved." | design exists | `:173` |
| Clicking a marked element in the frame names it in the chat (`[id "text"]`) and opens "Ask for changes" | `postMessage {lrep:'picked'}` | `:69-79` |

Side column (`:177-265`):

| Element | Behaviour | Source |
|---|---|---|
| Summary card: "n/m legacy elements shown · n dropped · n new" or "No design yet"; status line "Draw it first." / "n problem(s) to fix before it can be accepted" (danger) / "Accepted as it is now." / "Review it: answer what changed, then accept (panel Review)." / "Ready: accept it in Review, step 3."; **Go to Review** (secondary) | — | `:178-186` |
| Panel buttons (group "Panel", `aria-pressed`): **Review** (✓ when mapping ready), **Ask for changes**, **Check** (+ error count), **Versions n**, **Built screen** (✕ when failing). Default panel: Review when a design exists and is not accepted, else Ask for changes | — | `:188-194`, `:27` |
| Error `role="alert"` | API error | `:264` |

**Panel Ask for changes** (`:196-234`): run history (newest first: request text, start time, status coloured and written, "transcript" link → `/runs/{id}`) (`:198-211`); live run box: pulsing dot / result icon, "The agent is working on the design…" / "Done — the design above is updated." / "Run {status}", "Live run" link, last 10 log lines (`:212-221`); labelled textarea "What should change on this screen?" (`:223-226`); **Ask the agent** (primary, `send`; disabled while empty/running/busy/agents off) (`:228`); "Agent runs are off (Settings)." (`:229`); note "The agent changes only this design, keeps every legacy element marked, …" (`:231`). The run is polled every 1.5 s until it ends, then the screen reloads (`:49-66`).

**Panel Review — MappingPanel** (`src/components/screens/MappingPanel.tsx`): no design → "No design yet. Draw it first; …" (`:34`). Otherwise: "Next:" box with the next action (`:47,82`); step 1 "What changed from the legacy screen (n/m answered)" with one row per dropped/new element ("Removed the field "X" · Reason: …", "Added "X" · Because of …"), **OK** / **Not OK** per row; Not OK opens an input "What should it be instead?" (`aria-label="What is wrong"`) + **Save** / **Cancel** (`:50-78,85-96`); "Nothing removed or added: …" or the new-screen text (`:89`); step 2 "Fix what is wrong": missing rows ("Missing the column "X" · On the legacy screen, not in the design."), **Ask the agent to fix (n)** (primary, `smart_toy`), "n problem(s) found by LREP's check: see the Check panel.", "Agent runs are off (Settings)." (`:98-111`); step 3 "Accept the design" → **Accept design** (primary, `how_to_reg`; enabled when steps 1–2 are done) or "Accepted." (`:113-120`); disclosure "n elements kept as on the legacy screen (no answer needed; click one to see it on the design)" (`:123-128`); "n Not OK blocks the acceptance until the agent fixes it or you undo it." (`:129`). Clicking a shown row highlights the element in the frame (`:54`; `ScreenWorkbench.tsx:82,237`). Step numbers show ✓ / number with colour **and** text.

**Panel Check** (`:239-246`): success line "Every legacy element is shown or dropped with a reason; everything new names its REQ-ID or decision; nothing loads from the network.", error lines (danger, `error` icon), warnings (`info` icon), "New on this screen: …".

**Panel Versions** (`:248-262`): "No earlier versions. Each change the agent makes keeps the design before it here." or rows: date, **View / Showing** (ghost, `aria-pressed`), **Restore** (secondary, `history`) → POST `restore`.

**Panel Built screen — BuiltPanel** (`src/components/screens/BuiltPanel.tsx`): not accepted → "Accept the design first: the built screen is compared with the accepted design." (`:34`). Otherwise: state badge (8 states, e.g. "not compared", "matches the design", "differs from the design") (`:8-17,40`); "n/m elements · date · by" (`:41`); warning "The frontend does not mark every element of this design yet (data-lrep-el): build it first, then compare." (`:43`); definition list **New app** / **Screen** with "not found" and how it was found (`:46-51`); on **Change**: labelled inputs "Where the new app runs" and "This screen's route" (`:52-59`); **Compare with the design** (primary, `difference`; "Comparing…"), **Sign in for comparisons** (secondary, `person`), **Change / Use what LREP found** (link) (`:60-64`); sign-in note (`:65`); explanation (`:66`); findings list FAIL/WARN with kind label and element id (`:67-76`); "Kept by …" / "Not compared — …" (`:77-78`); "The app cannot run here…" → labelled textarea "Why can this screen not be compared here?" + **Record with my name** (≥ 10 chars) (`:80-89`); on fail: labelled textarea "Keep these differences" + **Keep with this reason** (≥ 10 chars) (`:90-97`). All post screen-level actions through `act` (`ScreenWorkbench.tsx:94-99`).

**ScreenBrowser** under the workbench (`ScreenNavigator.tsx:54-105`): section "All screens" with H2 and hint "open any screen here; no need to go back to the list" (`:64-67`); filter group **All / To review / No design / Accepted** (`aria-pressed`) (`:47-49,69-71`); input "Find a screen path" (`aria-label="Find a screen"`) (`:72`); tab list "Menu groups" with "title acc/total" per group (`:75-85`); grid of screen links with work and state badges, `aria-current` on the open screen (`:86-100`); "No screen here matches." (`:101`).

### 4.3 Style & samples (`screens/style/page.tsx` + `src/components/screens/StyleStudio.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Screen designs · step 1" (first part links to `/screens`) | static | `style/page.tsx:16` |
| H1 "Style & sample pages" + intro "Settle the look once, before any screen is drawn: …" | static | `:17-18` |
| Status card (left border success/warning): "Samples accepted by {by} on {at}. Screens are drawn from them." / "The style or a sample changed after it was accepted: …" / "1 Choose a style · 2 Apply it and look at the six samples · 3 Accept them. …" | — | `StyleStudio.tsx:53-59` |
| **Apply this style** (primary, `check`; confirm "Apply this style to every screen design? …") → POST `apply` | style edited or never chosen | `:60-61` |
| **Accept the six samples** (primary, `check_circle`; confirm "Accept the six sample pages as they look now? … Your name is recorded.") → POST `accept` | applied and not accepted | `:62` |
| Link "Draw the screens →" `/screens` | accepted and not edited | `:63` |
| Error `role="alert"` | — | `:65` |
| H2 "Style": preset buttons (swatch, label, note; selected border) | — | `:72-82` |
| **Brand** colour input (`aria-label="Brand colour"`) + hex code | — | `:84-86` |
| **Corners** Sharp/Soft/Round, **Density** Comfortable/Compact, **Menu** Dark menu/Light menu — radio groups | — | `:14-16,19-25,87-89` |
| **Font** select (Pretendard, Noto Sans KR, Malgun Gothic, System font) | — | `:17,90-91` |
| **Back to the applied style** (ghost) | edited after applying | `:92` |
| Sample pages: tab list per page type ("label n"), note "{what} n of your m screens are of this type.", sandboxed `srcDoc` iframe 40rem high with the base CSS + theme | — | `:96-106` |
| H2 "Your screens by page type" + note; one `<details>` per type: path, group, "guess", select "Page type of {path}" → POST `type`; "None." | — | `:109-132` |

**StyleAssistant** (`src/components/screens/StyleAssistant.tsx`): H2 "Redesign with Claude" + hint (`:39-43`); while a run is going: status box `role="status"` "Claude is redesigning from {reference}: "{request}". The samples change when it finishes (a few minutes)." + "Watch the run →" (`:45-50`), and the page polls the style every 3 s (`:24-28`); otherwise textarea (`aria-label="What should change in the style and the sample pages"`, max 2000) (`:53-56`), "Follow" select of references (`:58-63`), **Redesign with Claude** (primary) → POST `redesign` (`:35,65`), "Agent runs are off: turn them on in Settings." (`:66`), "The samples are accepted: a redesign needs a new acceptance." (`:67`), three example chips that fill the text (`:9,69`); error `role="alert"` (`:72`); last run box: badge "redesigned"/status, request, reference, time, "Open the run", error, disclosure "What Claude says it changed" (`:74-84`); disclosure "Earlier versions (n): restore one if you liked it better" with **Restore** (confirm) → POST `restore` (`:86-99`).

**StyleReferences** (`src/components/screens/StyleReferences.tsx`): H2 "Use a style from outside" + hint (`:87-90`); **Show n reference(s) / Hide** (`:91`); **Add a reference** (`:92`); add form: "Name (optional)", "What to take from it (optional)" (labelled inputs, `:97-102`); "From a folder or file on this machine": path input (`aria-label`), **Browse folders / Close**, **Bring it in** → POST `reference-add {from}` (`:103-109`); FolderPicker (`:110`; §4.6); "Or choose from your computer": **Choose files…** / **Choose a folder…** (file inputs, max 300 files, images ≤ 2 MB) → POST `reference-add {files}` (`:72-83,112-121`); **Cancel** (`:123`); error `role="alert"`, done `role="status"` (`:126-127`); reference list with file list, "n left out", **Redesign from this** (fills the Follow select), **Remove** (confirm) → POST `reference-remove` (`:129-153`); preview: page in a sandboxed iframe "shown without its scripts", image, or text (`:19-37,154-156`).

### 4.4 Flow map (`src/components/screens/FlowMap.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| H1 "Flow map" | — | `:156` |
| Select "Menu group" (groups + "All groups") | the chosen group plus screens linked to/from it | `:157-160`, `:48-52` |
| "n link(s) · n broken" (broken in danger, with text) | — | `:161` |
| **−** / zoom % / **+** (aria-labels "Zoom out", "Zoom in"), **Fit** | zoom 20–200 % | `:163-166` |
| **Auto-match as is (n)** (primary when ready links exist; title explains waiting ones) → POST `asis` | — | `:167-169` |
| Link "Play prototype" → `/screens/prototype` | — | `:170` |
| Help line "Auto-match as is links each button …; Drag a ● to link …; Only accepted designs can be linked." | — | `:173-175` |
| Result line "Added n as-is link(s) · n wait … · n kept …" + **close** | after asis | `:104,176` |
| Error line `role="alert"` + **close** (e.g. "{path}: accept its design first; flows link accepted designs.") | — | `:177`, `:214` |
| Canvas (dotted background; drag to pan, wheel to zoom) with screen frames: title, "popup" tag, state badge (accepted / to accept / changed / no design), path; thumbnail iframe of the design or "No design yet"; hotspot rows ("button" + text + "→ target") each with a ● handle; "No buttons marked: link the whole screen (● above)." | double-click a title opens `/screens/view?path=`; drag a title moves the frame (layout saved) | `:204-252`, `:23` |
| Links: blue curves with arrow; dashed red when broken; dotted for popups; grey dotted = ready as-is suggestions | — | `:187-201` |
| Link popover: "{from} → {to}", "Clicking X opens it (as a popup)", "Linked by {by} on {at}", "As in the legacy: {evidence}", "Broken: …", **Remove link** → POST `unlink`, **Close** | a link is clicked | `:255-267` |
| "No screens in this group." | — | `:268` |

### 4.5 Mockup prototype (`src/components/screens/PrototypeWorkbench.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Breadcrumb "Screen designs / Prototype" | — | `:61` |
| H1 "Mockup prototype" + intro "The accepted designs, used the way the renewed system will be: …" | — | `:62-63` |
| Card H2 "Common design" + badge "accepted by {by} on {at}" / "changed after it was accepted" / "not accepted yet"; text listing the common parts (file, ", not written yet") | — | `:66-71` |
| Labelled input "Note (optional)" (max 300) + **Accept the common design** (primary, `how_to_reg`; disabled while a part is missing) → POST `accept-common` | not accepted | `:72-78` |
| "n/m menu entries open an accepted design"; links "Open full screen" (`/api/prototype?view=html`, new tab) and "Download to send" (`?view=download`) | — | `:83-88` |
| Prototype iframe (sandbox `allow-scripts`) drawn at 1280 px, scaled to fit | — | `:89-92`, `:35-41` |
| Note "The download is one HTML file: …" | — | `:93` |
| Card H2 "Menu → screen" + "n/m confirmed by a developer. …" | — | `:97-101` |
| Entry row: "{group} › {entry}", design badge, "✓ {confirmed by}" / "not confirmed", "{screen} "title" · {how}" ("not linked" in danger), select "Screen opened by {entry}" + **Confirm / Confirmed** → POST `confirm` | entry not on the legacy | `:103-123`; `:17-18` |
| The entry the prototype frame is on is highlighted (`postMessage {proto:'at'}`) | — | `:44-48,107` |
| Empty "No menu entries yet: LREP reads them from the legacy menu (docs/design/menu.json) once there is a piece plan." | — | `:126` |
| Error `role="alert"` | — | `:130` |

### 4.6 FolderPicker (`src/components/setup/FolderPicker.tsx`, inside StyleReferences)
Form: **Up** (`aria-label="Up one folder"`), path input (`aria-label="Folder path"`), **Go** (`:41-46`); breadcrumb nav "Folder path" (`:47-54`); error `role="alert"` (`:55`); current folder + kind badge + **Use this folder** (`:56-65`); sub-folder list (`aria-busy` while loading), "No sub-folders here.", "Only the first 400 folders are shown. Type a path above." (`:66-79`). Loads `GET /api/fs?path=` (`:23,30-34`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (list) | heading and links, step 1 card, modern style card, counts, groups with screens | `screens/page.tsx:35-105` |
| Drawing / waiting (list) | "n drawing now" / "n waiting" counts, info badges on rows, group "n drawing now · n waiting", queue line; refresh every 5 s | `:60-63,89-90`; `DesignGroupButton.tsx:29`; `BulkScreenActions.tsx:33-39` |
| Not confirmed (empty list) | intro + "Confirm the menu groups …" card; no counts or groups | `:40,58` |
| Group filter | only `?group=` group; "Show every group" link | `:34,68` |
| Group without screens | "This group has no screens (server routes only)." | `:81` |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** (all five pages) | `src/components/common/NoWorkspace.tsx:5-14`; `page.tsx:28`, `view/page.tsx:16`, `style/page.tsx:13`, `flow/page.tsx:13`, `prototype/page.tsx:14` |
| View — design | workbench with frame, panels; default panel Review | `ScreenWorkbench.tsx:27,116-269` |
| View — no design | empty frame with **Draw this screen with the agent**; Review panel says "No design yet" | `ScreenWorkbench.tsx:156-162`; `MappingPanel.tsx:34` |
| View — agent running | live run box, textarea disabled, "The agent is fixing it…" | `ScreenWorkbench.tsx:212-221,224`; `MappingPanel.tsx:105` |
| View — agents off | "Agent runs are off …" next to the ask buttons; buttons disabled | `ScreenWorkbench.tsx:160-161,228-229`; `MappingPanel.tsx:107` |
| View — screen not usable | card with the message ("{path} belongs to "…", which is outside the renewal scope: …" / "{path} is not a screen of a confirmed menu group.") + "← Screen designs" | `view/page.tsx:19-25`; `screens.ts:81` |
| Style — redesign running | status box, polling every 3 s | `StyleAssistant.tsx:24-28,45-50` |
| Flow — empty group | "No screens in this group." | `FlowMap.tsx:268` |
| Prototype — no entries | "No menu entries yet: …" | `PrototypeWorkbench.tsx:126` |
| Action error (any page) | red text `role="alert"` near the control | `BulkScreenActions.tsx:41`; `DesignGroupButton.tsx:38`; `ScreenWorkbench.tsx:264`; `StyleStudio.tsx:65`; `FlowMap.tsx:177`; `PrototypeWorkbench.tsx:130` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/screens?path=` | `design.json#screensGet` | `ScreenWorkbench.tsx:45` (reload after a run, accept, restore, compare) | yes |
| POST `/api/screens` | `design.json#screensAction` | `BulkScreenActions.tsx:16` (redraw-all, accept-all, pump, clear-all); `DesignGroupButton.tsx:20` (design-group, clear-queue); `ModernStyleButton.tsx:19` (use-modern-style); `ScreenWorkbench.tsx:96` (ask, accept, map-review, restore; and compare, signin, skip, keep from `BuiltPanel.tsx:61-62,85,94`) | yes; except `pump`, whose x-screen says "none in baseline" though `BulkScreenActions.tsx:36` posts it (Q-SCREEN-SCREEN-DESIGNS-4) |
| GET `/api/runs/{id}?after=n` | `agents-runs.json#runGet` | `ScreenWorkbench.tsx:54` (every 1.5 s while running) | yes |
| GET `/api/screens/render?path=&version=&n=` | `design.json#screenRender` | iframe `ScreenWorkbench.tsx:113,166`, link `:142`; thumbnails `FlowMap.tsx:233` | yes |
| GET `/api/screens/shot?path=&which=&n=` | `design.json#screenShot` | `ScreenWorkbench.tsx:152` | yes |
| GET `/api/legacy/render?path=` | `understand.json#legacyRender` | iframe `ScreenWorkbench.tsx:81,166` (when there is no `legacyUrl`), link `:143` | yes |
| GET `/api/legacy/asset?from=&ref=` | `understand.json#legacyAsset` | loaded by the HTML that `legacyRender` returns, inside that iframe | yes (x-screen names `ScreenWorkbench.tsx:81`) |
| POST `/api/screens/flows` | `design.json#flowsAction` | `FlowMap.tsx:103` (link, unlink, asis), `:119` (layout) | yes |
| GET `/api/screens/style` | `design.json#styleGet` | `StyleAssistant.tsx:26` (every 3 s while a redesign runs) | yes |
| POST `/api/screens/style` | `design.json#styleAction` | `StyleStudio.tsx:46` (apply, accept, type); `StyleAssistant.tsx:32` (redesign, restore); `StyleReferences.tsx:65` (reference-add, reference-remove) | yes |
| GET `/api/screens/reference/{name}/{path}` | `design.json#styleReferenceFile` | `StyleReferences.tsx:12` used at `:25` (fetch text), `:28` (iframe), `:33` (img) | yes |
| GET `/api/fs?path=` | `platform.json#fsList` | `FolderPicker.tsx:23` via `StyleReferences.tsx:110` | yes |
| GET `/api/prototype` (JSON, `?view=html`, `?view=download`) | `design.json#prototypeGet` | `PrototypeWorkbench.tsx:43` (reload), `:85` (open full screen), `:87` (download), `:91` (iframe) | yes |
| POST `/api/prototype` | `design.json#prototypeAction` | `PrototypeWorkbench.tsx:51` (confirm, accept-common) | yes |

Load calls for the SPA (no browser call in the baseline; the legacy renders this data on the server, §7.1):

| Method path | Contract `file#operationId` | Used for | Matches x-screen? |
|---|---|---|---|
| GET `/api/screens` (no `path`) | `design.json#screensGet` | list page (`screensList`) and the workbench `nav` | yes ("without path: none in baseline (server-rendered: screens/page.tsx:31 …; screens/view/page.tsx:27 nav)") |
| GET `/api/screens?path=` | `design.json#screensGet` | first view of `/screens/view` (`screenWork` + `agentsEnabled`, `src/app/api/screens/route.ts:24`); a 404 carries the same message as the card | yes |
| GET `/api/screens/style` | `design.json#styleGet` | first view of `/screens/style`; on the list, the step 1 card (`state`, `accepted`) | yes for the style page; the list page's use is not named (part of Q-SCREEN-SCREEN-DESIGNS-1) |
| GET `/api/views/screens` | `renewal-views.json#viewsScreens` (renewal-only, AMB-010) | list page: modern-style card (`style.style`, `style.modernAvailable`), queue line (`queue.waiting`, read without resuming), DesignGroupButton title (`parallelScreenRuns`) | yes |
| GET `/api/screens/flows` | `design.json#flowsGet` | first view of `/screens/flow` (`flowView` + `asis`) | yes |
| GET `/api/prototype` | `design.json#prototypeGet` | first view of `/screens/prototype` (`links`, `common`, `screens`) | yes |

- **Not an `/api` call**: when the preview settings give a legacy URL, the "Legacy screen" iframe loads the running legacy app at `legacyUrl + path` (`ScreenWorkbench.tsx:81`; `src/lib/server/screens.ts:86-87`). Those settings are written through the **later** `/api/preview` route (Q-MVP-CALLS-LATER); this screen only reads the value inside `screensGet?path=`. No contract is invented.
- No AgentStepButton on these pages, so no `GET /api/runs?latest=1`. Run links (`/runs/{id}`) are navigation.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server components → load calls.** `/screens/view`, `/screens/style`, `/screens/flow` and `/screens/prototype` have a matching GET (§6). The list page has `screensGet` and `styleGet`; the other three items come from `viewsScreens` (`GET /api/views/screens`, renewal-only, AMB-010): the modern-style card data (`screenStyle`: `style`, `modernAvailable`, `screens/page.tsx:52`) — Q-SCREEN-SCREEN-DESIGNS-1; the queue state `{waiting, error}` read **without** resuming (`:30,50`) — Q-SCREEN-SCREEN-DESIGNS-2; `parallelScreenRuns` (`:79`, the DesignGroupButton title) — Q-SCREEN-SCREEN-DESIGNS-3.
2. **Side effect on GET** (`screens/page.tsx:30`, legacy-analysis §8 open item 4): opening the list starts waiting screen runs when agents are on. A React page must not hide a write in a read, and `viewsScreens` is read-only: it returns the queue without starting anything (its `queue.error` is always null). The rebuild keeps the behaviour by posting `{action:'pump'}` (`screensAction`) once when the list mounts and agents are on (`styleGet.agentsOn`), and shows the pump's `waiting`/`error` in the queue line (before the pump answers, or when agents are off, it shows `viewsScreens.queue.waiting`). The user sees the same thing.
3. **`groupProgress`** (`:33`) is derived in the browser from `screensGet`: running = screens of the group with `work === 'drawing'`, queued = screens with `work === 'waiting'` (`screens.ts:40,51`; `screen-queue.ts:109-113` uses the same queue file and run match).
4. **`router.refresh()`** after every action (`BulkScreenActions.tsx:16`, `DesignGroupButton.tsx:20`, `ModernStyleButton.tsx:19`, `StyleStudio.tsx:46`) → re-run the page's load call(s) (query invalidation).
5. **AutoRefresh** (`AutoRefresh.tsx:7-13`, 5 s while `drawing + waiting > 0`) → refetch interval on the list query, same condition.
6. **searchParams** `?group=` (list) and `?path=` (view) → React Router search params, same URLs; the workbench is keyed by `path` so a new screen starts a fresh workbench (`view/page.tsx:26-27`). ScreenStepper's `router.push` (`ScreenNavigator.tsx:30-31`) → `navigate()`.
7. **No `notFound()`** on these pages: the view page's error card (`view/page.tsx:19-25`) is driven by the 404 message of `screensGet?path=` (`src/app/api/screens/route.ts:25`).
8. **force-dynamic** → `Cache-Control: no-store` on every load call; `(app)/loading.tsx` / `error.tsx` → route Suspense fallback and error boundary with the same text and **Try again**.
9. **Iframes stay sandboxed exactly as in the legacy**: design `allow-scripts` with the render route's CSP (legacy-analysis part 7c, row `api/screens/render`); legacy drawing `sandbox=""`; external legacy URL `allow-scripts allow-forms allow-same-origin` (`ScreenWorkbench.tsx:167`); flow thumbnails `sandbox=""` (`FlowMap.tsx:233`); style samples and reference pages `sandbox=""` (`StyleStudio.tsx:105`; `StyleReferences.tsx:28`); prototype `allow-scripts` (`PrototypeWorkbench.tsx:91`). The `postMessage` protocol (`lrep: picked | highlight | notes`, `proto: at`) is part of the iframe contract (`screenRender` description) and stays as is.
10. **`themeCss`** is imported from `lrep/lib/theme.mjs` into the client (`StyleStudio.tsx:8,39`). The SPA needs a front-end copy with the same output (legacy-analysis C.1.5).
11. **`window.confirm`** prompts (BulkScreenActions, StyleStudio, StyleAssistant, StyleReferences) keep the same text; a native confirm is acceptable in the SPA.
12. **FlowMap colours** are literal (`#2563eb`, `#dc2626`, `#94a3b8`, slate/violet classes, `FlowMap.tsx:184-199,219-248`), not tokens. Keep them for the same look.
13. **Polling** stays client-side: run 1.5 s (`ScreenWorkbench.tsx:62`), style 3 s (`StyleAssistant.tsx:25`).

## 8. Accessibility and responsive

- One H1 per view: "Screen designs", the screen path, "Style & sample pages", "Flow map", "Mockup prototype" (`page.tsx:38`; `ScreenWorkbench.tsx:120`; `style/page.tsx:17`; `FlowMap.tsx:156`; `PrototypeWorkbench.tsx:62`). Groups, panels and cards use H2.
- Breadcrumbs are `<nav aria-label="Breadcrumb">` (`ScreenWorkbench.tsx:118`; `PrototypeWorkbench.tsx:61`). Toggle groups use `role="group"` + `aria-pressed` (`ScreenWorkbench.tsx:132,137,188`; `ScreenNavigator.tsx:69`); Seg controls are radio groups (`StyleStudio.tsx:21-22`).
- Status is never colour-only: design states, run status, step numbers (✓ or digit), broken links ("n broken", "Broken: …") all carry text.
- Errors use `role="alert"`; results `role="status"` (`ModernStyleButton.tsx:24`; `StyleReferences.tsx:127`; `StyleAssistant.tsx:46`).
- **Fixes in the rebuild (no visual change)**: (a) the ScreenStepper wrapper has `aria-label="Other screens"` on a plain `div` (`ScreenNavigator.tsx:39`), which screen readers ignore: give it `role="group"`. (b) The ScreenBrowser tab list (`ScreenNavigator.tsx:75-85`) has `role="tab"` without a tab panel or arrow keys: add `aria-controls` on each tab and `role="tabpanel"` on the grid, and arrow-key movement; same for the sample tabs (`StyleStudio.tsx:97-105`). (c) The StyleAssistant line "The samples are accepted: …" uses `text-warning` (`StyleAssistant.tsx:67`), which is a fill colour; use `text-warning-text` for 4.5:1. (d) BuiltPanel inputs are labelled by wrapping labels (`BuiltPanel.tsx:54-57`), fine. The mock applies (a)–(c).
- **Noted, not changed (for skill 05)**: linking on the Flow map is pointer-only (drag a ●, `FlowMap.tsx:213-215`); there is no keyboard way to create a link (WCAG 2.1.1). The popover's **Remove link** is keyboard-reachable only after a pointer click. A keyboard alternative would be a behaviour addition and needs a PM decision.
- Contrast: tokens (text-muted #5f6170 is ≥ 4.5:1 on every surface per `design/tokens.json` note).
- **1280**: list max-w-6xl; workbench two columns from 1180 px (`ScreenWorkbench.tsx:128`), prototype two columns from 1280 px (`PrototypeWorkbench.tsx:81`), style grid `18rem 1fr` from `lg` (`StyleStudio.tsx:70`). **768**: one column; frames scale to the column (ResizeObserver, `ScreenWorkbench.tsx:86-92`; `PrototypeWorkbench.tsx:35-41`). **375**: rows wrap (`flex-wrap`); the legacy `min-w-[14rem]` path span (`page.tsx:87`), `min-w-[16rem]` blocks (`page.tsx:44`; `StyleStudio.tsx:55`; `PrototypeWorkbench.tsx:74`) and `min-w-[18rem]` path input (`StyleReferences.tsx:106`) fit in 343 px except the last; the mock uses `min-w-0 md:min-w-[18rem]` there (the preset has no `sm` breakpoint, `design/tailwind.preset.cjs:4-9`). Buttons are `whitespace-nowrap` in the legacy (`src/components/ui/Button.tsx:33`); long labels ("Redraw all 42 screens from the samples") would overflow 375 px, so the mock lets button text wrap below `md` (`whitespace-normal md:whitespace-nowrap`, auto height). The Flow map canvas is `overflow-hidden` and fills the viewport height (`FlowMap.tsx:154,179`), so it never scrolls the page sideways.

## 9. Gaps and open questions

- **Q-SCREEN-SCREEN-DESIGNS-1 (new) — no read operation for the list page's style cards.** The modern-style card needs `screenStyle(ws, kit/templates)` → `{style, modernAvailable}` (`src/app/(app)/screens/page.tsx:52`; `lrep/lib/screens.mjs:645-655`); no contract operation returns it. The step 1 card's `styleState` (`page.tsx:42`) is inside `styleGet` (`src/lib/server/stylekit.ts:22`), but that response also carries the base CSS and six sample pages, which the list does not need, and its x-screen does not name the list page. Same options as Q-SCREEN-LOAD (A/B/C). — **Answered (AMB-010, 2026-12-17)**: `viewsScreens` (`GET /api/views/screens`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-SCREEN-DESIGNS-2 (new) — queue resume on page load.** The list page starts waiting screen runs on every server render when agents are on, and shows the remaining queue and its error (`page.tsx:29-30,50`; `screen-queue.ts:102-106`; legacy-analysis §8 open item 4). No read operation returns `{waiting, error}`; only POST `/api/screens {action:'pump'}` does (`screensAction`, whose x-screen says pump has no baseline caller). Options: (A) the SPA posts `pump` on mount (keeps the behaviour, §7.2); (B) a read operation returns the queue without starting runs, and runs start only from **Start now** (a visible behaviour change, PM decision). Until answered, the spec uses (A). — **Answered (AMB-010, 2026-12-17)**: `viewsScreens` (`GET /api/views/screens`) in `design/contracts/renewal-views.json`. It reads `{waiting, error}` without resuming; the resume stays with POST `pump` on mount (option A above), as the operation's `x-open-question` records.
- **Q-SCREEN-SCREEN-DESIGNS-3 (new, minor) — parallel run count.** `parallelScreenRuns()` (env `LREP_PARALLEL_SCREEN_RUNS`, 1–10, default 3; `screen-queue.ts:13`) appears in the DesignGroupButton title "One agent run per screen, {n} at a time" (`page.tsx:79`; `DesignGroupButton.tsx:32`). No operation returns it. — **Answered (AMB-010, 2026-12-17)**: `viewsScreens` (`GET /api/views/screens`, field `parallelScreenRuns`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-SCREEN-DESIGNS-4 (new, minor, x-screen) — `pump` has a baseline caller.** `screensAction`'s x-screen says "pump: none in baseline", but **Start now** posts `{action:'pump'}` (`BulkScreenActions.tsx:36`). Add it to x-screen; the operation is correct. Belongs with Q-SCREEN-XSCREEN.
- **Q-MVP-CALLS-LATER** (existing): the external legacy URL for the "Legacy screen" view comes from the later preview settings (§6); this screen adds no `/api/preview` call.
- **Flow map keyboard access** (§8): noted for skill 05 and the PM; no change made.

# G2 design gate — record (SIGNED 2026-12-18)

> **Gate**: G2 Design — "ADR-001, ADR-002 (security), DEV-PLAN, TEST-PLAN, the API contracts and the accepted screen designs; added in PROPOSAL v1.1: the legacy-vs-contract check table with 0 differences for all 65 MVP routes, and the legacy baseline" (PROJECT-PROPOSAL §12 gate mapping; legacy `lrep/lib/signoff.mjs:30`)
> **Signers**: **PM** and **Architect** (samePerson WARN expected: one person holds both roles)
> **Finalised**: 2026-12-17 by the Architect agent, task "Record AMB-013 (migration deferred to 08) and finalise the G2 record for signature". Regenerated earlier the same day by task "Record PM approvals 1–4, apply the fixes, re-run 07, regenerate the G2 record"; first prepared by the QA / Reviewer agent.
> **Re-applied onto `dev`**: 2026-12-18 by the Architect agent (AMB-014). Commits `5ed053b` (approvals 1–4) and `8edf4d8` (this record, final) had stayed on unmerged task branches; their changes were re-applied onto `dev` by file edits, keeping the S1-01/02/05..07 lines `dev` had added since. Every hash below was then **recomputed on `dev`, last**: 74 / 75 equal the 2026-12-17 values; only `docs/requirements/questions-log.md` changed (AMB-014 process note).
> **Status**: **SIGNED 2026-12-18** — PM + Architect (Neo Chanthy), signature given in the planning chat and recorded in §8 (samePerson WARN). Hashes re-checked on `dev` before recording: 75 / 75 match.

## 1. How the hashes bind

Each document below is bound by the SHA-256 of its text with LF line endings, which equals the git blob (same rule as the [G1 record](../../../../gates/G1-2026-12-14.md) and lrep-web `lrep/lib/signoff.mjs:2-3`). **Computed 2026-12-17, last, after every other edit of that task; recomputed 2026-12-18 on `dev`, last, after the AMB-014 re-apply**, with `tr -d '\r' < <file> | sha256sum` for each document (the working tree is CRLF on this Windows checkout). **If any document changes after a signature, that signature no longer counts and G2 must be signed again** (BR-051). Paths are relative to the repository root.

Re-check before signing:

```bash
git show dev:<path> | sha256sum    # must equal the value in the table (the blob is stored with LF;
                                    # a Windows checkout with core.autocrlf=true has CRLF on disk, so hash the blob)
```

> **Binding paths (AMB-013).** The AMB-006 file migration is **deferred to skill 08 (structure migration), after the build** (PM 2026-12-17: "PM picks A"). The paths below — including the flat `docs/design/`, `docs/security/`, `docs/requirements/` and `docs/planning/` paths — are the **binding paths** until 08 runs. When 08 moves these files and fixes their links, their paths and hashes change: 08 then adds a new hash table over the new paths and the same signers re-sign it. The table signed here is not edited. Plan: [MIGRATION-PLAN.md](../../MIGRATION-PLAN.md).

## 2. Design documents (skill 03)

| Document | What | SHA-256 |
|---|---|---|
| `docs/design/adr/ADR-001-tech-stack.md` | ADR-001 target stack | `2bcee4cff4dc68a4f63f256d227aab71e39a4ba56a4c937d5148a8e75ce518c8` |
| `docs/design/adr/ADR-002-security.md` | ADR-002 security (limited team-identity PII) | `99e242e4496ab56d60762cf998668b7ddf596a855828fbb5bbac596693b3d200` |
| `docs/design/DEV-PLAN.md` | Development plan | `34733f915f2d55b455ce906abd4054e6d7c30e6cf6837f4dae230580fbfefccc` |
| `docs/design/TEST-PLAN.md` | Test plan (with the §5.9 attribution line, VS-ATTR-01) | `517570c88f55850ba080057523ba871b4af42b48e40acd55ee7362cd5676edd5` |
| `docs/design/architecture-overview.md` | Architecture overview | `46c6d332f4c3b85612f93c3f0b4456dc14e3738873b505977f5fbb46220670fe` |
| `docs/design/threat-model.md` | Threat model (STRIDE) | `40a8858272b50f749769043d1e96a3fa8e734d4e73a79a0bc2f9bbb3803f08a0` |
| `docs/design/risk-register.md` | Risk register RISK-001..021 | `839fdc6b0630ece7b39c08d1de9e1e3965c9fa27230c8c8a6c7a1ebd93a3178b` |
| `docs/design/sprint-1-tasks.md` | Sprint 1 task list (task 0 = reference refresh + CR-001/CR-002 re-check) | `85cac772bcc13020853f3d0c566fed3a84271f494ea8435083d2f705d30db3c9` |

## 3. API contracts (OpenAPI 3.1) and parity

8 legacy contracts: 65 / 65 MVP route files, 86 / 86 operations; parity 0 missing, 0 extra, 0 differences. Plus the renewal-only `renewal-views.json`: 23 read-only `GET` operations under `/api/views/...` (AMB-010), no legacy route, not counted in the 86 and not a parity difference (parity summary §5).

| Document | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/design/contracts/platform.json` | contract `platform` (8 operations) | `4ed23d17cdadfa6e5b9e3c9d9d9e1d1fd23e6346e626ebd13a60e1e70d9d5950` |
| `docs/features/lrep-web-renewal/design/contracts/starting.json` | contract `starting` (13 operations) | `1d28706a0e01ddc79a456fdfeb22d957f61ac2bee87cdeffa272a67c32aba6a5` |
| `docs/features/lrep-web-renewal/design/contracts/understand.json` | contract `understand` (14 operations) | `7063779c26c9d60f790e36f7fd8d5ca05c1f77e68a72022edd15f204d2596130` |
| `docs/features/lrep-web-renewal/design/contracts/overview.json` | contract `overview` (7 operations) | `cbdb970c132c17d9cfe84254bcd2cb50f28c09be24fe306688a07db70feba97d` |
| `docs/features/lrep-web-renewal/design/contracts/decide-specify.json` | contract `decide-specify` (12 operations) | `9bad2328a8d3d1213b128990ab2a7c7c168cd50e499eb304cc5a70ceb5738060` |
| `docs/features/lrep-web-renewal/design/contracts/design.json` | contract `design` (17 operations) | `2d96e4b619332d18c38f2499ef3b55cc8f3ac2d5dd27bfad4c5f5f9a183dbe3f` |
| `docs/features/lrep-web-renewal/design/contracts/agents-runs.json` | contract `agents-runs` (13 operations) | `10d45352eb795890507c10a623062ad5fae9a14d4dbf27ed4b9970bbbd54b889` |
| `docs/features/lrep-web-renewal/design/contracts/standard-check.json` | contract `standard-check` (2 operations) | `79c1755c4c07ee80645a4b80f52d15e08462205bc1ef1ecc0adcc7767365afd6` |
| `docs/features/lrep-web-renewal/design/contracts/renewal-views.json` | **renewal-only** view contract (23 `GET` operations, AMB-010) | `a22103d19a464b52966ea2bce3b100fcf4c64e9032b7877f7d3050d1cb93f731` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-summary.md` | parity table — combined (65/65, 86/86; §5 renewal-only) | `7d83aadce4d4ddfe4e575f571852f1babdcf101602b0ff0eb423e3ed8c30a6a2` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md` | parity table — W2 (28 route files, 35 ops) | `a893f6fdedd52f7ed1ec0f2f31999a5f8d7e62ae5d4b582ad1f030ac2fc0e7b0` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md` | parity table — W3 (37 route files, 51 ops) | `36b98d57b0ef62a81a4b44b8d20710c93cb5798221f14b9b4f17717bab9a453e` |

## 4. Screen designs (21 MVP screens, after AMB-010 / AMB-011)

**Confirmed 2026-12-17: all 21 show "accepted 2026-12-17 by the PM"** in their spec header and in the screens index — "PM confirms Yes (approval 4 + push choice)" (screens option A); a search of `design/screens/**/spec.md` finds no "pending PM". The hashes below are of the specs and mocks **as accepted**: after the AMB-010 view operations, the AMB-011 "Hidden in MVP" notes, the CR-002 markers and the acceptance lines. **Legacy coverage (12)** is accepted **conditionally on CR-001**: re-checked at sprint 1 task 0, back to pending if the re-check finds a difference (and then G2 must be re-signed for it).

| # | Screen spec | SHA-256 (spec.md) | SHA-256 (mock.html) | Acceptance |
|---|---|---|---|---|
| 1 | `docs/features/lrep-web-renewal/design/screens/workflow/spec.md` | `c77e5e931a0b11dbf873c9812247910587fc861c52f32b5b43f15bb2debb1e9c` | `0901b964d948420443ea1a27353303cfda414c1ad13f0cc0fade0b1941b5f669` | accepted 2026-12-17 (PM) |
| 2 | `docs/features/lrep-web-renewal/design/screens/status-report/spec.md` | `e9df415bb57bd628897c958aee0be023b6b4e18130a3262a1d3a59b979f67ff4` | `0f8b971f34b0a490db977f4ae0b7e08086778f00c7a511975b2738963619f3be` | accepted 2026-12-17 (PM) |
| 3 | `docs/features/lrep-web-renewal/design/screens/my-work/spec.md` | `80ae9d47ea0782d520fd996588dd880bfbf62422e6029893a091f5fe4ba49124` | `a341d5a70044f39bbd1dbf3af1f2f3e7664832b627b8439ffe994071c73e77a3` | accepted 2026-12-17 (PM) |
| 4 | `docs/features/lrep-web-renewal/design/screens/setup-settings/spec.md` | `ff3e7159c267d4d0bcad5c09bfa87c33dd2fa163fd24467d0a9743da250497c7` | `248a66943d8d02b9d1df45b546cf7d8c6096bb6f1fd1a3cc77cf663811a10018` | accepted 2026-12-17 (PM) |
| 5 | `docs/features/lrep-web-renewal/design/screens/team-sharing/spec.md` | `e100b6b6b48f1db77f98dc6b4d7df70dd48aa371841dd724d17137b3a7097966` | `ee0f080a6005cd8af68dc780b533c9d73f9a7f34f354cc7c02e1c1641c130ca1` | accepted 2026-12-17 (PM) |
| 6 | `docs/features/lrep-web-renewal/design/screens/menu-groups-scope/spec.md` | `361552c4604c3bc371da8e68e43eebb66783a088b8a8e543522c59e4485b6d07` | `1f8a906f2633bca0d3d51144413902e5301bd3c582c46588a5c72e8ef22b700e` | accepted 2026-12-17 (PM) |
| 7 | `docs/features/lrep-web-renewal/design/screens/start-questions/spec.md` | `05eaa2c7a4e3dee5315379cfd68ed7f228ef85d3ecbace5d4f1a771097ff8ce7` | `e6dffc6ecddaf8c97aaa6849b9f0a89399ef43aa244e4c1e625c486c24c82c01` | accepted 2026-12-17 (PM); NextStep keeps CR-002 |
| 8 | `docs/features/lrep-web-renewal/design/screens/routes-call-chains/spec.md` | `616a0dabc44aa913cdc7ec9ce5988429d2d910ebcf75cf6081ef0cc6b4f95b6b` | `448f45033362911ca32ccf3f30c9364e7dc36f7877b943700cd210f7145ddf4e` | accepted 2026-12-17 (PM) |
| 9 | `docs/features/lrep-web-renewal/design/screens/risks-security/spec.md` | `323d57800f69b2de99442b28775c82f9c0c91b4605ac382aebbef9be27526b0a` | `179708aa8770d883dcdec7d7c93ffecbc5f4f7afb5d5e29a4ab055023cb67a13` | accepted 2026-12-17 (PM) |
| 10 | `docs/features/lrep-web-renewal/design/screens/owner-decisions/spec.md` | `02b58faac99010cb1061dfadb639ce21375b54d1056c1f74b706391239b75a8b` | `4339f0d71363698052f47527ffa27f66788c8f3549d1e91aace1247f524bcc32` | accepted 2026-12-17 (PM) |
| 11 | `docs/features/lrep-web-renewal/design/screens/epics-jobs/spec.md` | `1fa16ea2b7cde4b38c964c05b85da8cea59340414d2265989dcb61a257a5359a` | `b87fbe06b121edb44dc47ba73fb59109c285bca3d2e502b809f3b2f8641c8b51` | accepted 2026-12-17 (PM) |
| 12 | `docs/features/lrep-web-renewal/design/screens/legacy-coverage/spec.md` | `78a8a0ffefeb037523749cc3990899ec21be088b9afa5d5979ff9b7ce089d68f` | `fc4f6c6b99dfccc07408f9a92f95148e601892d3beaceebaf8be5f48ec985895` | accepted 2026-12-17 (PM), **conditional on CR-001** (re-check at sprint 1 task 0) |
| 13 | `docs/features/lrep-web-renewal/design/screens/screen-designs/spec.md` | `93e55e05636ec5d09898548fa0b333cf6e54be39ff9bf13b9ba7eaf62897c063` | `784ca42ad487841f0b4d9e8b0a49b981b9f7a1fdad5b8a0b2e934e17c3fddab4` | accepted 2026-12-17 (PM) |
| 14 | `docs/features/lrep-web-renewal/design/screens/api-contracts/spec.md` | `feed6d1fd82b54de302b9023e3e5854d79877056e100cd27d4c028713b91ff56` | `08d359380523d6da7d0dde84096ef3af6c947ac8204fe9ee618a9bee6ee1b7cb` | accepted 2026-12-17 (PM) |
| 15 | `docs/features/lrep-web-renewal/design/screens/stack-plans/spec.md` | `e4cd14837fd092a01f4bffa8688ebc1dd91e0fa6a9b232727c1369a2ca6b3006` | `3442bf47f65ee9295218a66e9c3262afb4a42af786a5566368eb024a729e08a5` | accepted 2026-12-17 (PM) |
| 16 | `docs/features/lrep-web-renewal/design/screens/target-architecture/spec.md` | `1a40f90f91f69d21c92c12126676fc1ce983a56ec2a085e6384e3b743905b4b5` | `ad5dcc8c0fdfcce4e337d2ff0df81fc05010cf2c05b859888325aea041671dd4` | accepted 2026-12-17 (PM) |
| 17 | `docs/features/lrep-web-renewal/design/screens/gates-signatures/spec.md` | `ebedf2f835150c421e49a54c0f290345c96a5df08701c3275e534b20c405f156` | `10292d52134953ee863d02d50e4d480e7802c8137cb2e31f81d12f687abf53a6` | accepted 2026-12-17 (PM) |
| 18 | `docs/features/lrep-web-renewal/design/screens/standard-check/spec.md` | `46ffe9bf08a651a177ad1049c8a0ab306ce9ecf7162b16d61f65868ad550c205` | `44afc9692a6791cafcadbb8b1f6adeec6cad8651b0c5696056c7eba6bcb27088` | accepted 2026-12-17 (PM) |
| 19 | `docs/features/lrep-web-renewal/design/screens/agent-console/spec.md` | `35d6bf07490e80b62d2f5c60be35ef30a15ad626e2b54632e4ef27e9b7473b1b` | `5bfb508bac482164b338fc633e6e5935aaef17812b26fcbf0c0e834e7eb8da32` | accepted 2026-12-17 (PM) |
| 20 | `docs/features/lrep-web-renewal/design/screens/runs-monitor/spec.md` | `c15cbb1785a281f56e88dd863d4a5a0287f546ee93ce86f0309f8a29385c5dad` | `bfba8361ad232b36464e7cf1479ad4338109128ec6089311e33f6b1c52e48ee8` | accepted 2026-12-17 (PM) |
| 21 | `docs/features/lrep-web-renewal/design/screens/first-run-setup/spec.md` | `1a577c6e8472f88e9b7079064eb022483f7e69808d00d825d7e9b0c51d75513b` | `a12091274bb55a797946179ea0d349b6441ff1233f1269c75d203ae854bcbbe1` | accepted 2026-12-17 (PM) |

Shared mock base and index:

| Document | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/design/screens/README.md` | screen index (21/21 drafted and accepted) | `a6d1660c8b06a72faef717125f996979de479dab05ec5c199bf23d1f41c57d8b` |
| `docs/features/lrep-web-renewal/design/screens/_shared/README.md` | shared mock base | `c90dcc250b625bef4d2f9ae0c74bae9647b621045d73f8df512f4ef2cbbb9f18` |
| `docs/features/lrep-web-renewal/design/screens/_shared/base.css` | shared mock base | `19516baf998545ad919448dfc639c4a60c47c57fb4f27560365dbbdd6afc9ee5` |
| `docs/features/lrep-web-renewal/design/screens/_shared/shell.js` | shared mock base | `30634986d34899914d77e1591356f75fcdeeb71a12f112ff4794a269c02a0b05` |
| `docs/features/lrep-web-renewal/design/screens/_shared/tailwind-config.js` | shared mock base | `520f2c4781a23ce7a516554f7f2c6926daec09223157bc08dab9cb58cdd190f9` |
| `docs/features/lrep-web-renewal/design/screens/_shared/tokens.css` | shared mock base | `ad0c4118f50f0aa87a37f0121086c41315f04009a56443255facd668d3f7cf95` |

## 5. Coverage, baseline, change requests, decisions, standard check

| Item | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/mapping/legacy-coverage.md` | legacy coverage (REQ-F-COV-001): **0 uncovered**; CR-001 open | `e2afd459c714a52f9efc1606b10ce9840183815bc8460ca93e19dca488012128` |
| Legacy baseline (value) | Worklyn reference `lrep-web` `main` @ `5e92767`, 665 files, 77 routes, 37 pages; recomputed 2026-12-17 (first 07 run), identical; state file `legacy_baseline` | `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` |
| `docs/security/EGRESS-20261216-01.md` | S1 exception AMB-009, baseline (§5), CR-001 and **CR-002** with the sprint 1 task 0 condition; §4 lists every original file read before AMB-009; **confirmed by the PM 2026-12-17** | `b84c3e997b81f1c9c93447f617028cf52dfa11b5d65191fd4d54482a819982d9` |
| `docs/requirements/questions-log.md` | AMB-010..012, **AMB-013** (migration deferred to 08), CR-001 / CR-002, the **G2-prep approvals 1–4** table and the **AMB-014** process note (re-applied onto `dev`, 2026-12-18) | `66c0338c8e120e5ff509f68cd49c5e573b8a77c226d5bd61b1fd28d3556fe979` |
| `docs/planning/PROJECT-PROPOSAL.md` | PROPOSAL **v1.1, approved 2026-12-17** (defines the G2 contents, §12) | `57f7d87f7e1db764521ee2af00df57e99f388af11a52fb0df8dfd46c62699711` |
| `docs/features/lrep-web-renewal/mapping/legacy-analysis.md` | legacy analysis (supporting; route index, cross-check, CR-001/CR-002 §10) | `8b809d1380dc59f516bc0b3468c30224fa91606f11cc9a16885e566446ba28d8` |
| `docs/features/lrep-web-renewal/MIGRATION-PLAN.md` | AMB-006 migration plan, **deferred to skill 08 after the build** (AMB-013) | `5a97dab4eb1744d3b7c3892ab12f07af62f34cb3a37d4977fb7a7cc4634a7003` |
| `docs/features/lrep-web-renewal/reviews/standard-validation-20261217-rerun.md` | **current 07 result** (re-run, amended for AMB-013): FAIL 0; WARN 9, **all accepted** (C2, AMB-007, AMB-009, samePerson; VS-STATE, VS-MIG ×4, VS-DRIFT-01 under AMB-013); VS-G1-HASH, VS-ATTR-01 cleared; score 85/100 | `7dfde056fbc319a78f8097f58877f1cc6d4bff558a5123c2b8f9a5c848506da0` |

## 6. Preconditions (checked 2026-12-17; re-checked on `dev` 2026-12-18)

| Condition | Result | Basis |
|---|---|---|
| Every MVP route in a contract | ✅ 65 / 65 route files, 86 / 86 operations | parity summary; coverage §2 |
| Contract ↔ legacy parity | ✅ 0 missing, 0 extra, 0 differences (renewal-only views listed apart) | parity summary §5 |
| Legacy coverage | ✅ 0 uncovered; CR-001 open by decision | coverage §1, §7 |
| Baseline recorded and stable | ✅ hash recomputed 2026-12-17, identical; CR-001 / CR-002 re-check fixed as sprint 1 task 0 | §5; EGRESS §5 |
| CQ3 questions answered | ✅ Q-SCREEN-LOAD (AMB-010), Q-MVP-CALLS-LATER (AMB-011), Q-BASELINE-FILTER (AMB-012) | questions-log |
| AMB-006 structure migration | ✅ **met by deferral** — AMB-013, PM 2026-12-17: "PM picks A". Deferred to skill 08 after the build; the current paths are the binding paths until then (§1) | questions-log AMB-013; MIGRATION-PLAN |
| 07 standard check | ✅ **FAIL 0, no unaccepted WARN** — current report [`standard-validation-20261217-rerun.md`](../standard-validation-20261217-rerun.md) (amended for AMB-013) | §5 |
| PROPOSAL v1.1 approved | ✅ 2026-12-17 — PM: "Approve v1.1, with the line 14 fix" | PROPOSAL approval history |
| G1 still valid | ✅ re-confirmed 2026-12-17 over fresh hashes — PM: "Re-confirm G1"; re-checked 2026-12-17 and again on `dev` 2026-12-18: 16 / 16 still match | G1 record §6 |
| EGRESS-20261216-01 confirmed | ✅ 2026-12-17 — PM: "Confirm, with both fixes" | EGRESS §6, §7 |
| Screen designs accepted | ✅ **21 / 21** 2026-12-17 — PM: "PM confirms Yes (approval 4 + push choice)"; Legacy coverage conditional on CR-001 | §4; screens README |
| Approvals and this record on `dev` | ✅ re-applied 2026-12-18 by file edits (AMB-014); S1-01/02/05..07 were merged into `dev` after the PM's chat signature but before it was on file (recorded, not judged, in AMB-014) | questions-log AMB-014 |

All preconditions are met. **What is left is to record the PM + Architect signature.**

Recommended to the signers before signing (not preconditions; the agent session could not run them): run `validate-standard.js` and `gitleaks dir .` on `dev` (07 re-run, layer 1 and VS-N-01).

## 7. WARN to be accepted at signing

| WARN | Content |
|---|---|
| samePerson | The PM is also the Architect signing G2 (and the InfoSec signer of the egress records) |
| C2 | Agent kit copied into each workspace (§5.3.1 rule 4 exception) |
| AMB-007 | Documents fully in English; coach templates use Korean headings |
| AMB-009 | S1 exception: agents read the unmasked legacy through the Worklyn reference |
| AMB-013: VS-STATE, VS-MIG ×4, VS-DRIFT-01 | Flat documents and the repo-level state file stay until skill 08 runs the structure migration after the build (PM: "PM picks A"). 08 then re-binds G1 §6 and this table over the new paths |

## 8. Signatures (people only — left empty)

| Date | Signer | Role | Decision | Note |
|------|--------|------|----------|------|
| 2026-12-18 | Neo Chanthy | PM | Approved | Signature given in the planning chat, quoted word for word: 'I sign G2 as PM and Architect'. samePerson WARN (one person holds both roles) |
| 2026-12-18 | Neo Chanthy | Architect | Approved | Signature given in the planning chat, quoted word for word: 'I sign G2 as PM and Architect'. samePerson WARN (one person holds both roles) |

The signing act is the signer's own commit of this table to `dev`, after re-checking the hashes above. An agent never fills this table. The state file records G2 as `ready`, `approver: null` until then.

---

*Evidence footer (STANDARD §5.9)*: finalised by the task "Record AMB-013 (migration deferred to 08) and finalise the G2 record for signature", 2026-12-17, Architect agent. Re-applied onto `dev` 2026-12-18 by the Architect agent (AMB-014; source commits `5ed053b` and `8edf4d8`); hashes recomputed last on `dev` with `tr -d '\r' < <file> | sha256sum` over all 75 bound files: 74 unchanged since 2026-12-17, `questions-log.md` changed (AMB-014 note); G1 §6 re-checked, 16 / 16 match. Inputs: skill 03 outputs, contracts W2/W3 and renewal-views, screens 1–21 as accepted, `/coach:07-validate-standard` re-run of 2026-12-17 as amended; gate rule STANDARD §4.5 (human approval gates). Not signed, not approved.

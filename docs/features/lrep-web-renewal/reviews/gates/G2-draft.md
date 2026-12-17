# G2 design gate — record (DRAFT, NOT SIGNED)

> **Gate**: G2 Design — "ADR-001, ADR-002 (security), DEV-PLAN, TEST-PLAN, the API contracts and the accepted screen designs; added in PROPOSAL v1.1: the legacy-vs-contract check table with 0 differences for all 65 MVP routes, and the legacy baseline" (PROJECT-PROPOSAL gate mapping; legacy `lrep/lib/signoff.mjs:30`)
> **Signers**: **PM** and **Architect** (samePerson WARN expected: one person holds both roles)
> **Prepared**: 2026-12-17 by the QA / Reviewer agent, task "Close coverage, run 07, prepare the unsigned G2 record"
> **Status**: **READY FOR SIGNATURE — NOT APPROVED.** No agent has signed, accepted or approved anything in this record. The signature table (§8) is empty on purpose.

## 1. How the hashes bind

Each document below is bound by the SHA-256 of its text with LF line endings, as committed (same rule as the [G1 record](../../../../gates/G1-2026-12-14.md) and lrep-web `lrep/lib/signoff.mjs:2-3`). Computed 2026-12-17 with `sha256sum` on the working tree (no CR bytes in any file). **If any document changes after a signature, that signature no longer counts and G2 must be signed again** (BR-051). Paths are relative to the repository root.

Re-check before signing:

```bash
git show dev:<path> | sha256sum    # must equal the value in the table (the blob is stored with LF;
                                    # a Windows checkout with core.autocrlf=true has CRLF on disk, so hash the blob)
```

## 2. Design documents (skill 03)

| Document | What | SHA-256 |
|---|---|---|
| `docs/design/adr/ADR-001-tech-stack.md` | ADR-001 target stack | `d34b7b0cc0ff6280937c6ec3ac77d433004311eb84502f52acb70e4bb8b16624` |
| `docs/design/adr/ADR-002-security.md` | ADR-002 security (limited team-identity PII) | `16829b0e5e5498e80630f5387d6b14806bc8c0993bca68c9fe9ec14a29bf8017` |
| `docs/design/DEV-PLAN.md` | Development plan | `b29c408112866cac7ec2951a7e5b15f919449516cd0435e6bbd971a51db12bde` |
| `docs/design/TEST-PLAN.md` | Test plan | `cadb8610e2eefbea97d091c8faa19791f5be49fa8629fd19477cad2354779740` |
| `docs/design/architecture-overview.md` | Architecture overview | `15a6c6d3177b57f0c0eb3858a6bc5823ab9eb8623b6ba5bff56d468aeb850eff` |
| `docs/design/threat-model.md` | Threat model (STRIDE) | `a2fcd25bceaf5237305d6f885193699814cd34114051d6eb424562a6b06fbe21` |
| `docs/design/risk-register.md` | Risk register | `4360b4364d2d67bae4e6b08a0f1b49806ddefc3c789685a313369d12dfa38a37` |
| `docs/design/sprint-1-tasks.md` | Sprint 1 task list | `9b7ef2fad43529a1a2e89b8fee58e56db49f079d345c5b12a4d41e7ec8c6a9cb` |

## 3. API contracts (OpenAPI 3.1) and parity

8 contracts, 65 / 65 MVP route files, 86 / 86 operations; parity 0 missing, 0 extra, 0 differences.

| Document | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/design/contracts/platform.json` | contract `platform` (8 operations) | `66845d1cc9bcf19007303ac02f45989bc3f538adec938dda6068dd7861318283` |
| `docs/features/lrep-web-renewal/design/contracts/starting.json` | contract `starting` (13 operations) | `895e19be473adec32ca36fb17ed41b9334f9ce81294e1eec6016390c187c4f8f` |
| `docs/features/lrep-web-renewal/design/contracts/understand.json` | contract `understand` (14 operations) | `7063779c26c9d60f790e36f7fd8d5ca05c1f77e68a72022edd15f204d2596130` |
| `docs/features/lrep-web-renewal/design/contracts/overview.json` | contract `overview` (7 operations) | `1cab2e371c619124fda83d962bf78f576567ab89eed0b99ad853ab007d0ad7d3` |
| `docs/features/lrep-web-renewal/design/contracts/decide-specify.json` | contract `decide-specify` (12 operations) | `948df5cacd3be1919cb66b0521671a0322cdf87d7a87c15469fb3f8c2fb1d2c3` |
| `docs/features/lrep-web-renewal/design/contracts/design.json` | contract `design` (17 operations) | `f16fcd70e903646fed68f1dde6cebb880568d4ed4c062540a281861ee8dd95a6` |
| `docs/features/lrep-web-renewal/design/contracts/agents-runs.json` | contract `agents-runs` (13 operations) | `bc1c37affae070fce17dab6d0407341f38577c60d7776ae845496ed0311fb9f9` |
| `docs/features/lrep-web-renewal/design/contracts/standard-check.json` | contract `standard-check` (2 operations) | `79c1755c4c07ee80645a4b80f52d15e08462205bc1ef1ecc0adcc7767365afd6` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-summary.md` | parity table — combined (65/65, 86/86) | `a734667bb8a001c3756b0a8253694de72dd73a00e35dd45ac9570b2992f30f2b` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md` | parity table — W2 (28 route files, 35 ops) | `a893f6fdedd52f7ed1ec0f2f31999a5f8d7e62ae5d4b582ad1f030ac2fc0e7b0` |
| `docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md` | parity table — W3 (37 route files, 51 ops) | `36b98d57b0ef62a81a4b44b8d20710c93cb5798221f14b9b4f17717bab9a453e` |

## 4. Screen designs (21 MVP screens)

Every screen: **acceptance pending PM**. G2 approves "the accepted screen designs", so all 21 must be accepted by the PM before signing; **Legacy coverage (12) only after the CR-001 re-check**.

| # | Screen spec | SHA-256 (spec.md) | SHA-256 (mock.html) | Acceptance |
|---|---|---|---|---|
| 1 | `docs/features/lrep-web-renewal/design/screens/workflow/spec.md` | `9335ef5359a99028aae01cab1631f42c24cb1f886990ff4b45a40265f89e9d37` | `0901b964d948420443ea1a27353303cfda414c1ad13f0cc0fade0b1941b5f669` | pending PM |
| 2 | `docs/features/lrep-web-renewal/design/screens/status-report/spec.md` | `b2e33178ff7322bfb886dc60ae2c0c281f7bbe22613371c1a158bf1f23f0db59` | `0f8b971f34b0a490db977f4ae0b7e08086778f00c7a511975b2738963619f3be` | pending PM |
| 3 | `docs/features/lrep-web-renewal/design/screens/my-work/spec.md` | `8c557f244db233397bfbd14d09494e9c70e11aa0b26a517d89a1753c81a1e725` | `a341d5a70044f39bbd1dbf3af1f2f3e7664832b627b8439ffe994071c73e77a3` | pending PM |
| 4 | `docs/features/lrep-web-renewal/design/screens/setup-settings/spec.md` | `0f4d5350aa0402db09addaec4f026bb141088c5e79b6489b45999ae35b430e70` | `248a66943d8d02b9d1df45b546cf7d8c6096bb6f1fd1a3cc77cf663811a10018` | pending PM |
| 5 | `docs/features/lrep-web-renewal/design/screens/team-sharing/spec.md` | `af00de3b7a4ec528a086f75f7c3063d15b83268dd285f906008092f2ed0974b6` | `ee0f080a6005cd8af68dc780b533c9d73f9a7f34f354cc7c02e1c1641c130ca1` | pending PM |
| 6 | `docs/features/lrep-web-renewal/design/screens/menu-groups-scope/spec.md` | `4e5a442dcd8937bbfc8b551843ac6790be5f5b34a29b4c8adef07812bef83388` | `375f57df8f75fd138c3c5d4cb53f02565392be15d74af09d35f7a139d61c62f1` | pending PM |
| 7 | `docs/features/lrep-web-renewal/design/screens/start-questions/spec.md` | `a378c07435a21566cf891e0b5f7d93b58d7cdc3257215d05bad29d23d0071e0a` | `e471771570cae5db3de7943b999630ee166acb61763da8b1e5c9d177c7b38d6f` | pending PM |
| 8 | `docs/features/lrep-web-renewal/design/screens/routes-call-chains/spec.md` | `f5cb554b9835da263d292b245aa28a7c078602b99d6380f634d933641939619b` | `448f45033362911ca32ccf3f30c9364e7dc36f7877b943700cd210f7145ddf4e` | pending PM |
| 9 | `docs/features/lrep-web-renewal/design/screens/risks-security/spec.md` | `76acf93597678a947e2ddbd96f032fd73d75cf76c64e71a09ee765abdbbc41bc` | `179708aa8770d883dcdec7d7c93ffecbc5f4f7afb5d5e29a4ab055023cb67a13` | pending PM |
| 10 | `docs/features/lrep-web-renewal/design/screens/owner-decisions/spec.md` | `936714360c0aa5234d8526a4e4a940f8b79cfc89d13d536c39662b3258080bd6` | `4339f0d71363698052f47527ffa27f66788c8f3549d1e91aace1247f524bcc32` | pending PM |
| 11 | `docs/features/lrep-web-renewal/design/screens/epics-jobs/spec.md` | `7c2564f77c10bd7c5fc8eca0e8b7055970f25a8872e4bfd461768efa8931ae13` | `4432cee12cb885acc9325562e005e44853fca86ba8a251910f603e92fd378a55` | pending PM |
| 12 | `docs/features/lrep-web-renewal/design/screens/legacy-coverage/spec.md` | `c4d9a78a598d7ab65d74c9140e6dcd729d3d200e244f6bca0ec4c42d38ee206b` | `fc4f6c6b99dfccc07408f9a92f95148e601892d3beaceebaf8be5f48ec985895` | pending PM — **after the CR-001 re-check** |
| 13 | `docs/features/lrep-web-renewal/design/screens/screen-designs/spec.md` | `0aa3e29546f7e3686a40b3c553e6d654c1721f8a0d78f666f0b40c68a58533ba` | `34ccbd2186657009cbf3f07e2495474039f8072833ef9914f6720e75478407e7` | pending PM |
| 14 | `docs/features/lrep-web-renewal/design/screens/api-contracts/spec.md` | `ad030600acdc3e8bb69d96f8c54a4f96ef5b6c97c113b3b39cc9ca9780ddef6d` | `132e13a163f174f42e430acbedf6be2ab6dd5a3f7594f34cb363ec454bc7f77b` | pending PM |
| 15 | `docs/features/lrep-web-renewal/design/screens/stack-plans/spec.md` | `63ad9c66d1f056204ae5663652cac62a8aab087b6539151d7b7d3f96898d30a3` | `73c8e88d5dbbd44b7c85f142eead57b1dd5e99f6af3cb1b88dec563866e7533e` | pending PM |
| 16 | `docs/features/lrep-web-renewal/design/screens/target-architecture/spec.md` | `b20f478564b7f1e061c17a3cd58b6d41b146113d1f25882665fbfc7ae54dd30b` | `ad5dcc8c0fdfcce4e337d2ff0df81fc05010cf2c05b859888325aea041671dd4` | pending PM |
| 17 | `docs/features/lrep-web-renewal/design/screens/gates-signatures/spec.md` | `9cb4bf3c26fae5ed89b2610e0efc62e7933f4dbe49290337dd0ff8187bfd4854` | `d6eff20d1c0c1432952cb6525a65fe5b4ae67bc10741a7e2a8483b4cbf6f813a` | pending PM |
| 18 | `docs/features/lrep-web-renewal/design/screens/standard-check/spec.md` | `f3ab06987f6b16e82a7dca99c6afae17ce9fdf2b563bbd601601273ebf53c6da` | `44afc9692a6791cafcadbb8b1f6adeec6cad8651b0c5696056c7eba6bcb27088` | pending PM |
| 19 | `docs/features/lrep-web-renewal/design/screens/agent-console/spec.md` | `80cac441f4b94fcf719ac49c297b75b3ed531ff161d6372741bda7279ab44b25` | `5bfb508bac482164b338fc633e6e5935aaef17812b26fcbf0c0e834e7eb8da32` | pending PM |
| 20 | `docs/features/lrep-web-renewal/design/screens/runs-monitor/spec.md` | `5ff94bc9ca1c0e92e4f3f87c94b664b5ad00fcd853132f72f1156a40fc2606e1` | `bfba8361ad232b36464e7cf1479ad4338109128ec6089311e33f6b1c52e48ee8` | pending PM |
| 21 | `docs/features/lrep-web-renewal/design/screens/first-run-setup/spec.md` | `41488ffd0fb84694bcf0f2546934dcf94f92ab8acd268219842a0360aadc911b` | `a12091274bb55a797946179ea0d349b6441ff1233f1269c75d203ae854bcbbe1` | pending PM |

Shared mock base and index:

| Document | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/design/screens/README.md` | screen index (21/21 drafted) | `487a84c193b4330c4344af807c6d9cfe75c2ac9351a62037beaa94f00d211702` |
| `docs/features/lrep-web-renewal/design/screens/_shared/README.md` | shared mock base | `c90dcc250b625bef4d2f9ae0c74bae9647b621045d73f8df512f4ef2cbbb9f18` |
| `docs/features/lrep-web-renewal/design/screens/_shared/base.css` | shared mock base | `19516baf998545ad919448dfc639c4a60c47c57fb4f27560365dbbdd6afc9ee5` |
| `docs/features/lrep-web-renewal/design/screens/_shared/shell.js` | shared mock base | `ef088f839c4578bf7d603b2c298e7cb78dba47b88d760fa495223b92ec2be516` |
| `docs/features/lrep-web-renewal/design/screens/_shared/tailwind-config.js` | shared mock base | `520f2c4781a23ce7a516554f7f2c6926daec09223157bc08dab9cb58cdd190f9` |
| `docs/features/lrep-web-renewal/design/screens/_shared/tokens.css` | shared mock base | `c287fb95a0774e32d7ce17bc2fd598d749ed830a428f3dd6fe7a4cc05ad27123` |

## 5. Coverage, baseline, change request, standard check

| Item | What | SHA-256 |
|---|---|---|
| `docs/features/lrep-web-renewal/mapping/legacy-coverage.md` | legacy coverage (REQ-F-COV-001): **0 uncovered**; CR-001 listed open | `7858c4e3c409d49468ca999d4fa98f19301f3e8490b6c4c2af423678b231c2be` |
| Legacy baseline (value) | Worklyn reference `lrep-web` `main` @ `5e92767`, 665 files, 77 routes, 37 pages; **recomputed 2026-12-17, identical**; state file `legacy_baseline` | `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` |
| `docs/security/EGRESS-20261216-01.md` | S1 exception AMB-009 and the baseline record (§5); CR-001 text | `27d5100dd51b6c8632e6121ec83af462d857fc8c98d521c7bf4fbfb91d368ca7` |
| `docs/requirements/questions-log.md` | CR-001 `[OPEN — re-check on refresh]` and all open questions | `02c7e57678088760c77f93e390deb2bea1dc96d6da5555a86a8f0b58513d4403` |
| `docs/features/lrep-web-renewal/mapping/legacy-analysis.md` | legacy analysis (supporting; route index, cross-check, CR-001 §10) | `8b809d1380dc59f516bc0b3468c30224fa91606f11cc9a16885e566446ba28d8` |
| `docs/features/lrep-web-renewal/reviews/standard-validation-20261217.md` | **07 result**: FAIL 0, WARN 12 (4 accepted + 8 not on the accepted list), score 82/100 | `de53f9d5f4621592ae1cf9d3d9b911a7a926aebed516e6a741cfdf6deea4c914` |

## 6. Preconditions (checked 2026-12-17)

| Condition | Result | Basis |
|---|---|---|
| Every MVP route in a contract | ✅ 65 / 65 route files, 86 / 86 operations | parity summary; coverage §2 |
| Contract ↔ legacy parity | ✅ 0 missing, 0 extra, 0 differences | parity summary |
| Legacy coverage | ✅ 0 uncovered; CR-001 open | coverage §1, §7 |
| Baseline recorded and stable | ✅ hash recomputed, identical | §5 |
| 07 standard check | ✅ **FAIL 0** · ⚠ 8 WARN outside the accepted list (AMB-006 migration pending ×6, G1 hashes changed, TEST-PLAN attribution) | §5 (07 report) |
| Screen designs accepted | ❌ **0 / 21** — pending PM (Legacy coverage after CR-001 re-check) | screens README |
| PROPOSAL v1.1 signed | ❌ v1.1 DRAFT | `docs/planning/PROJECT-PROPOSAL.md:7` |
| G1 still valid | ❌ 16 / 16 G1-bound documents changed since 2026-12-14 → re-confirm | 07 VS-G1-HASH |
| EGRESS-20261216-01 signed by the PM | ⏸ PM to sign (approval table written from the planning chat) | `docs/security/EGRESS-20261216-01.md` §7 |
| CQ3 questions answered | ❌ Q-SCREEN-LOAD, Q-MVP-CALLS-LATER, Q-BASELINE-FILTER open | coverage §8 |

## 7. WARN to be accepted at signing

| WARN | Content |
|---|---|
| samePerson | The PM is also the Architect signing G2 (and the InfoSec signer of the egress records) |
| C2 | Agent kit copied into each workspace (§5.3.1 rule 4 exception) |
| AMB-007 | Documents fully in English; coach templates use Korean headings |
| AMB-009 | S1 exception: agents read the unmasked legacy through the Worklyn reference |

## 8. Signatures (people only — left empty)

| Date | Signer | Role | Decision | Note |
|------|--------|------|----------|------|
| | | PM | | |
| | | Architect | | |

The signing act is the signer's own commit of this table to `dev`, after re-checking the hashes above. An agent never fills this table.

---

*Evidence footer (STANDARD §5.9)*: prepared by the task "Close coverage, run 07, prepare the unsigned G2 record", 2026-12-17, QA / Reviewer agent; inputs: skill 03 outputs, contracts W2/W3, screens 1–21, `/coach:07-validate-standard` run of 2026-12-17; gate rule STANDARD §4.5 (human approval gates). Not signed, not approved.

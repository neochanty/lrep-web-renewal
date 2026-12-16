---
doc: ADR-002
approval: due at gate G2 (PM + Architect, samePerson WARN); not given yet
status: Proposed
---

# ADR-002: Security — limited team-identity PII — lrep-web-renewal

| Item | Value |
|------|-------|
| Status | Proposed. Becomes final only at G2, when the PM and the Architect sign it. This file records no acceptance, approval or signature. |
| Author | architect agent (skill 03), 2026-12-16 |
| Deciders | PM 짠티 (Neo Chanthy); Architect 짠티 (Neo Chanthy). One person holds both roles: `samePerson` WARN (REQ-F-GATE-003) |
| Why this ADR exists | Skill 01 §6 requires a security ADR in step 03 when PII is handled. AMB-008 (PM, 2026-12-16) found limited PII, so this ADR is required (questions-log set D) |
| Inputs | AMB-008; questions-log set E (egress region, Codex, security level); [threat-model.md](../threat-model.md); [ADR-001](ADR-001-tech-stack.md); [EGRESS-20261214-01](../../security/EGRESS-20261214-01.md); coach v1.20.7 `catalog/security/checklist.yaml` and `catalog/profiles/standard.yaml` |
| Question type | The choice of security approach is CQ3 (human authority, STANDARD §4.8). The AI proposes; the person decides. |

## Context

| ID | Area | Fact | Evidence |
|----|------|------|----------|
| S-01 | PII in scope | The only personal data is the **names and work e-mail addresses of team members**. They are held in the team roster and in git identities (author name and e-mail on commits) | legacy `lrep/lib/identity.mjs:37,66`, `lrep/lib/piececommit.mjs:37` (AMB-008). Line numbers are as stated by the PM on 2026-12-16. The masked copy `D:\Real Projects COOCON\irep-web\lrep-web-scan\.lrep\legacy-safe\` was not on disk when this ADR was written, so they have not been re-checked. The original legacy was not read. |
| S-02 | Customer data | None. No customer, account, credit or card data | AMB-008; EGRESS-20261214-01 §1 (data class `internal`) |
| S-03 | Regulation | `regulated: false`. Profile `standard` (confirmed 2026-12-16) | State file `regulated`, `profile` |
| S-04 | Sensitive-data toggle | `security.sensitive_data` becomes `[team-identity]`, and `toggle_off_reasons.pii` is rewritten to match (AMB-008; applied to the state file by another task of this goal) | questions-log set B |
| S-05 | Exposure | Local tool bound to `127.0.0.1` only. `internet_facing: false` | ADR-001 Decision 4; REQ-NF-SEC-001 |
| S-06 | Storage | No database. Files (JSON, JSONL, Markdown) shared through git | ADR-001 F-10 |
| S-07 | AI egress | Agents read only the masked copy made by `lrep protect`. Egress is approved in EGRESS-20261214-01; the 2026-12-16 planning-chat reads are recorded in EGRESS-20261216-01 | EGRESS-20261214-01 §1; legacy `lrep/lib/sensitive.mjs:7-13` |
| S-08 | Egress region | No data-residency requirement. The vendor's standard processing region is acceptable for internal, unregulated data | questions-log set E (PM, 2026-12-16) |
| S-09 | Request guard | The legacy checks every API request with `checkRequest` / `requireWorkspace` (loopback `Host`, same-origin JSON writes, a workspace must be open) | ADR-001 Decision 4; W2 contracts (`x-target`) |
| S-10 | Behaviour rule | Product behaviour and the outputs the product creates must stay identical to the legacy (decision D as revised by AMB-006) | PROPOSAL Q1/Q2 (v1.1) |

ADR-001 Decision 7 says "no PII". It was written before AMB-008. This ADR replaces that one point. The rest of ADR-001 Decision 7 still holds: no finance ADRs, no DB and no external channel.

## Considered options

| Option | How team identity is handled | Behaviour vs legacy |
|--------|------------------------------|---------------------|
| **A. Keep as the legacy, add controls around it** | The roster and git identities stay as plain project data, as in the legacy. Logs, reports, error responses and UI messages never print e-mails or secrets. The AI reads only the masked copy. The L1 gitleaks hook blocks secrets in commits. Each new egress (for example Codex at 05) gets its own record | Identical |
| **B. Encrypt the roster at rest** | The roster file is stored encrypted (AES-256-GCM). The key lives in the OS keychain or `~/.lrep/`. LREP decrypts on read | Different: the roster file in the workspace is no longer readable JSON/Markdown; git diffs and merges of the roster stop working; each team member needs the key; the `lrep` CLI must change |
| **C. Pseudonymise the roster** | The roster keeps a stable ID or hash per member. Names and e-mails sit in a local file outside git | Different: git commits still need a real author identity, so the PII stays in git history; the roster screen and the outputs change |

Scored on the skill 03 §2 dimensions (1–5):

| Dimension | Weight | A | B | C | Rationale |
|-----------|--------|---|---|---|-----------|
| Team skill | 25% | 5 | 3 | 3 | A needs no new mechanism. B and C need key handling or a mapping file |
| Ecosystem / community | 15% | 5 | 4 | 4 | gitleaks and log masking are standard. Keychain access differs between Windows and macOS |
| License / cost | 15% | 5 | 5 | 5 | No cost for any option |
| Performance (vs NFR) | 15% | 5 | 4 | 5 | B adds decryption on every roster read; small but not zero |
| Security | 15% | 3 | 4 | 3 | B protects the roster file on a lost disk. It does not protect git history, which already holds the same names and e-mails as commit authors. C has the same gap |
| Operations / parity | 15% | 5 | 2 | 2 | B and C change workspace outputs, so parity tests against lrep-web fail (RISK-012, RISK-019) |
| **Weighted total** | 100% | **4.70** | **3.60** | **3.60** | |

- B's security gain is small. The same names and e-mails are already in plain text in every commit, so encrypting one file does not remove them from the workspace.
- B and C break the rule that the product's outputs stay identical to the legacy (S-10). The PM would have to approve each as an exception.
- At `regulated` level, the checklist would require encryption (`SEC-PII-ENC`). It does not apply at `standard`.

## Choice

**Option A**, proposed for decision at G2. The behaviour stays identical to the legacy. Exposure of team identities is controlled where it can leak: logs, commits, responses and AI egress.

## Decision

1. Team identity (names and work e-mails in the roster and git identities) is the only PII. It is stored and shown exactly as the legacy does. It is not encrypted or pseudonymised.
2. The controls below are part of the design. Each one maps to a coach security checklist item (`catalog/security/checklist.yaml` v1.0, level `standard`).
3. If customer data, credit data or card data ever enters scope, this ADR is reopened. The `regulated` flag and the profile are then checked again (skill 02).

### Controls

| ID | Control | Checklist item | Threat-model link | Verified by |
|----|---------|----------------|-------------------|-------------|
| SC-01 | No plaintext secrets or PII in logs or commits. The L1 gitleaks hook runs before every commit; CI runs it again | `SEC-SECRET-HARDCODE`, `SEC-HOOK-L1`, `SEC-HOOK-L2` | TM-009, TM-017, TM-018 | gitleaks hook log; L2 CI log |
| SC-02 | Logs, reports and error responses show file, line and kind, never a secret value or an e-mail address. No stack traces in responses | `SEC-PII-MASK` (active: `sensitive_data` is not empty) | TM-009, TM-018 | Unit test on the log masking pattern; contract tests on error bodies |
| SC-03 | The AI reads only masked copies made by `lrep protect`; it never reads the original legacy. Recorded in EGRESS-20261214-01 and EGRESS-20261216-01 | `SEC-PII-MASK`; profile `egress_control` | TM-004, TM-007, TM-019 | Guard hook deny log; re-scan of the masked copy = 0 findings |
| SC-04 | Cross-validation at skill 05 uses OpenAI Codex. It needs its own egress record before anything is sent, with a redaction scan at 0 findings and a person's approval | Profile `cross_validation`, `egress_control` | TM-019 | Separate EGRESS record for Codex; `docs/security/approved-models.yaml` |
| SC-05 | Egress region: no data-residency requirement. The vendor's standard processing region is acceptable (internal, unregulated data). Every egress record states this | Profile `egress_control` | TM-007, TM-019 | Region row in each EGRESS record |
| SC-06 | The legacy `checkRequest` / `requireWorkspace` guard becomes one Spring `OncePerRequestFilter` or `HandlerInterceptor` in `com.kosign.lrep`. It returns the same status codes and error messages as the legacy. The codes are taken per operation from the masked copy and recorded in the W2 contracts; they are not guessed here | `SEC-AUTHZ-BASIC`, `SEC-OWASP-TOP10` (A01) | TM-001, TM-002, TM-014 | Integration test: non-loopback `Host`, cross-origin write, non-JSON write and no open workspace each give the legacy status code; parity test per route |
| SC-07 | Process calls use argument lists only, never a shell | `SEC-INJECTION` | TM-003 | ArchUnit rule (ADR-001 Verification) |
| SC-08 | Path parameters are canonicalised and kept inside the allowed root, matching legacy behaviour | `SEC-INJECTION`, `SEC-OWASP-TOP10` (A01) | TM-008 | Contract and parity tests (TM-R4) |
| SC-09 | The security level is confirmed by a person when skill 05 first runs. `security.confirmed_by`, `confirmed_at` and `catalog_version` are written by that person, not by the AI | Catalog `levels.standard` | — | State file `security` block |

Not applicable at `standard` with these toggles: `SEC-EXPOSURE` (`internet_facing: false`), `SEC-CHANNEL-AUTH` (no external channel; the git remote uses the person's own credentials, which LREP never reads), `SEC-CRYPTO-WEAK` (no cryptography added by this ADR; checked again at 05 if any is added), and every `regulated` item including `SEC-PII-ENC` and `SEC-REG-PIPA`.

## Consequences

- **Good:** no change to the product's outputs, so parity with lrep-web is kept. No key management is needed.
- **Good:** the controls sit where team identities can actually leak: logs, commits, responses and AI egress.
- **Cost:** a copied workspace or a lost laptop exposes team names and work e-mails. The same is true of any git clone today. This residual risk is TM-R5, for the PM to decide at G2.
- **Watch:** `team-identity` is not one of the catalog toggle values (`pii`, `credit`, `card`). `SEC-PII-MASK` applies to any non-empty `sensitive_data`, so it is active. The person confirming the security level at the first 05 run should confirm that `team-identity` is read this way (open point OQ-ADR002-1).

## Open points

| ID | Question | Owner | When |
|----|----------|-------|------|
| OQ-ADR002-1 | Keep `sensitive_data: [team-identity]`, or record it as `[pii]` with a note, so that catalog tools match it? | PM (security-level confirmation) | First run of skill 05 |
| OQ-ADR002-2 | Re-check `identity.mjs:37,66` and `piececommit.mjs:37` in the masked copy once it exists, and record its source signature (RISK-019 baseline) | Architect | Before G2 |

## Verification

| Check | Method | When |
|-------|--------|------|
| No secrets or PII in commits | gitleaks L1 hook active; CI re-scan on every PR to `dev` | Sprint 1 (CI set-up) and every PR |
| Log and response masking | Unit test on the masking pattern; contract tests confirm error bodies carry no value | Each build sprint |
| Guard parity | Filter/interceptor integration test plus one parity case per MVP route | Sprint 1 (S1-06) and each build sprint |
| Egress records | EGRESS-20261214-01 and EGRESS-20261216-01 exist; a Codex record exists before 05 sends anything | Before G2; before 05 |
| Threat-model links | Every TM row that cites ADR-002 resolves to this file | Skill 03 (this change) |

---
> Evidence: coach v1.20.7 `skills/01-plan-project/SKILL.md` §6 (security ADR when PII is handled), `catalog/security/checklist.yaml` v1.0, `catalog/profiles/standard.yaml`; AMB-008 and questions-log sets B, D, E (PM, 2026-12-16); ADR-001; threat-model.md.

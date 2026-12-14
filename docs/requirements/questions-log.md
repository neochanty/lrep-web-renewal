# 질의 로그 — lrep-web-renewal (questions-log)

> **용도**: coach v1.20 skill 02 §1 [C] 의 질의 로그 (`[UNKNOWN]` / `[AMBIGUOUS]` 항목 + PM 회신 이력 — HARNESS-PROCESS-STANDARD §5, CQ 기준 §4.8).
> **위치**: option D 구조 예외 — `docs/features/{feature}/requirements/` 대신 `docs/requirements/` (상태파일 `sources.requirements` 로 선언).
> **상태**: skill 02 실행됨 (2026-12-14) — [REQUIREMENTS-SPEC.md](REQUIREMENTS-SPEC.md), [requirements-matrix.csv](requirements-matrix.csv), [use-cases/](use-cases/). 아래 사전 답변은 그대로 반영했고, 02 에서 새로 나온 항목은 맨 아래 "Skill 02 질의" 에 있다.

## Pre-answered by PM before skill 02 (2026-12-14)

### A. NFR 모호 항목 (CQ2 · `[AMBIGUOUS]` → PM 회신)

**A1–A5 를 skill 02 에 매핑한 방식**: skill 02 는 A1–A5 를 번호로 정의하지 않는다. skill 02 §3 의 "모호 표시" 룰(`[AMBIGUOUS]` + 수치 후보 ≥ 2)과 §2 의 NFR 표준 영역을 쓴다. 그래서 A1–A5 를 다음과 같이 매핑했다. 영역 이름은 02 §2 의 것을 그대로 쓴다.

| 질의 | skill 02 NFR 영역 | REQ-ID 접두어 (02 에서 부여) |
|------|-------------------|------------------------------|
| A1 성능 | 성능 | `NFR-PERF-` |
| A2 확장성 | 확장성 | `NFR-SCALE-` |
| A3 사용성 | 사용성 | `NFR-USE-` |
| A4 가용성 | 가용성 | `NFR-AVAIL-` |
| A5 운영·보존 | 운영 (+ 02 §7 감사 로그 `NFR-OPS-AUDIT`) | `NFR-OPS-` |
| 부가 메모 (실행당 비용 상한, 루프백 전용, 대상 OS) | 제약 / 보안 / 호환성 | `CONST-COST-`, `NFR-SEC-`, `NFR-COMPAT-` |

---

#### A1 — 성능 ("빠르게") `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| A | API P95 < 500 ms · 페이지 로드 P95 < 1 s |
| **B** | **API P95 < 1 s · 페이지 로드 P95 < 2 s** |
| C | 수치 목표 없음. 체감 판단만 |

- **PM 선택: B.** API P95 < 1 s, 페이지 로드 P95 < 2 s.
- **측정 조건**: production 빌드, 개발자 노트북, `examples/legacy-shop` 워크스페이스.
- **검증 방법**: 측정.

#### A2 — 확장성 ("큰 레거시도 분석") `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| A | 레거시 파일 약 1,000개를 ≤ 5 분에 분석 |
| **B** | **레거시 파일 약 5,000개를 ≤ 10 분에 분석. 진행률을 보여 주고 그동안 UI 를 쓸 수 있음** |
| C | 레거시 파일 약 20,000개 이상. 백그라운드 큐 필요 |

- **PM 선택: B.** 레거시 파일 약 5,000개 분석 ≤ 10 분. 진행률을 표시하고, 분석 중에도 UI 를 쓸 수 있어야 한다.
- **검증 방법**: 측정 (합성 또는 실제 5,000-파일 레거시 트리).

#### A3 — 사용성 ("쉽게 시작") `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| A | 신규 사용자가 첫 워크스페이스를 ≤ 5 분에 생성 (분석 제외) |
| **B** | **신규 사용자가 ONBOARDING 을 따라 첫 워크스페이스를 만들고 분석까지 ≤ 15 분** |
| C | 진행자가 동석해 ≤ 30 분 |

- **PM 선택: B.** 신규 사용자가 ONBOARDING 만 보고 첫 워크스페이스를 만들고 분석까지 ≤ 15 분.
- **검증 방법**: 검토 (신규 사용자 1인 이상이 시간 측정 리허설).

#### A4 — 가용성 `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| A | 업무시간 SLA 99 % |
| B | SLA 99.9 % · RTO/RPO 정의 |
| **C** | **해당 없음 — 장비별 로컬 도구, SLA 없음** |

- **PM 선택: C. 해당 없음.** 각 장비에서 로컬로 실행하는 도구이므로 SLA, RTO, RPO 가 없다. 복구는 A5 의 git 백업으로 한다.
- **검증 방법**: 검토 (NFR-AVAIL 을 "해당 없음 + 사유"로 기록).

#### A5 — 운영 · 로그 보존 `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| A | 백업은 사용자 재량 · 로그 30 일 보존 |
| **B** | **워크스페이스는 git 으로 백업 (최소 매일 push) · 실행 로그는 프로젝트 기간 동안 git 에 보존 · 법정 감사로그 보존 해당 없음** |
| C | 중앙 로그 수집 · 1 년 보존 · 감사로그 무결성 보장 |

- **PM 선택: B.**
  - 백업: 워크스페이스를 git 으로 백업하고 최소 하루 1회 push 한다.
  - 실행 로그: `.lrep/runs/*.jsonl` 과 `.lrep/history.jsonl` 을 git 에 두고 프로젝트 기간 동안 보존한다.
  - 법정 감사로그 보존 (02 §7 `NFR-OPS-AUDIT`): **해당 없음** (비규제, `regulated: false`).
- **검증 방법**: 검토 (`.gitignore` 가 위 로그를 제외하지 않는지 확인) + 운영 Runbook.

#### 부가 메모 (PM 이 함께 확정 · 02 에서 REQ 로 옮김)

- **비용 상한**: 실행 1회당 USD 5 (→ `CONST-COST-`).
- **네트워크**: `127.0.0.1` 에서만 listen, 루프백 전용 (→ `NFR-SEC-`; 상태파일 `security.internet_facing: false`).
- **지원 OS**: Windows 11, macOS 14 이상 (→ `NFR-COMPAT-`).

---

### C. 사람 권한 필요 항목 (CQ3 · PM decision D)

다섯 항목 모두 option D 범위 안에서 PM 이 결정했다. CQ3 항목이므로 AI 가 단독으로 바꾸지 않는다.

#### C1 — lrep-web 과 coach v1.20 중 무엇이 우선하는가 `CQ3` · PM decision D

- **결정**:
  - **lrep-web 우선**: 구조, 산출물, 기능, 화면 동작.
  - **coach v1.20 우선**: 프로세스, 게이트, 프로파일, 보안 체크리스트.
  - lrep-web 구조에 더하는 것은 `docs/requirements/` 하나뿐이다.
- **영향**: `docs/features/{feature}/` 대신 lrep-web 폴더를 쓴다. 단계별 정본 위치는 상태파일 `sources` 에 선언한다.

#### C2 — 에이전트 키트를 각 워크스페이스에 복사하는가 `CQ3` · PM decision D

- **결정**: 복사를 **유지한다**. 리뉴얼된 LREP 도 에이전트 키트를 각 워크스페이스에 복사한다.
- **근거·승인**: HARNESS-PROCESS-STANDARD §5.3.1 rule 4 에 대한 **승인된 예외**. 07 감사의 해당 **WARN 은 수용**한다.

#### C3 — 01 의 12문항 화면 `CQ3` · PM decision D

- **결정**: 12문항 화면을 **그대로 둔다** (`lrep/lib/start.mjs:19-30`). 답은 `docs/planning/` 에 저장한다.

#### C4 — G1 결재 대상 `CQ3` · PM decision D

- **결정**: G1 이 결재하는 내용은 lrep-web 과 같다. 대상은 리뉴얼 범위, 그리고 REQ-ID 가 붙은 Epic 이다.
  - 근거: `lrep/lib/signoff.mjs:29` (G1 = 범위 + 메뉴 그룹별 Epic job), `lrep/lib/harness.mjs:108` (모든 Epic 의 인수조건에 REQ-ID).

#### C5 — 레거시 라우트의 유지·폐기 결정 범위 `CQ3` · PM decision D

- **결정**: MVP 가 아닌 화면 뒤의 라우트는 **'later'** 로 둔다. 유지/폐기를 정해야 하는 것은 **MVP 라우트 64개뿐**이다.

---

### 규모 재확인 (skill 02 §5.9)

- **scale L 을 재확인했다.** 상향 신호는 없다. L 이 최상위 등급이고, `regulated: false` 인데 PII, 금융, 신용정보 요구는 나오지 않았다.
- 02 종료 시 §5.9 표로 다시 확인한다.
---

## Skill 02 질의 (2026-12-14)

#### AMB-001 — 미분류 라우트 `autopilot`, `protect` (BR-018) `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| **A** | **`protect` MVP, `autopilot` later** |
| B | 둘 다 MVP |
| C | 둘 다 later |

- **PM 선택: A** ("ok all", 2026-12-14). `protect` 는 AI egress 승인이 의존하는 마스킹 사본을 만든다 (`lrep/lib/sensitive.mjs:8`).
- **영향**: 라우트 65 MVP + 12 later (기존 64 / 11 / 2).

#### AMB-002 — G1 Epic 의 기준이 되는 메뉴 그룹 `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| **A (추천)** | **lrep-web 왼쪽 메뉴 파트 기준 8개 Epic (REQUIREMENTS-SPEC §5.1)** — 사용자가 보는 lrep-web 구조와 같고 바로 쓸 수 있다 |
| B | 마스킹 사본에 `lrep analyze` 를 돌려 제안된 메뉴 그룹을 Tech Lead 확인 후 채택 — lrep-web 메커니즘에 가장 가깝지만 한 단계 추가 |

- **PM 선택: A** (PM "ok all", 2026-12-14). G1 Epic = REQUIREMENTS-SPEC §5.1 의 E-01…E-08.

#### AMB-003 — BUSINESS-REQUIREMENTS.md 상태 (DRAFT / PENDING) `[AMBIGUOUS→RESOLVED]`

| 후보 | 내용 |
|------|------|
| **A (추천)** | **PROPOSAL v1.0 과 함께 BR v1.0 승인으로 기록** (PROPOSAL 부속서, 내용 동일) |
| B | BR 을 따로 PM 검토 |

- **PM 선택: A** (PM "ok all", 2026-12-14). BUSINESS-REQUIREMENTS v1.0 을 PROPOSAL v1.0 과 함께 승인으로 기록.

### 규모 재확인 결과 (skill 02 §5.9)

- REQ 66건 (F 41 · NF 13 · C 12), 외부 서비스 없음, DB 없음, 규제 요구 없음 → **scale L 유지**.

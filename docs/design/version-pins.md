---
doc: version-pins
task: S1-01 (sprint-1-tasks.md)
author: architect agent, 2026-12-18
status: Pinned — the Spring Boot line needs a PM decision (§2)
---

# Version pins — S1-01

This note records the pinned versions and their evidence. It also records the result of the RISK-014 check (the Spring Boot 3.5 support table).
ADR-001 fixes the **lines**: Java 21, Spring Boot 3.5, React 19, Vite, TypeScript, Tailwind 3.4, and Node ≥ 20.9 for the CLI. This note fixes the **exact versions**. No line was changed, so there is **no new ADR** (see §2 for the decision this leaves open).

## 1. Pinned versions

| Item | Pin | Where | Evidence |
|------|-----|-------|----------|
| Java | 21 (LTS) | `backend/gradle/libs.versions.toml` `java` | ADR-001 Stack table |
| Spring Boot | **3.5.7** (line 3.5) | `backend/gradle/libs.versions.toml` `spring-boot` | Line from ADR-001. Patch: see §3, item 1 |
| `io.spring.dependency-management` | 1.1.7 | `backend/gradle/libs.versions.toml` | Imports the Spring Boot BOM; starters carry no version |
| Gradle | **8.14.3** | `backend/gradle/libs.versions.toml` `gradle`; wrapper made by S1-02 | Gradle 8.x is inside Spring Boot 3.5's supported range. Gradle 9.4.1 is also on this worker machine, but it is not chosen because Boot 3.5's support for Gradle 9 is unverified here |
| Node (dev + CI build) | **24** (LTS) | `.nvmrc` (repo root; S1-04 uses it as `node-version-file`) | Node 20 reached end of life on 2026-04-30 |
| Node (frontend build floor) | `^20.19.0 \|\| >=22.12.0` | `frontend/package.json` `engines` | Vite 7.3.6 requires it: lrep-web `package-lock.json:10550-10552` |
| Node (runtime floor, `lrep` CLI) | ≥ 20.9 (unchanged) | S1-03 copies `lrep/`; S1-11 checks it in the start scripts | ADR-001 F-03; lrep-web `package.json:6-8` |
| React / React DOM | 19.3.0 | `frontend/package.json` | lrep-web `package-lock.json:8920-8921, 8929-8930` |
| Vite | 7.3.6 | `frontend/package.json` | lrep-web `package-lock.json:10533-10534` (pulled in by vitest) |
| `@vitejs/plugin-react` | 5.0.0 | `frontend/package.json` | **Not verified** (§3, item 3). Its 5.x line supports Vite 7 |
| TypeScript | 5.9.3 | `frontend/package.json` | lrep-web `package-lock.json:10255-10256` |
| Tailwind CSS | 3.4.19 | `frontend/package.json` | lrep-web `package-lock.json:9866-9867` |
| PostCSS / Autoprefixer / container-queries | 8.5.28 / 10.6.1 / 0.1.1 | `frontend/package.json` | lrep-web `package-lock.json:8672-8673, 3684-3685, 2257-2258` |
| Vitest | 3.2.7 | `frontend/package.json` | lrep-web `package-lock.json:10662-10663` |
| ESLint, `@eslint/js` | 9.39.5 | `frontend/package.json` | lrep-web `package-lock.json:5248-5249`; `@eslint/js` from the local npm cache |
| `typescript-eslint`, `eslint-plugin-react-hooks`, `globals` | 8.71.0, 7.1.1, 16.4.0 | `frontend/package.json` | Local npm cache (these replace `eslint-config-next`, because the renewal has no Next.js) |
| react-markdown, remark-gfm, mermaid, material-symbols, clsx, Inter, JetBrains Mono | 10.1.0, 4.0.1, 11.17.2, 0.47.5, 2.1.1, 5.3.0, 5.3.0 | `frontend/package.json` | lrep-web `package-lock.json:8948-8949, 9039-9040, 7469-7470, 7159-7160, 4095-4096, 966-967, 975-976` |
| `@types/node`, `@types/react`, `@types/react-dom` | 22.20.4, 19.3.0, 19.3.0 | `frontend/package.json` | lrep-web `package-lock.json:2617-2618, 2627-2628, 2636-2637` |
| `playwright-core` | 1.63.0 | Not here: it belongs to the copied `lrep/` (S1-03) | ADR-001 CLI row; lrep-web `package-lock.json:8634-8635` |

Policy: `package.json` holds exact versions without `^`. `frontend/package-lock.json`, created by S1-03 with `npm install`, also pins the transitive versions (ADR-001). Spring Boot starters take their versions from the BOM.
`frontend/package.json` sets only the versions and the standard scripts. S1-03 owns the rest of `frontend/`, and S1-02 owns `backend/build.gradle.kts`, `settings.gradle.kts` and the wrapper.

## 2. RISK-014 check — Spring Boot support table (decision for the PM, CQ3)

**The live table could not be read in this run:** web access was refused. The dates below come from the architect agent's knowledge, which runs to mid-2026. **The PM must check them at <https://spring.io/projects/spring-boot#support> before deciding.**

| Line | First release | OSS support ends | Commercial support ends |
|------|---------------|------------------|-------------------------|
| 3.5 | 2025-05 | **2026-06-30** | 2032-06-30 |
| 4.0 | 2025-11 | 2026-12-31 | (commercial, later) |
| 4.1 | 2026-05 | about 2027-06 | (commercial, later) |
| 4.2 | expected 2026-11 | unknown here | — |

**Finding: RISK-014 has happened.** If these dates hold, Spring Boot 3.5 has received no open-source patches since 2026-06-30, before sprint 1 starts (today is 2026-12-18). This pin keeps 3.5 because G2 binds it. A change of line is a PM decision and a new ADR (RISK-014). ADR-001 is G2-bound, so a change of line also needs a CR (BR-051).

| Option | What it means | Cost |
|--------|---------------|------|
| A. Keep 3.5 with no OSS patches | No change to ADR-001 or the G2 documents. OWASP Dependency Check (S1-04) will flag CVEs with no free fix. The 127.0.0.1-only exposure reduces the risk, but does not remove it | Patch debt grows every month until G3 |
| B. Keep 3.5 with commercial support | Same code. Patches come from a paid Spring support subscription | Licence cost; not budgeted |
| C. Move to the current 4.x line (new ADR-003 + CR) | Spring Framework 7, Jakarta EE 11, Jackson 3. Gradle 8.14+ and Java 17+ are fine. The move is cheapest **now**: S1-02 has not written any code yet | One ADR and one CR. The documents and contracts stay valid; they are written against HTTP/JSON, not Spring APIs |

**Architect recommendation: C, decided before S1-02 starts.** If the PM chooses A or B, nothing in this task changes. If the PM chooses C, only `spring-boot` and `spring-dependency-management` in `libs.versions.toml` change, plus ADR-003 and the CR.

## 3. Open items (verify on the PM's machine; the build will show it)

1. **Spring Boot patch.** `3.5.7` is the newest 3.5 patch the agent is sure exists. Later 3.5.x patches were released up to the end of OSS support. S1-02 should replace `3.5.7` with the **last 3.5.x on Maven Central** (S1-01 owner: Architect).
2. **Gradle 9.** If Spring Boot 3.5's support for Gradle 9 is confirmed, the wrapper may move to 9.x. The default is 8.14.3.
3. **`@vitejs/plugin-react` 5.0.0.** This version was not found in the legacy lock file or the npm cache. If `npm install` reports a peer conflict with Vite 7.3.6, use the newest 5.x.
4. **Node floor split.** On user machines, the runtime floor stays at Node ≥ 20.9 (BR-033), because the jar ships the built React files. Building the frontend needs ≥ 20.19 / 22.12, which affects only developer machines and CI. If the start script (S1-11) also builds the frontend, its check must use the higher floor. Even lrep-web's own `vitest` already pulls in Vite 7.3.6 (`package-lock.json:10550-10552`).
5. **Gradle wrapper file.** This sandbox refused to write `backend/gradle/wrapper/gradle-wrapper.properties`. S1-02 creates the wrapper with `gradle wrapper --gradle-version 8.14.3` and commits `gradlew`, `gradlew.bat`, `gradle-wrapper.jar` and the properties file. If possible, add `distributionSha256Sum`.

---
> 근거: sprint-1-tasks.md S1-01; ADR-001 (Stack, F-03, Consequences "Watch"); risk-register RISK-014; lrep-web `package.json:6-8`, `package-lock.json` (lines cited above, reference `dadeda939f05`). Live spring.io / npm / Gradle pages were not read (no web access in this run).

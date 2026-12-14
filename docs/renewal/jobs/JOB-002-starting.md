---
id: JOB-002
title: Starting
status: specified
source: group:starting
group: starting
domain: starting
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-01, TC-001-02, TC-001-05]
---

> Epic for the menu group **1 Starting** (REQUIREMENTS-SPEC §5.1, E-02). Screens: Setup page (first run), Setup & settings, Team & sharing (Projects is later). Routes: 부록 C "Setup" (11) and "Settings and machine" (4). Legacy read through the masked copy only.

## Behavior today

- First run opens Setup: name, *Renew a legacy project*, legacy folder picker, *Create workspace and analyze* → `lrep init` then `lrep analyze` with progress (`README.md:28`).
- The workspace is suggested beside the legacy as `<legacy>-renewal`; the legacy stays read-only (`src/app/api/setup/suggest/route.ts:15-16`).
- `lrep init` copies the agent kit and `CLAUDE.md` into the workspace (`README.md:10`).
- Settings (name, Claude Code command, budget per run, workspace switch) are saved in `~/.lrep/settings.json`; a Setup chip lists what the machine still needs (`README.md:29,37`).
- LREP trusts the workspace for Claude Code without a terminal step (`README.md:39`, `src/lib/server/claude-trust.ts:35`).
- The Team Lead keeps the roster and assigns Epic owners and reviewers; the team shares through git (`README.md:31`).

## Acceptance criteria

- REQ-F-SETUP-001: The Setup page creates the workspace and starts the analysis with progress.
- REQ-F-SETUP-002: The workspace is created beside the legacy; the legacy stays read-only.
- REQ-F-SETUP-003: Creating a workspace copies the agent kit and CLAUDE.md into it.
- REQ-F-SETUP-004: Setup & settings are saved in ~/.lrep/settings.json with a Setup chip of open items.
- REQ-F-SETUP-005: LREP trusts the workspace for Claude Code (~/.claude.json).
- REQ-F-TEAM-001: Team & sharing keeps the roster, Epic owners and reviewers; sharing through git.
- REQ-C-KIT-001: The agent kit copy is kept (approved exception).
- REQ-NF-USE-001: A new user creates and analyses a first workspace in 15 minutes or less.
- REQ-NF-COMPAT-001: Windows 11 and macOS 14+, paths with spaces.

## Tests

- TC-001-01, TC-001-02 (path with spaces on Windows 11), TC-001-05 (parity of the 15 Setup / Settings routes).

## Design

- Pages: Setup, Setup & settings, Team & sharing. Contracts: 15 routes (skill 03 / G2).

## Not carried over

- None in this Epic. (Projects screen is later — REQ-F-LATER-002.)

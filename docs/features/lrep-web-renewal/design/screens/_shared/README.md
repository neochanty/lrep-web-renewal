# Shared mock base

The screen mocks (`../<slug>/mock.html`) load these files so that every mock uses the same lrep-web design tokens, Tailwind preset and app shell. They are design documents, not application code (no code before G2).

| File | What it is | Source in the legacy baseline (Worklyn reference `lrep-web`, commit `5e92767`, CR-001) |
|------|------------|------|
| `tokens.css` | CSS variables for colour, type, radius, spacing, sizes, shadows, z-index and motion. Copied unchanged. | `src/styles/tokens.css:1-138`, generated from `design/tokens.json` by `scripts/build-tokens.mjs` (`design/tokens.json:2`) |
| `tailwind-config.js` | The preset's `theme` as a Tailwind Play CDN config (breakpoints `md` 768, `lg` 1280; colours, type scale, radius, spacing, sizes, shadows, z-index). Generated from the preset, values unchanged. | `design/tailwind.preset.cjs:1-225`; used by `tailwind.config.cjs:3` with the container-queries plugin (`tailwind.config.cjs:6`) |
| `base.css` | Body, focus ring, `.icon`, `.skeleton`, `.restricted-hatch`, `.sr-only-focusable`, the shimmer and ping keyframes. | `src/styles/globals.css:15-81` |
| `shell.js` | Draws the `(app)` shell around a mock: skip link, Sidebar (sections, parts, items, adornments, footer), TopBar, and the `<main>` offsets. Also adds the **mock state switcher** (marked "not part of the screen"). | `src/app/(app)/layout.tsx:21-31`, `src/components/shell/Sidebar.tsx:18-201`, `src/components/shell/TopBar.tsx:20-79`, nav `src/lib/server/workspace-adapter.ts:166-204`, hrefs `src/lib/routes.ts:1-3` |

## Differences from the legacy, on purpose

- **Icon font**: the legacy ships a local subset font "LREP Icons" (`src/styles/globals.css:7-13`, `public/fonts/lrep-icons.woff2`). The mocks load Material Symbols Outlined from Google Fonts with the same ligature names. The renewal ships the local subset again (no external font at runtime; 127.0.0.1 only).
- **Tailwind**: the mocks use the Tailwind Play CDN (3.4.17) so they open without a build. The renewal (ADR-001: React 19 + Vite + Tailwind 3.4) uses the preset through `tailwind.config` at build time.
- **375 px top bar**: below 640 px the word "Blocking" on the blocking chip is kept for screen readers only, and the bar's gap and padding are tighter, so the bar reflows without horizontal scroll (WCAG 1.4.10). The legacy already hides "Unknowns" below `xl` (`TopBar.tsx:53`). Everything else in the shell matches the legacy.
- **Collapsed sidebar** (56 px, `ShellContext.tsx:44`) and the route search (`RouteSearch.tsx`, shown from `xl`) are not drawn.
- **Sample data only**: project `sample-shop`, user "Sample Lead", counts and badges are invented.

## Checking a mock

Each mock was rendered in headless Chrome inside iframes 1280, 768 and 375 px wide and checked for page-level horizontal overflow (none allowed), then inspected by screenshot.

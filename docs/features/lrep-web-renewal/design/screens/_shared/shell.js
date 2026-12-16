/*
 * Shared app shell for the screen mocks (design only, sample data only).
 *
 * Draws the legacy (app) shell around a mock's <main> content:
 *   - skip link            lrep-web src/app/(app)/layout.tsx:23
 *   - Sidebar               src/components/shell/Sidebar.tsx:95-201 (sections, parts, adornments, footer)
 *   - nav items + order     src/lib/server/workspace-adapter.ts:166-204 (labels, icons, sections, parts)
 *   - hrefs                 src/lib/routes.ts:1-3 (project-dashboard -> /status, others -> /<slug>)
 *   - TopBar                src/components/shell/TopBar.tsx:20-79
 *   - main                  src/app/(app)/layout.tsx:26-28 (pt-topbar, md:pl-[--sidebar-w])
 *
 * Usage in a mock:
 *   <body data-active="start-here">  ... <main id="main"> ... </main>
 *   <script src="../_shared/shell.js"></script>
 *
 * Mock state switcher: any element with data-state="<name>" is shown only when that state is picked.
 * Declare the states with <body data-states="loaded,empty,loading,error">. The first one is the default.
 * The switcher bar is labelled as a mock control and is not part of the designed screen.
 *
 * Breakpoints follow the preset (design/tailwind.preset.cjs:4-9): md 768px, lg 1280px.
 *   < 768px  sidebar is an off-canvas drawer opened by the menu button (Sidebar.tsx:97-104, TopBar.tsx:22-31)
 *   >= 768px sidebar is fixed at 240px (the 56px collapsed variant is not drawn in the mocks)
 */
(function () {
  'use strict';

  // Sample adornments only. Labels, icons, sections, parts and order are the legacy's (workspace-adapter.ts:166-204).
  var NAV = [
    { id: 'pinned', label: 'Overview', plain: true, items: [
      { slug: 'start-here', label: 'Workflow', icon: 'task_alt', adorn: { kind: 'dot', tone: 'info' } },
      { slug: 'project-dashboard', label: 'Status report', icon: 'dashboard', adorn: { kind: 'live' } },
      { slug: 'my-work', label: 'My work', icon: 'checklist' },
    ] },
    { id: 'starting', icon: 'settings', label: 'Starting', n: 1, stage: { state: 'done', done: 3, total: 3 }, items: [
      { slug: 'settings', label: 'Setup & settings', icon: 'settings' },
      { slug: 'team', label: 'Team & sharing', icon: 'hub' },
      { slug: 'projects', label: 'Projects', icon: 'folder_supervised' },
    ] },
    { id: 'processing', icon: 'construction', label: 'Processing', n: 2, stage: { state: 'now', done: 4, total: 13 }, items: [
      { slug: 'menu-groups', part: 'Understand · 3/4', label: 'Menu groups & scope', icon: 'account_tree', adorn: { kind: 'dot', tone: 'success' } },
      { slug: 'renewal-start', label: '12 start questions', icon: 'description' },
      { slug: 'legacy-analysis-results', label: 'Routes & call chains', icon: 'alt_route', adorn: { kind: 'count', value: 142 } },
      { slug: 'security-compliance-audit', label: 'Risks & security', icon: 'security', adorn: { kind: 'alert-count', value: 2 } },
      { slug: 'unknowns-and-decisions', part: 'Decide & specify · 1/3', label: 'Owner decisions', icon: 'verified_user', iconTone: 'danger', adorn: { kind: 'alert-count', value: 1 } },
      { slug: 'business-jobs-explorer', label: 'Epics & jobs', icon: 'view_kanban', adorn: { kind: 'count', value: 8 } },
      { slug: 'coverage', label: 'Legacy coverage', icon: 'checklist' },
      { slug: 'screens', part: 'Design · 0/6', label: 'Screen designs', icon: 'web' },
      { slug: 'contracts', label: 'API contracts', icon: 'data_object' },
      { slug: 'design', label: 'Stack & plans', icon: 'architecture' },
      { slug: 'target-architecture-draft', label: 'Target architecture', icon: 'layers' },
      { slug: 'gates', label: 'Gates & signatures', icon: 'approval' },
      { slug: 'build', part: 'Build', label: 'Build', icon: 'construction' },
      { slug: 'parity', label: 'Parity', icon: 'compare_arrows' },
    ] },
    { id: 'final', icon: 'rocket_launch', label: 'Final', n: 3, stage: { state: 'later', done: 0, total: 4 }, items: [
      { slug: 'delivery', label: 'Delivery & proof', icon: 'verified' },
      { slug: 'ci-cd-pipelines', label: 'Quality gates', icon: 'fact_check' },
      { slug: 'ship-quality-report', label: 'Ship readiness & release', icon: 'speed' },
      { slug: 'harness', label: 'Standard check', icon: 'rule' },
    ] },
    { id: 'tools', icon: 'smart_toy', label: 'Agents & runs', tools: true, items: [
      { slug: 'console', label: 'Agent console', icon: 'smart_toy' },
      { slug: 'runs', label: 'Runs monitor', icon: 'monitoring', adorn: { kind: 'dot', tone: 'info' } },
      { slug: 'schedule', label: 'Schedule', icon: 'schedule' },
    ] },
  ];

  var TONE_FILL = { info: 'bg-info', success: 'bg-success', warning: 'bg-warning', danger: 'bg-danger' };
  var href = function (slug) { return slug === 'project-dashboard' ? '/status' : '/' + slug; };
  var esc = function (s) { return String(s).replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); };
  var icon = function (name, cls) { return '<span class="icon text-[16px] ' + (cls || '') + '" aria-hidden="true">' + name + '</span>'; };

  function adornment(a, active) {
    if (!a) return '';
    switch (a.kind) {
      case 'count': return '<span class="min-w-[1.25rem] rounded-full px-1.5 text-center font-mono text-mono-sm ' + (active ? 'bg-surface text-nav-active-text' : 'bg-nav-hover text-nav-text-item') + '">' + a.value + '</span>';
      case 'live': return '<span class="rounded px-1.5 font-mono text-mono-sm font-semibold uppercase ' + (active ? 'bg-surface text-nav-active-text' : 'bg-nav-hover text-nav-accent') + '">Live</span>';
      case 'alert-count': return '<span class="rounded bg-danger px-1.5 font-mono text-mono-sm font-semibold text-text-inverse">' + a.value + ' blocking</span>';
      case 'dot': return '<span class="relative inline-flex h-2 w-2 shrink-0 rounded-full ' + TONE_FILL[a.tone] + '" aria-hidden="true"></span>';
    }
    return '';
  }
  function adornmentText(a) {
    if (!a) return '';
    if (a.kind === 'alert-count') return ', ' + a.value + ' blocking';
    if (a.kind === 'count') return ', ' + a.value;
    if (a.kind === 'dot') return ', needs attention';
    return '';
  }

  function sidebar(active) {
    var activeSection = null;
    NAV.forEach(function (s) { s.items.forEach(function (it) { if (it.slug === active) activeSection = s.id; }); });
    var html = '<aside id="app-sidebar" aria-label="Sidebar" class="fixed inset-y-0 left-0 z-sidebar flex w-sidebar flex-col border-r border-nav-line bg-nav-bg text-nav-text transition-transform duration-200 -translate-x-full md:translate-x-0">';
    html += '<div class="flex h-topbar shrink-0 items-center gap-sm border-b border-nav-line bg-nav-bg-raised px-md">'
      + '<div class="flex h-8 w-8 shrink-0 items-center justify-center rounded bg-nav-accent text-text-inverse" aria-hidden="true"><span class="text-label-md font-bold">L</span></div>'
      + '<div class="min-w-0"><div class="flex items-center gap-xs"><span class="text-headline-sm font-bold text-nav-text">LREP</span><span class="rounded bg-nav-hover px-1.5 font-mono text-mono-sm text-nav-text-item">v0.9.0</span></div>'
      + '<div class="truncate text-label-sm uppercase text-nav-text-muted">Legacy Renewal Platform</div></div></div>';
    html += '<nav aria-label="Primary" class="min-h-0 flex-1 overflow-y-auto px-sm py-md"><div class="space-y-1">';
    NAV.forEach(function (s, i) {
      // Sidebar.tsx:88-92: plain and current sections are open; stage "now" is open; tools fold by default.
      var open = s.plain || s.id === activeSection || (!s.tools && s.stage && s.stage.state === 'now');
      html += '<section aria-labelledby="nav-' + s.id + '" class="' + (i > 0 ? 'mt-1.5 border-t border-nav-line pt-1.5 ' : '') + (s.tools ? 'mt-3' : '') + '">';
      if (s.plain) {
        html += '<h2 id="nav-' + s.id + '" class="sr-only">' + esc(s.label) + '</h2>';
      } else {
        var st = s.stage;
        var badge = s.n
          ? '<span class="flex h-6 w-6 shrink-0 items-center justify-center rounded-full text-label-md font-bold ' + (st && st.state === 'done' ? 'bg-success text-text-inverse' : st && st.state === 'now' ? 'bg-nav-accent text-text-inverse' : 'border border-nav-text-muted text-nav-text-muted') + '" aria-hidden="true">' + (st && st.state === 'done' ? icon('check') : s.n) + '</span>'
          : icon(s.icon, 'ml-0.5 mr-0.5 text-nav-text-muted');
        html += '<h2 id="nav-' + s.id + '"><button type="button" data-nav-toggle="' + s.id + '" aria-expanded="' + open + '" aria-controls="nav-list-' + s.id + '" class="flex h-10 w-full items-center gap-sm rounded-md px-xs text-left text-body-md font-semibold hover:bg-nav-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-nav-accent ' + (st && st.state === 'now' ? 'bg-nav-bg-raised text-nav-text' : s.tools ? 'text-nav-text-muted' : 'text-nav-text-item') + '">'
          + badge + '<span class="min-w-0 flex-1 truncate">' + esc(s.label) + '</span>'
          + (st ? '<span class="font-mono text-mono-sm font-normal ' + (st.state === 'now' ? 'text-nav-accent' : 'text-nav-text-muted') + '">' + st.done + '/' + st.total + '</span>' : '')
          + icon(open ? 'expand_less' : 'expand_more', 'text-nav-text-muted') + '</button></h2>';
      }
      html += '<ul id="nav-list-' + s.id + '" class="space-y-0.5 ' + (s.plain ? '' : 'mb-1 ml-[15px] border-l border-nav-line pl-[10px]') + '"' + (open ? '' : ' hidden') + '>';
      s.items.forEach(function (it) {
        var a = it.slug === active;
        if (it.part) html += '<li aria-hidden="true" class="px-sm pb-0.5 pt-1.5 text-label-sm font-semibold uppercase tracking-wide text-nav-text-muted">' + esc(it.part) + '</li>';
        html += '<li><a href="' + href(it.slug) + '"' + (a ? ' aria-current="page"' : '') + ' class="relative flex h-9 items-center gap-sm rounded-md px-sm text-body-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-nav-accent ' + (a ? 'bg-nav-active font-semibold text-nav-active-text' : 'text-nav-text-item hover:bg-nav-hover hover:text-nav-text') + '">'
          + (a && !s.plain ? '<span class="absolute -left-[13px] top-1/2 h-[10px] w-[10px] -translate-y-1/2 rounded-full bg-nav-accent ring-2 ring-nav-bg" aria-hidden="true"></span>' : '')
          + icon(it.icon, a ? 'text-nav-active-text' : it.iconTone === 'danger' ? 'text-danger' : 'text-nav-text-item')
          + '<span class="min-w-0 flex-1 truncate">' + esc(it.label) + '</span>'
          + '<span class="sr-only">' + esc(adornmentText(it.adorn)) + '</span>'
          + adornment(it.adorn, a) + '</a></li>';
      });
      html += '</ul></section>';
    });
    html += '</div></nav>';
    html += '<div class="shrink-0 space-y-xs border-t border-nav-line bg-nav-bg-raised p-sm">'
      + '<div class="flex items-center justify-between px-xs py-1 font-mono text-mono-sm text-nav-text-item"><span class="flex items-center gap-1.5"><span class="h-2 w-2 rounded-full bg-success" aria-hidden="true"></span>Synced</span><span class="text-nav-text-muted">#5e92767</span></div>'
      + '<div class="flex items-center justify-between rounded bg-nav-bg px-xs py-1 font-mono text-mono-sm"><span class="text-nav-text-muted">Engine:</span><span class="font-semibold text-nav-text">Idle (Ready)</span></div>'
      + '</div></aside>';
    return html;
  }

  function topbar() {
    // TopBar.tsx:20-79. Sample project and user names only.
    // Reflow at 375 px (WCAG 1.4.10): tighter gap/padding below md, a shrinking project link, and the word "Blocking"
    // kept for screen readers only below 640 px (the legacy already drops "Unknowns" below xl, TopBar.tsx:53).
    return '<header class="fixed left-0 right-0 top-0 z-topbar flex h-topbar items-center gap-sm border-b border-border bg-surface px-md md:left-sidebar md:gap-md md:px-lg">'
      + '<button type="button" id="drawer-btn" class="-ml-sm flex h-8 w-8 items-center justify-center rounded text-text-secondary hover:bg-surface-muted md:hidden" aria-expanded="false" aria-controls="app-sidebar" aria-label="Open navigation"><span class="icon text-[20px]" aria-hidden="true">menu</span></button>'
      + '<a href="/settings" title="sample-shop — repo: sample-shop • branch: main · switch in Settings" class="flex min-w-0 max-w-[14rem] shrink items-center gap-xs rounded px-sm py-1 hover:bg-surface-muted"><span class="icon text-[16px] text-brand" aria-hidden="true">folder_supervised</span><span class="truncate text-body-sm font-semibold text-text">sample-shop</span></a>'
      + '<div class="hidden min-w-0 md:block"><span class="inline-flex h-7 items-center gap-1.5 rounded border border-info-border bg-info-surface px-2.5 text-label-md text-info-text"><span class="icon text-[16px]" aria-hidden="true">play_circle</span>Now: Menu groups &amp; scope</span></div>'
      + '<div class="ml-auto flex shrink-0 items-center gap-sm md:gap-md">'
      + '<span class="hidden items-center gap-1.5 text-label-md text-text-secondary lg:flex"><span class="h-2 w-2 rounded-full bg-success" aria-hidden="true"></span>Idle</span>'
      + '<a href="/unknowns-and-decisions" class="flex h-7 items-center gap-1.5 whitespace-nowrap rounded border border-danger-border bg-danger-surface px-2.5 text-label-md text-danger-text hover:bg-danger-surface-soft"><span class="icon text-[16px]" aria-hidden="true">warning</span>1<span class="sr-only sm:not-sr-only">&nbsp;Blocking</span></a>'
      + '<a href="/my-work" aria-label="My work, 3 waiting" class="relative flex h-8 w-8 items-center justify-center rounded text-text-secondary hover:bg-surface-muted hover:text-text"><span class="icon text-[20px]" aria-hidden="true">notifications</span><span class="absolute right-0.5 top-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-danger px-1 font-mono text-mono-sm font-bold leading-none text-text-inverse" aria-hidden="true">3</span></a>'
      + '<a href="/team" title="Sample Lead — Developer" class="flex items-center gap-sm rounded px-1 py-0.5 hover:bg-surface-muted"><span class="flex h-8 w-8 items-center justify-center rounded-full bg-brand-tint text-label-md text-on-brand-tint" aria-hidden="true">SL</span><span class="sr-only">Signed in as Sample Lead (Developer)</span></a>'
      + '</div></header>';
  }

  function stateBar(states) {
    var html = '<div class="mock-bar flex flex-wrap items-center gap-sm border-b border-dashed border-border-strong bg-surface-muted px-lg py-xs text-text-secondary" role="group" aria-label="Mock state switcher (not part of the screen)">'
      + '<span>Mock state:</span>';
    states.forEach(function (s, i) {
      html += '<button type="button" data-mock-state="' + s + '" aria-pressed="' + (i === 0) + '" class="rounded border border-border-strong bg-surface px-sm py-0.5 text-text aria-pressed:border-action aria-pressed:bg-action-tint">' + esc(s) + '</button>';
    });
    return html + '</div>';
  }

  function setState(name) {
    document.querySelectorAll('[data-state]').forEach(function (el) {
      var list = el.getAttribute('data-state').split(/\s+/);
      el.hidden = list.indexOf(name) < 0;
    });
    document.querySelectorAll('[data-mock-state]').forEach(function (b) { b.setAttribute('aria-pressed', String(b.getAttribute('data-mock-state') === name)); });
  }

  function init() {
    var body = document.body;
    var active = body.getAttribute('data-active') || '';
    var main = document.getElementById('main');
    var skip = '<a href="#main" class="sr-only-focusable fixed left-2 top-2 z-toast rounded bg-brand px-3 py-2 text-body-sm font-semibold text-text-inverse">Skip to content</a>';
    var scrim = '<div id="drawer-scrim" class="fixed inset-0 z-sidebar hidden bg-scrim md:hidden" aria-hidden="true"></div>';
    body.insertAdjacentHTML('afterbegin', skip + scrim + sidebar(active) + topbar());
    if (main) {
      main.setAttribute('tabindex', '-1');
      main.classList.add('min-h-screen', 'pt-topbar', 'focus:outline-none', 'md:pl-sidebar');
      var states = (body.getAttribute('data-states') || '').split(',').map(function (s) { return s.trim(); }).filter(Boolean);
      if (states.length) { main.insertAdjacentHTML('afterbegin', stateBar(states)); setState(states[0]); }
    }
    document.addEventListener('click', function (e) {
      var t = e.target.closest && e.target.closest('[data-mock-state],[data-nav-toggle],#drawer-btn,#drawer-scrim');
      if (!t) return;
      if (t.hasAttribute('data-mock-state')) setState(t.getAttribute('data-mock-state'));
      else if (t.hasAttribute('data-nav-toggle')) {
        var list = document.getElementById('nav-list-' + t.getAttribute('data-nav-toggle'));
        var open = t.getAttribute('aria-expanded') !== 'true';
        t.setAttribute('aria-expanded', String(open)); list.hidden = !open;
        t.lastElementChild.textContent = open ? 'expand_less' : 'expand_more';
      } else {
        var side = document.getElementById('app-sidebar'), btn = document.getElementById('drawer-btn'), sc = document.getElementById('drawer-scrim');
        var nowOpen = t.id === 'drawer-btn' ? btn.getAttribute('aria-expanded') !== 'true' : false;
        btn.setAttribute('aria-expanded', String(nowOpen));
        side.classList.toggle('-translate-x-full', !nowOpen); side.classList.toggle('shadow-modal', nowOpen);
        sc.classList.toggle('hidden', !nowOpen);
      }
    });
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') { var b = document.getElementById('drawer-btn'); if (b && b.getAttribute('aria-expanded') === 'true') { b.click(); b.focus(); } }
    });
    window.mockSetState = setState;
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init); else init();
})();

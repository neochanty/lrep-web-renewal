/* Tailwind Play CDN config = lrep-web design/tailwind.preset.cjs:1-225 (theme copied unchanged) + tailwind.config.cjs:3. Load AFTER the CDN script. */
tailwind.config = { theme: {
  "screens": {
    "md": "768px",
    "lg": "1280px",
    "xl": "1536px",
    "2xl": "1920px"
  },
  "extend": {
    "colors": {
      "canvas": "var(--color-canvas)",
      "surface": "var(--color-surface)",
      "surface-muted": "var(--color-surface-muted)",
      "surface-subtle": "var(--color-surface-subtle)",
      "surface-strong": "var(--color-surface-strong)",
      "surface-stronger": "var(--color-surface-stronger)",
      "border": "var(--color-border)",
      "border-strong": "var(--color-border-strong)",
      "text": "var(--color-text)",
      "text-secondary": "var(--color-text-secondary)",
      "text-muted": "var(--color-text-muted)",
      "text-disabled": "var(--color-text-disabled)",
      "text-inverse": "var(--color-text-inverse)",
      "brand": "var(--color-brand)",
      "brand-container": "var(--color-brand-container)",
      "on-brand-container": "var(--color-on-brand-container)",
      "brand-tint": "var(--color-brand-tint)",
      "on-brand-tint": "var(--color-on-brand-tint)",
      "action": "var(--color-action)",
      "action-hover": "var(--color-action-hover)",
      "action-tint": "var(--color-action-tint)",
      "focus-ring": "var(--color-focus-ring)",
      "success": "var(--color-success)",
      "success-surface": "var(--color-success-surface)",
      "success-border": "var(--color-success-border)",
      "success-text": "var(--color-success-text)",
      "warning": "var(--color-warning)",
      "warning-surface": "var(--color-warning-surface)",
      "warning-border": "var(--color-warning-border)",
      "warning-text": "var(--color-warning-text)",
      "danger": "var(--color-danger)",
      "danger-surface": "var(--color-danger-surface)",
      "danger-surface-soft": "var(--color-danger-surface-soft)",
      "danger-border": "var(--color-danger-border)",
      "danger-text": "var(--color-danger-text)",
      "info": "var(--color-info)",
      "info-surface": "var(--color-info-surface)",
      "info-border": "var(--color-info-border)",
      "info-text": "var(--color-info-text)",
      "locked": "var(--color-locked)",
      "skeleton-from": "var(--color-skeleton-from)",
      "skeleton-to": "var(--color-skeleton-to)",
      "scrim": "var(--color-scrim)",
      "nav-bg": "var(--color-nav-bg)",
      "nav-bg-raised": "var(--color-nav-bg-raised)",
      "nav-text": "var(--color-nav-text)",
      "nav-text-item": "var(--color-nav-text-item)",
      "nav-text-muted": "var(--color-nav-text-muted)",
      "nav-hover": "var(--color-nav-hover)",
      "nav-active": "var(--color-nav-active)",
      "nav-active-text": "var(--color-nav-active-text)",
      "nav-line": "var(--color-nav-line)",
      "nav-accent": "var(--color-nav-accent)"
    },
    "fontFamily": {
      "sans": [
        "'Inter Variable'",
        "Inter",
        "ui-sans-serif",
        "system-ui",
        "sans-serif"
      ],
      "mono": [
        "'JetBrains Mono'",
        "ui-monospace",
        "SFMono-Regular",
        "Menlo",
        "monospace"
      ]
    },
    "fontSize": {
      "display-lg": [
        "32px",
        {
          "lineHeight": "40px",
          "letterSpacing": "-0.02em",
          "fontWeight": "700"
        }
      ],
      "headline-xl": [
        "24px",
        {
          "lineHeight": "32px",
          "letterSpacing": "-0.015em",
          "fontWeight": "600"
        }
      ],
      "headline-lg": [
        "20px",
        {
          "lineHeight": "28px",
          "letterSpacing": "-0.01em",
          "fontWeight": "600"
        }
      ],
      "headline-md": [
        "16px",
        {
          "lineHeight": "24px",
          "letterSpacing": "-0.005em",
          "fontWeight": "600"
        }
      ],
      "headline-sm": [
        "14px",
        {
          "lineHeight": "20px",
          "letterSpacing": "0em",
          "fontWeight": "600"
        }
      ],
      "body-lg": [
        "16px",
        {
          "lineHeight": "24px",
          "letterSpacing": "0em",
          "fontWeight": "400"
        }
      ],
      "body-md": [
        "14px",
        {
          "lineHeight": "20px",
          "letterSpacing": "0em",
          "fontWeight": "400"
        }
      ],
      "body-sm": [
        "13px",
        {
          "lineHeight": "18px",
          "letterSpacing": "0.005em",
          "fontWeight": "400"
        }
      ],
      "label-md": [
        "12px",
        {
          "lineHeight": "16px",
          "letterSpacing": "0.02em",
          "fontWeight": "600"
        }
      ],
      "label-sm": [
        "11px",
        {
          "lineHeight": "14px",
          "letterSpacing": "0.04em",
          "fontWeight": "600"
        }
      ],
      "mono-data": [
        "12px",
        {
          "lineHeight": "16px",
          "letterSpacing": "0em",
          "fontWeight": "500"
        }
      ],
      "mono-sm": [
        "11px",
        {
          "lineHeight": "14px",
          "letterSpacing": "0em",
          "fontWeight": "500"
        }
      ]
    },
    "borderRadius": {
      "sm": "2px",
      "DEFAULT": "4px",
      "md": "6px",
      "lg": "8px",
      "xl": "12px",
      "full": "9999px"
    },
    "spacing": {
      "xs": "4px",
      "sm": "8px",
      "md": "12px",
      "lg": "16px",
      "xl": "24px",
      "2xl": "32px",
      "gutter": "16px",
      "gutter-dense": "8px",
      "margin": "24px",
      "topbar": "56px",
      "sidebar": "240px"
    },
    "width": {
      "sidebar": "240px",
      "sidebar-collapsed": "56px"
    },
    "height": {
      "topbar": "56px",
      "control-compact": "32px",
      "control-standard": "38px"
    },
    "boxShadow": {
      "none": "none",
      "popover": "0 4px 6px -1px rgba(15,23,42,0.08), 0 2px 4px -2px rgba(15,23,42,0.06)",
      "modal": "0 20px 25px -5px rgba(15,23,42,0.12), 0 8px 10px -6px rgba(15,23,42,0.08)",
      "chrome": "0 1px 0 0 #dae2fd"
    },
    "zIndex": {
      "topbar": "40",
      "sidebar": "50",
      "popover": "60",
      "modal": "70",
      "toast": "80"
    }
  }
} };

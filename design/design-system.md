# Weight Tracker Design System

This design system documents the current mobile-first visual language for the Weight Tracker web app. The app is built with Vue 3 and Tailwind CSS, with iOS as the primary mobile target.

## Design Direction

Weight Tracker should feel calm, precise, and fast to use. The interface is a personal health utility, so it should prioritize readable numbers, simple forms, clear feedback, and low-friction daily logging over decoration.

The current visual language is:

- Mobile-first dashboard UI
- Emerald as the health/action color
- Slate as the primary content and contrast color
- Soft off-white surfaces with subtle borders
- Large rounded panels and pill controls
- Compact metric cards for scanning progress
- Minimal motion and clear state changes

## Platform Focus

Primary target: iOS Safari and iOS installed web app behavior.

Guidelines:

- Use touch targets of at least `44px` high for primary controls.
- Keep form inputs at `16px` or larger rendered text to avoid iOS zoom on focus.
- Avoid hover-only interactions. Every action must work by tap.
- Keep primary actions reachable and full width inside mobile forms.
- Use sticky headers carefully. Leave enough vertical room for content on small screens.
- Respect safe areas when adding fixed bottom UI later: use `env(safe-area-inset-bottom)`.
- Prefer native form controls for date, time, number, and select fields unless there is a strong reason to replace them.
- Do not rely on dense desktop tables for core workflows. Use stacked cards on mobile.

## Foundations

### Typography

Current font stack:

```css
--font-sans: "Aptos", "Segoe UI", sans-serif;
```

Use the existing stack unless a broader brand refresh is planned.

Type roles:

| Role | Tailwind pattern | Usage |
| --- | --- | --- |
| Page title | `text-3xl font-semibold tracking-tight sm:text-4xl` | Main page heading |
| Section title | `text-xl font-semibold` or `text-2xl font-semibold` | Panel and card group headings |
| Metric value | `text-2xl font-semibold` | Weight and insight values |
| Label eyebrow | `text-xs font-semibold uppercase tracking-[0.24em]` | Small section labels |
| Body text | `text-sm leading-7` | Descriptions and supporting text |
| Helper text | `text-sm text-slate-500` | Dates, notes, empty state copy |

Rules:

- Keep numeric values prominent and close to their labels.
- Use uppercase tracked labels sparingly for page and panel structure.
- Do not use viewport-based font sizing.
- Keep letter spacing at `0` except for existing uppercase labels.

### Color

The app currently uses Tailwind slate, emerald, and rose, plus custom brand tokens in `frontend/src/style.css`.

Core tokens:

```css
@theme {
  --font-sans: "Aptos", "Segoe UI", sans-serif;
  --color-brand-50: #ecfdf5;
  --color-brand-100: #d1fae5;
  --color-brand-500: #10b981;
  --color-brand-600: #059669;
  --color-brand-700: #047857;
  --color-ink-900: #0f172a;
}
```

Usage:

| Purpose | Color/classes |
| --- | --- |
| App background | `#f8fafc`, with soft emerald radial accent |
| Primary text | `text-slate-950`, `text-slate-900` |
| Secondary text | `text-slate-600` |
| Muted text | `text-slate-500` |
| Primary action | `bg-slate-950 text-white` |
| Success/action accent | `bg-emerald-600 text-white` |
| Links | `text-emerald-700 hover:text-emerald-600` |
| Borders | `border-slate-200`, `border-slate-300` |
| Success feedback | `border-emerald-300 bg-emerald-50 text-emerald-800` |
| Error feedback | `border-rose-300 bg-rose-50 text-rose-800` |

Rules:

- Emerald marks health, progress, confirmation, and positive actions.
- Slate marks navigation, primary emphasis, and high-contrast panels.
- Rose is only for errors or destructive feedback.
- Avoid adding more accent colors until the app has a feature that needs them.

### Spacing

The app uses compact mobile spacing with larger desktop breathing room.

Patterns:

| Pattern | Classes |
| --- | --- |
| Page shell | `px-4 pb-16 pt-8 sm:px-6 lg:px-8` |
| Page max width | `max-w-5xl` for main app content |
| Header max width | `max-w-7xl` |
| Vertical page rhythm | `space-y-6` |
| Form rhythm | `space-y-4` |
| Card grid gap | `gap-4` or `gap-5` |
| Card padding | `p-5` for compact cards, `p-6` for larger panels, `p-8` for auth cards |

Rules:

- Default to single-column mobile layout.
- Move to two or three columns at `sm` or `lg` only when the content still scans clearly.
- Keep form fields stacked on mobile.
- Full-width mobile buttons are preferred inside forms.

### Radius

Current radius language:

| Element | Classes |
| --- | --- |
| Buttons and nav pills | `rounded-full` |
| Inputs and list rows | `rounded-2xl` |
| Cards and panels | `rounded-3xl` |
| Auth panel | `rounded-[2rem]` |

Rules:

- Keep pill controls for small actions and navigation.
- Use `rounded-2xl` for tappable row-like surfaces.
- Use `rounded-3xl` only for larger standalone panels and cards.

### Elevation

The app uses subtle shadow mostly for important panels.

Patterns:

```txt
shadow-[0_20px_60px_-45px_rgba(15,23,42,0.35)]
shadow-[0_25px_70px_-45px_rgba(15,23,42,0.75)]
```

Rules:

- Use borders first, shadows second.
- Use stronger shadow only on dark feature panels or important entry points.
- Avoid layered card stacks on small screens.

## Layout System

### App Shell

Current shell:

```vue
<div class="flex min-h-screen flex-col bg-[radial-gradient(circle_at_top_left,#d1fae5_0,#f8fafc_32rem)] text-slate-900">
  <AppHeader />
  <main class="mx-auto w-full max-w-5xl flex-1 px-4 pb-16 pt-8 sm:px-6 lg:px-8">
    <RouterView />
  </main>
  <AppFooter />
</div>
```

Rules:

- Keep the main app centered and constrained.
- Preserve the soft emerald radial background as the main atmosphere.
- Do not add decorative background shapes.
- Page sections should be unframed layouts unless the content is a real panel, form, metric card, or list item.

### Responsive Layout

Mobile first:

- Base styles are for phones.
- `sm:` enhances phone landscape and small tablets.
- `md:` may introduce denser navigation or multi-column form layout.
- `lg:` may introduce dashboard split layouts.

Recommended grid patterns:

```html
<!-- Metric grid -->
<div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">

<!-- Dashboard split -->
<div class="grid gap-5 lg:grid-cols-[0.9fr_1.1fr]">

<!-- Form row on larger screens only -->
<form class="grid gap-4 md:grid-cols-[1fr_1fr_1.4fr_auto]">
```

## Components

### Header

Use a sticky translucent header:

```html
<header class="sticky top-0 z-50 border-b border-white/60 bg-white/75 backdrop-blur-xl">
```

Rules:

- Brand mark remains compact: `44px` square minimum.
- Desktop navigation may use a pill group.
- Mobile navigation wraps below the main header row.
- Auth actions and language switching must remain tappable and not crowd the brand.

### Buttons

Current variants:

| Variant | Classes | Usage |
| --- | --- | --- |
| Primary | `bg-slate-950 text-white hover:bg-slate-800 disabled:bg-slate-300` | Default primary action |
| Success | `bg-emerald-600 text-white hover:bg-emerald-500 disabled:bg-emerald-300` | Save/create health data |
| Secondary | `border border-slate-300 text-slate-700 hover:border-slate-400 hover:text-slate-950` | Cancel, edit, logout, secondary navigation |

Base:

```txt
rounded-full px-4 py-2 text-sm font-semibold transition disabled:cursor-not-allowed
```

Rules:

- Use full-width buttons in mobile forms.
- Disable buttons during pending saves or auth requests.
- Keep button labels short.
- Destructive actions can use secondary styling until a dedicated destructive variant is added.

### Inputs

Current input:

```txt
w-full rounded-2xl border border-slate-300 px-4 py-3 text-sm text-slate-950 outline-none transition focus:border-emerald-500
```

Rules:

- Keep labels visible. Do not rely on placeholder-only labels.
- Use native `number`, `datetime-local`, `password`, and `select` where appropriate.
- On iOS, ensure input text renders at least `16px` if zoom-on-focus becomes an issue.
- Keep validation messages close to the form or field.

### Page Header

Use for every main route:

```html
<PageHeader
  :label="..."
  :title="..."
  :description="..."
/>
```

Rules:

- Label sets context.
- Title states the page or task.
- Description explains what the user can do or learn.
- Keep descriptions short on mobile.

### Cards and Panels

Standard metric card:

```html
<article class="rounded-3xl border border-slate-200 bg-white p-5">
  <p class="text-xs font-semibold uppercase tracking-[0.24em] text-slate-500">Label</p>
  <p class="mt-3 text-2xl font-semibold text-slate-950">Value</p>
  <p class="mt-1 text-sm text-slate-500">Helper</p>
</article>
```

Dark feature panel:

```html
<article class="rounded-3xl bg-slate-950 p-6 text-white">
```

Rules:

- Metric cards should be scan-friendly and consistent.
- Dark panels should be used sparingly for a key action or key insight.
- Do not put cards inside cards.

### Lists

Use card rows for recent entries and weekly averages:

```html
<div class="rounded-2xl bg-slate-50 px-4 py-3">
```

Rules:

- Keep weight, date, and note in a predictable order.
- Truncate long notes when the list is a preview.
- Use full edit forms only after an item enters edit mode.

### Feedback Banners

Use `FeedbackBanner` for success and error states.

Success:

```txt
border-emerald-300 bg-emerald-50 text-emerald-800
```

Error:

```txt
border-rose-300 bg-rose-50 text-rose-800
```

Rules:

- Show feedback near the page header or related form.
- Use clear human-readable API errors when possible.
- Do not use banners for neutral helper copy.

### Empty States

Current pattern:

```html
<article class="rounded-3xl border border-dashed border-slate-300 bg-white/70 p-8 text-center">
```

Rules:

- Empty states should explain the absence and guide the next action.
- Keep copy short.
- Add an action only when the next step is obvious.

## Interaction States

Required states:

- Loading: disable the active submit button and change its label.
- Success: show a success banner and refresh affected data.
- Error: show an error banner without clearing user-entered form data.
- Empty: show an empty state instead of blank space.
- Authenticated and unauthenticated: header actions must adapt clearly.

Focus states:

- Inputs and selects use `focus:border-emerald-500`.
- Buttons should retain browser focus outlines unless custom focus rings are added.
- Any future custom focus style must be visible on iOS and desktop keyboard navigation.

## Accessibility

Rules:

- All form fields need visible labels.
- Buttons need clear text labels.
- Keep contrast strong: slate text on white, white text on slate, emerald buttons with white text.
- Do not communicate success or error by color alone.
- Preserve `sr-only` labels for icon-only or compact controls.
- Maintain logical heading order on every route.
- Avoid tiny tap targets, especially in header navigation.

## Content Style

Voice:

- Calm
- Direct
- Useful
- Personal but not motivational

Formatting:

- Use kilograms consistently as `kg`.
- Use signed changes for deltas: `+0.25 kg`, `-0.25 kg`.
- Dates can use locale-aware browser formatting.
- Prefer short labels: `Latest`, `Change`, `4-week`, `Trend`.

## Implementation Notes

Current shared frontend files:

- `frontend/src/style.css` contains Tailwind theme tokens and app base styles.
- `frontend/src/components/ui/Button.vue` defines button variants.
- `frontend/src/components/ui/TextInput.vue` defines labeled inputs.
- `frontend/src/components/ui/PageHeader.vue` defines page intro hierarchy.
- `frontend/src/components/ui/FeedbackBanner.vue` defines success and error banners.
- `frontend/src/components/layout/AppHeader.vue` defines responsive navigation.

When adding UI:

1. Start with mobile layout.
2. Use existing shared components first.
3. Reuse the current emerald/slate palette.
4. Prefer simple grids, stacked cards, and native inputs.
5. Add responsive enhancements only after the base mobile layout works.
6. Keep new component states explicit: loading, empty, success, error, disabled.

## Future Token Candidates

If the app grows, these values should be promoted into reusable CSS variables or component classes:

```css
:root {
  --app-bg: #f8fafc;
  --app-ink: #0f172a;
  --app-brand: #059669;
  --app-brand-soft: #d1fae5;
  --app-border: #e2e8f0;
  --app-panel: #ffffff;
  --app-radius-input: 1rem;
  --app-radius-card: 1.5rem;
  --app-radius-auth: 2rem;
  --app-touch-target: 44px;
}
```

Do not introduce these variables until they reduce real duplication or make a broader redesign easier.

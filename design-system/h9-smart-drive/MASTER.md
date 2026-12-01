# H9 Smart Drive — Automotive Design System

## Direction

Premium · Minimal · Elegant · Automotive · Borderless · Balanced · Functional.

The interface is composed as a calm vehicle cockpit, not a collection of Android cards. The home screen uses one open spatial scene: speed and prayer information, a photorealistic H9 vehicle with floating tire readings, vehicle controls, operational metrics, and a stable bottom navigation bar.

## Color tokens

| Role | Dark | Light |
|---|---|---|
| Background | `#08090B` | `#F7F8FA` |
| Secondary background | `#14161A` | `#FFFFFF` |
| Ambient gradient | `#292D34` | `#DDE1E6` |
| Primary text | `#F5F5F7` | `#15181D` |
| Secondary text | `#9298A1` | `#6B7280` |
| Divider | `#292D33` | `#E2E5E9` |
| Accent | `#4599E8` | `#2563EB` |
| Success | `#34C759` | `#15803D` |
| Warning | `#FFB340` | `#B45309` |
| Critical | `#FF453A` | `#DC2626` |

## Typography

- Arabic: IBM Plex Sans Arabic, regular/medium/semibold.
- English and numerics: platform Roboto/sans-serif.
- Live readings use tabular numerals (`tnum`) to prevent layout movement.
- Arabic copy always keeps numeric values in Latin digits (`0–9`).
- Primary readings use medium or semibold weights; thin weights are not used in driving views.

## Layout and interaction

- Landscape-first, designed around 1920×1080 and adaptive within the Android Automotive content area.
- 4/8dp spacing rhythm with larger 16/24/32dp section intervals.
- Minimum Android touch target: 48dp; principal in-car controls use 76dp for safer use while driving.
- Home is the only visual hero. Diagnostic and detail pages use quiet contained surfaces.
- Floating tire readings have no cards or heavy outlines.
- Borders are 1dp dividers only. No neon, heavy glow, strong gradients, or decorative motion.
- All navigation and controls retain text labels; color is never the only state indicator.

## Component rules

- Navigation: fixed bottom bar, icon plus label, active item uses accent tint and a subtle accent wash.
- Buttons: rounded 16–20dp, clear enabled/disabled states, no shape-changing animation.
- Status surfaces: secondary background only where grouping improves scanability.
- Icons: one Material icon family with consistent 22–24dp size.
- Dialogs: native Material dialogs for system-critical update and door-confirmation flows.

## Driving-safety rules

- Speed, gear, fuel, vehicle state, and next prayer remain glanceable without scrolling.
- No automatic or looping animation.
- Destructive/safety-sensitive door commands retain confirmation and OEM permission gates.
- Controls stay disabled while unavailable and continue to expose the existing diagnostic reason.

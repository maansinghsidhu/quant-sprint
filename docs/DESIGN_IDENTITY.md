# QuantSprint — Design Identity & Visual Contract

## 1. Brand Archetype: **Swiss Financial Terminal**
QuantSprint (`com.northfield.quantsprint`) is engineered as a zero-distraction quantitative instrument for management consulting case interviews, trading desk mental-math drills, and rapid Fermi market-sizing breakdowns. Every surface looks and responds like a precision Swiss terminal: strict 8dp architectural spacing, hairline 1dp structural dividers, crisp `10dp`–`12dp` chamfered card radii, zero decorative fluff, and tabular monospace telemetry.

## 2. Verified Color System (WCAG AA `>= 4.5:1` Contrast)
Material You dynamic color is available as an **optional toggle in Settings (default OFF)** so QuantSprint's Swiss Financial Terminal palette defines the first launch and store presence.

### Light Palette (`SwissPaper`)
- **Background:** `#F7F8FA` (Cool Swiss Vellum)
- **Surface:** `#FFFFFF` (Crisp Card Sheet)
- **SurfaceVariant:** `#EAEFF5` (Hairline Panel)
- **OnBackground / OnSurface:** `#0B1220` (Deep Terminal Ink — contrast `16.4:1` on `#FFFFFF`, `15.5:1` on `#F7F8FA`)
- **OnSurfaceVariant:** `#414E66` (Slate Metadata — contrast `7.9:1` on `#FFFFFF`)
- **Primary:** `#0055D4` (Quant Cobalt — `6.5:1` with `#FFFFFF` onPrimary; `#0066FF` signature accent for strokes/sparklines/borders)
- **PrimaryContainer / OnPrimaryContainer:** `#DCE8FF` / `#002B73` (`10.2:1`)
- **Secondary:** `#007A52` (Precision Emerald — `5.3:1` on `#FFFFFF`; `#00B87C` bright telemetry fill)
- **SecondaryContainer / OnSecondaryContainer:** `#D4F5E8` / `#003D27` (`11.4:1`)
- **Tertiary / Warning:** `#B45309` (`5.0:1` on `#FFFFFF`)
- **Error:** `#B91C1C` (`6.4:1` on `#FFFFFF`)
- **Outline / Hairline:** `#CBD5E1`

### Dark Palette (`MidnightTerminal`)
- **Background:** `#0C1117` (Obsidian Terminal)
- **Surface:** `#131A24` (Elevated Console)
- **SurfaceVariant:** `#1C2634` (Keypad Keycap)
- **OnBackground / OnSurface:** `#F1F5F9` (`16.7:1` on `#0C1117`)
- **OnSurfaceVariant:** `#9FB0C7` (`7.8:1` on `#131A24`)
- **Primary:** `#4D94FF` (`6.5:1` on `#0C1117`, `#00205C` onPrimaryContainer, `#0066FF` accent fills with `#FFFFFF` `4.7:1`)
- **Secondary:** `#00B87C` (`7.7:1` on `#0C1117`)
- **Tertiary / Warning:** `#F59E0B` (`8.9:1` on `#0C1117`)
- **Error:** `#F87171` (`6.7:1` on `#0C1117`)
- **Outline / Hairline:** `#2A3648`

## 3. Typography & Tabular Numerals (`tnum`)
- **Display & Headings:** Geometric Grotesk (`FontFamily.SansSerif` / Space Grotesk weights: SemiBold `600`, Bold `700`, tight tracking `-0.02em`).
- **Telemetry, Timers, Prompts & Keypad:** Monospace (`FontFamily.Monospace` / JetBrains Mono characteristics) with **`fontFeatureSettings = "tnum"`** enforced across all countdown timers, response latency readouts (`ms`), score counters, keypad keys, and Fermi node values so digits never jitter horizontally mid-sprint.
- **150% `fontScale` Resilience:** All prompt containers, mode chips, keypad rows, and Fermi node cards wrap or adapt cleanly up to `1.5x` system font scaling without horizontal clipping or overlapping.

## 4. Navigation Paradigm: **Zero-Chrome Rapid-Fire Keypad Arena**
- **Cold-Start Instant Value:** Launches straight into the **Arena** with zero login wall, zero onboarding carousel, and zero ad banners.
- **Auto-Collapsing Chrome:** During an active timed sprint (`60s` / `120s` / `Custom`), the bottom navigation rail collapses automatically so 100% of screen height is dedicated to the **Prompt Terminal**, **Live Latency Sparkline Canvas**, and **Tactile Numeric Keypad**.
- **Four Primary Workspaces:**
  1. `Arena` — Rapid-fire Zetamac, `% Delta`, `CAGR`, and `Fraction → Decimal` timed sprints + instant post-sprint diagnostic debrief.
  2. `Fermi` — Interactive market-sizing tree builder (Top-Down & Bottom-Up templates, unit validation, live hierarchical `Canvas` node tree).
  3. `Lab` — Operation × Difficulty latency heatmap, Firebase AI Logic (`gemini-2.5-flash`) Industry Case Prompt Generator & Bottleneck Diagnostic Coach, and CSV/Text/PDF/Anki exports.
  4. `Settings` — Play Billing v8 Pro upgrade & restore, optional Multi-Tenant Firebase Cloud Sync, Material You & theme toggles, keypad haptics/auto-submit, and Privacy Policy.

## 5. Signature Compose `Canvas` Controls & Haptics
1. **`LatencySparklineCanvas`:** Real-time Compose `Canvas` plotting per-question response time (ms) as a Swiss terminal stepped-area sparkline with a `2,000 ms` benchmark hairline, emerald/amber/crimson outcome markers, and live rolling average indicator.
2. **`TactileNumericKeypad`:** Zero-latency custom numeric keypad (`1..9`, `0`, `.`, `-`, `⌫`, `CLR`, `↵`) with `HapticFeedbackType.TextHandleMove` tactile feedback, Swiss corner registration ticks drawn via `Canvas`, minimum `52dp` touch height, and instant exact-match auto-advance.
3. **`FermiTreeCanvas`:** Interactive Compose `Canvas` node-link tree visualizing root target metric, branch multipliers/divisors, intermediate unit outputs, and active node selection ring.

## 6. Native Android Superpower
- **Jetpack Glance 2×2 Home Screen Widget (`QuantSprintWidget`):** Displays live daily streak, best 60s score, and a 1-tap **`Start 60s`** deep-link action that opens `MainActivity` directly into a live sprint, backed by static `shortcuts.xml` launcher shortcuts.

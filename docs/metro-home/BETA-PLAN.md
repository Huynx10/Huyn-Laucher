# Metro Home Beta — implementation plan (2026-11-27)

Tracking: #50. Branch: `feature/metro-home`. No merge, release or publish without owner approval.

## Guardrails
- Preserve Classic Home exactly as existing default; keep its layouts and persistence independent.
- Reuse the existing App Drawer, Finder, Settings, widgets and app launch pipeline; do not reimplement or change them.
- Do not modify files owned by another active writer without handoff. Verify exact HEAD and CI evidence. Do not claim PASS without successful CI.

## Owner-approved first Beta milestone (2026-11-27)
- Ship the first **installable** Metro Home preview as soon as its essential flow works: Metro/Classic mode switch, usable small/medium/wide square tile layout with vertical scroll, launch apps, swipe left into existing App Drawer.
- Protect Classic Home and existing app functionality; pass CI build, basic smoke tests and Classic regression checks before distributing.
- Defer advanced Live Tile/flip polish and any noncritical refinement until after the first installable Beta.
- **Deliver to Google Drive, not OneDrive.** Intended folder: `Huyn Launcher/Metro Home/Preview Builds`; confirm its location and write access before upload. Report Google Drive link plus GitHub Actions run/artifact URL, commit SHA, and test evidence. If Drive upload is blocked, share only the verified Actions artifact link and state why.

## Stages and acceptance gates
1. **P0 architecture and baseline:** inventory existing MainActivity/Home state, persistence, gestures, widget integration and CI. Record conflict map and tests; design Metro-only state with explicit opt-in, Classic default. Gate: no behavior change in Classic.
2. **P1 Metro layout:** deterministic packing on a responsive 4-column unit grid (small 1×1, medium 2×2, wide 4×2), tight adjustable gaps, vertical scroll, no overlaps, stable tile order. Current `MetroHomeBeta.kt` is a preliminary component, NOT this gate.
3. **P2 integration:** user-facing Home mode switch, existing app launch and drawer callback, swipe-left gesture coordination, back/navigation. Gate: existing drawer remains unchanged and accessible.
4. **P3 editing/persistence:** add/reorder/remove/resize tiles; persist Metro configuration separately; restore after process death/reboot; prevent Classic data migration or overwrite.
5. **P4 fidelity:** Windows 10 Mobile typography, icon alignment, live/flip tile opt-in, animation lifecycle/performance, accessibility and reduced motion. Noncritical for first installable Beta.
6. **P5 QA and preview:** unit/Compose tests for packing, drag, resize, persistence, gesture conflicts, Classic regression when implemented; GitHub Actions exact SHA successful; provide artifact and SHA; owner performs device UAT.

## Reporting and execution
- Each scheduled check: inspect live issue #50, branch HEAD/diff, CI and open PRs; report completed vs blocked, next task, and evidence links.
- If authenticated GitHub code-write access is available and there is no overlapping writer, implement one bounded micro-sprint on the isolated branch, including tests; verify the resulting commit and CI state.
- Never assume scheduler has a persistent coding executor; if no executor or CI, explicitly report blocker.
- Existing hourly APK watcher remains responsible for announcing verified preview artifacts; avoid duplicate alerts.

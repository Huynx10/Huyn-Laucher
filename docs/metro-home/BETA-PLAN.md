# Metro Home — standalone product plan

Owner decision 2026-12-02 supersedes optional-mode proposals: build a separate Metro Home app using the existing Classic launcher platform. No Classic/Metro switch. Do not include F3 PR49 in this delivery.

## Product contract
- Separate application ID and storage; install alongside Classic, never migrate or overwrite its data automatically.
- Reuse installed-app discovery, exact component/profile launch, native widget host, All Apps A–Z and public system search where suitable.
- Metro Home: responsive four-unit grid, small 1×1 / medium 2×2 / wide 4×2 tiles, vertical scroll, long-press edit, reorder, resize and remove. No permanent page title or edit controls outside editing.
- Minimal settings; no fabricated apps/live content, private Samsung APIs, background animations or services added.
- Save edits and handle missing apps, cancellation, process restart and empty layouts without destroying data.

## Implementation and validation
1. Independent app identity, layout model/store and deterministic packing with unit tests.
2. Wire real apps, icons, launch and existing drawer into the standalone Home; compact editing and persistence.
3. Reuse provider widget lifecycle/configuration safely; regression review of permissions, data and gestures.
4. Exact-SHA lint/unit/build and independent review; isolated preview APK, checksum, provenance and Google Drive delivery (or verified GitHub artifact if Drive unavailable).
5. Physical device testing belongs to the owner; no ADB/scrcpy, no inferred battery/performance improvement. Noncritical Live Tile animation polish follows a usable preview.

No public release or main merge as a side effect of producing the preview. Classic main and F3 remain untouched.

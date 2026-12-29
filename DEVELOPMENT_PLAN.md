# Lexy Client — Development plan

## Identity
- Original Lexy branding and iconography; do not reuse Lunar, Feather or other clients' assets, layouts, logos or source.
- Palette: deep black surfaces, red primary accents, blue secondary accents, with restrained red-to-blue blends.
- Keep contrast, scale and motion consistent across screens.

## Release stages
1. **Foundation and safety:** remove legacy combat automation; preserve existing user configuration where safe; keep Java 17 / Fabric 1.20.1 build green.
2. **HUD core:** reusable widget model, drag editor, per-widget visibility, scale, colors, opacity, positions and profiles.
3. **PvP information:** target information, combat timer, hit/combo counters, item counts, cooldown and durability alerts. These remain observational and do not automate input or alter reach.
4. **Visuals:** viewmodel, crosshair, particles, camera and elytra presentation options where supported by the target version.
5. **Performance:** measured frame-time and memory diagnostics, reversible graphics presets and conservative culling controls.
6. **Compatibility:** isolate version-sensitive mixins and adapters; add automated compile and smoke checks for each supported Minecraft version.

## Acceptance criteria
- A visible control must change a real setting or execute a documented action.
- A module must be tested in-game before being marked complete.
- Configuration changes must be bounded, saved atomically and tolerate missing/older keys.
- Do not claim performance improvements without measurements.
- No KillAura, Reach, AutoClicker, AimAssist, Velocity, AntiKnockback, Fly or automated combat modules.

## Current branch notes
- Red/blue theme presets and accent colors have been introduced.
- Build workflow now includes this development branch.
- The existing 4.2 codebase still contains legacy combat automation classes and old UI references; these are explicitly technical debt and must be removed in the safety stage before a public release.

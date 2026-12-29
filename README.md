# Lexy Client — Development

A Fabric 1.20.1 client-side mod (Java 17). The development branch establishes Lexy's red-and-blue visual identity and prepares a staged, testable expansion of HUD, PvP information, cosmetics and performance tools.

## Installation

Use Fabric Loader + Fabric API and place only `lexy-client-4.2.0.jar` in the selected Minecraft installation's `mods` directory. Use RSHIFT, F8, `/lexy` in-game, or the Lexy title/pause entry point. If the UI does not appear, check whether the game log actually lists `lexy-client 4.2.0` as loaded.

## What's new

- The title is an original dark atmospheric backdrop, with actual navigation into Minecraft's world list, multiplayer, Realms (vanilla fallback), options and Lexy config.
- An original Lexy visual system: dark surfaces, red/blue accents, pictogram module cards, searchable categories, favorites, clear action states, advanced settings drawer and compact layouts.
- 32 hand-drawn original vector icons packaged as a single atlas, a rebuilt Lexy mark, seven persisted themes, and a functional profile save/load/delete flow.
- The Dashboard shows FPS, ping, RAM, active modules and session time; Restore Graphics reverses the last video preset applied in this session.
- Cached filtered module lists and settings rows; the GUI does not load images from disk every frame.
- Planned scope excludes automated combat, aim assistance, reach modification, knockback manipulation and other unfair multiplayer advantages. Legacy combat automation still requires removal before this branch can be considered compliant.

Read `LEEME_ES.md` and `RELEASE_NOTES.md` for details. This is not a substitute for gameplay testing on a target device and there are no fabricated FPS benchmarks.

## Validation

``gradle build` is checked using GitHub Actions on the development branch; interactive in-game validation remains necessary. If Minecraft does not recognize the mod, `latest.log` is the authoritative diagnostic.

## Monochrome HUD / HUD monocromatico
Black and grey only. Compact FPS, Ping, HP and Totems widgets. RCtrl to drag the HUD; -/+ changes size, STYLE cycles flat/outline/text, BG toggles background, SNAP/GRID are optional. Existing widget positions are preserved on upgrade.
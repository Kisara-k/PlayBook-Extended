---
id: 2026-12-13-player-layout-and-speed
title: Larger player cover, plain speed slider, dot decimals
date: 2026-12-13
kind: decision
summary: Portrait cover gets 1.1 of the height against 1 for the controls and 24 dp margins; slider ticks hidden; speeds formatted with Locale.ROOT.
tags: [player, ui, layout]
decided-by: agent
supersedes: []
related: [2026-12-13-bookmark-toasts]
commits: []
---

# Larger player cover, plain speed slider, dot decimals

## Context
The owner compared the player with a screenshot of another build: there the cover filled more of the
width and the controls sat closer together. The speed slider (0.05 steps) drew dozens of tick dots,
and the speed dialog's preset buttons read "1,0x" (hardcoded commas from upstream).
On the layout they wrote "But not exactly that. Use your discretion."

## Decision
- Portrait player: the cover row has weight 1.1 against 1 for the controls, with 24 dp side and 8 dp
  vertical margins. On a 1080x2400 phone the cover is then limited by width (about 88%); shorter
  screens shrink it by height as before. A weight rather than a wrap-content controls column keeps
  the controls' spacing adapting to the screen.
- `MySlider` never draws step ticks (`drawTick` is a no-op); steps still snap.
- Speeds use `speedFormat` (`DecimalFormat` with `Locale.ROOT` symbols) in the dialog, the bottom
  bar and the remaining time, and the preset buttons read 1.0x, 1.5x, 2.0x.
- The repeat button uses the Material icons `Repeat`, `RepeatOn` (all) and `RepeatOneOn` (one), as
  Media3's own repeat button does; the upstream drawables were wide ovals. A redrawn round version was
  rejected by the owner as looking like a plain circle.

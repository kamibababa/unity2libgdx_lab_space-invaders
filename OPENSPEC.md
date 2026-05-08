# OpenSpec: Unity Space Invaders -> libGDX Rebuild

## 1. Document Control
- **Spec ID**: `OS-SI-LIBGDX-001`
- **Version**: `0.1-draft`
- **Status**: `Draft / Awaiting Confirmation`
- **Source Project**: `unity-space-invaders-tutorial-main`
- **Target Stack**: `libGDX (Java)`

## 2. Context and Intent
This spec defines a from-scratch reimplementation of the current Unity Space Invaders game in libGDX, preserving gameplay behavior and tuning where possible, while adopting idiomatic libGDX architecture.

The current Unity project contains these gameplay systems:
- Game flow and scoring (`GameManager.cs`)
- Player control and single active laser (`Player.cs`)
- Invader grid generation, marching, descent, and missile attacks (`Invaders.cs`, `Invader.cs`)
- Projectile movement and collision (`Projectile.cs`)
- Mystery ship spawn cycle and scoring (`MysteryShip.cs`)
- Bunker destructibility by pixel alpha masking (`Bunker.cs`)

## 3. Goals
- Recreate gameplay loop and feel of the original Unity sample.
- Keep behavior parity for score, lives, round reset, and game over flow.
- Implement the same enemy/player interaction model with deterministic update order.
- Deliver in incremental, testable milestones.

## 4. Non-Goals
- No multiplayer/network mode.
- No ECS/framework migration beyond core libGDX patterns.
- No art redesign; reuse existing assets when compatible.
- No platform-specific shipping pipeline in this phase (desktop first).

## 5. Functional Requirements

### FR-01 Game Loop and State
- Game starts in active play state with score `0000` and lives `3`.
- On player death: lives decrement, short delay, new round if lives remain.
- On lives reaching `0`: show game over state; press Enter to restart full game.

### FR-02 Player
- Player moves left/right with keyboard (`A/D`, `Left/Right`).
- Movement clamped to screen bounds.
- Player can fire with `Space` (and optional left mouse parity).
- Only one active player laser at a time.

### FR-03 Invader Formation
- Spawn a `rows x columns` invader grid (default `5 x 11`).
- Horizontal march direction flips at screen edge, then descends by one row step.
- Invader horizontal speed scales with percent killed (curve-based approximation).
- Reaching bottom boundary triggers player death/game progression as in source.

### FR-04 Enemy Attacks
- Missile attack tick runs at fixed spawn interval.
- At each tick, one alive invader has chance to fire based on alive count (`1/alive`).
- No missile spawn when all invaders are dead.

### FR-05 Projectile and Collision
- Laser and missile move at configured speed and direction.
- Projectile destroys itself on valid collision.
- Laser kills invaders and mystery ship.
- Missile/invader collision with player kills player.

### FR-06 Mystery Ship
- Alternates direction each spawn cycle.
- Travels across top lane, despawns offscreen, respawns after cycle delay.
- Grants configured score when destroyed by player laser.

### FR-07 Bunkers (Destructible)
- Bunkers reset each round.
- Projectile impacts carve bunker texture using splat alpha-mask logic.
- Invader touching bunker disables bunker.

### FR-08 UI/HUD
- Display score padded to 4 digits.
- Display current lives count.
- Display game over prompt/overlay when game ends.

## 6. Non-Functional Requirements
- Desktop target: stable at 60 FPS on standard dev machine.
- Deterministic logic update path (fixed-step simulation preferred).
- Clear separation between game state, rendering, and input handling.
- Minimal allocations in core update loop to reduce GC spikes.

## 7. Architecture (libGDX)

### 7.1 Modules
- `core`: all gameplay logic, assets, rendering, input.
- `lwjgl3`: desktop launcher/runtime.

### 7.2 Proposed Packages
- `game`: `SpaceInvadersGame`, config constants.
- `screen`: `GameScreen`.
- `state`: `GameState`, `RoundState`.
- `entity`: `Player`, `Invader`, `InvaderFormation`, `Projectile`, `MysteryShip`, `Bunker`.
- `system`: `CollisionSystem`, `SpawnSystem`, `RenderSystem` (lightweight service classes).
- `ui`: HUD and game-over overlay.
- `asset`: `AssetRegistry` (textures/font loading/disposal).

### 7.3 Data/Update Model
- Axis-aligned bounding box collision for entities.
- Pixel-level bunker damage via `Pixmap` mutation and texture refresh.
- Update order (target): input -> movement -> spawn/AI -> collision -> state transitions -> render.

## 8. Asset Mapping
- Reuse sprites from `Assets/Sprites`.
- Reuse fonts from `Assets/Fonts` when license/format loading is valid in libGDX.
- Build texture regions for animated invaders (`_1`/`_2` frame pairs).

## 9. Milestone Plan (Implementation Phases)

### M1 Foundation
- Bootstrap libGDX project structure.
- Window, camera, viewport, asset loading skeleton.
- Render static background + placeholder HUD.

### M2 Core Playable Slice
- Player movement + single laser rule.
- Invader grid spawn + march + edge descent.
- Basic projectile collision and invader kills.
- Score/lives update and round reset.

### M3 Full Feature Parity
- Mystery ship cycle + scoring.
- Invader missile attack behavior.
- Bunker destructibility with splat masking.
- Game over overlay and restart interaction.

### M4 Polish and Stabilization
- Parameter tuning vs Unity behavior.
- Cleanup memory/disposal paths.
- Regression checklist run and bug fixes.

## 10. Acceptance Criteria
- Gameplay loop is fully playable and restartable.
- Score/lives/game-over behavior matches Unity reference intent.
- Invaders descend and speed up as invaders are eliminated.
- Mystery ship and bunker destruction mechanics both functioning.
- No crash in 10-minute continuous desktop session.

## 11. Risks and Mitigations
- **Risk**: Pixel-damage bunker performance.
  - **Mitigation**: Update only impacted pixmap region and limit texture uploads.
- **Risk**: Feel mismatch from Unity timing differences.
  - **Mitigation**: Externalize tuning constants and iterate in M4.
- **Risk**: Asset coordinate/origin mismatch.
  - **Mitigation**: Centralize transform/origin conventions early in M1.

## 12. Open Decisions for Confirmation
- Keep strict parity with Unity's single-laser limit (`Yes` by default).
- Desktop-first delivery (`Yes`), mobile controls deferred.
- Preserve current art/font assets as-is (`Yes`) unless loading issues occur.

## 13. Delivery Artifacts
- Source code under new libGDX project tree.
- This spec updated to `approved` and then `implemented` state.
- Short `RUN.md` with build/run instructions for desktop.

## 14. Progress Tracking
- `2026-05-08`: M1 Foundation completed in `space-invaders-libgdx` with runnable desktop skeleton, `core + lwjgl3` modules, basic game screen loop, asset registry, and HUD placeholder.
- `2026-05-08`: M2 Core playable slice completed with player horizontal movement, single active laser rule, invader grid march and descent, laser-vs-invader collision with scoring, and round/game-over restart flow.
- `2026-05-08`: M3/M4 completed with enemy missiles, mystery ship loop, bunker interactions, Unity sprite-based rendering, and bunker splat-style pixel destruction.

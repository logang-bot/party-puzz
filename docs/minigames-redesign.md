# Mini-games redesign (work in progress)

The plan and progress log for the mini-games redesign. Read it before picking the work up in a new session. [minigames.md](minigames.md) describes how the system works today; this file covers what is done, what to check, and what is left.

## Source

- **Design:** the Claude Design project "Improved partypuzz", **Minigames** page. When Claude Design isn't reachable, use the migrated artifact `https://claude.ai/code/artifact/e46078c3-631c-4957-8407-cd301fdfac8a` (read with the artifact tools; version `1797955060-b275` when this was written).
- **Design files:** `project/screens-minigame-intro.jsx`, `screens-minigame-results.jsx`, `screens-hot-potato.jsx`, `screens-simon-says.jsx`, `screens-shape-master.jsx`, `styles.css`, `shell.jsx`, `icons.jsx`.
- **Porting rules:** the design positions things on a 396 × ~860 px phone, status bar included (~44 px). CSS timelines (`--st` start / `--du` duration, the `.hp-t` class) port to `SceneClock.progress(start, duration)`. The CSS keyframes (`hp-slam`, `hp-pop`, `hp-drop`, `hp-cam`…) already have Compose versions in `miniGames/common/SceneMotion.kt` and `results/ResultMotion.kt`.

## Decisions (agreed with the user)

| Topic | Decision |
|---|---|
| Order | Phased, one at a time, each checked on a device before the next: **intro → results → Hot Potato → Simon Says → Shape Master** |
| Shape Master | Stays **global**: everyone draws the same random shape once, and the lowest score loses. Players tied on the lowest score lose together |
| Results | Shown **at the end of each mini-game route**. Continue goes back to `GameScreen`, which settles the outcome at once (the punishment spin with a mode on, otherwise the next turn). There is no result panel on the challenge card |
| Follow the Spot, Tap War | Get the intro and the results only. Their gameplay stays as it is |
| Look | The game scenes and the results are always dark. The intro supports light and dark |
| Close (X) on the intro | **Not built.** There is no "skip mini-game" rule today. Ask the user before adding one |

## Status

| Phase | State | Notes |
|---|---|---|
| 1. Intro | ✅ Done, checked on a device | Background merge and matchup centring fixed after feedback |
| 2. Shared results | ✅ Built, compiles, tests and lint pass. **Not yet checked on a device** (the only AVD here is the off-limits Pixel_9a) | See the checklist below |
| 3. Hot Potato | ⏳ Not started | |
| 4. Simon Says | ⏳ Not started | |
| 5. Shape Master | ⏳ Not started | Replaces Circle Master |

Nothing is committed yet. The work sits in the working tree on `main`; commit only when the user asks.

## Phase 2: what to check on a device

Play each game in **Standard** mode and in **Bar** mode (or Couples / Party Puzl), with 2 players and with 4–5:

- [ ] **Tap War:** the final board stays up about 1.2 s, then the results flash in. A tap on "tap to exit" skips the wait.
    - Standard mode shows the winner (crown, spinning gold ring, confetti, FASTEST THUMBS) and both tap counts as bars.
    - A mode shows the loser (rain cloud, blue halo, screen shake, OUT-TAPPED).
- [ ] **Follow the Spot:** the same checks, with SHARPEST EYES / LOST THE SPOT and HITS. Equal hits show both players with "Tie!" and no badge.
- [ ] **Simon Says:** after a miss, the results show the loser, LOST IN ROUND n, and the other players marked SAFE with green checks.
- [ ] **Circle Master:** the results show LOWEST SCORE x% and the safe players with their scores. If two players tie on the lowest score, both appear as losers.
- [ ] **Hot Potato:** still the old BOOM ending (Phase 3 replaces it). Its "tap to finish" must still apply the outcome.
- [ ] **Continue:** with a mode on, the punishment or reward spin starts right away. In Standard mode the next turn starts. The intro must not flash up on the way back: `GameScreenState.isMiniGamePlaying` (set by Start) hides it when `GameScreen` re-enters composition.
- [ ] **Back press inside a game** still skips the turn.
- [ ] **Reduce motion** (Developer options → Animator duration scale off): no flash, burst, drop or shake; the finished screen fades in.
- [ ] **Small screens:** the results layout is drawn for 760 dp between the system bars and scales down evenly below that (`FitToHeight` in `MiniGameResultScreen.kt`). Check that it looks right on a short phone, and that nothing is cut off.
- [ ] **Copy:** the Follow the Spot badges and all the Spanish results text are mine, not the design's. Ask the user to confirm them.

Studio previews to look at, light and dark: `MiniGameResultScreen` (win, lose, tie, shared losers), `ResultHeroes`, `ResultScoreCard`, `ResultSafeRow`, `ResultCrown`, `RainCloud`.

## What phases 1–2 left in place (reuse these)

- **Theme:** `ui/theme/MiniGamePalette.kt` holds the game accents, scene colours (`MiniGameScene*`), art, potato, shape and Simon colours. `ui/theme/MiniGameResultPalette.kt` holds the result tones, crown and cloud colours. `ui/theme/PlayerTints.kt` has `playerTint(index)`: five cool colour pairs, picked by the player's index in the roster.
- **`miniGames/common/`:**
    - `SceneClock` / `rememberSceneClock`: a one-shot timeline, parked on its last frame for previews and reduce motion. Also `easeOut` and `keyframes`.
    - `SceneMotion`: `slamIn`, `popIn`, `glowIn`, `riseIn`, `dropIn`, `cameraShake`.
    - `AmbientClock`: `rememberAmbientSeconds` and `loopPhase`, for looping decoration.
    - `ReduceMotion`, `DimmedModifier` (the CSS `saturate` / `brightness`), `EllipseGlow` (an elliptical CSS radial gradient).
    - `MiniGameShapes` / `ShapeMascot` (the eight shapes, with a `dead` variant), `AccentPillButton`, `CirclePlayerAvatar`.
- **`miniGames/results/`:**
    - `MiniGameResultScreen`, fed by a `MiniGameResultSpec`, and `MiniGameResultGate`, which shows it after the end-of-game beat.
    - `DuelResultStyle` / `GroupResultStyle` hold each game's badge, prop and numbers.
- **Plumbing:**
    - Routes hand back `MiniGameOutcome` (`Duel` / `Losers`) through `putMiniGameOutcome`.
    - `GameScreen` collects `miniGameOutcomes()` into `GameScreenViewModel.onMiniGameOutcome`.
    - Duel routes get `showLoser` from `MiniGameDuel` via `navigation/MiniGameRoutes.kt`.
- **Hot Potato's own result** (Phase 3) should be built on the same pieces as the shared results: `ResultHeadline` (glow and word), `ResultBackdrop`, `ResultSafeRow`, `ResultNameBadge`. The results design says the shared screen was "built on the Hot Potato BOOM screen".

## Phase 3: Hot Potato

Design: `screens-hot-potato.jsx` (`HPSpec`, `HPHold`, `HPPass`, `HPExplode`, `HPAfter`).

**Rules**
- **Pass:** double-tap anywhere. Double-taps during the 600 ms pass animation are ignored.
- **Look:** calm / hot / critical, weights 40 / 42 / 18, picked at random on each landing and never the same twice in a row. Pure `PotatoLookPicker.kt`, with a test.
- **Fuse:** pure `HotPotatoFuse.kt`, with a test.
    - At least 5 s, plus a random extra with the same odds every second (about 10 s on average).
    - No boom before the 2nd pass, and none within 1 s of a landing (the boom waits).
    - A 0.3 s sizzle comes first.
- **Haptics:** a soft tick every 800 ms, and a buzz on the sizzle.
- **Stats:** pass count and elapsed seconds, for the result.
- **Outcome:** keeps returning `MiniGameOutcome.Losers(listOf(holder))`.

**UI files** (`HotPotatoPlayerSide.kt` is deleted)
- `PotatoDrawing.kt`: heat colours, glow, cracks, a lit fuse with sparks, and a burnt variant.
- `HeatAtmosphere.kt`: heat layers, flames, embers.
- `HotPotatoHoldScreen.kt`: the HUD chips, dashed ring, spinning ring avatar, potato, name, HAS THE POTATO, the double-tap hint, and the NEXT UP / THEN card.
- `HotPotatoPassTransition.kt`: the toss arc, old holder out, new holder in, the squash, and the counter pop.
- `HotPotatoExplosion.kt`: sizzle → flash → rings, debris, smoke, camera shake.
- `HotPotatoBoomScreen.kt`: Boom!, the sooty holder, dizzy stars, burnt potato, GOT BURNED!, passes and seconds, the safe row, Continue.
- Shared pieces still to build here: `MiniGameScene` (the dark root with the player-colour wash), `SceneChip` / `SceneHud`, `GlowPill`, `BottomNextCard`, `SpinningRingAvatar`. Phases 4 and 5 reuse them.
- **Reduce motion:** a cross-fade from the hold to a 150 ms white flash to the result.
- **Strings:** update `hot_potato_tagline` / `hot_potato_summary` (the intro still says "tap"; it becomes double-tap).

## Phase 4: Simon Says

Design: `screens-simon-says.jsx`.

**Rules**
- A READY phase with a Start button in the hub replaces the countdown.
- Each tile stays lit 0.42 s, on a 0.62 s beat, with 0.5 s of quiet before the first one.
- A correct last tap holds 0.4 s before CLEAR. A wrong tap cracks the tile, it shatters, the right tile shows last at 1.05 s, and the result comes at 2.3 s. This replaces the 1.2 s `MiniGameResultGate` beat.
- **The sequence grows once everyone has had a turn.** Today it grows on every pass. Add a test for the growth rule.
- Each tile gets its own tone through `ToneGenerator`, in `SimonTonePlayer.kt`, released in `onCleared`.
- Phases: READY · WATCH · TURN · CLEAR · OUT.

**UI files** (`SimonButton.kt` is deleted; `SimonSaysScreen.kt` is rewritten, and it must come in under 250 lines)
- `SimonTile.kt`: a rounded tile with a bite cut out for the hub, mirrored per corner. States: sleep / awake / lit / happy / wrong / answer, with notes on lit.
- `SimonTileShards.kt`: the shard grid and the shatter animation.
- `SimonHub.kt`: START, the progress ring "n OF N", the WATCH eye, Correct.
- `SimonResultMark.kt`: a blurred check or cross, with the background tint.
- `SimonHeader.kt`.
- The "Pass to X" pill, and a 0.5 s slide to the next player.
- **Reduce motion:** no shatter. The cracks and the dotted answer outline stay.
- **Strings:** update `simon_says_summary` (today it says "every turn adds one more colour").

## Phase 5: Shape Master (replaces Circle Master)

Design: `screens-shape-master.jsx` (`SM_SHAPES`, `smScore`, `SM_ROUND`, `smOutcome`).

**Renames**
- `MiniGame.CIRCLE_MASTER` → `SHAPE_MASTER`, package `circleMaster/` → `shapeMaster/`, `CircleMasterRoute` → `ShapeMasterRoute`.
- Strings: "Shape Master" in EN and ES, a new tagline and summary, and `GroupResultStyle.CIRCLE_MASTER` → `SHAPE_MASTER` with `ResultProp.Shape(<the round's shape>)` instead of the fixed circle.
- `MiniGameArt` already draws a shape cluster for it.

**Scoring:** pure `ShapeScorer.kt` and `ShapePathMath.kt`, ported from `smScore`.
- Resample the drawing to 80 points.
- Fit the perfect shape at the same centre and size, with tilt up to ±12° in 3° steps.
- Measure the gap in both directions and score `round(100·e^(-5·err))`.
- Report the per-point offsets, used to draw the wrong segments in red.
- An invalid drawing (a line under 200 design-px, scaled, or the dot left outside it) gets a warning and a redraw.
- Verdicts at 95 / 86 / 74 / 55.

**ViewModel**
- Phases: PICK → READY → DRAW → SCORED, then the next player or the results.
- The shape is picked first, never the same as last game's (a `ShapeMasterMemory` object). The 2.3 s spin is only for show.
- Later players see the lowest score so far. Tied lowest scores lose together (`losers` already supports this).

**UI files**
- `ShapePickContent.kt`: eight orbiting chips, the eased spin, the landed pop, EVERYONE DRAWS THIS.
- `ShapeDrawContent.kt`: the header with the ring avatar, "DRAW A STAR" and the shape tile; the dot with ripples; three-layer glowing ink and a spark at the tip.
- `ShapeScoredOverlay.kt`: the dashed fit line, red wrong segments, the count-up %, the verdict pill, "Pass to X" / "See who lost".
- `ShapeBottomCard.kt`: NEXT UP / LOWEST SO FAR / LAST TO DRAW · Stay above x%.
- `ShapeDrawPad.kt`: pointer input.

**Tests**
- `CircleMasterViewModelTest` becomes `ShapeMasterViewModelTest`.
- New `ShapeScorerTest`: a perfect shape scores about 100, a 10° tilt still scores high, a wobble scores lower, and a dot left outside is invalid.

## Conventions for every phase

- Files ≤ 250 lines. Functions ≤ 10 lines and ≤ 3 params; composables are exempt; group extra params in a data class. No explanatory comments inside bodies (KDoc only). Member order: properties → constructors → methods, public first. A helper goes below its caller.
- Every composable gets light and dark `@Preview`s in the same file, named `XPreview` / `XDarkPreview`.
- All user text goes in `values/strings.xml` **and** `values-es/strings.xml` (Latin American Spanish).
- Colour lives only in `ui/theme`.
- `GameScreenViewModel` is over the size limit. Its refactor is deferred until all game modes exist, so don't split it as part of this work.
- Build with `JAVA_HOME=~/.gradle/jdks/eclipse_adoptium-21-amd64-linux.2 ./gradlew :app:compileDebugKotlin :app:testDebugUnitTest`, then run `./gradlew --stop` before handing back to Studio.
- Never install on or test with Pixel_9a (emulator-5554). Ask the user before booting any emulator.
- Update [minigames.md](minigames.md) (and this file's Status table) at the end of each phase.

## Related

- [minigames.md](minigames.md): the mini-game system as it works today
- [theming.md](theming.md): `PageBackground.MiniGameIntro` and the game screen's background cross-fade
- [game-mode-handler.md](game-mode-handler.md): how a `MiniGameResult` becomes a reward or punishment

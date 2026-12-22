# Mini-games redesign (work in progress)

The plan and progress log for the mini-games redesign. Read it before picking the work up in a new session. [minigames.md](minigames.md) describes how the system works today; this file covers what is done, what to check, and what is left.

## Source

- **Design:** the Claude Design project "Improved partypuzz", **Minigames** page. When Claude Design isn't reachable, use the migrated artifact `https://claude.ai/code/artifact/e46078c3-631c-4957-8407-cd301fdfac8a` (read with the artifact tools; version `1797971397-60d7` when phase 4 was built).
- **Design files:** `project/screens-minigame-intro.jsx`, `screens-minigame-results.jsx`, `screens-hot-potato.jsx`, `screens-simon-says.jsx`, `screens-shape-master.jsx`, `styles.css`, `shell.jsx`, `icons.jsx`.
- **Porting rules:** the design positions things on a 396 × ~860 px phone, status bar included (~44 px). CSS timelines (`--st` start / `--du` duration, the `.hp-t` class) port to `SceneClock.progress(start, duration)`. The CSS keyframes (`hp-slam`, `hp-pop`, `hp-drop`, `hp-cam`…) already have Compose versions in `miniGames/common/SceneMotion.kt` and `results/ResultMotion.kt`.

## Decisions (agreed with the user)

| Topic | Decision |
|---|---|
| Order | Phased, one at a time, each checked on a device before the next: **intro → results → Hot Potato → Simon Says → Shape Master** |
| Shape Master | Stays **global**: everyone draws the same random shape once, and the lowest score loses. Players tied on the lowest score lose together |
| Results | Shown **at the end of each mini-game route**. Continue goes back to `GameScreen`, which settles the outcome at once (the punishment spin with a mode on, otherwise the next turn). There is no result panel on the challenge card |
| Follow the Spot, Tap War | Get the intro and the results only. Their gameplay stays as it is |
| Hot Potato countdown | Keeps 3-2-1-Go, over the new holder screen. The design has none |
| Who starts | The player the intro names. Hot Potato and Simon Says do this; **Circle Master still starts with the first player in the roster**, so phase 5 must take the starter too (`onNavigateToGlobalMiniGame` already passes the name) |
| Look | The game scenes and the results are always dark. The intro supports light and dark |
| Close (X) on the intro | **Not built.** There is no "skip mini-game" rule today. Ask the user before adding one |

## Status

| Phase | State | Notes |
|---|---|---|
| 1. Intro | ✅ Done, checked on a device | Background merge and matchup centring fixed after feedback |
| 2. Shared results | ✅ Done, checked by the user | |
| 3. Hot Potato | ✅ Done, checked by the user | No "Hot Potato" chip in the HUD, and a 40 dp blur during the countdown, after feedback |
| 4. Simon Says | ✅ Done, checked by the user | No "Simon Says" chip in the HUD, as in Hot Potato. One colour is added every turn, after feedback |
| 5. Shape Master | ⏳ Not started | Replaces Circle Master |

Phases 1–4 are committed and pushed on `main`. Commit only when the user asks.

## Phase 2: what to check on a device

Play each game in **Standard** mode and in **Bar** mode (or Couples / Party Puzl), with 2 players and with 4–5:

- [ ] **Tap War:** the final board stays up about 1.2 s, then the results flash in. A tap on "tap to exit" skips the wait.
    - Standard mode shows the winner (crown, spinning gold ring, confetti, FASTEST THUMBS) and both tap counts as bars.
    - A mode shows the loser (rain cloud, blue halo, screen shake, OUT-TAPPED).
- [ ] **Follow the Spot:** the same checks, with SHARPEST EYES / LOST THE SPOT and HITS. Equal hits show both players with "Tie!" and no badge.
- [ ] **Simon Says:** after a miss (see phase 4), the results show the loser, LOST IN ROUND n, and the other players marked SAFE with green checks.
- [ ] **Circle Master:** the results show LOWEST SCORE x% and the safe players with their scores. If two players tie on the lowest score, both appear as losers.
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
    - `DuelResultStyle` / `GroupResultStyle` hold each game's badge and numbers. The game's picture shows beside a winner only, never a loser (after feedback).
- **Plumbing:**
    - Routes hand back `MiniGameOutcome` (`Duel` / `Losers`) through `putMiniGameOutcome`.
    - `GameScreen` collects `miniGameOutcomes()` into `GameScreenViewModel.onMiniGameOutcome`.
    - Duel routes get `showLoser` from `MiniGameDuel` via `navigation/MiniGameRoutes.kt`.
- **Added by phase 3, in `miniGames/common/`:** `MiniGameScene` (dark root with the player's colour), `SceneHud` / `SceneChip` / `SceneChipValue`, `GlowPill`, `BottomNextCard`, `SpinningRingAvatar`, `ShockRings`, `FitToHeight`, `fadeInWhen`, `FullSpeedMotion` (plays a fade even with reduce motion on), and `SceneClock.delayedBy`. `DarkSceneTheme` in `ui/theme` gives dark colours to content over a scene.
- **Added by phase 4:** `FitToHeight(designWidth = …)` for narrow phones, and `MiniGameResultGate(beatMs = …)`.
- **A game with its own result** can follow `HotPotatoBoomScreen`: `ResultBackdrop`, `ResultHeadline(showRings = false)`, `ResultNameBadge`, `StatPill`, `SafePlayers`.

## Phase 3: Hot Potato

Built from `screens-hot-potato.jsx`. The rules, state and files are in [minigames.md](minigames.md#hot-potato).

**Check on a device**, in Standard and in Bar mode, with 2 players and with 4–5:

- [ ] The first holder is the player the intro named. A single tap does nothing; a double-tap passes.
- [ ] The countdown is readable over the scene in the light theme too.
- [ ] The toss leaves from the potato and lands exactly on it. The next player's colour takes over, and the counter pops.
- [ ] Each landing changes the look. Critical shakes, with flames and a red edge, and stays smooth on a slow phone.
- [ ] Nobody loses before the 2nd pass or within a second of a landing.
- [ ] The explosion bursts from the potato, then Boom!, the sooty holder with stars, passes and seconds, and the safe row.
- [ ] Continue starts the punishment spin or the next turn. Back during the game still skips the turn.
- [ ] The ticks are soft and steady, and the buzz comes with the sizzle.
- [ ] Reduce motion: cross-fades, a short white flash, no shake. The shared results now really fade in too; before, the system skipped that fade.
- [ ] A short phone: nothing overlaps or is cut off.
- [ ] The Spanish text (it isn't from the design).

## Phase 4: Simon Says

Built from `screens-simon-says.jsx`. The rules, timing and files are in [minigames.md](minigames.md#simon-says).

**Check on a device**, in Standard and in Bar mode, with 2 players and with 4–5:

- [ ] The first player is the one the intro named, and nothing plays until Start.
- [ ] Every turn adds one colour, whoever is next (the design adds one per lap; changed back after feedback).
- [ ] Two of the same colour in a row read as two.
- [ ] A tap lights the tile at once, with its tone. The tones are pleasant and follow the media volume.
- [ ] Touching the hub during a turn does nothing.
- [ ] Correct: green check behind still tiles, then "Pass to X" slides the next player in.
- [ ] Wrong: cracks, the shatter, the right tile last, then the results. It stays smooth on a slow phone.
- [ ] Continue starts the punishment spin or the next turn. Back during the game still skips the turn.
- [ ] Reduce motion: no shatter or slide; the cracks and the dotted outline stay.
- [ ] A short phone and a 360 dp wide one: nothing overlaps or is cut off.
- [ ] The Spanish text (it isn't from the design). A wrong tap has no sound of its own, as the design gives none.

## Phase 5: Shape Master (replaces Circle Master)

Design: `screens-shape-master.jsx` (`SM_SHAPES`, `smScore`, `SM_ROUND`, `smOutcome`).

**Renames**
- `MiniGame.CIRCLE_MASTER` → `SHAPE_MASTER`, package `circleMaster/` → `shapeMaster/`, `CircleMasterRoute` → `ShapeMasterRoute`.
- Strings: "Shape Master" in EN and ES, a new tagline and summary, and `GroupResultStyle.CIRCLE_MASTER` → `SHAPE_MASTER` (no shape beside the loser, see the results notes above).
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

# Mini-games redesign (phases 1–6 done, 7 to do)

The plan and progress log for the mini-games redesign. Read it before picking the work up in a new session. [minigames.md](minigames.md) describes how the system works today; this file covers what is done, what to check, and what is left.

## Source

- **Design:** the Claude Design project "Improved partypuzz", **Minigames** page. When Claude Design isn't reachable, use the migrated artifact `https://claude.ai/code/artifact/e46078c3-631c-4957-8407-cd301fdfac8a` (read with the artifact tools; phase 6 was built from version `1797997497-7e22`, phase 7 was written up from `1797997078-5be0`).
- **Design files:** `project/screens-minigame-intro.jsx`, `screens-minigame-results.jsx`, `screens-hot-potato.jsx`, `screens-simon-says.jsx`, `screens-shape-master.jsx`, `screens-color-clash.jsx`, `screens-tap-war.jsx`, `styles.css`, `shell.jsx`, `icons.jsx`.
- **Porting rules:** the design positions things on a 396 × ~860 px phone, status bar included (~44 px). CSS timelines (`--st` start / `--du` duration, the `.hp-t` class) port to `SceneClock.progress(start, duration)`. The CSS keyframes (`hp-slam`, `hp-pop`, `hp-drop`, `hp-cam`…) already have Compose versions in `miniGames/common/SceneMotion.kt` and `results/ResultMotion.kt`.

## Decisions (agreed with the user)

| Topic | Decision |
|---|---|
| Order | Phased, one at a time, each checked on a device before the next: **intro → results → Hot Potato → Simon Says → Shape Master → Color Clash → Tap War** |
| Shape Master | Stays **global**: everyone draws the same random shape once, and the lowest score loses. Players tied on the lowest score lose together |
| Results | Shown **at the end of each mini-game route**. Continue goes back to `GameScreen`, which settles the outcome at once (the punishment spin with a mode on, otherwise the next turn). There is no result panel on the challenge card |
| Color Clash dots | Each half shows the colour to tap and its own random second colour, which can differ. The middle circle shows only the colour, no name |
| Level at 0 s, both duels | **A tie.** The design's "next point / tap wins" is not adopted (Color Clash changed after feedback) |
| Player colours | One for each of the 8 players a game can have, so rivals never match |
| Follow the Spot, Tap War | First got the intro and the results only. The user has since added designs for both: Follow the Spot becomes **Color Clash**, with new rules (phase 6), and Tap War gets a new look (phase 7) |
| Hot Potato countdown | Keeps 3-2-1-Go, over the new holder screen. The design has none |
| Who starts | The player the intro names, in every game everyone plays |
| Look | The game scenes and the results are always dark. The intro supports light and dark |
| Close (X) on the intro | **Not built.** There is no "skip mini-game" rule today. Ask the user before adding one |

## Status

| Phase | State | Notes |
|---|---|---|
| 1. Intro | ✅ Done, checked on a device | Background merge and matchup centring fixed after feedback |
| 2. Shared results | ✅ Done, checked by the user | |
| 3. Hot Potato | ✅ Done, checked by the user | No "Hot Potato" chip in the HUD, and a 40 dp blur during the countdown, after feedback |
| 4. Simon Says | ✅ Done, checked by the user | No "Simon Says" chip in the HUD, as in Hot Potato. One colour is added every turn, after feedback |
| 5. Shape Master | ✅ Done, checked by the user | Replaces Circle Master |
| 6. Color Clash | ✅ Done, checked by the user | Replaces Follow the Spot. Also changed the duel results' numbers |
| 7. Tap War | ⬜ Next | New look, same game. Reuses Color Clash's halves and band |

Phases 1–5 are committed and pushed on `main`. Commit only when the user asks.

## Phase 2: what to check on a device

Play each game in **Standard** mode and in **Bar** mode (or Couples / Party Puzl), with 2 players and with 4–5:

- [ ] **Tap War:** the final board stays up about 1.2 s, then the results flash in. A tap on "tap to exit" skips the wait.
    - Standard mode shows the winner (crown, spinning gold ring, confetti, FASTEST THUMBS) and both tap counts.
    - A mode shows the loser (rain cloud, blue halo, screen shake, OUT-TAPPED).
- [ ] **Simon Says:** after a miss (see phase 4), the results show the loser, LOST IN ROUND n, and the other players marked SAFE with green checks.
- [ ] **Shape Master:** the results show LOWEST SCORE x% and the safe players with their scores. If two players tie on the lowest score, both appear as losers.
- [ ] **Continue:** with a mode on, the punishment or reward spin starts right away. In Standard mode the next turn starts. The intro must not flash up on the way back: `GameScreenState.isMiniGamePlaying` (set by Start) hides it when `GameScreen` re-enters composition.
- [ ] **Back press inside a game** still skips the turn.
- [ ] **Reduce motion** (Developer options → Animator duration scale off): no flash, burst, drop or shake; the finished screen fades in.
- [ ] **Small screens:** the results layout is drawn for 760 dp between the system bars and scales down evenly below that (`FitToHeight` in `MiniGameResultScreen.kt`). Check that it looks right on a short phone, and that nothing is cut off.
- [ ] **Copy:** all the Spanish results text is mine, not the design's. Ask the user to confirm them.

Studio previews to look at, light and dark: `MiniGameResultScreen` (win, lose, tie, shared losers), `ResultHeroes`, `ResultDuelNumbers`, `ResultSafeRow`, `ResultCrown`, `RainCloud`.

## What phases 1–2 left in place (reuse these)

- **Theme:** `ui/theme/MiniGamePalette.kt` holds the game accents, scene colours (`MiniGameScene*`), art, potato, shape and Simon colours. `ui/theme/MiniGameResultPalette.kt` holds the result tones, crown and cloud colours. `ui/theme/PlayerTints.kt` has `playerTint(index)`: eight colour pairs, picked by the player's index in the roster.
- **`miniGames/common/`:**
    - `SceneClock` / `rememberSceneClock`: a one-shot timeline, parked on its last frame for previews and reduce motion. Also `easeOut` and `keyframes`.
    - `SceneMotion`: `slamIn`, `popIn`, `glowIn`, `riseIn`, `dropIn`, `cameraShake`.
    - `AmbientClock`: `rememberAmbientSeconds` and `loopPhase`, for looping decoration.
    - `ReduceMotion`, `DimmedModifier` (the CSS `saturate` / `brightness`), `EllipseGlow` (an elliptical CSS radial gradient).
    - `MiniGameShapes` / `ShapeMascot` (the eight shapes, with a `dead` variant), `AccentPillButton`, `CirclePlayerAvatar`.
- **`miniGames/results/`:**
    - `MiniGameResultScreen`, fed by a `MiniGameResultSpec`, and `MiniGameResultGate`, which shows it after the end-of-game beat.
    - `DuelResultStyle` / `GroupResultStyle` hold each game's badge and numbers. The game's picture never shows on the results (after feedback).
- **Plumbing:**
    - Routes hand back `MiniGameOutcome` (`Duel` / `Losers`) through `putMiniGameOutcome`.
    - `GameScreen` collects `miniGameOutcomes()` into `GameScreenViewModel.onMiniGameOutcome`.
    - Duel routes get `showLoser` from `MiniGameDuel` via `navigation/MiniGameRoutes.kt`.
- **Added by phase 3, in `miniGames/common/`:** `MiniGameScene` (dark root with the player's colour), `SceneHud` / `SceneChip` / `SceneChipValue`, `GlowPill`, `BottomNextCard`, `SpinningRingAvatar`, `ShockRings`, `FitToHeight`, `fadeInWhen`, `FullSpeedMotion` (plays a fade even with reduce motion on), and `SceneClock.delayedBy`. `DarkSceneTheme` in `ui/theme` gives dark colours to content over a scene.
- **Added by phase 4:** `FitToHeight(designWidth = …)` for narrow phones, and `MiniGameResultGate(beatMs = …)`.
- **Added by phase 5:** `RingedPhoto` and `slidingTurn` (moved out of Simon Says), and `BottomCard` / `BottomCardPlayer` / `BottomCardLabel` / `BottomCardText` behind `BottomNextCard`.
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

## Phase 5: Shape Master (replaced Circle Master)

Built from `screens-shape-master.jsx` (artifact version `1797984293-95e2`). The rules, scoring and files are in [minigames.md](minigames.md#shape-master).

**Different from the design:**
- The drawing's two end points count half each when scoring. With the design's formula a perfect line scores 94–97, so "Flawless!" was out of reach for a star or a triangle.
- No "Shape Master" chip in the HUD, as in the other games.
- The first turn's card shows the next players' photos, not "3 more".
- The first turn slides in after the pick; the design cuts to it.
- Spanish name: "Maestro de Formas" (chosen by the user).

**Check on a device**, in Standard and in Bar mode, with 2 players and with 4–5:

- [ ] The first player is the one the intro named, and the same shape never comes up in two games running.
- [ ] The spin slows down and lands on the shape everyone then draws.
- [ ] The line follows the finger from the first touch, also on a small phone. A second finger does nothing.
- [ ] A line that is too small, or misses the dot, gets a warning and another go.
- [ ] Scores feel fair on every shape, and the red parts match the mistakes.
- [ ] The bottom card shows the lowest score from the second turn on, and "Stay above x%" on the last.
- [ ] Tied lowest scores lose together.
- [ ] Continue starts the punishment spin or the next turn. Back during the game still skips the turn, and drawing near the screen's edge doesn't trigger it.
- [ ] Reduce motion: no spin, ripples or slide; the score shows at once.
- [ ] A short phone and a 360 dp wide one: nothing overlaps or is cut off.
- [ ] The Spanish text (it isn't from the design).
- [ ] Simon Says and Hot Potato look the same as before: some of their pieces are now shared.

## Phase 6: Color Clash (replaced Follow the Spot)

Built from `screens-color-clash.jsx` (artifact version `1797997497-7e22`). The rules, state and files are in [minigames.md](minigames.md#color-clash).

**Different from the design:**
- Each half has its own random second colour. The design gives both halves the same two (the user's rule).
- The middle circle and the dots appear only once 3-2-1-Go has cleared.
- The big red cross is made of soft strokes, as older phones can't blur.
- Level at 0 s is a tie, which shows both numbers in the winner's style.

**Also changed:**
- The duel results show photos with ripples and numbers that count up, for Tap War too (`ResultDuelNumbers`).
- `playerTint` has 8 colours, as many as a game has players.
- `PassThePhoneContent.kt` is gone.

**What phase 7 can reuse:** everything in `miniGames/common/duel/`, `CountdownCover` (the 3-2-1-Go over a blurred scene), `MiniGameChance`, `rosterTint`, and `rememberSceneClock(fullSpeed = true)` for scripts that still fade with reduce motion on. `onTouchDown` already reports where every finger lands.

## Phase 7: Tap War (new look)

From `screens-tap-war.jsx`, artifact version `1797997078-5be0` (check for a newer one). Not started. Build it after Color Clash, because it reuses that game's halves, band and seconds.

**Stays as it is:** tap your half as fast as you can, 10 seconds, 3-2-1-Go, and `BAR_STEP` 0.04 (13 taps of lead to win outright). The design's 15 taps is a stand-in, and it says to keep the app's values.

**New look**
- Each half has its player's colour, with a glow against the band and a bright frame. It gets stronger as they lead and fades as they fall behind (`p = clamp(0.5 + lead × 0.85)`). This replaces the cycling pastel border.
- Middle bar: photos at both ends and a 16 dp track in both colours, so the longer colour is winning. The 40 dp white marker glows in the leader's colour and moves over 0.09 s. The band behind it still drains with the clock.
- Every tap leaves a splash under the finger (0.5 s) and bumps the photo (0.16 s). Several fingers can splash at once, so the tap position has to reach the UI. Keep the last 8 splashes for each half.
- The seconds are in the corner, yellow for the last 3. For the first 1.2 s each half says "TAP AS FAST AS YOU CAN".
- Ending: a ring bursts from the marker and the winner's colour floods the other half (0–0.38 s). The winner's photo swells and the loser's drops and greys. It holds until 1.1 s, then the results (`beatMs = 1100`). "Tap to exit" goes away.
- Reduce motion: no bumps, sparks or flood. The splash and the winning colour fade, and the marker still moves.

**Intro and results:** new art (`TWArt`: the split phone). The summary now ends "Get it all the way over, or be ahead when time runs out, to win." Accent, tagline, badges and unit don't change.

**Watch out:** the direction is reversed. The design's marker goes right when the bottom player leads (`pos` −1…1); `barPosition` is 0…1, and 1 means Player 1, the bottom player, wins.

## Phases 6 and 7: what to check on a device

In Standard and in Bar mode, with two people on one phone:

- [ ] Both players can tap at the same moment, and neither blocks the other.
- [ ] Everything on the top half reads the right way up from that side.
- [ ] Color Clash: a late tap never counts as a mistake, a wrong tap freezes only that half, and level at 0 s is a tie.
- [ ] Intro of a duel, 3+ players: the rival spins every round, and Start only works once they land.
- [ ] Color Clash: the dots and the middle circle are easy to tell apart, and the second colour can differ between the halves.
- [ ] Tap War results: win, lose, tie and 3-digit tap counts all fit.
- [ ] With 6–8 players, everyone has their own colour in every game.
- [ ] Hot Potato's countdown looks the same as before: it now shares its cover with Color Clash.
- [ ] Tap War: splashes land under the fingers on both halves and stay smooth with fast tapping on a slow phone.
- [ ] Tap War: the flood starts at the middle and takes the winner's colour.
- [ ] Results: the numbers count up, and the right player shows in each mode.
- [ ] Continue starts the punishment spin or the next turn. Back during the game still skips the turn.
- [ ] Reduce motion, a short phone and a 360 dp wide one, and the Spanish text.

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

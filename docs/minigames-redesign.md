# Mini-games redesign (phases 1–5 built, 6–7 to do)

The plan and progress log for the mini-games redesign. Read it before picking the work up in a new session. [minigames.md](minigames.md) describes how the system works today; this file covers what is done, what to check, and what is left.

## Source

- **Design:** the Claude Design project "Improved partypuzz", **Minigames** page. When Claude Design isn't reachable, use the migrated artifact `https://claude.ai/code/artifact/e46078c3-631c-4957-8407-cd301fdfac8a` (read with the artifact tools; phases 6 and 7 were written up from version `1797997078-5be0`).
- **Design files:** `project/screens-minigame-intro.jsx`, `screens-minigame-results.jsx`, `screens-hot-potato.jsx`, `screens-simon-says.jsx`, `screens-shape-master.jsx`, `screens-color-clash.jsx`, `screens-tap-war.jsx`, `styles.css`, `shell.jsx`, `icons.jsx`.
- **Porting rules:** the design positions things on a 396 × ~860 px phone, status bar included (~44 px). CSS timelines (`--st` start / `--du` duration, the `.hp-t` class) port to `SceneClock.progress(start, duration)`. The CSS keyframes (`hp-slam`, `hp-pop`, `hp-drop`, `hp-cam`…) already have Compose versions in `miniGames/common/SceneMotion.kt` and `results/ResultMotion.kt`.

## Decisions (agreed with the user)

| Topic | Decision |
|---|---|
| Order | Phased, one at a time, each checked on a device before the next: **intro → results → Hot Potato → Simon Says → Shape Master → Color Clash → Tap War** |
| Shape Master | Stays **global**: everyone draws the same random shape once, and the lowest score loses. Players tied on the lowest score lose together |
| Results | Shown **at the end of each mini-game route**. Continue goes back to `GameScreen`, which settles the outcome at once (the punishment spin with a mode on, otherwise the next turn). There is no result panel on the challenge card |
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
| 6. Color Clash | ⬜ Next | Replaces Follow the Spot. Also changes the duel results' numbers |
| 7. Tap War | ⬜ To do | New look, same game. Reuses Color Clash's halves and band |

Phases 1–5 are committed and pushed on `main`. Commit only when the user asks.

## Phase 2: what to check on a device

Play each game in **Standard** mode and in **Bar** mode (or Couples / Party Puzl), with 2 players and with 4–5:

- [ ] **Tap War:** the final board stays up about 1.2 s, then the results flash in. A tap on "tap to exit" skips the wait.
    - Standard mode shows the winner (crown, spinning gold ring, confetti, FASTEST THUMBS) and both tap counts as bars.
    - A mode shows the loser (rain cloud, blue halo, screen shake, OUT-TAPPED).
- [ ] **Follow the Spot:** the same checks, with SHARPEST EYES / LOST THE SPOT and HITS. Equal hits show both players with "Tie!" and no badge.
- [ ] **Simon Says:** after a miss (see phase 4), the results show the loser, LOST IN ROUND n, and the other players marked SAFE with green checks.
- [ ] **Shape Master:** the results show LOWEST SCORE x% and the safe players with their scores. If two players tie on the lowest score, both appear as losers.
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

## Phase 6: Color Clash (replaces Follow the Spot)

From `screens-color-clash.jsx`, read at artifact version `1797997078-5be0`. Not started.

**The game:** two halves, one player each. Both show the same two coloured dots in different places, and a disc in the middle says which colour to tap.

**Rules and numbers**
- 10 seconds. The app's 3-2-1-Go runs first; the design starts live after it.
- Right tap: +1, then both halves get new dots and a new colour. The first right tap wins the round.
- Wrong tap: no points lost. That half shakes, turns red and sits out for 0.65 s. The round changes, and the rival gets the new dots at once.
- New dots can't be tapped for 0.25 s, so a late tap never counts against the new round. A tap that misses both dots does nothing.
- Level at 0 s: the clock goes away and the next point wins ("TIED! NEXT POINT WINS"). So this game never ends in a tie.
- After the last point the board holds for 0.8 s, then the results (`MiniGameResultGate(beatMs = 800)`).

**Dealing a round**
- Colours: red, blue, yellow, green, purple. Red + green and blue + purple never come up together (colour blindness).
- The colour to tap is never one of the two from the round before.
- Dot radius 43. Centres stay within x 66–330 and y 106–268 of a 396 × 369 half, measured from the middle band. The two dots are at least 114 apart, and at least 96 from where that player just tapped. If 200 tries fail, use the far column (`ccSpots`).

**Layout and look**
- The stage is 396 × 818, the same as Shape Master: half 369, band 80, half 369. The top half is turned 180°.
- Each half glows in its player's colour, with the seconds on one side (yellow for the last 3) and the name on the other.
- The band drains with the clock and holds each player's photo and score. The 128 dp disc sits over its centre, with the colour's name written once for each side.
- For the first 1.2 s each half says "TAP THE COLOR IN THE MIDDLE".
- Right: the dot bursts into 16 pieces, with a ring, a glow and a rising "+1". Wrong: a big blurred red cross behind the half, and a small cross on the tapped dot.
- Reduce motion: no shake, pop or pieces. The red half, the cross and the +1 still fade.

**Intro and results**
- Accent `#ff6b8a` / `#2468e8`, and new art (`CCArt`: two dots, one ringed).
- Tagline: "Two dots. One right color." The summary is in `MG_GAMES.clash`.
- Badges: QUICKEST EYE / SAW THE WRONG COLOR. Unit: PTS.
- **The duel numbers changed for both duel games.** The bars are gone, because a duel has no maximum. Each side is now a photo with two ripples and a number that counts up over 0.6 s (winner 60 sp, loser 46 sp and greyed). This replaces `ResultScoreCard`. The tie result isn't in the design, so its version of these numbers is ours to draw.

**What it touches**
- Replace the `followTheSpot/` package, `FollowTheSpotRoute`, `MiniGame.FOLLOW_THE_SPOT`, `DuelResultStyle.FOLLOW_THE_SPOT`, `FollowTheSpotAccent`, the intro art, the `follow_the_spot*` strings and `MiniGameResultSpecTest`. Also `HomeNavigation`, `MiniGameRoutes`, `PageBackgrounds` and `MiniGameChallengeContent`.
- Keep the shared pieces (half, band, seconds, hint line) outside the game's package: Tap War uses them too.
- Test first: the round dealer (pairs, new colour, distances), the 0.25 s and 0.65 s locks for each half, and the tie-break.
- Docs: [minigames.md](minigames.md), [navigation.md](navigation.md), [game-deal-flow.md](game-deal-flow.md).

## Phase 7: Tap War (new look)

From `screens-tap-war.jsx`, same version. Not started. Build it after Color Clash, because it reuses that game's halves, band and seconds.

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

## Phases 6 and 7: ask the user first

- [ ] **Tap War, level at 0 s:** today it's a tie. The design adds "DEAD LEVEL! NEXT TAP WINS", although it calls itself a new look only. Adopt it? If yes, neither duel can tie, and the tie result is no longer needed.
- [ ] **Spanish for Color Clash:** the name ("Choque de Colores"?), the badges and the hints. The colour names must fit the 128 dp disc; "AMARILLO" is the long one.
- [ ] **Two players with the same colour:** `playerTint` has five colours, so with 6+ players two rivals can share one (1st and 6th). Tap War can't be read then, and Color Clash loses its sides. Suggested: give the rival the next colour when they match, on the results too.
- [ ] **`PassThePhoneContent.kt`** is unused and was parked for the Follow the Spot redesign. The new design has no hand-off screen. Delete it?

## Phases 6 and 7: what to check on a device

In Standard and in Bar mode, with two people on one phone:

- [ ] Both players can tap at the same moment, and neither blocks the other.
- [ ] Everything on the top half reads the right way up from that side.
- [ ] Color Clash: a late tap never counts as a mistake, a wrong tap freezes only that half, and a tie goes to the next point.
- [ ] Color Clash: the dots and the disc are easy to tell apart, and the colour names fit in both languages.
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

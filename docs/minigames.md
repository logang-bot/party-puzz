# Mini-Games

> A redesign is in progress (intro and results done; Hot Potato, Simon Says and Shape Master to come). See [minigames-redesign.md](minigames-redesign.md).

Mini-games are short competitive sub-games that can appear as a deal type inside the main game loop. They are launched as full-screen routes from `GameScreen` and return a result that the active game mode handler can use to trigger rewards or punishments.

---

## System Overview

### `MiniGame` enum

Defined in `MiniGame.kt`. Each entry declares:

| Property | Type | Purpose |
|---|---|---|
| `nameRes` | `@StringRes Int` | Displayed in the intro and result UI |
| `taglineRes` | `@StringRes Int` | One-line pitch under the name on the intro (`<key>_tagline`) |
| `summaryRes` | `@StringRes Int` | Plain-text rules shown when "How it works" is opened (`<key>_summary`) |
| `accent` | `MiniGameAccent` | The game's colour pair, from `ui/theme/MiniGamePalette.kt` |
| `minPlayers` | `Int` | Minimum players required for this mini-game to be eligible in a deal |
| `isGlobal` | `Boolean` | `true` = all players participate; `false` = challenger vs selected opponent |

Current entries:

| Entry | `minPlayers` | `isGlobal` |
|---|---|---|
| `FOLLOW_THE_SPOT` | 2 | `false` |
| `HOT_POTATO` | 2 | `true` |
| `TAP_WAR` | 2 | `false` |
| `SIMON_SAYS` | 2 | `true` |
| `CIRCLE_MASTER` | 2 | `true` |

### How a mini-game deal is triggered

0. The **Mini-games** question pack has to be enabled on the setup screen. It is the one pack with no question rows — mini-games are code, not prompts — so `QuestionPackContentLoader` checks its enabled flag directly and reports it as `EnabledPackContent.hasMiniGames`. With the pack off, `MINI_GAME` is dropped from `availableDealTypes` and never appears on the picker or the reel. See [question-packs.md](question-packs.md).
1. The player taps **Mini-games** into the deal picker's hero slot and confirms it there (or the "Surprise me" reel lands on it), and `GameScreenViewModel.onDealChosen()` starts a `GameDealType.MINI_GAME` challenge.
2. Any `MiniGame` entry whose `minPlayers ≤ players.size` is eligible.
3. `dealPhase` advances to `CHALLENGE_SHOWN` and `miniGame` is set in `GameScreenState`. For a two-player game the rival is picked here too: `RivalPicker` sets `miniGameOpponent` to a random other player, never the same rival twice in a row when there are 3+ players.
4. `MiniGameChallengeContent` renders the mini-game intro (`miniGames/intro/MiniGameIntroContent`) on the challenge card.

### Two-player vs Global flow

Every mini-game ends on the shared results screen inside its own route (see [Results screen](#results-screen-minigamesresults)). Continue there pops back to `GameScreen` with a `MiniGameOutcome`, and the game screen settles it straight away: there is no result panel on the challenge card any more.

```kotlin
sealed interface MiniGameOutcome {          // what a route hands back
    data class Duel(challengerScore, rivalScore)
    data class Losers(names: List<String>)  // more than one when they tied for last
}
sealed interface MiniGameResult             // what GameScreenState keeps
data class ScoredMiniGameResult(p1Name, p1Score, p2Name, p2Score) : MiniGameResult
data class LoserMiniGameResult(loserNames: List<String>) : MiniGameResult
```

**Two-player (`isGlobal = false`):**
```
Intro shows challenger VS the rival the game picked (state.miniGameOpponent)
         │
  "Start" tapped → onMiniGameStarted()
         │
  GameScreen calls onNavigateToMiniGame(MiniGameDuel(miniGame, challenger, rival, showLoser = isModeActive))
         │
  duelRouteFor(duel) → FollowTheSpotRoute / TapWarRoute (carries showLoser)
         │
  game ends → 1.2 s beat → results screen (winner, or the loser when showLoser)
         │
  Continue → savedStateHandle.putMiniGameOutcome(Duel(p1, p2)) + popBackStack
```

**Global (`isGlobal = true`):**
```
Intro shows the whole group ("Everyone plays · X starts") + Start button
         │
  "Start" tapped → onMiniGameStarted() → onNavigateToGlobalMiniGame(miniGame)
         │
  Mini-game route launched (reads all players from GamePlayersList directly)
         │
  game ends → results screen (the loser(s), everyone else as safe)
         │
  Continue → savedStateHandle.putMiniGameOutcome(Losers(names)) + popBackStack
```

**Back on `GameScreen`:** Start sets `isMiniGamePlaying`, so the intro stays hidden when `GameScreen` comes back and can't flash before the outcome lands. One `LaunchedEffect` collects `savedStateHandle.miniGameOutcomes()` (keys `mini_game_p1_score` / `mini_game_p2_score` / `mini_game_losers`, each taken off the handle once read) into `GameScreenViewModel.onMiniGameOutcome`. That stores the `MiniGameResult` and calls `applyOutcome { modeHandler.applyMiniGameResult(it) }`: with a mode active the punishment / reward spin starts, otherwise the turn moves on. A loser list punishes its first name in Couples; Bar fires one take-drinks event. Back press inside a game still writes `mini_game_aborted` and skips the turn.

---

## Challenge-card presentation

`MiniGameChallengeContent` hosts the mini-game on the challenge card. With no result yet it shows the **intro**. Once a result comes back it shows the result panel.

### Intro (`miniGames/intro/`)

One centred screen before every mini-game, in light and dark:

| Piece | File | Notes |
|---|---|---|
| "Round N · Mini-game" label | `MiniGameIntroContent.kt` | Draws no background of its own: while the intro is up (`GameScreenState.isMiniGameIntroShown`), `rememberGameBackground` returns `PageBackground.MiniGameIntro(accent)`, which washes the whole page (header and status bar included), and `AnimatedGameBackground` cross-fades to it over 500 ms |
| Art tile, name, tagline | `MiniGameIntroHero.kt`, `MiniGameArt.kt`, `MiniGameArtDrawings.kt` | 168 dp tile; the art floats gently. Each game has its own Canvas art (Shape Master uses `ShapeMascot`s) |
| "How it works" | `HowItWorksToggle.kt` | Closed by default; opening grows the space and fades the summary in (380 ms) |
| Who plays | `MiniGameMatchup.kt`, `RivalSlot.kt` | Duel: challenger · VS · rival slot that flicks through the other players and lands on the pick. Global: overlapping avatars + "Everyone plays · X starts" |
| Start | `common/AccentPillButton.kt` | Accent pill; the only action |

With the system animator scale off (`rememberReduceMotion()`), the rival appears straight away and nothing floats or slides.

There is no way to skip a mini-game from the intro (the design's close button is not built).

### Results screen (`miniGames/results/`)

One animated screen every mini-game ends on (Hot Potato keeps its own until its redesign). Always dark.

| Piece | File | Notes |
|---|---|---|
| What to show | `MiniGameResultSpec.kt` | `kind` (WIN / LOSE / TIE), `heroes`, `badge`, `prop` (game art or a shape), `details` (score bars or the safe list) |
| Duel specs | `DuelResultSpec.kt` | `duelResultSpec(DuelStandings, DuelResultStyle)`: winner (or loser with `showLoser`) plus both scores; equal scores give the TIE layout (both avatars, "Tie!", no badge). `duelSide` colours a player by their roster place |
| Group specs | `GroupResultSpec.kt` | `groupResultSpec(GroupStandings, GroupResultStyle)`: the loser(s), a stat (LOST IN ROUND n / LOWEST SCORE x%) and everyone else as safe |
| Layout | `MiniGameResultScreen.kt` | Word, heroes, name + badge, score card or safe row, Continue |
| Pieces | `ResultHeadline`, `ResultBurst`, `ResultBackdrop`, `ResultHeroes`, `ResultAvatar`, `ResultCrown` (crown + rain cloud), `ResultPropArt`, `ResultNameBadge`, `ResultScoreCard`, `ResultSafeRow`, `ResultMotion` | |
| When it shows | `MiniGameResultGate.kt` | Once the game has ended, after a 1.2 s beat (or straight away on a tap) |

The entrance runs on one `SceneClock` (`common/SceneClock.kt`, 2.2 s): flash 0–0.55 s, glow and word slam 0.08–0.68 s, rings and confetti burst, the player drops in at 0.45 s, crown / cloud and prop at 1.0 s, name, badge, numbers and Continue rise from 0.8 s to 1.4 s, bars grow from 1.25 s. A loss shakes the camera (0.05–0.65 s). Looping decoration (falling confetti, spinning gold ring, throbbing glow, wobbling prop, rain) runs on `rememberAmbientSeconds`. With reduce motion on, the clock is parked on its last frame, loops stop, and the finished screen fades in. Previews also show the last frame.

Badges by game: Tap War FASTEST THUMBS / OUT-TAPPED (TAPS), Follow the Spot SHARPEST EYES / LOST THE SPOT (HITS), Simon Says LOST THE BEAT, Circle Master OUT OF SHAPE.

---

## Shared Components

### `MiniGameCountdownOverlay`

**File:** `ui/views/game/common/MiniGameCountdownOverlay.kt`

Reusable full-screen countdown overlay used by all mini-games that have a pre-game countdown. Renders on top of the game content via `AnimatedVisibility`.

| Prop | Type |
|---|---|
| `countdownValue` | `Int` — current value (≥1 shows number, 0 shows "Go!") |

**Visual design** — the frosted panel is theme-aware, via `appColors.glassTint` / `glassEdge` / `onGlass` (see [theming.md](theming.md)). A white wash works over the dark theme but is invisible over the light theme's cream, so light mode uses a heavier white with dark ink instead:

- Background: `Brush.verticalGradient` from `glassTint`, keeping a 1 : 0.45 : 0.73 alpha falloff — white @ 22 % in dark, white @ 62 % in light
- Top specular edge: 1 dp horizontal gradient, transparent → `glassEdge` → transparent
- Bottom specular edge: 1 dp `glassEdge` at 35 % of its alpha
- Text colour: `onGlass` (white in dark, `#0E2630` in light), with a `Shadow` in the same colour for the glow

**Transitions (inside `AnimatedContent`):**

| Tick | Enter | Exit |
|---|---|---|
| Number (≥1 → ≥1) | `slideInVertically { -it } + fadeIn` (220ms) | `slideOutVertically { it } + fadeOut` (220ms) |
| Go (1 → 0) | `scaleIn(initialScale=0.5f) + fadeIn` (350ms) | `scaleOut(targetScale=1.5f) + fadeOut` (250ms) |

---

## Follow The Spot

A 2-player reaction game. Both players hold the phone at opposite ends. A spot appears somewhere on each player's half — the first to tap it scores a point. The player with the most taps after 10 seconds wins.

### Mechanics

- Screen is split horizontally: Player 2 on top (rotated 180°), Player 1 on bottom.
- A coloured circle (the "spot") appears at a random position on each player's half.
- Tapping the spot moves it to a new random position and scores 1 point.
- A 3-second countdown precedes the game; during countdown both halves are blurred.
- A cycling border animation (4 pastel colours, 600 ms per step) runs while the game is active.
- When time runs out `isGameRunning` becomes `false`; the divider shows "Tap to exit".

### State model (`FollowTheSpotState`)

| Field | Purpose |
|---|---|
| `player1` / `player2` | `Player?` built from route args |
| `player1Score` / `player2Score` | Tap counts |
| `timeRemaining` | Seconds left (counts down from 10) |
| `player1SpotNormX/Y` / `player2SpotNormX/Y` | Normalised 0..1 coordinates |
| `isGameRunning` | `true` between Go and time-up |
| `isCountingDown` | `true` during the 3-2-1-Go sequence |
| `countdownValue` | 3 → 0 |

### Result

When the timer runs out `hasEnded` is set and the results screen follows (`FollowTheSpotResult.kt`: hits on each side). Continue hands back `MiniGameOutcome.Duel(player1Score, player2Score)`; `modeHandler.applyMiniGameResult` then resolves winner → reward, loser → punishment, tie → no event.

### Key files

| File | Role |
|---|---|
| `FollowTheSpotScreen.kt` | Screen + `FollowTheSpotContent` composable |
| `SpotBoard.kt` | Single player half: tappable spot, border animation, `DividerEdge` enum |
| `GameDivider.kt` | Centre strip: timer progress bar, player chips, scores, "Tap to exit" |
| `FollowTheSpotState.kt` | State data class |
| `FollowTheSpotViewModel.kt` | Countdown + game timer jobs, spot randomisation |
| `FollowTheSpotRoute` (`HomeScreenRoutes.kt`) | `data class` carrying both players' display info |

---

## Tap War

A 2-player tug-of-war game. The screen is split horizontally (portrait, same orientation as Follow the Spot). A progress bar starts centred; each tap on your half pushes it toward the opponent's edge. The player whose side the bar reaches first loses.

### Mechanics

- Screen is split: Player 2 on top (rotated 180°), Player 1 on bottom.
- A single `barPosition: Float` in `[0.0, 1.0]` represents the bar position: 0.0 = Player 1 wins, 1.0 = Player 2 wins; starts at 0.5.
- Each tap on Player 1's half applies `+BAR_STEP` (0.04); each tap on Player 2's half applies `−BAR_STEP`. Position is clamped to `[0, 1]`.
- When `barPosition ≥ 1.0` Player 2 wins; when `barPosition ≤ 0.0` Player 1 wins — `winner: Int?` is set accordingly and the game stops.
- A 3-second countdown precedes the game; during countdown taps are ignored.
- A 10-second game timer runs after the countdown. If neither player pushes the bar to an edge within time, the player with the bar on their side at expiry loses (bar > 0.5 → Player 1 wins; bar < 0.5 → Player 2 wins; exactly 0.5 → tie).
- A cycling border animation (4 pastel colours, 600 ms per step) runs while the game is active.
- Player 2's inner content (photo + name) is rotated 180° via `isFlipped = true`.

### Divider strip (`TugOfWarBar`)

The centre strip has two visual layers stacked in a `Box`:

1. **Autoconsumable progress bar** (background layer) — a `Box` with `fillMaxWidth(timerFraction)` and `fillMaxHeight()` filled with `surfaceVariant`. The fraction is driven by an `Animatable` updated via `LaunchedEffect(timeRemaining, isGameRunning)`: it snaps to the current second's fraction and smoothly animates to the next over 1 000 ms with `LinearEasing`, giving a continuous drain effect. When `isGameRunning = false` (bar win or timeout) it snaps to 0.

2. **Indicator row** (foreground layer) — a `Row` containing a `PlayerAvatar` on each side and an `IndicatorTrack` in the centre. `IndicatorTrack` uses two `Spacer`s weighted by `barPosition` and `1 − barPosition` with a 20 dp circle indicator at their boundary; `animateFloatAsState` with a spring drives smooth motion. The row fades to 0 alpha when the game ends; "Tap to exit" fades in over it.

### State model (`TapWarState`)

| Field | Purpose |
|---|---|
| `player1` / `player2` | `Player?` built from route args |
| `barPosition` | `Float` in `[0.0, 1.0]`; starts at 0.5 |
| `isGameRunning` | `true` between Go and game end |
| `isCountingDown` | `true` during the 3-2-1-Go sequence |
| `countdownValue` | 3 → 0 |
| `timeRemaining` | Seconds left (counts down from 10 once game starts) |
| `winner` | `Int?` — `1` or `2` once the bar reaches an edge or time expires; `null` while in play |

### Result

The state counts taps (`player1Taps` / `player2Taps`) and sets `hasEnded` when the bar hits an edge or time runs out. The results screen shows the taps (`TapWarResult.kt`), and Continue hands back `MiniGameOutcome.Duel(player1Taps, player2Taps)`, so the taps decide the winner everywhere.

### Key files

| File | Role |
|---|---|
| `TapWarScreen.kt` | Screen + `TapWarContent` composable |
| `TapWarSide.kt` | Single player half: tappable zone, border animation, `TapWarDividerEdge` enum |
| `TugOfWarBar.kt` | Divider strip: autoconsumable timer progress bar + animated indicator track, player avatars, "Tap to exit" |
| `TapWarState.kt` | State data class |
| `TapWarViewModel.kt` | Countdown job, timer job, tap handlers (`onPlayer1Tapped`, `onPlayer2Tapped`), bar update, time-based win resolution |
| `TapWarRoute` (`HomeScreenRoutes.kt`) | `data class` carrying both players' display info |

---

## Hot Potato

A global mini-game (all registered players participate). The phone is the potato: the holder double-taps to pass it, then hands the phone on. A hidden fuse burns the whole time; whoever is holding it at the boom loses. Bar mode turns that into a sip, Couples into a punishment.

### Mechanics

- Players come from `GamePlayersList.PlayersList` at ViewModel init. `HotPotatoRoute.starterName` says who holds it first: the player the intro says starts (an unknown name falls back to the first player). The potato then goes round in roster order.
- 3-second countdown over the holder screen (`MiniGameCountdownOverlay` in `DarkSceneTheme`). The scene is blurred and still until Go clears, so nobody sees the holder early (phones before Android 12 get a near-solid cover, as they can't blur). The fuse, the ticks and passing start only after the 0.4 s `REVEAL` that clears it.
- **Pass:** double-tap anywhere (a plain click for accessibility services). The toss takes 600 ms, and double-taps during it, the countdown or the boom are ignored.
- **Look:** calm / hot / critical, picked at random for each landing (weights 40 / 42 / 18), never the same twice in a row. It is only for show and is never read from the fuse.
- **Haptics:** a tick every 800 ms at a constant rate, and a buzz as the sizzle starts. They use `performHapticFeedback`, so there is no permission and the phone's touch-feedback setting applies.
- **Reduce motion:** passes cross-fade, and the boom is a 150 ms white flash, then the finished result.

### Hidden fuse (`HotPotatoFuse.kt`)

- Drawn once per game: 5 s plus an exponential extra with a 5 s mean, so every second past the minimum is equally likely to be the last (about 10 s on average).
- No boom before the 2nd pass, and none within 1 s of a landing. A boom that is due then waits.
- When the fuse ends the phase becomes `BOOM`. The screen plays a 0.3 s sizzle first, which is the only warning.

### State model (`HotPotatoState`)

| Field | Type | Purpose |
|---|---|---|
| `players` | `List<Player>` | Full player roster, copied from `GamePlayersList` at init |
| `phase` | `HotPotatoPhase` | `COUNTDOWN` → `REVEAL` → `HOLD` ⇄ `PASS` → `BOOM` |
| `countdownValue` | `Int` | 3 → 0 |
| `hold` | `PotatoHold` | The current turn: holder index, look, passes so far |
| `incoming` | `PotatoHold?` | The turn the potato is flying towards; set only during `PASS` |
| `elapsedMs` | `Long` | How long the game lasted; set at the boom |
| `holder`, `next`, `then`, `safe` *(computed)* | | The holder, who is next, up to three after that, and everyone but the holder |

### Result

Hot Potato has its own results screen (`HotPotatoBoomScreen`), built from the shared results' pieces: Boom!, the sooty holder, GOT BURNED!, passes and seconds, and who is safe. Continue hands back `MiniGameOutcome.Losers(listOf(holder))`. It ignores taps until it is visible, so a late double-tap can't skip the result.

### Key files

| File | Role |
|---|---|
| `HotPotatoViewModel.kt` | Countdown, passes, the fuse job. `HotPotatoChance` lets tests fix luck and time |
| `HotPotatoFuse.kt`, `PotatoLookPicker.kt` | The pure rules |
| `HotPotatoScreen.kt` | Picks the scene for the phase; the double-tap |
| `HotPotatoHoldScreen.kt` | The holder, the HUD, the hint and the next-up card |
| `HotPotatoPassTransition.kt` | The toss, and its reduce-motion cross-fade |
| `HotPotatoExplosion.kt`, `ExplosionParticles.kt` | Sizzle, flash, rings, debris, smoke |
| `HotPotatoBoomScreen.kt`, `SootyHolder.kt` | The result |
| `PotatoStage.kt` | The shared layout frame and the potato's place in it |
| `PotatoDrawing.kt`, `PotatoFuseDrawing.kt`, `HeatAtmosphere.kt`, `DoubleTapHint.kt` | Drawing |
| `HotPotatoHaptics.kt` | Ticks and the buzz |
| `HotPotatoRoute` (`HomeScreenRoutes.kt`) | `data class` with the optional `starterName` |

---

## Simon Says

A global mini-game (all registered players participate). The phone is passed around. A growing sequence of 4 coloured buttons is shown and highlighted one at a time. The active player must tap the same sequence back. Each round the sequence grows by one button. The first player to tap incorrectly loses (Bar mode: takes a sip).

### Mechanics

- All players read from `GamePlayersList.PlayersList` at ViewModel init — no route args needed.
- 3-second countdown before the first round (`MiniGameCountdownOverlay`).
- Four colour buttons in a 2×2 grid: green (0), red (1), blue (2), yellow (3).
- Each round: sequence is replayed button by button (SHOWING phase), then the current player taps back in order (INPUT phase).
- On correct completion of the full sequence → PASS phase: the footer shows the next player's photo + "Pass the phone to [name] and tap here when ready!" The entire footer area is tappable (no explicit button). Tapping advances `currentPlayerIndex` and starts the next round with one more button appended.
- On incorrect tap → GAME_OVER phase: `loser` is set to the current player.
- Players cycle in order: `currentPlayerIndex = (current + 1) % players.size`.

### Phases (`SimonSaysPhase`)

| Phase | Description |
|---|---|
| `COUNTDOWN` | Pre-game 3-2-1-Go overlay; footer renders an invisible placeholder to keep layout stable |
| `SHOWING` | Sequence highlighted button by button (600 ms on, 200 ms gap); footer shows player photo + "Hey [name], watch carefully!" |
| `INPUT` | Active player taps back the sequence; header shows `"Round N • X/N"` tally; footer shows player photo + "Your turn, [name]!" |
| `PASS` | Sequence completed; footer shows next player's photo + pass instruction; entire footer is tappable to confirm |
| `GAME_OVER` | Incorrect tap; buttons scatter off-screen; footer shows loser photo + "Oops, [name] missed it!"; "Tap to exit" fades into the grid area after 300 ms |

### Highlight timing

| Constant | Value |
|---|---|
| `BUTTON_HIGHLIGHT_MS` | 600 ms |
| `BUTTON_GAP_MS` | 200 ms |

### UI design

**Layout:**
- Header (`RoundHeader`): round number centered (`titleLarge` bold). During INPUT, a secondary tally `"• X/N"` (`labelLarge`, `onSurfaceVariant`) is appended inline to show progress through the sequence.
- Grid (`SimonGrid`): 2×2 `Box` of `SimonButton` composables filling the remaining weight.
- Footer (`PhaseFooter`): flexible height; always renders a `PlayerInfo` (64 dp circle photo + `headlineSmall` message) or an invisible placeholder during COUNTDOWN to prevent the grid from jumping.

**`SimonButton`:**
- Dim state: `baseColor.ink(Ink.Faint)`; highlighted state: `baseColor` (full opacity). Animates via `animateColorAsState(tween(120))`.
- Tap ripple: expands from tap point to fill the full card using `hypot(width, height)` as max radius; ripple colour = `baseColor` at 50 % alpha fading to 0 over 400 ms.
- Scatter (GAME_OVER): each button translates outward in its corner direction and fades to 0 alpha over 350 ms via `animateFloatAsState` + `graphicsLayer`.

**Game-over overlay:**
- Scoped to the `SimonGrid` area only — header and footer remain fully visible.
- Uses `animateFloatAsState` + `Modifier.alpha()` (300 ms delay, 400 ms fade-in) to avoid `ColumnScope.AnimatedVisibility` receiver conflicts.
- Style: `titleMedium` + `FontWeight.Bold` + `onSurfaceVariant` — matches the "Tap to exit" style used in `GameDivider` (Follow the Spot) and `TugOfWarBar` (Tap War).

### State model (`SimonSaysState`)

| Field | Type | Purpose |
|---|---|---|
| `players` | `List<Player>` | Full roster, copied from `GamePlayersList` at init |
| `currentPlayerIndex` | `Int` | Index into `players`; advances on each pass |
| `sequence` | `List<Int>` | 0–3 values; grows by one per round |
| `playerInputIndex` | `Int` | Position in `sequence` being validated during INPUT |
| `phase` | `SimonSaysPhase` | Drives UI layout |
| `highlightedButton` | `Int` | Button index lit during SHOWING; `-1` when none |
| `countdownValue` | `Int` | 3 → 0 |
| `loser` | `Player?` | Set on incorrect tap |
| `currentPlayer` *(computed)* | `Player?` | `players.getOrNull(currentPlayerIndex)` |
| `roundNumber` *(computed)* | `Int` | `sequence.size` |

### Result passing

On GAME_OVER the results screen follows after a 1.2 s beat (or at once on a tap): the loser, LOST IN ROUND n, and everyone else as safe (`SimonSaysResult.kt`). Continue hands back `MiniGameOutcome.Losers(listOf(loser))`.

### Key files

| File | Role |
|---|---|
| `SimonSaysScreen.kt` | Screen + `SimonSaysContent`, `RoundHeader`, `PlayerInfo`, `SimonGrid`, `PhaseFooter` |
| `SimonButton.kt` | Individual colour button with tap ripple and scatter animation; `SimonColors` list (green, red, blue, yellow); `ScatterDirs` per-corner offsets |
| `SimonSaysState.kt` | State data class + `SimonSaysPhase` enum + computed properties |
| `SimonSaysViewModel.kt` | Countdown job, sequence show job, tap validation, pass/game-over logic |
| `SimonSaysRoute` (`HomeScreenRoutes.kt`) | `data object` — no route args; all player data read from `GamePlayersList` |
| `MiniGameCountdownOverlay.kt` | Shared countdown overlay (see above) |

---

## Circle Master

A global mini-game (all registered players participate). Each player takes a turn drawing a circle around a fixed center dot on screen. When they lift their finger, a score (0–100 %) is computed based on how close the path is to a perfect circle. After every player has drawn, the one with the lowest score loses (Bar mode: takes a sip).

### Mechanics

- All players read from `GamePlayersList.PlayersList` at ViewModel init — no route args needed.
- 3-second countdown before the first player's turn (`MiniGameCountdownOverlay`).
- Each player's turn proceeds through three sub-phases: **DRAWING → SCORE_REVEAL → PASS**.
- In **DRAWING**: a red center dot is shown; the player draws by dragging a finger around it. Lifting the finger ends the draw and triggers scoring.
- In **SCORE_REVEAL**: the drawn path is frozen on the canvas and the score percentage is shown. The whole screen is tappable to continue.
- In **PASS** (when more players remain): next player's photo + pass instruction are shown. Tapping advances to the next player's DRAWING turn.
- After the last player draws and acknowledges their score, the game transitions to **WINNER**.
- In **WINNER**: all scores are shown sorted highest-to-lowest, with the winner's name and score highlighted. Tapping the screen returns to `GameScreen`.

### Scoring algorithm

1. Collect touch `Offset` points during the DRAWING phase.
2. If fewer than 20 points were collected, score = 0 (no valid circle).
3. Compute the centroid (mean x, mean y) of the path.
4. Compute each point's Euclidean distance from the centroid (`radii` list).
5. If the average radius < 10 px (essentially a dot), score = 0.
6. Compute standard deviation of the radii.
7. `score = round((1 – clamp(stddev / avgRadius, 0, 1)) × 100)`

Higher variance in the radii → lower score. A perfect circle has zero variance → 100 %.

### Score labels

| Range | Label (EN) |
|---|---|
| 90–100 | `"Flawless!"` |
| 75–89 | `"Pretty round!"` |
| 60–74 | `"Not bad!"` |
| 40–59 | `"Could be rounder…"` |
| 0–39 | `"That's no circle…"` |

### State model (`CircleMasterState`)

| Field | Type | Purpose |
|---|---|---|
| `players` | `List<Player>` | Full roster, copied from `GamePlayersList` at init |
| `currentPlayerIndex` | `Int` | Index into `players`; advances after each pass |
| `scores` | `Map<String, Int>` | `nickName → score` accumulated across turns |
| `phase` | `CircleMasterPhase` | Drives UI layout |
| `countdownValue` | `Int` | 3 → 0 |
| `drawnPath` | `List<Offset>` | Points collected during DRAWING; cleared on each new turn |
| `currentScore` | `Int?` | Score computed at draw-end; `null` during DRAWING |
| `losers` | `List<Player>` | Everyone on the lowest score, set when entering WINNER; tied players lose together |
| `currentPlayer` *(computed)* | `Player?` | `players[currentPlayerIndex]` |
| `nextPlayer` *(computed)* | `Player?` | `players[currentPlayerIndex + 1]` or `null` |
| `isLastPlayer` *(computed)* | `Boolean` | `currentPlayerIndex >= players.size - 1` |

### Phases (`CircleMasterPhase`)

| Phase | Description |
|---|---|
| `COUNTDOWN` | 3-2-1-Go overlay; canvas is shown below but not interactive |
| `DRAWING` | Active player drags to draw; path collected live |
| `SCORE_REVEAL` | Drawn path frozen; score percentage + label shown; tap anywhere to continue |
| `PASS` | Next player info shown; tap anywhere to start their turn |
| `WINNER` | The shared results screen: the loser(s), LOWEST SCORE x%, everyone else as safe with their score |

### Result passing

Continue on the results screen (`CircleMasterResult.kt`) hands back `MiniGameOutcome.Losers(losers)`.

### Key files

| File | Role |
|---|---|
| `CircleMasterScreen.kt` | Screen + `CircleMasterContent`, `DrawingContent`, `PassContent`, `WinnerContent` |
| `CircleCanvas.kt` | Drawing canvas with `detectDragGestures`; renders center dot and live/frozen path |
| `CircleMasterState.kt` | State data class + `CircleMasterPhase` enum + computed properties |
| `CircleMasterViewModel.kt` | Countdown job, `onDrawPoint`, `onDrawEnd`, scoring algorithm, `resolveWinnerLoser` |
| `CircleMasterRoute` (`HomeScreenRoutes.kt`) | `data object` — no route args; all player data read from `GamePlayersList` |
| `MiniGameCountdownOverlay.kt` | Shared countdown overlay |

---

## Adding a New Mini-Game

1. Add an entry to `MiniGame.kt` with `nameRes`, `taglineRes`, `summaryRes`, `accent`, `minPlayers`, and `isGlobal`, and give it art in `MiniGameArt`.
2. Create a `miniGames/<name>/` package with `<Name>State.kt`, `<Name>ViewModel.kt`, `<Name>Screen.kt`.
3. Add a `@Serializable` route to `HomeScreenRoutes.kt`:
   - Two-player: `data class` carrying player display info.
   - Global: `data object` (ViewModel reads `GamePlayersList` directly).
4. In `HomeNavigation.kt`:
   - Add the route to `isFullScreenRoute`.
   - Add a `composable<XxxRoute>` block whose `onGameFinished` calls `putMiniGameOutcome(outcome)` and pops, and whose `onAbortGame` sets `mini_game_aborted`.
   - Two-player: add the route to `duelRouteFor` (`navigation/MiniGameRoutes.kt`) with a `showLoser` arg. Global: add it to `onNavigateToGlobalMiniGame`.
5. End the game on `MiniGameResultGate` / `MiniGameResultScreen`, with a `DuelResultStyle` or `GroupResultStyle` entry for its badge, prop and numbers.
6. Hand back a `MiniGameOutcome` (`Duel` or `Losers`): `GameScreen` and the mode handlers already handle both.
7. Add string resources to `values/strings.xml` and `values-es/strings.xml` — at minimum `<name>_tagline` and `<name>_summary` for the intro.
8. Use `MiniGameCountdownOverlay` for the pre-game countdown.

Nothing needs doing on the question-packs side: the Mini-games pack has no rows and the setup screen reports `MiniGame.entries.size`, so a new entry shows up in its prompt count automatically.

---

## String resources

| Key | EN value |
|---|---|
| `follow_the_spot` | `"Follow the spot"` |
| `follow_the_spot_tagline` / `follow_the_spot_summary` | intro pitch / "How it works" text |
| `hot_potato` | `"Hot potato"` |
| `hot_potato_tagline` / `hot_potato_summary` | intro pitch / "How it works" text |
| `hot_potato_double_tap` | `"Double-tap to pass"` |
| `hot_potato_has_potato` | `"Has the potato"` |
| `hot_potato_passes` / `hot_potato_seconds` | `"Passes"` / `"Seconds"` |
| `hot_potato_boom` / `hot_potato_lose_badge` | `"Boom!"` / `"GOT BURNED!"` |
| `mini_game_next_up` / `mini_game_then` | `"Next up"` / `"Then"`, on the shared next-up card |
| `mini_game_intro_round` | `"Round %1$d · Mini-game"` |
| `mini_game_how_it_works` / `mini_game_hide_details` | `"How it works"` / `"Hide details"` |
| `mini_game_everyone_starts` | `"Everyone plays · %1$s starts"` |
| `mini_game_versus` | `"VS"` |
| `mini_game_result_winner` / `_oops` / `_tie` | `"Winner!"` / `"Oops!"` / `"Tie!"` |
| `mini_game_result_continue` | `"Continue"` |
| `mini_game_result_safe` / `mini_game_result_more` | `"SAFE"` / `"+%1$d"` |
| `mini_game_result_lowest_score` / `mini_game_result_lost_in_round` | `"LOWEST SCORE"` / `"LOST IN ROUND"` |
| `<game>_win_badge` / `<game>_lose_badge` / `<game>_unit` | the results badge and score unit per game |
| `start` | `"Start"` |
| `go` | `"Go!"` |
| `tap_to_dismiss` | `"Tap to dismiss"` |
| `tap_war` | `"Tap War"` |
| `tap_war_tagline` / `tap_war_summary` | intro pitch / "How it works" text |
| `simon_says` | `"Simon Says"` |
| `simon_says_tagline` / `simon_says_summary` | intro pitch / "How it works" text |
| `simon_says_round` | `"Round %1$d"` |
| `simon_says_step` | `"%1$d of %2$d"` (header tally during INPUT) |
| `simon_says_watch_player` | `"Hey %1$s, watch carefully!"` (SHOWING footer) |
| `simon_says_now_your_turn` | `"Your turn, %1$s!"` (INPUT footer) |
| `simon_says_pass_complete` | `"Pass the phone to %1$s and tap here when ready!"` (PASS footer) |
| `simon_says_missed` | `"Oops, %1$s missed it!"` (GAME_OVER footer) |
| `circle_master` | `"Circle Master"` |
| `circle_master_tagline` / `circle_master_summary` | intro pitch / "How it works" text |
| `circle_master_draw_instruction` | `"Draw a circle around the dot!"` |
| `circle_master_score_perfect` | `"Flawless!"` |
| `circle_master_score_great` | `"Pretty round!"` |
| `circle_master_score_not_bad` | `"Not bad!"` |
| `circle_master_score_try_harder` | `"Could be rounder…"` |
| `circle_master_score_oops` | `"That's no circle…"` |
| `circle_master_pass_to` | `"Pass to %1$s and tap here when ready!"` |

All keys have matching `values-es/strings.xml` entries. Taglines and summaries stay mode-neutral ("loses", never "drinks" or "takes a sip"), because the intro shows in every mode. The mode's own outcome screen says what losing means: a sip in Bar Time, a punishment in Couples, nothing in Standard.

---

## Related

- [minigames-redesign.md](minigames-redesign.md) — The in-progress mini-games redesign: status, device checklist and the remaining phases
- [game-deal-flow.md](game-deal-flow.md) — Full deal phase sequence and challenge card layout
- [game-mode-handler.md](game-mode-handler.md) — How results trigger rewards and punishments
- [navigation.md](navigation.md) — Route definitions and back-stack result passing

# Mini-Games

> Phases 1–6 of the redesign are built; Tap War's new look (phase 7) is next. See [minigames-redesign.md](minigames-redesign.md) for what is left to check.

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
| `COLOR_CLASH` | 2 | `false` |
| `HOT_POTATO` | 2 | `true` |
| `TAP_WAR` | 2 | `false` |
| `SIMON_SAYS` | 2 | `true` |
| `SHAPE_MASTER` | 2 | `true` |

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
  duelRouteFor(duel) → ColorClashRoute / TapWarRoute (carries showLoser)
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
| What to show | `MiniGameResultSpec.kt` | `kind` (WIN / LOSE / TIE), `heroes`, `badge`, `prop` (the game's art, for a winner only), `details` (both scores or the safe list) |
| Duel specs | `DuelResultSpec.kt` | `duelResultSpec(DuelStandings, DuelResultStyle)`: winner (or loser with `showLoser`) plus both scores; equal scores give the TIE layout (both avatars, "Tie!", no badge). `duelSide` colours a player by their roster place (`rosterTint`); there are 8 colours, one per player of a full game |
| Group specs | `GroupResultSpec.kt` | `groupResultSpec(GroupStandings, GroupResultStyle)`: the loser(s), a stat (LOST IN ROUND n / LOWEST SCORE x%) and everyone else as safe |
| Layout | `MiniGameResultScreen.kt` | Word, heroes, name + badge, score card or safe row, Continue |
| Pieces | `ResultHeadline`, `ResultBurst`, `ResultBackdrop`, `ResultHeroes`, `ResultAvatar`, `ResultCrown` (crown + rain cloud), `ResultNameBadge`, `ResultDuelNumbers` (photos with ripples and numbers that count up), `ResultSafeRow`, `ResultMotion` | |
| When it shows | `MiniGameResultGate.kt` | Once the game has ended, after a 1.2 s beat (or straight away on a tap) |

The entrance runs on one `SceneClock` (`common/SceneClock.kt`, 2.2 s): flash 0–0.55 s, glow and word slam 0.08–0.68 s, rings and confetti burst, the player drops in at 0.45 s, crown (with the prop) or cloud at 1.0 s, name, badge, numbers and Continue rise from 0.8 s to 1.4 s, the duel numbers count up from 1.2 s. A loss shakes the camera (0.05–0.65 s). Looping decoration (falling confetti, spinning gold ring, throbbing glow, wobbling prop, rain) runs on `rememberAmbientSeconds`. With reduce motion on, the clock is parked on its last frame, loops stop, and the finished screen fades in. Previews also show the last frame.

Badges by game: Tap War FASTEST THUMBS / OUT-TAPPED (TAPS), Color Clash QUICKEST EYE / SAW THE WRONG COLOR (PTS), Simon Says LOST THE BEAT, Shape Master OUT OF SHAPE.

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

## Color Clash

A 1 vs 1 reaction game on one phone laid flat. Each half shows two coloured dots, and the circle in the middle shows which colour to tap. The first right tap scores. The scene is always dark.

### Mechanics

- The challenger plays the bottom half and the rival the top one, turned 180° (`DuelSeat`).
- 3-2-1-Go first. No colour shows until it has cleared (0.4 s `REVEAL`), so both players start even.
- **Right tap:** +1, then both halves get new dots and a new colour.
- **Wrong tap:** no points lost. That half shakes, turns red and sits out for 0.65 s. The rival gets the new dots at once.
- New dots can't be tapped for 0.25 s, so a late tap never counts against the new round. The rival's points never shorten a sit-out.
- A tap that misses both dots does nothing.
- 10 seconds. Level at zero: the clock goes away and the next point wins, so this game never ends in a tie.
- Every finger is read on its own (`onTouchDown`), so both players can tap at once.

### Dealing a round (`ClashDealer.kt`, `ClashSpots.kt`)

- Five colours: red, blue, yellow, green, purple.
- Each half gets the colour to tap plus **its own** random other colour, so the halves can differ.
- Red + green and blue + purple never share a half (colour blindness).
- The colour to tap was on neither half in the round before.
- Dots (radius 43) stay within x 66–330 and y 106–268 of a half, measured from the band. They are at least 114 apart, and at least 96 from where that player just tapped. After 200 tries they go to the far column.

### Phases (`ColorClashPhase`)

`COUNTDOWN` → `REVEAL` → `PLAY` → (`LAST_POINT` when level) → `OVER`. The board holds for 0.8 s after the end, then the results.

### State model (`ColorClashState`)

| Field | Purpose |
|---|---|
| `sides` | A `ClashSide` for each seat: player, score, `sittingOut`, and the `effect` of their last tap |
| `round` | The `ClashRound`: id, target colour and each half's dots. Null until `PLAY` |
| `secondsLeft` / `clock` *(computed)* | Seconds left / what to show, null once the clock no longer matters |
| `dotsFor(seat)` *(computed)* | The dots a player sees: none while sitting out or when the game isn't on |

### Drawing

- `DuelScene` lays both halves and the 80 dp band out on a 396 × 818 dp stage, shrunk for smaller phones. Backdrops run to the screen's edges. Nothing is drawn over the rival's half.
- The big red cross is stacked soft strokes, not a blur, so it looks the same before Android 12.
- **Reduce motion:** no shake, pop, ring or pieces. The red half, the cross and the "+1" still fade, and the band still drains.

### Result

The results show both players' points (`ColorClashResult.kt`). Continue hands back `MiniGameOutcome.Duel(challenger, rival)`.

### Key files

| File | Role |
|---|---|
| `ColorClashScreen.kt` | Screen, countdown, hints and the results gate |
| `ColorClashViewModel.kt` / `ColorClashState.kt` | Clock, taps, locks, last point |
| `ClashRound.kt`, `ClashColor.kt`, `ClashDealer.kt`, `ClashSpots.kt` | The rounds |
| `ClashHalf.kt` | One player's half and its backdrop |
| `ClashDotView.kt` / `ClashDotDrawing.kt` | The dots / how they are drawn (also the middle circle and the intro art) |
| `ClashHitEffect.kt`, `ClashShards.kt`, `ClashWrongEffect.kt` | What a right and a wrong tap look like |
| `ClashBand.kt`, `ClashTargetDisc.kt` | Photos, scores and the colour to tap |
| `miniGames/common/duel/` | The parts Tap War will share: `DuelSeat`, `DuelScene`, `DuelHalfGlow`, `DuelHalfHeader`, `DuelHint`, `DrainingBand`, `onTouchDown` |
| `ui/theme/ColorClashPalette.kt` | Dot, wrong-tap and band colours |
| `ColorClashRoute` (`HomeScreenRoutes.kt`) | `data class` carrying both players' display info and `showLoser` |

---

## Tap War

A 2-player tug-of-war game. The screen is split horizontally (portrait, same orientation as Color Clash). A progress bar starts centred; each tap on your half pushes it toward the opponent's edge. The player whose side the bar reaches first loses.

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

A global mini-game: the phone goes round, and each player watches a sequence of colours and taps it back. Every turn adds one more colour. The first wrong tap loses. The scene is always dark, washed with the current player's colour.

### Mechanics

- Players come from `GamePlayersList.PlayersList` at ViewModel init. `SimonSaysRoute.starterName` says who plays first (an unknown name falls back to the first player). Turns then follow roster order.
- There is no countdown. The current player taps **Start** in the hub, so the colours never play while the phone is still being passed.
- Four tiles: green (0), red (1), blue (2), yellow (3). Each has its own tone, played at the media volume when it is shown and when it is repeated.
- **The sequence grows by one colour on every pass**, whoever is next. The round number is the sequence length, so it goes up every turn too.
- A wrong tap ends the game at once.

### Phases (`SimonSaysPhase`)

| Phase | Description |
|---|---|
| `READY` | The hub is the Start button; tiles are dark |
| `WATCH` | The colours play; the hub shows an eye and a progress ring |
| `TURN` | Tiles are half lit and can be tapped; the hub counts "n of N" |
| `CLEAR` | Every colour repeated: green check, "Correct", and the "Pass to X" pill |
| `OUT` | Wrong tap: the tiles shatter, then the results screen |

### Timing

| What | Value |
|---|---|
| Quiet before the first colour | 0.5 s |
| A colour stays lit / the next one starts | 0.42 s / 0.62 s |
| After the last colour, before the player's turn | 0.2 s more |
| A correct tap stays lit | 0.24 s (the last one 0.3 s, then `CLEAR` at 0.4 s) |
| Tapped tile bursts / its neighbours / the right tile | 0.34 s / 0.44–0.51 s / 1.05 s after the tap |
| Results | 2.3 s after the tap (`MiniGameResultGate`'s `beatMs`) |
| Pass slide | 0.5 s |

### Drawing

- `SimonScene` is laid out on a 396 × 818 dp stage, and `FitToHeight` shrinks it for shorter or narrower phones.
- Tiles are drawn in the top-left tile's space and mirrored into their corner. Taps count only inside the tile's outline, so touching the hub does nothing.
- Shards come from a fixed noise function, so a tile always breaks the same way. Their paths are cut once, not on every frame.
- **Reduce motion:** nothing shatters, shakes or slides. The tapped tile keeps its cracks, the right one its dotted outline, and the next player fades in.

### Result passing

The results show the loser, LOST IN ROUND n, and everyone else as safe (`SimonSaysResult.kt`). Continue hands back `MiniGameOutcome.Losers(listOf(loser))`.

### Key files

| File | Role |
|---|---|
| `SimonSaysScreen.kt` | Screen, the pass slide and the results gate |
| `SimonSaysState.kt` / `SimonSaysViewModel.kt` | Phases, turn order, playback, tap checks, the growth rule |
| `SimonTonePlayer.kt` | `SimonTones` and its `ToneGenerator` version, released in `onCleared` |
| `SimonScene.kt` | One player's turn: wash, HUD, header, board, next-up card or pass pill |
| `SimonBoard.kt` | The tiles, hub, shake and shock ring, and the burst order |
| `SimonTile.kt` / `SimonTileDrawing.kt` | A tile's looks and taps / how it, its notes, cracks and shards are drawn |
| `SimonTileShape.kt` / `SimonTileShards.kt` | The tile outline / how it breaks |
| `SimonHub.kt`, `SimonHeader.kt`, `SimonResultMark.kt` | The hub, the player header, the check or cross |
| `ui/theme/SimonPalette.kt` | Tile tones and the right / wrong colours |

---

## Shape Master

A global mini-game: the game picks one of eight shapes, and each player draws it once around the dot with one finger. The lowest score loses. The scene is always dark, lit with the current player's colours.

### Mechanics

- Players come from `GamePlayersList.PlayersList` at ViewModel init. `ShapeMasterRoute.starterName` says who draws first (an unknown name falls back to the first player). Turns then follow roster order.
- **The shape** is chosen at init, all equally likely, but never the last game's (`ShapeMasterMemory`, kept while the app is open). Everyone draws the same one. The spin is only for show.
- There is no countdown. Each turn waits for the finger to land.
- Only the first finger draws. Lifting it ends the line.
- **A line that doesn't count** is drawn again, with a warning: one shorter than 200 dp, or one that leaves the dot outside. A touch the system takes away clears the line without a warning.
- From the second turn on, the bottom card shows the lowest score so far.
- Players tied on the lowest score lose together.

### Scoring (`ShapeScorer.kt`)

1. Resample the drawing and the perfect shape to 80 evenly spaced points each.
2. Lay the shape over the drawing with the same centre and size (root mean square radius). The drawing's two end points count half each, because they are the same place: without that, a perfect line scores only 94–97.
3. Try tilts from −12° to 12° in 3° steps and keep the best.
4. Measure the average gap between the two lines, both ways, as a share of the size.
5. `score = round(100 · e^(−5 · gap))`

Size, direction and a tilt of up to 12° cost nothing. The gap at each point also colours the wrong parts of the line red, from 5% of the size up to full red at 14%.

| Score | Verdict (EN) |
|---|---|
| 95–100 | `"Flawless!"` |
| 86–94 | `"So sharp!"` |
| 74–85 | `"Pretty good!"` |
| 55–73 | `"A bit wobbly"` |
| 0–54 | `"What is that?!"` |

### Phases (`ShapeMasterPhase`)

| Phase | Description |
|---|---|
| `PICK` | The light runs round the shapes for 2.3 s and lands; 3.7 s in all |
| `READY` | The dot ripples, waiting for a finger |
| `DRAW` | The line follows the finger |
| `SCORED` | The dashed perfect shape, red mistakes, the score counting up (0.9 s), the verdict and "Pass to X" / "See who lost" |
| `RESULTS` | The shared results screen |

### State model (`ShapeMasterState`)

| Field | Purpose |
|---|---|
| `players` / `starterIndex` / `turn` | The roster, who started, and how many have finished |
| `shape` | The shape everyone draws |
| `ink` | The current line, in dp from the dot |
| `result` | The `ShapeScore` of the current line, once scored |
| `problem` | Why the last line didn't count, until the next one starts |
| `scores` | Percents so far, in drawing order |
| `currentPlayer`, `next`, `then`, `lowest`, `losers` *(computed)* | |

### Drawing

- Every scene is laid out on a 396 × 818 dp stage, and `FitToHeight` shrinks it for smaller phones. The dot is at 398 dp from the top.
- **Reduce motion:** the shape is shown for 1.5 s without the spin, the score appears at once, nothing ripples or slides, and the next player fades in.

### Result passing

The results show the loser(s), LOWEST SCORE x%, and everyone else as safe with their score (`ShapeMasterResult.kt`). Continue hands back `MiniGameOutcome.Losers(losers)`.

### Key files

| File | Role |
|---|---|
| `ShapeMasterScreen.kt` | Screen, the pick timer, the slide between turns and the results gate |
| `ShapeMasterState.kt` / `ShapeMasterViewModel.kt` | Phases, turn order, the line, who loses |
| `ShapeScorer.kt` / `ShapePathMath.kt` | The score, verdicts and lines that don't count / the geometry behind them |
| `ShapePicker.kt` / `ShapeSpin.kt` | Which shape / where the light is during the spin |
| `ShapeScene.kt` | The backdrop and stage |
| `ShapePickContent.kt` / `ShapePickWheel.kt` | The pick / its ring of shapes |
| `ShapeDrawContent.kt`, `ShapeDrawHeader.kt`, `ShapeBottomCard.kt` | One player's turn |
| `ShapeDrawPad.kt` | Touch input |
| `ShapeBoard.kt` / `ShapeInkDrawing.kt` | The dot, line and corrections / how they are drawn |
| `ShapeScoredOverlay.kt` | Score, verdict and button |
| `ShapeText.kt` | The strings for each shape, verdict and hint |
| `ui/theme/ShapeMasterPalette.kt` | The dot, mistake and verdict colours |

---

## Adding a New Mini-Game

1. Add an entry to `MiniGame.kt` with `nameRes`, `taglineRes`, `summaryRes`, `accent`, `minPlayers`, and `isGlobal`, and give it art in `MiniGameArt`.
2. Create a `miniGames/<name>/` package with `<Name>State.kt`, `<Name>ViewModel.kt`, `<Name>Screen.kt`.
3. Add a `@Serializable` route to `HomeScreenRoutes.kt`:
   - Two-player: `data class` carrying player display info.
   - Global: `data class` with an optional `starterName` (the ViewModel reads the players from `GamePlayersList`).
4. In `HomeNavigation.kt`:
   - Add the route to `isFullScreenRoute`.
   - Add a `composable<XxxRoute>` block whose `onGameFinished` calls `putMiniGameOutcome(outcome)` and pops, and whose `onAbortGame` sets `mini_game_aborted`.
   - Two-player: add the route to `duelRouteFor` (`navigation/MiniGameRoutes.kt`) with a `showLoser` arg. Global: add it to `onNavigateToGlobalMiniGame`.
5. End the game on `MiniGameResultGate` / `MiniGameResultScreen`, with a `DuelResultStyle` or `GroupResultStyle` entry for its badge and numbers.
6. Hand back a `MiniGameOutcome` (`Duel` or `Losers`): `GameScreen` and the mode handlers already handle both.
7. Add string resources to `values/strings.xml` and `values-es/strings.xml` — at minimum `<name>_tagline` and `<name>_summary` for the intro.
8. Use `CountdownCover` for the pre-game countdown, and `MiniGameChance` for luck and time that tests can fix.

Nothing needs doing on the question-packs side: the Mini-games pack has no rows and the setup screen reports `MiniGame.entries.size`, so a new entry shows up in its prompt count automatically.

---

## String resources

| Key | EN value |
|---|---|
| `color_clash` | `"Color Clash"` / `"Choque de Colores"` |
| `color_clash_tagline` / `color_clash_summary` | intro pitch / "How it works" text |
| `color_clash_start_hint` / `_last_point` | the hint on each half at the start / when level at zero |
| `color_clash_point` | `"+1"` |
| `color_clash_<colour>` / `_tap_color` / `_wrong` | screen-reader text for the dots, the middle circle and a wrong tap |
| `hot_potato` | `"Hot potato"` |
| `hot_potato_tagline` / `hot_potato_summary` | intro pitch / "How it works" text |
| `hot_potato_double_tap` | `"Double-tap to pass"` |
| `hot_potato_has_potato` | `"Has the potato"` |
| `hot_potato_passes` / `hot_potato_seconds` | `"Passes"` / `"Seconds"` |
| `hot_potato_boom` / `hot_potato_lose_badge` | `"Boom!"` / `"GOT BURNED!"` |
| `mini_game_next_up` / `mini_game_then` | `"Next up"` / `"Then"`, on the shared next-up card |
| `mini_game_first_up` / `mini_game_pass_to` | `"First up"` / `"Pass to %1$s"` |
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
| `simon_says_round` | `"Round"` (HUD chip) |
| `simon_says_ready_hint` / `_watch_hint` / `_turn_hint` / `_clear_hint` / `_out_hint` | the line under the player's name, per phase |
| `simon_says_watch` / `simon_says_of` / `simon_says_correct` | hub text |
| `simon_says_wrong` | screen-reader label of the cross |
| `simon_says_green` / `_red` / `_blue` / `_yellow` | screen-reader names of the tiles |
| `shape_master` | `"Shape Master"` |
| `shape_master_tagline` / `shape_master_summary` | intro pitch / "How it works" text |
| `shape_<name>` / `shape_draw_<name>` | `"Star"` / `"Draw a star"`, for the eight shapes |
| `shape_master_which` / `_everyone` | `"Which shape?"` / `"Everyone draws this"` |
| `shape_master_players` / `_player` | HUD chips |
| `shape_master_hint_ready` / `_hint_draw` / `_too_small` / `_missed_dot` | the line under the drawing |
| `shape_master_flawless` / `_sharp` / `_good` / `_wobbly` / `_lost` | verdicts |
| `shape_master_lowest` / `_last` / `_stay_above` | the bottom card |
| `shape_master_see_loser` | `"See who lost"` |

All keys have matching `values-es/strings.xml` entries. Taglines and summaries stay mode-neutral ("loses", never "drinks" or "takes a sip"), because the intro shows in every mode. The mode's own outcome screen says what losing means: a sip in Bar Time, a punishment in Couples, nothing in Standard.

---

## Related

- [minigames-redesign.md](minigames-redesign.md) — The mini-games redesign: status, decisions and device checklists
- [game-deal-flow.md](game-deal-flow.md) — Full deal phase sequence and challenge card layout
- [game-mode-handler.md](game-mode-handler.md) — How results trigger rewards and punishments
- [navigation.md](navigation.md) — Route definitions and back-stack result passing

# Party Puzl Mode

Party Puzl is the "everything goes" game mode. Each turn ends with a mode event drawn randomly from the other three modes — Bar Time, Couples, or nothing at all — so no two rounds feel the same.

Because Bar Time sip events can come up, `GameMode.PARTY_PUZL` has `dealsSips = true`. The setup screen shows the same responsible-drinking reminder as Bar Time (see [game-config.md](game-config.md#responsible-drinking-hint)).

---

## How the mode is detected

The active game mode is a string resource ID (`Int`) set by `GameConfigScreen` into `GameOptionsSource.currentGameModeNameRes` via a `LaunchedEffect` when the screen is composed. `GameScreenViewModel` reads this value at state initialisation and activates both sub-mode states so that either can receive events:

```kotlin
barMode    = BarModeState(isActive = … || isPartyPuzlMode),
couplesMode = CouplesModeState(isActive = … || isPartyPuzlMode)
```

Both `isActive` flags are set to `true` for Party Puzl. This ensures `isModeActive = true`, which controls shared UI such as the Skip button on Sticky Dare and the mini-game results screen showing the loser instead of the winner.

---

## Event randomisation

`PartyPuzlModeHandler` holds one instance of each sub-handler and picks randomly on every trigger:

```kotlin
internal class PartyPuzlModeHandler : GameModeHandler {
    private val handlers = listOf(BarModeHandler(), CouplesModeHandler(), NoOpModeHandler())

    override fun applyPunishment(state, currentPlayer) = handlers.random().applyPunishment(state, currentPlayer)
    override fun applyReward(state)                    = handlers.random().applyReward(state)
    override fun applyMiniGameResult(state)            = handlers.random().applyMiniGameResult(state)

    override fun clearEvent(state) = state.copy(
        barMode     = state.barMode.copy(activeEvent = null),
        couplesMode = state.couplesMode.copy(activeEvent = null)
    )
}
```

The random draw is **per trigger**, not per deal. Each call to `applyPunishment`, `applyReward`, or `applyMiniGameResult` independently samples from the three handlers. This means:

- `NoOpModeHandler` → no event fires; deal resets normally
- `BarModeHandler` → a `BarEvent` is set; the Bar Event dialog appears
- `CouplesModeHandler` → a `CouplesEvent` is set; the Couples Event dialog appears

`clearEvent` always clears both `barMode.activeEvent` and `couplesMode.activeEvent` because either could have been populated.

---

## Event types

Party Puzl produces no event types of its own. It delegates to the full event catalogues of the other modes:

| Source mode | Possible events |
|---|---|
| Bar Time | `NoAction`, `TakeDrinks(amount)`, `GiveDrinks(amount, target)`, `GiveDrinksPickTarget(amount, candidates)` |
| Couples | `GiveAKiss`, `ChooseKissers`, `ChooseLovers`, `MakeALoveDeclaration(target)`, `ActOfLove(requester)` |
| Standard | — (no event; `NoOpModeHandler` returns state unchanged) |

See [bar-mode.md](bar-mode.md) and [couples-mode.md](couples-mode.md) for the full event specifications.

---

## Event triggers per deal type

The triggers are identical to those of Bar Time and Couples mode — because Party Puzl reuses the same handler interface. If the random draw produces a `NoOpModeHandler`, the trigger still fires but produces no visible event and the deal resets as in Standard mode.

| Deal type | Trigger | Possible outcome |
|---|---|---|
| Truth or Dare | Skip tapped (after choosing) | Bar punishment / Couples punishment / nothing |
| Sticky Dare | Skip tapped | Bar punishment / Couples punishment / nothing |
| Sticky Dare | Running dare cancelled | Bar punishment / Couples punishment / nothing |
| Quiz | Wrong answer | Bar punishment / Couples punishment / nothing |
| Quiz | Correct answer | Bar reward / Couples reward / nothing |
| Mini-game (two-player) | Win | Bar reward / Couples reward / nothing |
| Mini-game (two-player) | Loss | Bar punishment / Couples punishment / nothing |
| Mini-game (two-player) | Tie | nothing (all handlers return state unchanged on tie) |
| Mini-game (global) | A single loser identified | Bar punishment on the loser / Couples punishment on the loser / nothing |

Global mini-game results reach Party Puzl through the same random delegation as every other trigger — `applyMiniGameResult` is dispatched to `BarModeHandler`, `CouplesModeHandler`, or `NoOpModeHandler`, and each of those branches on the `LoserMiniGameResult` variant to decide who the punishment falls on (the loser rather than the current player). See [game-mode-handler.md](game-mode-handler.md) for the `MiniGameResult` sealed interface.

---

## Event lifecycle

The lifecycle is the same as Bar Time and Couples mode — whichever event fires follows its own dialog:

```
challenge shown
      │
user taps Skip / Finish / card (quiz only)
      │
random handler chosen
      │
      ├─ NoOpModeHandler  ──▶  no event; turn returns to the deal picker
      │
      ├─ BarModeHandler   ──▶  barMode.activeEvent set  ──▶  outcome overlay spins, then lands
      │                        user resolves bar event (tap / Give)
      │                        onModeEventDismissed()
      │                        both activeEvents cleared  +  turn returns to the deal picker
      │
      └─ CouplesModeHandler ▶  couplesMode.activeEvent set  ──▶  outcome overlay spins, then lands
                               user taps the landed outcome
                               onModeEventDismissed()
                               both activeEvents cleared  +  turn returns to the deal picker
```

`hasActiveModeEvent` (checks both `barMode.activeEvent` and `couplesMode.activeEvent`) is the single guard used throughout the UI to detect a pending event regardless of which sub-mode produced it.

---

## Architecture

### No new state class

Party Puzl reuses the existing `BarModeState` and `CouplesModeState` inside `GameScreenState`. No `PartyPuzlModeState` class is needed because the mode has no state of its own beyond what the sub-modes already track.

### Handler selection

```kotlin
private val modeHandler: GameModeHandler = when (GameOptionsSource.currentGameModeNameRes) {
    R.string.bar_game_mode        -> BarModeHandler()
    R.string.couples_game_mode    -> CouplesModeHandler()
    R.string.party_puzz_game_mode -> PartyPuzlModeHandler()
    else                          -> NoOpModeHandler()
}
```

### No new overlay

Party Puzl produces no new overlay. The shared outcome overlay (`OutcomeSpinContent` → `OutcomeRevealContent`, mounted in `GameDealSection`) renders whichever sub-mode's event is set, themed by that event's mode and reward/punishment category. See [outcome-presentation.md](outcome-presentation.md).

---

## Key files

| File | Role |
|---|---|
| `GameModeHandler.kt` | `PartyPuzlModeHandler` implementation |
| `GameScreenViewModel.kt` | Routes `party_puzz_game_mode` to `PartyPuzlModeHandler`; activates both sub-modes |
| `BarModeState.kt` / `CouplesModeState.kt` | Sub-mode states that Party Puzl can populate |
| `outcome/OutcomeSpinContent.kt` / `outcome/OutcomeRevealContent.kt` | Shared roll + reveal, reused as-is by Party Puzl |
| `outcome/OutcomeTheme.kt` | `activeOutcomeMode` resolves Couples first when both sub-mode events are set |
| `GameScreenState.kt` | `hasActiveModeEvent` and `isModeActive` already cover both sub-modes |

---

## String resources

| Key | EN value |
|---|---|
| `party_puzz_game_mode` | `"Party Puzl"` |
| `party_puzz_description` | `"The ultimate mix — every round is a surprise, combining all game modes into one unpredictable experience!"` |


---

## Related

- [game-mode-handler.md](game-mode-handler.md) — The delegation interface
- [outcome-presentation.md](outcome-presentation.md) — How the resulting event is rendered
- [bar-mode.md](bar-mode.md) — Bar sub-handler
- [couples-mode.md](couples-mode.md) — Couples sub-handler

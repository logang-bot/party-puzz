# Couples Mode

Couples is a game mode layered on top of the standard deal flow. When it is active, each deal ends with a **couples event** — a romantic challenge or reward that the player in turn must acknowledge before the next deal starts.

---

## How the mode is detected

The active game mode is a string resource ID (`Int`) set by `GameConfigScreen` into `GameOptionsSource.currentGameModeNameRes` via a `LaunchedEffect` when the screen is composed. `GameScreenViewModel` reads this value at state initialisation and stores the result in `CouplesModeState.isActive`:

```kotlin
couplesMode = CouplesModeState(isActive = GameOptionsSource.currentGameModeNameRes == R.string.couples_game_mode)
```

`isActive` is immutable for the lifetime of the game session; it never changes after the ViewModel is created.

---

## Event types

| Event | Category | What happens |
|---|---|---|
| `GiveAKiss` | Reward | The active player can give a kiss to whoever they choose |
| `ChoseKissers` | Reward | The active player chooses who the kissers will be |
| `ChoseLovers` | Reward | The active player chooses who will make a love declaration |
| `PickServant(candidates)` | Reward | The active player picks who serves them |
| `ServantChosen(servantName)` | Reward | That player serves them for 5 minutes, tracked as a sticky dare |
| `MakeALoveDeclaration(targetPlayerName)` | Punishment | The active player must make a love declaration to a player chosen by the CPU |
| `ActOfLove(requesterPlayerName)` | Punishment | The active player must do whatever a player chosen by the CPU tells them to |

Each event carries its category as an extension property (`val CouplesEvent.category: EventCategory`) — see [game-mode-handler.md](game-mode-handler.md).

- **Punishment** events are triggered when the player fails or skips a challenge. The target / requester is selected by the CPU from other players according to the **interest-match** rules described below.
- **Reward** events are triggered when the player succeeds at a challenge.

The outcome → event mapping:

| Deal type | Outcome | Category | Event |
|---|---|---|---|
| Truth or Dare | Skip tapped (after choosing) | Punishment | `MakeALoveDeclaration` or `ActOfLove` (random) |
| Sticky Dare | Skip tapped | Punishment | `MakeALoveDeclaration` or `ActOfLove` (random) |
| Sticky Dare | Running dare cancelled | Punishment | `MakeALoveDeclaration` or `ActOfLove` (random, target = dare's player) |
| Quiz | Wrong answer | Punishment | `MakeALoveDeclaration` or `ActOfLove` (random) |
| Quiz | Correct answer | Reward | `GiveAKiss`, `ChoseKissers`, or `ChoseLovers` (random) |
| Mini-game (two-player) | Current player wins | Reward | `GiveAKiss`, `ChoseKissers`, or `ChoseLovers` (random) |
| Mini-game (two-player) | Current player loses | Punishment | `MakeALoveDeclaration` or `ActOfLove` (random) |
| Mini-game (two-player) | Tie | — | No event |
| Mini-game (global) | A single loser identified | Punishment | `MakeALoveDeclaration` or `ActOfLove`, targeting the loser (looked up in `players` by `nickName`) |

`CouplesModeState` exposes two factory methods used by `CouplesModeHandler`: `punishmentEvent(players, currentPlayer)` and `rewardEvent()`.

---

## Punishment target selection (interest-match)

For `MakeALoveDeclaration` and `ActOfLove` the CPU picks the target / requester from a filtered candidate pool based on the current player's `interestedIn` field and the target candidate's `gender` field.

### Compatibility rule

A candidate is **compatible** with the current player when:

| Candidate's `gender` | `currentPlayer.interestedIn` | Compatible? |
|---|---|---|
| `Unknown` | any | ✓ always (Unknown gender qualifies for any match) |
| `Male` | `Man` | ✓ |
| `Male` | `Woman` | ✗ |
| `Male` | `Both` | ✓ |
| `Female` | `Woman` | ✓ |
| `Female` | `Man` | ✗ |
| `Female` | `Both` | ✓ |

### Selection algorithm (`CouplesModeState.punishmentEvent`)

1. Build `others` — all players except the current player.
2. Build `interestedMatches` — filter `others` by the compatibility rule above.
3. If `interestedMatches` is empty (edge case: no player of the relevant gender exists), fall back to `others` so the game is never stuck.
4. Pick a random player from the resulting pool; use their `nickName` as the event parameter.

---

## Event triggers per deal type

Couples mode modifies how each deal type ends. The table below shows what changes compared to the standard flow.

| Deal type | Standard dismissal | Couples mode change |
|---|---|---|
| **Truth or Dare** | Tap card after choice → deal resets | A **Skip** button appears on the back face of the flip card. Tapping it fires a punishment event. The normal card tap still resets without an event (challenge completed). |
| **Quiz** | Tap card after answering → deal resets | The card tap fires a couples event: punishment for a wrong answer, reward for a correct answer. The tap hint changes to "Tap to continue". |
| **Sticky Dare** | Tap card → creates sticky dare + deal resets | A **Skip** button appears alongside the "Tap to dismiss" hint. Tapping Skip fires a punishment event and skips the dare (timer **not** started). Cancelling an already-running sticky dare also fires a punishment event targeted at the dare's original player. The normal card tap creates the dare as usual. |
| **Mini-game** | Tap card after results → deal resets | The "Tap to dismiss" hint is replaced by a **Finish** button. Tapping it fires a reward event if the current player won, a punishment event if they lost, or resets the deal silently on a tie. |

### Skip button placement

- **Truth or Dare** — Skip replaces the "Tap to dismiss" hint on the back face of the flip card.
- **Sticky Dare** — Skip is added below the "Tap to dismiss" hint.
- **Mini-game** — no button on the card: the outcome is settled when Continue is tapped on the results screen.

---

## Event lifecycle

```
challenge shown
      │
user taps Skip / Finish / card (quiz only)
      │
CouplesModeState.activeEvent set  ──▶  couples event shown on top (card flips)
      │                                 challenge card remains visible behind
      │
user taps Done
      │
onModeEventDismissed()
      │
activeEvent = null  +  turn returns to the deal picker
```

The challenge card re-enables tapping when a couples event is active (same pattern as bar events): `isTapDismissibleCouplesEvent = couplesMode.activeEvent != null` is ORed into the `enabled` condition, and the click handler calls `onModeEventDismissed()` for that branch. The card tap is also disabled during mini-game result display when a mode is active (`!uiState.isModeActive` guard).

---

## Couples event presentation

Couples events are rendered by the **shared outcome overlay**, not by a bespoke dialog — the same `OutcomeSpinContent` → `OutcomeRevealContent` pair Bar mode uses. The full contract lives in [outcome-presentation.md](outcome-presentation.md); what follows is couples-specific.

**Theme:**

| Category | Gradient | Tone | Icon |
|---|---|---|---|
| Reward (`GiveAKiss`, `ChooseKissers`, `ChooseLovers`, `FlavourReward`) | `AccentPink` → `AccentViolet` | `AccentPink` | `ic_couples` |
| Punishment (`MakeALoveDeclaration`, `ActOfLove`, `FlavourPunishment`) | `OutcomePunishRoseDeep` → `OutcomePunishPlum` | `AccentRose` | `ic_couples` |

**Reel:** the roll's own deck — `couplesPunishmentFlavours` plus `MakeALoveDeclaration(target)` and `ActOfLove(target)` for a punishment, `couplesRewardFlavours` plus the three mechanical rewards for a reward — stopping on the entry that actually fired. The old `outcome_reel_couples` label array is gone.

**Flavour outcomes** (`FlavourReward` / `FlavourPunishment`) are the design's flat lines, 8 rewards and 9 punishments (the design's, plus lines added since), carrying a `@StringRes` and no mechanics. See [outcome-presentation.md](outcome-presentation.md).

**Layout after landing.** The same as Bar's, in the couples theme. The five per-event illustrations were removed in December 2026; every event now gets the gradient medallion.

```
[gradient medallion]      ← filled heart (reward) or outlined heart (punishment)
REWARD · SWEET REWARD     ← or PUNISHMENT · LOVE'S A GAMBLE
"Make a love declaration to PlayerName"
[ DONE > ]
```

All events but the servant show a single informational message. Only the Done button closes the screen.

### The servant

`PickServant(candidates)` shows one button per other player, like Bar's `GiveDrinksPickTarget`. Tapping one swaps it for `ServantChosen(servantName)`, and Done then starts a sticky dare on the servant for `SERVANT_MINUTES` (5). `servantDare()` in `ServantDare.kt` builds it, so the pill, avatar clock and dares sheet track it with no extra code. Cancelling it from the sheet punishes the servant. The entry is left out of the deck when nobody else is playing.

---

## Architecture

### State encapsulation

Couples mode state lives in its own data class, mirroring `BarModeState`:

```kotlin
// CouplesModeState.kt
data class CouplesModeState(
    val isActive: Boolean = false,
    val activeEvent: CouplesEvent? = null
) {
    companion object {
        // Selects target using interest-match logic; falls back to any other player
        // if no compatible match exists.
        fun punishmentEvent(players: List<Player>, currentPlayer: Player?): CouplesEvent { … }
        fun rewardEvent(): CouplesEvent { … }
    }
}

// GameScreenState.kt
data class GameScreenState(
    …
    val barMode: BarModeState = BarModeState(),
    val couplesMode: CouplesModeState = CouplesModeState()
)
```

### ViewModel responsibilities

Mode-specific event logic is fully delegated to `CouplesModeHandler` — the ViewModel itself has no knowledge of couples events. See [game-mode-handler.md](game-mode-handler.md) for the handler pattern.

The ViewModel's couples-mode surface area (shared with all modes via the handler):

| Method | When called | Effect |
|---|---|---|
| `onTruthOrDareSkipped()` | Skip button on T/D back face | punishment event |
| `onStickyDareSkipped()` | Skip button on Sticky Dare card | punishment event |
| `cancelStickyDare(id)` (modified) | Cancel button in dares sheet | punishment event (dare's player as target) |
| `onMiniGameOutcome(outcome)` | Continue on the mini-game results screen | reward (win) / punishment (loss) / silent reset (tie) |
| `onChallengeDismissed()` (modified) | Quiz card tap after answer | reward (correct) or punishment (wrong) |
| `onModeEventDismissed()` | Done on the landed outcome | clears event, returns the turn to the deal picker |

---

## Key files

| File | Role |
|---|---|
| `CouplesEvent.kt` | Sealed class + `category` extension property |
| `CouplesModeState.kt` | State data class + `punishmentEvent()` / `rewardEvent()` factory methods |
| `GameModeHandler.kt` | `CouplesModeHandler` implementation — all event construction logic |
| `GameScreenState.kt` | Holds `val couplesMode: CouplesModeState` |
| `GameScreenViewModel.kt` | Delegates all mode logic to `CouplesModeHandler` via `GameModeHandler` interface |
| `GameDealSection.kt` | Skip buttons; quiz tap hint; challenge card enabled guard |
| `GameScreen.kt` | Passes the mode callbacks to `GameDealSection`, which mounts the shared outcome overlay |

---

## String resources

| Key | EN value |
|---|---|
| `couples_event_give_a_kiss` | `"Give your partner a slow kiss"` |
| `couples_event_chose_kissers` | `"Choose who kisses who next"` |
| `couples_event_make_love_declaration` | `"Make a love declaration to %1$s"` (`%1$s` = target player name) |
| `couples_event_act_of_love` | `"Do whatever %1$s tells you to do"` (`%1$s` = requester player name) |
| `couples_event_pick_servant` | `"Choose who will be at your service for %1$s"` (`%1$s` = duration) |
| `couples_event_servant_chosen` | `"%1$s is at your service for %2$s. They do whatever you ask"` |
| `couples_servant_present_continuous` | `"serving %1$s"`, used by the sticky dare pill |
| `couples_event_chose_lovers` | `"Choose who makes a love declaration next"` |


---

## Related

- [outcome-presentation.md](outcome-presentation.md) — How the roll and reveal are rendered
- [game-mode-handler.md](game-mode-handler.md) — `CouplesModeHandler` and the trigger points
- [game-deal-flow.md](game-deal-flow.md) — The turn a couples event ends
- [create-player-feature-spec.md](create-player-feature-spec.md) — Gender and interest fields used for target selection

# Navigation

## Overview

Navigation uses Jetpack Navigation Compose with **type-safe serializable routes**. All routes are defined as `@Serializable` objects or data classes in `HomeScreenRoutes.kt`. The entire graph is wired in a single composable: `HomeNavigation.kt`.

---

## Route Definitions (`HomeScreenRoutes.kt`)

| Route | Type | Parameters |
|---|---|---|
| `HomeScreen` | `data object` | — |
| `GameConfigScreen` | `data class` | `gameModeName: Int`, `gameModeImage: Int`, `gameModeDescription: Int`, `partyId: Int?` |
| `CreatePlayerScreen` | `data class` | `playerId: Int = -1` (default = create mode), `isCouplesMode: Boolean = false` |
| `LoadingScreen` | `data object` | — (declared but **not registered in the graph** — see below) |
| `GameScreen` | `data object` | — |
| `FollowTheSpotRoute` | `data class` | `player1Name`, `player1PhotoPath?`, `player1AvatarName?`, `player2Name`, `player2PhotoPath?`, `player2AvatarName?` |
| `HotPotatoRoute` | `data class` | `starterName: String?`, who holds the potato first (the ViewModel reads the roster from `GamePlayersList`) |
| `SimonSaysRoute` | `data class` | `starterName: String?`, who plays first (the ViewModel reads the roster from `GamePlayersList`) |
| `TapWarRoute` | `data class` | `player1Name`, `player1PhotoPath?`, `player1AvatarName?`, `player2Name`, `player2PhotoPath?`, `player2AvatarName?` |
| `ShapeMasterRoute` | `data class` | `starterName: String?` (ViewModel reads all players from `GamePlayersList` directly) |
| `CustomPacksRoute` | `data object` | — |
| `CreateCustomPackRoute` | `data class` | `packId: String? = null` (null = create, otherwise edit the shell) |
| `CustomPackEditorRoute` | `data class` | `packId: String` |
| `CreateCustomEntryRoute` | `data class` | `packId: String`, `entryId: String? = null` (null = new entry) |

The four custom-pack destinations are registered by `customPacksGraph()` in `CustomPacksGraph.kt` rather than inline, so `HomeNavigation.kt` gains one call instead of sixty lines. See [custom-packs.md](custom-packs.md).

---

## Navigation Flow

```
HomeScreen
    └─► GameConfigScreen
            ├─► CreatePlayerScreen  (create new player)
            ├─► CreatePlayerScreen(playerId)  (edit existing player)
            └─► GameScreen
                            ├─► FollowTheSpotRoute / TapWarRoute  (2-player mini-games)
                            │       └─► back to GameScreen  (MiniGameOutcome.Duel via SavedStateHandle)
                            └─► HotPotatoRoute / SimonSaysRoute / ShapeMasterRoute  (global)
                                    └─► back to GameScreen  (MiniGameOutcome.Losers via SavedStateHandle)

SettingsScreen
    └─► CustomPacksRoute
            ├─► CreateCustomPackRoute()          (new pack)
            │       └─► CustomPackEditorRoute(id)  (replaces itself on the back stack)
            ├─► CreateCustomPackRoute(packId)    (edit the pack's name/category/spice/description)
            └─► CustomPackEditorRoute(packId)
                    └─► CreateCustomEntryRoute(packId, entryId?)
```

---

## Scaffold & App Bar

`HomeNavigation` wraps the entire graph in a `Scaffold`. The top bar (`HomeAppBar`) is shown or hidden based on the current route:

```kotlin
val isFullScreenRoute =
    currentScreen?.hasRoute(GameScreen::class)         == true ||
    currentScreen?.hasRoute(FollowTheSpotRoute::class) == true ||
    currentScreen?.hasRoute(HotPotatoRoute::class)     == true ||
    currentScreen?.hasRoute(TapWarRoute::class)        == true ||
    currentScreen?.hasRoute(SimonSaysRoute::class)     == true ||
    currentScreen?.hasRoute(ShapeMasterRoute::class)  == true
```

- **Full-screen routes** (`GameScreen`, `FollowTheSpotRoute`, `HotPotatoRoute`, `TapWarRoute`, `SimonSaysRoute`, `ShapeMasterRoute`): app bar is hidden with a slide-up + fade-out exit animation.
- **All other routes**: app bar is visible with a slide-down + fade-in enter animation.

The app bar title is managed via a `var appBarTitle` state in `HomeNavigation`. Screens that need a title call the `setAppBarTitle` lambda passed to them (e.g. `GameConfigScreen`, `CreatePlayerScreen`).

The `Scaffold` also paints the page background, via `pageBackgroundFor(currentScreen, …)` in `PageBackgrounds.kt` — once, at the root, so it sits behind the app bar and leaves no seam. Screens whose background colour comes from their data rather than their route do **not** get a lambda for it: they call `ReportPageTint(colour)`, which writes into a `PageTintState` provided around the `NavHost`. That asymmetry with `setAppBarTitle` is deliberate — a tint has to stop applying when its screen leaves, and `ReportPageTint` clears it on disposal instead of leaning on a route comparison. See [theming.md](theming.md).

---

## Route-level Transitions

| Route | Enter | Exit |
|---|---|---|
| `GameScreen` | `slideInVertically { it } + fadeIn` (400ms) | default |
| `GameConfigScreen` | default | `fadeOut` (300ms) |
| All others | default | default |

---

## Back Stack & Result Passing

- **`GameConfigScreen → GameScreen`**: a direct navigation, no pop. Back from `GameScreen` (via the exit dialog) returns to `GameConfigScreen`.
- **Mini-game route → `GameScreen`**: every mini-game ends on its results screen; Continue writes a `MiniGameOutcome` to the previous entry's `SavedStateHandle` with `putMiniGameOutcome` (`mini_game_p1_score` / `mini_game_p2_score` for a duel, `mini_game_losers` for a game everyone plays) and pops. `GameScreen` collects `miniGameOutcomes()` into `viewModel.onMiniGameOutcome`, which settles it straight away. Back press inside a game sets `mini_game_aborted` instead. See [minigames.md](minigames.md).

---

## Screen Titles (`NavigationTitles.kt`)

`NavigationTitles` maps route qualified names to string resource IDs. Currently mapped routes:

| Route | String resource |
|---|---|
| `HomeScreen` | `R.string.home_screen` |
| `GameConfigScreen` | `R.string.prepare_your_party` |

Unmapped routes fall back to `R.string.home_screen`.

---

## Removed loading step

`GameConfigScreen` used to navigate to `LoadingScreen`, which showed a 5 s orbit animation with rotating tips before forwarding to `GameScreen` and popping itself. That step was dropped — it delayed the game for no benefit.

`GameScreen` now carries the enter transition that `LoadingScreen` used (`slideInVertically { it } + fadeIn`, 400 ms), so the move from setup into the game looks unchanged.

`LoadingScreen.kt`, its `loading_texts` array, `TripleOrbitLoadingAnimation` and `BlurredAnimatedText` are all **kept** for possible reuse; only the `composable<LoadingScreen>` registration and the route's entry in `isFullScreenRoute` were removed. Re-enabling it means restoring those two blocks.

---

## Responsible-drinking dialogs

`MainActivity` always composes `HomeNavigation()`. On top of it sits `ResponsibleDrinkingPrompts` (`ui/common/`), which reads `UserPreferencesRepository.drinkingNoticeAccepted` and picks one of two tall dialogs (`ResponsibleDrinkingDialogs.kt`, 88 % wide × 70 % tall):

| `drinkingNoticeAccepted` | Dialog |
|---|---|
| `null` (initial, before DataStore emits) | None, so nothing flashes while the preference loads |
| `false` | `AgeConfirmationDialog`. Back and tapping outside are disabled. "I'm 18 or older" calls `acceptDrinkingNotice()` (writes `drinking_notice_accepted = true`); "Exit" calls `finish()` |
| `true` | `DrinkingReminderDialog`, **once per launch**. "Got it", Back or tapping outside closes it |

The 18+ flag is never reset, so the age dialog shows once per install, or again after the app's data is cleared. Backups are disabled, so a reinstall asks again.

**Once per launch** is a `rememberSaveable` flag inside `ResponsibleDrinkingPrompts`:

| Situation | Reminder shown? |
|---|---|
| Fresh start (cold launch, leaving with Back then relaunching, swiped from Recents) | Yes. No saved state, so the flag starts `false` |
| Returning from the background, rotation, a language switch from Settings | No. The flag is restored from saved state |
| Android killed the process in the background | Yes. `MainActivity` drops the bundle (see below), so the app reopens on Home as a fresh launch |
| The launch where the player just accepted the age dialog | No. Accepting marks this launch's reminder as shown |

Both dialogs exist because of the Play alcohol policy. See [bar-mode.md](bar-mode.md#responsible-drinking-rules-play-policy).

## Process restart opens on Home

The game session (`GamePlayersList`, `GameOptionsSource`) lives only in memory. When Android kills the
app in the background and the user comes back, Android would
normally rebuild the last screen from saved state, and a rebuilt game screen would have no players.

`ui/ProcessRestart` detects that case (a saved-state bundle arriving in a process that has not created
`MainActivity` yet) and `MainActivity` drops the bundle, so the app opens on Home. Configuration changes
(rotation, a language switch from Settings) happen in a live process and still restore normally. Nothing
is lost: players and parties are in Room and can be resumed from the Parties screen.

Photos used to be a common trigger, because the system camera app pushed PartyPuzl into the
background. The camera is now in-app ([in-app-camera.md](in-app-camera.md)), so that path is gone.

A user swiping the app away from Recents clears the task, so that path always started on Home.

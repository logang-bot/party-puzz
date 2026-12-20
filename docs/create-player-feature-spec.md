# Create Player Feature Spec

## Overview

The Create Player screen lets a user configure a new player (name + photo) and persist them to the
Room database. On confirmation, the player is linked to a shared `Party` entity that groups all
players added during the current game session.

---

## User Flow

1. User navigates from `GameConfigScreen` → `CreatePlayerScreen`.
2. User optionally takes a photo with the in-app camera ([in-app-camera.md](in-app-camera.md)) or picks a random drawable avatar.
3. User optionally enters or generates a random name.
4. User taps **Confirm**.
5. A loading overlay appears while the async DB writes complete.
6. Screen navigates back to `GameConfigScreen`.
7. User can repeat steps 1–6 to add more players; they all land in the same party.

---

## Data Model

### `PlayerEntity` (`players` table)

| Column | Type | Description |
|---|---|---|
| `id` | `Int` (PK, autoGenerate) | Unique player ID |
| `nickName` | `String` | Display name |
| `gender` | `Gender` | Enum: `Male`, `Female`, `Unknown`. Optional — defaults to `Unknown` when the user leaves the selector blank. |
| `interestedIn` | `InterestedIn` | Enum: `Man`, `Woman`, `Both`. In Couples mode the user must pick a value (Confirm is disabled until chosen). In all other modes the selector is hidden and `Both` is saved automatically. |
| `photoPath` | `String?` | Absolute path to camera photo copied into `filesDir/player_photos/` |
| `avatarName` | `String?` | Drawable resource entry name, e.g. `img_dummy_avatar_3` |

### `PartyEntity` (`parties` table)

| Column | Type | Description |
|---|---|---|
| `id` | `Int` (PK, autoGenerate) | Unique party ID |
| `name` | `String` | Auto-generated name, e.g. `"Party 1741478400000"` |
| `dateCreation` | `Long` | Unix timestamp (ms) at creation time |
| `lastUsedAt` | `Long?` | Timestamp of the most recent game session; `null` until the first game is played |
| `lastGameMode` | `String?` | `GameMode` name of the mode used in the last session (e.g. `"STANDARD"`); `null` until the first game, or when an old value could not be mapped. Party cards resolve it with `GameMode.fromKey(...)?.nameRes` to render a mode-specific gradient, icon and label |

### `PartyPlayerCrossRef` (`party_player_cross_ref` table)

| Column | Type | Description |
|---|---|---|
| `partyId` | `Int` (composite PK) | References `PartyEntity.id` |
| `playerId` | `Int` (composite PK) | References `PlayerEntity.id` |

---

## Image Storage Strategy

| Source | Storage location | DB field populated |
|---|---|---|
| Camera photo | Copied to `filesDir/player_photos/player_<timestamp>.jpg`. The extension must stay `.jpg`: Coil picks the MIME type from it and only applies EXIF rotation to JPEGs | `photoPath` |
| Random drawable avatar | Stays in APK; only name is stored | `avatarName` |
| Neither | — | both `null` |

**Reloading images:**
- Camera photo: `Uri.fromFile(File(photoPath))`
- Drawable avatar: `resources.getIdentifier(avatarName, "drawable", packageName)`

---

## Party Session Management

`GamePlayersList.currentPartyId` (singleton `Int?`) tracks the active party across multiple
`CreatePlayerScreen` visits within a single game session:

- **First player saved** → a new `PartyEntity` is created; its ID is stored in `currentPartyId`.
- **Subsequent players** → `currentPartyId` is reused; no new party is created.
- **New game session** → `GamePlayersList.resetPlayersList()` clears both `PlayersList` and
  `currentPartyId`.
- **Process killed by Android** → the in-memory session is gone, so the app reopens on Home instead
  of rebuilding the last screen. The players are already saved as the party's members and can be
  resumed from Parties. See [navigation.md](navigation.md#process-restart-opens-on-home).

---

## Architecture

### Layer breakdown

```
CreatePlayerScreen
    └── CreatePlayerViewModel  (@HiltViewModel)
            ├── PlayerRepository  → PlayerRepositoryImpl
            │       └── PlayerProxy (@DatabaseProxy) → PlayerLocalProxy → PlayerDao
            └── PartyRepository   → PartyRepositoryImpl
                    └── PartyProxy  (@DatabaseProxy) → PartyLocalProxy  → PartyDao
```

### Key classes

| Class | Location | Role |
|---|---|---|
| `CreatePlayerViewModel` | `ui/views/createPlayer/` | Orchestrates save logic, exposes `navigationEvents` channel |
| `PlayerRepositoryImpl` | `data/repositories/` | Wraps `PlayerProxy`, returns `Long` player ID |
| `PartyRepositoryImpl` | `data/repositories/` | Creates parties and cross-ref links |
| `PlayerLocalProxy` | `data/local/proxies/` | Room-backed `PlayerProxy` |
| `PartyLocalProxy` | `data/local/proxies/` | Room-backed `PartyProxy` |
| `PartyPuzlDatabase` | `data/local/` | Room DB v7; entities: `Player`, `Party`, `PartyPlayerCrossRef`, `PartyPhotoEntity` |
| `GamePlayersList` | `data/local/appData/appDataSource/` | Singleton holding in-memory player list + `currentPartyId` |

### DI wiring (`di/`)

- `DatabaseModule` — provides `PlayerDao` and `PartyDao` from `PartyPuzlDatabase`.
- `ProxyModule` — binds `PlayerLocalProxy → @DatabaseProxy PlayerProxy` and
  `PartyLocalProxy → @DatabaseProxy PartyProxy`.
- `RepositoryModule` — provides `PlayerRepository` and `PartyRepository` singletons.

---

## Name Field

**File:** `ui/views/createPlayer/NameOptionsContainer.kt`

A `TextField` with its own indicators and container switched off, sitting inside a `Row` that supplies the visuals: a filled surface (`appColors.panelFill`), a 1 dp outline, and a 16 dp corner radius. A hairline divider separates the field from the shuffle button so the button reads as part of the field.

The outline animates between `onBackground.wash(Wash.Fill)` and `colorScheme.primary` on focus (`tween 180 ms`).

> Previously the container was fully transparent and the border was `Color.Transparent` unless focused, so at rest the field read as a floating hairline with no clear boundary. It now always sits on a visible surface, matching the design's `rgba(255,255,255,0.04)` + 1 px line.

---

## Random Name Generator

`CreatePlayerViewModel.generateRandomName()` produces a 2- or 3-word name by combining entries from two string-array resources:

| Resource | Content |
|---|---|
| `R.array.name_adjectives` | 30 adjectives |
| `R.array.name_nouns` | 30 nouns |

Both arrays are defined in `res/values/strings.xml` (English) and `res/values-es/strings.xml` (Spanish). The Spanish variants are **not** literal translations — they use culturally Hispanic adjectives and food/cultural nouns to produce names that feel natural in that context.

The arrays are read at call time via `context.resources.getStringArray(...)`, so the result is always in the active locale. There is no hardcoded word list in Kotlin.

**Output format:**
- 2-word (50 % probability): `[adjective] [noun]`
- 3-word (50 % probability): `[adjective] [adjective] [noun]`

---

## ViewModel: `confirmPlayer()`

Runs on `Dispatchers.IO` inside `viewModelScope`:

1. Set `isLoading = true`.
2. If `capturedImageUri != Uri.EMPTY` → copy from cache to `filesDir/player_photos/player_<ts>.jpg`; store absolute path as `photoPath`.
3. If `randomAvatarRes != null` → resolve entry name via `resources.getResourceEntryName(res)`; store as `avatarName`.
4. Insert `PlayerEntity` via `playerRepository.createPlayer()` → returns `Long` player ID.
5. Read `GamePlayersList.currentPartyId`; if `null` → create a new party via `partyRepository.createParty()` and store the result.
6. Link player to party via `partyRepository.linkPlayerToParty(partyId, playerId)`.
7. Set `isLoading = false`.
8. Send `Unit` on `_navigationEvents` channel → screen calls `navigateBack()`.

---

## UI Changes (`CreatePlayerScreen`)

- Uses `hiltViewModel()` instead of `viewModel()`.
- Accepts a `navigateBack: () -> Unit` parameter wired in `HomeNavigation` as
  `{ navController.popBackStack() }`.
- `LaunchedEffect(Unit)` collects `viewModel.navigationEvents` and calls `navigateBack()`.
- Confirm button `onClick` calls `viewModel.confirmPlayer()`.
- Screen wrapped in a `Box`; when `uiState.isLoading` is `true`, a semi-transparent black overlay
  with a `CircularProgressIndicator` is shown on top.
- `PlayerFormContent`'s inner `Column` uses `verticalScroll` to handle overflow on small screens,
  with `bottom = 96.dp` of content padding to clear the Confirm button.
- Confirm is a sticky CTA overlaid on the form, not a reserved strip below it: it sits in the outer
  `Box` at `Alignment.BottomCenter` behind a `Modifier.ctaScrim(appColors.pageBaseWarm)`. The warm
  base is required here — this screen rides the cream ramp (`PageBackground.Warm`), not the page
  base every other CTA fades into. See [theming.md](theming.md#sticky-bottom-ctas).
- Disabled Confirm keeps the solid `primary` fill and dims the whole button to 45 % alpha, matching
  `StartGameButton` and `CustomPackCta` and the design's `.pp-btn:disabled { opacity: 0.45 }`. It
  previously used a translucent `onBackground` wash, which read as a see-through bar over the page.
- The CTA stays **outside** the form's `sharedBounds` transition.

### Selectors in `PlayerFormContent`

| Composable | File | Behaviour |
|---|---|---|
| `GenderOptionsContainer` | `GenderOptionsContainer.kt` | Two-button row (Male / Female) using `ic_male` / `ic_female`. **Couples mode only** — hidden otherwise; `Gender.Unknown` is saved automatically. |
| `InterestedInOptionsContainer` | `GenderOptionsContainer.kt` | Three-button row (Man / Woman / Both) using `ic_man` / `ic_woman` / `ic_wc`. **Couples mode only** — hidden otherwise; `InterestedIn.Both` is saved automatically. |

Both selectors accept a nullable selected value (`Gender?` and `InterestedIn?`) so the UI can represent the "not yet chosen" state without a sentinel value. Visibility is controlled by `AnimatedVisibility(visible = isCouplesMode)`.

### Game-mode-aware field visibility

`isCouplesMode` is threaded from the navigation route through to the ViewModel and UI:

1. **Route** — `CreatePlayerScreen(isCouplesMode: Boolean = false)` carries the flag. `HomeNavigation` sets it to `true` only when `gameModeName == R.string.couples_game_mode`.
2. **ViewModel** — reads `isCouplesMode` from `SavedStateHandle` in `init`. When `false`, `gender` is initialised to `Gender.Unknown` and `interestedIn` to `InterestedIn.Both` so the Confirm button is immediately enabled once the player has a name.
3. **UI** — `PlayerFormContent` wraps `GenderOptionsContainer` and `InterestedInOptionsContainer` in `AnimatedVisibility(visible = isCouplesMode)`. In non-couples modes the selectors are never shown and the pre-set defaults are saved transparently.

> **Never persist a resource ID.** `R.string`/`R.drawable` ints are renumbered whenever a resource is added or removed, so a stored one points at a different string — or at nothing — after the next release. `stringResource()` on a dangling ID throws during composition, where no `try` can reach it. Persist a stable name (`GameMode` in `data/local/entities/GameMode.kt`) and resolve it to a resource at render time. Runtime-only IDs (`GameOptionsSource.currentGameModeNameRes`, navigation args) are fine — they never outlive the install.

---

## Database Version

| Version | Change |
|---|---|
| 1 | Initial schema (`players` table) |
| 2 | Added `parties` and `party_player_cross_ref` tables; added `photoPath`/`avatarName` columns to `players`. `fallbackToDestructiveMigration` handles the upgrade. |
| 3 | Added bar mode support (no schema change to `players`). |
| 4 | Added `interestedIn: InterestedIn` column to `players`. |
| 5 | Both `gender` and `interestedIn` columns present on `players`; `gender` is optional (`Unknown` default), `interestedIn` is required. |
| 6 | Added `PartyPhotoEntity` (`party_photos` table) for the photo album feature. See `photo-album.md`. |
| 7 | Added `lastUsedAt: Long?` and `lastGameModeNameRes: Int?` to `PartyEntity`. `lastGameModeNameRes` is written by `GameConfigViewModel.onStartGame()` and read by party cards to display a mode-specific gradient. Replaced in v13 — see below. |
| 8 | Added the `question_packs` table (see [question-packs.md](question-packs.md)). **First version with a real `Migration`** — `MIGRATION_7_8` creates the table and leaves everything else alone, so parties and photos survive the upgrade. `fallbackToDestructiveMigration()` is still registered as the catch-all for any other path. |
| 9 | Added the `questions` table — one row per question, with a `packId` foreign key (`ON DELETE CASCADE`) and an index on it. `MIGRATION_8_9` creates the shape only; `QuestionPackSeeder` fills the rows from the catalog on next launch. |
| 10 | Added `custom_packs` and `custom_entries` for user-authored packs (see [custom-packs.md](custom-packs.md)). Both cascade off `question_packs`. `custom_entries` is the only table in the schema that stores prompt *text* — built-in prompts stay in `strings.xml`. `MIGRATION_9_10`'s SQL was copied from Room's own generated `10.json` rather than hand-written, since a registered migration that doesn't match throws on open and `fallbackToDestructiveMigration()` does not cover it. |
| 11 | Added `custom_packs.isAvailable` — whether an authored pack is offered on the setup screen at all, as distinct from `question_packs.isEnabled`, which is only the current session's pick. `MIGRATION_10_11` is a single `ALTER TABLE … ADD COLUMN … INTEGER NOT NULL DEFAULT 1`, so existing packs stay available. **The column needs `@ColumnInfo(defaultValue = "1")` on the entity**: Room compares default values when validating, so a bare Kotlin `= true` would make it expect a column with no SQL default and reject the migrated table on open. Verified against Room's generated `11.json`. |
| 12 | Replaced `custom_packs.category` (a `PackCategory` — a game-deal name) with `topic` (a `PackTopic`). The old label promised a filter that never existed: the content loader pools by each *entry's* type, so a pack always could hold any mix. `MIGRATION_11_12` recreates the table rather than renaming the column — `ALTER TABLE … RENAME COLUMN` needs SQLite 3.25, above this app's `minSdk` — copying every row across and defaulting each to `FRIENDS_INSIDE_JOKES`, the topic a new pack starts on. Authored entries are untouched: `custom_entries` cascades off `question_packs`, not `custom_packs`. See [custom-packs.md](custom-packs.md). |
| 13 | Replaced `parties.lastGameModeNameRes` (an `R.string` id) with `lastGameMode` (a `GameMode` name). A stored id went stale whenever a release shifted the string table, and `PartyCard`/`PartyDetailScreen` crashed rendering it — opening Parties became impossible on any device carrying a party from an older version. `MIGRATION_12_13` (its own file, `data/local/migrations/Migration12To13.kt`) recreates `parties` — `DROP COLUMN` needs SQLite 3.35 — mapping ids that still match this build's mode strings to their `GameMode` name and every other id to `NULL`, which reads as "no mode". Photos and cross-refs are untouched: Room runs migrations with foreign keys off, so dropping the old table cascades nothing. The `CREATE` statement matches Room's generated schema for v13 exactly. |
| 14 | **First version with an exported schema** (`app/schemas/…/14.json`; see [builds.md](builds.md#room-schema-export)). Renamed the `PackCategory.GENERAL_KNOWLEDGE` deal to `QUIZ`. `question_packs.category` stores the enum name and Room throws on a name the enum no longer has, so `MIGRATION_13_14` (`data/local/migrations/Migration13To14.kt`) rewrites the stored value with a single `UPDATE`. No schema change. |
| 15 | Added `custom_entries.optionC` and `optionD` (nullable `TEXT`), the optional third and fourth answers of a custom quiz question. `MIGRATION_14_15` (`data/local/migrations/Migration14To15.kt`) is two `ALTER TABLE … ADD COLUMN`; existing entries keep null and play with two options. Verified against Room's generated `15.json`. |

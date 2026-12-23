# Question Packs

Question packs are the collections of prompts the game draws from. Players switch them on and off on the setup screen; whatever is enabled becomes the deck for that game.

Packs replaced the old "Pick what to play" category toggles. A pack still feeds exactly one deal, so switching off every pack of a category is what removes that deal from the game.

---

## Where a question lives

A question is split across three places. This is the central design decision, so it's worth stating plainly:

| Part | Where | Why |
|---|---|---|
| **Text** | `res/values*/strings.xml` | Prompts must stay translatable. Moving them into Room would freeze them in whichever language was active at seed time. |
| **Pack membership** | Room table `questions` | This is what the user reorganises. |
| **Enabled / unlocked** | Room table `question_packs` | The only pack state the user changes. |

A `QuestionEntity` therefore carries **no text**. It points at a position in a source array, and `QuestionPromptResolver` reads the text at draw time in the current locale.

> This split applies to **built-in** packs only. A prompt the user wrote has no translation to point at, so custom packs store their text verbatim in their own tables — see [custom-packs.md](custom-packs.md).

```kotlin
@Entity(tableName = "questions", foreignKeys = [ForeignKey(
    entity = QuestionPackEntity::class,
    parentColumns = ["id"], childColumns = ["packId"],
    onDelete = ForeignKey.CASCADE)],
    indices = [Index("packId")])
data class QuestionEntity(
    @PrimaryKey val id: String,   // "OFFICIAL_TRUTHS_13"
    val packId: String,
    val source: QuestionSource,
    val sourceIndex: Int,
    val isEnabled: Boolean = true
)
```

> **Never persist an `R.array` id.** Resource ids are regenerated on every build and can shift, so a stored one silently starts pointing at a different array. `source` is a [`QuestionSource`] enum instead — Room stores enum constants by name, which is stable across builds. `QuestionPromptResolver` is the only place that maps a source to its actual `R.array` ids.

`isEnabled` on a question is per-question opt-out. Nothing toggles it yet — the setup screen works at pack level — but the column is what makes "mute this one question" possible later without a migration.

---

## Index drift, and the two guards against it

Pointing at an array by index is the fragile part of this design. Two rules keep it safe:

1. **Source arrays are append-only.** Never reorder or delete an item — add to the end. Reordering silently reassigns questions to the wrong packs.
2. **Editing an array means bumping `QuestionCatalog.MAPPING_VERSION`.** The seeder compares it against the value stored in DataStore and rebuilds every question row when they differ. That repairs any drift.

A rebuild resets per-question enable flags. Pack-level toggles and unlocks are untouched.

As a backstop, `QuestionPackSeeder` drops any index that no longer resolves and `QuestionPromptResolver` bounds-checks every read, so an un-bumped edit degrades to a shorter deck rather than a crash mid-party.

### Where the prompts live

Official prompts live in a banner-marked **Official pack content** section of both `strings.xml`
files, grouped by deck with **every parallel array of a deck kept adjacent**. The quiz deck is the
exception: its six arrays live together in their own `strings_quiz.xml` (one per language). Premium
prompts are not in the app at all; they are downloaded (see [Premium](#premium) below).

```
Official pack content
  Truth or Dare        truth_texts, dare_texts
  Sticky dares         sticky_dares, _present_continuous, _duration_labels, _duration_seconds

strings_quiz.xml
  Quiz                 quiz_questions, quiz_options_a … quiz_options_d, quiz_correct_options
```

Adjacency is the point, not tidiness. The sticky-dare text used to sit 136 lines from the three
arrays it is index-aligned with, separated by the whole quiz deck — append an item to
one and it is genuinely easy to miss the other three, which is the drift this section is about.
Keep a deck's arrays together when adding one.

Reordering whole arrays is safe — resources are addressed by name. Reordering **items** inside an
array is what breaks pack membership.

---

## The packs

17 built-in packs — 14 official + 3 premium — plus however many the user writes themselves. Official packs are the original flat decks split by theme, so a group can pick the *kind* of night they want.

The three values of `PackTier` are what the setup screen groups by: `OFFICIAL` (free, on by default), `PREMIUM` (needs unlocking) and `CUSTOM` (authored, always unlocked).

### Truth or Dare — `truth_texts` (40) + `dare_texts` (52)

| Pack | Truths | Dares | Total |
|---|---|---|---|
| **Icebreakers** — light, safe for any group | 7 | 16 | 23 |
| **Confessions** — admissions, lies, guilt, phone dirt | 18 | 8 | 26 |
| **Party Animals** — physical, performance, silly & gross | 5 | 20 | 25 |
| **This Room** — the people present; absorbed the Love & Exes questions | 10 | 8 | 18 |

Every Truth-or-Dare pack deliberately holds **both** halves — see the empty-pool rule below.

### Sticky Dares — `sticky_dares` (22)

| Pack | Count | Theme |
|---|---|---|
| **Voices & Accents** | 7 | how you sound |
| **Verbal Tics** | 7 | speech patterns and word rules |
| **Body & Persona** | 8 | gestures, posture, character |

### Quiz — `quiz_questions` (150)

Every question has four options. Indices 0–29 are the original, easier questions; 30–149 are
general culture pitched harder, but never needing specialist knowledge.

| Pack | Count | Indices |
|---|---|---|
| **World Geography** | 19 | 9 originals + 30–39 |
| **Space & Science** | 22 | 12 originals + 40–49 |
| **Mixed Bag** — math, language, nature, everyday | 19 | 9 originals + 50–59 |
| **History** | 30 | 60–89 |
| **Arts & Culture** — painting, literature, music, myth | 30 | 90–119 |
| **Sports & Pop Culture** | 30 | 120–149 |

Avoid questions whose answer is disputed or depends on where the player went to school, especially
in Spanish: the number of continents (Latin America often teaches 5 or 6), the longest river in the
world (Nile vs. Amazon). Avoid answers that will change soon, such as records likely to be broken
or "most World Cups".

### Mini-games

**Mini-games** is the one pack with no question rows — mini-games are code, not prompts. `QuestionPackContentLoader` checks the pack's enabled flag directly, and the setup screen reports `MiniGame.entries.size` rather than a misleading zero.

### Premium

| Pack | Category | Content (pack bank `v1/packs.json`) |
|---|---|---|
| **Movie Night** | Quiz | `premium_movie_night.trivia` (40, four options each) |
| **Spicy** | Sticky Dare | `premium_spicy.sticky` (20) |
| **NSFW Confessions** | Truth or Dare | `premium_nsfw.truths` + `.dares` (20 + 20) |

Premium prompts are **not bundled**. They are downloaded from the pack bank (static JSON on GitHub
Pages), cached on the device, and dealt by `PremiumPackContentLoader`, so they have no `questions`
rows and no `QuestionSource` (`MAPPING_VERSION` 3 dropped them). The pack definitions themselves
(name, spice, tier) still live in `QuestionPackCatalog`. Format, failure handling and publishing:
[pack-bank.md](pack-bank.md).

On the setup screen a premium pack's count comes from the downloaded content. A pack with nothing
downloaded yet reads "Downloading…", "Couldn't download · tap to retry" (unlocked; the tap retries)
or "Downloads when you're online" (locked), and doesn't count toward enabling Start.

### Custom

Written by the user, so they have no catalog entry, no fixed count and no string arrays — their prompts are stored verbatim in `custom_entries`. They are always unlocked and are never touched by the seeder. Everything about them is in [custom-packs.md](custom-packs.md).

---

## The empty-pool rule

`EnabledPackContent.availableCategories` requires **both** truths and dares before offering `TRUTH_OR_DARE`. The picker holds the hero slot with a Truth card and a Dare card and has no way to hide one, so a deck with truths but no dares would hand back an empty prompt when someone picked Dare.

The other three categories need only their own list to be non-empty.

---

## Adding a pack

**Premium pack:** follow [premium-packs-runbook.md](premium-packs-runbook.md#2-add-a-new-premium-pack).
Its prompts go in the pack bank, not here; only steps 3 and 6 below apply to it.

**Official pack:**

1. Add prompts to the end of an existing source array, or add a new array to `values/strings.xml` **and** `values-es/strings.xml` (parallel arrays must stay the same length). Put it in the right banner section, next to the rest of its deck — see [Where the prompts live](#where-the-prompts-live).
2. If you added a new array, add a `QuestionSource` constant and wire it up in `QuestionPromptResolver`.
3. Add a `QuestionPackDefinition` to `QuestionPackCatalog` and list it in `all`. It declares a
   `SpiceLevel`, **not** an icon and an accent — those are derived from it by
   `SpiceLevel.iconRes` and `SpiceLevel.packAccent`, the same two an authored pack goes through.
   That is deliberate and there is no override: a curated pack must not be able to wear a look
   the create-pack screen has no way to produce. If a pack needs a look that does not exist yet,
   the fix is a change to the three levels, not an exception for one pack.
4. Add the index list to `QuestionCatalog.byPack`.
5. **Bump `QuestionCatalog.MAPPING_VERSION`.** Bump `QuestionPackCatalog.CATALOG_VERSION` only if you changed an existing definition's `tier` or `category`; a new pack is inserted on the next launch without it. See below.
6. Add the pack's name string (`pack_*`) in both languages.
7. Run `./gradlew connectedDebugAndroidTest`. `QuestionPackIntegrityTest` is what catches an index that does not resolve, a short parallel array, or a Truth-or-Dare pack missing a half.

No database migration is needed. Packs are seeded with `INSERT OR IGNORE` so existing toggles survive, and `deleteRetiredCatalogPacks` retires packs the catalog no longer defines — their questions cascade away. That query skips `PackTier.CUSTOM`, which is never in the catalog; see [custom-packs.md](custom-packs.md).

### `CATALOG_VERSION`, and what needs it

`INSERT OR IGNORE` has a blind spot: it never *updates*. A row that already exists keeps the tier and category it was seeded with, so on any device that has already launched the app, editing an existing definition would change nothing.

`QuestionPackCatalog.CATALOG_VERSION` closes it, the same way `MAPPING_VERSION` does for questions. When it differs from the value in DataStore, `QuestionPackSeeder` runs `resyncCatalog`, which rewrites `tier` and `category` on every catalog row and inserts any that are missing. `isEnabled` and `isUnlocked` are left alone — they are the user's: resetting them would switch a pack back on after they turned it off, or take back a premium unlock they paid for.

Bump it when you change a stored column — a definition's **tier** or **category**. Names, spice and question membership are read from code on every launch and need no bump.

---

## Unlocking a premium pack

Tapping a locked row opens `UnlockChoiceBottomSheet`:

| Option | Grants | Persisted where |
|---|---|---|
| **Watch a short ad** (ad branches only — hidden when `AdsProvider.supportsRewardedAds` is false, as on `main`) | This pack only, until the process dies | `SessionUnlocksSource` (in-memory) |
| **Unlock everything** | Every premium pack and unlimited custom packs, permanently | `remove_ads` purchase → `isAdFree` in DataStore, mirrored onto the premium rows' `isUnlocked` |

The purchase reuses the existing `remove_ads` product — see [ads.md](ads.md#premium--the-one-time-purchase). `GameConfigViewModel` treats `isAdFree == true` as "all premium unlocked" and keeps the premium rows' `isUnlocked` equal to it in both directions (`setPremiumUnlocked`). When a refund relocks them, the same write switches them off, so a refunded pack is never dealt.

A pack unlocked by ad is switched **on** immediately, and its meta line reads "Unlocked for this session" so the unlock doesn't look permanent. `isEnabled` is always ANDed with `isUnlocked` when building the UI model, so a locked pack can never read as enabled whatever the stored flag says.

---

## Feeding the game

`QuestionPackContentLoader.loadEnabledContent()`:

1. Runs `QuestionPackSeeder.seedIfNeeded()`.
2. Reads `getPlayableQuestions()` — questions in enabled packs, not individually muted (one JOIN, done in SQL).
3. Resolves each row's text through `QuestionPromptResolver` and pools it by category.
4. Reads `getPlayableEntries()` — the same idea over `custom_entries`, joining `custom_packs` too so a pack the user has withdrawn in the manager cannot deal — and pools authored text into the *same* lists, bypassing the resolver. See [custom-packs.md](custom-packs.md).

Both passes feed one set of pools through `DeckBuilder`, so the game screen draws from a single deck. Each prompt is wrapped in a `PackPrompt`, which keeps the id of the pack it came from.

`GameScreenViewModel` calls it once in `init` — packs cannot be toggled mid-game — and stores the result in `packContent`. Two things follow:

- **Prompt draws** — `buildChallengeContent()` reads from `packContent`. Two enabled Icebreakers-and-Confessions packs become one pooled truth list; the drawn `PackPrompt.packId` is looked up in the map `DealPackSource` loads next to the deck, and the result (`GameScreenState.dealPack`) is the label shown above the prompt. See [game-deal-flow.md](game-deal-flow.md#the-pack-label).
- **Trivia options are shuffled at deal time.** `TriviaPrompt.toQuizQuestion()` (`TriviaShuffle.kt`) shuffles all the options, so the stored key never decides which tile the answer sits under. Without it the key is learnable: Movie Night once shipped `A` correct 67% of the time, and always tapping the left button won two thirds of the paid pack. The shuffle covers official, premium and custom trivia alike, so **an authored key no longer has to be balanced to be fair**. Official keys are still spread across A–D. Premium keys stay on A or B on purpose, for older app versions (see [pack-bank.md](pack-bank.md)). It has to happen when the deal is built, not while rendering; the result is held in state, and re-shuffling on recomposition would move the tiles under the player's thumb.
- **A trivia prompt is an option list.** `TriviaPrompt(question, options, correctIndex)` holds two to four options. Every source builds it through `triviaPromptOf()` (`PackPrompts.kt`), which drops blank options and returns null when fewer than two remain or the key points at a dropped one, so a malformed row is skipped rather than dealt unanswerable.
- **Deal availability** — `availableCategories` is written into `GameScreenState.enabledCategories` and `availableDealTypes` filters on it. See [game-deal-flow.md](game-deal-flow.md).

`enabledCategories` defaults to all four so the first frame renders normally, then narrows when the load returns. The picker is never drawn against that default: the turn intro awaits the load before opening it, so its hero card is right on its first frame. See [game-deal-flow.md](game-deal-flow.md#the-turn-intro).

---

## Key Files

| File | Role |
|---|---|
| `res/values/strings.xml`, `res/values-es/strings.xml` | **The prompts themselves**, in two banner-marked sections, grouped by deck |
| `res/values/strings_quiz.xml`, `res/values-es/strings_quiz.xml` | The quiz deck: questions, four option arrays and the key |
| `data/models/QuestionSource.kt` | Stable source enum + `QuestionRef` |
| `data/local/appData/appDataSource/QuestionCatalog.kt` | **The categorisation** — index lists per pack, `MAPPING_VERSION` |
| `app/src/androidTest/.../QuestionPackIntegrityTest.kt` | The only automated guard on the index seam |
| `data/local/appData/appDataSource/QuestionPackCatalog.kt` | The 17 pack definitions, and `CATALOG_VERSION` |
| `ui/common/SpiceLook.kt` | Spice → icon and accent, for built-in and authored packs alike. The `ic_spice_*` drawables are spice-only and untinted — see [custom-packs.md](custom-packs.md#the-spice-icons) |
| `data/local/entities/QuestionEntity.kt` | Question → pack row |
| `data/local/entities/QuestionPackEntity.kt` | Pack enabled / unlocked row |
| `data/local/dao/QuestionDao.kt` | Playable-question JOIN, counts, `replaceAll` |
| `data/packs/QuestionPromptResolver.kt` | Source + index → text (the only `R.array` map) |
| `data/packs/QuestionPackSeeder.kt` | Keeps both tables in sync with the catalog — skips `PackTier.CUSTOM` |
| `data/packs/QuestionPackContentLoader.kt` | Enabled packs → playable deck |
| `data/packs/DeckBuilder.kt` | Pools official and authored prompts, each tagged with its pack |
| `ui/views/game/gameScreen/DealPackSource.kt` | Pack id → name, icon and accent for the in-game label |
| `data/models/PackPrompts.kt` | `PackPrompt`, `EnabledPackContent` and the empty-pool rule |
| `data/local/appData/appDataSource/SessionUnlocksSource.kt` | Rewarded-ad unlocks |
| `ui/views/gameConfig/ui/QuestionPacksSection.kt` | The three groups — Official, Premium, Custom |
| `ui/views/gameConfig/ui/CustomPackGroup.kt` | The Custom group's rows, count and Manage link |
| `ui/views/gameConfig/PackLabel.kt` | Resource-or-literal pack name, so one row serves built-in and custom |

---

## Related

- [custom-packs.md](custom-packs.md) — packs the user writes themselves
- [game-config.md](game-config.md) — the setup screen the packs live on
- [game-deal-flow.md](game-deal-flow.md) — how deal availability is consumed
- [ads.md](ads.md) — rewarded ad and the `remove_ads` purchase

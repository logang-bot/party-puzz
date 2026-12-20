# Custom Packs

Packs the user writes themselves. Reached from **Settings → Your packs**, and drawn from in-game exactly like the built-in decks.

`PackTier.CUSTOM` had existed as a placeholder since the pack system landed; this is the feature behind it.

---

## Why authored text needs its own tables

A built-in prompt is split across three places so it stays translatable — the text lives in `strings.xml` and a `questions` row points at it by `(QuestionSource, index)`. See [question-packs.md](question-packs.md).

**A prompt the user typed has no translation to point at.** So custom packs get two tables of their own:

| Table | Holds |
|---|---|
| `custom_packs` | Name, description, topic, spice, `createdAt`, `isAvailable`. The things `QuestionPackCatalog` supplies for a built-in pack. |
| `custom_entries` | The prompt text itself, plus whatever the entry's type needs. |

Both hang off `question_packs.id` with `ON DELETE CASCADE`, so a custom pack still gets an ordinary `question_packs` row. That row is what carries the tier and the session flag, and what the seeder and the content loader join against — a custom pack is a normal pack that happens to keep its content elsewhere.

### Why not nullable columns on `questions`?

Three reasons, in increasing order of importance:

1. `QuestionSource`'s whole contract is "which resource deck". A `CUSTOM_TRUTHS` value would force a bogus branch in `QuestionPromptResolver.primaryArrayOf()`, whose `when` returns an `R.array`, and would make `sizeOf()` meaningless.
2. Trivia needs three extra fields and sticky dares one, so it would mean ~5 permanently-null columns on the ~200 built-in rows — and the `"<SOURCE>_<index>"` primary key collides across custom packs.
3. **`QuestionDao.replaceAll()` does `DELETE FROM questions`** every time `QuestionCatalog.MAPPING_VERSION` changes. Keeping authored text in a table the seeder cannot address is a structural guarantee, not a `WHERE` clause someone forgets in a later refactor.

### The two ways custom packs used to die

Both were real, and both are now guarded:

- `QuestionPackSeeder` calls `deleteRetiredCatalogPacks(...)` on **every launch** to retire packs the catalog no longer defines. A custom pack is never in the catalog, so the query carries `WHERE tier != 'CUSTOM'`. Without it every authored pack disappears on the *next* app start — which passes a same-session smoke test.
- `replaceAll()` needs no guard: it only touches `questions`.

---

## The two flags

A custom pack has **two** on/off switches, in two tables, answering different questions. Conflating them was a real bug: both screens wrote `question_packs.isEnabled`, so switching a pack off in the manager only unchecked it on the setup screen, where it stayed listed.

| Flag | Table | Means | Set from |
|---|---|---|---|
| `isAvailable` | `custom_packs` | Offer this pack when setting up a game at all | The switch on the pack card in the manager |
| `isEnabled` | `question_packs` | Play it *this* session | The pack row on the setup screen |

A built-in pack needs only the second, because `QuestionPackCatalog` decides which packs exist. An authored pack has no catalog, so `isAvailable` is what plays that role — it is how a user retires a pack without deleting it, and without it cluttering every future setup screen.

`GameConfigViewModel` filters on it (`customSummaries.filter { it.isAvailable }`) before mapping, so a withdrawn pack is absent from the Custom group rather than merely unchecked. `hasEnabledPack` then follows for free.

**Withdrawing also disables.** `CustomPackDao.setAvailability` writes both flags in one `@Transaction`, because a pack that is not offered must not still be dealing; switching it back on re-enables it, which is how a freshly written pack arrives too. `CustomEntryDao.getPlayableEntries()` *also* joins `custom_packs` and requires `isAvailable = 1` — belt and braces on purpose, the same structural guarantee `deleteRetiredCatalogPacks` gets from its `tier != 'CUSTOM'` clause rather than trusting one transaction to have run.

---

## Data model

```kotlin
enum class SpiceLevel { MILD, MEDIUM, SPICY }

enum class CustomEntryType(val category: PackCategory) {
    TRUTH(PackCategory.TRUTH_OR_DARE),
    DARE(PackCategory.TRUTH_OR_DARE),
    STICKY_DARE(PackCategory.STICKY_DARE),
    TRIVIA(PackCategory.QUIZ)
}
```

`CustomEntryType.category` mirrors `QuestionSource.category` so the content loader can fan out over authored entries with the same `when` it already uses. `TRUTH` and `DARE` are separate values for the same reason `OFFICIAL_TRUTHS` and `OFFICIAL_DARES` are: they are separate pools, and a pack holding only one half is worth flagging.

**The authoring screen does not show them as two, though.** Truth and dare are one game deal at the table, so step 01 offers three cards, not four, and which half it is is asked in step 02. That grouping is `EntryDeal` — a UI enum in `ui/views/customPacks/model/EntryDeal.kt` — with `CustomEntryType.deal` and `EntryDeal.defaultType` bridging the two. Nothing below the UI changed: the enum, the rows, the pooling and the counts are untouched, so merging the picker did **not** merge the pools.

There is deliberately **no mini-game type** — mini-games are code, not prompts — so an author can write truths, dares, sticky dares and trivia, and nothing else.

**A pack's topic is a shelf label, not a filter.** `PackTopic` (`data/models/PackTopic.kt`) holds eight generic topics — *Friends & inside jokes*, *Big night out*, *Food & drink*, *Couples*, *Family*, *Work crowd*, *Pop culture*, *Travel*. It is deliberately **not** a `PackCategory`: the content loader pools by each *entry's* type, never by the pack's, so a pack may hold any mix at once, and labelling one "Truth or Dare" would promise a filter that does not exist. The topic is only ever read to draw a chip.

**Spice decides how a pack looks — every pack.** It picks the icon and accent and shows as a chip; nothing filters on it. Built-in packs carry one too (`QuestionPackDefinition.spice`), so the three levels are the entire look vocabulary and a curated pack cannot wear something the create screen has no way to produce. See [question-packs.md](question-packs.md).

---

## What each entry type stores

| Type | Fields used | Notes |
|---|---|---|
| `TRUTH` / `DARE` | `text` | Pooled straight into `truths` / `dares`. |
| `STICKY_DARE` | `text`, `durationSeconds` | Duration is picked from `StickyDurationPresets` — 60 / 300 / 600 / 1800 s. |
| `TRIVIA` | `text`, `optionA`, `optionB`, optional `optionC` / `optionD`, `correctOption` | **Two to four** options. A and B are required; C and D are optional and a blank one is dropped, so the game shows two, three or four tiles. The game shuffles the options at deal time, so an author who puts the right answer in slot A every time does not make their pack guessable — see [question-packs.md](question-packs.md). |

`correctOption` is stored as a one-character `TEXT` (`"A"` to `"D"`) because Room has no built-in `Char` converter; it is widened back to a `Char` at the boundary. The form refuses to save when the option marked correct is blank. `optionC` and `optionD` were added in database v15 (`MIGRATION_14_15`); entries written before that keep null in both and play as two-option questions.

### Sticky dares: the two generated fields

`StickyDarePrompt` carries four fields, but authoring only asks for two:

- **`presentContinuous`** falls back to the dare text. The ticker reads *"&lt;player&gt; is &lt;presentContinuous&gt; for &lt;durationLabel&gt;"*, and it is also the dedup key in `GameScreenViewModel` that stops one player collecting the same sticky dare twice — so it must never be blank. The authoring validator enforces non-blank text for exactly this reason.
- **`durationLabel`** is generated from the picked seconds via the `sticky_dare_duration_minutes` plural, so it still localises even though the dare text does not. Built-in sticky dares carry a hand-written label in a parallel array instead.

---

## The playability warning

`EnabledPackContent.availableCategories` requires **both** truths and dares before `TRUTH_OR_DARE` is playable — the reveal screen offers both cards with no way to hide one.

That rule applies to the whole pooled deck, not per pack, so a truths-only custom pack is perfectly playable next to one that has dares. The manager therefore **warns and never blocks**:

| Warning | When |
|---|---|
| `EMPTY` | No entries yet |
| `TRUTHS_ONLY` | Has truths, no dares |
| `DARES_ONLY` | Has dares, no truths |

Shown on the pack card in the manager and as a line under the header in the editor.

---

## Free-version limits

Free users may have **1** custom pack holding up to **5** entries. Buying premium (the
`remove_ads` product, see [ads.md](ads.md#premium--the-one-time-purchase)) lifts both caps.

| Piece | Role |
|---|---|
| `domain/customPacks/CustomPackQuota` | `canCreatePack`, `canAddEntry(entryCount)`, and the `MAX_FREE_PACKS` / `MAX_FREE_ENTRIES` constants |
| `domain/customPacks/ObserveCustomPackQuotaUseCase` | Combines `isAdFree` with the pack count. Every pack counts, including ones switched off in the manager |
| `FreeQuotaHint`, `CustomPacksUpsellSheet`, `CustomEntriesUpsellSheet` (`ui/views/customPacks/ui/CustomPackQuotaViews.kt`) | The "Free version · 1 of 1 packs used" line and the premium sheets |

- **Only adding is blocked.** Packs and entries a free user already has above the caps (from before
  the limits existed, or after a refund) stay playable, editable and deletable.
- **Where it is enforced:** the manager's create button and the editor's add-entry button open the
  premium sheet instead of navigating. `CreateCustomPackViewModel` and `CreateCustomEntryViewModel`
  check again on save, so a new pack or entry over the cap is never written.
- **Editing is never blocked.** The save-time check only applies to a new pack (`packId == null`)
  or a new entry (`entryId == null`).
- The caps are enforced on the device only. That is deliberate: the authored content is the
  user's own, so the limit is a nudge toward premium, not protection of anything.

---

## Screens

| Screen | Package | Does |
|---|---|---|
| `CustomPacksScreen` | `ui/views/customPacks/list/ui` | The manager: every pack, its availability switch, edit/delete, the playability warning, sticky "Create new pack" CTA |
| `CreateCustomPackScreen` | `.../create/ui` | The pack shell in four numbered steps — name, topic, spice, description (140 chars) |
| `CustomPackEditorScreen` | `.../editor/ui` | A pack's contents; entries added one at a time |
| `CreateCustomEntryScreen` | `.../entry/ui` | One entry: step 01 picks the deal, steps 02–03 change to match, step 04 is the live "How it will play" preview |

All four end in the same sticky `CustomPackCta`, overlaid on the scrolling content behind a
`Modifier.ctaScrim()` so the list dissolves into the page base under the button rather than being
clipped by it. Their content reserves `bottom = 96.dp` to stay reachable. See
[theming.md](theming.md#sticky-bottom-ctas).

Every path through the entry screen is four steps, so the preview is always `04`:

| Deal | 02 | 03 |
|---|---|---|
| Truth or Dare | Which half | The prompt |
| Sticky dare | The dare | How long it sticks |
| Quiz question | The question | Two required options and two optional ones |

Colour follows the *deal*, not the half: `CustomEntryType.accent` gives truths and dares the same pink, so the page tint no longer flips as the author swaps sides, and the editor list tells them apart by label. The one place the two are contrasted rather than grouped — the step-02 toggle — is the one place they keep separate colours.

Creating a pack navigates straight into its empty editor, popping the create screen, so the next thing the author sees is "add your first entry". Editing an existing pack just pops back.

Colour and icon mappings are extension properties, keeping Compose types out of the data layer. They live in two files: `ui/common/SpiceLook.kt` for the pack's own look, which built-in packs read too, and `ui/views/customPacks/model/CustomPackLook.kt` for the topic label and the entry-type looks, which only this feature uses. `SpiceLevel.accent` resolves through the shared `PackAccent` enum (`SpiceLevel.packAccent` in `data/models`, then `PackAccent.color` in `ui/theme`), so a custom pack and a built-in one name their colour the same way.

### The spice icons

`ic_spice_mild_brain`, `ic_spice_medium_sparkle`, `ic_spice_spicy_flame` — a **dedicated** set, referenced from `SpiceLook.kt` and nowhere else. That is the point of them. The levels used to borrow `ic_lightbulb`, `ic_random` and `ic_whatshot`, which also mean the setup screen's hint, "randomise this player" and Bar punishment, so retuning the spice look meant dragging four unrelated screens with it. Those three drawables still exist and are still used by *those* screens; they are simply no longer spice.

The entry types draw from a second dedicated set, `ic_deal_*`, shared with the game screen's deal picker so a truth, a dare, a sticky dare and a trivia question wear the same glyph wherever they are drawn — `CustomEntryType.iconRes` and `DealAccent.iconRes` both point at it. Brain, sparkle and flame appear in both sets on purpose: spice and category are separate vocabularies that happen to have borrowed the same shapes, and either can be redrawn without the other following.

They carry **no colour of their own** — white strokes on a transparent fill, no `android:tint` — because every render site wraps them in `Icon(tint = …)`, and a `SrcIn` tint discards whatever the file said. Baking the accent in would look right only for as long as that stayed true. All three are stroked at 1.8 on the same 24×24 canvas, centred on (12,12), so they read as one set at the 15 dp the spice selector draws them at. `SpiceLook.kt` carries a preview of all three at their three real sizes.

---

## Schema

Database **v11**.

- `MIGRATION_9_10` creates both tables and the `index_custom_entries_packId` index.
- `MIGRATION_10_11` adds `custom_packs.isAvailable`:
  ```sql
  ALTER TABLE `custom_packs` ADD COLUMN `isAvailable` INTEGER NOT NULL DEFAULT 1
  ```
  Existing packs default to available, so nothing the user wrote disappears on upgrade.

The statements were verified against Room's own generated schema rather than hand-written: at the time `exportSchema` was flipped on temporarily, the build run once, and the `createSql` compared against `11.json`. Schema export is now on permanently (see [builds.md](builds.md#room-schema-export)), so `app/schemas/` always holds the JSON to diff against. This matters because a *registered* migration whose SQL doesn't match throws on open — `fallbackToDestructiveMigration()` does **not** rescue that path.

That check earned its keep on v11: Room compares **default values** during validation, so `isAvailable` needs `@ColumnInfo(defaultValue = "1")` on the entity as well as the Kotlin `= true`. A plain Kotlin default would have Room expect a column with no SQL default, and the `ALTER TABLE` above would fail validation on the next open.

---

## Key Files

| File | Role |
|---|---|
| `data/models/CustomPackModels.kt` | `SpiceLevel`, `CustomEntryType`, duration presets, the two drafts |
| `data/local/entities/CustomPackEntity.kt` | Pack metadata row |
| `data/local/entities/CustomEntryEntity.kt` | **The only table holding prompt text** |
| `data/local/dao/CustomPackDao.kt` | `CustomPackSummary` — metadata + both flags + per-type counts in one query; `setAvailability` writes the pair |
| `data/local/dao/CustomEntryDao.kt` | Entries per pack, and the playable JOIN (enabled **and** available) |
| `ui/views/customPacks/model/EntryDeal.kt` | The three cards step 01 offers, and the bridge to `CustomEntryType` |
| `data/repositories/CustomPackRepositoryImpl.kt` | Id generation, the paired-row insert, draft → entity |
| `data/packs/QuestionPackContentLoader.kt` | Second pass that pools authored entries into the same deck |
| `data/local/dao/QuestionPackDao.kt` | `deleteRetiredCatalogPacks` — the `tier != 'CUSTOM'` guard |
| `navigation/CustomPacksGraph.kt` | The four destinations |
| `ui/views/gameConfig/PackLabel.kt` | Resource-or-literal pack name, so one row serves built-in and custom |
| `ui/views/gameConfig/ui/CustomPackGroup.kt` | The Custom group on the setup screen |
| `ui/common/SpiceLook.kt` | Spice → icon, accent, label. Shared with the built-in packs; owns the `ic_spice_*` set |
| `ui/views/customPacks/model/CustomPackLook.kt` | Topic label, and entry type → icon, accent, label |

---

## On the setup screen

Authored packs appear in the **Custom** group alongside the official and premium ones, with the same row design, a live `Custom · 1/2` count, and a **Manage** link into the authoring flow. Toggling a row there is a per-session choice exactly as it is for a built-in pack — both write `question_packs.isEnabled`.

Only *available* packs get that far; the manager's switch decides which ones are listed at all, and the `Custom · n/m` count is over those. See [The two flags](#the-two-flags).

Two things had to change for that to work:

- **`PackUiModel.name`** was an `@StringRes Int` and could not hold a user-typed name. It is now a sealed `PackLabel` — `Resource` or `Literal` — resolved by `PackLabel.text()` at the render site.
- **`GameConfigState.hasEnabledPack`** counted only official and premium packs. Since the content loader pools authored entries into the same deck, an enabled custom pack is a playable game; leaving them out meant turning every official pack off disabled Start on a non-empty deck.

Details in [game-config.md](game-config.md).

---

## Related

- [question-packs.md](question-packs.md) — the built-in pack system this plugs into
- [game-config.md](game-config.md) — the setup screen
- [game-deal-flow.md](game-deal-flow.md) — how deal availability is consumed

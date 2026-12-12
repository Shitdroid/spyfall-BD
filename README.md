# Spyfall BD

An offline, pass-the-phone social deduction game for a mixed Bangladeshi group.
One phone, no account, no internet.

Android app: Kotlin + Jetpack Compose. Word bank: 471 bilingual words in 17 categories.

## How a round runs

1. **Setup.** Add 3–20 players. Choose difficulty, number of spies, spy hint mode, word language and categories.
2. **Private reveal.** Pass the phone. Each player taps *Reveal my card*, reads, then taps *Hide and pass*.
   The card hides again if the app leaves the foreground.
3. **Clue order.** A random speaking order is shown. It does not follow the reveal order.
4. **Clues.** Each player gives one spoken clue, in that order.
5. **Discussion.** The group argues. If the group is undecided, it can start a **hint round**: a new
   speaking order and one more clue per player. Default limit: 2 hint rounds.
6. **Accusation.** The group names one suspect (or one suspect per spy), then confirms. No secret ballots.
7. **Spy guess.** If every accused player is a spy, one spy gets a final guess from six words in the same category.
8. **Result.** Word, category, spies, accusation, guess and winner are shown. Play again keeps names and settings.

### Difficulty

Easy = easy words. Medium = easy + medium words. Hard = easy + medium + hard words.
A higher setting never removes an easier word.

### Multiple spies (optional)

Set spies to 2 or 3 at setup (max is players ÷ 3). Spies see each other's names on their private card.
The group must name every spy in the accusation. One wrong name and the spies win.

### House rules (optional toggles at setup)

- **No spy guess**: if the group names all spies, the group wins at once; the spy gets no final guess.
- **Lone wolves**: spies never see their teammates' names.
- **No word repeats**: a word is not used again until the pool runs out.
- **Unlimited hints**: remove the cap on hint rounds.

### Saved on the phone

The app keeps these in local storage (SharedPreferences, no internet, no account):

- **Player names and all settings** from the last game.
- **The round in progress.** If Android closes the app, the round is kept.
  The app always opens on setup; when a saved round exists, a **Resume round**
  button at the top of setup continues it at the same step, with the same word,
  spies and clue turn. A saved round is dropped if its word was removed.
- **Your own words** (see below).

"Quit round", "New setup" and starting a new game clear the saved round. Names and settings stay.

### Your own words

Setup → **My words** → **Add**. Type the word in English, in Bangla, or both
(a missing side is copied from the other). Pick a difficulty and a category, then tap
**Add this word**. The word is saved at once and its category is turned on.
Add words are marked `custom` in the app and are deleted with the ✕ next to them.

### Import and export word lists

Setup → **My words** → **Edit**, then:

- **Import list** opens the phone's file picker and reads a text file. One word per line:
  `English, Bangla, difficulty, category`. Tab or comma separated, a header row is fine,
  blank lines and `#` lines are ignored. Difficulty is `easy`, `medium` or `hard`
  (default medium). The category can be the id (`bd_food`), the English name or the Bangla name.
  A line without a valid category is skipped. Words already in your list are not added twice.
  The categories of the new words are turned on.
- **Export list** writes your words in the same format, so you can edit them in a
  spreadsheet and import them again on another phone.

### Spy help modes

- **None (classic)**: the spy sees a spy card and nothing else.
- **Category**: the spy sees the category too.
- **Decoy (hardest)**: the spy gets a fake word from the same category and a normal looking card,
  so the spy never learns the role. In this mode spies do not see each other either.

## Word database

The CSV was only the starting point. The app ships a compiled asset, `android/app/src/main/assets/wordbank.json`:

- one record per concept, with a stable id (`fuchka`, `kacchi_biryani`)
- English and Bangla labels on one record, so language switching does not change the odds
- `categories` as a list: 10 words that appeared in two CSV categories are merged, not duplicated
- `difficulty` on the concept, reviewed so every category has 12 easy / 9 medium / 7 hard
  (`bd_food` has 14 / 11 / 8, since it has 33 words)
- `image` field reserved for later; no images are bundled

Totals: 481 CSV rows → 471 words, 198 easy / 153 medium / 120 hard, 0 missing Bangla labels.

The bank loads once at app start and stays in memory. At 85 KB this takes a few milliseconds.
If the bank ever passes about 10,000 words, split it per category or move it to SQLite behind
`WordBank`. Round state is never stored; it lives in memory only.

To regenerate after editing `data/wordbank.ts` or `data/difficulty-overrides.json`:

```bash
node tools/build-wordbank.mjs
```

## Build

Requires JDK 17 and Android SDK 35.

```bash
cd android
./gradlew assembleDebug
```

APK: `android/app/build/outputs/apk/debug/app-debug.apk`

The release build is signed with the debug key so it installs directly:

```bash
./gradlew assembleRelease
```

## CI

`.github/workflows/android.yml` builds both APKs on every push to `main` and on pull requests,
and uploads them as workflow artifacts (`spyfall-debug-apk`, `spyfall-release-apk`).

## Not included yet

- Images for words (see the image feasibility note in the plan: only a small curated set is practical)
- Round history (past rounds are not kept)
- Timers

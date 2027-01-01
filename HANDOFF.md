# JEE PYQ Practice MVP — Handoff (bee3, Step 1)

Lineage: **Bee** (pre-handoff) → **bee2** (initial 0.1 shell, 12-file batch push, commit
`8f0aec6`) → **bee3** (Step 1: offline persistence + Subject/Chapter/Year picker, version 0.2).
bee2's verified MVP source was kept in place — this pass only extended it, no rewrites.

Repo: **`Bee7-creator/JEE-prep`**, branch `main`, project at repo root. History: the originally
named `jee-practice-mvp` never existed (404) and the connector lacked repo-creation permission
(403); the owner created `JEE-prep` and bee3 pushed the first commit (`8f0aec6`).

## Current Goal
Minimal local-first Android MVP (Kotlin + Jetpack Compose, Material 3 Dark) to test the core
JEE PYQ solving loop immediately, 100% offline. Version 0.2 (versionCode 2); Step 1 adds
JSON-backed question data, full progress persistence, and a Subject/Chapter/Year filter bar.

## Exact changes (bee2 pass, 0.1)
Created the initial 12-file shell — nothing else touched:

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties` — minimal Gradle setup
  (AGP 8.7.3, Kotlin 2.1.0, Compose plugin, google/mavenCentral).
- `app/build.gradle.kts` — namespace `com.bubblefloat.jee`, minSdk 24, target/compileSdk 35,
  Compose BOM 2024.12.01, activity-compose 1.9.3. NO Room/Retrofit/Firebase — per constraints.
- `app/src/main/AndroidManifest.xml` — single launcher activity only, no permissions.
- `app/src/main/res/values/themes.xml` — dark window background, NoActionBar.
- `app/src/main/java/com/bubblefloat/jee/Question.kt` — data model with all 11 required fields
  (`id`, `subject`, `chapter`, `year`, `isOutOfSyllabus`, `prompt`, `options`, `correctIndex`,
  `hint1Formula`, `hint2FirstStep`, `solutionStandard`, `solutionShortcut`).
- `app/src/main/java/com/bubblefloat/jee/SampleData.kt` — 5 hardcoded realistic JEE questions
  (2 Physics incl. 1 flagged out-of-syllabus, 2 Chemistry, 1 Maths), instant load, 0ms delay.
- `app/src/main/java/com/bubblefloat/jee/PracticeScreen.kt` — the entire core loop:
  - Top bar: Subject · Chapter + year + counter, pauseable per-question timer, subtle OOS
    syllabus toggle (FilterChip; OOS questions hidden by default, "OOS" badge when shown).
  - Question card + 4 option cards; answer locks, correct → green, wrong pick → red.
  - Prev/Next, instant swap, all session state keyed by `question.id` (never wiped on nav).
  - Responsive via BoxWithConstraints: >840dp splits Question 60% / Hints+Notes 40%;
    portrait stacks vertically.
  - 3-tier hint ladder, strictly ordered: Hint 1 (Formula) → Hint 2 (First Step) →
    Full Solution with Standard/Shortcut TabRow tabs.
  - After a wrong answer: 1-tap Mistake-Root tag row (Concept Gap, Silly/Calc, Sign/Unit,
    Misread, Time).
  - Auto-saving personal note: OutlinedTextField persisted to SharedPreferences
    (`jee_mvp` / `note_<question.id>`) on every keystroke + `Show note as pre-solution hint`
    Switch (`note_as_hint`), which surfaces the note above the hint ladder.
- `app/src/main/java/com/bubblefloat/jee/MainActivity.kt` — entry, wires SampleData → screen.
- `app/src/main/java/com/bubblefloat/jee/ui/theme/Theme.kt` — baseline M3 dark scheme.

## Step 1 changes (bee3, 2027-01-01) — persistence + picker
- NEW `app/src/main/assets/questions_jee.json` — all 5 questions moved out of `SampleData.kt`
  (still 0 dependencies, 0 network, instant load from assets).
- NEW `QuestionRepo.kt` — loads/parses the asset JSON (org.json, built into Android); falls
  back to `SampleData.fallbackQuestions` if the asset is missing or unreadable.
- NEW `LocalStore.kt` — lightweight persistence over the existing `jee_mvp` SharedPreferences
  (chosen over Room: 1 file, 0 new dependencies). Keys: `ans_<id>`, `hint_<id>`, `tag_<id>`,
  `time_<id>`, plus the existing `note_<id>` / `note_as_hint` (0.1 notes stay compatible).
  Answers, unlocked hint tiers, mistake-root tags, per-question timers and notes now survive
  app restarts.
- `SampleData.kt` — shrunk to a tiny fallback (2 questions: 1 Physics, 1 Maths); renamed
  `questions` → `fallbackQuestions`.
- `PracticeScreen.kt` (targeted edits only) — state maps seeded from LocalStore on start and
  written through on every change (answer tap, hint tier unlock, mistake tag, timer tick,
  note keystroke, note-as-hint toggle); new compact Subject / Chapter / Year filter bar above
  the practice loop (stable M3 `DropdownMenu` behind `OutlinedButton`s, horizontally
  scrollable); chapter list narrows to the selected subject and resets to All on subject
  change; empty-filter state now offers a "Reset filters" button.
- `MainActivity.kt` — loads questions via `QuestionRepo` (remember-wrapped) instead of
  `SampleData` directly.
- `app/build.gradle.kts` — versionCode 1 → 2, versionName "0.1" → "0.2" (installs over 0.1).

## Checks done (sandbox has no Android SDK / Gradle)
- Static pass on all 5 `.kt` files: brace/paren/bracket balance after stripping comments and
  string literals — all OK.
- XML well-formedness on `AndroidManifest.xml` and `themes.xml` — OK.
- Step 1: `questions_jee.json` validated (valid JSON; 5 questions; each has 4 options, valid
  `correctIndex`, all 11 model fields); brace/paren balance re-checked on all 7 `.kt` files —
  OK; fallback confirmed at 2 questions. Still no Gradle build in this sandbox — first real
  compile happens in Android Studio.

## Device checks pending (Lenovo Idea Tab Pro, for Moz) — after Step 1
1. Install 0.2 over 0.1 (versionCode 2 > 1 → `adb install -r`, no uninstall, notes preserved).
2. Questions render identically — they now come from `questions_jee.json` via `QuestionRepo`.
3. Persistence: answer a question, unlock hints 1–2, tag a mistake root, let the timer run
   ~30 s, type a note → kill the app → reopen → answer state, hint tiers, mistake tag,
   resumed timer and note all restored.
4. Filter bar: Subject=Chemistry → 2 questions and the Chapter dropdown lists only Chemistry
   chapters; add Year=2022 → 1 question. Changing Subject resets Chapter to All.
5. Empty combo (e.g. Subject=Maths + Year=2022) → "No questions match this filter." with a
   Reset filters button that restores the full list.
6. Rotate to landscape (>840dp): Question 60% / Hints-Notes 40% split still correct with the
   filter bar present; portrait stacks everything vertically.
7. Toggle OOS chip on → Communication Systems question appears with "OOS" badge (from JSON).
8. Hint ladder order still enforced; Hint 2 unreachable before Hint 1 is revealed.

## Known limitations / deferred
- No "reset progress" control yet — persisted answers/hints/tags/timers can only be cleared
  by uninstalling or clearing app data. Add a small reset button when needed.
- One mistake-root tag per question (by design); multi-tag can come later.
- Filter state (subject/chapter/year/OOS) is not persisted — resets to All on every launch
  (deliberate: fresh sessions start unfiltered).
- When a filter shrinks the list below the current index, position coerces into range and
  the timer follows the newly focused question (cosmetic at n=5).
- SharedPreferences chosen over Room for Step 1 (1 file, 0 dependencies); migrate to Room
  when the question bank grows past a few hundred or stats get complex.
- No Gradle wrapper committed (binary JAR not deliverable here) — Android Studio generates it.
- Push history: initial push blocked (repo absent + connector 403 on creation), unblocked
  when owner created `JEE-prep`; Step 1 pushed as a single batch commit via the z.ai GitHub
  connector. No `.github/workflows/` exists in this project — Workflow Guard not applicable,
  nothing deferred.

## Exact resume command
```
git clone https://github.com/Bee7-creator/JEE-prep.git && cd JEE-prep
```
Open the repo root in Android Studio (Koala+) → let it sync/generate the wrapper → Run on
the Idea Tab Pro.

# JEE PYQ Practice MVP — Handoff (bee3, initial 0.1 shell)

Lineage: **Bee** (pre-handoff) → **bee2** → **bee3** (this pass). bee2 produced and verified the
MVP source (model, sample data, practice screen, entry point) in the BubbleFloat working folder;
this pass re-hosted that verified code into the Jee-prep project without redoing it.

Note on repo: the originally named `Bee7-creator/jee-practice-mvp` never existed (404) and the
connector lacked repo-creation permission (403). The owner created **`Bee7-creator/JEE-prep`**
instead; this pass pushed the Android project at the repo ROOT (clones straight into Android
Studio) plus this HANDOFF.md as the first commit on `main`.

## Current Goal
Minimal local-first Android MVP (Kotlin + Jetpack Compose, Material 3 Dark) to test the core
JEE PYQ solving loop immediately, 100% offline. Version 0.1, versionCode 1.

## Exact changes (this pass)
Created `JeePyqMvp/` with 11 files — nothing else touched:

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

## Checks done (sandbox has no Android SDK / Gradle)
- Static pass on all 5 `.kt` files: brace/paren/bracket balance after stripping comments and
  string literals — all OK.
- XML well-formedness on `AndroidManifest.xml` and `themes.xml` — OK.
- No full Gradle build possible in this sandbox — first real compile must happen in
  Android Studio or on CI.

## Device checks pending (Lenovo Idea Tab Pro, for Moz)
1. Open project in Android Studio (Koala+), let it sync, build `app-debug.apk`, install.
2. Portrait: verify top bar (subject/chapter, timer ticking, Pause freezes it), answer a
   question (green/red reveal), Next/Prev keeps answers/hints/notes.
3. Rotate to landscape (Idea Tab Pro is wide >840dp): Question left 60%, Hints/Notes right 40%.
4. Hint ladder order: Hint 1 → Hint 2 → Full Solution tabs; verify Hint 2 not reachable
   before Hint 1 is revealed.
5. Answer incorrectly → Mistake-Root chips appear; tap one, navigate away and back — tag persists.
6. Type a note, toggle "Show note as pre-solution hint" on → note card appears above Hint 1;
   kill the app and reopen — note still there (SharedPreferences).
7. Toggle OOS chip on → 5th question (Communication Systems) appears with "OOS" badge.

## Known limitations / deferred
- Answers, hint steps, mistake tags and timers are session-only (in-memory); only notes and
  the note-as-hint toggle survive app restarts. Persistence layer deferred by design.
- Timer keeps the last question's clock when OOS filter removes the current question (index
  is coerced into range; cosmetic at n=5).
- No Gradle wrapper committed (binary JAR not deliverable here) — Android Studio generates it.
- GitHub push RESOLVED (2026-12-31): owner created `Bee7-creator/JEE-prep`; project + HANDOFF.md
  pushed as the first commit on `main` via the connector (single batch push). No
  `.github/workflows/` was pushed — none exists in this project, Workflow Guard not applicable.

## Exact resume command
```
git clone https://github.com/Bee7-creator/JEE-prep.git && cd JEE-prep
```
Open the repo root in Android Studio (Koala+) → let it sync/generate the wrapper → Run on
the Idea Tab Pro.

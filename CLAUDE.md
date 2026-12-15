# TUSMindSpace – instructions for Claude Code

## What this project is
A college individual project (TUS, Advanced Mobile App Development): a simple mindfulness and
wellbeing app for TUS students. Kotlin + Jetpack Compose, Android only.

The student who owns this project has to EXPLAIN every line of code to a lecturer, and is new to
Android. So the number one rule is:

> **Keep the code bare bones, readable and explainable. Simple beats clever, every time.**

## How we work: numbered steps
The steps are in `notes/STEPS.md`. I will ask for one step or a range (e.g. "do steps 6–10").
For a range, do the steps in order WITHOUT stopping between them, but still do items 1–6 below
for EACH step (one commit per step). Only stop early if something fails that you can't fix, or a
step needs something from me (e.g. a file or key). For each step:

1. Do ONLY what the step asks. Don't add extra features, screens, settings or "nice to haves".
2. Build it: `./gradlew assembleDebug`. Fix any errors until it builds.
3. If an emulator is running (`adb devices` shows one), install it with `./gradlew installDebug`.
4. Append a section to `notes/LEARNING_NOTES.md` (this folder is git-ignored) with:
   - the step number and title
   - which files changed and what each one does, in plain English
   - any new Kotlin/Compose/Android idea used (e.g. "what is a ViewModel?"), explained simply
   - 3 questions a lecturer might ask about this step, with short answers
5. Commit with a clear message in the form `type: short description`
   (types: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `style`). One step = one commit.
6. Push to GitHub (`git push`, or `git push -u origin <branch>` the first time on a branch).
7. At the end of the step (or range), STOP. Tell me in a few short bullets what you did and
   exactly what to tap/check on the emulator. Do not start steps I haven't asked for.

Never rewrite git history (no force-push, no rebase, no amending pushed commits, no changing
commit dates).

## Code style rules (important)
- Fewest files and lines that do the job. No unused code, no placeholders for "future" features.
- Architecture is deliberately simple: **Screen (Compose) → ViewModel → Room DAO**.
  - No Hilt/Koin/dependency-injection libraries. The database is created once in
    `MindSpaceApplication` and ViewModels get it from there (use `AndroidViewModel`).
  - No separate repository layer unless a step asks for one.
- Every class and every non-trivial function gets a 1–2 line comment saying what it does and why,
  in plain English. Comment anything that is "Android magic" (permissions, intents, WorkManager).
- Use plain, descriptive names (`saveMood`, `journalEntries`), not abbreviations.
- Avoid advanced Kotlin unless needed: no custom extension-function tricks, no complex generics,
  no long chains of Flow operators. `StateFlow` + `collectAsState()` is fine.
- Hard-code simple content (meditation list, campuses, contact details) in
  `data/Content.kt` rather than building systems for it.
- UI: Material 3. Every screen's content goes inside a scrollable column limited to 720dp wide
  so it works on phones AND tablets, in portrait AND landscape.

## Tech setup (don't change without asking)
- Android Studio Quail → AGP 9.3.x, Gradle 9.5, Kotlin 2.4, JDK 17.
  compileSdk 37, targetSdk 36, minSdk 26. Package: `ie.tus.mindspace`.
- **AGP 9 has built-in Kotlin.** Never apply `org.jetbrains.kotlin.android` or `kapt` in
  `app/build.gradle.kts`. App-module plugins: `android.application`, `kotlin.compose`,
  and `ksp` (for Room).
- Add every new library through the version catalog `gradle/libs.versions.toml`.
  Pick versions compatible with the setup above; don't upgrade existing versions unless the
  build requires it (and say so).
- Development is on Windows; testing is on the emulator only (no physical Android device).

## Data rules
- **Room is the source of truth.** Screens read from Room and write to Room.
- Every Room entity uses `id: String = UUID.randomUUID().toString()` as its primary key (so rows
  can be uploaded to Firestore later without clashing). Times are stored as `Long` epoch millis.
- During development, when the database version changes, destructive migration is fine
  (explain what it means in the notes).
- Firebase is optional at runtime: **the app must build and run without `google-services.json`
  and without a Maps API key.** Cloud features just show "not configured" in that case.

## Secrets and placeholders
- Never commit `google-services.json`, `local.properties`, keystores or API keys.
  The Maps key lives in `local.properties` as `MAPS_API_KEY=...`.
- Never invent TUS phone numbers, emails, addresses or coordinates. Use obvious placeholders like
  `"TODO: Student Support phone"` and `// TODO: replace with real campus coordinates`.

## Git branches
- Normal work happens on `main`.
- These features MUST be built on their own branch and then merged into `main` with
  `git merge --no-ff` (so the branch shows in the history), then pushed:
  `feature/notifications`, `feature/contact-us`, `feature/maps`, `feature/firebase`.

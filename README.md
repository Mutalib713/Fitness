# Bloom 🌸

A private, offline-first fitness & nutrition app for Android, built with love as a personal gift.
Bloom leads with the **Eat** pillar (because diet does most of the work for weight loss) and
supports it with a gentle **Move** pillar of at-home, no-equipment workouts guided by an
animated coach and an offline voice.

## What's inside

**Eat**
- Personal daily calorie, protein, carb, fat and water targets (Mifflin-St Jeor, with safe
  minimums — Bloom never prescribes crash-diet calories).
- A curated **Ghanaian food database** and a 7-day everyday meal plan (jollof, waakye, banku,
  light soup, red-red, kenkey…) with real per-serving macros.
- Water tracker with reminders, and simple one-tap meal ticking.

**Move**
- Programs: Glute Builder, Full Body Burn, Flat Belly & Core, Chest Lift & Posture,
  10-Minute HIIT, Face/Neck & Glow, plus warm-up and cool-down.
- A **30-Day Bloom Challenge** with rest/stretch days built in.
- An animated 2D coach figure (custom skeletal engine) that demonstrates every move, with
  step-by-step instructions, muscle targets, and an **offline voice coach**.

**Progress**
- Weekly weight tracking with a trend chart, streaks, and workout history.

## Privacy

Bloom requests **no internet permission at all**. Everything — profile, logs, weight —
stays on the phone. It works fully offline.

Bloom offers general wellness guidance, **not medical advice**.

## Tech

- Kotlin, Jetpack Compose (Material 3), MVVM
- Room (logs) + DataStore (profile/settings), all content bundled as JSON assets
- AlarmManager reminders (re-registered on reboot), Android TextToSpeech voice
- minSdk 26, targetSdk 35

## Building

CI (GitHub Actions) builds a signed `Bloom.apk` on every push to the feature branch and
attaches it to the **bloom-latest** release. Locally:

```bash
./gradlew assembleRelease      # -> app/build/outputs/apk/release/app-release.apk
./gradlew testDebugUnitTest    # unit tests (nutrition math)
```

### Installing on the phone
Download `Bloom.apk` from the latest release, open it on the phone, and allow
"install from unknown sources" the first time. Updates install over the top.

> Note: for this personal gift the release keystore is committed so every build is signed
> identically (so updates install cleanly). For a public / Play Store app you would keep the
> keystore secret instead.

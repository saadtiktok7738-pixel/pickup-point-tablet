# pickup-point-tablet

A full-screen kiosk for the school gate that resets itself after every guardian and has an operator fallback.

## Decisions

**Everything runs on the device.** Staff at the gate scan whoever arrives to collect a child and see whether they are on the approved list. A phone at the school gate should keep working when the network does not, and biometric images should not travel for a simple check.

**Liveness before the match.** A spoof should never get a similarity score to argue about.

**One thing per project.** `KioskController` is a small state machine (attract, capturing, result, back to attract) driven by timers. The activity takes a still with CameraX `ImageCapture`, runs identify on the engine worker, and a long press opens an operator PIN prompt for the manual path.

**Thresholds live in one file.** `Policy.kt`, because the right numbers depend on your cameras: 0.85 for matching and 0.60 for liveness are where I started.

**A false accept here is the expensive mistake, so the threshold is deliberately high and any doubt goes to a staff member.**

## Setup

- **SDK:** `app/libs/` needs the FaceOnLive aar; it comes from https://github.com/FaceOnLive/Face-Recognition-SDK-Android.
- **Licence:** Licence: ask FaceOnLive for a key for your machine code, then set `face.license=` in `local.properties`.
- **Build:** Open the folder in Android Studio (Hedgehog or newer, JDK 17) and let Gradle sync.
- **Device:** Run it on a real arm64 phone. The emulator camera is not good enough for liveness.
- **Try it:** Tap the screen to start a check. Long-press anywhere to open the operator PIN prompt.

## Credit and related

Uses the FaceOnLive Android SDK for detection, templates, liveness and the on-device gallery. SDK repo: https://github.com/FaceOnLive/Face-Recognition-SDK-Android

For the server-side version of this whole flow, see https://github.com/faceonlive/idv-agent.

# LyricLens

A free-first ambient music and synchronized-lyrics project for Ray-Ban Meta Display glasses, controlled from an Android phone.

## Cost and service limits

- No monthly subscription or paid per-song recognition API is planned.
- Proposed recognition: **Chromaprint + AcoustID**. AcoustID is free for non-commercial use only; commercial use requires a separate arrangement. Respect its rate limit (about 3 requests/second per user).
- AcoustID requires an application key. From **January 1, 2027**, fingerprint lookups also require the individual user's AcoustID user key. Never embed a user's key in source code.
- Timed lyrics: LRCLIB's public API, when a matching record exists. Coverage is incomplete and lyrics rights/service terms still apply.
- Spotify Premium is not required and is not used as a lyrics-display license.

## Intended architecture

1. **Glasses and display:** Meta Wearables Device Access Toolkit (DAT) Android SDK.
2. **Audio input:** a short, user-initiated audio segment. A production-supported glasses-microphone route must be verified before promising end-to-end operation.
3. **Recognition:** Chromaprint fingerprint generated locally through Android NDK/JNI, then looked up with AcoustID.
4. **Lyrics:** LRCLIB synchronized lyrics when available.
5. **Display:** current and next timed lyric lines on compatible glasses; phone remains the control surface.

## Important technical limitation

Meta's current Android DAT materials list synchronized PCM audio streaming through the camera stream as **experimental and unavailable for production publishing**. That may block a production-supported glasses-microphone capture route today. The Android starter therefore does not pretend to capture glasses audio or identify songs. A phone-microphone fallback must be explicitly approved and will only start after tapping Listen.

## Repository status

- `index.html` is a static visual preview only.
- `android/` contains the initial native Android/Meta DAT project scaffold.
- The Listen button is deliberately disabled until the audio path, recognition, and lyrics flow are implemented and tested.
- No microphone, camera, location, or contacts permissions are declared in the starter app.
- DAT analytics opt-out is enabled in the Android manifest.
- No raw audio is currently captured or stored.
- No ACRCloud, AudD, or other metered recognition provider is used.

## Setup

See [android/README.md](android/README.md) for Android Studio setup and the Meta Wearables Developer Center credentials needed for DAT.

## Official references

- [AcoustID web service and API-key rules](https://acoustid.org/webservice)
- [Chromaprint](https://acoustid.org/chromaprint)
- [Meta Wearables DAT](https://developers.meta.com/wearables/device-access-toolkit/)
- [Meta Android SDK](https://github.com/meta/meta-wearables-dat-android)
- [LRCLIB API docs](https://lrclib.net/docs)
- [LRCLIB terms](https://lrclib.net/terms)

## Publish

GitHub Actions publishes the static preview to GitHub Pages on pushes to main.

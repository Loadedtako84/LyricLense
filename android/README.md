# LyricLens Android starter

This folder is the beginning of the native Android companion app for Ray-Ban Meta Display glasses.

## Open the project

1. Install Android Studio and JDK 17 or newer.
2. Open this `android/` folder in Android Studio.
3. Allow Gradle to sync. The project uses Google's Maven repository, Maven Central, Meta Wearables DAT 1.2.0, Kotlin, and Jetpack Compose.
4. Register a project in the [Meta Wearables Developer Center](https://developers.meta.com/wearables/), enable Developer Mode in the Meta AI app, and obtain the app ID and client token.
5. Put these values in `android/local.properties` (never commit this file):

```properties
mwdat_application_id=YOUR_APPLICATION_ID
mwdat_client_token=YOUR_CLIENT_TOKEN
```

## Current state

This is a compile-oriented starter screen, not a working recognizer yet. The Listen button is deliberately disabled. It does not request microphone permission, capture audio, identify songs, or display lyrics.

## Recognition plan and important limits

- **AcoustID + Chromaprint** is the proposed no-monthly-fee recognition path. Chromaprint is a native C/C++ library, so Android needs an NDK/JNI integration before the API can be called.
- AcoustID requires an application key. Its service is free for **non-commercial use only** and asks clients to stay under roughly 3 requests/second. Starting **January 1, 2027**, fingerprint lookups also require each user's own AcoustID user key. The app must let the user connect that key securely; it must never be embedded in source code.
- LRCLIB can provide timed lyrics when a matching record exists; availability is not guaranteed.
- Meta DAT provides the glasses connection and display APIs. Its current Android SDK documents synchronized PCM audio streaming as experimental and unavailable for production publishing. That is a potential blocker for a fully supported glasses-microphone capture path; we must verify the supported audio route before claiming this app works end-to-end.
- The phone microphone can be considered only as an explicitly approved fallback. It must never start without the user's Listen tap.

## Privacy defaults

- DAT analytics opt-out is enabled in the manifest.
- No camera permission, location permission, contacts permission, or microphone permission is declared in this starter.
- No audio is captured or stored.
- Do not enable continuous listening.

## Next implementation steps

1. Finish DAT registration, session creation, and display rendering using Meta's official Android samples.
2. Verify a production-supported way to receive a short audio sample from the glasses microphone.
3. Integrate Chromaprint through the Android NDK and AcoustID lookup, including app-key and user-key setup.
4. Query LRCLIB and render time-synced lyric lines with lock/unlock and manual re-sync.
5. Build and test on the actual phone and glasses before calling it functional.

# LyricLens

A free-first ambient music and synchronized-lyrics project for Meta Ray-Ban Display glasses.

## Cost goal

**No monthly recognition subscription and no paid per-song recognition API.** The previous ACRCloud/Cloudflare recognition backend is being removed. Do not add ACRCloud, AudD, or another metered recognition provider without explicit approval.

## Intended architecture

1. **Glasses connection:** Meta Wearables Device Access Toolkit (DAT) in a companion Android or iOS app. DAT supports microphone/audio and display capabilities on compatible glasses; exact capabilities depend on device, app approval, and software version.
2. **Ambient song recognition:** ShazamKit's Android or Apple SDK, using the Shazam catalog. ShazamKit can match a segment of background music and is designed to work in noisy ambient environments.
3. **Timed lyrics:** LRCLIB's public API, which requires no API key and provides synchronized LRC lyrics when a matching record exists. It is community-contributed and not complete. Follow its client identification, throttling, and Retry-After rules. Lyrics may be copyrighted; the app must respect applicable rights and service terms.
4. **Display:** Show the current and next timed lyric lines on the glasses. Keep the phone as the setup/control surface.

## Current status

- index.html is a static preview. Its Listen button does not request microphone access or claim to identify a song.
- Native Meta DAT + ShazamKit integration is **not implemented yet**.
- LRCLIB lookup and timed lyric rendering are **not implemented yet**.
- Spotify is not used to synchronize lyrics. Spotify's developer policy prohibits synchronizing Spotify content with visual media; Premium does not grant a general lyrics-display license.
- No camera, location, contacts, background recording, or audio storage is part of the intended design.

## Privacy requirements

- Request microphone access only after an explicit Listen action.
- Capture only the short audio stream needed for recognition, then stop it.
- Prefer matching directly in ShazamKit rather than uploading or storing raw recordings.
- Lock Lyrics pins the current matched track until the user unlocks or stops it.
- Never enable continuous listening by default.

## Development roadmap

1. Build the native companion app for the user's phone platform.
2. Integrate Meta DAT and verify microphone/audio stream and display APIs for the exact glasses model.
3. Feed PCM mono audio to ShazamKit and return track metadata plus match timing.
4. Query LRCLIB by exact title, artist, album, and duration; prefer syncedLyrics and handle missing matches and rate limits gracefully.
5. Advance the lyric line using the match offset plus elapsed playback time; provide a manual re-sync action.
6. Test in quiet and noisy public environments. Do not claim production readiness until the glasses mic and display paths are tested on-device.

## Official references

- Meta Wearables DAT: https://developers.meta.com/wearables/device-access-toolkit/
- Meta Wearables FAQ: https://developers.meta.com/wearables/faq/
- ShazamKit Android SDK: https://developer.apple.com/shazamkit/android/
- ShazamKit overview: https://developer.apple.com/shazamkit/
- LRCLIB API docs: https://lrclib.net/docs
- LRCLIB terms: https://lrclib.net/terms

## Publish

GitHub Actions publishes the static preview to GitHub Pages on pushes to main.

# LyricLens

A free-first synchronized-lyrics companion for Ray-Ban Meta Display glasses, controlled from an Android phone.

## Current state

- The Android app now searches LRCLIB for songs and displays timestamped lyrics when available.
- The app includes a start/pause/restart timing preview and a Lock Lyrics toggle.
- The lyrics preview starts at the beginning of the selected track. It does **not** yet recognize ambient music or synchronize to a song already playing.
- The Meta DAT display integration and glasses audio-identification path are not yet implemented.
- No microphone permission or audio capture is included in the current app.
- The web page is a static project preview.

## Cost and service limits

- LRCLIB's public API is available without an API key. Song coverage is incomplete; some tracks have only plain lyrics or no match.
- No monthly subscription or paid per-song recognition API is currently integrated.
- Spotify Premium is not required and is not used as a lyrics-display license.
- AcoustID is not used for ambient recognition: its own FAQ says it cannot identify short audio snippets. Its application key should not be added to this project for that purpose.

## Next steps

1. Complete and test Meta DAT registration, display session, and rendering on the glasses.
2. Verify the supported glasses audio input route and permissions.
3. Add short, user-initiated song recognition that can identify ambient snippets without a required monthly subscription.
4. Feed the recognized track and current playback offset into the synced-lyrics timeline.
5. Test Lock Lyrics, re-sync, and stop behavior on the actual glasses.

See [android/README.md](android/README.md) for the Android app and test instructions.

# LyricLens Android starter

This folder contains the native Android companion app scaffold for Ray-Ban Meta Display glasses.

## Current implementation

- Search LRCLIB by song title and optional artist.
- Show matching records and indicate which ones have timestamped (LRC) lyrics.
- Select a synced record and preview the current and next lyric lines against its timestamps.
- Start, pause, restart, and lock/unlock the selected song.
- Uses LRCLIB's public API without an API key. Requests identify the app with a User-Agent and are made only after the user searches.
- No microphone permission is requested and no audio is captured or stored.

## Try the lyrics feature

1. Open the `android/` folder in Android Studio with JDK 17 or newer.
2. Let Gradle sync.
3. Run the app on an Android phone with internet access.
4. Search a song title (add the artist to narrow results), choose a result marked as having synced lyrics, then tap **Start preview**.

The preview runs from the beginning of the song. It is a test of LRCLIB lookup and timestamped lyric rendering; it does not listen to music or know the current position of a song playing elsewhere.

## Glasses integration still to do

1. Complete Meta DAT registration and connection/session setup.
2. Render the selected and current lyric lines through the DAT display APIs on Ray-Ban Meta Display.
3. Implement the user-initiated audio identification path. AcoustID is not suitable for short ambient snippets; its FAQ says it does not identify short snippets. Do not build this feature around AcoustID.
4. Verify the supported audio input route on the actual glasses. Meta's current FAQ describes microphone/audio capabilities, but the exact supported route and permissions must be validated against the current Android SDK and hardware.
5. Connect recognized song metadata and playback position to the LRCLIB lookup/timeline, then test on the phone and glasses.

## Privacy

- No camera, location, contacts, or microphone permission is declared.
- No audio capture or recording.
- No background listening.
- DAT analytics opt-out remains enabled in the manifest.

## Meta DAT setup

Register a project in the [Meta Wearables Developer Center](https://developers.meta.com/wearables/), enable Developer Mode in the Meta AI app, and configure the app ID and client token in `local.properties` as described in the Meta Android SDK documentation. Do not commit credentials.

## References

- [LRCLIB API docs](https://lrclib.net/docs)
- [Meta Wearables DAT](https://developers.meta.com/wearables/device-access-toolkit/)
- [Meta Android SDK](https://github.com/meta/meta-wearables-dat-android)

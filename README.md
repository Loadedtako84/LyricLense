# LyricLense

A mobile-first prototype interface for ambient music identification and synchronized lyrics.

## Current status
- Listen/Stop control with an explicit microphone capture of up to 8 seconds.
- Lock Lyrics toggle in the interface.
- No audio upload, storage, or music playback.
- Not yet connected: audio fingerprinting, song identification, licensed timed lyrics, or lyric synchronization.

## Publish
The GitHub Actions workflow in `.github/workflows/pages.yml` publishes the static site to GitHub Pages on pushes to `main`. Enable Pages in **Settings → Pages** and select **GitHub Actions** as the build source. The published URL will appear there after the first successful workflow.

## Important glasses limitation
A normal URL shortcut on Ray-Ban Meta Display must not be assumed to access the glasses microphone. This preview requests the current browser device's microphone after the user taps Listen. A supported Meta microphone integration and any required platform approval must be validated separately.

## Next steps
1. Validate the supported Meta glasses microphone API/runtime.
2. Select an audio-fingerprinting provider and obtain credentials.
3. Select a licensed timed-lyrics provider and confirm display rights.
4. Add a secure backend for recognition and lyrics; do not expose provider secrets in this static frontend.

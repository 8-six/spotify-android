# Quackify TODO

Target: match the everyday workflows of the official Spotify Android app while keeping Quackify’s dark Encore theme, artwork-led screens, compact navigation and green playback accents. Use the [Android skills](.agents/skills/README.md) for interaction, layout, accessibility and motion. Compare against the same account tier, region and device where possible.

`[x]` means implemented. Device verification has its own checklist.

## Navigation and design

- [x] Replace the profile bottom sheet with a leading-edge sidebar. Keep the avatar entry points, account switcher, profile, notifications, friend activity, What’s New, history and settings.
- [x] Add a shell-wide inward swipe outside Android’s Back gesture inset. Give child gestures priority. Keep swipe-to-close, Back, scrim tap and a visible Close button.
- [ ] Verify the sidebar on a device: avatar and edge swipe from each tab and detail screen; return to the same scroll position; Back, swipe and scrim dismiss in the correct order; modal sheets take priority; system Back still works in gesture navigation. Check RTL, keyboard, TalkBack, large text, landscape and split screen.
- [x] Review Home, Search and Library together. Align header and avatar placement, chip spacing, artwork sizes and row actions. Preserve the existing navigation and artwork hierarchy.
- [ ] Review playlist, album, artist, show and episode screens. Use shared Encore headers, rows and actions where behavior matches. Keep real differences such as episode progress and credits.
- [ ] Review the mini player, Now Playing, lyrics, queue and device picker as one flow. Align controls, feedback and transitions. Keep Canvas and artwork color where they identify the current recording.
- [ ] Clean up Settings, profile, empty states, errors and option sheets. Remove repeated headings, filler, decorative badges and redundant dividers. Keep real unread indicators and actionable messages.
- [ ] Touch targets are now 48 dp for shared icon buttons, detail-screen back buttons, comment Post, emoji and share-colour controls. Still to check on device: remaining custom controls, labels, focus order, contrast, reduced motion, RTL and 200% text across the main journeys. Capture a phone and tablet reference for visual review.

## Playback and account reliability

- [ ] Reproduce Standard-flavor login on the current build. Cover sign-in, restart, expiry, switch account and sign-out ([#183](https://github.com/23fpsz/Quackify/issues/183), [#182](https://github.com/23fpsz/Quackify/issues/182), [#78](https://github.com/23fpsz/Quackify/issues/78)).
- [ ] Reproduce the wrong-recording report. Verify the exact studio, live or instrumental version before using a fallback; cover stale cached matches and fallback disabled ([#181](https://github.com/23fpsz/Quackify/issues/181)).
- [ ] Recheck the nine-second stall, long-session stops and unexpected pauses on Nightly. Cover network loss and recovery, Bluetooth, gapless, crossfade/Automix and transitions on different account tiers ([#52](https://github.com/23fpsz/Quackify/issues/52), [#82](https://github.com/23fpsz/Quackify/issues/82), [#8](https://github.com/23fpsz/Quackify/issues/8)).
- [ ] Verify album-end behavior with autoplay, repeat and shuffle in each combination. Preserve the displayed queue and stop when autoplay is disabled ([#72](https://github.com/23fpsz/Quackify/issues/72)).
- [ ] Verify notification controls, widget state, audio focus, media buttons and Bluetooth output names/icons on physical devices ([#154](https://github.com/23fpsz/Quackify/issues/154), [#148](https://github.com/23fpsz/Quackify/issues/148)).
- [ ] Complete Connect parity for active-device names, handoff both ways, remote queue edits and reconnect. Verify the remote pause fix landed for [#147](https://github.com/23fpsz/Quackify/issues/147).
- [ ] Verify Android Auto shuffle/repeat indicators and like actions, including voice integration where supported ([#141](https://github.com/23fpsz/Quackify/issues/141), [#76](https://github.com/23fpsz/Quackify/issues/76)).
- [ ] Verify which completed plays reach Spotify’s Recently Played. Handle retry and duplicate reports, and keep accounts isolated ([#77](https://github.com/23fpsz/Quackify/issues/77)).

## Library, offline and audio quality

- [ ] Verify Library pagination on a large account, including filtered playlists, folders, reconnect after a partial load and the ordering in the add-to-playlist sheet ([#169](https://github.com/23fpsz/Quackify/issues/169), [#180](https://github.com/23fpsz/Quackify/issues/180)).
- [ ] Resolve local files inside synced playlists and Liked Songs to the correct imported files. Handle unavailable and ambiguous files without playing a different track ([#178](https://github.com/23fpsz/Quackify/issues/178)).
- [ ] Validate song and podcast downloads, airplane-mode startup, offline browsing, storage usage, removal and recovery when a file is moved. Compare against Spotify’s Offline Backup behavior separately.
- [x] Add supported streaming quality choices (done: separate Wi-Fi and mobile Automatic/Normal/High for premium accounts, unit-tested ranking; still open: separate download quality and lossless — verify on device) — original item: add supported streaming quality choices for Wi-Fi and mobile data, separate download quality, and a clear indicator for the actual stream. Assess lossless on supported accounts and devices ([#41](https://github.com/23fpsz/Quackify/issues/41), [Spotify audio quality](https://support.spotify.com/us/article/audio-quality)).
- [ ] Compare volume normalization and equalizer behavior to Spotify. Expose only controls the selected output path can honor.
- [ ] Reproduce unexpected liked songs before changing write behavior. Trace mutation ownership across retries, device switches and account switches with scrubbed logs ([#179](https://github.com/23fpsz/Quackify/issues/179)).

## Catalog, social and integrations

- [ ] Add audiobook discovery and search, book and chapter pages, exact chapter playback, synced resume, Home progress and entitlement-aware errors. Cover audio-only books with multiple chapters ([#15](https://github.com/23fpsz/Quackify/issues/15), [#45](https://github.com/23fpsz/Quackify/issues/45), [#66](https://github.com/23fpsz/Quackify/issues/66)).
- [ ] Verify podcast episode identity, video, chapters, transcripts, speed, resume and progress across Home and show pages ([#35](https://github.com/23fpsz/Quackify/issues/35), [#66](https://github.com/23fpsz/Quackify/issues/66)).
- [ ] Compare collaborative playlist invites, contributors and permissions. Assess [Jam](https://support.spotify.com/us/article/jam), Blend and Messages individually. Document account and service dependencies before adding UI.
- [ ] Compare personalized Home, radio, mixes and discovery. Assess interactive DJ, AI Playlist and Wrapped only where an end-to-end flow is available to this client.
- [ ] Assess ListenBrainz as an optional alternative to Last.fm ([#174](https://github.com/23fpsz/Quackify/issues/174)). Keep scrobbling separate from Spotify history.
- [ ] Define Android TV, casting and external integrations as separate compatibility work ([#140](https://github.com/23fpsz/Quackify/issues/140)). Keep the Android app’s core flows the first priority.

## Performance and verification

- [x] Avoid repeating first-row playlist prefetch when a later page arrives. Retain the combined Library list between unchanged compositions.
- [ ] Record reproducible cold/warm start, time-to-first-audio, tab/playlist scroll frame times, request counts and background memory on a representative mid-range device. Save the baseline and compare each optimization against it.
- [ ] Trace Home, Search and Library for redundant reads, canceled/restarted queries, unbounded pagination and repeated artwork decoding. Keep cached results account-scoped and preserve retry behavior.
- [ ] Trace recomposition while playing, scrolling and using the sidebar. Keep position ticks in seek/progress rendering. Stop animation and video work when the corresponding UI is hidden.
- [ ] Profile buffer recovery, prefetch, next-track transitions and network handoff. Keep speculative work outside the foreground playback path and measure effect on start time, dropped frames and data use.
- [ ] Add targeted regression tests (queue order and Nightly update selection are covered; offline recovery, paging, account changes and gesture arbitration is covered by a pure-function test; paging and YouTube take matching are covered; offline recovery and account changes are not) for queue order, offline recovery, paging, account changes and gesture arbitration. Add a device smoke checklist to Nightly verification; a successful build alone does not establish parity.
- [x] Clear existing Android lint errors: Android Auto media search registration, receiver flags, resource reads and missing translations.
- [ ] Verify the in-app update flow for the fork’s Nightly channel. Preserve side-by-side installation and signing-key continuity.

- [ ] Match the current Spotify shell (compared from device screenshots): sidebar card and account row, gradient Liked Songs tile and fourth Create tab are done; kept on purpose: the artwork-tinted Home header; still different: Audiobooks and Wrapped chips, Premium and Stats sidebar entries, grey artwork-tinted Now Playing, device label styling. Verify on device.

## Nightly device smoke test

Use a test account and a device or emulator with gesture navigation. For each run, record the APK SHA, Android version, device model and account tier. Record pass/fail per step and link a scrubbed log for failures.

1. Install the previous Nightly alongside stable. Open Nightly Settings, check for updates, then install the current Nightly. Verify the two packages still coexist and the Nightly session survives the upgrade.
2. On Home, Search, Library and a detail page, open and dismiss the sidebar by tap, inward swipe, scrim and Back. Verify that a scroll, track action or system Back gesture does not also open it. Repeat with a modal open, then with TalkBack, RTL and large text.
3. Sign in, restart, switch accounts and sign out. Check that Library, queue, history and Home do not carry data across accounts.
4. Play an album to the end with repeat and autoplay off, then repeat with each enabled separately. Add a track to the queue, move it and confirm the shown order matches playback.
5. Download a track and a podcast episode, restart in airplane mode and play both. Return online and verify Library paging and playback recover.
6. With a second Connect device and Android Auto available, verify transfer in both directions, remote queue edits, notification controls and a voice search. Check the same track’s elapsed position on both devices after 30 seconds.

Reference builds: [fork Nightly](https://github.com/8-six/spotify-android/releases/tag/nightly) and the official Spotify Android app.

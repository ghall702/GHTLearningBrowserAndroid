# GHT Learning Browser for Android

George Hall Tuition's web browser for Android: a fork of Firefox for Android, currently based on **Firefox 162.0.2**.

This repository holds only what differs from Firefox. The scripts download the exact Firefox release, apply our changes and build the app. Mozilla's prebuilt Gecko engine is reused, so only the app itself is compiled.

## What's different from Firefox

- Its own name, logo and package ID (`com.georgehalltuition.browser`), so it installs alongside Firefox.
- [George Hall Library](https://library.georgehalltuition.com/) is pinned on the home screen. Wikipedia is the only other default shortcut.
- Telemetry and crash reporting are off, and so are sponsored shortcuts, stories and search suggestions.
- Mozilla's welcome screens and Firefox Terms of Use prompt are skipped.
- The app icon picker is hidden, because its choices are Firefox logos.

It is a normal browser: it does **not** filter websites or restrict what learners can open.

## Building

You need Linux, git, Python 3, about 50 GB of free disk and 16 GB of RAM.

```sh
scripts/fetch.sh   # Firefox source, build tools, Android SDK (accepts Google's SDK licences)
scripts/apply.sh   # patches, artwork, renaming
scripts/build.sh   # APK goes in dist/
```

The APK is for 64-bit ARM (`arm64-v8a`), which covers almost all current phones and tablets.

### Signing

By default the APK is signed with a debug key belonging to the machine that built it. That is fine for testing, but Android will refuse an update signed with a different key. Before giving the app to anyone, create a keystore, **back it up somewhere safe**, and build with:

```sh
GHT_KEYSTORE=/path/to/ght.jks GHT_KEY_ALIAS=ght GHT_KEYSTORE_PASS=... scripts/build.sh
```

Never commit the keystore or its password.

## Changing things

| To change | Edit |
|---|---|
| App name | `APP_NAME` in `config/upstream.env`, and `static_strings.xml` in patch 0001 |
| Home screen shortcuts | `patches/0003-home-shortcuts.patch` |
| Logo and colours | `tools/make_branding.py`, then run it (needs Pillow) |
| Privacy defaults | `patches/0002-privacy-defaults.patch` |

To change app code, edit it under `work/firefox`, then save it with `git -C work/firefox diff -- <files>` as a new file in `patches/`. `apply.sh` resets `work/firefox/mobile/android`, so save your work first.

## Updating

Firefox security fixes only reach this app when it is rebuilt on a newer release, so plan to update with every Firefox release (roughly monthly, plus urgent fixes):

1. Set `FIREFOX_TAG` and `FIREFOX_COMMIT` in `config/upstream.env` to the new release.
2. Run the three scripts. If a patch no longer applies, fix it against the new source.

## Known limits

- Help pages still open Mozilla's support site, and Sync still uses Mozilla accounts.
- Names of Mozilla's own services, such as Firefox Suggest, are left as they are.

## Licence

Mozilla Public License 2.0, as for Firefox (see `LICENSE`). If you distribute the app, you must make this source available to its users. The bundled Figtree font is under the SIL Open Font License (`branding/Figtree-OFL.txt`).

Firefox is a trademark of the Mozilla Foundation. This project is not made or endorsed by Mozilla.

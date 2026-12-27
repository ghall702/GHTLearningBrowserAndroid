<div align="center">

<img src="docs/images/logo.png" width="112" alt="GHT Learning Browser logo: a web globe with a gold bookmark">

# GHT Learning Browser

**A web browser for George Hall Tuition learners that only opens learning sites.**

<a href="https://github.com/ghall702/GHTLearningBrowserAndroid/releases"><img src="docs/images/download.png" width="360" alt="Download for Android"></a>

</div>

<div align="center">

| Opens on Student Zone | Learning sites work | Everything else is blocked |
|:---:|:---:|:---:|
| <img src="docs/images/screenshot-student-zone.png" width="240" alt="Student Zone open in the browser, showing links to Moodle and Microsoft 365"> | <img src="docs/images/screenshot-library.png" width="240" alt="The George Hall Library sign-in page open in the browser"> | <img src="docs/images/screenshot-blocked.png" width="240" alt="A message saying this site isn't available, with a button back to Student Zone"> |

</div>

## Installing

1. On the phone or tablet, tap **Download for Android** above and open the newest release.
2. Under **Assets**, tap the `.apk` file for your device:
   - `armeabi-v7a`: 32-bit devices, including the Amazon Fire HD 8 (2020).
   - `arm64-v8a`: most other current phones and tablets.
3. Open the download. If Android asks, allow your browser to install apps, then tap **Install**.

This is a test version signed with a temporary key, so it must be uninstalled before a later version signed with the permanent key can be installed.

## About this repository

GHT Learning Browser is a fork of Firefox for Android, currently based on **Firefox 162.0.2**. This repository holds only what differs from Firefox. The scripts download the exact Firefox release, apply our changes and build the app. Mozilla's prebuilt Gecko engine is reused, so only the app itself is compiled.

## What's different from Firefox

- Its own name, logo and package ID (`com.georgehalltuition.browser`), so it installs alongside Firefox.
- The default shortcuts are [George Hall Library](https://library.georgehalltuition.com/), Student Zone and Twinkl.
- Telemetry and crash reporting are off, and so are sponsored shortcuts, stories and search suggestions.
- Mozilla's welcome screens and Firefox Terms of Use prompt are skipped.
- The app icon picker is hidden, because its choices are Firefox logos.

- **Only approved learning sites open.** Anything else, including search engines, shows a "This site isn't available" page. See [The site lock](#the-site-lock).
- New tabs, the home button and the built-in home screen all go to [Student Zone](https://georgehalltuition.com/studentzone).
- Search suggestions are always off, and extensions can't be installed.

## The site lock

The approved list is [`config/allowed-sites.txt`](config/allowed-sites.txt), one site per line. It is built into the app, so after changing it you need to rebuild and reinstall.

What the lock does not do:

- It checks the page being opened, not what is embedded in it. An embedded video or activity on an approved page works even if it is hosted elsewhere.
- `lovable.app` and `supabase.co` cover everyone's projects there, not only ours.
- It only controls this browser. To stop learners using Chrome or other apps, use the device's own controls (Google Family Link, Intune or another device manager).

## Building

You need Linux, git, Python 3, about 50 GB of free disk and 16 GB of RAM.

```sh
scripts/fetch.sh   # Firefox source, build tools, Android SDK (accepts Google's SDK licences)
scripts/apply.sh   # patches, artwork, renaming
scripts/build.sh   # APK goes in dist/
```

By default the APK is for 64-bit ARM (`arm64-v8a`), which most current phones and tablets use. For 32-bit devices such as the Amazon Fire HD 8 (2020), set `GHT_TARGET=arm-linux-androideabi` when running `scripts/build.sh` to get an `armeabi-v7a` APK.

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
| Approved sites | `config/allowed-sites.txt` |
| Student Zone address | `STUDENT_ZONE_URL` in `SiteLock.kt` (under `overlay/`) |
| Default shortcuts | `patches/0003-home-shortcuts.patch` |
| Logo and colours | `tools/make_branding.py`, then run it (needs Pillow and Shapely) |
| Privacy defaults | `patches/0002-privacy-defaults.patch` |
| Passkeys (turned off) | `patches/0007-no-passkeys.patch` |

To change app code, edit it under `work/firefox`, then save it with `git -C work/firefox diff -- <files>` as a new file in `patches/`. `apply.sh` resets `work/firefox/mobile/android`, so save your work first.

## Updating

Firefox security fixes only reach this app when it is rebuilt on a newer release, so plan to update with every Firefox release (roughly monthly, plus urgent fixes):

1. Set `FIREFOX_TAG` and `FIREFOX_COMMIT` in `config/upstream.env` to the new release.
2. Run the three scripts. If a patch no longer applies, fix it against the new source.

## Known limits

- Firefox Sync and the help links in Settings don't work, because Mozilla's sites are not on the approved list.
- Names of Mozilla's own services, such as Firefox Suggest, are left as they are.

## Licence

Mozilla Public License 2.0, as for Firefox (see `LICENSE`). If you distribute the app, you must make this source available to its users. The bundled Figtree font is under the SIL Open Font License (`branding/Figtree-OFL.txt`).

Firefox is a trademark of the Mozilla Foundation. This project is not made or endorsed by Mozilla.

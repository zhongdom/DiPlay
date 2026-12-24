# DiPlay

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · [Français](README.fr.md)

[Download & website](https://shihabal3amri.github.io/DiPlay/) · [Release](https://github.com/shihabal3amri/DiPlay/releases/tag/v0.2.23) · [Report a problem](https://github.com/shihabal3amri/DiPlay/issues/new/choose)

![DiPlay home](site/assets/home.png)

## Personal fork notes — 2024 XPeng G9 (E38)

This fork is based on upstream DiPlay 0.2.23 and adapts it for the non-BYD **2024 XPeng G9 (E38)** head unit (Android 10, 2400×1200). It has only been verified on this vehicle, so other models and firmware versions are not guaranteed. It installs beside the upstream app with the independent package name `com.shihab.diplay.xpeng`, so it does not overwrite or upgrade `com.shihab.diplay`.

Changes in this fork:

- **Reverse camera no longer reconnects CarPlay in split screen.** A session that starts in split screen now negotiates the full-screen canvas and declares full-screen + split-screen CarPlay view areas, starting on the split area. Entering and leaving the reverse-camera full window switches view areas instead of tearing down the session. View-area switches apply as soon as the view has its new size and cover the old frame until the iPhone renders the new area, avoiding the flash when leaving the reverse camera. **CarPlay in the head unit's split screen is enabled by default**; leave **Picture-in-picture and multi-window resolution** off for normal 1:2 split-screen use. With a second view area, CarPlay on Automatic dock puts the dock at the bottom; choose Driver's side to keep it there.
- **Linear dock icon and XPeng car button.** The launcher/dock icon (`ic_launcher_diplay`) is a dark rounded tile with a white linear screen/play glyph, so it stays visible in the app list while matching line-style car docks; the in-app icon (`ic_carplay`) keeps the upstream green icon. The CarPlay vehicle button uses the XPeng logo and default title `XPENG`; legacy BYD preset labels are migrated to `XPENG`.
- **Built-in image picker fallback.** Head units without DocumentsUI/gallery now list images from MediaStore and DiPlay's external `Pictures` folder, so changing the car-button icon no longer fails silently with no system picker.
- **Permission screen fallbacks.** Permission buttons try the standard Settings screens first, then the generic Settings/app-details screens, and show an in-app dialog instead of appearing to do nothing when a firmware has no matching activity.
- **Updates check this fork.** About → Check for updates reads `https://api.github.com/repos/zhongdom/DiPlay/releases`; publish a release with a newer tag, an `.apk` asset and a `SHA256SUMS.txt` asset (`<sha256>  <apk filename>`) signed with the same release key.
- **Default display preferences.** Fresh installs default to **Small CarPlay size**, **60 fps** and **100% resolution**; existing saved values are preserved. The custom resolution accepts 30–160%; values above 100% negotiate a larger CarPlay canvas and are downscaled on the head unit, so they may fall back to 100% when the hardware decoder cannot handle the enlarged stream at the selected frame rate.
- **Bluetooth-off recovery.** When the car switches Bluetooth off, wireless reconnect retries are bounded (5 attempts) and resume automatically when Bluetooth returns, instead of retrying forever every 30 seconds.
- **BYD-only UI and assets removed or disabled on non-BYD head units.** Built-in BYD car-brand presets/icons and the bundled `byd-hud-icons` assets were removed. BYD-only settings (advanced vehicle data, cluster map, ambient lighting, BYD/DiLink setup guide, BYD diagnostics) and runtime outputs are hidden or disabled unless the head unit reports BYD support. Shared BYD classes remain compiled for upstream compatibility but are not used on this model.

The release build uses `applicationIdSuffix = ".xpeng"` and requires local runtime authentication assets and a signing key; neither is committed to Git. Example local release build:

```sh
DIPLAY_AUTH_ASSETS_DIR="$PWD/runtime-assets" \
ANDROID_KEYSTORE_PATH="$PWD/runtime-keys/diplay-xpeng-release.jks" \
ANDROID_KEYSTORE_PASSWORD=... ANDROID_KEY_ALIAS=... ANDROID_KEY_PASSWORD=... \
./gradlew :mobile:assembleRelease
```

Changes are covered by the existing unit tests plus added reverse-camera view-area and local-image tests. The reverse-camera path has been verified in the Android emulator and unit tests, not yet on a physical 2024 G9 reverse camera.

## 0.2.23 — public preview

Install on the **car**, not the iPhone. No jailbreak, dongle, Mac, account or authentication server is required for use. Core CarPlay does not require ADB; optional dashboard, battery, wheel-speed and parked-video features do. Your head unit must permit APK installation. The APK supports Android 7.0+ (API 24); on Android 7.0–8.1, wired CarPlay is confirmed on one car and wireless is not yet confirmed on a vehicle. Wireless supports Wi-Fi Direct, the car’s existing hotspot or Existing Wi-Fi / Same LAN. Android 7.0–9 Wi-Fi Direct uses a firmware-dependent legacy path with generated group credentials and unverified requested frequency; see [Android 9 Wi-Fi Direct](docs/ANDROID9_WIFI_DIRECT.md). Android 10+ verifies its negotiated group frequency.

- Wired USB and wireless CarPlay with local authentication.
- BYD HUD navigation with arrows, distance and street names on verified firmware.
- Car hotspot support, improved audio buffering and saved receive diagnostics.
- Automatic address discovery, fixed-channel Wi-Fi fallbacks and successful-configuration memory.
- Icon/text size, resolution and frame rate; applying a display change reconnects CarPlay.
- Local diagnostic export. Reports are sent only if you choose to share them.
- Separate installation alongside DiAuto. Run one projection app at a time.

This is **not an Apple-certified product**. The APK bundles an experimental accessory identity recovered from public firmware, not a newly provisioned MFi identity for DiPlay. A bundled private key is extractable. Acceptance after future iOS updates, reliability across head units and suitability of that identity for general distribution are unresolved. This release invites community testing; it is not a guarantee of universal compatibility.

Earlier releases were tested on the development DiLink5.1 car: live windshield guidance and street names work, Car hotspot now starts CarPlay, and Wi-Fi Direct performance is substantially improved. Audio underrun recovery is improved in 0.2.15; remaining cutouts need current diagnostic reports. The 0.2.16 software Opus microphone fallback was accepted on a BOS Mini A1 head unit (Android 9) with an iPhone 12 on iOS 27. The floating-map test build was installed on the development DiLink 5.1 car; feedback led to the pinch corrections in 0.2.9. Earlier wheel-speed and video contributions were tested on a BYD Tang with DiLink 5.0 and an iPhone 15 Pro on iOS 27; wheel-speed dead reckoning in tunnels remains unverified. Broader head-unit and iOS compatibility is not guaranteed. The HUD firmware scope and cleanup limits are documented in [BYD navigation](docs/BYD_NAVIGATION.md).

## What’s new in 0.2.23

- Wired CarPlay should start much sooner where it waited for the iPhone's USB link, and two iPhones that share a car no longer ask "Trust This Accessory?" each time.
- Wireless CarPlay drops less: no restart about every 50 s while the CarPlay screen is closed and the iPhone plays audio, none every 11–19 s with a route running after a short stall, and a switch to IPv4 or IPv6 when the other does not work.
- Wireless music keeps the iPhone's speed when Wi-Fi loses packets, and a call microphone that fails or records only silence is rebuilt during the call.
- CarPlay reconnects less often when its window changes size, the quick menu no longer freezes touch on slow head units, and with **Video while parked** on, Back from the video player returns to CarPlay.
- A new **Settings → Permissions** page, an optional Now Playing view (experimental) for the dashboard, and French, Vietnamese and Brazilian Portuguese.
- New options, off by default: calls through the media output, dropping or bringing back the car's Bluetooth music, video over the iPhone's network, turning Bluetooth on automatically, asking which iPhone to connect, a weak head-unit mode and side-panel tiles with car values. The maintainer has not tested this release in a car.

See [0.2.23 release notes](docs/RELEASE-NOTES-0.2.23.md) and [validation](docs/VALIDATION.md) for contribution links and remaining physical tests. General stutter, calls/Siri, decoder and model-specific reports still need current-device evidence. [0.2.22 notes](docs/RELEASE-NOTES-0.2.22.md) remain available as historical guidance.

If a problem remains, reproduce it on **0.2.23**, then use **Settings → Diagnostics → Save diagnostic report**. Android 10+ normally saves to **Downloads/DiPlay**; Android 7.0–9 asks for storage access and saves there too. If unavailable, use **View report** or **Share** from the confirmation, which identifies external/private fallback storage. Review the `.txt` and attach it as a file to a matching [existing issue](https://github.com/shihabal3amri/DiPlay/issues), or [create one](https://github.com/shihabal3amri/DiPlay/issues/new/choose). Include vehicle/head-unit model, exact firmware and Android/DiLink, phone/iOS, connection backend, relevant settings, steps and failure time. Reports are shared only when you choose; never post your hotspot password.

## Documentation

[Existing Wi-Fi / Same LAN](docs/EXISTING_WIFI.md) keeps the iPhone and head unit
on an external router. See the guide for setup, build requirements and the
BYD DiLink 4.0 / Android 10 clean-install validation result.

- [Contributing](CONTRIBUTING.md)
- [Install and connect](docs/INSTALL.md)
- [Compatibility and troubleshooting](docs/COMPATIBILITY.md)
- [Smooth wireless CarPlay](docs/SMOOTH_WIRELESS.md)
- [Privacy and diagnostic reports](docs/PRIVACY.md)
- [Build from source](docs/BUILD.md) — select `mobile` for the main DiPlay app; `maphost` is a map sample.
- [Validation](docs/VALIDATION.md)
- [Release notes](CHANGELOG.md)
- [Credits and licenses](docs/THIRD_PARTY_NOTICES.md)

The app and the website include English, Arabic, Russian, Ukrainian, Spanish, Simplified Chinese, Traditional Chinese (Taiwan), Japanese, Italian, Korean, Turkish and French; the app is also available in Vietnamese and Brazilian Portuguese. Traditional Chinese uses Taiwan wording; the app also recognizes Hong Kong/Macao and explicit Hant selections without claiming separate regional translations. Choose the app language in Settings; on Android 13+, it stays synchronized with Android’s per-app language setting. See the [Traditional Chinese guide](README.zh-TW.md) for installation, settings, troubleshooting, privacy and build instructions.

## Source and credits

Based on [xcertplay](https://github.com/shilapi/xcertplay), GPL-3.0. The home/settings UI and website adapt [DiAuto](https://github.com/shihabal3amri/DiAuto), AGPL-3.0; that license is included in `docs/licenses`. Preserve those notices when distributing modifications. CarPlay and its icon belong to Apple Inc.; no Apple or BYD affiliation or endorsement is implied.

This repository starts with a clean public source snapshot. Local research, tester reports and release-signing secrets are excluded. The complete source corresponding to the APK is provided with every release; experimental runtime identity assets are described separately in the build instructions and notices.

## Local release packaging

The release APK intentionally contains the experimental accessory identity. The Git repository and source archive exclude all accessory and Android signing keys; tests generate synthetic identities at runtime. Source/CI builds omit runtime identity assets by default. Local release builds explicitly select an external asset directory. Publishing the APK makes its bundled identity extractable; building locally does not preserve that identity's confidentiality.

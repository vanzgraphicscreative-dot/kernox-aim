# KERNØX rebrand notes

KERNØX is a purple-UI rebrand of [AimBuddy](https://github.com/1337XCode/AimBuddy) (original project: https://github.com/1337XCode/AimBuddy). Based on AimBuddy. All credit for the original project goes to its authors. The upstream license (`LICENSE`) and copyright notices are kept unchanged, and this copy remains under the same AimBuddy Community Free Use License.

## Changes made (UI/branding only)

- **Site (`site/`)**: purple theme in `assets/css/style.css`, KERNØX title, brand mark, and "Based on AimBuddy" credit link in `index.html`. Added K favicon set (`favicon.ico`, `favicon-16x16.png`, `favicon-32x32.png`, `apple-touch-icon.png`, `android-chrome-*.png`, `assets/images/k-favicon.svg`, `site.webmanifest`). Replaced `assets/images/logo.jpg`. Updated `_config.yml` title/baseurl. `assets/js/app.js` is untouched.
- **Launcher icon**: new purple-gradient white "K" adaptive icon (`res/drawable/ic_launcher_{background,foreground,monochrome}.xml`) replacing the build-time TV-static generator (`app/static-icon.gradle`, removed along with its `apply from` line in `app/build.gradle`).
- **Floating circle**: `StaticBubbleView.kt` now draws the purple circle with the white K instead of TV static. Public API and touch/overlay behavior unchanged.
- **App UI**: Compose palette and default accent switched to purple (`ui/theme/Theme.kt`, `ui/AppViewModel.kt`, `res/values*/colors.xml`, `res/values*/themes.xml`, `AndroidManifest.xml`); native ImGui menu theme switched to purple (`cpp/renderer/imgui_menu.cpp`); notification icon is the K (`res/drawable/ic_stat_aim.xml`).
- **Visible names**: `AimBuddy` replaced with `KERNØX` in English/Russian/Chinese UI strings, native overlay translations (`cpp/utils/i18n.h`), debug app labels, shared-log header text, and local model store metadata (`model/index.json` titles/author only; ids and hashes unchanged).
- **Attribution**: "Based on AimBuddy" credit kept in the in-game Info tab (with upstream link), the app About row, the site, README, and this file.

## Not changed

- Application id `com.aimbuddy`, package names, JNI symbols, settings keys, file paths, update-check logic, detection/aim logic, and the site's `assets/js/app.js`.
- Remote GitHub release/model-store services still belong to the upstream author; they are not controlled by this local copy.


## Fix: app closed immediately on launch

The native library `libesp_native.so` links against the NDK's OpenMP runtime (`libomp.so`), because `CMakeLists.txt` links `OpenMP::OpenMP_CXX` when `find_package(OpenMP)` finds the NDK's copy. That file lives inside the NDK toolchain, which AGP does not package into the APK, so on a phone the library failed to load at startup with `dlopen failed: library "libomp.so" not found` and the app exited. `app/build.gradle` now has a `stageOpenMp` task that copies `libomp.so` (arm64-v8a) from the NDK into the packaged `jniLibs`, matching the upstream release APK. Verified on an Android 15 emulator: the app launches and reaches the home/models screen with no crash.

## Product key

- **Key website**: `kernox-keys/` (static page + `/api/generate` + `/api/verify`), deployed to Vercel at https://kernox-keys.vercel.app. Keys are minted there behind an admin password; environment variables `KERNX_KEY_SECRET` and `ADMIN_PASSWORD` hold the signing secret and the password.
- **Key format**: `KX-XXXX-XXXX-XXXX-XXXX-XXXX` (Crockford base32 of a random 5-byte payload plus a 7-byte HMAC-SHA256 tag). I/L/O are accepted as 1/1/0 and dashes/spaces are ignored.
A key can carry an expiry: append `|exp=<unix-seconds>` (e.g. from the website, which offers "1 day", "1 week", "1 month", "1 year", or none). An expired key is not valid.
Copy the key part only; the website shows the expiry separately.
- **App gate**: `ProductKey.kt` checks the key on the phone with the same secret and `ActivationScreen.kt` shows a purple activation screen until a valid key is entered. The activated key is stored in app-private SharedPreferences (`kernox_product_key`); no network is needed to activate. `MainActivity.onCreate` shows the gate before the existing home flow; all existing screens and logic are unchanged.
- **Own repo URLs**: the model store, update feed and releases page now point at `vanzgraphicscreative-dot/kernox-aim`, so the store lists the KERNØX model names and the app does not offer upstream AimBuddy updates.

## Build notes

Built with JDK 17, Android SDK platform 35, build-tools 36.0.0, NDK 29.0.13113456 and CMake 3.22.1. Release APK is signed with the local Android debug key (no release keystore was supplied), so it installs directly but is not suitable for Play Store publishing or a future signed upgrade.

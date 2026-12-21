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

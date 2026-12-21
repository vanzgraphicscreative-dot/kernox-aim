# KERNØX APK downloads

- `KERNOX-v0.3.5-beta.5-release.apk` ? main app, label `KERNØX`, package `com.aimbuddy` (arm64-v8a, Android 11+). Fixed build: includes `libomp.so` so the app no longer exits on launch, and includes the product key activation screen.
- `KERNOX-v0.3.5-beta.5-debug.apk` ? debug build, label `KERNØX Debug`, package `com.aimbuddy.debug`; installs beside the main app. Attached to the GitHub release rather than stored in git because of its size.

## Product key

The app asks for a product key on first launch. Generate one at https://kernox-keys.vercel.app with the admin password, then paste it into the app's activation screen and tap Activate. Keys can be set to expire after 1 day, 1 week, 1 month, or 1 year (or never).

Both builds are signed with a local Android debug key, so they install directly but are not signed with a private release key. See the GitHub Releases page for both files.

# Marshall Yandex Bridge

Early Android prototype for experimenting with a custom Android voice-interaction service as a target for the Marshall M button on a Pixel device.

## Build APK with GitHub Actions

1. Open the **Actions** tab.
2. Select **Build Android APK**.
3. Run **Run workflow** (or push a commit to `main`).
4. Open the completed run and download the `Marshall-Yandex-Bridge-debug` artifact.
5. Unzip it and install `app-debug.apk` on the phone.

## Current status

This is only a buildable prototype. It declares a silent voice-interaction service, but it does not yet detect Marshall button presses or control Yandex Music. Those behaviors require device testing and a reliable event/API path.

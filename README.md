# ANDROID-ROOT-ASSISTANT

A native Android device-diagnostics and model-specific rooting workflow app built with Kotlin and Jetpack Compose.

## Current features

- Detects manufacturer, brand, model, device codename, product, hardware, SoC (where exposed), Android/API version, security patch and build fingerprint.
- Copies a device report for compatibility research.
- Checks whether root is already installed.
- Root tab opens the installed Magisk app or official Magisk releases page and explains the patch/install workflow.
- Unroot option opens Magisk so the user can choose **Uninstall Magisk → Complete Uninstall**.
- Black/gold launcher shield and dark theme, plus ivory/gold light theme.
- GitHub Actions builds debug APK and a release APK signed with a fresh random key.

## Important rooting limitation

The app does **not** silently root a phone or bypass a locked bootloader. A normal Android app cannot grant itself superuser privileges or write protected boot partitions. Actual rooting requires a bootloader-unlock path permitted by the device maker, the exact matching stock boot/init_boot image, and verified model-specific fastboot instructions. The user must perform and confirm those steps.

The first validation target is Vivo V30, but it remains **NOT VERIFIED** until the exact regional model and firmware are checked. Never flash an image based only on a marketing name.

The Unroot button opens Magisk; it does not issue a blind partition flash. If restoring a stock image is necessary, use only the original image for the exact installed firmware. A wrong image can prevent booting.

## Build and download

Open **Actions → Build Android APK**, select the latest completed run, then download:
- `android-root-assistant-debug` for debug installation.
- `android-root-assistant-release` for the signed release APK.

The release workflow generates a new random signing key on every run. Because the key changes, a later release cannot update the previous install in place; uninstall the old app before installing a newly signed release. Do not use this setup for Play Store distribution or production updates. A persistent private signing key should be configured through GitHub Actions secrets for that.

## References

- Magisk: https://github.com/topjohnwu/Magisk
- Android platform-tools: https://developer.android.com/tools/releases/platform-tools
- Android bootloader architecture: https://source.android.com/docs/core/architecture/bootloader

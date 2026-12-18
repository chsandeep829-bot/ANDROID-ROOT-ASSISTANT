# ANDROID-ROOT-ASSISTANT

A native Android device-diagnostics and rooting-compatibility workspace, built with Kotlin and Jetpack Compose.

## Current build

- Detects Android manufacturer, brand, model, device codename, product, hardware, SoC (where exposed), Android/API version, security patch and build fingerprint.
- Copies a device report for model-specific compatibility research.
- Includes an optional, read-only check for an already-installed `su` binary. The check is user-triggered and does not install root.
- Provides compatibility and safety screens with black/gold dark mode and ivory/gold light mode.
- Builds a debug APK with GitHub Actions.

## Rooting limitations

There is no safe universal one-tap rooting method for every Android phone. A standard third-party Android app cannot silently unlock a locked bootloader or write protected boot partitions. Rooting support depends on the exact model/region, firmware build, OEM bootloader policy, partition layout and a tested recovery path.

The first validation target is Vivo V30. The app deliberately reports compatibility as **NOT VERIFIED** until the exact variant and firmware have a confirmed, tested method. It must never select or flash images based only on a marketing name.

Future device support should be added as individually reviewed compatibility records. A supported workflow may prepare matching stock images and guide the official Magisk process; any destructive operation must be explicit, user-confirmed and model-specific. No exploit-based bootloader bypass or unverified flashing is included.

## Build

Open **Actions → Build Android APK** and run the workflow. Download the `android-root-assistant-debug` artifact from the completed run.

## References

- Magisk: https://github.com/topjohnwu/Magisk
- Android platform-tools: https://developer.android.com/tools/releases/platform-tools
- Android bootloader architecture: https://source.android.com/docs/core/architecture/bootloader

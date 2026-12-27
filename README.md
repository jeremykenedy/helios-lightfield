<p align="center">
    <picture>
        <source media="(prefers-color-scheme: dark)" srcset="art/banner-dark.svg">
        <source media="(prefers-color-scheme: light)" srcset="art/banner-light.svg">
        <img src="art/banner-light.svg" alt="Helios Lightfield, a moving solar light sculpture with no ads, analytics, or tracking" width="800">
    </picture>
</p>

<p align="center">A continuously animated field of luminous, orbiting light strands for Fire TV, Android TV, and Google TV.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
    <a href="https://github.com/jeremykenedy/helios-lightfield/releases"><img src="https://img.shields.io/github/downloads/jeremykenedy/helios-lightfield/total" alt="GitHub release downloads"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/releases"><img src="https://img.shields.io/github/v/release/jeremykenedy/helios-lightfield?label=latest%20release" alt="Latest release"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/ci.yml"><img src="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/ci.yml/badge.svg" alt="Build, tests, and coverage"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/style.yml"><img src="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/style.yml/badge.svg" alt="Code style"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/docs.yml"><img src="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/docs.yml/badge.svg" alt="Documentation"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/security.yml"><img src="https://github.com/jeremykenedy/helios-lightfield/actions/workflows/security.yml/badge.svg" alt="Privacy and source checks"></a>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache--2.0-blue.svg" alt="Apache-2.0 license"></a>
    <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow&style=social" alt="Follow on GitHub"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield" title="Open the repository and click Star"><img src="https://img.shields.io/badge/Star-this%20repo-yellow?logo=github&style=social" alt="Star this repo"></a>
    <a href="https://github.com/jeremykenedy/helios-lightfield/stargazers"><img src="https://img.shields.io/github/stars/jeremykenedy/helios-lightfield?style=social" alt="Star count"></a>
    <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-jeremykenedy-EA4AAA?logo=githubsponsors&logoColor=white" alt="Sponsor"></a>
</p>

Show some love by starring this repository on GitHub.

## Table of contents

- [Privacy](#privacy)
- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Configuration](#configuration)
- [Screenshots](#screenshots)
- [Device verification](#device-verification)
- [Building and testing](#building-and-testing)
- [Documentation](#documentation)
- [Release notes](#release-notes)
- [License](#license)

## Privacy

The screensaver has no `INTERNET` permission and makes no network requests. It contains no ads, analytics, telemetry, crash reporting, tracking, or reporting code. Settings stay on the device. The standalone installer contacts GitHub only when you run it to download a release APK and checksum; it does not send device or usage data.

## Features

| Feature | What you can do | Guide |
| --- | --- | --- |
| Light sculpture | Choose orbiting ribbons, flowing ribbons, a helix or a flower. | [Scene controls](docs/CONFIGURATION.md) |
| Appearance | Adjust thickness, twist, scale, glow and five palettes. | [Appearance](docs/CONFIGURATION.md) |
| Motion | Change pace, direction and camera movement. | [Motion](docs/CONFIGURATION.md) |
| Performance | Choose HD rendering and a frame rate target. | [Quality](docs/CONFIGURATION.md) |
| Saved settings | Keep personal choices or randomize a session. | [Local settings](docs/CONFIGURATION.md) |

## Requirements

- Android 6.0 (API 23) or newer with DreamService and OpenGL ES 2.0 support.
- ADB for installation from a computer.
- Android SDK platform 36 and build-tools 36.0.0 for local builds.

See [device verification](docs/VERIFICATION.md) for current emulator evidence and the Fire TV, Android TV, and Google TV test requests. Emulator results do not establish physical-device behavior, 4K composition, or Fire OS idle startup.

## Installation

Connect the TV to the same network as the computer, enable ADB debugging, and run:

```bash
python3 install.py --serial TV_IP:5555
```

The installer downloads the latest signed release and verifies its SHA-256 checksum. It installs or updates the app but does not change system screensaver selection, sleep timers, app update settings, or OS protections. Select Helios Lightfield in the device's screensaver or ambient display settings. See [installation and removal](docs/INSTALLATION.md) for manual, update, and uninstall steps.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides a guided way to install, update, remove, and select screensavers. It also offers Fire TV commands for sleep and screensaver timers, launcher and Home behavior, supported screensaver safeguards, the Alexa deep-sleep fix, and restoring managed settings. Those controls are device- and Fire OS-dependent; the Toolkit does not make this app change system settings or guarantee Amazon cannot revert them.

Clone the Toolkit and run its setup:

```bash
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

Install and select Helios Lightfield:

```bash
firetv-screensavers --install=helios-lightfield --yes
screensaver --set=helios-lightfield
```

Repeat the install command to update it. To remove it from a script, run:

```bash
firetv-screensavers --uninstall=helios-lightfield --force
```

The `--force` flag is required for non-interactive removal. See the Toolkit's [command reference](https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/COMMANDS.md) for prompts and device-specific options.

## Configuration

Helios Lightfield stores its settings locally. Each choice supports Random, and global randomization selects all settings again each time the screensaver starts. See [configuration](docs/CONFIGURATION.md) for defaults and the host settings provider.

## Screenshots

These native captures show Helios Lightfield 1.1.0 on Google TV API 34. The scene advances between the first two images. [Verification](docs/VERIFICATION.md) records the checks and their limits.

<table><tr>
<td><img src="art/screenshots/preview-1.1.0-api34.png" alt="Helios Lightfield 1.1.0 amber ribbons on Google TV API 34"></td>
<td><img src="art/screenshots/motion-1.1.0-api34.png" alt="A later frame shows the ribbons rotating and twisting"></td>
<td><img src="art/screenshots/settings-1.1.0-api34.png" alt="Helios Lightfield 1.1.0 sculpture and appearance settings"></td>
</tr></table>

## Device verification

| Platform | Result |
|---|---|
| Google TV API 34 emulator | Signed 1.1.0 preview, settings and visible movement checked. Shader precision was corrected after an initial launch failure. Helix and Flower were also exercised. Physical frame timing remains unmeasured. |
| Android TV API 31 emulator | Historical 1.0 evidence. Preview animation, settings screen, and settings provider verified on Android 12/API 31 at 1920x1080. DreamService idle activation was not available in the emulator image. Details are in [verification](docs/VERIFICATION.md). |
| Physical Fire TV | Historical 1.0.1 evidence. Installation, update, selection and rendering checked on an Insignia Fire TV Edition (Fire OS 8.1.8.5, API 30) at about 55 frames per second. Idle activation by the TV's timer and sleep/wake were not checked; reports from other models are welcome in the [issue tracker](https://github.com/jeremykenedy/helios-lightfield/issues). Details are in [verification](docs/VERIFICATION.md). |
| Physical Android TV | Not tested. We are looking for an Android TV owner to test installation, selection, idle activation, and remote settings. Please report model, Android version/API, resolution, and results in the [issue tracker](https://github.com/jeremykenedy/helios-lightfield/issues). |
| Physical Google TV | Not tested. We are looking for a Google TV owner to test installation, selection, idle activation, and remote settings. Please report model, Android version/API, resolution, and results in the [issue tracker](https://github.com/jeremykenedy/helios-lightfield/issues). |

Physical-device 4K output and thermal behavior have not been verified.

## Building and testing

```bash
bash build.sh
bash test.sh
```

Host tests verify setting resolution, provider validation, and geometry bounds with line and branch coverage gates. Installer logic has its own coverage gate. Android framework and OpenGL shader rendering are verified through APK inspection and emulator tests, not counted in host coverage. See [testing](docs/TESTING.md), [building](docs/BUILDING.md), and [architecture](docs/ARCHITECTURE.md).

## Documentation

- [Installation and removal](docs/INSTALLATION.md)
- [Configuration and host settings](docs/CONFIGURATION.md)
- [Building](docs/BUILDING.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Testing and coverage](docs/TESTING.md)
- [Device verification](docs/VERIFICATION.md)
- [CI](docs/CI.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Release process](docs/RELEASING.md)
- [Current release notes](docs/releases/v1.1.0.md)
- [Previous release notes](docs/releases/v1.0.1.md)

## Release notes

See [Helios Lightfield 1.1.0](docs/releases/v1.1.0.md) for the current renderer, [1.0.1](docs/releases/v1.0.1.md) for the earlier renderer and [Helios Lightfield 1.0.0](docs/releases/v1.0.0.md) for the initial stable release.

## License

Helios Lightfield is licensed under the [Apache License, Version 2.0](LICENSE). The scene is generated by original shader code and includes no third-party media.

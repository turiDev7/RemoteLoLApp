# RemoteQueue

Control your **League of Legends** or **VALORANT** lobby and champion or agent selection from Android. RemoteQueue connects your phone to the PC client through a local Windows bridge.

The app focuses on the pre-match phase. The game client runs on the PC and determines which actions are available.

[Leer en español](README.es.md)

See [Security](SECURITY.md) for pairing, update verification and antivirus guidance.

**Version 0.8.2** · Android 8 or later · Windows x64

## Interface

| Windows · Pairing | Android · Demo lobby |
| --- | --- |
| ![Windows pairing window](docs/screenshots/windows.png) | <img src="docs/screenshots/android-lobby.png" width="270" alt="Android demo lobby"> |

| Android · Ready check | Android · Selection |
| --- | --- |
| <img src="docs/screenshots/android-ready.png" width="270" alt="Android ready check"> | <img src="docs/screenshots/android-draft.png" width="270" alt="Android champion selection"> |

Android screenshots use the emulator demo. The Windows window uses a fictional QR code and PIN. No live pairing credentials are shown.

## Features

- **Lobbies and queues** — Create or leave lobbies, choose modes and positions, search or cancel, and accept or decline a ready check.
- **Friends** — Invite from expandable folders matching the client. Offline friends appear in a separate group. Respond to incoming invitations.
- **League selection** — Search champions, hover, ban and lock when it is your turn. View allies and request position or pick-order swaps when available.
- **Loadout** — Change spells, edit rune pages and select available champion skins.
- **Chat** — Read and send selection chat messages. The history refreshes automatically while open.
- **Alerts** — Receive background match notifications, respond from the notification and mute the original League-inspired sound on the mode screen.
- **Language** — Tap the current language flag in Android to switch between Spanish and English. The preference is saved.
- **Updates** — Check GitHub releases from Android or Windows and confirm installation when required.

Available modes and actions depend on the client, region and session phase.

## Connect

1. Download the packages from [Releases](https://github.com/turiDev7/RemoteLoLApp/releases) if a release is available, or build the project below.
2. Extract **all** of `DraftLink-Windows.zip` and run `DraftLink.exe` from the portable folder. Open the desired game on the PC.
3. Double-click the Windows tray icon to show the QR code and PIN.
4. Scan the QR code or enter the eight-digit PIN in Android. Both devices must be on the same private network.
5. Choose **League of Legends** or **VALORANT**. Close the Windows window to keep the bridge in the tray.

If PIN pairing fails, try the QR code and check the private network and firewall. Codes expire, and generating new ones invalidates the previous pairing. Do not open router ports or share active codes.

For a custom League installation, set `LEAGUE_LOCKFILE` to the lockfile path. Never publish that file or its credentials.

## VALORANT

With VALORANT open and signed in through Riot Client, invite friends, choose an eligible queue, start or cancel matchmaking, and manually select or lock an agent. Allies' selections refresh while the screen is open.

The collection shows available owned cosmetics with catalog images. Change the equipped skin in the lobby or during queueing when Riot accepts the operation.

This integration uses unofficial Riot interfaces and the local VALORANT log to detect the region. Riot may change or restrict these interfaces. Live-account validation is pending.

## Try without League

Tap **Try without a PC** in Android and choose League or VALORANT. The League demo includes matchmaking, selection, runes and skins. The offline VALORANT demo includes game modes, matchmaking, agent selection, invitations and a skin collection with simulated ownership. Changes are temporary and do not affect game accounts.

## Architecture

```text
Android ── local HTTPS :8787 ──► Node.js bridge ──► Game client / Riot services
   └──── UDP discovery :8788 ────┘
                          Windows tray (C#)
```

Android verifies the bridge certificate fingerprint. The QR code contains a single-use secret and the PIN uses SRP. Pairing traffic stays on the local network. The bridge queries the game client and, for VALORANT, Riot services to perform requested actions.

Use a trusted network and allow Windows traffic only on private networks. Android may request camera, notification and update installation permissions.

## Development

### Windows

Build requirements are PowerShell, .NET Framework 4.8 and Node.js 24 x64.

```powershell
./windows/build.ps1
```

The script prepares the portable environment and creates `build/DraftLink-Windows.zip`.

### Android

Install Android SDK 36.1 and Gradle 9.3.1. From the repository root:

```sh
node artwork.mjs
gradle :app:assembleDebug
```

The artwork script downloads portraits from Data Dragon and CommunityDragon. The repository does not include a Gradle wrapper. Sign updates with the same key as the installed APK.

### Local development updates

Run `./scripts/dev.ps1` from PowerShell in the repository root. It watches source changes, rebuilds and restarts Windows Dev, and installs Android Dev through ADB when an authorized USB or wireless debugging device is connected. Pair the two Dev apps once using QR or PIN.

Close the production Windows app first to free the bridge ports. Android Dev uses `dev.draftlink.dev`, so it can coexist with the normal app. Windows Dev keeps separate pairing credentials. Ctrl+C stops the watcher and leaves the Windows app running.

Requirements are .NET Framework 4.8, Node.js 24, Android SDK 36.1, Gradle 9.3.1 and ADB. Run `node artwork.mjs` once if artwork is missing. The first build may download dependencies. Windows dependencies are reused from `build/Windows` or the local ZIP in `outputs/`.

Use `-Once` for one deployment, `-BuildOnly -Once` to build only, `-SkipWindows` or `-SkipAndroid` for one platform, `-Serial <id>` to select an ADB device, and `-Gradle <path>` to specify Gradle. No GitHub release is required.

### Tests

```sh
node --test league.test.mjs loadout.test.mjs valorant.test.mjs
```

Tests use simulated responses. League, VALORANT, notifications and the interface also require testing with real clients and devices.

### Publishing

Increment `versionCode` and `versionName` in `app/build.gradle` and the version in `windows/Updates.cs`. Build both packages and publish a stable release with `DraftLink.apk` and `DraftLink-Windows.zip`. The ZIP must contain the portable folder. Clients verify the GitHub SHA-256 digest.

## Credits

Independent project, unaffiliated with or endorsed by Riot Games. Game assets from [Data Dragon](https://developer.riotgames.com/docs/lol#data-dragon), [CommunityDragon](https://communitydragon.org/) and [Valorant API](https://valorant-api.com/). QR scanning uses [ZXing](https://github.com/zxing/zxing), and generation uses [QRCoder](https://github.com/codebude/QRCoder).

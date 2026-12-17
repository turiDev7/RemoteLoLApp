# RemoteQueue

Control your **League of Legends** or **VALORANT** lobby and champion or agent selection from Android. RemoteQueue connects your phone to the PC client through a local Windows bridge.

The app focuses on the pre-match phase. The game client runs on the PC and determines which actions are available.

[Leer en español](README.es.md)

See [Security](SECURITY.md) for pairing, update verification and antivirus guidance.

**Version 0.8.2** · Android 8 or later · Windows x64

## Screenshots

| Windows connector | Android connection |
| --- | --- |
| ![Windows QR and PIN](docs/screenshots/windows.png) | <img src="docs/screenshots/android-start.png" width="250" alt="Android pairing screen"> |

### League of Legends

| Lobby | Modes | Position priorities |
| --- | --- | --- |
| <img src="docs/screenshots/android-lobby.png" width="230" alt="League lobby"> | <img src="docs/screenshots/android-modes.png" width="230" alt="League modes"> | <img src="docs/screenshots/android-roles.png" width="230" alt="Priority positions"> |

| Friends | Ready check | Champion picker |
| --- | --- | --- |
| <img src="docs/screenshots/android-friends.png" width="230" alt="Friends picker"> | <img src="docs/screenshots/android-ready.png" width="230" alt="Ready check"> | <img src="docs/screenshots/android-champions.png" width="230" alt="Champion picker"> |

| Selection | Simultaneous enemy picks | Skins |
| --- | --- | --- |
| <img src="docs/screenshots/android-draft.png" width="230" alt="Champion selection"> | <img src="docs/screenshots/android-enemy-turns.png" width="230" alt="Two enemy countdowns"> | <img src="docs/screenshots/android-skins.png" width="230" alt="Champion skins"> |

| Rune pages | Rune editor |
| --- | --- |
| <img src="docs/screenshots/android-runes.png" width="230" alt="Rune pages"> | <img src="docs/screenshots/android-rune-editor.png" width="230" alt="Rune editor"> |

### VALORANT

| Lobby | Game modes | Queue |
| --- | --- | --- |
| <img src="docs/screenshots/valorant-lobby.png" width="230" alt="VALORANT lobby"> | <img src="docs/screenshots/valorant-modes.png" width="230" alt="VALORANT modes"> | <img src="docs/screenshots/valorant-queue.png" width="230" alt="VALORANT queue"> |

| Agent selection | Agent picker | Collection |
| --- | --- | --- |
| <img src="docs/screenshots/valorant-select.png" width="230" alt="Agent selection"> | <img src="docs/screenshots/valorant-agents.png" width="230" alt="Agent picker"> | <img src="docs/screenshots/valorant-collection.png" width="230" alt="Weapon collection"> |

| Weapon skins |
| --- |
| <img src="docs/screenshots/valorant-skins.png" width="230" alt="Weapon skins and variants"> |

Android screenshots were captured in the emulator using offline demos. The Windows connector shows a fictional QR code and PIN. No live pairing credentials are shown.

## Features

- **Lobbies and queues** — Create or leave lobbies, choose modes and positions, search or cancel, and accept or decline a ready check.
- **Friends** — Invite from expandable folders matching the client. Offline friends appear in a separate group. Respond to incoming invitations.
- **League selection** — Search and filter champions by position, hover, ban and lock manually. See your position, public ally names, active pick countdowns and available position or pick-order swaps. Priority positions are marked when the client reports them.
- **Loadout** — Change spells, edit rune pages and select available champion skins.
- **Chat** — Read and send selection chat messages. The history refreshes automatically while open.
- **Alerts** — Enable **Automatically accept matches** on the League screen to accept pending ready checks. With it off, respond manually or from a notification. Allow notifications for background alerts. The original League-inspired sound can be muted on the mode screen.
- **Language** — Tap the current language flag in Android to switch between Spanish and English. The preference is saved.
- **Updates** — Check GitHub releases from Android or Windows and confirm installation when required.

Available modes and actions depend on the client, region and session phase.

## Connect

1. Download `DraftLink.apk` and `DraftLink-Windows.zip` from [Releases](https://github.com/turiDev7/RemoteLoLApp/releases) when a release is available. If there are no releases yet, build both packages using the development instructions below.
2. Extract **all** of `DraftLink-Windows.zip` and run `DraftLink.exe` from the portable folder. Open the desired game on the PC.
3. Double-click the Windows tray icon to show the QR code and PIN.
4. Install the APK on Android, allowing installation from your chosen source if prompted. Scan the QR code or enter the eight-digit PIN. Both devices must be on the same private network.
5. Choose **League of Legends** or **VALORANT**. Close the Windows window to keep the bridge in the tray.

If PIN pairing fails, try the QR code and check the private network and firewall. Codes expire, and generating new ones invalidates the previous pairing. Do not open router ports or share active codes.

## Play with League of Legends

1. Open League on the PC, connect Android and choose **League of Legends**.
2. Select a mode and positions, invite friends or respond to invitations. The blue diamond marks priority positions reported by the client.
3. Optionally enable automatic acceptance, then tap **Search**. You can cancel the search or respond manually when a match is found.
4. During champion selection, choose a champion and confirm your ban or pick. The timer shows the current phase and active players. Enemy picks are marked red, including simultaneous turns.
5. Use the loadout controls for spells and runes. After locking a champion, choose an available skin or chroma. Open selection chat or request a swap when the client permits it.

Background monitoring requires the Android app to remain connected. Android may stop the app in the background. Live acceptance depends on the PC client and network being available.

For a custom League installation, set `LEAGUE_LOCKFILE` to the lockfile path. Never publish that file or its credentials.

## VALORANT

1. Open VALORANT and sign in through Riot Client on the PC. Choose **VALORANT** in Android after pairing.
2. Open **Game modes** to choose an available queue. Invite friends, start the search or cancel it.
3. Select an available agent and lock manually. Allies' selections refresh while the screen is open.
4. Open **Skin collection**, choose a weapon and select an owned variant to equip it when the client allows it.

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

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The Windows build creates `build/DraftLink-Windows.zip`. These local builds can be used for testing when no release is published.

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

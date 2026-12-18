# RemoteQueue

Control your **League of Legends** or **VALORANT** lobby and champion or agent selection from Android. RemoteQueue connects your phone to the PC client through a local Windows bridge.

The app focuses on the pre-match phase. The game client runs on the PC and determines which actions are available.

[Leer en español](README.es.md)

See [Security](SECURITY.md) for pairing, update verification and antivirus guidance.

**Version 0.8.2** · Android 8 or later · Windows x64

## Screenshots

| Windows connector | Android connection |
| --- | --- |
| <img src="docs/screenshots/windows-en.png" width="480" alt="Windows connection panel with example QR and PIN"> | <img src="docs/screenshots/en-android-start.png" width="250" alt="Android pairing screen"> |

### Language

Tap the flag in Android to switch between English and Spanish. The app remembers your choice.
The Windows connector offers English and Spanish in Settings and in the sidebar. The QR and PIN shown are examples.

<img src="docs/screenshots/language-en.png" width="480" alt="Windows settings and language selector">

### League of Legends

| Lobby | Modes | Position priorities |
| --- | --- | --- |
| <img src="docs/screenshots/en-android-lobby.png" width="230" alt="League lobby"> | <img src="docs/screenshots/en-android-modes.png" width="230" alt="League modes"> | <img src="docs/screenshots/en-android-roles.png" width="230" alt="Priority positions"> |

| Friends | Ready check | Champion picker |
| --- | --- | --- |
| <img src="docs/screenshots/en-android-friends.png" width="230" alt="Friends picker"> | <img src="docs/screenshots/en-android-ready.png" width="230" alt="Ready check"> | <img src="docs/screenshots/en-android-champions.png" width="230" alt="Champion picker"> |

| Selection | Simultaneous enemy picks | Skins |
| --- | --- | --- |
| <img src="docs/screenshots/en-android-draft.png" width="230" alt="Champion selection"> | <img src="docs/screenshots/en-android-enemy-turns.png" width="230" alt="Two enemy countdowns"> | <img src="docs/screenshots/en-android-skins.png" width="230" alt="Champion skins"> |

| Rune pages | Create a rune page | Rune editor |
| --- | --- | --- |
| <img src="docs/screenshots/en-android-runes.png" width="230" alt="Rune pages"> | <img src="docs/screenshots/en-android-create-rune.png" width="230" alt="Create rune page"> | <img src="docs/screenshots/en-android-rune-editor.png" width="230" alt="Rune editor"> |

| Automatically accept matches | Ban Phase | Pre-Pick phase |
| --- | --- | --- |
| <img src="docs/screenshots/en-android-autoaccept.png" width="230" alt="Automatic acceptance enabled"> | <img src="docs/screenshots/en-android-ban.png" width="230" alt="Confirming a ban"> | <img src="docs/screenshots/en-android-prepick.png" width="230" alt="Pre-pick after banning"> |

| Pick order swap | Role swap |
| --- | --- |
| <img src="docs/screenshots/en-android-pick-order-swap.png" width="230" alt="Pick order swap request in a 5v5 lobby"> | <img src="docs/screenshots/en-android-role-swap.png" width="230" alt="Role swap request in a 5v5 lobby"> |

| Champ select chat | Dodge confirmation |
| --- | --- |
| <img src="docs/screenshots/en-android-chat.png" width="230" alt="Selection chat"> | <img src="docs/screenshots/en-android-dodge.png" width="230" alt="Dodge confirmation"> |

### VALORANT

| Lobby | Game modes | Queue |
| --- | --- | --- |
| <img src="docs/screenshots/en-valorant-lobby.png" width="230" alt="VALORANT lobby"> | <img src="docs/screenshots/en-valorant-modes.png" width="230" alt="VALORANT modes"> | <img src="docs/screenshots/en-valorant-queue.png" width="230" alt="VALORANT queue"> |

| Agent selection | Agent picker | Collection |
| --- | --- | --- |
| <img src="docs/screenshots/en-valorant-select.png" width="230" alt="Agent selection"> | <img src="docs/screenshots/en-valorant-agents.png" width="230" alt="Agent picker"> | <img src="docs/screenshots/en-valorant-collection.png" width="230" alt="Weapon collection"> |

| Weapon skins |
| --- |
| <img src="docs/screenshots/en-valorant-skins.png" width="230" alt="Weapon skins and variants"> |

The Windows connector is shown in Spanish. Android screenshots were captured in English in the emulator using offline demos. The Windows connector shows a fictional QR code and PIN. No live pairing credentials are shown.

## Features

- **Lobbies and queues** — Create or leave lobbies, choose modes and positions, search or cancel, and accept or decline a ready check.
- **Friends** — Invite from expandable folders matching the client. Offline friends appear in a separate group. Respond to incoming invitations.
- **League selection** — Search and filter champions by position, hover, ban and lock manually. Gold stars mark your League client favorites for each position, including champions outside the usual role filter. See your position, public ally names, active pick countdowns and available position or pick-order swaps. Priority positions are marked when the client reports them.
- **Loadout** — Change spells, create or edit rune pages and select available champion skins.
- **Chat** — Read and send selection chat messages. The history refreshes automatically while open.
- **Alerts** — Enable **Automatically accept matches** on the League screen to accept pending ready checks. The PC bridge retries while the option is enabled and League reports a pending check. If acceptance is delayed, the app offers manual controls. With it off, respond manually or from a notification. Allow notifications for background alerts. The original League-inspired sound can be muted on the mode screen.
- **Language** — Tap the flag in Android or use the Windows connector’s language selector. Each device saves its preference. VALORANT shares the Android language.
- **Updates** — Windows can install stable releases automatically when **Automatic updates** is enabled in the tray menu. Android checks periodically and asks you to approve installation through Android. Both verify the downloaded file.

Available modes and actions depend on the client, region and session phase.

## Connect

1. Download `DraftLink.apk` and `DraftLink-Windows.zip` from [Releases](https://github.com/turiDev7/RemoteQueue/releases) when a release is available. If there are no releases yet, build both packages using the development instructions below.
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
5. Use the loadout controls for spells and runes. After locking a champion, choose an available skin or chroma. Open selection chat or tap an ally to request a position or pick order swap. Incoming requests can be accepted or declined. Use Dodge to leave selection after reviewing the penalty warning.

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

Tap **Try without a PC** in Android and choose League or VALORANT. The League demo includes a 5v5 lobby, automatic acceptance, bans, pre-picks, role and pick order swaps, chat, dodge, matchmaking, runes and skins. Tap the ⇄ button beside the phase timer to simulate an incoming swap request, then accept or decline it. All actions are simulated. The offline VALORANT demo includes game modes, matchmaking, agent selection, invitations and a skin collection with simulated ownership. Changes are temporary and do not affect game accounts.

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

The production connector can also deliver a newer Android APK over the paired, certificate-pinned local connection. Android verifies the APK hash, package, version and signing certificate before opening the system installer. Both devices must be on the same network with the connector open. Android requires installation permission and system confirmation.

To prepare a portable Windows build that also serves Android updates, sign the APK with the installed app's key and pass it to the build script.

```powershell
./windows/build.ps1 -AndroidApk <signed-apk-path>
```

For local Windows update testing, add `-StageLocalUpdate`. This stages the ZIP in `%LOCALAPPDATA%\DraftLink\updates\incoming` for the installed connector to check automatically. Increase the version first. The updater verifies the ZIP hash and executable version. GitHub updates require a published stable release.

Android release signing can be configured through the environment variables `DRAFTLINK_KEYSTORE`, `DRAFTLINK_KEY_ALIAS`, `DRAFTLINK_STORE_PASSWORD` and `DRAFTLINK_KEY_PASSWORD`. Keep the keystore and passwords private.

### Development watcher

Run `./scripts/dev.ps1` from PowerShell in the repository root. It watches source changes, rebuilds and restarts Windows Dev, and installs Android Dev through ADB when an authorized USB or wireless debugging device is connected. Pair the two Dev apps once using QR or PIN.

Windows Dev uses ports 18787 and 18788, allowing the production connector to remain open. Android Dev uses `dev.draftlink.dev` and connects to the Dev connector. Windows Dev keeps separate pairing credentials. Ctrl+C stops the watcher and leaves the Windows app running.

To create the desktop shortcut, run `./scripts/create-dev-shortcut.ps1`. Open **RemoteQueue Dev** to start the watcher. Keep its console open for automatic local builds and ADB installation.

Requirements are .NET Framework 4.8, Node.js 24, Android SDK 36.1, Gradle 9.3.1 and ADB. Run `node artwork.mjs` once if artwork is missing. The first build may download dependencies. Windows dependencies are reused from `build/Windows` or the local ZIP in `outputs/`.

Use `-Once` for one deployment, `-BuildOnly -Once` to build only, `-SkipWindows` or `-SkipAndroid` for one platform, `-Serial <id>` to select an ADB device, and `-Gradle <path>` to specify Gradle. No GitHub release is required.

Connected client changes must also be reflected in the League and VALORANT demos. See [development guidelines](CONTRIBUTING.md).

### Android emulator for development

Open **RemoteQueue Android Dev** on the desktop to build the latest local Android Dev app, start the `Medium_Phone` virtual device, install the APK and open the app. Running it again reuses the emulator and updates the app while preserving its data. Close the emulator when finished.

To recreate the shortcut, run `./scripts/create-dev-shortcut.ps1`. You can also run `./scripts/open-android-dev.ps1` directly and pass `-Avd <name>` to choose another virtual device. The launcher log is in `build/dev/android-emulator-launch.log`.

### Tests

```sh
node --test league.test.mjs loadout.test.mjs valorant.test.mjs
```

Tests use simulated responses. League, VALORANT, notifications and the interface also require testing with real clients and devices.

### Publishing

Increment `versionCode` and `versionName` in `app/build.gradle` and the version and assembly attributes in `windows/Updates.cs`. Sign the APK with the same key as the installed production app. See [Security](SECURITY.md) for signing requirements. Build both packages and publish a stable release with `DraftLink.apk` and `DraftLink-Windows.zip`. The ZIP must contain the portable folder. Clients verify the GitHub SHA-256 digest.

## Credits

Independent project, unaffiliated with or endorsed by Riot Games. Game assets from [Data Dragon](https://developer.riotgames.com/docs/lol#data-dragon), [CommunityDragon](https://communitydragon.org/) and [Valorant API](https://valorant-api.com/). QR scanning uses [ZXing](https://github.com/zxing/zxing), and generation uses [QRCoder](https://github.com/codebude/QRCoder).

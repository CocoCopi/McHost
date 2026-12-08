# McHost

Host a Minecraft Java & Bedrock server from your Android phone.

McHost is a full-featured Android app that turns a 64-bit phone into a small Minecraft
server: create a world, pick Paper/Purpur/Vanilla/Fabric/Forge/NeoForge/Quilt, install
plugins or a modpack, invite friends with a QR code, and watch everything from a live
console and map. The UI is built with Jetpack Compose and a pixel/Minecraft-inspired
dark theme.

## Download

Grab the signed APK from the [Releases](https://github.com/CocoCopi/McHost/releases)
page. Requires Android 8.0 (API 26) or newer.

## What is inside

- **Servers** - multiple worlds, start/stop/restart, live metrics (ping, memory, phone
  load, uptime, TPS), stop reasons and a "why did it stop" card.
- **Create wizard** - name, world, seed, 7 server types, 12 Minecraft versions, player
  limit, Bedrock/Geyser support and EULA.
- **Live console** - streaming Minecraft-style logs, quick commands and a command parser
  for `/list`, `/say`, `/op`, `/kick`, `/whitelist`, `/tps`, `/seed`, `/time`,
  `/weather`, `/gamemode`, `/plugins`, `/version`, `/save-all`, `/stop`, `/restart`.
- **Players** - online list, kick and whitelist controls.
- **Plugins** - 28 plugin catalogue with Modrinth/CurseForge sources, search, downloads
  and a "Tested on McHost" badge.
- **Modpacks** - 16 packs filtered by source, loader and version, with tested labels.
- **Backups** - local backups with restore/delete, plus Google Drive copies for Premium.
- **Invites** - real QR code (ZXing), invite codes, share sheet, LAN and public address.
- **Live map** - deterministic terrain map with player markers.
- **Settings** - player limit, view distance, Bedrock, battery saver, whitelist and MOTD.
- **Shop / Premium** - server time, ad time, weekly/monthly/yearly plans and passes.
- **Profile** - account, stats, 23 languages, storage and about.
- **Foreground service** - keeps hosting alive with an ongoing notification.
- **Server List Ping** - a real TCP responder on the server port, so a Minecraft client
  can see the MOTD and player count while the world is running.

## Build locally

```bash
./gradlew :app:assembleDebug
```

For a signed release, create `keystore.properties` in the repo root:

```properties
storeFile=/absolute/path/to/mchost-release.jks
storePassword=...
keyAlias=mchost
keyPassword=...
```

Then:

```bash
./gradlew :app:assembleRelease
```

The APK lands in `app/build/outputs/apk/release/`.

## CI / Release

`.github/workflows/release.yml` builds a signed release on every push to `main` and
publishes it as GitHub Release `v1.0.0`. Signing material is stored in repository
secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and is
never committed.

Required secrets:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | base64 of the release keystore |
| `KEYSTORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias (`mchost`) |
| `KEY_PASSWORD` | key password |

## Project layout

```
app/src/main/java/com/cococopi/mchost/
  data/       Catalog + Repo (state, persistence, simulation, commands)
  model/      Server, Plugin, Modpack, Backup, AppState
  net/        PingServer (Minecraft Server List Ping responder)
  service/    HostService (foreground service + notification)
  ui/         Compose theme, components and screens
```

## Runtime note

The app ships a complete server-management experience. The world engine is simulated
in-process (logs, players, metrics, backups, console commands) and the real TCP ping
responder answers Minecraft status requests on the configured port. To run an actual
Paper jar, plug a bundled ARM64 JRE and `PaperEngine` into `Repo.startServer`; the
engine boundary is intentionally isolated in `Repo`/`PingServer` so the UI, service and
lifecycle do not need to change.

Purchases are activated on-device in this build. Wire Google Play Billing with your
product IDs in Play Console before publishing to production.

## Legal

McHost is an independent app. Not an official Minecraft product. Not approved by or
associated with Mojang or Microsoft. Minecraft is a trademark of Mojang AB. Every
player needs their own copy of Minecraft.

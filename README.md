# OZ - Factions

Requires Rising World 0.9.4.5 and OZ Tools 0.37.0. Reopening the picker shows the current faction color, including during faction creation.

**Build baseline:** JDK 25 (`--release 25`) and the bundled Rising World PluginAPI 0.9.4.5 JAR.

Players can hide the Factions shortcut in the plugin settings. It remains visible by default.

OZ - Factions lets players found and manage one faction each. It owns
faction membership, applications, faction permission groups, faction accounts
and same-faction PvP protection.

**Faction PvP** is off by default. In the Factions player settings, both players must
enable it to damage each other with melee or ranged weapons while in the same faction.
Changes apply immediately and are saved per player. Land Claim, server rules and other
plugins can still prevent damage. Factions applies this rule to
[`PlayerHitPlayerEvent`](https://javadoc.rising-world.net/latest/net/risingworld/api/events/player/PlayerHitPlayerEvent.html),
which identifies both the attacker and the target. Area explosions and damage events
without an attacker retain their existing handling.

Faction leaders and officers may manage faction Service NPCs, market criers, and traders within their respective purchased license counts. A faction with any of these NPCs cannot be dissolved until they are removed.

## Dependencies

- Required: `OZ - Tools`
- Optional: `OZ - Wallet` for founding costs and faction accounts
- Optional: `OZ - Discord Connect` for configured event messages

Land Claims, Traders, Criers and Service NPCs remain their own plugins. Their
optional integrations consume the public faction facade. Shop trader payouts
must use the idempotent Factions facade and a matching active Shop reservation.

## Configuration

`settings.default.json` defines member limits, founding cost, default resource
licenses. Runtime settings are world-scoped as
`settings.<world>.json` and managed through the shared Tools settings UI.

When a compatible OZ - Shop is already loaded, its plugin-offers tab contains
five leader-only faction extras. They debit the faction account in Wallet's
default currency and credit the world account; duplicate callback delivery is
deduplicated by the durable Shop correlation ID.
The ten modern/classic extra icons are packaged in the plugin JAR because the
runtime asset loader reads plugin resources from that JAR.

## Runtime behavior

- The server's configured default permission group is copied for new factions.
- A faction name is case-insensitively unique and is mapped to a safe group
  filename.
- Faction creation charges the player and creates a Wallet system account.
- On dissolution, every positive faction-account currency balance is settled
  idempotently to the world account before local state is removed. A failed
  transfer leaves the faction intact for a safe retry.
- The plugin exposes its public facade through the entry plugin for optional
  OZ and external consumers; callers must tolerate this plugin being absent.

## Historical leadership

Use `python3 scripts/repair-faction-leadership.py snapshot.sqlite` to inspect an isolated SQLite snapshot. Add `--output repaired.sqlite` to create a new repaired copy at an unused path. The source is read-only.

The tool retains the recorded leader if that member has the leader role. Otherwise it retains the longest-standing existing leader, breaking ties by player database ID. Other leader roles become officer roles. Membership, the founder and the faction account are retained. Factions without an eligible leader or with a conflicting cross-faction leader pointer are reported for review. Inspect the output before a separately authorized maintenance replacement. The original snapshot is the rollback point.

## Development

Run `mvn -B -DskipTests package` and `mvn -B test`. When the local Maven cache
is unavailable, use an isolated cache with `-Dmaven.repo.local=/tmp/...`.

## OZ Events integration

Each event code has an `eventLogs.<code>.enabled` world setting and an administrator setting. Missing values default to enabled. The switches only control event reporting.

Event reports use the optional OZ Events provider. Install OZ Tools 0.37.0 or later before installing this plugin.
Gameplay continues when OZ Events is absent. Existing Discord event channel and thread
settings no longer route these reports. Configure the event language, retention and
optional Discord forwarding in OZ Events. Forwarding is disabled by default and
legacy settings do not enable it. Discord Connect 0.25.2 or later provides the optional threaded transport.

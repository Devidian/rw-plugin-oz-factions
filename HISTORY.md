# History

## Unreleased

## [0.7.1] - 2026-12-18

- Reopening the picker shows the current faction color, including during faction creation.
- Requires Rising World 0.9.4.5 and OZ Tools 0.37.0.

## [0.7.0] - 2026-12-13

- Enable Faction PvP in player settings to fight consenting members of your faction. Both players must opt in. Other protections remain in effect.

## [0.6.2] - 2026-12-04 | Localized tooltips

- Requires OZ Tools 0.31.3 or later.

- Member management buttons now display German or English tooltips for promoting, demoting, transferring leadership and removing members. Promotion identifies the next role.

## [0.6.1] - 2026-12-01 | Rising World 0.9.4 compatibility

- Update compatibility for Rising World 0.9.4.


## [0.6.0] - 2026-11-28 | OZ Events integration

- Faction lifecycle, membership and extra events are available through OZ Events with per-event controls. Previous Discord event channel settings are ignored.
- Requires OZ Tools 0.31.0 or later. OZ Events is optional.

## [0.5.3] - 2026-11-27 | OZ Player Factions leadership integrity

- Leadership transfer keeps the leader record and member roles consistent through saved changes and reload.
- An offline inspection and repair tool can demote duplicate leader roles on a database copy. It reports missing or conflicting identities for individual review. Always apply the forward fix and back up the data before considering a separately approved repair.

## [0.5.1] - 2026-10-15 | Discord event threads

- feat: Route faction lifecycle, membership, and extra purchase events into configurable threads.

## [0.5.0] - 2026-10-14 | Faction trader and crier ownership

- feat: allow leaders and officers to manage faction traders and market criers; block dissolution while either remains.
- feat: expose a Shop-reservation-checked, idempotent faction trader payout and reversal facade.

## [0.4.0] - 2026-10-13 | Faction service NPC ownership

- feat: allow faction officers to manage faction service NPCs and block faction dissolution while owned NPCs remain.

## [0.3.0] - 2026-09-30 | Player shortcut visibility

- change: add a per-player Factions shortcut visibility setting.

## [0.2.1] - 2026-09-25 | Shop extra icons

- fix: include all five Shop extra icons in the plugin JAR for both modern and classic styles.

## [0.2.0] - 2026-09-22 | Shop extras

- feat: register five leader-only faction extras with compatible OZ - Shop
  installations. Payments move from the faction account to the world account;
  durable correlation IDs prevent a repeated completion from adding capacity twice.
- fix: retain non-members' existing permission groups during login/spawn
  reconciliation; only explicit faction exits reset a player to the default group.

## [0.1.0] - 2026-09-22 | Initial release

- feat: let players found, manage and dissolve factions with applications,
  roles, permission groups and same-faction PvP protection.
- feat: provide faction accounts with selectable currencies and transfer all
  positive balances safely to the world account on dissolution.
- fix: provision the faction permission group for non-administrators through
  the temporary `reloadpermissions` permission workaround.

# Riding Elevators

Riding an elevator uses exactly two inputs — no commands, no right-click, no GUI.

## Sneak = Down

`ElevatorUseListener` listens for `PlayerToggleSneakEvent` at `HIGHEST` priority. When a player **starts** sneaking (not un-sneaking) and is standing on a tagged elevator shulker, `ElevatorManager.teleportDown()` is triggered — it searches downward in the same column and teleports the player to the nearest elevator shulker below.

## Jump = Up

The same listener also watches `PlayerMoveEvent` at `MONITOR` priority. A jump is detected when:

- The player's Y position increased between the last two move ticks, **and**
- The player's current vertical velocity is greater than `0.05`

If both are true and the player is standing on a tagged elevator shulker, `ElevatorManager.teleportUp()` fires — searching upward for the nearest elevator shulker above.

## Standing Detection

"Standing on" a shulker means the block **0.1 blocks below the player's feet** location — this small offset accounts for floating point imprecision in the player's exact Y position so the check doesn't miss the block directly underneath.

## Permission Required

Both directions require `swagelevators.use` (default: **granted to everyone**). Players without it are silently ignored — sneaking or jumping on an elevator simply does nothing, with no error message.

## Cooldown

Rides are throttled by `elevators.cooldown-ms` (default `200`ms) per player — see [How Elevators Work](how-it-works.md#cooldown) for details. Rapidly sneaking/jumping within the cooldown window won't queue up extra teleports; it's just ignored.

## Failure Messages

| Situation | Message | Configurable? |
|---|---|---|
| No elevator shulker above you in the column | `elevators.no-floor-above` (default `&c[SwagElevators] No floor above!`) | Yes |
| No elevator shulker below you in the column | `elevators.no-floor-below` (default `&c[SwagElevators] No floor below!`) | Yes |
| Destination doesn't have 2 clear blocks of air | `&c[SwagElevators] Destination blocked!` | No (hardcoded) |

## On Arrival

If `elevators.show-floor-name` is enabled (default `true`), the destination's floor name appears briefly in your action bar. Sound and particle effects play at **both** your departure point and your arrival point.

## Cleanup on Quit

When a player disconnects, their cooldown entry is removed from the in-memory map (`PlayerQuitEvent` → `ElevatorManager.removePlayer()`), so the map never accumulates stale entries for offline players.

## See Also

- [How Elevators Work](how-it-works.md)
- [Creating Elevators](creating-elevators.md)
- [Permissions](../permissions/permissions.md)

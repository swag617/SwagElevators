# Configuration

All settings live in `plugins/SwagElevators/config.yml`, generated on first launch from the plugin's bundled defaults. Every value below is read live from config each time it's needed (via `plugin.getConfig()`), so most changes only require `/reload confirm` or a restart to take effect — there is no dedicated reload command.

## Full Default File

```yaml
# SwagElevators Configuration

elevators:
  # Cooldown between teleports (in milliseconds)
  # Prevents spam-teleporting
  # Default: 200ms (0.2 seconds) - very responsive
  # Increase if players spam elevators too fast
  cooldown-ms: 200

  # Maximum distance to search for next elevator (in blocks)
  # Recommended: 256 (full world height)
  max-search-distance: 256

  # Sound played when teleporting
  # Valid sounds: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html
  teleport-sound: ENTITY_ENDERMAN_TELEPORT

  # Particle effect shown when teleporting
  # Valid particles: https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Particle.html
  teleport-particle: PORTAL

  # Number of particles to spawn
  particle-count: 50

  # Error messages (only shown when teleport fails)
  no-floor-above: "&c[SwagElevators] No floor above!"
  no-floor-below: "&c[SwagElevators] No floor below!"

  # Show the destination floor's name in the action bar after teleporting
  show-floor-name: true
```

## Key Reference

| Key | Default | Description |
|---|---|---|
| `elevators.cooldown-ms` | `200` | Minimum milliseconds between two teleports for the same player. Checked in `ElevatorManager.canTeleport()` before every ride. |
| `elevators.max-search-distance` | `256` | How many blocks up or down to scan (bounded by the world's min/max height) when looking for the next elevator shulker in the column. |
| `elevators.teleport-sound` | `ENTITY_ENDERMAN_TELEPORT` | Must be a valid [`Sound`](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Sound.html) enum name. Invalid values are skipped and logged as a warning instead of crashing the teleport. |
| `elevators.teleport-particle` | `PORTAL` | Must be a valid [`Particle`](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Particle.html) enum name. Same invalid-value handling as the sound. |
| `elevators.particle-count` | `50` | Number of particles spawned at both the origin and destination on every teleport. |
| `elevators.no-floor-above` | `"&c[SwagElevators] No floor above!"` | Chat message shown when jumping on the topmost elevator in a column. Supports `&`-based color codes. |
| `elevators.no-floor-below` | `"&c[SwagElevators] No floor below!"` | Chat message shown when sneaking on the bottommost elevator in a column. Supports `&`-based color codes. |
| `elevators.show-floor-name` | `true` | When `true`, the destination shulker's floor name is sent to the player's action bar after each successful teleport. |

> **Note:** the destination "blocked" message (`&c[SwagElevators] Destination blocked!`, shown when there isn't 2 blocks of clear air above the target shulker) is currently hardcoded and not a configurable key.

## Floor Names

A floor's display name comes from the shulker box's **anvil-given custom name** at the moment it's placed (or migrated). If the shulker has no custom name, the plugin falls back to `Floor <Y>` using the block's Y coordinate. Rename the shulker on an anvil *before* placing it if you want a custom floor label like `Lobby` or `Rooftop`.

## Next Steps

- [Quick Start](quick-start.md)
- [How Elevators Work](../core-features/how-it-works.md)

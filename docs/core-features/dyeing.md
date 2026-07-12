# Dyeing Elevators

Elevator shulkers can be recolored in place by right-clicking them with a dye — no need to break and re-place.

## How It Works

`DyeListener` listens for `PlayerInteractEvent` (right-click on a block) at `HIGHEST` priority. It only acts when:

1. The clicked block is a `ShulkerBox`, **and**
2. That shulker's PDC already has `elevator_id` set (i.e. it's a real elevator, not a storage shulker), **and**
3. The item in the player's hand is a valid dye

If all three hold, the interaction is cancelled (so the shulker's inventory GUI doesn't open) and the block is recolored.

## Supported Colors

All 16 vanilla dyes are supported, mapped 1:1 to the matching shulker box color: White, Orange, Magenta, Light Blue, Yellow, Lime, Pink, Gray, Light Gray, Cyan, Purple, Blue, Brown, Green, Red, Black.

## What's Preserved

Changing a shulker's block type (`block.setType(...)`) normally destroys the block entity and replaces it with a fresh one — which would wipe out both the elevator's PDC tags and anything stored inside it. `DyeListener` works around this by reading everything out **before** the type change and writing it back onto the new block entity **after**:

- `elevator_id`
- `chain_id`
- `floor_name`
- The shulker's full inventory contents

So dyeing an elevator never breaks its column linkage, its floor name, or any items stored inside it.

## Permission and Cost

- Requires `swagelevators.dye` (default: **granted to everyone**). Without it, the interaction is cancelled and the player sees `[SwagElevators] You don't have permission to dye elevators!`
- Consumes **one dye** from the player's hand, unless they're in Creative mode.
- On success, the player sees `[SwagElevators] Elevator dyed!`

## See Also

- [Creating Elevators](creating-elevators.md)
- [How Elevators Work](how-it-works.md)
- [Permissions](../permissions/permissions.md)

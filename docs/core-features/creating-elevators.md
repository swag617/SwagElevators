# Creating Elevators

Not every shulker box is an elevator. A **regular** shulker box placed from a normal inventory stays a regular shulker box — SwagElevators only tags a placed shulker as an elevator if the **item** carried a special marker before it was placed.

## The `elevator_marker` Item Tag

Elevator-shulker items carry a PDC tag on their `ItemMeta`: `swagelevators:elevator_marker = "true"`. This tag lives on the *item*, separate from the `elevator_id`/`chain_id`/`floor_name` tags that live on the *placed block*. There are two ways an item ends up with this marker:

1. **`/elevators give`** stamps it directly when the item is created (see [Admin Commands](../admin-commands/commands.md)).
2. **Breaking an existing elevator** — `ShulkerBreakListener` listens for `BlockDropItemEvent` on any shulker whose block PDC has `elevator_id`, and stamps `elevator_marker` (plus the "Elevator Shulker" display name and lore) onto every dropped item. This means picking up and re-placing an elevator preserves its "is an elevator" status, even though it gets a **new** `elevator_id` when re-placed.

## Placing the Shulker

`ShulkerPlaceListener` listens for `BlockPlaceEvent` at `MONITOR` priority (so it runs after Bukkit has finished applying the item's block-entity data to the new block). It checks the placed item for either:

- `elevator_marker` on the item's own PDC, **or**
- An `elevator_id` carried inside the item's `BlockStateMeta` (this covers edge cases where the block-entity PDC survives onto the item as a `BlockEntityTag`)

If either check passes, the newly placed block is tagged with a **fresh** `elevator_id` (UUID), a `chain_id` derived from its world/X/Z, and a `floor_name` (from the shulker's custom name, or `"Floor " + Y"` if unnamed). The player sees `[SwagElevators] Elevator placed!` in chat. If neither check passes, the shulker is placed as an ordinary storage container and nothing else happens.

## What You Need

- An elevator shulker item (from `/elevators give` or picked up after breaking one)
- Vertical placement — put shulkers at different Y levels along the same X/Z column so `findElevatorAbove()`/`findElevatorBelow()` can locate them

## Renaming Before Placing

To set a custom floor name, rename the shulker on an **anvil** before you place it. The custom name is captured at placement time and becomes the `floor_name` shown in the action bar. Renaming the block *after* it's placed has no effect on the stored floor name — the elevator's PDC name doesn't automatically resync with the block's display name after placement.

## See Also

- [How Elevators Work](how-it-works.md)
- [Dyeing Elevators](dyeing.md) — recolor an elevator without losing its data
- [Admin Commands](../admin-commands/commands.md)

# Open In Inventory

Open guidebooks, backpacks, terminals and handheld tools with a single click in your inventory.

No more hunting for a free hotbar slot or manually swapping items when your hotbar is full, hover over a supported item in any inventory screen and right-click it: Open In Inventory briefly swaps it into your hand, uses it, and automatically puts it back when you close the screen.

## Features

- One right-click in any container screen: Works in your own inventory, chests, barrels, shulker boxes, modded machines, basically anywhere the player inventory is visible.
- Nothing gets moved permanently: The item is swapped in, used, and swapped back to the exact same slot. Your hotbar selection, items on the cursor and the rest of the inventory are left untouched.
- Shift is respected: Hold shift while right-clicking and the mod stays out of the way, so normal shift-click behaviour still works. Set `require_shift` to `true` in the config to invert this, and the mod only reacts while shift is held.
- Tooltip: Supported items show a `Right Click to open` line (`Shift + Right Click to open` when `require_shift` is enabled) while the inventory screen is open, so you can tell at a glance what can be used this way.
- Works out of the box with popular mods, including Patchouli guide books, Refined Storage and AE2 wireless terminals, Scannable, Extended Crafting, Crafting on a Stick, and vanilla written books, as of 2.0.2.
- Easy extension: Add any item you want with one in-game command, or bulk-add families of items with templates such as `example:{color}_backpack` in config.

The mod is **client-side**: it adds no blocks, items or network packets, so you can join any server without it being installed there. Servers may install it too; it will simply stay inactive.

Download it from [Modrinth](https://modrinth.com/mod/zzHF1h48) or [CurseForge](https://www.curseforge.com/projects/1450235).

## How it works

While an inventory screen is open, Open In Inventory checks what you are hovering over. If the item matches an entry in the config and you right-click it:

1. the item is swapped with your currently selected hotbar slot,
2. after a short delay (3 ticks by default) the item is used, and
3. when the item's screen closes, the item is swapped back to where it came from.

## Adding your own items

The easiest way is the in-game command. Hold the item you want to support and run:

```
/open-in-inventory add
```

This appends your main-hand item to `enabled_items`. Useful variants:

| Command                              | What it does                                                        |
|:-------------------------------------|---------------------------------------------------------------------|
| `/open-in-inventory add --hotbar`    | Add every valid stack in your hotbar at once.                        |
| `/open-in-inventory add --wildcard`  | Match by item only, ignoring NBT/components (e.g. any written book). |
| `/open-in-inventory add --sneak`     | Use the item while sneaking.                                         |
| `/open-in-inventory add --show`      | Print the generated JSON instead of saving it.                      |
| `/open-in-inventory hand`            | Preview the main-hand entry without saving it.                      |
| `/open-in-inventory hotbar`          | Preview hotbar entries without saving them.                         |
| `/open-in-inventory refresh`         | Reload the config and rebuild the item list.                        |

`--wildcard` and `--sneak` also have the short forms `-w` and `-s`.

NOTE: You can add arbitrarily many args when using `add` command, for example:

```
/open-in-inventory add --hotbar --wildcard
```

## Built-in support

These are supported without any additional configuration:

| Source                | Items                                                                                                      |
|-----------------------|------------------------------------------------------------------------------------------------------------|
| Vanilla               | Written Book, Book and Quill                                                                               |
| Patchouli             | Every guide book                                                                                           |
| Refined Storage       | Portable and wireless grids (item, fluid, crafting, autocrafting), including creative variants              |
| Applied Energistics 2 | Wireless terminal, wireless crafting terminal, portable item/fluid cells, cutting knives (used while sneaking) |
| Scannable             | Scanner (used while sneaking)                                                                              |
| Extended Crafting     | Handheld Table                                                                                             |
| Crafting on a Stick   | Crafting Table, Loom, Grindstone, Cartography Table, Stonecutter, Smithing Table, Anvil (all damage states)  |

## License

[LGPL-3.0](https://www.gnu.org/licenses/lgpl-3.0.html).

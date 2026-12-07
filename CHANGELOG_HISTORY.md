## Open In Inventory 2.1.1 -> 2.1.2

- fix patchouli support in 26.1
- fix stack being swapped to non-player container when swapping back

---

## Open In Inventory 2.1.0 -> 2.1.1

- fix neoforge unable to launch

---

## Open In Inventory 2.0.2 -> 2.1.0

- 26.1.2 support
- swapping mechanism rewritten to be cleaner and more universal

---

## Open In Inventory 2.0.1 -> 2.0.2

- fix: `require_empty_main_hand` config comment not localized
- `require_empty_main_hand` now defaults to false
- add support for vanilla `Written Book` and `Book and Quill`
- fix: opening a container(e.g. chest) after using a stack will "swap the stack again"

---

## Open In Inventory 2.0.0 -> 2.0.1

Fix template support in config

---

## Open In Inventory 1.2.1 -> 2.0.0

Breaking Changes:
- The format of `enabled_items` has been changed to: `ItemID` or `{ stack: ItemStack, sneak?: bool }`

New Features:
- `add` command, with almost everything
  - by default, it will add your main hand item to config. Use `--hotbar` to all valid stacks in your hotbar at once
  - `--wildcard` or `-w` can be used for ignoring additional data, e.g. NBT
  - `--sneak` or `-s` to set `sneak?: bool` to true
  - `--show` to only display collected items, without adding them to config
- Message for `refresh` command
- better output for replace template command

---

# Open In Inventory 1.2.0 -> 1.2.1

- Fix used template in builtin ae2 compat

# Open In Inventory 1.1.1 -> 1.2.0

- Fix tooltip not disabled when sneak
- better ScreenClosedEvent impl
  - should fix the short interval (1 tick?) between screen set to null and this event invoked
- New template variant: Immediate Template

Immediate Template is `{a|b|c|...}` style template that does not require registration to use. Each replacement string is
split by `|`, and surrounded by `{` and `}`. For example:
- `{iron|gold|diamond}_backpack` -> `["iron_backpack", "gold_backpack", "diamond_backpack"]`
- `{a|b|}` -> `["a", "b", ""]`

---

# Open In Inventory 1.1.0 -> 1.1.1

- Add builtin support for Crafting On A Stick

---

# Open In Inventory 1.0.0 -> 1.1.0

- Fix redundant Java 21 requirement on Minecraft versions that doesn't actually require Java 21
- Allow template to be usd in custom support config
    - Example: `example:{color}_bag` means add support for `example:white_bag`, `example:black_bag` and so on
    - Builtin templates: `color` and `armor`, you can use `/open-in-inventory replaceTemplate ...` to view replace result of the template
    - You can also register your own template via KubeJS or CrT
- Try to fix CraftTweaker support

---

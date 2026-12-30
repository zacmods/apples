# Apples

A Fabric mod for Minecraft Java Edition 26.4.1.

## Infused apples

Put an **apple** and any **drinkable potion** (one with effects) anywhere in a crafting grid. You get an
**infused apple** carrying that potion's effects, and the empty glass bottle stays in the grid.

- Infused apples stack to 64 (apples from the same potion stack together).
- They can be eaten on a full hunger bar.
- Eating one restores the same hunger as a plain apple and applies the potion's effects, including
  long and strong variants.
- The apple is tinted with the potion's color and named after it ("Apple of Swiftness").

## Ore apples (first draft, all values easy to change)

All ore apples use golden-apple food values and can be eaten when full. Recipes are a ring of eight
material around an apple, except netherite.

| Apple | Recipe | Effects |
|---|---|---|
| Copper | 8 copper ingots + apple | Haste I, Speed I (1:00) |
| Iron | 8 iron ingots + apple | Resistance I, Absorption I (1:30) |
| Redstone | 8 redstone dust + apple | Speed II, Haste II (0:30) |
| Lapis | 8 lapis lazuli + apple | 7 XP points, Luck (2:00) |
| Amethyst | 8 amethyst shards + apple | Clears harmful effects, Night Vision (1:30) |
| Quartz | 8 nether quartz + apple | Strength I (1:30) |
| Echo | 8 echo shards + apple | Clears Darkness and Blindness, Night Vision (5:00) |
| Emerald | 8 emeralds + apple | Hero of the Village, Luck (5:00) |
| Diamond | 8 diamonds + apple | Regeneration II (0:10), Absorption II (2:00), Resistance I (2:00) |
| Netherite | golden apple + 4 netherite scrap + 4 gold ingots | Regeneration II (0:20), Absorption IV (2:00), Resistance II (3:00), Strength I (3:00), Fire Resistance (5:00); survives lava |

Effects and durations live in `src/main/java/com/zacmods/apples/item/ModItems.java`.
Recipes live in `src/main/resources/data/apples/recipe/`.

## Building

Requires Java 25. Run `./gradlew build`; the jar is in `build/libs/`. Every push is also built by
GitHub Actions, and the jar is attached to the run as an artifact.

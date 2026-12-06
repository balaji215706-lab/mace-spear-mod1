# Weapon Mod (Fabric, Minecraft 1.14.4)

## Iron Mace
10 damage, slow swing (0.8/s), applies Slowness II for 2s. 6 iron ingots + stick.

## Spears (wooden, stone, iron, golden, diamond)
Crafted with one material (planks / cobblestone / iron ingot / gold ingot / diamond) + 2 sticks in a diagonal.
Two attacks, like the vanilla spear. Nothing is thrown.

- **Jab** - plain left-click. Fast melee hits (1.6/s).
- **Charge** - hold right-click, then release. You lunge forward and hit everything in front of you.
  Hold at least 0.5s; holding up to 1.5s gives a longer lunge, harder hit and more knockback.
  2 second cooldown, costs durability per target hit (minimum 1).

| Spear   | Jab damage | Charge damage (min - full) | Durability |
|---------|------------|----------------------------|------------|
| Wooden  | 3          | 1.8 - 4.5                  | 59         |
| Stone   | 4          | 2.4 - 6                    | 131        |
| Iron    | 5          | 3 - 7.5                    | 250        |
| Golden  | 3          | 1.8 - 4.5                  | 32         |
| Diamond | 6          | 3.6 - 9                    | 1561       |

(Charge damage at the 0.5s minimum is about 0.8x of the first number, 1.5s gives the second.)
All take sword enchantments and repair with the tier's material.

## Enchantments
They show up as enchanted books in the creative Combat tab, and also work with the anvil and /give or /enchant.
- **Lunge** (spears, I-III) - the charge attack lunges 30% farther per level and reaches 1 block farther per level.
- **Wind Burst** (Iron Mace, I-III) - hitting something launches you upward (0.5s of levitation per level),
  then you float down gently with Slow Falling, so no fall damage.
- **Density** (Iron Mace, I-V) - +0.5 damage per level for every block you have fallen (needs a fall of 1.5+ blocks).
- **Breach** (Iron Mace, I-IV) - each hit gives back 15% per level of the damage the target's armor would have
  blocked, as armor-ignoring damage. Can't be combined with Density.

The anvil only allows each enchantment on its own weapon type. The vanilla enchanting table may still offer them
on ordinary swords (they do nothing there).

## Build
1. Install JDK 8.
2. `gradle wrapper --gradle-version 5.6.4` (or open in IntelliJ and let it import).
3. `./gradlew build` -> jar in `build/libs/`. Put it in `.minecraft/mods` with Fabric Loader for 1.14.4.
   It's a standalone, tiny mod: **Fabric API is not required.**
Dev client: `./gradlew runClient`.

If a dependency version fails to resolve, check https://fabricmc.net/versions for the 1.14.4 yarn / loader versions and edit `gradle.properties`.

## Build online (no tools needed on your PC)
1. Create a free GitHub account and a new repository, then upload all files of this project (keep the `.github` folder).
2. Open the **Actions** tab, run the **build** workflow (it also runs automatically on upload).
3. When it finishes, open the run and download the **weaponmod-jar** artifact. Unzip it to get the `.jar`.
Put that `.jar` in `.minecraft/mods` and launch the Fabric 1.14.4 version.

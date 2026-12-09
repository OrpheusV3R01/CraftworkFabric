# Craftwork

**Language:** English · [Русский](README.ru.md)

A Vanilla+ Fabric mod for **Minecraft 1.20.1** about giving unwanted items a second life: dismantle them into reusable materials, deal with the byproducts, and turn the scraps back into something useful.

Craftwork is deliberately small in scope. Instead of sprawling half-finished tech trees, it focuses on one complete, polished crafting loop that fits the vanilla stylistic language.

## Features

### Dismantling Table

The centerpiece block of the mod. Place a single item on the table with a right-click, then dismantle it with the appropriate tool.

- The placed item is rendered directly on the table's work surface (no GUI).
- The table stores exactly one item, and its contents persist across world reloads.
- Right-clicking with a mismatched tool shows a warning and **does not** consume durability.
- Right-clicking with an empty hand picks the item back up.
- All logic runs server-side, so item duplication in multiplayer isn't a concern.

### Tools

| Tool | Dismantles | Notes |
| --- | --- | --- |
| **Hammer** | Iron tools and weapons | Repairable with iron, enchantable. Also grants bonus ore drops (see below). |
| **Pliers** | Armor (iron, chainmail, gold) | 200 durability, repaired with iron ingots. |

### Materials

Dismantling returns a percentage of the original crafting cost, scaled by the item's remaining durability — a worn-out item is worth less. Nothing is ever returned at 100%.

- **Iron Scrap** / **Gold Scrap** — the reusable output. Smelt or blast 1:1 into the corresponding nugget.
- **Metal Waste** / **Gold Waste** — byproducts with no current use; a hook for future recycling mechanics.
- Dismantling tools also returns a **Stick**. Armor does not.

### Crushing (enchantment)

A hammer-only enchantment, up to level III. Amplifies the swing depending on the time since the previous hammer attack.

### Bonus ore drops

Mining iron or gold ore with a hammer in the main hand has a 15% chance to drop an extra nugget of the matching metal, on top of the normal ore drop.

## Requirements

- Minecraft **1.20.1**
- Fabric Loader **>= 0.20.1**
- Fabric API
- Java **17+** at runtime

## Building

Building the mod requires a **Java 21 JDK** (Loom 1.17 needs it to run the build), even though the mod itself targets Java 17.

```sh
./gradlew build
```

The jar lands in `build/libs/craftwork-1.0.0.jar`.

On Windows use `gradlew.bat build` instead.

## Development

```sh
./gradlew runClient   # launch Minecraft with the mod in a dev client
./gradlew runServer   # launch a dev server
```

The dev runtime also pulls in [EMI](https://modrinth.com/mod/emi) (recipe viewer and item cheat) as a runtime-only dependency — it is not required for playing.

> **Note:** `gradle.properties` pins `org.gradle.java.home` to a local JDK path. Adjust or remove that line if your JDK lives elsewhere.

## Status

Beta 1.0 — iron and gold processing is the first complete loop. More materials and crafting directions are planned.

## License

[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](LICENSE)

You are free to share and adapt this work, provided you give credit, do not use it commercially, and distribute your derivative work under the same license.

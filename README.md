# Backpack Layer for Beltborne Lanterns

Unofficial addon for [Beltborne Lanterns](https://github.com/0xCoDSnet/Beltborne-Lanterns) (NeoForge 1.21.1):
if a player wears a **Sophisticated Backpack** (chest slot or Curios `back` slot), the belt lantern
hangs on the backpack instead of the belt. Swing physics and dynamic light come unchanged from Beltborne.

- **Client required, server optional.** On the server it fixes Beltborne's lantern visibility for players
  coming into view later and shares each player's placement (side/position) with everyone. Without it on
  the server, each viewer uses their own config. Optional network channels: any combination can connect.
- Requires Beltborne Lanterns `[1.2.6, 1.3)`. Sophisticated Backpacks and Curios are optional.
- **Key conflict:** Beltborne's toggle key (**B**) is the same as Sophisticated Backpacks' "Open Backpack".
  Rebind one of them in *Options → Controls*.

## Config

`config/bl_backpack_layer-client.toml`, also in-game: *Mods → Beltborne Lanterns: Backpack Layer → Config*
(changes apply immediately). Positions are in pixels relative to the torso and describe the point the
lantern hangs from:

| Option | Default | Meaning |
|---|---|---|
| `enabled` | `true` | Lantern on the backpack (off = always belt) |
| `side` | `RIGHT` | Side of the backpack |
| `sideDistance` | `7.0` | Sideways from body centre (backpack is ±5 px, ±6 px with pouches) |
| `height` | `4.5` | Below the shoulder line (body is 12 px) |
| `backDistance` | `5.5` | Behind body centre (backpack spans ~2–8 px) |
| `followArmorShift` | `true` | Follow SB's 0.8 px shift for a Curios backpack over a chestplate |

Beltborne's own pivot/rotation/scale settings still apply. Beltborne's debug axes (**K**) show the hang point.

## Building

Requirements: JDK 21.

1. Publish Beltborne Lanterns to the local Maven repository once (from its source folder):
   `gradlew :modules:common:publishToMavenLocal :modules:neoforge:publishToMavenLocal`
2. In this folder: `gradlew build` → jar in `build/libs/`.
3. Dev client: `gradlew runClient` (set `dev_with_optional_mods=false` in `gradle.properties` to start without backpack/Curios).

The jars in `libs/` (Sophisticated Backpacks/Core, Curios) are **not part of this repository**.
Copy them from a 1.21.1 NeoForge instance into `libs/` (file names: see `*_jar` in `gradle.properties`).
They are only used for compiling and the dev client and are not bundled.

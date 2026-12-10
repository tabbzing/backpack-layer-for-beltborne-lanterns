# Changelog

## [0.2.3] - 2026-12-10
- Neutral Java package name (`io.github.tabbzing.bl_backpack_layer`) and author. No gameplay change; mod ID, config files and server compatibility stay the same.

## [0.2.2] - 2026-12-08
- **Smoother light with Iris shaders:** the attached lantern (belt or backpack) now also feeds the shader's handheld light, like a held lantern. This removes the visible light flickering while moving with shader packs such as Complementary. Own lantern only; config option `shaderHandLight` (on by default). Does nothing without Iris.
- Optional troubleshooting log (`lightDiagnostics`, off by default).

## [0.2.0] - 2026-12-07
- **Optional server part.** Install the addon on the server too to get:
  - **Lantern visibility fix:** Beltborne Lanterns (≤ 1.2.7) only tells players nearby when a lantern is attached or someone joins. Players who come into view later did not see the lantern. The server now re-sends the lantern state whenever a player comes into view (range, join, respawn, dimension change).
  - **Shared placement:** side and position of the lantern are now the *wearer's* choice and visible to everyone, instead of each viewer's own config.
- Still works without the addon on the server (old behaviour) and lets players without the addon join (optional network channels).
- Renamed to "Backpack Layer for Beltborne Lanterns" (unofficial addon); new icon.

## [0.1.0] - 2026-12-07
- First release.
- The Beltborne lantern hangs on a worn Sophisticated Backpack (chest slot or any visible Curios slot) instead of the belt.
- Swing physics and dynamic light come unchanged from Beltborne Lanterns.
- Falls back to the belt when no backpack is worn or the Curios slot is hidden.
- Client config: side (right/left), position in pixels, chestplate shift for Curios backpacks. Editable in-game.
- Works for other players in multiplayer; client-side only (servers need Beltborne Lanterns, not this addon).

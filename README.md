This plugin moves the 3D viewport of **fixed mode** sideways, so your character no longer has to stand in the exact middle of the game view.

Resizeable mode draws the scene across the whole window and the side panel is painted over its right edge, which is why your character sits further to the right there. Fixed mode draws the scene in a 512 pixel wide area instead. This plugin widens that area by the amount you configure, which moves its centre - and therefore your character - to the right. The part of the scene that ends up behind the side panel is simply covered by it, so you lose a bit of view on the right side.

## Viewport shift
**Viewport shift** moves the centre of the fixed viewport in whole game pixels: a positive value puts your character further to the right, a negative value further to the left. `0` is unchanged behaviour.

The setting only applies while the game is in fixed mode; resizeable mode is left alone. Because RuneLite profiles can be tied to an account, you can keep a different shift (or none at all) per account without touching the game's display mode setting.

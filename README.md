This plugin moves the 3D viewport of **fixed mode** sideways, so your character no longer has to stand in the exact middle of the game view. With resizeable mode on a screen-size that is similar to fixed mode, the character is already placed closed to the inventory. This makes that possible in fixed mode as well. 

## Viewport shift
**Viewport shift** moves the centre of the view in whole game pixels: a positive value puts your character further to the right (the right edge of the scene slides behind the side panel), a negative value further to the left. `0` leaves the view untouched.

The minimap, the orbs next to it and the side panel stay exactly where the game puts them; only the 3D scene moves.

## Overrule minimap
With **Overrule minimap** on, the view is allowed to run over the minimap area instead of being cut off at the old edge, so the world behind the minimap becomes clickable - handy to walk to a furnace straight from the bank. The whole minimap block (map, orbs and compass) is then parked out of view, so it and the dots drawn on it (tagged NPCs, markers) no longer show through the view. It needs a shift that reaches that area.

The setting only applies while the game is in fixed mode. Because RuneLite profiles can be tied to an account, you can keep a different shift (or none at all) per account without touching the game's display mode setting.

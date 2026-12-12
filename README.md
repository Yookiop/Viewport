This plugin moves the 3D viewport of **fixed mode** sideways, so your character no longer has to stand in the exact middle of the game view. With resizeable mode on a screen-size that is similar to fixed mode, the character is already placed closed to the inventory. This makes that possible in fixed mode as well. 

## Viewport shift
**Viewport shift** moves the centre of the view in whole game pixels: a positive value puts your character further to the right (the right edge of the scene slides behind the side panel), a negative value further to the left. `0` leaves the view untouched.

The minimap, the orbs next to it and the side panel stay exactly where the game puts them; only the 3D scene moves.

## Overrule minimap
The view is shifted by widening the game area, and that area is drawn on top of the minimap block (the block sits on a lower layer of the fixed-mode interface), so any shift to the right paints over it - and that is also what makes the world behind the minimap clickable, handy to walk to a furnace straight from the bank.

With **Overrule minimap** on, the whole block (map, orbs and compass) is moved out of view instead, so nothing of it - and none of the dots drawn on it (tagged NPCs, markers) - shows next to the view. With it off the block stays where it is, so a small shift leaves a partly covered minimap.

The setting only applies while the game is in fixed mode. Because RuneLite profiles can be tied to an account, you can keep a different shift (or none at all) per account without touching the game's display mode setting.

This plugin moves the 3D viewport of **fixed mode** sideways, so your character no longer has to stand in the exact middle of the game view. With resizeable mode on a screen-size that is similar to fixed mode, the character is already placed closed to the inventory. This makes that possible in fixed mode as well. 

## Viewport shift
**Viewport shift** moves the centre of the view in whole game pixels: a positive value puts your character further to the right, a negative value further to the left. `0` leaves the view untouched.

The minimap, the orbs next to it and the side panel stay exactly where the game puts them; only the 3D scene moves.

## Handy for skilling
In fixed mode the minimap always occupies a fixed block in the top right corner of the game frame, and there is no game setting to get rid of it - that is only possible in resizeable mode, where the map is a small overlay on top of a full-window view. **Overrule minimap** gives fixed mode the same option: the block makes way and the world you are skilling in gets that space. Combine it with **Keep orbs and compass** when you still want your hitpoints and prayer in sight without the map.

## Overrule minimap
The game centres the view on the game area and clips the scene to that same rectangle, so the only way to move the character is to widen the game area: it grows sideways and shows more world on both sides, with the character in its new middle. A shift to the right therefore grows into the minimap block (map, orbs and compass), which the game draws *under* the scene, so the wider view paints over it.

With **Overrule minimap** on, the whole block is moved out of view, so nothing of it - and none of the dots drawn on it (tagged NPCs, markers) - shows next to the view, and the world that was behind it becomes visible and clickable (handy to walk to a furnace straight from the bank).

With it off, the game area keeps its own width and the minimap is left completely alone. Because the shifted centre and the clip are the same rectangle, that also means a shift to the right cannot be applied: the view is simply the game's own view again. A shift to the left still works, because that one grows to the left of the screen, outside the game frame.

## Keep orbs and compass
With **Overrule minimap** on you normally lose the whole block, including the hitpoints, prayer, run energy and special attack orbs, the compass and the button that opens the XP drop settings. **Keep orbs and compass** keeps those: the map and its stone frame are the only parts that are removed, and the game slides the block to the right just far enough for the orb strip and the compass to stay on the canvas, next to the view. They keep working (the orbs are still clickable), and the area where the map used to be shows the shifted world.

The strip needs room next to the view, so in this mode a shift to the right is capped: about 94 pixels in the standard fixed layout, instead of the 200 the setting allows.

The setting only applies while the game is in fixed mode. Because RuneLite profiles can be tied to an account, you can keep a different shift, minimap setting and orb setting per account without touching the game's display mode setting.

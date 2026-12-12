package com.viewport;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("viewport")
public interface ViewportConfig extends Config
{
	@ConfigItem(
		position = 0,
		keyName = "xShift",
		name = "Viewport shift",
		description = "Fixed mode only: moves the centre of the game view sideways, in game pixels in a range of -200 to +200.<br>" +
			"A shift to the right needs 'Overrule minimap', because that is the only direction the view can grow in. With 'Keep orbs and compass' the room for the orbs limits it to about 94."
	)
	@Range(min = -200, max = 200)
	default int xShift()
	{
		return 0;
	}

	@ConfigItem(
		position = 1,
		keyName = "overruleMinimap",
		name = "Overrule minimap",
		description = "The shift works by widening the game area, and the scene is drawn on top of the minimap block (map, orbs, compass) that sits next to it, so a shift to the right would take that area over.<br>" +
			"On: the block makes way, so nothing of it - and none of the dots drawn on it (tagged NPCs, markers) - shows next to the view, and the world behind it can be clicked.<br>" +
			"Off: the minimap stays exactly as the game draws it and the game area keeps its own width, so a shift to the right is not applied (the game always centres the view in its area). A shift to the left still works."
	)
	default boolean overruleMinimap()
	{
		return false;
	}

	@ConfigItem(
		position = 2,
		keyName = "keepHud",
		name = "Keep orbs and compass",
		description = "Only used while 'Overrule minimap' is on. Instead of moving the whole block out of view, only the map and its frame are removed: the orb strip (hitpoints, prayer, run energy, special attack and the XP button) and the compass slide to the right edge of the screen, where the view does not reach, so they stay visible and clickable.<br>" +
			"That strip needs room next to the view, so it limits a shift to the right: in the standard fixed layout to about 94, whatever the shift is set to."
	)
	default boolean keepHud()
	{
		return false;
	}
}

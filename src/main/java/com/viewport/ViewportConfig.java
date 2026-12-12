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
		description = "Fixed mode only: moves the centre of the game view sideways, in game pixels in a range of -128 to +128."
	)
	@Range(min = -128, max = 128)
	default int xShift()
	{
		return 0;
	}

	@ConfigItem(
		position = 1,
		keyName = "overruleMinimap",
		name = "Overrule minimap",
		description = "Let the 3D view run over the minimap area instead of being cut off at the old edge, so you can click the world there.<br>" +
			"The minimap block (map, orbs, compass) is parked out of view, so it and the dots that are drawn on it (tagged NPCs, markers) no longer show through the view.<br>" +
			"Needs a shift large enough to reach that area."
	)
	default boolean overruleMinimap()
	{
		return false;
	}
}

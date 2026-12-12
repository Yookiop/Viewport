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
		description = "A shift to the right always lets the 3D view cover the minimap area, so you can click the world there.<br>" +
			"With this on, the whole minimap block (map, orbs, compass) is moved out of view instead, which also removes the dots drawn on it (tagged NPCs, markers) from the picture.<br>" +
			"With it off the block stays where it is and is simply painted over by the view, so those dots keep floating on top of it."
	)
	default boolean overruleMinimap()
	{
		return false;
	}
}

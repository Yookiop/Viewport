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
		description = "Fixed mode only: moves the centre of the game view sideways, in game pixels in a range of -250 to +250.<br>" +
			"A shift to the right widens the game area into the minimap, which the game draws under the scene, so the map gets painted over."
	)
	@Range(min = -250, max = 250)
	default int xShift()
	{
		return 0;
	}
}

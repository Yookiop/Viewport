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
		description = "Fixed mode only: moves the centre of the game view sideways, in game pixels.<br>" +
			"A positive value puts your character further to the right (the right edge of the scene slides behind the side panel), a negative value further to the left.<br>" +
			"0 leaves the view untouched."
	)
	@Range(min = -128, max = 128)
	default int xShift()
	{
		return 0;
	}
}

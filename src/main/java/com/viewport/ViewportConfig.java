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
		description = "The view is shifted by widening the game area, and that area is drawn on top of the minimap block (which sits on a lower layer), so a shift to the right paints over it.<br>" +
			"With this on, the whole block (map, orbs, compass) is moved out of view instead, so nothing of it - and none of the dots drawn on it (tagged NPCs, markers) - shows next to the view.<br>" +
			"With it off the block stays where it is and a small shift leaves a partly covered minimap."
	)
	default boolean overruleMinimap()
	{
		return false;
	}
}

package com.viewport;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetPositionMode;
import net.runelite.api.widgets.WidgetSizeMode;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "Viewport",
	description = "Shift the 3D viewport sideways in fixed mode",
	tags = {"viewport", "fixed", "camera", "offset"},
	enabledByDefault = true
)
public class ViewportPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ViewportConfig config;

	@Provides
	ViewportConfig getConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ViewportConfig.class);
	}

	@Subscribe
	public void onBeforeRender(BeforeRender event)
	{
		if (client.isResized())
		{
			return;
		}

		final Widget viewport = client.getWidget(InterfaceID.Toplevel.MAIN);
		if (viewport == null)
		{
			return;
		}

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		final int shift = config.xShift();
		final int x = ViewportGeometry.widgetX(shift);
		final int width = ViewportGeometry.widgetWidth(shift);

		if (viewport.getOriginalX() != x)
		{
			viewport.setOriginalX(x);
			viewport.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
		}

		if (viewport.getOriginalWidth() != width)
		{
			viewport.setOriginalWidth(width);
			viewport.setWidthMode(WidgetSizeMode.ABSOLUTE);
			viewport.revalidateScroll();
		}
	}

	@Override
	protected void shutDown()
	{
		if (client.isResized())
		{
			return;
		}

		final Widget viewport = client.getWidget(InterfaceID.Toplevel.MAIN);
		if (viewport == null)
		{
			return;
		}

		viewport.setOriginalX(0);
		viewport.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
		viewport.setOriginalWidth(ViewportGeometry.DEFAULT_WIDTH);
		viewport.setWidthMode(WidgetSizeMode.ABSOLUTE);
		viewport.revalidateScroll();
	}
}

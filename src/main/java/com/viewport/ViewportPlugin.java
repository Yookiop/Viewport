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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@PluginDescriptor(
	name = "Viewport",
	description = "Shift the 3D viewport sideways in fixed mode",
	tags = {"viewport", "fixed", "camera", "offset"},
	enabledByDefault = true
)
public class ViewportPlugin extends Plugin
{
	private static final Logger log = LoggerFactory.getLogger(ViewportPlugin.class);

	/**
	 * Where the minimap block is parked while it is overruled: outside the canvas, so the game and
	 * everything that is positioned against the minimap end up off screen.
	 */
	private static final int MINIMAP_PARKED_X = -260;

	@Inject
	private Client client;

	@Inject
	private ViewportConfig config;

	private int minimapHomeX = Integer.MIN_VALUE;
	private int minimapHomeMode;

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

		final Widget scene = client.getWidget(InterfaceID.Toplevel.MAIN);
		if (scene == null)
		{
			return;
		}

		final int shift = config.xShift();

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(shift), ViewportGeometry.widgetWidth(shift));

		// The minimap block is drawn before the scene widget, so the wider scene paints over it. With
		// "Overrule minimap" it is parked off screen as well, which also takes the dots drawn on it
		// (tagged NPCs, markers) out of the picture. Only once the view actually reaches it, otherwise
		// parking it would leave a hole next to the view.
		final Widget minimap = client.getWidget(InterfaceID.Toplevel.MAPCONTAINER);
		if (minimap != null)
		{
			rememberMinimap(minimap);

			final int sceneRight = scene.getOriginalX() + scene.getOriginalWidth();
			final int minimapRight = minimapHomeX + minimap.getOriginalWidth();
			final boolean parked = config.overruleMinimap() && sceneRight >= minimapRight;
			setX(minimap, parked ? MINIMAP_PARKED_X : minimapHomeX);
		}
	}

	@Override
	protected void shutDown()
	{
		// Never throw here: PluginManager posts PluginChanged only after shutDown() returns, so an
		// exception would leave the plugin listed as enabled.
		try
		{
			if (!client.isResized())
			{
				final Widget scene = client.getWidget(InterfaceID.Toplevel.MAIN);
				if (scene != null)
				{
					setBounds(scene, 0, ViewportGeometry.DEFAULT_WIDTH);
				}
			}

			final Widget minimap = client.getWidget(InterfaceID.Toplevel.MAPCONTAINER);
			if (minimap != null && minimapHomeX != Integer.MIN_VALUE)
			{
				minimap.setOriginalX(minimapHomeX);
				minimap.setXPositionMode(minimapHomeMode);
			}
		}
		catch (RuntimeException ex)
		{
			log.warn("Unable to restore the viewport", ex);
		}
	}

	private void rememberMinimap(Widget minimap)
	{
		if (minimapHomeX == Integer.MIN_VALUE)
		{
			minimapHomeX = minimap.getOriginalX();
			minimapHomeMode = minimap.getXPositionMode();
		}
	}

	private static void setX(Widget widget, int x)
	{
		if (widget.getOriginalX() != x || widget.getXPositionMode() != WidgetPositionMode.ABSOLUTE_LEFT)
		{
			widget.setOriginalX(x);
			widget.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
		}
	}

	private static void setBounds(Widget widget, int x, int width)
	{
		if (widget.getOriginalX() != x)
		{
			widget.setOriginalX(x);
			widget.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
		}

		if (widget.getOriginalWidth() != width)
		{
			widget.setOriginalWidth(width);
			widget.setWidthMode(WidgetSizeMode.ABSOLUTE);
			widget.revalidateScroll();
		}
	}
}

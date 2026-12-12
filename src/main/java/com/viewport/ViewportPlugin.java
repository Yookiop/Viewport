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

	private int sceneHomeX = Integer.MIN_VALUE;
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

		if (sceneHomeX == Integer.MIN_VALUE)
		{
			if (scene.getWidth() == 0)
			{
				// Not laid out yet: measuring now would record a bogus home position.
				return;
			}

			sceneHomeX = scene.getOriginalX();
		}

		final int shift = config.xShift();
		final boolean overrule = config.overruleMinimap();

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(sceneHomeX, shift),
			ViewportGeometry.widgetWidth(sceneHomeX, shift, overrule));

		// The minimap block is drawn before the scene widget, so a scene that reaches it paints over
		// it. "Overrule minimap" lets the block make way instead: parked outside the canvas the game
		// draws nothing there, so the world in that area is visible and clickable - and the dots that
		// RuneLite draws on the block (tagged NPCs, markers) disappear with it.
		final Widget minimap = client.getWidget(InterfaceID.Toplevel.MAPCONTAINER);
		if (minimap != null)
		{
			rememberMinimap(minimap);
			final boolean parked = overrule && shift > 0;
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
				if (scene != null && sceneHomeX != Integer.MIN_VALUE)
				{
					setBounds(scene, sceneHomeX, ViewportGeometry.DEFAULT_WIDTH);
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

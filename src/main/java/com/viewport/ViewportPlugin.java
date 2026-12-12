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
	/**
	 * Where the minimap block is parked while it is being overruled: outside the canvas, so the game,
	 * RuneLite's minimap dots and everything else that is positioned against it end up off screen.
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
		final boolean widening = shift > 0;
		final boolean overrule = config.overruleMinimap() && widening;

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(shift), ViewportGeometry.widgetWidth(shift));

		// The minimap block sits before the scene widget in the toplevel interface, so a wider scene
		// paints over it. Either clip the scene back to the old game area to keep it visible, or park
		// the block off screen when the scene is allowed to take that area over.
		final Widget minimap = client.getWidget(InterfaceID.Toplevel.MAPCONTAINER);
		if (minimap != null)
		{
			rememberMinimap(minimap);
			if (overrule)
			{
				setX(minimap, MINIMAP_PARKED_X);
			}
			else
			{
				setX(minimap, minimapHomeX);
			}
		}

		final boolean clip = widening && !overrule;
		setClip(scene, clip ? ViewportGeometry.DEFAULT_WIDTH : 0, clip ? scene.getHeight() : 0);
	}

	@Override
	protected void shutDown()
	{
		if (!client.isResized())
		{
			final Widget scene = client.getWidget(InterfaceID.Toplevel.MAIN);
			if (scene != null)
			{
				setBounds(scene, 0, ViewportGeometry.DEFAULT_WIDTH);
				setClip(scene, 0, 0);
			}
		}

		final Widget minimap = client.getWidget(InterfaceID.Toplevel.MAPCONTAINER);
		if (minimap != null && minimapHomeX != Integer.MIN_VALUE)
		{
			minimap.setOriginalX(minimapHomeX);
			minimap.setXPositionMode(minimapHomeMode);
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

	private static void setClip(Widget widget, int width, int height)
	{
		if (widget.getScrollWidth() != width)
		{
			widget.setScrollWidth(width);
		}

		if (widget.getScrollHeight() != height)
		{
			widget.setScrollHeight(height);
		}
	}
}

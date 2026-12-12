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

	/** Where the minimap block is parked once the view covers it completely. */
	private static final int BLOCK_PARKED_X = -260;

	@Inject
	private Client client;

	@Inject
	private ViewportConfig config;

	private int sceneHomeX = Integer.MIN_VALUE;

	private final Slot scene = new Slot(InterfaceID.Toplevel.MAIN);
	private final Slot root = new Slot(InterfaceID.Toplevel.UNIVERSE);
	private final Slot block = new Slot(InterfaceID.Toplevel.MAPCONTAINER);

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

		final Widget widget = client.getWidget(InterfaceID.Toplevel.MAIN);
		if (widget == null)
		{
			return;
		}

		if (sceneHomeX == Integer.MIN_VALUE)
		{
			scene.learn(client);
			if (!scene.known() || widget.getWidth() == 0)
			{
				// Not laid out yet: measuring now would record a bogus home position.
				return;
			}

			sceneHomeX = scene.homeX();
		}

		final int shift = config.xShift();
		final int x = ViewportGeometry.widgetX(sceneHomeX, shift);
		final int width = ViewportGeometry.widgetWidth(shift);
		final int right = x + width;

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		scene.setX(client, x);
		scene.setWidth(client, width);

		// The root fills the canvas, and it is also the rectangle the client keeps the mouse in.
		// A view that grows past it is drawn with the wide centre but clicked with the centre of
		// the part that is still inside, so the clicks drift by half of the overhang.
		root.setWidth(client, Math.max(client.getCanvasWidth(), right));

		// The minimap block is drawn before the view, so a view that covers it completely leaves
		// only an invisible block behind - which still takes the clicks. Park it out of the way.
		if (right >= client.getCanvasWidth())
		{
			block.setX(client, BLOCK_PARKED_X);
		}
		else
		{
			block.restoreX(client);
		}
	}

	@Override
	protected void shutDown()
	{
		// PluginManager posts PluginChanged only after shutDown() returns, so nothing may escape
		// here: an exception would leave the plugin listed as enabled and the layout shifted.
		restore(block);
		restore(root);
		restore(scene);
	}

	private void restore(Slot slot)
	{
		try
		{
			slot.restore(client);
		}
		catch (RuntimeException ex)
		{
			log.warn("Unable to put the fixed layout back", ex);
		}
	}

	/**
	 * One widget we change, remembering the layout the game gave it so it can be put back.
	 */
	private static final class Slot
	{
		private final int widgetId;
		private int homeX;
		private int homeXMode;
		private int homeWidth;
		private int homeWidthMode;
		private boolean known;

		Slot(int widgetId)
		{
			this.widgetId = widgetId;
		}

		/** Stores the game's own layout once, so a value we applied earlier never becomes the home. */
		void learn(Client client)
		{
			if (known)
			{
				return;
			}

			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			homeX = widget.getOriginalX();
			homeXMode = widget.getXPositionMode();
			homeWidth = widget.getOriginalWidth();
			homeWidthMode = widget.getWidthMode();
			known = true;
		}

		boolean known()
		{
			return known;
		}

		int homeX()
		{
			return homeX;
		}

		void setX(Client client, int x)
		{
			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			learn(client);
			if (widget.getOriginalX() != x || widget.getXPositionMode() != WidgetPositionMode.ABSOLUTE_LEFT)
			{
				widget.setOriginalX(x);
				widget.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
				widget.revalidate();
			}
		}

		void setWidth(Client client, int width)
		{
			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			learn(client);
			if (widget.getOriginalWidth() != width || widget.getWidthMode() != WidgetSizeMode.ABSOLUTE)
			{
				widget.setOriginalWidth(width);
				widget.setWidthMode(WidgetSizeMode.ABSOLUTE);
				widget.revalidateScroll();
			}
		}

		/** Puts the x back without touching the width. */
		void restoreX(Client client)
		{
			if (!known)
			{
				return;
			}

			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			if (widget.getOriginalX() != homeX || widget.getXPositionMode() != homeXMode)
			{
				widget.setOriginalX(homeX);
				widget.setXPositionMode(homeXMode);
				widget.revalidate();
			}
		}

		void restore(Client client)
		{
			if (!known)
			{
				return;
			}

			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			if (widget.getOriginalWidth() != homeWidth || widget.getWidthMode() != homeWidthMode)
			{
				widget.setOriginalWidth(homeWidth);
				widget.setWidthMode(homeWidthMode);
			}

			if (widget.getOriginalX() != homeX || widget.getXPositionMode() != homeXMode)
			{
				widget.setOriginalX(homeX);
				widget.setXPositionMode(homeXMode);
			}

			widget.revalidateScroll();
		}
	}
}

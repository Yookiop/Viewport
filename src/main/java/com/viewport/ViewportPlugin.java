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
	 * Where the whole minimap block is parked when it has to make way: outside the canvas, so the game
	 * and everything that is positioned against the minimap end up off screen.
	 */
	private static final int BLOCK_PARKED_X = -260;

	/** How far the map and its frame are pushed away when only they have to make way. */
	private static final int PART_PARKED_X = -1000;

	@Inject
	private Client client;

	@Inject
	private ViewportConfig config;

	private int sceneHomeX = Integer.MIN_VALUE;

	private final Slot block = new Slot(InterfaceID.Toplevel.MAPCONTAINER);
	private final Slot minimap = new Slot(InterfaceID.Toplevel.MINIMAP);
	private final Slot mapFrame = new Slot(InterfaceID.Toplevel.MAPCONTAINER_GRAPHIC5);
	private final Slot compass = new Slot(InterfaceID.Toplevel.MAPCONTAINER_GRAPHIC3);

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

		// The block next to the game area is always there in fixed mode, but it is laid out a frame
		// later than the scene; without it there is nothing to park or to keep.
		if (!block.ready(client))
		{
			return;
		}

		final boolean hudReady = compass.ready(client) && minimap.ready(client) && mapFrame.ready(client);
		final boolean keepHud = overrule && config.keepHud() && hudReady;
		// Where the orb strip starts once it is right-aligned in the block, next to the view.
		final int hudLeft = block.homeX() + block.width() - hudWidth();

		// The view can only grow into the block next to the game area. With the orbs kept, they decide
		// how far it may grow; otherwise only the game area itself bounds a view that is not overruled.
		final int rightLimit;
		if (!overrule)
		{
			rightLimit = sceneHomeX + ViewportGeometry.DEFAULT_WIDTH;
		}
		else if (keepHud)
		{
			rightLimit = hudLeft;
		}
		else
		{
			rightLimit = Integer.MAX_VALUE;
		}

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(sceneHomeX, shift),
			ViewportGeometry.widgetWidth(sceneHomeX, shift, rightLimit));

		// The minimap block is drawn before the scene widget, so a scene that reaches it paints over
		// it. "Overrule minimap" lets the block make way instead, so the world in that area becomes
		// visible and clickable - and the dots RuneLite draws on the map disappear with it.
		final boolean reachesBlock = overrule && shift > 0;
		final int blockX;
		if (!reachesBlock)
		{
			blockX = block.homeX();
		}
		else if (keepHud)
		{
			// Only as far right as needed to keep the orb strip and the compass on the canvas.
			blockX = hudLeft;
		}
		else
		{
			blockX = BLOCK_PARKED_X;
		}
		block.to(client, blockX);

		// With the orbs kept, the map and its frame are the only parts that are actually removed.
		if (reachesBlock && keepHud)
		{
			minimap.to(client, minimap.homeX() + PART_PARKED_X);
			mapFrame.to(client, mapFrame.homeX() + PART_PARKED_X);
		}
		else
		{
			minimap.reset(client);
			mapFrame.reset(client);
		}
	}

	/**
	 * Width of the part of the block that stays visible next to the view: the orb strip with the
	 * compass above it, which starts at the block's left edge.
	 */
	private int hudWidth()
	{
		return compass.homeX() + compass.width();
	}

	@Override
	protected void shutDown()
	{
		// Every part is put back on its own: PluginManager posts PluginChanged only after shutDown()
		// returns, so one exception would leave the plugin listed as enabled - and the minimap off
		// screen until the plugin is enabled again. The block goes first, the view last.
		restore(minimap);
		restore(mapFrame);
		restore(block);
		restore(compass);
		restoreViewport();
	}

	private void restore(Slot slot)
	{
		try
		{
			slot.reset(client);
		}
		catch (RuntimeException ex)
		{
			log.warn("Unable to put the minimap back", ex);
		}
	}

	private void restoreViewport()
	{
		try
		{
			final Widget scene = client.isResized() ? null : client.getWidget(InterfaceID.Toplevel.MAIN);
			if (scene != null && sceneHomeX != Integer.MIN_VALUE)
			{
				setBounds(scene, sceneHomeX, ViewportGeometry.DEFAULT_WIDTH);
			}
		}
		catch (RuntimeException ex)
		{
			log.warn("Unable to restore the viewport", ex);
		}
	}

	/**
	 * One widget of the minimap block. Remembers the position the game gave it, and can be pushed away
	 * from that position and back.
	 */
	private static final class Slot
	{
		private final int widgetId;
		private int homeX;
		private int homeMode;
		private int width;
		private boolean known;

		Slot(int widgetId)
		{
			this.widgetId = widgetId;
		}

		/** Stores the game's own layout once, so a position we applied earlier never becomes the home. */
		boolean ready(Client client)
		{
			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return false;
			}

			if (!known)
			{
				homeX = widget.getOriginalX();
				homeMode = widget.getXPositionMode();
				known = true;
			}

			width = widget.getWidth();
			return width > 0;
		}

		int homeX()
		{
			return homeX;
		}

		int width()
		{
			return width;
		}

		void to(Client client, int x)
		{
			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			if (widget.getOriginalX() != x || widget.getXPositionMode() != WidgetPositionMode.ABSOLUTE_LEFT)
			{
				widget.setOriginalX(x);
				widget.setXPositionMode(WidgetPositionMode.ABSOLUTE_LEFT);
				widget.revalidate();
			}
		}

		void reset(Client client)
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

			if (widget.getOriginalX() != homeX || widget.getXPositionMode() != homeMode)
			{
				widget.setOriginalX(homeX);
				widget.setXPositionMode(homeMode);
				widget.revalidate();
			}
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

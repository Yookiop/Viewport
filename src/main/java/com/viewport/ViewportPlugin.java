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

	private final HudAnchor minimap = new HudAnchor(InterfaceID.Toplevel.MAPCONTAINER);
	private final HudAnchor orbs = new HudAnchor(InterfaceID.Toplevel.ORBS);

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
		if (shift != 0 && !(minimap.remember(client) && orbs.remember(client)))
		{
			// The HUD is not laid out yet: widening now would drag it along before we know where it belongs.
			return;
		}

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(shift), ViewportGeometry.widgetWidth(shift));

		// The minimap and the orbs hang off the right edge of the scene widget, so only a shift to the
		// right (which grows that edge) drags them along. Put them back where the game puts them.
		final boolean keepHudInPlace = shift > 0;
		minimap.anchor(client, keepHudInPlace);
		orbs.anchor(client, keepHudInPlace);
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
			}
		}

		minimap.anchor(client, false);
		orbs.anchor(client, false);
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

	/**
	 * Remembers where the game puts one HUD widget and can hold it there while the scene grows.
	 */
	private static final class HudAnchor
	{
		private final int widgetId;
		private int homeX;
		private int originalX;
		private int xPositionMode;
		private boolean remembered;

		HudAnchor(int widgetId)
		{
			this.widgetId = widgetId;
		}

		/**
		 * Stores the layout the game gave the widget. Must run before the scene is widened, because the
		 * drag along only shows up in the frame after the widening.
		 */
		boolean remember(Client client)
		{
			if (remembered)
			{
				return true;
			}

			final Widget widget = client.getWidget(widgetId);
			if (widget == null || widget.getWidth() == 0)
			{
				return false;
			}

			homeX = widget.getRelativeX();
			originalX = widget.getOriginalX();
			xPositionMode = widget.getXPositionMode();
			remembered = true;
			return true;
		}

		void anchor(Client client, boolean hold)
		{
			if (!remembered)
			{
				return;
			}

			final Widget widget = client.getWidget(widgetId);
			if (widget == null)
			{
				return;
			}

			final int x = hold ? homeX : originalX;
			final int mode = hold ? WidgetPositionMode.ABSOLUTE_LEFT : xPositionMode;
			if (widget.getOriginalX() != x || widget.getXPositionMode() != mode)
			{
				widget.setOriginalX(x);
				widget.setXPositionMode(mode);
				widget.revalidateScroll();
			}
		}
	}
}


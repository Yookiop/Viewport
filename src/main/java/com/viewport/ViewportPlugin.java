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
		if (shift != 0 && !rememberHud(scene))
		{
			// Measure the HUD only while the scene still has its default size, so a stale size from an
			// earlier run never becomes the reference. Reset first, measure on the next frame.
			setBounds(scene, 0, ViewportGeometry.DEFAULT_WIDTH);
			return;
		}

		// Re-applied every frame: the game resets the toplevel layout on interface reloads.
		setBounds(scene, ViewportGeometry.widgetX(shift), ViewportGeometry.widgetWidth(shift));

		// The minimap and the orbs are laid out against the edges of the scene widget, so changing that
		// widget drags them along. Keep them on the spot the game gave them.
		final boolean hold = shift != 0;
		minimap.anchor(client, hold);
		orbs.anchor(client, hold);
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

	private boolean rememberHud(Widget scene)
	{
		if (minimap.isRemembered() && orbs.isRemembered())
		{
			return true;
		}

		if (scene.getOriginalX() != 0 || scene.getOriginalWidth() != ViewportGeometry.DEFAULT_WIDTH)
		{
			return false;
		}

		minimap.remember(client);
		orbs.remember(client);
		return minimap.isRemembered() && orbs.isRemembered();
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
	 * Remembers where the game draws one HUD widget and can hold it there while the scene changes size.
	 * It works on canvas coordinates, so it does not matter which widget the HUD hangs off.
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

		boolean isRemembered()
		{
			return remembered;
		}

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

			homeX = widget.getCanvasLocation().getX();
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

			final int x;
			final int mode;
			if (hold)
			{
				// Undo whatever the widget moved by, whatever widget it hangs off.
				x = widget.getRelativeX() + homeX - widget.getCanvasLocation().getX();
				mode = WidgetPositionMode.ABSOLUTE_LEFT;
			}
			else
			{
				x = originalX;
				mode = xPositionMode;
			}

			if (widget.getOriginalX() != x || widget.getXPositionMode() != mode)
			{
				widget.setOriginalX(x);
				widget.setXPositionMode(mode);
				widget.revalidateScroll();
			}
		}
	}
}

package com.viewport;

/**
 * Fixed mode draws the scene in the {@code Toplevel.MAIN} widget, and the client uses that one
 * rectangle for two things: it centres the projection on it and it clips the scene to it. The
 * character therefore always sits in the middle of the rectangle, so shifting it means moving the
 * middle - and the rectangle has to grow for that.
 */
final class ViewportGeometry
{
	static final int DEFAULT_WIDTH = 512;

	private ViewportGeometry()
	{
	}

	/**
	 * x of the fixed viewport widget for a shift of {@code shift} pixels. A shift to the left grows
	 * to the left of the screen, which leaves the right edge alone; a shift to the right keeps the
	 * left edge in place and grows to the right, towards the HUD next to the game area.
	 */
	static int widgetX(int homeX, int shift)
	{
		return homeX + Math.min(0, 2 * shift);
	}

	/**
	 * Width the widget needs for its middle to land {@code shift} pixels off the normal middle. Both
	 * edges move away from the middle by {@code |shift|}.
	 */
	private static int wantedWidth(int shift)
	{
		return DEFAULT_WIDTH + 2 * Math.abs(shift);
	}

	/**
	 * Width the widget may actually use. Because the projection and the clip share the rectangle,
	 * keeping the scene out of the HUD on the right can only be done by giving up the shift: capping
	 * the width at the right edge of the game area re-centres the projection, so a shift to the
	 * right has no room left. A shift to the left grows outside the screen and is never capped.
	 */
	static int widgetWidth(int homeX, int shift, boolean mayLeaveGameArea)
	{
		final int wanted = wantedWidth(shift);
		if (mayLeaveGameArea)
		{
			return wanted;
		}

		return Math.min(wanted, homeX + DEFAULT_WIDTH - widgetX(homeX, shift));
	}
}

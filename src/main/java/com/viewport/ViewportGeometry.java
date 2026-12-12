package com.viewport;

/**
 * Fixed mode draws the scene in the {@code Toplevel.MAIN} widget, and the client puts the middle of
 * the scene at {@code widgetX + widgetWidth / 2}. Growing the widget therefore moves that middle, and
 * with it the player, sideways without rescaling anything.
 */
final class ViewportGeometry
{
	static final int DEFAULT_WIDTH = 512;

	private ViewportGeometry()
	{
	}

	/**
	 * x of the fixed viewport widget for a shift of {@code shift} pixels. A right shift keeps the
	 * left edge at 0 and grows to the right; a left shift grows to the left of the screen instead, so
	 * the scene keeps covering the whole 0..512 area and no unpainted strip appears.
	 */
	static int widgetX(int shift)
	{
		return Math.min(0, 2 * shift);
	}

	/**
	 * Width of the fixed viewport widget for a shift of {@code shift} pixels. Both edges move away
	 * from the middle by {@code |shift|}, so the middle lands exactly {@code shift} pixels off centre.
	 */
	static int widgetWidth(int shift)
	{
		return DEFAULT_WIDTH + 2 * Math.abs(shift);
	}
}

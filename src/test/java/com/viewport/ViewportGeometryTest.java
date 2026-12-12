package com.viewport;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ViewportGeometryTest
{
	/** x of the game area in the fixed-mode interface (Toplevel.MAIN). */
	private static final int HOME_X = 4;
	private static final int HOME_CENTRE = HOME_X + ViewportGeometry.DEFAULT_WIDTH / 2;
	private static final int GAME_AREA_RIGHT = HOME_X + ViewportGeometry.DEFAULT_WIDTH;

	@Test
	public void keepsTheDefaultViewportWithoutAShift()
	{
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 0));
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(0));
	}

	@Test
	public void movesTheCentreRightByGrowingIntoTheMinimap()
	{
		final int width = ViewportGeometry.widgetWidth(100);
		// The client centres the scene on the widget, so the widget has to grow for the player to move.
		assertEquals(HOME_CENTRE + 100, ViewportGeometry.widgetX(HOME_X, 100) + width / 2);
		// The left edge stays put, so the whole game area keeps showing the world; the right edge runs
		// into the minimap block, which the wider scene paints over.
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 100));
		assertEquals(GAME_AREA_RIGHT + 200, ViewportGeometry.widgetX(HOME_X, 100) + width);
	}

	@Test
	public void movesTheCentreLeftByGrowingOutsideTheScreen()
	{
		final int width = ViewportGeometry.widgetWidth(-100);
		assertEquals(HOME_CENTRE - 100, ViewportGeometry.widgetX(HOME_X, -100) + width / 2);
		// The extra width goes off screen on the left, so the right edge stays at the game area.
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, -100) + width);
	}

	@Test
	public void givesEveryShiftInRangeItsOwnCentre()
	{
		for (int shift = -250; shift <= 250; shift++)
		{
			final int width = ViewportGeometry.widgetWidth(shift);
			assertEquals(ViewportGeometry.DEFAULT_WIDTH + 2 * Math.abs(shift), width);
			assertEquals(HOME_CENTRE + shift, ViewportGeometry.widgetX(HOME_X, shift) + width / 2);
		}
	}
}

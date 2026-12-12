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
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(HOME_X, 0, true));
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(HOME_X, 0, false));
	}

	@Test
	public void movesTheCentreRightByGrowingIntoTheHud()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, 100, true);
		// The client centres the scene on the widget, so the widget has to grow for the player to move.
		assertEquals(HOME_CENTRE + 100, ViewportGeometry.widgetX(HOME_X, 100) + width / 2);
		// The left edge stays put, so the whole game area keeps showing the world.
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 100));
	}

	@Test
	public void movesTheCentreLeftByGrowingOutsideTheScreen()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, -100, true);
		assertEquals(HOME_CENTRE - 100, ViewportGeometry.widgetX(HOME_X, -100) + width / 2);
		// The extra width goes off screen on the left, so the right edge stays at the game area.
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, -100) + width);
	}

	@Test
	public void refusesToGrowIntoTheHudWhenTheMinimapHasToStay()
	{
		// Widening is the only way to shift, and the client clips the scene to that same rectangle, so a
		// right shift cannot be kept out of the minimap: the view stays the game's own view instead.
		final int width = ViewportGeometry.widgetWidth(HOME_X, 100, false);
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, width);
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 100));
		assertEquals(HOME_CENTRE, ViewportGeometry.widgetX(HOME_X, 100) + width / 2);
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, 100) + width);
	}

	@Test
	public void keepsShiftingLeftWhileTheMinimapHasToStay()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, -100, false);
		assertEquals(HOME_CENTRE - 100, ViewportGeometry.widgetX(HOME_X, -100) + width / 2);
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, -100) + width);
	}

	@Test
	public void neverGrowsIntoTheHudWithoutTheOverrule()
	{
		for (int shift = 0; shift <= 128; shift++)
		{
			assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(HOME_X, shift, false));
		}
	}
}

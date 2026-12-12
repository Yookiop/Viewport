package com.viewport;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ViewportGeometryTest
{
	/** x of the game area in the fixed-mode interface (Toplevel.MAIN). */
	private static final int HOME_X = 4;
	private static final int HOME_CENTRE = HOME_X + ViewportGeometry.DEFAULT_WIDTH / 2;
	private static final int GAME_AREA_RIGHT = HOME_X + ViewportGeometry.DEFAULT_WIDTH;

	/** The minimap block sits right next to the game area and is 249 wide. */
	private static final int BLOCK_WIDTH = 249;
	private static final int BLOCK_RIGHT = GAME_AREA_RIGHT + BLOCK_WIDTH;
	/** The orb strip with the compass above it: 61 wide, measured from the block's left edge. */
	private static final int HUD_WIDTH = 61;
	/** Where that strip starts once it is right-aligned in the block, next to the view. */
	private static final int HUD_LEFT = BLOCK_RIGHT - HUD_WIDTH;
	/** An unoverruled view is bounded by the game area itself. */
	private static final int UNLIMITED = Integer.MAX_VALUE;

	@Test
	public void keepsTheDefaultViewportWithoutAShift()
	{
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 0));
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(HOME_X, 0, GAME_AREA_RIGHT));
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, ViewportGeometry.widgetWidth(HOME_X, 0, UNLIMITED));
	}

	@Test
	public void movesTheCentreRightByGrowingIntoTheBlock()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, 100, UNLIMITED);
		// The client centres the scene on the widget, so the widget has to grow for the player to move.
		assertEquals(HOME_CENTRE + 100, ViewportGeometry.widgetX(HOME_X, 100) + width / 2);
		// The left edge stays put, so the whole game area keeps showing the world.
		assertEquals(HOME_X, ViewportGeometry.widgetX(HOME_X, 100));
	}

	@Test
	public void movesTheCentreLeftByGrowingOutsideTheScreen()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, -100, UNLIMITED);
		assertEquals(HOME_CENTRE - 100, ViewportGeometry.widgetX(HOME_X, -100) + width / 2);
		// The extra width goes off screen on the left, so the right edge stays at the game area.
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, -100) + width);
	}

	@Test
	public void refusesToGrowOutOfTheGameAreaWhenTheMinimapHasToStay()
	{
		// Widening is the only way to shift and the client clips the scene to that same rectangle, so a
		// right shift cannot be kept out of the block: the view stays the game's own view instead.
		final int width = ViewportGeometry.widgetWidth(HOME_X, 100, GAME_AREA_RIGHT);
		assertEquals(ViewportGeometry.DEFAULT_WIDTH, width);
		assertEquals(HOME_CENTRE, ViewportGeometry.widgetX(HOME_X, 100) + width / 2);
		assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, 100) + width);
	}

	@Test
	public void stopsAtTheOrbsThatAreKept()
	{
		// The orb strip needs 61 px next to the view, which leaves 188 px of widening: 94 per side.
		final int width = ViewportGeometry.widgetWidth(HOME_X, 200, HUD_LEFT);
		assertEquals(HUD_LEFT, ViewportGeometry.widgetX(HOME_X, 200) + width);
		assertEquals(HOME_CENTRE + 94, ViewportGeometry.widgetX(HOME_X, 200) + width / 2);
	}

	@Test
	public void keepsAShiftThatStillFitsNextToTheOrbs()
	{
		final int width = ViewportGeometry.widgetWidth(HOME_X, 60, HUD_LEFT);
		assertEquals(HOME_CENTRE + 60, ViewportGeometry.widgetX(HOME_X, 60) + width / 2);
		assertEquals(GAME_AREA_RIGHT + 120, ViewportGeometry.widgetX(HOME_X, 60) + width);
	}

	@Test
	public void keepsShiftingLeftWhateverHasToStay()
	{
		for (int limit : new int[]{GAME_AREA_RIGHT, HUD_LEFT})
		{
			final int width = ViewportGeometry.widgetWidth(HOME_X, -100, limit);
			assertEquals(HOME_CENTRE - 100, ViewportGeometry.widgetX(HOME_X, -100) + width / 2);
			assertEquals(GAME_AREA_RIGHT, ViewportGeometry.widgetX(HOME_X, -100) + width);
		}
	}

	@Test
	public void neverGrowsPastTheLimit()
	{
		for (int shift = 0; shift <= 200; shift++)
		{
			final int width = ViewportGeometry.widgetWidth(HOME_X, shift, GAME_AREA_RIGHT);
			assertEquals(ViewportGeometry.DEFAULT_WIDTH, width);
		}
	}
}

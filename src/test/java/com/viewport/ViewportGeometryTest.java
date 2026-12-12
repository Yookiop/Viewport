package com.viewport;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ViewportGeometryTest
{
	@Test
	public void keepsTheDefaultViewportWithoutAShift()
	{
		assertEquals(0, ViewportGeometry.widgetX(0));
		assertEquals(512, ViewportGeometry.widgetWidth(0));
	}

	@Test
	public void movesTheCentreRightWithoutLeavingTheSceneArea()
	{
		// The client puts the player at x + width / 2 of the scene widget.
		assertEquals(256 + 100, ViewportGeometry.widgetX(100) + ViewportGeometry.widgetWidth(100) / 2);
		// The left edge stays on the screen edge, so no unpainted strip appears.
		assertEquals(0, ViewportGeometry.widgetX(100));
	}

	@Test
	public void movesTheCentreLeftWithoutLeavingTheSceneArea()
	{
		assertEquals(256 - 100, ViewportGeometry.widgetX(-100) + ViewportGeometry.widgetWidth(-100) / 2);
		// The extra width goes off screen on the left instead, so the right edge stays at 512.
		assertEquals(512, ViewportGeometry.widgetX(-100) + ViewportGeometry.widgetWidth(-100));
	}
}

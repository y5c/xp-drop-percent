package io.github.y5c.xpdroppercent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import net.runelite.api.Experience;
import org.junit.Test;

public class LevelProgressTest
{
	@Test
	public void startsAtZeroAndNeverReachesOneHundred()
	{
		for (int level = 1; level < Experience.MAX_VIRT_LEVEL; level++)
		{
			assertEquals(0, LevelProgress.tenths(Experience.getXpForLevel(level), true));
			final int last = LevelProgress.tenths(Experience.getXpForLevel(level + 1) - 1, true);
			assertTrue("level " + level, last > 900 && last < 1000);
		}
	}

	@Test
	public void halfwayThroughALevel()
	{
		// Level 2 starts at 83 xp, level 3 at 174
		assertEquals(505, LevelProgress.tenths(83 + 46, true));
	}

	@Test
	public void noNextLevel()
	{
		final int ninetyNine = Experience.getXpForLevel(99);
		assertEquals(LevelProgress.NONE, LevelProgress.tenths(ninetyNine, false));
		assertEquals(0, LevelProgress.tenths(ninetyNine, true));
		assertEquals(999, LevelProgress.tenths(ninetyNine - 1, false));
		assertEquals(LevelProgress.NONE, LevelProgress.tenths(Experience.getXpForLevel(126), true));
		assertEquals(LevelProgress.NONE, LevelProgress.tenths(Experience.MAX_SKILL_XP, true));
	}

	@Test
	public void format()
	{
		assertEquals(" (63.4%)", LevelProgress.format(634));
		assertEquals(" (0.0%)", LevelProgress.format(0));
	}
}

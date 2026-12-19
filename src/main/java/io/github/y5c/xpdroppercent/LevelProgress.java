package io.github.y5c.xpdroppercent;

import net.runelite.api.Experience;

/** How far a skill is through its current level. */
final class LevelProgress
{
	static final int NONE = -1;

	private LevelProgress()
	{
	}

	/** Progress in tenths of a percent, rounded down (0 to 999), or {@link #NONE} when there is no next level. */
	static int tenths(int xp, boolean virtualLevels)
	{
		final int level = Experience.getLevelForXp(xp);
		if (level >= (virtualLevels ? Experience.MAX_VIRT_LEVEL : Experience.MAX_REAL_LEVEL))
		{
			return NONE;
		}

		final int start = Experience.getXpForLevel(level);
		final int end = Experience.getXpForLevel(level + 1);
		return (int) ((xp - start) * 1000L / (end - start));
	}

	static String format(int tenths)
	{
		return " (" + tenths / 10 + "." + tenths % 10 + "%)";
	}
}

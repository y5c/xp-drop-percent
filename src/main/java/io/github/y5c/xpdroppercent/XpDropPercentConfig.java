package io.github.y5c.xpdroppercent;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(XpDropPercentConfig.GROUP)
public interface XpDropPercentConfig extends Config
{
	String GROUP = "xp-drop-percent";

	@ConfigItem(
		keyName = "virtualLevels",
		name = "Virtual levels",
		description = "Past level 99, show progress towards virtual levels 100 to 126. When off, those skills show no percentage."
	)
	default boolean virtualLevels()
	{
		return true;
	}
}

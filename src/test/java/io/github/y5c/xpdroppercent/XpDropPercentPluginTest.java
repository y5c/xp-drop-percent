package io.github.y5c.xpdroppercent;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class XpDropPercentPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(XpDropPercentPlugin.class);
		RuneLite.main(args);
	}
}

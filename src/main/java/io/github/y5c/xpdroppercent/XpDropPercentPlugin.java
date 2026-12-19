package io.github.y5c.xpdroppercent;

import com.google.common.collect.ImmutableMap;
import com.google.inject.Provides;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.Skill;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "XP Drop Percent",
	description = "Adds your progress to the next level to each XP drop",
	tags = {"xp", "drop", "percent", "percentage", "experience", "level", "progress"}
)
public class XpDropPercentPlugin extends Plugin
{
	static final Map<Integer, Skill> SKILL_BY_ICON = ImmutableMap.<Integer, Skill>builder()
		.put(SpriteID.Staticons.ATTACK, Skill.ATTACK)
		.put(SpriteID.Staticons.STRENGTH, Skill.STRENGTH)
		.put(SpriteID.Staticons.DEFENCE, Skill.DEFENCE)
		.put(SpriteID.Staticons.RANGED, Skill.RANGED)
		.put(SpriteID.Staticons.PRAYER, Skill.PRAYER)
		.put(SpriteID.Staticons.MAGIC, Skill.MAGIC)
		.put(SpriteID.Staticons.HITPOINTS, Skill.HITPOINTS)
		.put(SpriteID.Staticons.AGILITY, Skill.AGILITY)
		.put(SpriteID.Staticons.HERBLORE, Skill.HERBLORE)
		.put(SpriteID.Staticons.THIEVING, Skill.THIEVING)
		.put(SpriteID.Staticons.CRAFTING, Skill.CRAFTING)
		.put(SpriteID.Staticons.FLETCHING, Skill.FLETCHING)
		.put(SpriteID.Staticons.MINING, Skill.MINING)
		.put(SpriteID.Staticons.SMITHING, Skill.SMITHING)
		.put(SpriteID.Staticons.FISHING, Skill.FISHING)
		.put(SpriteID.Staticons.COOKING, Skill.COOKING)
		.put(SpriteID.Staticons.FIREMAKING, Skill.FIREMAKING)
		.put(SpriteID.Staticons.WOODCUTTING, Skill.WOODCUTTING)
		.put(SpriteID.Staticons2.RUNECRAFT, Skill.RUNECRAFT)
		.put(SpriteID.Staticons2.SLAYER, Skill.SLAYER)
		.put(SpriteID.Staticons2.FARMING, Skill.FARMING)
		.put(SpriteID.Staticons2.HUNTER, Skill.HUNTER)
		.put(SpriteID.Staticons2.CONSTRUCTION, Skill.CONSTRUCTION)
		.put(SpriteID.Staticons2.SAILING, Skill.SAILING)
		.build();

	@Inject
	private Client client;

	@Inject
	private XpDropPercentConfig config;

	@Provides
	XpDropPercentConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(XpDropPercentConfig.class);
	}

	// Ahead of RuneLite's XP Drop plugin, which can remove the skill icons read here
	@Subscribe(priority = 1)
	public void onScriptPreFired(ScriptPreFired event)
	{
		if (event.getScriptId() != ScriptID.XPDROPS_SETDROPSIZE)
		{
			return;
		}

		// The arguments are still on the stacks: four ints, the first being the drop's component, and the drop's text,
		// which the script only uses to measure the drop's width
		final Object[] objectStack = client.getObjectStack();
		final int textArgument = client.getObjectStackSize() - 1;
		final Widget drop = client.getWidget(client.getIntStack()[client.getIntStackSize() - 4]);
		final Widget[] children = drop == null ? null : drop.getChildren();
		if (children == null || children.length == 0 || children[0] == null)
		{
			return;
		}

		final String text = (String) objectStack[textArgument];
		// The script also runs when the game redraws drops already on screen, with the text they have now
		if (text == null || text.isEmpty() || text.endsWith("%)"))
		{
			return;
		}

		final int progress = highestProgress(children);
		if (progress == LevelProgress.NONE)
		{
			return;
		}

		final String withPercent = text + LevelProgress.format(progress);
		children[0].setText(withPercent);
		objectStack[textArgument] = withPercent;
	}

	private int highestProgress(Widget[] children)
	{
		int highest = LevelProgress.NONE;
		// Child 0 is the text, the others are skill icons
		for (int i = 1; i < children.length; i++)
		{
			final Skill skill = children[i] == null ? null : SKILL_BY_ICON.get(children[i].getSpriteId());
			if (skill != null)
			{
				highest = Math.max(highest, LevelProgress.tenths(client.getSkillExperience(skill), config.virtualLevels()));
			}
		}
		return highest;
	}
}

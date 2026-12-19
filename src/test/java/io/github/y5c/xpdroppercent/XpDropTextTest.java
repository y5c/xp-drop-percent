package io.github.y5c.xpdroppercent;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.google.inject.Guice;
import com.google.inject.testing.fieldbinder.Bind;
import com.google.inject.testing.fieldbinder.BoundFieldModule;
import java.util.EnumSet;
import net.runelite.api.Client;
import net.runelite.api.ScriptID;
import net.runelite.api.Skill;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.widgets.Widget;
import org.junit.Before;
import org.junit.Test;

public class XpDropTextTest
{
	private static final int DROP = 1234;

	@Bind
	private final Client client = mock(Client.class);
	@Bind
	private final XpDropPercentConfig config = mock(XpDropPercentConfig.class);

	private final Widget text = mock(Widget.class);
	private final Object[] objects = {"below", null, "above"};
	private XpDropPercentPlugin plugin;

	@Before
	public void setUp()
	{
		plugin = new XpDropPercentPlugin();
		Guice.createInjector(BoundFieldModule.of(this)).injectMembers(plugin);
		when(config.virtualLevels()).thenReturn(true);
		when(client.getIntStack()).thenReturn(new int[]{7, DROP, 16, 494, 494, 0});
		when(client.getIntStackSize()).thenReturn(5);
		when(client.getObjectStack()).thenReturn(objects);
		when(client.getObjectStackSize()).thenReturn(2);
	}

	private String run(String shown, Integer... icons)
	{
		final Widget[] children = new Widget[icons.length + 1];
		children[0] = text;
		for (int i = 0; i < icons.length; i++)
		{
			if (icons[i] != null)
			{
				children[i + 1] = mock(Widget.class);
				when(children[i + 1].getSpriteId()).thenReturn(icons[i]);
			}
		}
		final Widget drop = mock(Widget.class);
		when(drop.getChildren()).thenReturn(children);
		when(client.getWidget(DROP)).thenReturn(drop);
		objects[1] = shown;
		plugin.onScriptPreFired(new ScriptPreFired(ScriptID.XPDROPS_SETDROPSIZE));
		assertEquals("below", objects[0]);
		assertEquals("above", objects[2]);
		return (String) objects[1];
	}

	@Test
	public void textAndMeasuredWidthBothGetThePercentage()
	{
		when(client.getSkillExperience(Skill.SLAYER)).thenReturn(129);
		assertEquals("46 (50.5%)", run("46", SpriteID.Staticons2.SLAYER));
		verify(text).setText("46 (50.5%)");
	}

	@Test
	public void severalSkillsShowTheHighest()
	{
		when(client.getSkillExperience(Skill.ATTACK)).thenReturn(83);
		when(client.getSkillExperience(Skill.HITPOINTS)).thenReturn(129);
		assertEquals("60 (50.5%)", run("60", SpriteID.Staticons.ATTACK, SpriteID.Staticons.HITPOINTS, null));
	}

	@Test
	public void aRedrawnDropIsNotMarkedTwice()
	{
		when(client.getSkillExperience(Skill.SLAYER)).thenReturn(140);
		assertEquals("46 (50.5%)", run("46 (50.5%)", SpriteID.Staticons2.SLAYER));
		assertEquals("", run("", SpriteID.Staticons2.SLAYER));
		verify(text, never()).setText(anyString());
	}

	@Test
	public void noNextLevelOrNoIconLeavesTheDropAlone()
	{
		when(client.getSkillExperience(Skill.SLAYER)).thenReturn(200_000_000);
		assertEquals("46", run("46", SpriteID.Staticons2.SLAYER));
		assertEquals("46", run("46"));
		when(config.virtualLevels()).thenReturn(false);
		when(client.getSkillExperience(Skill.SLAYER)).thenReturn(13_100_000);
		assertEquals("46", run("46", SpriteID.Staticons2.SLAYER));
		verify(text, never()).setText(anyString());
	}

	@Test
	public void everySkillHasAnIcon()
	{
		assertEquals(EnumSet.allOf(Skill.class), EnumSet.copyOf(XpDropPercentPlugin.SKILL_BY_ICON.values()));
	}
}

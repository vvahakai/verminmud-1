package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.vermin.driver.AbstractPropertyProvider;
import org.vermin.mudlib.ActiveSpellEffect;
import org.vermin.mudlib.DefaultLivingImpl;
import org.vermin.mudlib.DefaultPartyImpl;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.LivingProperty;
import org.vermin.mudlib.MObject;
import org.vermin.mudlib.Modifier;
import org.vermin.mudlib.ModifierTypes;
import org.vermin.mudlib.Party;
import org.vermin.mudlib.Stat;
import org.vermin.mudlib.Tick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class EffectsCommandTest {

	@Test
	public void listsTimedAndUnknownEffectsAndOmitsExpiredEffects() {
		TestLiving actor = new TestLiving("Aenarion");
		actor.addModifier(new TestEffect("Haste", "HST", Tick.BATTLE, 3));
		actor.addModifier(new TestEffect("Bless", "BLS", null, -1));
		TestEffect expired = new TestEffect("Light", "LGT", Tick.REGEN, 5);
		expired.active = false;
		actor.addModifier(expired);

		new EffectsCommand().action(actor, "effects");

		String output = actor.notices.get(0);
		assertTrue(output.contains("Bless (BLS): for now"));
		assertTrue(output.contains("Haste (HST): 3 battle rounds (~12s)"));
		assertTrue(!output.contains("Light"));
	}

	@Test
	public void reportsWhenThereAreNoEffects() {
		TestLiving actor = new TestLiving("Aenarion");

		new EffectsCommand().action(actor, "effects");

		assertEquals("You have no active spell effects.", actor.notices.get(0));
	}

	@Test
	public void partyEffectsShowJoinOrderAndAggregateDuplicateEffects() {
		TestLiving first = new TestLiving("Aenarion");
		TestLiving second = new TestLiving("Brenna");
		Party party = new DefaultPartyImpl("test");
		party.addMember(first);
		party.addMember(second);
		first.addModifier(new TestEffect("Haste", "HST", Tick.BATTLE, 3));
		first.addModifier(new TestEffect("Haste", "HST", Tick.BATTLE, 5));
		second.addModifier(new TestEffect("Haste", "HST", null, -1));
		second.addModifier(new TestEffect("Light", "LGT", Tick.REGEN, 2));

		new PartyCommand().action(first, "party effects");

		String output = first.notices.get(0);
		assertTrue(output.contains("HST"));
		assertTrue(output.contains("HST=Haste"));
		assertTrue(output.contains("LGT"));
		assertTrue(output.contains("Aenarion"));
		assertTrue(output.contains("Brenna"));
		assertTrue(output.contains("5B"));
		assertTrue(output.contains("2R"));
		assertTrue(output.contains("X"));
		assertTrue(output.contains("-"));
		assertTrue(output.indexOf("Aenarion") < output.indexOf("Brenna"));
	}

	@Test
	public void tracksEffectsProvidedByLivingProperties() {
		TestLiving actor = new TestLiving("Aenarion");
		TestPropertyEffect effect = new TestPropertyEffect();

		actor.addProvider(effect);

		assertEquals(1, actor.getActiveSpellEffects().size());
		assertEquals("Hover", actor.getActiveSpellEffects().get(0).getEffectName());
	}

	private static class TestLiving extends DefaultLivingImpl {
		private final List<String> notices = new ArrayList<String>();

		TestLiving(String name) {
			setName(name);
		}

		@Override
		public void notice(String message) {
			notices.add(message);
		}
	}

	private static class TestEffect implements Modifier, ActiveSpellEffect {
		private final String name;
		private final String abbreviation;
		private final Tick queue;
		private final int ticks;
		private boolean active = true;

		TestEffect(String name, String abbreviation, Tick queue, int ticks) {
			this.name = name;
			this.abbreviation = abbreviation;
			this.queue = queue;
			this.ticks = ticks;
		}

		public String getEffectName() { return name; }
		public String getEffectAbbreviation() { return abbreviation; }
		public Tick getDurationQueue() { return queue; }
		public int getRemainingTicks() { return ticks; }
		public boolean isActive() { return active; }
		public int modify(MObject target) { return 0; }
		public String getDescription() { return null; }
		public Object[] getArguments() { return new Object[] { Stat.PHYS_STR }; }
		public ModifierTypes getType() { return ModifierTypes.STAT; }
		public void deActivate() { active = false; }
	}

	private static class TestPropertyEffect extends AbstractPropertyProvider<LivingProperty>
			implements ActiveSpellEffect {
		public boolean provides(LivingProperty property) {
			return property == LivingProperty.HOVER;
		}

		public String getEffectName() { return "Hover"; }
		public String getEffectAbbreviation() { return "HOV"; }
		public Tick getDurationQueue() { return Tick.REGEN; }
		public int getRemainingTicks() { return 1; }
		public boolean isActive() { return true; }
	}
}

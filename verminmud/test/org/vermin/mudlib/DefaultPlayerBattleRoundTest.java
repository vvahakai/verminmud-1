package org.vermin.mudlib;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.vermin.mudlib.behaviour.BehaviourAdapter;
import org.vermin.driver.Queue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DefaultPlayerBattleRoundTest {

	@Test
	public void showRoundsDisplaysMarkerAtRoundStart() {
		TestPlayer player = new TestPlayer();
		player.setPreference("showrounds", "on");
		player.onBattleTick(player);

		assertEquals(1, player.messages.size());
		assertTrue(player.messages.get(0).contains("NEW ROUND"));
		assertEquals(1, player.behaviourTicks);
	}

	@Test
	public void roundStatusFollowsAllCombatMessages() {
		List<String> events = new ArrayList<>();
		TestPlayer first = new TestPlayer("first", events);
		TestPlayer second = new TestPlayer("second", events);
		first.setPreference("showrounds", "on");
		second.setPreference("showrounds", "on");
		first.setHp(40);
		first.setMaxHp(100);
		first.setSp(12);
		first.setMaxSp(30);
		second.setHp(100);
		second.setMaxHp(100);
		second.setSp(30);
		second.setMaxSp(30);
		first.setMentalConstitution(10);
		first.setPhysicalDexterity(10);
		second.setMentalConstitution(10);
		second.setPhysicalDexterity(10);

		TestRoom room = new TestRoom();
		room.addForTest(first);
		room.addForTest(second);
		room.tick(Tick.BATTLE);

		int firstCombat = events.indexOf("first:combat");
		int secondCombat = events.indexOf("second:combat");
		int firstStatus = events.indexOf("first:Hp: 40/100, Sp: 12/30");
		int secondStatus = events.indexOf("second:Hp: 100/100, Sp: 30/30");

		assertTrue(firstCombat >= 0);
		assertTrue(secondCombat >= 0);
		assertTrue(firstStatus > firstCombat && firstStatus > secondCombat);
		assertTrue(secondStatus > firstCombat && secondStatus > secondCombat);
	}

	@Test
	public void disabledShowRoundsStillRunsBattleBehaviours() {
		TestPlayer player = new TestPlayer();
		player.setPreference("showrounds", "off");
		player.onBattleTick(player);

		assertTrue(player.messages.isEmpty());
		assertEquals(1, player.behaviourTicks);
	}

	private static class TestPlayer extends DefaultPlayerImpl {
		private final List<String> messages = new ArrayList<>();
		private final String name;
		private final List<String> events;
		private int behaviourTicks;

		private TestPlayer() {
			this("player", null);
		}

		private TestPlayer(String name, List<String> events) {
			this.name = name;
			this.events = events;
			addBehaviour(new BehaviourAdapter() {
				@Override
				public void onBattleTick(Living who) {
					behaviourTicks++;
				}
			});
		}

		@Override
		public boolean inBattle() {
			return true;
		}

		@Override
		public void notice(String message) {
			messages.add(message);
			if(events != null) {
				events.add(name + ":" + message);
			}
		}

		@Override
		public boolean tick(Queue queue) {
			setHp(name.equals("first") ? 40 : 100);
			setSp(name.equals("first") ? 12 : 30);
			notice("combat");
			return true;
		}

		private void setPreference(String name, String value) {
			preferences.put(name, value);
		}
	}

	private static class TestRoom extends DefaultRoomImpl {
		private void addForTest(Living living) {
			this.living.add(living);
			living.setParent(this);
		}
	}
}

package org.vermin.world.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.junit.Test;
import org.vermin.mudlib.DefaultItemImpl;
import org.vermin.mudlib.DefaultLivingImpl;
import org.vermin.mudlib.DefaultRoomImpl;
import org.vermin.mudlib.DefaultWieldableImpl;
import org.vermin.mudlib.Item;
import org.vermin.mudlib.Room;
import org.vermin.mudlib.Types;
import org.vermin.mudlib.Wearable;
import org.vermin.mudlib.Wieldable;

import static org.junit.Assert.assertEquals;

public class EqNumberCommandTest {

	@Test
	public void listsInventoryAndEquippedMatchesInLookupOrder() {
		TestLiving living = new TestLiving();
		living.add(item("gauntlet", "first gauntlet"));
		living.wieldedItems = new Wieldable[] { wieldable("gauntlet", "second gauntlet") };

		new EqNumberCommand().run(living, command("eqnumber", "gauntlet"));

		assertEquals("Inventory and equipment:\n"
				+ "gauntlet 1: first gauntlet (inventory)\n"
				+ "gauntlet 2: second gauntlet (wielded)",
				living.notices.get(0));
	}

	@Test
	public void listsGroundMatchesOnlyWhenNoInventoryOrEquipmentMatchExists() {
		TestLiving living = new TestLiving();
		DefaultRoomImpl room = new DefaultRoomImpl();
		room.add(item("gauntlet", "first ground gauntlet"));
		room.add(item("gauntlet", "second ground gauntlet"));
		living.room = room;
		Item first = (Item) room.findByNameAndType("gauntlet", 1, Types.ITEM);
		Item second = (Item) room.findByNameAndType("gauntlet", 2, Types.ITEM);

		new EqNumberCommand().run(living, command("eqnumber", "gauntlet"));

		assertEquals("On the ground:\n"
				+ "gauntlet 1: " + first.getDescription() + " (on the ground)\n"
				+ "gauntlet 2: " + second.getDescription() + " (on the ground)",
				living.notices.get(0));
	}

	private static DefaultItemImpl item(String name, String description) {
		DefaultItemImpl item = new DefaultItemImpl();
		item.setName(name);
		item.setDescription(description);
		return item;
	}

	private static Wieldable wieldable(String name, String description) {
		DefaultWieldableImpl item = new DefaultWieldableImpl();
		item.setName(name);
		item.setDescription(description);
		return item;
	}

	private static Vector<String> command(String... parts) {
		Vector<String> params = new Vector<String>();
		for(String part : parts)
			params.add(part);
		return params;
	}

	private static class TestLiving extends DefaultLivingImpl {
		private final List<String> notices = new ArrayList<String>();
		private Wieldable[] wieldedItems = new Wieldable[0];
		private Wearable[] wornItems = new Wearable[0];
		private Room room;

		@Override
		public Wieldable[] getWieldedItems(boolean naturals) {
			return wieldedItems;
		}

		@Override
		public Wearable[] getWornItems() {
			return wornItems;
		}

		@Override
		public Room getRoom() {
			return room;
		}

		@Override
		public void notice(String message) {
			notices.add(message);
		}
	}
}

package org.vermin.mudlib;

import org.junit.Test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class IndexedItemLookupTest {

	@Test
	public void livingResolvesNumberedHandlesAcrossInventory() {
		TestLiving living = new TestLiving();
		DefaultItemImpl first = item("gauntlet", "first gauntlet");
		DefaultItemImpl second = item("gauntlet", "second gauntlet");
		living.add(first);
		living.add(second);

		assertSame(second, living.findByNameAndType("gauntlet 2", Types.ITEM));
	}

	@Test
	public void repeatedWornSlotsDoNotCreateDuplicateItemNumbers() {
		TestLiving living = new TestLiving();
		FactoryArmour gauntlet = new FactoryArmour();
		gauntlet.setName("gauntlet");
		gauntlet.setDescription("a pair of gauntlets");
		living.wornItems = new Wearable[] { gauntlet, gauntlet };

		assertSame(gauntlet, living.findByNameAndType("gauntlet 1", Types.ITEM));
		assertNull(living.findByNameAndType("gauntlet 2", Types.ITEM));
	}

	@Test
	public void containerResolvesNumberedHandlesByNameAndAlias() {
		ContainerItem container = new ContainerItem();
		DefaultItemImpl first = item("gauntlet", "first gauntlet");
		DefaultItemImpl second = item("gauntlet", "second gauntlet");
		container.add(first);
		container.add(second);

		assertSame(second, container.findByNameAndType("gauntlet 2", Types.ITEM));
		assertSame(second, container.findByName("gauntlet 2"));
	}

	@Test
	public void numberedHandleCanUnwieldTheSelectedWeapon() {
		TestPlayer player = new TestPlayer();
		player.add(item("gauntlet", "first gauntlet"));
		DefaultWieldableImpl second = new DefaultWieldableImpl();
		second.setName("gauntlet");
		second.setDescription("second gauntlet");
		player.wielded[0] = second;

		assertTrue(player.unwieldHandle("gauntlet 2"));
		assertNull(player.wielded[0]);
		assertSame(second, player.findByNameAndType("gauntlet 2", Types.ITEM));
	}

	@Test
	public void numberedHandleCanUnwearTheSelectedArmour() {
		TestPlayer player = new TestPlayer();
		player.add(item("gauntlet", "first gauntlet"));
		FactoryArmour second = new FactoryArmour();
		second.setName("gauntlet");
		second.setDescription("second gauntlet");
		player.worn[0] = second;
		player.worn[1] = second;

		assertTrue(player.unwearHandle("gauntlet 2"));
		assertNull(player.worn[0]);
		assertNull(player.worn[1]);
		assertSame(second, player.findByNameAndType("gauntlet 2", Types.ITEM));
	}

	private static DefaultItemImpl item(String name, String description) {
		DefaultItemImpl item = new DefaultItemImpl();
		item.setName(name);
		item.setDescription(description);
		return item;
	}

	private static class TestLiving extends DefaultLivingImpl {
		private Wieldable[] wieldedItems = new Wieldable[0];
		private Wearable[] wornItems = new Wearable[0];

		@Override
		public Wieldable[] getWieldedItems(boolean naturals) {
			return wieldedItems;
		}

		@Override
		public Wearable[] getWornItems() {
			return wornItems;
		}
	}

	private static class TestPlayer extends DefaultPlayerImpl {
		private final DefaultRoomImpl room = new DefaultRoomImpl() {
			@Override
			public void unwield(Living who, Item item) {}
		};

		TestPlayer() {
			wielded = new Wieldable[1];
			worn = new Wearable[2];
		}

		@Override
		public Wieldable[] getWieldedItems(boolean naturals) {
			return super.getWieldedItems(naturals);
		}

		@Override
		public Wearable[] getWornItems() {
			return super.getWornItems();
		}

		@Override
		public Room getRoom() {
			return room;
		}

		boolean unwieldHandle(String handle) {
			return super.unwield(handle);
		}

		boolean unwearHandle(String handle) {
			return super.unwear(handle);
		}
	}
}

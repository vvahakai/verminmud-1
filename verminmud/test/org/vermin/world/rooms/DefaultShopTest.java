package org.vermin.world.rooms;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.junit.Test;
import org.vermin.mudlib.DefaultWieldableImpl;
import org.vermin.mudlib.DummyLiving;
import org.vermin.mudlib.FactoryArmour;
import org.vermin.mudlib.Item;
import org.vermin.mudlib.MObject;
import org.vermin.mudlib.Types;
import org.vermin.mudlib.Wearable;
import org.vermin.mudlib.Wieldable;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DefaultShopTest {

	@Test
	public void reportsWhenArmourShopDoesNotBuyWeapon() {
		assertRejectedByShop(DefaultShop.ARMOUR, new DefaultWieldableImpl(), "weapon");
	}

	@Test
	public void reportsWhenWeaponShopDoesNotBuyArmour() {
		assertRejectedByShop(DefaultShop.WEAPON, new FactoryArmour(), "armour");
	}

	private void assertRejectedByShop(int shopType, Item item, String itemName) {
		DefaultShop shop = new TestShop(shopType);
		RecordingPlayer player = new RecordingPlayer(item);
		Vector<String> command = new Vector<String>();
		command.add("sell");
		command.add(itemName);

		assertTrue(shop.action(player, command));
		assertEquals(1, player.notices.size());
		assertEquals("This shop doesn't buy that.", player.notices.get(0));
		assertFalse(player.removedItems.contains(item));
	}

	private static class TestShop extends DefaultShop {
		TestShop(int shopType) {
			this.shopType = new int[] { shopType };
		}
	}

	private static class RecordingPlayer extends DummyLiving {
		private final Item item;
		private final List<String> notices = new ArrayList<String>();
		private final List<MObject> removedItems = new ArrayList<MObject>();

		RecordingPlayer(Item item) {
			this.item = item;
		}

		@Override
		public MObject findByNameAndType(String name, Types type) {
			return item;
		}

		@Override
		public Wieldable[] getWieldedItems(boolean naturals) {
			return new Wieldable[0];
		}

		@Override
		public Wearable[] getWornItems() {
			return new Wearable[0];
		}

		@Override
		public void notice(String text) {
			notices.add(text);
		}

		@Override
		public void remove(MObject item) {
			removedItems.add(item);
		}
	}
}

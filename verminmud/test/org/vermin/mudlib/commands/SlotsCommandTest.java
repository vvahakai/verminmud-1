package org.vermin.mudlib.commands;

import org.junit.Test;
import org.vermin.mudlib.DefaultWearableImpl;
import org.vermin.mudlib.Slot;
import org.vermin.mudlib.Wearable;

import static org.junit.Assert.assertEquals;

public class SlotsCommandTest {

	@Test
	public void listsFreeAndOccupiedEquipmentSlots() {
		Slot[] slots = {
				new Slot(Slot.HEAD, "head"),
				new Slot(Slot.NECK, "neck")
		};
		Wearable[] worn = {new TestWearable("iron helm"), null};

		assertEquals("Your equipment slots:\nhead: iron helm\nneck: free\n",
				SlotsCommand.formatSlots(slots, worn));
	}

	@Test
	public void reportsWhenRaceHasNoEquipmentSlots() {
		assertEquals("You have no equipment slots.",
				SlotsCommand.formatSlots(new Slot[0], new Wearable[0]));
	}

	private static class TestWearable extends DefaultWearableImpl {
		private TestWearable(String description) {
			setDescription(description);
		}
	}
}

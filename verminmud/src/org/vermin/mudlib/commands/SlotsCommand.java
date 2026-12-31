package org.vermin.mudlib.commands;

import org.vermin.mudlib.Living;
import org.vermin.mudlib.Race;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.Slot;
import org.vermin.mudlib.Wearable;

public class SlotsCommand extends RegexCommand {

	public String[] getDispatchConfiguration() {
		return new String[] {
				"slots => slots(actor)"
		};
	}

	public void slots(Living actor) {
		Race race = actor.getRace();
		actor.notice(formatSlots(race.getSlots(), actor.getWornItems()));
	}

	static String formatSlots(Slot[] slots, Wearable[] worn) {
		if(slots.length == 0) {
			return "You have no equipment slots.";
		}

		StringBuilder output = new StringBuilder("Your equipment slots:\n");
		for(int i = 0; i < slots.length; i++) {
			Slot slot = slots[i];
			String slotName = slot.name == null || slot.name.isEmpty()
					? slot.type : slot.name;
			output.append(slotName).append(": ");

			Wearable item = i < worn.length ? worn[i] : null;
			if(item == null) {
				output.append("free");
			} else {
				output.append(item.getDescription());
			}
			output.append('\n');
		}
		return output.toString();
	}
}

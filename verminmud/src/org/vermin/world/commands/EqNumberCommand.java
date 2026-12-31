package org.vermin.world.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import org.vermin.mudlib.Container;
import org.vermin.mudlib.Item;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.MObject;
import org.vermin.mudlib.Room;
import org.vermin.mudlib.TokenizedCommand;
import org.vermin.mudlib.Types;
import org.vermin.mudlib.Wearable;
import org.vermin.mudlib.Wieldable;

public class EqNumberCommand extends TokenizedCommand {

	@Override
	public void run(Living who, Vector params) {
		if(params.size() < 2) {
			who.notice("Syntax: eqnumber <handle>");
			return;
		}

		StringBuilder handleBuilder = new StringBuilder();
		for(int i=1; i<params.size(); i++) {
			if(i > 1)
				handleBuilder.append(' ');
			handleBuilder.append(params.get(i));
		}
		String handle = handleBuilder.toString().trim();
		if(handle.isEmpty()) {
			who.notice("Syntax: eqnumber <handle>");
			return;
		}

		List<Item> items = findMatches(who, handle);
		boolean onGround = items.isEmpty();
		if(onGround) {
			Room room = who.getRoom();
			if(room != null)
				items = findMatches(room, handle);
		}

		if(items.isEmpty()) {
			who.notice("You don't find any "+handle+" in your inventory, equipment, or on the ground.");
			return;
		}

		StringBuilder result = new StringBuilder(onGround ? "On the ground:" : "Inventory and equipment:");
		for(int i=0; i<items.size(); i++) {
			Item item = items.get(i);
			result.append('\n')
					.append(handle).append(' ').append(i + 1).append(": ")
					.append(item.getDescription()).append(" (")
					.append(onGround ? "on the ground" : itemLocation(who, item))
					.append(')');
		}
		who.notice(result.toString());
	}

	private List<Item> findMatches(Container container, String handle) {
		List<Item> matches = new ArrayList<Item>();
		for(int index=1; ; index++) {
			MObject item = container.findByNameAndType(handle, index, Types.ITEM);
			if(item == null)
				return matches;
			matches.add((Item) item);
		}
	}

	private String itemLocation(Living who, Item item) {
		Wieldable[] wielded = who.getWieldedItems(false);
		if(wielded != null) {
			for(Wieldable weapon : wielded) {
				if(weapon == item)
					return "wielded";
			}
		}

		Wearable[] worn = who.getWornItems();
		if(worn != null) {
			for(Wearable armour : worn) {
				if(armour == item)
					return "worn";
			}
		}
		return "inventory";
	}
}

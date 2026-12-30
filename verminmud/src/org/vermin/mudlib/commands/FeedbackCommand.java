package org.vermin.mudlib.commands;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import org.vermin.mudlib.Area;
import org.vermin.mudlib.Item;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.MObject;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.Room;
import org.vermin.mudlib.Types;
import org.vermin.mudlib.World;

abstract class FeedbackCommand extends RegexCommand {

	protected abstract String commandWord();
	protected abstract String reportType();
	protected abstract String storageDirectory();
	protected abstract String filePrefix();

	public String[] getDispatchConfiguration() {
		return new String[] {
			commandWord() + "(?: (.*))? => submit(actor, 1)"
		};
	}

	public void usage(Living who) {
		who.notice("Usage: " + commandWord() + " <description>\n"
				+ "       " + commandWord()
				+ " [target <creature>] [item <item name>] -- <description>");
	}

	public void submit(Living actor, String input) {
		ReportDetails details;
		try {
			details = parseReport(input);
		} catch(IllegalArgumentException e) {
			actor.notice(e.getMessage());
			usage(actor);
			return;
		}

		Room room = actor.getRoom();
		if(room == null) {
			actor.notice("You must be in a room to submit a " + reportType() + ".");
			return;
		}

		String targetName = null;
		if(details.targetName != null) {
			MObject target = room.findByNameAndType(details.targetName, Types.LIVING);
			if(!(target instanceof Living)) {
				actor.notice("You can't find '" + details.targetName + "' in this room.");
				return;
			}
			targetName = target.getName();
		}

		String itemName = null;
		String itemLocation = null;
		if(details.itemName != null) {
			MObject item = actor.findByNameAndType(details.itemName, Types.ITEM);
			if(item != null) {
				itemLocation = "inventory";
			} else {
				item = room.findByNameAndType(details.itemName, Types.ITEM);
				if(item != null) {
					itemLocation = "room";
				}
			}
			if(!(item instanceof Item)) {
				actor.notice("You can't find '" + details.itemName
						+ "' in your inventory or in this room.");
				return;
			}
			itemName = item.getName();
		}

		try {
			Path savedReport = FeedbackStore.save(Paths.get(storageDirectory()),
					filePrefix(), reportType(), actor.getName(), roomDisplayName(room), room.getId(),
					targetName, itemName, itemLocation, details.description);
			String reportId = savedReport.getFileName().toString();
			World.log(reportType() + " " + reportId + " submitted by " + actor.getName());
			actor.notice("Thank you. Your " + reportType() + " has been saved ("
					+ reportId + ").");
		} catch(IOException e) {
			World.log("Unable to save " + reportType() + " from " + actor.getName()
					+ ": " + e.getMessage());
			World.exception(e);
			actor.notice("Your " + reportType() + " could not be saved. Please contact a Wizard.");
		}
	}

	static String roomDisplayName(Room room) {
		String description = nonBlank(room.getDescription());
		if(description != null) {
			return description;
		}

		Area area = room.getArea();
		String areaName = area == null ? null : nonBlank(area.getName());
		if(areaName != null) {
			return areaName;
		}

		String name = nonBlank(room.getName());
		if(name != null) {
			return name;
		}

		String id = nonBlank(room.getId());
		return id == null ? "Unnamed room" : id;
	}

	private static String nonBlank(String value) {
		return value == null || value.trim().isEmpty() ? null : value.trim();
	}

	static ReportDetails parseReport(String input) {
		if(input == null || input.trim().isEmpty()) {
			throw new IllegalArgumentException("Please include a description.");
		}

		String rawInput = input.trim();
		String context = "";
		String description = rawInput;
		int separator = rawInput.indexOf("--");
		if(separator >= 0) {
			String possibleContext = rawInput.substring(0, separator).trim();
			String normalizedContext = possibleContext.toLowerCase(Locale.ROOT);
			if(possibleContext.isEmpty()
					|| normalizedContext.startsWith("target ")
					|| normalizedContext.startsWith("item ")) {
				context = possibleContext;
				description = rawInput.substring(separator + 2).trim();
			}
		}

		if(description.isEmpty()) {
			throw new IllegalArgumentException("Please include a description.");
		}

		String targetName = null;
		String itemName = null;
		if(!context.isEmpty()) {
			String normalizedContext = context.toLowerCase(Locale.ROOT);
			if(normalizedContext.startsWith("target ")) {
				String targetAndItem = context.substring("target ".length()).trim();
				int itemMarker = targetAndItem.toLowerCase(Locale.ROOT).indexOf(" item ");
				if(itemMarker >= 0) {
					targetName = targetAndItem.substring(0, itemMarker).trim();
					itemName = targetAndItem.substring(itemMarker + " item ".length()).trim();
				} else {
					targetName = targetAndItem;
				}
			} else if(normalizedContext.startsWith("item ")) {
				itemName = context.substring("item ".length()).trim();
			} else {
				throw new IllegalArgumentException("Context must start with 'target' or 'item'.");
			}

			if(targetName != null && targetName.isEmpty()) {
				throw new IllegalArgumentException("Please specify a target.");
			}
			if(itemName != null && itemName.isEmpty()) {
				throw new IllegalArgumentException("Please specify an item.");
			}
		}

		return new ReportDetails(targetName, itemName, description);
	}

	static final class ReportDetails {
		final String targetName;
		final String itemName;
		final String description;

		ReportDetails(String targetName, String itemName, String description) {
			this.targetName = targetName;
			this.itemName = itemName;
			this.description = description;
		}
	}
}

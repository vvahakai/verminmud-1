package org.vermin.mudlib.commands;

import org.vermin.mudlib.Area;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.Room;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.outworld.OutworldLoader;
import org.vermin.mudlib.outworld.OutworldRoom;
import org.vermin.world.rooms.CityRoom;

public class WhereAmICommand extends RegexCommand {

	public String[] getDispatchConfiguration() {
		return new String[] {
				"whereami => whereami(actor)"
		};
	}

	public void whereami(Living actor) {
		actor.notice(locationDescription(actor.getRoom()));
	}

	static String locationDescription(Room room) {
		Area area = room.getArea();
		String areaName = area == null ? null : area.getName();
		if(areaName == null || areaName.isEmpty()) {
			areaName = room.getDescription();
		}
		if(areaName == null || areaName.isEmpty()) {
			areaName = room.getId();
		}

		StringBuilder description = new StringBuilder("You are in ")
				.append(areaName).append('.');
		if(room instanceof OutworldRoom || room instanceof CityRoom) {
			int[] coordinates = OutworldLoader.parsePosition(room.getId());
			description.append("\nCoordinates: ")
					.append(coordinates[0]).append(", ").append(coordinates[1]);
			if(coordinates[2] != 0) {
				description.append(", layer ").append(coordinates[2]);
			}
		}
		return description.toString();
	}
}

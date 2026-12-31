package org.vermin.mudlib.commands;

import java.awt.Point;
import java.util.List;

import org.vermin.mudlib.Exit;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.outworld.OutworldLoader;
import org.vermin.mudlib.outworld.OutworldRoom;
import org.vermin.mudlib.outworld.RoadNetwork;

public class TravelCommand extends RegexCommand {

	public String[] getDispatchConfiguration() {
		return new String[] {
				"travel => travel(actor)",
				"travel (.+) => travel(actor, 1)"
		};
	}

	public void travel(Living actor) {
		actor.notice("Usage: travel <direction>.");
	}

	public void travel(Living actor, String requestedDirection) {
		String direction = RoadNetwork.normalizeDirection(requestedDirection);
		if(direction == null) {
			actor.notice("Usage: travel <direction>.");
			return;
		}
		if(!(actor.getRoom() instanceof OutworldRoom)) {
			actor.notice("You can only travel along roads in the outerworld.");
			return;
		}

		OutworldRoom start = (OutworldRoom) actor.getRoom();
		Point coordinates = start.getCoordinates();
		int layer = OutworldLoader.parsePosition(start.getId())[2];
		List<String> route = start.getLoader().getRoadNetwork().getTravelRoute(
				coordinates.x, coordinates.y, layer, direction);
		if(route.isEmpty()) {
			actor.notice("There is no road in that direction.");
			return;
		}

		for(String step : route) {
			if(!(actor.getRoom() instanceof OutworldRoom)) {
				return;
			}
			OutworldRoom current = (OutworldRoom) actor.getRoom();
			Exit exit = current.getExitTo(step);
			if(exit == null) {
				actor.notice("The road ahead is blocked.");
				return;
			}
			if(!actor.move(exit)) {
				return;
			}
		}

		if(actor.getRoom() instanceof OutworldRoom
				&& ((OutworldRoom) actor.getRoom()).getMapSymbol() != '+') {
			actor.notice("You reach the end of the road.");
		}
	}
}

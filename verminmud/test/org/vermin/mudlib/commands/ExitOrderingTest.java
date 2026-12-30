package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.vermin.mudlib.DefaultExitImpl;
import org.vermin.mudlib.Exit;

import static org.junit.Assert.assertEquals;

public class ExitOrderingTest {

	@Test
	public void ordersCompassAndVerticalExitsInRequestedOrder() {
		String roomId = "room";
		List<Exit> exits = Arrays.asList(
				exit(roomId, "s"),
				exit(roomId, "northwest"),
				exit(roomId, "down"),
				exit(roomId, "e"),
				exit(roomId, "d"),
				exit(roomId, "north"),
				exit(roomId, "ne"),
				exit(roomId, "se"),
				exit(roomId, "southwest"),
				exit(roomId, "west"),
				exit(roomId, "up"));

		List<String> directions = new ArrayList<>();
		for(Exit exit : ExitOrdering.ordered(exits, roomId)) {
			directions.add(exit.getDirection(roomId));
		}

		assertEquals(Arrays.asList(
				"northwest", "north", "ne", "e", "se", "s",
				"southwest", "west", "up", "d", "down"), directions);
	}

	private Exit exit(String roomId, String direction) {
		return new DefaultExitImpl(roomId, direction, roomId + "-" + direction, "back");
	}
}

package org.vermin.mudlib.commands;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.vermin.mudlib.Living;

public class TravelCommandTest {

	@Test
	public void dispatchesDirectionFromTheOnlyCaptureGroup() {
		CapturingTravelCommand command = new CapturingTravelCommand();

		command.action(null, "travel se");

		assertEquals("se", command.direction);
	}

	public static class CapturingTravelCommand extends TravelCommand {
		private String direction;

		@Override
		public void travel(Living actor, String requestedDirection) {
			direction = requestedDirection;
		}
	}
}

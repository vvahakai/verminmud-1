package org.vermin.mudlib.commands;

import org.junit.Test;
import org.vermin.mudlib.DefaultAreaImpl;
import org.vermin.mudlib.DefaultRoomImpl;
import org.vermin.mudlib.Room;
import org.vermin.mudlib.outworld.OutworldRoom;
import org.vermin.world.rooms.CityRoom;

import static org.junit.Assert.assertEquals;

public class WhereAmICommandTest {

	@Test
	public void reportsAreaAndCoordinatesForCityRoom() {
		CityRoom room = new CityRoom();
		room.setId("city:3,0,0");
		room.setArea(new DefaultAreaImpl(null, "Vermincity", null));

		assertEquals("You are in Vermincity.\nCoordinates: 3, 0",
				WhereAmICommand.locationDescription(room));
	}

	@Test
	public void reportsLayerForOutworldRoom() {
		OutworldRoom room = new OutworldRoom('f', null, 1, 2);
		room.setId("outworld:-20,5,2");
		room.setArea(new DefaultAreaImpl(null, "Old Road", null));

		assertEquals("You are in Old Road.\nCoordinates: -20, 5, layer 2",
				WhereAmICommand.locationDescription(room));
	}

	@Test
	public void omitsCoordinatesForRoomsOutsideCityAndOutworld() {
		Room room = new DefaultRoomImpl();
		room.setId("dungeon:cell");
		room.setArea(new DefaultAreaImpl(null, "The Dungeons", null));

		assertEquals("You are in The Dungeons.",
				WhereAmICommand.locationDescription(room));
	}
}

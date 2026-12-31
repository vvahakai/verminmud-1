package org.vermin.mudlib.outworld;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.vermin.mudlib.Area;
import org.vermin.mudlib.Room;
import org.vermin.util.Print;

public class OutworldLoaderSmallMapTest {

	@Test
	public void smallMapShowsNineByNineGridCenteredOnCurrentRoom() {
		OutworldLoader loader = new OutworldLoader("test", new TestRoomFactory(), createMap());

		String[] rows = loader.getMapper().getSmallMap("test:5,5,0").split("\n");

		assertEquals(9, rows.length);
		for(String row : rows) {
			assertEquals(9, Print.printableLength(row));
		}
		assertTrue(rows[4].contains("@"));
	}

	private static StringMapSource createMap() {
		StringBuilder map = new StringBuilder();
		for(int y = 0; y < 11; y++) {
			if(y > 0) {
				map.append('\n');
			}
			map.append("...........");
		}
		return new StringMapSource(map.toString());
	}

	private static class TestRoomFactory implements OutworldRoomFactory {
		public Area getMainArea(OutworldLoader loader) { return null; }
		public Room createRoom(OutworldLoader loader, int x, int y, byte[] type) { return null; }
		public boolean isPassable(byte[] type) { return true; }
		public String getLegend(byte[] type) { return Character.toString((char) type[0]); }
		public String[][] getMapLegend() { return new String[0][0]; }
		public boolean needToFly(byte[] type) { return false; }
		public boolean isUnderwater(byte[] type) { return false; }
		public ExitStrategy getExitStrategy(byte[] type) { return ExitStrategy.NONE; }
	}
}

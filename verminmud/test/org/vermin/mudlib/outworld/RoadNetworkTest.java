package org.vermin.mudlib.outworld;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class RoadNetworkTest {

	@Test
	public void precomputedTravelRouteContinuesThroughUnambiguousCrossings() {
		RoadNetwork network = new RoadNetwork(new StringMapSource(mapWithRoadRoute()));

		List<String> route = network.getTravelRoute(1, 3, 0, "east");

		assertEquals(Arrays.asList("e", "e", "e", "ne", "ne", "ne", "e", "e", "e"), route);
	}

	@Test
	public void roadRouteFromMidSegmentFindsFirstCrossingThenUsesCache() {
		RoadNetwork network = new RoadNetwork(new StringMapSource(mapWithRoadRoute()));

		List<String> route = network.getTravelRoute(2, 3, 0, "e");

		assertEquals(Arrays.asList("e", "e", "ne", "ne", "ne", "e", "e", "e"), route);
		for(String direction : route) {
			assertTrue(Arrays.asList("n", "ne", "e", "se", "s", "sw", "w", "nw")
					.contains(direction));
		}
	}

	@Test
	public void verticalDirectionsAreNotUsedForRoadTravel() {
		RoadNetwork network = new RoadNetwork(new StringMapSource(mapWithRoadRoute()));

		assertTrue(network.getTravelRoute(1, 3, 0, "up").isEmpty());
		assertTrue(network.getTravelRoute(1, 3, 0, "down").isEmpty());
	}

	@Test
	public void verticalBridgeConnectsRoadsNorthAndSouth() {
		RoadNetwork network = new RoadNetwork(new StringMapSource(
				"pp+pp\npp|pp\npp=pp\npp|pp\npp+pp"));

		assertEquals(Arrays.asList("n", "n", "n", "n"),
				network.getTravelRoute(2, 4, 0, "n"));
	}

	@Test
	public void routeCanPassThroughAdjacentCrossings() {
		RoadNetwork network = new RoadNetwork(new StringMapSource(
				"ppppppp\nppp+----\n----+ppp\nppppppp"));

		assertEquals(Arrays.asList("se", "w", "w", "w", "w"),
				network.getTravelRoute(3, 1, 0, "se"));
	}

	private static String mapWithRoadRoute() {
		char[][] map = new char[5][13];
		for(int y = 0; y < map.length; y++) {
			Arrays.fill(map[y], 'p');
		}

		map[3][1] = '+';
		map[3][2] = '=';
		map[3][3] = '-';
		map[3][4] = '+';
		map[2][5] = '/';
		map[1][6] = '/';
		map[0][7] = '+';
		map[0][8] = '-';
		map[0][9] = '-';
		map[0][10] = '+';
		map[0][11] = '-';
		map[1][10] = '|';

		StringBuilder data = new StringBuilder();
		for(int y = 0; y < map.length; y++) {
			if(y > 0) {
				data.append('\n');
			}
			data.append(map[y]);
		}
		return data.toString();
	}
}

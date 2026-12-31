package org.vermin.mudlib.outworld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class RoadNetwork {

	private final MapSource source;
	private final Map<RouteKey, List<String>> routesFromCrossings = new HashMap<>();
	private final Map<RouteKey, List<String>> routesAfterCrossings = new HashMap<>();

	public RoadNetwork(MapSource source) {
		this.source = source;
		precalculateCrossingRoutes();
	}

	public List<String> getTravelRoute(int x, int y, int layer, String requestedDirection) {
		String direction = normalizeDirection(requestedDirection);
		if(direction == null) {
			return Collections.emptyList();
		}

		char symbol = symbolAt(x, y, layer);
		if(symbol == '+') {
			return routesFromCrossings.getOrDefault(
					new RouteKey(x, y, layer, direction), Collections.emptyList());
		}
		return routeToFirstCrossing(x, y, layer, symbol, direction);
	}

	public static String normalizeDirection(String direction) {
		if(direction == null) {
			return null;
		}
		String normalized = direction.trim().toLowerCase(Locale.ROOT);
		for(int i = 0; i < 8; i++) {
			for(String alias : OutworldExit.dirs[i]) {
				if(alias.equals(normalized)) {
					return OutworldExit.dirs[i][0];
				}
			}
		}
		return null;
	}

	private void precalculateCrossingRoutes() {
		List<int[]> crossings = new ArrayList<>();
		for(int layer = source.getMinimumLayer(); layer <= source.getMaximumLayer(); layer++) {
			for(int y = 0; y < source.getHeight(); y++) {
				for(int x = 0; x < source.getWidth(); x++) {
					if(symbolAt(x, y, layer) == '+') {
						crossings.add(new int[] { x, y, layer });
					}
				}
			}
		}

		for(int[] crossing : crossings) {
			for(int i = 0; i < 8; i++) {
				String direction = OutworldExit.dirs[i][0];
				routesFromCrossings.put(
						new RouteKey(crossing[0], crossing[1], crossing[2], direction),
						immutable(traceFromCrossing(
								crossing[0], crossing[1], crossing[2], direction)));
			}
		}

		for(int[] crossing : crossings) {
			for(int i = 0; i < 8; i++) {
				String arrivalDirection = OutworldExit.dirs[i][0];
				String continuation = uniqueCrossingContinuation(
						crossing[0], crossing[1], crossing[2], arrivalDirection);
				List<String> route = continuation == null
						? Collections.emptyList()
						: routesFromCrossings.getOrDefault(
								new RouteKey(crossing[0], crossing[1], crossing[2], continuation),
								Collections.emptyList());
				routesAfterCrossings.put(
						new RouteKey(crossing[0], crossing[1], crossing[2], arrivalDirection), route);
			}
		}
	}

	private List<String> traceFromCrossing(int startX, int startY, int layer,
			String firstDirection) {
		List<String> route = new ArrayList<>();
		Set<RouteKey> visited = new HashSet<>();
		int x = startX;
		int y = startY;
		String direction = firstDirection;

		while(visited.add(new RouteKey(x, y, layer, direction))) {
			char fromSymbol = symbolAt(x, y, layer);
			char toSymbol = adjacentSymbol(x, y, layer, direction);
			if(!isRoadConnection(fromSymbol, direction, toSymbol)) {
				break;
			}

			route.add(direction);
			int directionIndex = directionIndex(direction);
			x += OutworldExit.adder[directionIndex][0];
			y += OutworldExit.adder[directionIndex][1];

			if(toSymbol == '+') {
				direction = uniqueCrossingContinuation(x, y, layer, direction);
				if(direction == null) {
					break;
				}
			} else {
				direction = continuationDirection(toSymbol, direction, x, y, layer);
				if(direction == null) {
					break;
				}
			}
		}
		return route;
	}

	private List<String> routeToFirstCrossing(int startX, int startY, int layer,
			char startSymbol, String firstDirection) {
		List<String> route = new ArrayList<>();
		Set<RouteKey> visited = new HashSet<>();
		int x = startX;
		int y = startY;
		char fromSymbol = startSymbol;
		String direction = firstDirection;
		boolean firstStepFromOffRoad = !isRoadTile(startSymbol);

		while(visited.add(new RouteKey(x, y, layer, direction))) {
			char toSymbol = adjacentSymbol(x, y, layer, direction);
			boolean connected = firstStepFromOffRoad
					? isRoadTile(toSymbol)
							&& hasRoadConnection(toSymbol, oppositeDirection(direction))
					: isRoadConnection(fromSymbol, direction, toSymbol);
			if(!connected) {
				break;
			}

			route.add(direction);
			int directionIndex = directionIndex(direction);
			x += OutworldExit.adder[directionIndex][0];
			y += OutworldExit.adder[directionIndex][1];
			fromSymbol = toSymbol;
			firstStepFromOffRoad = false;

			if(toSymbol == '+') {
				route.addAll(routesAfterCrossings.getOrDefault(
						new RouteKey(x, y, layer, direction), Collections.emptyList()));
				break;
			}

			direction = continuationDirection(toSymbol, direction, x, y, layer);
			if(direction == null) {
				break;
			}
		}
		return immutable(route);
	}

	private String uniqueCrossingContinuation(int x, int y, int layer,
			String arrivalDirection) {
		int arrivalIndex = directionIndex(arrivalDirection);
		if(arrivalIndex < 0) {
			return null;
		}
		String backDirection = OutworldExit.dirs[(arrivalIndex + 4) % 8][0];
		String continuation = null;
		for(int i = 0; i < 8; i++) {
			String direction = OutworldExit.dirs[i][0];
			if(!direction.equals(backDirection)
					&& isRoadConnection('+', direction,
							adjacentSymbol(x, y, layer, direction))) {
				if(continuation != null) {
					return null;
				}
				continuation = direction;
			}
		}
		return continuation;
	}

	private char adjacentSymbol(int x, int y, int layer, String direction) {
		int directionIndex = directionIndex(direction);
		return symbolAt(x + OutworldExit.adder[directionIndex][0],
				y + OutworldExit.adder[directionIndex][1], layer);
	}

	private String continuationDirection(char roadSymbol, String arrivalDirection,
			int x, int y, int layer) {
		if(roadSymbol == '=') {
			int arrivalIndex = directionIndex(arrivalDirection);
			if(arrivalIndex < 0) {
				return null;
			}
			String backDirection = OutworldExit.dirs[(arrivalIndex + 4) % 8][0];
			String continuation = null;
			for(int i = 0; i < 8; i++) {
				String direction = OutworldExit.dirs[i][0];
				if(!direction.equals(backDirection)
						&& isRoadConnection('=', direction,
								adjacentSymbol(x, y, layer, direction))) {
					if(continuation != null) {
						return null;
					}
					continuation = direction;
				}
			}
			return continuation;
		}
		return continuationDirection(roadSymbol, arrivalDirection);
	}

	private char symbolAt(int x, int y, int layer) {
		if(x < 0 || x >= source.getWidth() || y < 0 || y >= source.getHeight()) {
			return '\0';
		}
		byte[] type = source.getType(x, y, layer);
		return type == null || type.length == 0 ? '\0' : (char) type[0];
	}

	private static boolean isRoadConnection(char fromSymbol, String direction, char toSymbol) {
		String normalizedDirection = normalizeDirection(direction);
		return normalizedDirection != null
				&& hasRoadConnection(fromSymbol, normalizedDirection)
				&& hasRoadConnection(toSymbol, oppositeDirection(normalizedDirection));
	}

	private static String continuationDirection(char roadSymbol, String arrivalDirection) {
		if(!isRoadTile(roadSymbol) || roadSymbol == '+') {
			return null;
		}
		int arrivalIndex = directionIndex(arrivalDirection);
		if(arrivalIndex < 0) {
			return null;
		}

		String backDirection = OutworldExit.dirs[(arrivalIndex + 4) % 8][0];
		if(!hasRoadConnection(roadSymbol, backDirection)) {
			return null;
		}
		for(String direction : roadDirections(roadSymbol)) {
			if(!direction.equals(backDirection)) {
				return direction;
			}
		}
		return null;
	}

	private static boolean isRoadTile(char symbol) {
		return symbol == '+' || symbol == '=' || symbol == '|'
				|| symbol == '-' || symbol == '/' || symbol == '\\';
	}

	private static boolean hasRoadConnection(char symbol, String direction) {
		if(symbol == '+' || symbol == '=') {
			return directionIndex(direction) >= 0;
		}
		for(String roadDirection : roadDirections(symbol)) {
			if(roadDirection.equals(direction)) {
				return true;
			}
		}
		return false;
	}

	private static String[] roadDirections(char symbol) {
		switch(symbol) {
		case '|':
			return new String[] { "n", "s" };
		case '-':
			return new String[] { "e", "w" };
		case '/':
			return new String[] { "ne", "sw" };
		case '\\':
			return new String[] { "nw", "se" };
		default:
			return new String[0];
		}
	}

	private static String oppositeDirection(String direction) {
		int index = directionIndex(direction);
		return index < 0 ? null : OutworldExit.dirs[(index + 4) % 8][0];
	}

	private static int directionIndex(String direction) {
		String normalized = normalizeDirection(direction);
		if(normalized == null) {
			return -1;
		}
		for(int i = 0; i < 8; i++) {
			if(OutworldExit.dirs[i][0].equals(normalized)) {
				return i;
			}
		}
		return -1;
	}

	private static List<String> immutable(List<String> route) {
		return route.isEmpty()
				? Collections.emptyList()
				: Collections.unmodifiableList(new ArrayList<>(route));
	}

	private static final class RouteKey {
		private final int x;
		private final int y;
		private final int layer;
		private final String direction;

		RouteKey(int x, int y, int layer, String direction) {
			this.x = x;
			this.y = y;
			this.layer = layer;
			this.direction = direction;
		}

		@Override
		public boolean equals(Object other) {
			if(this == other) {
				return true;
			}
			if(!(other instanceof RouteKey)) {
				return false;
			}
			RouteKey key = (RouteKey) other;
			return x == key.x && y == key.y && layer == key.layer
					&& direction.equals(key.direction);
		}

		@Override
		public int hashCode() {
			int result = x;
			result = 31 * result + y;
			result = 31 * result + layer;
			result = 31 * result + direction.hashCode();
			return result;
		}
	}
}

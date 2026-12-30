package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.vermin.mudlib.Exit;

final class ExitOrdering {

	private static final String[] DIRECTIONS = {
			"nw", "n", "ne", "e", "se", "s", "sw", "w", "u", "d"
	};

	private ExitOrdering() {}

	static List<Exit> ordered(List<Exit> exits, String roomId) {
		List<Exit> ordered = new ArrayList<>(exits);
		ordered.sort(Comparator
				.comparingInt((Exit exit) -> rank(exit.getDirection(roomId)))
				.thenComparing(exit -> normalizedDirection(exit.getDirection(roomId)))
				.thenComparing(exit -> String.valueOf(exit.getTarget(roomId))));
		return ordered;
	}

	private static int rank(String direction) {
		String normalized = normalizedDirection(direction);
		for(int i = 0; i < DIRECTIONS.length; i++) {
			if(DIRECTIONS[i].equals(normalized)) {
				return i;
			}
		}
		return DIRECTIONS.length;
	}

	private static String normalizedDirection(String direction) {
		if(direction == null) {
			return "";
		}

		switch(direction.toLowerCase(Locale.ROOT)) {
			case "northwest": return "nw";
			case "north": return "n";
			case "northeast": return "ne";
			case "east": return "e";
			case "southeast": return "se";
			case "south": return "s";
			case "southwest": return "sw";
			case "west": return "w";
			case "up": return "u";
			case "down": return "d";
			default: return direction.toLowerCase(Locale.ROOT);
		}
	}
}

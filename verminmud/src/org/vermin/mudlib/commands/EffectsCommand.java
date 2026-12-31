package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.vermin.mudlib.ActiveSpellEffect;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.Tick;

public class EffectsCommand extends RegexCommand {

	public String[] getDispatchConfiguration() {
		return new String[] { "effects => showEffects(actor)" };
	}

	public void usage(Living actor) {
		actor.notice("Usage: effects");
	}

	public void showEffects(Living actor) {
		actor.notice(formatEffects(actor));
	}

	static String formatEffects(Living living) {
		Map<String, EffectSummary> effects = collectEffects(living);
		if(effects.isEmpty()) {
			return "You have no active spell effects.";
		}

		StringBuilder result = new StringBuilder("Active spell effects:\n");
		for(EffectSummary effect : effects.values()) {
			result.append(effect.name).append(" (").append(effect.abbreviation)
					.append("): ").append(effect.displayDuration()).append('\n');
		}
		result.setLength(result.length() - 1);
		return result.toString();
	}

	static String formatPartyEffects(List<Living> members) {
		List<Map<String, EffectSummary>> rows = new ArrayList<Map<String, EffectSummary>>();
		Map<String, EffectSummary> columns = new TreeMap<String, EffectSummary>(
				String.CASE_INSENSITIVE_ORDER);
		for(Living member : members) {
			Map<String, EffectSummary> effects = collectEffects(member);
			rows.add(effects);
			for(Map.Entry<String, EffectSummary> entry : effects.entrySet()) {
				columns.put(entry.getKey(), entry.getValue());
			}
		}

		if(columns.isEmpty()) {
			return "Your party has no active spell effects.";
		}

		List<EffectSummary> effectColumns = new ArrayList<EffectSummary>(columns.values());
		int[] widths = new int[effectColumns.size()];
		for(int i = 0; i < effectColumns.size(); i++) {
			widths[i] = Math.max(3, effectColumns.get(i).abbreviation.length());
			for(Map<String, EffectSummary> row : rows) {
				EffectSummary effect = row.get(effectColumns.get(i).name);
				if(effect != null) {
					widths[i] = Math.max(widths[i], effect.gridDuration().length());
				}
			}
		}

		StringBuilder result = new StringBuilder(
				"Party spell effects (B=battle round, R=regen tick, T=other tick, X=for now):\n");
		result.append("Abbreviations: ");
		for(int i = 0; i < effectColumns.size(); i++) {
			if(i > 0) {
				result.append(", ");
			}
			result.append(effectColumns.get(i).abbreviation).append('=')
					.append(effectColumns.get(i).name);
		}
		result.append('\n');
		appendColumn(result, "Player", 12);
		for(int i = 0; i < effectColumns.size(); i++) {
			appendColumn(result, effectColumns.get(i).abbreviation, widths[i]);
		}
		result.append('\n');

		for(int rowIndex = 0; rowIndex < members.size(); rowIndex++) {
			Living member = members.get(rowIndex);
			appendColumn(result, playerName(member), 12);
			Map<String, EffectSummary> effects = rows.get(rowIndex);
			for(int i = 0; i < effectColumns.size(); i++) {
				EffectSummary effect = effects.get(effectColumns.get(i).name);
				appendColumn(result, effect == null ? "-" : effect.gridDuration(), widths[i]);
			}
			result.append('\n');
		}
		result.setLength(result.length() - 1);
		return result.toString();
	}

	private static Map<String, EffectSummary> collectEffects(Living living) {
		Map<String, EffectSummary> effects = new TreeMap<String, EffectSummary>(
				String.CASE_INSENSITIVE_ORDER);
		for(ActiveSpellEffect effect : living.getActiveSpellEffects()) {
			if(!effect.isActive()) {
				continue;
			}

			EffectSummary summary = new EffectSummary(effect);
			if(summary.remainingTicks == 0) {
				continue;
			}
			EffectSummary previous = effects.get(summary.name);
			effects.put(summary.name, previous == null ? summary : previous.merge(summary));
		}
		return effects;
	}

	private static String playerName(Living living) {
		String name = living.getName();
		if(name == null || name.trim().isEmpty()) {
			return "Unknown";
		}
		return name.length() > 12 ? name.substring(0, 9) + "..." : name;
	}

	private static void appendColumn(StringBuilder result, String value, int width) {
		result.append(value);
		for(int i = value.length(); i < width; i++) {
			result.append(' ');
		}
		result.append("  ");
	}

	private static final class EffectSummary {
		private final String name;
		private final String abbreviation;
		private final Tick queue;
		private final int remainingTicks;
		private final boolean forNow;

		private EffectSummary(ActiveSpellEffect effect) {
			name = effect.getEffectName();
			abbreviation = effect.getEffectAbbreviation();
			queue = effect.getDurationQueue();
			remainingTicks = effect.getRemainingTicks();
			forNow = remainingTicks < 0 || queue == null;
		}

		private EffectSummary(String name, String abbreviation, Tick queue,
				int remainingTicks, boolean forNow) {
			this.name = name;
			this.abbreviation = abbreviation;
			this.queue = queue;
			this.remainingTicks = remainingTicks;
			this.forNow = forNow;
		}

		private EffectSummary merge(EffectSummary other) {
			if(forNow || other.forNow) {
				return new EffectSummary(name, abbreviation, null, -1, true);
			}
			long duration = remainingTicks * queue.getInterval();
			long otherDuration = other.remainingTicks * other.queue.getInterval();
			return duration >= otherDuration ? this : other;
		}

		private String displayDuration() {
			if(forNow) {
				return "for now";
			}

			String unit = tickName(queue);
			long seconds = (remainingTicks * queue.getInterval() + 999) / 1000;
			return remainingTicks + " " + unit + (remainingTicks == 1 ? "" : "s")
					+ " (~" + seconds + "s)";
		}

		private String gridDuration() {
			if(forNow) {
				return "X";
			}
			return remainingTicks + tickAbbreviation(queue);
		}

		private static String tickName(Tick queue) {
			if(queue == Tick.BATTLE) {
				return "battle round";
			}
			return queue == Tick.REGEN ? "regen tick" : "tick";
		}

		private static String tickAbbreviation(Tick queue) {
			if(queue == Tick.BATTLE) {
				return "B";
			}
			return queue == Tick.REGEN ? "R" : "T";
		}
	}
}

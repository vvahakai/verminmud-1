package org.vermin.mudlib.commands;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import org.vermin.mudlib.Damage;
import org.vermin.mudlib.DummyLiving;
import org.vermin.mudlib.Item;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.RegexCommand;
import org.vermin.mudlib.Wearable;
import org.vermin.mudlib.Wieldable;
import org.vermin.mudlib.WeaponType;

public class CompareCommand extends RegexCommand {

	private static final Damage.Type[] ARMOUR_DAMAGE_TYPES = {
			Damage.Type.CRUSHING,
			Damage.Type.PIERCING,
			Damage.Type.CHOPPING,
			Damage.Type.SLASHING
	};

	public String[] getDispatchConfiguration() {
		return new String[] {
				"compare (.+) and (.+) => compare(actor, item 1, item 2)"
		};
	}

	public void usage(Living actor) {
		actor.notice("Usage: compare <weapon 1> and <weapon 2>\n"
				+ "       compare <armour 1> and <armour 2>");
	}

	public void compare(Living actor, Item first, Item second) {
		if(first == null || second == null) {
			actor.notice("You can't find both items in your inventory, equipment, or in the room.");
			return;
		}

		if(first instanceof Wieldable && second instanceof Wieldable) {
			actor.notice(formatWeaponComparison((Wieldable) first, (Wieldable) second));
		} else if(first instanceof Wearable && second instanceof Wearable) {
			actor.notice(formatArmourComparison((Wearable) first, (Wearable) second));
		} else {
			actor.notice("Compare two weapons or two pieces of armour.");
		}
	}

	static String formatWeaponComparison(Wieldable first, Wieldable second) {
		String firstName = itemDescription(first);
		String secondName = itemDescription(second);
		DamageSummary firstDamage = summarizeDamage(first.getHitDamage(new DummyLiving()));
		DamageSummary secondDamage = summarizeDamage(second.getHitDamage(new DummyLiving()));
		StringBuilder result = new StringBuilder("Weapon comparison\n");

		appendWeapon(result, first, firstName, firstDamage);
		appendWeapon(result, second, secondName, secondDamage);
		if(firstDamage.available && secondDamage.available) {
			appendIntegerComparison(result, "Damage per hit", firstName, firstDamage.total,
					secondName, secondDamage.total);
		} else {
			result.append("Damage per hit: comparison unavailable.\n");
		}
		appendSpeedComparison(result, firstName, baseSpeed(first),
				secondName, baseSpeed(second));
		appendIntegerComparison(result, "Parry value", firstName, first.getDefensiveValue(),
				secondName, second.getDefensiveValue());
		result.append("Actual performance also depends on the wielder, target, and combat rolls.");
		return result.toString();
	}

	static String formatArmourComparison(Wearable first, Wearable second) {
		String firstName = itemDescription(first);
		String secondName = itemDescription(second);
		StringBuilder result = new StringBuilder("Armour comparison\n");

		result.append(firstName).append("\n  Base armour: ")
				.append(effectiveArmourRating(first.getArmourValue())).append("/100\n");
		result.append(secondName).append("\n  Base armour: ")
				.append(effectiveArmourRating(second.getArmourValue())).append("/100\n");

		for(Damage.Type damageType : ARMOUR_DAMAGE_TYPES) {
			int firstRating = effectiveArmourRating(first.getArmourValue(damageType));
			int secondRating = effectiveArmourRating(second.getArmourValue(damageType));
			result.append(damageTypeName(damageType)).append(": ")
					.append(firstRating).append("/100 vs ")
					.append(secondRating).append("/100 (")
					.append(ratingDifference(firstName, firstRating, secondName, secondRating))
					.append(")\n");
		}
		result.append("Higher ratings mean more protection against that damage type.");
		return result.toString();
	}

	private static void appendWeapon(StringBuilder result, Wieldable weapon, String name,
			DamageSummary damage) {
		WeaponType type = weapon.getWeaponType();
		String typeName = type == null ? "unknown" : type.getWeaponTypeName();
		result.append(name).append(" (").append(typeName).append(")\n")
				.append("  Damage per hit: ").append(damage.description).append('\n')
				.append("  Base speed: ").append(formatSpeed(baseSpeed(weapon))).append('\n')
				.append("  Parry value: ").append(weapon.getDefensiveValue()).append("/100\n");
	}

	private static float baseSpeed(Wieldable weapon) {
		return weapon.getWeaponType() == WeaponType.NONE ? 1.0f : weapon.getSpeed();
	}

	private static DamageSummary summarizeDamage(Damage[] damages) {
		if(damages == null) {
			return DamageSummary.unavailable();
		}

		Map<String, Long> byType = new LinkedHashMap<String, Long>();
		long total = 0;
		for(Damage damage : damages) {
			if(damage == null) {
				return DamageSummary.unavailable();
			}
			String type = damage.type == null
					? "unknown" : damage.type.name().toLowerCase(Locale.ROOT);
			Long previous = byType.get(type);
			byType.put(type, (previous == null ? 0 : previous) + damage.damage);
			total += damage.damage;
		}

		if(byType.isEmpty()) {
			return new DamageSummary(0, "0 (no damage types)", true);
		}

		StringBuilder details = new StringBuilder();
		for(Map.Entry<String, Long> entry : byType.entrySet()) {
			if(details.length() > 0) {
				details.append(", ");
			}
			details.append(entry.getKey()).append(' ').append(entry.getValue());
		}
		return new DamageSummary(total, total + " (" + details + ")", true);
	}

	private static void appendIntegerComparison(StringBuilder result, String label,
			String firstName, long firstValue, String secondName, long secondValue) {
		result.append(label).append(": ");
		if(firstValue == secondValue) {
			result.append("tied at ").append(firstValue).append(".\n");
			return;
		}

		String winner = firstValue > secondValue ? firstName : secondName;
		long difference = Math.abs(firstValue - secondValue);
		result.append(winner).append(" leads by ").append(difference)
				.append(" (").append(firstValue).append(" vs ").append(secondValue)
				.append(").\n");
	}

	private static void appendSpeedComparison(StringBuilder result, String firstName,
			float firstSpeed, String secondName, float secondSpeed) {
		result.append("Base speed: ");
		if(Float.compare(firstSpeed, secondSpeed) == 0) {
			result.append("tied at ").append(formatSpeed(firstSpeed)).append(".\n");
			return;
		}

		String faster = firstSpeed > secondSpeed ? firstName : secondName;
		result.append(faster).append(" is higher (")
				.append(formatSpeed(firstSpeed)).append(" vs ")
				.append(formatSpeed(secondSpeed)).append(").\n");
	}

	private static int effectiveArmourRating(int value) {
		return Math.max(0, Math.min(value, 100));
	}

	private static String ratingDifference(String firstName, int first, String secondName,
			int second) {
		if(first == second) {
			return "tied";
		}
		String winner = first > second ? firstName : secondName;
		return winner + " leads by " + Math.abs(first - second);
	}

	private static String damageTypeName(Damage.Type type) {
		String name = type.name().toLowerCase(Locale.ROOT);
		return Character.toUpperCase(name.charAt(0)) + name.substring(1);
	}

	private static String formatSpeed(float speed) {
		return String.format(Locale.ROOT, "%.2f", speed);
	}

	private static String itemDescription(Item item) {
		String description = item.getDescription();
		if(description != null && !description.trim().isEmpty()) {
			return description;
		}
		String name = item.getName();
		return name == null || name.trim().isEmpty() ? "unnamed item" : name;
	}

	private static final class DamageSummary {
		private final long total;
		private final String description;
		private final boolean available;

		private DamageSummary(long total, String description, boolean available) {
			this.total = total;
			this.description = description;
			this.available = available;
		}

		private static DamageSummary unavailable() {
			return new DamageSummary(0, "unavailable", false);
		}
	}
}

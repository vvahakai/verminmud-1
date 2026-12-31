package org.vermin.mudlib.commands;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import org.junit.Test;
import org.vermin.mudlib.Damage;
import org.vermin.mudlib.DefaultLivingImpl;
import org.vermin.mudlib.FactoryArmour;
import org.vermin.mudlib.FactoryWeapon;
import org.vermin.mudlib.WeaponType;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CompareCommandTest {

	@Test
	public void comparesWeaponsByDamageSpeedAndParryValue() {
		TestLiving actor = new TestLiving();
		FactoryWeapon sword = weapon("sword", "a silver sword", 20,
				Damage.Type.SLASHING, 1.5f, 30, WeaponType.SWORD);
		FactoryWeapon club = weapon("club", "a wooden club", 12,
				Damage.Type.CRUSHING, 0.8f, 15, WeaponType.BLUDGEON);
		actor.add(sword);
		actor.add(club);

		new CompareCommand().action(actor, "compare sword and club");

		String output = actor.notices.get(0);
		assertTrue(output.contains("Damage per hit: 20 (slashing 20)"));
		assertTrue(output.contains("Damage per hit: a silver sword leads by 8 (20 vs 12)."));
		assertTrue(output.contains("Base speed: a silver sword is higher (1.50 vs 0.80)."));
		assertTrue(output.contains("Parry value: a silver sword leads by 15 (30 vs 15)."));
	}

	@Test
	public void comparesArmourByDamageTypeWhenOneHasNoModifiers() {
		TestLiving actor = new TestLiving();
		FactoryArmour leather = armour("leather", "a leather coat", 60);
		FactoryArmour plate = armour("plate", "a plate coat", 60);
		EnumMap<Damage.Type, Integer> modifiers = new EnumMap<Damage.Type, Integer>(Damage.Type.class);
		modifiers.put(Damage.Type.CRUSHING, 15);
		modifiers.put(Damage.Type.PIERCING, -10);
		plate.setDamageTypeModifiers(modifiers);
		actor.add(leather);
		actor.add(plate);

		new CompareCommand().action(actor, "compare leather and plate");

		String output = actor.notices.get(0);
		assertTrue(output.contains("Crushing: 60/100 vs 69/100 (a plate coat leads by 9)"));
		assertTrue(output.contains("Piercing: 60/100 vs 54/100 (a leather coat leads by 6)"));
		assertTrue(output.contains("Chopping: 60/100 vs 60/100 (tied)"));
	}

	@Test
	public void rejectsComparingAWeaponWithArmour() {
		TestLiving actor = new TestLiving();
		FactoryWeapon sword = weapon("sword", "a sword", 20,
				Damage.Type.SLASHING, 1.0f, 5, WeaponType.SWORD);
		FactoryArmour helmet = armour("helmet", "a helmet", 40);

		new CompareCommand().compare(actor, sword, helmet);

		assertEquals("Compare two weapons or two pieces of armour.", actor.notices.get(0));
	}

	@Test
	public void displaysUsageForInvalidSyntax() {
		TestLiving actor = new TestLiving();

		new CompareCommand().action(actor, "compare");

		assertEquals("Usage: compare <weapon 1> and <weapon 2>\n"
				+ "       compare <armour 1> and <armour 2>", actor.notices.get(0));
	}

	private static FactoryWeapon weapon(String name, String description, int damage,
			Damage.Type damageType, float speed, int parry, WeaponType weaponType) {
		FactoryWeapon weapon = new FactoryWeapon();
		weapon.setName(name);
		weapon.setDescription(description);
		weapon.setHitDamage(damage);
		weapon.setDamageType(new Damage.Type[] { damageType });
		weapon.setWeaponType(weaponType);
		weapon.setSpeed(speed);
		weapon.setDefensiveValue(parry);
		return weapon;
	}

	private static FactoryArmour armour(String name, String description, int armourValue) {
		FactoryArmour armour = new FactoryArmour();
		armour.setName(name);
		armour.setDescription(description);
		armour.setArmourValue(armourValue);
		return armour;
	}

	private static class TestLiving extends DefaultLivingImpl {
		private final List<String> notices = new ArrayList<String>();

		@Override
		public void notice(String message) {
			notices.add(message);
		}
	}
}

package org.vermin.mudlib;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DefaultMonsterExperienceTest {

	@Test
	public void nonlinearCurveMatchesCalibrationAnchors() {
		assertEquals(500L, DefaultMonster.calculateExperienceWorthFromScore(122));
		assertEquals(25000L, DefaultMonster.calculateExperienceWorthFromScore(1970));
		assertEquals(500000L, DefaultMonster.calculateExperienceWorthFromScore(28155));
	}

	@Test
	public void strongerMonstersReceiveProgressivelyHigherExperience() {
		long pigeon = DefaultMonster.calculateExperienceWorthFromScore(122);
		long gnu = DefaultMonster.calculateExperienceWorthFromScore(1100);
		long bear = DefaultMonster.calculateExperienceWorthFromScore(1970);
		long powerGolem = DefaultMonster.calculateExperienceWorthFromScore(28155);

		assertTrue(pigeon < gnu);
		assertTrue(gnu < bear);
		assertTrue(bear < powerGolem);
	}

	@Test
	public void softCapPreservesPowerGolemAnchorAndFlattensAtOneAndHalfMillion() {
		assertEquals(500000.0, DefaultMonster.applyExperienceSoftCap(500000.0), 0.0);
		assertEquals(1500000.0, DefaultMonster.applyExperienceSoftCap(1500000.0), 0.0);
		assertEquals(1500000.0, DefaultMonster.applyExperienceSoftCap(2000000.0), 0.0);
	}

	@Test
	public void softCapContinuesIncreasingButSlowsAbovePowerGolem() {
		double atAnchor = DefaultMonster.applyExperienceSoftCap(500000.0);
		double beforeCap = DefaultMonster.applyExperienceSoftCap(1000000.0);
		double nearCap = DefaultMonster.applyExperienceSoftCap(1400000.0);
		double cap = DefaultMonster.applyExperienceSoftCap(1500000.0);

		assertTrue(atAnchor < beforeCap);
		assertTrue(beforeCap < nearCap);
		assertTrue(nearCap < cap);
		assertTrue(cap - nearCap < nearCap - beforeCap);
	}
}

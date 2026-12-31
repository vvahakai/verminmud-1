package org.vermin.mudlib;

public interface ActiveSpellEffect {

	String getEffectName();

	String getEffectAbbreviation();

	/**
	 * A null queue or negative remaining tick count means the duration is unknown
	 * or indefinite.
	 */
	Tick getDurationQueue();

	int getRemainingTicks();

	boolean isActive();
}

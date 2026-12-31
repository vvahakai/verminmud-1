package org.vermin.mudlib.skills;

import org.vermin.driver.AbstractPropertyProvider;
import org.vermin.driver.Driver;
import org.vermin.driver.Queue;
import org.vermin.driver.Tickable;
import org.vermin.mudlib.Dice;
import org.vermin.mudlib.ActiveSpellEffect;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.LivingProperty;
import org.vermin.mudlib.SkillType;
import org.vermin.mudlib.SkillTypes;
import org.vermin.mudlib.SkillUsageContext;
import org.vermin.mudlib.Tick;

/**
 * Hover spell provides the HOVER LivingProperty for the target temporarily.
 */
public class Hover extends BaseSkill {

	@Override
	public void use(SkillUsageContext suc) {
		int s = suc.getSkillSuccess();
		Living who = suc.getActor();
		
		if(s <= 0) {
			who.notice("You chant 'amnis pendere' but your spell just fizzles.");
		} else {
			if(suc.getTarget() == who)
				who.notice("You chant 'amnis pendere' and start hovering slightly above the ground.");
			else {
				who.notice("You chant 'amnis pendere' and "+suc.getTargetName()+" starts hovering slightly above the ground.");
				((Living)suc.getTarget()).notice("You start hovering slightly above the ground.");
			}
			
			final Living target = (Living)suc.getTarget();
			HoverEffect provider = new HoverEffect(target, s);
			
			target.addProvider(provider);
			Driver.getInstance().getTickService().addTick(provider, Tick.REGEN);
		}
	}

	private static class HoverEffect extends AbstractPropertyProvider<LivingProperty>
			implements ActiveSpellEffect, Tickable {
		private final Living target;
		private int ticks;

		HoverEffect(Living target, int ticks) {
			this.target = target;
			this.ticks = ticks;
		}

		public boolean provides(LivingProperty property) {
			return property == LivingProperty.HOVER;
		}

		public String getEffectName() { return "Hover"; }
		public String getEffectAbbreviation() { return "HOV"; }
		public Tick getDurationQueue() { return Tick.REGEN; }
		public int getRemainingTicks() { return ticks; }
		public boolean isActive() { return ticks > 0; }

		public boolean tick(Queue queue) {
			ticks--;
			if(!isActive()) {
				target.removeProvider(this);
				target.notice("You stop hovering and descend to the ground.");
			}
			return isActive();
		}
	}

	@Override
	public String getName() {
		return "hover";
	}

	@Override
	public int getTickCount() {
		return 4 + Dice.random(4);
	}

	private static SkillType[] types = new SkillType[] {
		SkillTypes.ARCANE, SkillTypes.LOCAL
	};
	
	@Override
	public SkillType[] getTypes() {
		return types;
	}

	@Override
	public boolean tryUse(SkillUsageContext suc) {
		if(!(suc.getTarget() instanceof Living)) {
			suc.getActor().notice("You can't make that hover.");
			return false;
		}
		return true;
	}
	
}

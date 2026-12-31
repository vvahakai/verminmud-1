/*
 * Created on 1.9.2006
 */
package org.vermin.world.skills;

import org.vermin.mudlib.SkillType;
import org.vermin.mudlib.SkillUsageContext;
import org.vermin.mudlib.ActiveSpellEffect;
import org.vermin.mudlib.skills.BaseSkill;

import org.vermin.driver.AbstractPropertyProvider;
import org.vermin.driver.Driver;
import org.vermin.driver.Queue;
import org.vermin.driver.Tickable;
import org.vermin.mudlib.Dice;
import org.vermin.mudlib.Living;
import org.vermin.mudlib.LivingProperty;
import org.vermin.mudlib.SkillTypes;
import org.vermin.mudlib.Tick;

/**
 * Night vision spell provides the INFRAVISION LivingProperty temporarily.
 */
public class NightVision extends BaseSkill {

	@Override
	public void use(SkillUsageContext suc) {
		int s = suc.getSkillSuccess();
		Living who = suc.getActor();
		
		if(s <= 0) {
			who.notice("You chant 'jdhua orckuf' but your spell just fizzles.");
		} else {
			if(suc.getTarget() == who)
				who.notice("You chant 'jdhua orckuf'. You feel a flash behind your eyes, and your night vision improves.");
			else {
				who.notice("You chant 'jdhua orckuf'. "+suc.getTargetName()+"'s eyes flash brightly.");
				((Living)suc.getTarget()).notice("You feel a flash behind your eyes, and your night vision improves.");
			}
			
			final Living target = (Living)suc.getTarget();
			NightVisionEffect provider = new NightVisionEffect(target, s);
			
			target.addProvider(provider);
			Driver.getInstance().getTickService().addTick(provider, Tick.REGEN);
		}
	}

	private static class NightVisionEffect extends AbstractPropertyProvider<LivingProperty>
			implements ActiveSpellEffect, Tickable {
		private final Living target;
		private int ticks;

		NightVisionEffect(Living target, int ticks) {
			this.target = target;
			this.ticks = ticks;
		}

		public boolean provides(LivingProperty property) {
			return property == LivingProperty.INFRAVISION;
		}

		public String getEffectName() { return "Night Vision"; }
		public String getEffectAbbreviation() { return "NV"; }
		public Tick getDurationQueue() { return Tick.REGEN; }
		public int getRemainingTicks() { return ticks; }
		public boolean isActive() { return ticks > 0; }

		public boolean tick(Queue queue) {
			ticks--;
			if(!isActive()) {
				target.removeProvider(this);
				target.notice("You feel a dark flash behind your eyes, and your vision darkens to normal.");
			}
			return isActive();
		}
	}

	@Override
	public String getName() {
		return "night vision";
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
			suc.getActor().notice("You cannot give night vision to that.");
			return false;
		}
		return true;
	}
	
}

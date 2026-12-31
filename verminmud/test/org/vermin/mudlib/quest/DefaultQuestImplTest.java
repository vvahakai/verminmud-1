package org.vermin.mudlib.quest;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.junit.Test;
import org.vermin.io.SExpObjectInput;
import org.vermin.mudlib.Behaviour;
import org.vermin.mudlib.DefaultMoneyImpl;
import org.vermin.mudlib.DummyLiving;
import org.vermin.mudlib.Money;
import org.vermin.world.quest.OutworldBattleQuest;
import org.vermin.util.Functional.Predicate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class DefaultQuestImplTest {

	@Test
	public void completionAwardsBaseExperienceAndCurrencyOnceAtDifficultyOne() {
		assertCompletionReward(1, 10_000L, 500L);
	}

	@Test
	public void completionScalesExperienceAndCurrencyWithDifficulty() {
		assertCompletionReward(2, 20_000L, 1_000L);
	}

	@Test
	public void rejectsNonPositiveDifficulty() {
		try {
			new TestQuest(0);
			fail("Expected a non-positive quest difficulty to be rejected.");
		} catch(IllegalArgumentException expected) {
			assertEquals("Quest difficulty must be at least 1.", expected.getMessage());
		}
	}

	@Test
	public void loadsDifficultyFromQuestObjectData() throws Exception {
		OutworldBattleQuest quest = (OutworldBattleQuest) new SExpObjectInput(new StringReader(
				"(object \"org.vermin.world.quest.OutworldBattleQuest\" (field difficulty (int 2)))"))
				.deserialize();

		assertEquals(2, quest.getDifficulty());
	}

	private void assertCompletionReward(int difficulty, long expectedExperience, long expectedCopper) {
		DefaultQuestImpl quest = new TestQuest(difficulty);
		RecordingPlayer player = new RecordingPlayer();

		quest.startQuest(player);
		quest.completeQuest(player);
		quest.completeQuest(player);

		assertEquals(expectedExperience, player.experienceAwarded);
		assertEquals(expectedCopper * Money.Coin.COPPER.getValue(), player.money.getValue());
		assertEquals(1, player.notices.size());
	}

	private static class TestQuest extends DefaultQuestImpl {
		TestQuest(int difficulty) {
			setDifficulty(difficulty);
		}

		@Override
		public String getTitle() {
			return "Test quest";
		}
	}

	private static class RecordingPlayer extends DummyLiving {
		private final List<Behaviour> behaviours = new ArrayList<Behaviour>();
		private final List<String> notices = new ArrayList<String>();
		private final Money money = new DefaultMoneyImpl();
		private long experienceAwarded;

		@Override
		public void addBehaviour(Behaviour behaviour) {
			behaviours.add(behaviour);
		}

		@Override
		public void removeBehaviour(Predicate<Behaviour> predicate) {
			Iterator<Behaviour> iterator = behaviours.iterator();
			while(iterator.hasNext()) {
				if(predicate.call(iterator.next()))
					iterator.remove();
			}
		}

		@Override
		public Behaviour findBehaviour(Predicate<Behaviour> predicate) {
			for(Behaviour behaviour : behaviours) {
				if(predicate.call(behaviour))
					return behaviour;
			}
			return null;
		}

		@Override
		public void addExperience(long amount) {
			experienceAwarded += amount;
		}

		@Override
		public Money getMoney() {
			return money;
		}

		@Override
		public void notice(String message) {
			notices.add(message);
		}
	}
}

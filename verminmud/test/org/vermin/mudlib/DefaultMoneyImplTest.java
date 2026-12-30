package org.vermin.mudlib;

import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMoneyImplTest {

	@Test
	public void parsesItsEmptyDescriptionAsZeroBalance() {
		DefaultMoneyImpl empty = new DefaultMoneyImpl();
		DefaultMoneyImpl restored = new DefaultMoneyImpl(empty.getDescription());

		assertTrue(restored.isEmpty());
		assertEquals(0, restored.getValue());
	}

	@Test
	public void formatsInventoryMoneyAsExactCopperEquivalent() {
		DefaultMoneyImpl money = new DefaultMoneyImpl();
		money.add(Money.Coin.GOLD, 1);
		money.add(Money.Coin.SILVER, 1);
		money.add(Money.Coin.BRASS, 1);
		money.add(Money.Coin.TIN, 5);

		assertEquals("1 gold, 1 silver, 1 brass, 5 tin coins (150.15 copper total)",
				DefaultPlayerImpl.formatInventoryMoney(money));
	}
}

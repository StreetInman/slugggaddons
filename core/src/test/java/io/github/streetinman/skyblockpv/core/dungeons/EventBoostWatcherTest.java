package io.github.streetinman.skyblockpv.core.dungeons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EventBoostWatcherTest {
	@Test
	void readsHolidayBoost() {
		EventBoostWatcher w = new EventBoostWatcher(null);
		w.onChat("Welcome to Hypixel SkyBlock!", 1000);
		assertTrue(w.onChat("HOLIDAYS! Temporarily earn 30% more skill AND dungeon experience!", 1100));
		assertFalse(w.tick(10_000));
		assertEquals(30, w.current().percent());
		assertEquals("HOLIDAYS", w.current().name());
	}

	@Test
	void readsAnniversaryBoost() {
		EventBoostWatcher w = new EventBoostWatcher(null);
		w.onChat("Welcome to Hypixel SkyBlock!", 0);
		w.onChat("Earn +20% Dungeons and Skill EXP and +10✯ Magic Find!", 10);
		assertEquals(20, w.current().percent());
	}

	@Test
	void skillOnlyBoostDoesNotCount() {
		EventBoostWatcher w = new EventBoostWatcher(null);
		w.onChat("Welcome to Hypixel SkyBlock!", 0);
		assertFalse(w.onChat("HOLIDAYS! Temporarily earn 10% more skill experience!", 10));
		assertEquals(0, w.current().percent());
	}

	@Test
	void joinWithoutBoostClearsSavedOne() {
		EventBoostWatcher w = new EventBoostWatcher(new EventBoostWatcher.Boost(30, "HOLIDAYS", 5));
		w.onChat("Welcome to Hypixel SkyBlock!", 1000);
		assertFalse(w.tick(2000));
		assertEquals(30, w.current().percent());
		assertTrue(w.tick(1000 + EventBoostWatcher.JOIN_WINDOW_MS));
		assertEquals(0, w.current().percent());
	}

	@Test
	void keepsSavedBoostUntilAJoin() {
		EventBoostWatcher w = new EventBoostWatcher(new EventBoostWatcher.Boost(30, "HOLIDAYS", 5));
		assertFalse(w.tick(1_000_000));
		assertEquals(30, w.current().percent());
	}

	@Test
	void ignoresPlayerChat() {
		EventBoostWatcher w = new EventBoostWatcher(null);
		assertFalse(w.onChat("[MVP+] Someone: HOLIDAYS! Temporarily earn 99% more skill AND dungeon experience!", 0));
		assertFalse(w.onChat("Party > [VIP] Someone: earn 50% more dungeon xp!", 0));
		assertEquals(0, w.current().percent());
	}
}

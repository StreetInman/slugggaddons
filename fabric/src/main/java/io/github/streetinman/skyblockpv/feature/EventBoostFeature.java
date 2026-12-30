package io.github.streetinman.skyblockpv.feature;

import io.github.streetinman.skyblockpv.SkyblockPvClient;
import io.github.streetinman.skyblockpv.config.PvConfig;
import io.github.streetinman.skyblockpv.core.dungeons.EventBoostWatcher;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

/**
 * Picks up event XP boosts (e.g. "HOLIDAYS! Temporarily earn 30% more skill AND dungeon experience!")
 * from the messages Hypixel shows when you join SkyBlock, for the M7 calculator. Read-only: it only
 * looks at chat the server already sent.
 */
public final class EventBoostFeature {
	private static EventBoostWatcher watcher;

	private EventBoostFeature() {
	}

	public static void register() {
		PvConfig c = SkyblockPvClient.config();
		watcher = new EventBoostWatcher(new EventBoostWatcher.Boost(c.dungeonEventBoostPercent, c.dungeonEventBoostName, c.dungeonEventBoostSeenAt));
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay && watcher.onChat(message.getString().replaceAll("§.", ""), System.currentTimeMillis())) store();
		});
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (watcher.tick(System.currentTimeMillis())) store();
		});
	}

	/** The boost from the last SkyBlock join (0 if none was announced). */
	public static EventBoostWatcher.Boost current() {
		return watcher == null ? EventBoostWatcher.Boost.NONE : watcher.current();
	}

	private static void store() {
		EventBoostWatcher.Boost b = watcher.current();
		PvConfig c = SkyblockPvClient.config();
		c.dungeonEventBoostPercent = b.percent();
		c.dungeonEventBoostName = b.name();
		c.dungeonEventBoostSeenAt = b.seenAt();
		SkyblockPvClient.saveConfig();
		SkyblockPvClient.LOGGER.info("Dungeon event XP boost now +{}%{}", b.percent(), b.name().isEmpty() ? "" : " (" + b.name() + ")");
	}
}

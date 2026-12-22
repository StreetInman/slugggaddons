package io.github.streetinman.skyblockpv.core.dungeons;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the event XP boost Hypixel announces when you join SkyBlock, since the public API doesn't
 * expose it. Known lines:
 * <ul>
 * <li>{@code HOLIDAYS! Temporarily earn 30% more skill AND dungeon experience!}</li>
 * <li>{@code Earn +20% Dungeons and Skill EXP and +10✯ Magic Find!} (anniversary)</li>
 * </ul>
 * Only boosts that name dungeons count. The lines come right after {@code Welcome to Hypixel SkyBlock!},
 * so a join whose burst has no such line means no dungeon boost is running. Changing SkyBlock lobbies
 * doesn't resend them, so the last result is kept until the next join from outside SkyBlock.
 */
public final class EventBoostWatcher {
	/** A detected boost. {@code percent} is 0 when the last join announced none. */
	public record Boost(int percent, String name, long seenAt) {
		public static final Boost NONE = new Boost(0, "", 0);
	}

	static final String WELCOME_LINE = "Welcome to Hypixel SkyBlock!";
	/** The join messages arrive together; wait this long after the welcome line before deciding. */
	static final long JOIN_WINDOW_MS = 5_000L;

	// Anchored at "<NAME>! " or "Earn", so player chat ("[MVP+] name: ...", "Party > ...") can't match.
	private static final Pattern BOOST_LINE = Pattern.compile(
			"^(?:([A-Z][A-Z0-9 ']{0,30})!\\s+)?(?:Temporarily\\s+)?earn\\s+\\+?(\\d{1,3})%\\s+(.+?)!?$",
			Pattern.CASE_INSENSITIVE);

	private long joinAt = -1;
	private boolean sawBoostInJoin;
	private Boost current;

	public EventBoostWatcher(Boost saved) {
		current = saved == null ? Boost.NONE : saved;
	}

	public Boost current() {
		return current;
	}

	/**
	 * Feeds one chat line without formatting codes.
	 *
	 * @return true if {@link #current()} changed
	 */
	public boolean onChat(String text, long now) {
		String line = text.strip();
		if (line.startsWith(WELCOME_LINE)) {
			boolean changed = settle(now);
			joinAt = now;
			sawBoostInJoin = false;
			return changed;
		}
		Matcher m = BOOST_LINE.matcher(line);
		if (!m.matches() || !m.group(3).toLowerCase(Locale.ROOT).contains("dungeon")) return false;
		sawBoostInJoin = true;
		Boost next = new Boost(Integer.parseInt(m.group(2)), m.group(1) == null ? "" : m.group(1).strip(), now);
		boolean changed = next.percent() != current.percent() || !next.name().equals(current.name());
		current = next;
		return changed;
	}

	/**
	 * Call regularly. Once the join burst is over without a dungeon boost line, the boost is cleared.
	 *
	 * @return true if {@link #current()} changed
	 */
	public boolean tick(long now) {
		return joinAt >= 0 && now - joinAt >= JOIN_WINDOW_MS && settle(now);
	}

	private boolean settle(long now) {
		if (joinAt < 0) return false;
		joinAt = -1;
		if (sawBoostInJoin) return false;
		boolean changed = current.percent() != 0;
		current = new Boost(0, "", now);
		return changed;
	}
}

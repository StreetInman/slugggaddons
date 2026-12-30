package io.github.streetinman.skyblockpv.gui;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import io.github.streetinman.skyblockpv.config.PvConfig;

/**
 * {@code /skyblockpv}: the mod's settings, one tab per area of the game. Every option here is
 * client-side; changes apply immediately and are saved when the screen closes. New tweaks go in
 * the tab for the part of the game they affect.
 */
public class SettingsScreen extends Screen {
	private static final int PANEL_WIDTH = 360;
	private static final int PANEL_HEIGHT = 220;
	private static final int COLUMN = 155;
	private static final int ROW = 22;
	private static final int WHITE = FrostTheme.TEXT;

	private enum Category {
		GENERAL("General"), GUI("GUI"), PLAYER("Player"), ANIMATIONS("Animations"), DUNGEONS("Dungeons"),
		SLAYER("Slayer"), GARDEN("Garden"), MINING("Mining"), FISHING("Fishing");

		final String label;

		Category(String label) {
			this.label = label;
		}
	}

	private static Category lastCategory = Category.GENERAL;

	private final PvConfig config;
	private final Runnable save;
	private Category category = lastCategory;
	private int left;
	private int top;
	private int col1;
	private int col2;

	/** Shows the n-th category tab. Used by the launch self-test. */
	public void showCategory(int index) {
		category = Category.values()[Math.floorMod(index, Category.values().length)];
		rebuildWidgets();
	}

	public static int categoryCount() {
		return Category.values().length;
	}

	public SettingsScreen(PvConfig config, Runnable save) {
		super(Component.literal("SlugggAddons Settings"));
		this.config = config;
		this.save = save;
	}

	@Override
	protected void init() {
		left = (width - PANEL_WIDTH) / 2;
		top = Math.max(46, (height - PANEL_HEIGHT) / 2 + 10);
		col1 = left + 6;
		col2 = left + PANEL_WIDTH - 6 - COLUMN;

		// Category tabs share the panel width.
		Category[] all = Category.values();
		int gap = 2;
		int x = left;
		int each = (PANEL_WIDTH - gap * (all.length - 1)) / all.length;
		for (int i = 0; i < all.length; i++) {
			Category c = all[i];
			int w = i == all.length - 1 ? left + PANEL_WIDTH - x : each;
			addRenderableWidget(Button.builder(Component.literal(c.label), b -> {
				category = c;
				lastCategory = c;
				rebuildWidgets();
			}).bounds(x, top - 22, w, 16).build()).active = c != category;
			x += w + gap;
		}

		int y = top + 22;
		switch (category) {
			case GENERAL -> {
				addRenderableWidget(Button.builder(Component.literal("Open item browser"), b -> io.github.streetinman.skyblockpv.compat.Compat.setScreen(
						new ItemBrowserScreen(this, ""))).bounds(col1, y, COLUMN, 20).build());
			}
			case GUI -> {
				PvConfig.Gui gui = config.gui;
				addRenderableWidget(toggle(col1, y, "Model + summary in /pv", () -> gui.showSidebar, () -> gui.showSidebar = !gui.showSidebar));
				List<String> tabs = PvScreen.tabLabels();
				addRenderableWidget(Button.builder(Component.literal("/pv opens on: " + gui.defaultTab), b -> {
					int i = tabs.indexOf(gui.defaultTab);
					gui.defaultTab = tabs.get((i + 1) % tabs.size());
					b.setMessage(Component.literal("/pv opens on: " + gui.defaultTab));
				}).bounds(col2, y, COLUMN, 20).build());
			}
			case PLAYER -> {
				PvConfig.PlayerModel model = config.playerModel;
				addRenderableWidget(new Slider(col1, y, "Width (X)", -3.0, 3.0, 0.05, () -> model.scaleX, v -> model.scaleX = v, times()));
				addRenderableWidget(new Slider(col1, y + ROW, "Height (Y)", -3.0, 3.0, 0.05, () -> model.scaleY, v -> model.scaleY = v, times()));
				addRenderableWidget(new Slider(col1, y + 2 * ROW, "Depth (Z)", -3.0, 3.0, 0.05, () -> model.scaleZ, v -> model.scaleZ = v, times()));
				addRenderableWidget(toggle(col2, y, "Other players too", () -> model.includeOtherPlayers,
						() -> model.includeOtherPlayers = !model.includeOtherPlayers));
				addRenderableWidget(Button.builder(Component.literal("Reset size"), b -> {
					model.reset();
					rebuildWidgets();
				}).bounds(col2, y + ROW, COLUMN, 20).build());
			}
			case ANIMATIONS -> {
				PvConfig.ItemAnimations anim = config.itemAnimations;
				addRenderableWidget(toggle(col1, y, "Item animations", () -> anim.enabled, () -> anim.enabled = !anim.enabled));
				addRenderableWidget(new Slider(col1, y + ROW, "Item size", 0.25, 2.0, 0.05, () -> anim.scale, v -> anim.scale = v, times()));
				addRenderableWidget(new Slider(col1, y + 2 * ROW, "Swing speed", 0.25, 3.0, 0.05, () -> anim.swingSpeed, v -> anim.swingSpeed = v, times()));
				addRenderableWidget(toggle(col1, y + 3 * ROW, "Skip equip animation", () -> anim.noEquipAnimation,
						() -> anim.noEquipAnimation = !anim.noEquipAnimation));
				addRenderableWidget(Button.builder(Component.literal("Reset animations"), b -> {
					anim.reset();
					rebuildWidgets();
				}).bounds(col1, y + 5 * ROW, COLUMN, 20).build());
				addRenderableWidget(new Slider(col2, y, "Offset X", -1.5, 1.5, 0.05, () -> anim.offsetX, v -> anim.offsetX = v, fixed(2)));
				addRenderableWidget(new Slider(col2, y + ROW, "Offset Y", -1.5, 1.5, 0.05, () -> anim.offsetY, v -> anim.offsetY = v, fixed(2)));
				addRenderableWidget(new Slider(col2, y + 2 * ROW, "Offset Z", -1.5, 1.5, 0.05, () -> anim.offsetZ, v -> anim.offsetZ = v, fixed(2)));
				addRenderableWidget(new Slider(col2, y + 3 * ROW, "Rotate X", -180, 180, 5, () -> anim.rotationX, v -> anim.rotationX = v, degrees()));
				addRenderableWidget(new Slider(col2, y + 4 * ROW, "Rotate Y", -180, 180, 5, () -> anim.rotationY, v -> anim.rotationY = v, degrees()));
				addRenderableWidget(new Slider(col2, y + 5 * ROW, "Rotate Z", -180, 180, 5, () -> anim.rotationZ, v -> anim.rotationZ = v, degrees()));
			}
			case DUNGEONS -> {
				addRenderableWidget(new Slider(col1, y, "Team share", 0.1, 0.5, 0.05, () -> config.dungeonTeamShare,
						v -> config.dungeonTeamShare = v, v -> String.format(Locale.ROOT, "%.0f%%", v * 100)));
				// Starts at the detected event boost; drag to 0 to see runs without it. Back on the
				// detected value means Auto again.
				int detected = io.github.streetinman.skyblockpv.feature.EventBoostFeature.current().percent();
				addRenderableWidget(new Slider(col1, y + ROW, "Event boost", 0, 100, 1,
						() -> config.dungeonGlobalBoostOverride < 0 ? detected : config.dungeonGlobalBoostOverride,
						v -> config.dungeonGlobalBoostOverride = Math.round(v) == detected ? -1 : v,
						v -> String.format(Locale.ROOT, "+%.0f%%", v) + (Math.round(v) == detected && detected > 0 ? " (event)" : "")));
				addRenderableWidget(new Slider(col1, y + 2 * ROW, "Extra class XP", 0, 50, 1, () -> config.dungeonExtraClassBoostPercent,
						v -> config.dungeonExtraClassBoostPercent = v, v -> String.format(Locale.ROOT, "+%.0f%%", v)));
				addRenderableWidget(new Slider(col2, y, "Graduate", -1, 10, 1, () -> config.dungeonGraduateLevel,
						v -> config.dungeonGraduateLevel = (int) v, autoOrLevel()));
				addRenderableWidget(new Slider(col2, y + ROW, "Explorer", -1, 10, 1, () -> config.dungeonExplorerLevel,
						v -> config.dungeonExplorerLevel = (int) v, autoOrLevel()));

			}
			case SLAYER -> {
				PvConfig.Slayer slayer = config.slayer;
				addRenderableWidget(toggle(col1, y, "Slayer tracker", () -> slayer.enabled, () -> slayer.enabled = !slayer.enabled));
				addRenderableWidget(toggle(col1, y + ROW, "Show on screen", () -> slayer.showHud, () -> slayer.showHud = !slayer.showHud));
				addRenderableWidget(toggle(col1, y + 2 * ROW, "Only during quest", () -> slayer.hudOnlyDuringQuest,
						() -> slayer.hudOnlyDuringQuest = !slayer.hudOnlyDuringQuest));
				addRenderableWidget(Button.builder(Component.literal("Shows: " + slayer.mode().label), b -> {
					slayer.mode = slayer.mode().next();
					b.setMessage(Component.literal("Shows: " + slayer.mode.label));
				}).bounds(col1, y + 3 * ROW, COLUMN, 20).build());
				addRenderableWidget(Button.builder(Component.literal("Session: " + slayer.sessionRule().label), b -> {
					slayer.sessionRule = slayer.sessionRule().next();
					b.setMessage(Component.literal("Session: " + slayer.sessionRule.label));
				}).bounds(col1, y + 4 * ROW, COLUMN, 20).build());
				addRenderableWidget(Button.builder(Component.literal("Reset shown tracker"), b -> {
					var tracker = io.github.streetinman.skyblockpv.feature.SlayerTrackerFeature.tracker();
					if (tracker != null) {
						tracker.reset(slayer.mode(), System.currentTimeMillis());
						io.github.streetinman.skyblockpv.feature.SlayerTrackerFeature.save();
					}
					b.setMessage(Component.literal("§aReset " + slayer.mode().label));
				}).bounds(col1, y + 5 * ROW, COLUMN, 20).build());
				addRenderableWidget(new Slider(col2, y, "New day at", 0, 23, 1, () -> slayer.resetHour,
						v -> slayer.resetHour = (int) v, v -> String.format(Locale.ROOT, "%02.0f:00", v)));
				addRenderableWidget(new Slider(col2, y + ROW, "Break length", 5, 240, 5, () -> slayer.breakMinutes,
						v -> slayer.breakMinutes = (int) v, v -> String.format(Locale.ROOT, "%.0f min", v)));
				addRenderableWidget(new Slider(col2, y + 2 * ROW, "Items shown", 1, 30, 1, () -> slayer.maxItems,
						v -> slayer.maxItems = (int) v, fixed(0)));
				addRenderableWidget(new Slider(col2, y + 3 * ROW, "Position X", 0, 100, 1, () -> slayer.hudX,
						v -> slayer.hudX = v, v -> String.format(Locale.ROOT, "%.0f%%", v)));
				addRenderableWidget(new Slider(col2, y + 4 * ROW, "Position Y", 0, 100, 1, () -> slayer.hudY,
						v -> slayer.hudY = v, v -> String.format(Locale.ROOT, "%.0f%%", v)));
			}
			default -> {
			}
		}

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 - 75, top + PANEL_HEIGHT + 6, 150, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		// Frost window around title, tabs, panel and Done; every button/slider is repainted on top.
		FrostTheme.window(g, left - 8, top - 42, PANEL_WIDTH + 16, PANEL_HEIGHT + 42 + 32);
		FrostTheme.card(g, left, top, PANEL_WIDTH, PANEL_HEIGHT);
		for (var child : children()) {
			if (child instanceof net.minecraft.client.gui.components.AbstractWidget w) FrostTheme.paint(g, font, w);
		}
		FrostTheme.centered(g, font, "§lSlugggAddons", width / 2, top - 35, FrostTheme.ACCENT);
		g.text(font, category.label, col1, top + 8, FrostTheme.ACCENT_2, false);
		int y = top + PANEL_HEIGHT - 50;
		for (String line : notes()) {
			g.centeredText(font, line, left + PANEL_WIDTH / 2, y, WHITE);
			y += 11;
		}
	}

	/** Short help under each category's options. */
	private List<String> notes() {
		return switch (category) {
			case GENERAL -> List.of("§7/pv <player> (/spv, /sbpv) · /sbitems for items",
					"§7Every setting is client-side and changes only", "§7what you see. Nothing is sent to the server.");
			case GUI -> List.of("§7How the /pv window looks.");
			case PLAYER -> List.of("§7Stretch the drawn model on each axis. Negative", "§7height turns it upside down. Your hitbox and",
					"§7movement don't change; only you see it.");
			case ANIMATIONS -> List.of("§7First-person item position, size and swing.", "§726.3: swing speed can only be faster.");
			case DUNGEONS -> List.of("§7M7 calculator. Graduate/Explorer: Auto reads the", "§7profile's shards; set a level if it's wrong.",
					"§7Event boost starts at the one Hypixel announced;",
					"§7drag to 0 to see runs without it (resets on restart).",
					"§7Team share: XP classes you didn't play get.");
			case SLAYER -> List.of("§7Session: when it starts over (\"After a break\" uses", "§7Break length; days start at \"New day at\").",
					"§7/slayertracker [sven|rev|tara|eman|blaze|vamp]", "§7/slayertracker mode · /slayertracker reset <mode>");
			case GARDEN, MINING, FISHING -> List.of("§7No " + category.label.toLowerCase(Locale.ROOT) + " tweaks yet.");
		};
	}

	@Override
	public void removed() {
		save.run();
		super.removed();
	}

	private Button toggle(int x, int y, String label, BooleanSupplier get, Runnable flip) {
		return Button.builder(toggleLabel(label, get.getAsBoolean()), b -> {
			flip.run();
			b.setMessage(toggleLabel(label, get.getAsBoolean()));
		}).bounds(x, y, COLUMN, 20).build();
	}

	private static Component toggleLabel(String label, boolean on) {
		return Component.literal(label + ": " + (on ? "§aON" : "§cOFF"));
	}

	private static DoubleFunction<String> times() {
		return v -> String.format(Locale.ROOT, "%.2fx", v);
	}

	private static DoubleFunction<String> fixed(int decimals) {
		return v -> String.format(Locale.ROOT, "%." + decimals + "f", v);
	}

	private static DoubleFunction<String> degrees() {
		return v -> String.format(Locale.ROOT, "%.0f°", v);
	}

	private static DoubleFunction<String> autoOrLevel() {
		return v -> v < 0 ? "Auto" : String.format(Locale.ROOT, "%.0f", v);
	}

	/** A slider over [min, max] that snaps to {@code step} and writes straight into the config. */
	private static final class Slider extends AbstractSliderButton implements FrostTheme.Valued {
		private final String label;
		private final double min;
		private final double max;
		private final double step;
		private final DoubleConsumer setter;
		private final DoubleFunction<String> format;

		Slider(int x, int y, String label, double min, double max, double step, DoubleSupplier getter, DoubleConsumer setter,
				DoubleFunction<String> format) {
			super(x, y, COLUMN, 20, Component.empty(), (Math.clamp(getter.getAsDouble(), min, max) - min) / (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.step = step;
			this.setter = setter;
			this.format = format;
			updateMessage();
		}

		private double current() {
			double raw = min + value * (max - min);
			return Math.clamp(Math.round(raw / step) * step, min, max);
		}

		@Override
		public double fraction() {
			return value;
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(label + ": " + format.apply(current())));
		}

		@Override
		protected void applyValue() {
			setter.accept(current());
		}
	}
}

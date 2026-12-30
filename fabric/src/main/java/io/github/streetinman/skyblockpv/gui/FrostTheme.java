package io.github.streetinman.skyblockpv.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * "Frost Slate" look shared by /pv and the settings screen: a rounded slate window with a thin
 * teal border, slate cards, pill tabs and rounded item slots. Vanilla buttons and sliders are kept
 * for their behaviour and painted over in this style after they draw.
 */
public final class FrostTheme {
	public static final int BORDER = 0xFF3FB8A8;
	public static final int WINDOW = 0xF2172126;
	public static final int WINDOW_2 = 0xFF1D2A30;
	public static final int CARD = 0xFF203038;
	public static final int CARD_HOVER = 0xFF2A3E47;
	public static final int CARD_BORDER = 0xFF2B3F48;
	public static final int TEXT = 0xFFE9F3F2;
	public static final int MUTED = 0xFF9DB4B6;
	public static final int ACCENT = 0xFF4FD1C1;
	public static final int ACCENT_2 = 0xFFF2A65A;
	public static final int ON_ACCENT = 0xFF0E1417;
	public static final int TAB_TEXT = 0xFFB9CDCF;
	public static final int SHADOW = 0x66000000;

	/** Implemented by sliders so the theme can draw the knob where the value is (0..1). */
	public interface Valued {
		double fraction();
	}

	private FrostTheme() {
	}

	/** A filled rectangle with corners rounded to radius {@code r}, drawn row by row. */
	public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) return;
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		if (r == 0) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		for (int i = 0; i < r; i++) {
			double d = r - i - 0.5;
			int inset = (int) Math.round(r - Math.sqrt(Math.max(0, (double) r * r - d * d)));
			g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
		}
		g.fill(x, y + r, x + w, y + h - r, color);
	}

	/** A rounded box with a 1px outline. */
	public static void outlined(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int fill, int outline) {
		rounded(g, x, y, w, h, r, outline);
		rounded(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
	}

	/** The outer window: soft shadow, teal border, slate fill. */
	public static void window(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		rounded(g, x - 1, y + 2, w + 2, h + 2, 7, SHADOW);
		outlined(g, x, y, w, h, 7, WINDOW, BORDER);
	}

	/** A card inside the window. */
	public static void card(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		outlined(g, x, y, w, h, 4, WINDOW_2, CARD_BORDER);
	}

	/** One item slot; hovered slots get a teal outline. */
	public static void slot(GuiGraphicsExtractor g, int x, int y, int size, boolean hovered) {
		outlined(g, x, y, size, size, 2, CARD, hovered ? ACCENT : CARD_BORDER);
	}

	/** A rounded progress bar: teal, orange once maxed. */
	public static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, double progress, boolean maxed) {
		rounded(g, x, y, w, h, h / 2, CARD);
		int filled = (int) Math.round(w * Math.max(0, Math.min(1, progress)));
		if (filled > 0) rounded(g, x, y, Math.max(filled, Math.min(w, h)), h, h / 2, maxed ? ACCENT_2 : ACCENT);
	}

	/**
	 * Paints a vanilla button or slider in the Frost style on top of what vanilla drew. An inactive
	 * button is the selected tab/choice, so it is filled teal.
	 */
	public static void paint(GuiGraphicsExtractor g, Font font, AbstractWidget w) {
		if (!w.visible) return;
		if (!(w instanceof AbstractButton) && !(w instanceof AbstractSliderButton)) return;
		int x = w.getX(), y = w.getY(), width = w.getWidth(), height = w.getHeight();
		boolean hovered = w.isHovered();
		String label = w.getMessage().getString();
		int textY = y + (height - 8) / 2;
		if (w instanceof Valued valued) {
			outlined(g, x, y, width, height, height / 2, CARD, hovered ? ACCENT : CARD_BORDER);
			double f = Math.max(0, Math.min(1, valued.fraction()));
			int knob = Math.min(8, height - 4);
			int kx = x + 2 + (int) Math.round(f * (width - 4 - knob));
			if (kx + knob / 2 > x + 3) rounded(g, x + 2, y + 2, kx + knob / 2 - x - 2, height - 4, (height - 4) / 2, 0x553FB8A8);
			rounded(g, kx, y + 2, knob, height - 4, knob / 2, ACCENT);
			centered(g, font, label, x + width / 2, textY, TEXT);
			return;
		}
		if (!w.isActive()) {
			rounded(g, x, y, width, height, height / 2, ACCENT);
			centered(g, font, strip(label), x + width / 2, textY, ON_ACCENT);
			return;
		}
		outlined(g, x, y, width, height, height / 2, hovered ? CARD_HOVER : CARD, hovered ? ACCENT : CARD_BORDER);
		centered(g, font, label, x + width / 2, textY, hovered ? TEXT : TAB_TEXT);
	}

	/** Centered text without a shadow (shadows look muddy on the teal fill). */
	public static void centered(GuiGraphicsExtractor g, Font font, String text, int cx, int y, int color) {
		g.text(font, text, cx - font.width(text) / 2, y, color, false);
	}

	private static String strip(String s) {
		return s.replaceAll("§.", "");
	}
}

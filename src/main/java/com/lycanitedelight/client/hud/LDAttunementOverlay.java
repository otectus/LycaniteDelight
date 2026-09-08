package com.lycanitedelight.client.hud;

import com.lycanitedelight.client.PalateClientState;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.ArrayList;
import java.util.List;

/**
 * Elemental-attunement HUD (spec §4). Lists each element the player has palate in, with its
 * value and tier, reading the client cache pushed by the server ({@link PalateClientState}).
 * Tiers use the server thresholds, which Forge syncs to the client. Toggle + corner are client
 * config ({@code enableAttunementHud}, {@code attunementHudAnchor}).
 *
 * <p>Client-unverified in CI (no client runs here) — compile + review only.
 */
public final class LDAttunementOverlay implements IGuiOverlay {
    public static final LDAttunementOverlay INSTANCE = new LDAttunementOverlay();

    private static final int PAD = 4;
    private static final int LINE = 10;

    /** Short palate names matching the tooltip vocabulary, in LDElements order. */
    private static final String[] LABELS = {"Fire", "Frost", "Tide", "Shade", "Toxin", "Verdant", "Hive"};

    private LDAttunementOverlay() {}

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        if (!LDConfig.CLIENT.enableAttunementHud.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (!LDConfig.SERVER.enableElementalAttunement.get()) return;

        float[] palate = PalateClientState.palate();
        if (palate.length == 0) return;

        int t1 = LDConfig.SERVER.attunementThresholdT1.get();
        int t2 = Math.max(t1, LDConfig.SERVER.attunementThresholdT2.get());
        LDElements[] elements = LDElements.values();

        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (int i = 0; i < elements.length && i < palate.length; i++) {
            float v = palate[i];
            if (v <= 0f) continue;
            int tier = v >= t2 ? 2 : v >= t1 ? 1 : 0;
            String label = i < LABELS.length ? LABELS[i] : elements[i].id;
            lines.add(label + " " + (int) v + (tier > 0 ? " (T" + tier + ")" : ""));
            colors.add(tier >= 2 ? 0xFFD700 : tier == 1 ? 0xFFFF55 : 0xAAAAAA);
        }
        if (lines.isEmpty()) return;

        Font font = mc.font;
        int blockH = lines.size() * LINE;
        boolean right = LDConfig.CLIENT.attunementHudAnchor.get() == LDConfig.HudAnchor.TOP_RIGHT
                || LDConfig.CLIENT.attunementHudAnchor.get() == LDConfig.HudAnchor.BOTTOM_RIGHT;
        boolean bottom = LDConfig.CLIENT.attunementHudAnchor.get() == LDConfig.HudAnchor.BOTTOM_LEFT
                || LDConfig.CLIENT.attunementHudAnchor.get() == LDConfig.HudAnchor.BOTTOM_RIGHT;

        int y0 = bottom ? height - PAD - blockH : PAD;
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            int tw = font.width(text);
            int x = right ? width - PAD - tw : PAD;
            g.drawString(font, text, x, y0 + i * LINE, colors.get(i), true);
        }
    }
}

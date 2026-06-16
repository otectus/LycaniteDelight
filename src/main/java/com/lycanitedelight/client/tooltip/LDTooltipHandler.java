package com.lycanitedelight.client.tooltip;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Injects dark-culinary flavor lines into tooltips for LD items (spec §3, §11).
 * Client-only, gated by {@code showButcheryTooltips}. Flavor strings live in lang so
 * they stay translatable; missing keys are skipped rather than shown raw.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDTooltipHandler {
    private LDTooltipHandler() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!LDConfig.CLIENT.showButcheryTooltips.get()) return;

        ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
        if (id == null || !LycaniteDelight.MOD_ID.equals(id.getNamespace())) return;

        String key = "tooltip.lycanitesdelight." + id.getPath() + ".flavor";
        if (I18n.exists(key)) {
            event.getToolTip().add(Component.translatable(key)
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }

        // Elemental palate hint on cuisine foods (spec §4.3).
        if (LDConfig.CLIENT.showDietTooltips.get()) {
            for (com.lycanitedelight.registry.LDElements e : com.lycanitedelight.registry.LDElements.values()) {
                if (event.getItemStack().is(e.cuisineTag())) {
                    event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.palate." + e.id)
                            .withStyle(ChatFormatting.BLUE));
                    break;
                }
            }
        }

        // Field-dressing quality grade (spec §6.1), read from item NBT.
        var nbt = event.getItemStack().getTag();
        if (nbt != null && nbt.contains("ld_quality") && LDConfig.CLIENT.showButcheryTooltips.get()) {
            int q = nbt.getInt("ld_quality");
            String qk = q >= 2 ? "tooltip.lycanitesdelight.quality.pristine"
                               : "tooltip.lycanitesdelight.quality.prime";
            event.getToolTip().add(Component.translatable(qk).withStyle(ChatFormatting.GOLD));
        }
    }
}

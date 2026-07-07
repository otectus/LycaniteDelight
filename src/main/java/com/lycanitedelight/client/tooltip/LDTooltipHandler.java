package com.lycanitedelight.client.tooltip;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDElements;
import com.lycanitedelight.util.LDTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Injects dark-culinary flavor lines into tooltips for LD items (spec §3, §11).
 * Client-only. Each tooltip block has its own config toggle: flavor lines
 * ({@code showFlavorTooltips}), palate hints ({@code showDietTooltips}), and
 * butchery quality grades ({@code showButcheryTooltips}). Flavor strings live in
 * lang so they stay translatable; missing keys are skipped rather than shown raw.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDTooltipHandler {
    private LDTooltipHandler() {}

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
        if (id == null) return;

        // Favorite-food hint (spec §17.5) — favorites tags span FD/vanilla items too,
        // so this runs before the namespace gate below.
        if (LDConfig.CLIENT.showCreatureFoodHints.get()) {
            for (TagKey<Item> fav : LDTags.Favorites.ALL) {
                if (event.getItemStack().is(fav)) {
                    String creature = fav.location().getPath().substring("favorites/".length());
                    event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.favorite." + creature)
                            .withStyle(ChatFormatting.GREEN));
                    break;
                }
            }
        }

        if (!LycaniteDelight.MOD_ID.equals(id.getNamespace())) return;

        if (LDConfig.CLIENT.showFlavorTooltips.get()) {
            String key = "tooltip.lycanitesdelight." + id.getPath() + ".flavor";
            if (I18n.exists(key)) {
                event.getToolTip().add(Component.translatable(key)
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            }
        }

        // Elemental palate hint on cuisine foods (spec §4.3). Only edible items can
        // actually build palate, so inedible tag members (glaze, reduction) show nothing.
        if (LDConfig.CLIENT.showDietTooltips.get() && event.getItemStack().getItem().isEdible()) {
            for (LDElements e : LDElements.values()) {
                if (event.getItemStack().is(e.cuisineTag())) {
                    event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.palate." + e.id)
                            .withStyle(ChatFormatting.BLUE));
                    break;
                }
            }
        }

        // Event-platter counter-buff hint (spec §5.2).
        if (LDConfig.CLIENT.showEventFoodHints.get()) {
            String buffKey = "tooltip.lycanitesdelight." + id.getPath() + ".buff";
            if (I18n.exists(buffKey)) {
                event.getToolTip().add(Component.translatable(buffKey).withStyle(ChatFormatting.AQUA));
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

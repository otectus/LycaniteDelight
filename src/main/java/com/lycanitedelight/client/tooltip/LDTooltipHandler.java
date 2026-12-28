package com.lycanitedelight.client.tooltip;

import com.lycanitedelight.LycaniteDelight;
import com.lycanitedelight.client.PalateClientState;
import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.content.block.FeastGeometry;
import com.lycanitedelight.registry.LDElements;
import com.lycanitedelight.util.LDTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Injects culinary lore, Lycanites diet hints, elemental palate hints, event-buff hints,
 * creature favorites, and butchery quality grades into item tooltips (spec §3, §11).
 * Client-only. Each tooltip block is independently config-gated.
 */
@Mod.EventBusSubscriber(modid = LycaniteDelight.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LDTooltipHandler {
    private LDTooltipHandler() {}

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PalateClientState.clear();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return;

        // Favorite-food hints (spec §17.5) — span FD/vanilla/LM items too.
        if (LDConfig.CLIENT.showCreatureFoodHints.get()) {
            for (TagKey<Item> fav : LDTags.Favorites.ALL) {
                if (stack.is(fav)) {
                    String creature = fav.location().getPath().substring("favorites/".length());
                    event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.favorite." + creature)
                            .withStyle(ChatFormatting.GREEN));
                }
            }
        }

        // Diet & Elemental Palate hints — span LD, Lycanites hero foods, and FD foods.
        if (LDConfig.CLIENT.showDietTooltips.get()) {
            List<String> dietNames = new ArrayList<>();
            for (TagKey<Item> diet : LDTags.Diets.ALL) {
                if (stack.is(diet)) {
                    String path = diet.location().getPath(); // diets/<name>_fd
                    String name = path.substring("diets/".length(), path.length() - "_fd".length());
                    dietNames.add(I18n.get("tooltip.lycanitesdelight.diet." + name));
                }
            }
            if (!dietNames.isEmpty()) {
                event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.diets",
                                String.join(", ", dietNames))
                        .withStyle(ChatFormatting.DARK_GREEN));
            }

            if (stack.getItem().isEdible() || isFeastItem(id)) {
                for (LDElements e : LDElements.values()) {
                    if (stack.is(e.cuisineTag())) {
                        event.getToolTip().add(Component.translatable("tooltip.lycanitesdelight.palate." + e.id)
                                .withStyle(ChatFormatting.BLUE));
                    }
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

        // Event-platter / feast counter-buff hint (spec §5.2).
        if (LDConfig.CLIENT.showEventFoodHints.get()) {
            String buffKey = "tooltip.lycanitesdelight." + id.getPath() + ".buff";
            if (I18n.exists(buffKey)) {
                event.getToolTip().add(Component.translatable(buffKey).withStyle(ChatFormatting.AQUA));
            }
        }

        // Field-dressing quality grade (spec §6.1), read from item NBT.
        var nbt = stack.getTag();
        if (nbt != null && nbt.contains("ld_quality") && LDConfig.CLIENT.showButcheryTooltips.get()) {
            int q = nbt.getInt("ld_quality");
            if (q > 0) {
                String qk = q >= 2 ? "tooltip.lycanitesdelight.quality.pristine"
                                   : "tooltip.lycanitesdelight.quality.prime";
                event.getToolTip().add(Component.translatable(qk).withStyle(ChatFormatting.GOLD));
            }
        }
    }

    private static boolean isFeastItem(ResourceLocation id) {
        return LycaniteDelight.MOD_ID.equals(id.getNamespace()) && FeastGeometry.NAMES.contains(id.getPath());
    }
}

package com.lycanitedelight.loot;

import com.lycanitedelight.config.LDConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Field-dressing butchery (spec §6, §8.1). On a knife kill of a tagged creature (matched by
 * the GLM JSON's loot conditions — no Lycanites import), adds a quality-graded prepared cut
 * plus a chance of a creature byproduct. Quality rides on the item's {@code ld_quality} NBT
 * (MC 1.20.1 has no data components). Config-gated by {@code enableButcheryLoot}.
 */
public class ButcheryModifier extends LootModifier {
    /** forge:tools/knives — same gate the cutting recipes use. */
    private static final TagKey<Item> KNIVES =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "tools/knives"));

    public static final Codec<ButcheryModifier> CODEC = RecordCodecBuilder.create(inst ->
            LootModifier.codecStart(inst).and(inst.group(
                    ForgeRegistries.ITEMS.getCodec().fieldOf("bonus").forGetter(m -> m.bonus),
                    ForgeRegistries.ITEMS.getCodec().fieldOf("byproduct").forGetter(m -> m.byproduct),
                    Codec.FLOAT.fieldOf("byproduct_chance").forGetter(m -> m.byproductChance)
            )).apply(inst, ButcheryModifier::new));

    private final Item bonus;
    private final Item byproduct;
    private final float byproductChance;

    public ButcheryModifier(LootItemCondition[] conditions, Item bonus, Item byproduct, float byproductChance) {
        super(conditions);
        this.bonus = bonus;
        this.byproduct = byproduct;
        this.byproductChance = byproductChance;
    }

    @NotNull
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!LDConfig.SERVER.enableButcheryLoot.get()) return loot;
        ItemStack tool = ctx.getParamOrNull(LootContextParams.TOOL);
        if (tool == null || !tool.is(KNIVES)) return loot;
        double mult = LDConfig.SERVER.knifeLootMultiplier.get();

        ItemStack cut = new ItemStack(bonus);
        int quality = qualityFromTool(tool, ctx);
        if (quality > 0) cut.getOrCreateTag().putInt("ld_quality", quality);
        loot.add(cut);

        if (byproductChance > 0f && ctx.getRandom().nextFloat() < byproductChance * mult) {
            loot.add(new ItemStack(byproduct));
        }
        return loot;
    }

    private static int qualityFromTool(ItemStack tool, LootContext ctx) {
        int q = 0;
        if (tool.getItem() instanceof TieredItem ti) {
            Tier t = ti.getTier();
            if (t.getLevel() >= 3) q = 2;        // diamond/netherite -> pristine
            else if (t.getLevel() >= 2) q = 1;   // iron -> prime
        }
        if (q < 2 && ctx.getRandom().nextFloat() < 0.15f) q++; // fortune-ish jitter
        return q;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}

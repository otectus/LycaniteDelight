package com.lycanitedelight.loot;

import com.lycanitedelight.config.LDConfig;
import com.lycanitedelight.registry.LDTriggers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Dungeon pantry loot (spec §5.7, §8.2). Adds a small, themed portion of food to a chest
 * whose loot-table id matches the GLM JSON's {@link net.minecraftforge.common.loot.LootTableIdCondition}
 * (no structure/entity class imported — matching is data-only). Lycanites 0.0.9-alpha ships
 * no dungeon/chest loot tables, so the shipped conditions target vanilla dungeon-family
 * chests (datapacks can retarget onto Lycanites tables once the alpha adds them). Low counts,
 * config-gated by {@code enableDungeonFoodLoot} — food reduces attrition, not danger (§14).
 */
public class LDPantryModifier extends LootModifier {
    public static final Codec<LDPantryModifier> CODEC = RecordCodecBuilder.create(inst ->
            LootModifier.codecStart(inst).and(inst.group(
                    ForgeRegistries.ITEMS.getCodec().fieldOf("food").forGetter(m -> m.food),
                    Codec.FLOAT.fieldOf("chance").forGetter(m -> m.chance),
                    Codec.INT.fieldOf("max_extra").forGetter(m -> m.maxExtra)
            )).apply(inst, LDPantryModifier::new));

    private final Item food;
    private final float chance;
    private final int maxExtra; // 0 => always exactly one when it fires

    public LDPantryModifier(LootItemCondition[] conditions, Item food, float chance, int maxExtra) {
        super(conditions);
        this.food = food;
        this.chance = chance;
        this.maxExtra = maxExtra;
    }

    @NotNull
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        if (!LDConfig.SERVER.enableDungeonFoodLoot.get()) return loot;
        if (ctx.getRandom().nextFloat() >= chance) return loot;
        int count = 1 + (maxExtra > 0 ? ctx.getRandom().nextInt(maxExtra + 1) : 0);
        loot.add(new ItemStack(food, count));
        if (ctx.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof ServerPlayer sp) {
            LDTriggers.PANTRY_LOOT_FOUND.trigger(sp);
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}

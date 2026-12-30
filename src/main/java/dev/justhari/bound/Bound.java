package dev.justhari.bound;

import java.util.WeakHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

public final class Bound extends Enchantment implements ModInitializer {
    private final WeakHashMap<ServerPlayer, State> states = new WeakHashMap<>();

    public Bound() {
        super(Rarity.VERY_RARE, EnchantmentCategory.ARMOR_FEET, new EquipmentSlot[]{EquipmentSlot.FEET});
    }

    @Override public int getMaxLevel() { return 3; }
    @Override public int getMinCost(int level) { return 15 + 9 * (level - 1); }
    @Override public int getMaxCost(int level) { return getMinCost(level) + 50; }
    @Override public boolean isTreasureOnly() { return true; }
    @Override public boolean isTradeable() { return false; }
    @Override public boolean isDiscoverable() { return false; }
    @Override protected boolean checkCompatibility(Enchantment other) {
        return other != Enchantments.FALL_PROTECTION && super.checkCompatibility(other);
    }
    @Override public int getDamageProtection(int level, DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? 2 * level : 0;
    }

    @Override public void onInitialize() {
        Registry.register(BuiltInRegistries.ENCHANTMENT, new ResourceLocation("bound", "bound"), this);
        LootTableEvents.MODIFY.register((resources, manager, id, builder, source) -> {
            if (source.isBuiltin() && id.equals(new ResourceLocation("minecraft:chests/ancient_city"))) {
                builder.pool(LootPool.lootPool()
                    .when(LootItemRandomChanceCondition.randomChance(0.125f))
                    .add(LootItem.lootTableItem(Items.BOOK)
                        .apply(EnchantRandomlyFunction.randomEnchantment().withEnchantment(this))).build());
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) tickPlayer(p);
        });
    }

    private static final class State {
        int used, delay, grounded;
        boolean groundSneak;
    }

    private void tickPlayer(ServerPlayer p) {
        State state = states.computeIfAbsent(p, key -> new State());
        if (state.delay > 0) state.delay--;
        if (p.onGround()) {
            if (++state.grounded >= 2) state.used = 0;
            state.groundSneak = p.isShiftKeyDown();
            return;
        }
        state.grounded = 0;
        if (!p.isShiftKeyDown()) {
            state.groundSneak = false;
            return;
        }
        if (state.groundSneak || state.delay > 0 || p.isSpectator() || !p.isAlive()
                || p.getAbilities().flying || p.isPassenger() || p.onClimbable()
                || p.isInWater() || p.isInLava() || p.getFoodData().getFoodLevel() <= 6) return;
        int level = EnchantmentHelper.getItemEnchantmentLevel(this, p.getItemBySlot(EquipmentSlot.FEET));
        if (state.used >= Math.min(3, level)) return;
        state.used++;
        state.delay = 7;
        var velocity = p.getDeltaMovement();
        p.setDeltaMovement(velocity.x, 0.6, velocity.z);
        p.hurtMarked = true;
        p.fallDistance = 0;
        var world = p.serverLevel();
        world.playSound(null, p.blockPosition(), SoundEvents.SLIME_JUMP, SoundSource.PLAYERS, 1, 0.8f);
        world.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 20, 0.4, 0.2, 0.4, 0);
        world.sendParticles(ParticleTypes.POOF, p.getX(), p.getY()+1, p.getZ(), 50, 0.3, 0.2, 0.3, 0.1);
    }
}

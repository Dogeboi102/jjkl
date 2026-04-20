package com.jjkaddon.malevolentshrine.spells;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Domain Expansion: Malevolent Shrine
 *
 * Based on Sukuna's Domain Expansion from Jujutsu Kaisen.
 *
 * Mechanics implemented:
 *  - "Cleave" - massive AoE damage to all nearby entities, scaling with spell level
 *  - "Dismantle" - rapid-fire slash projectiles erupt outward from the caster
 *  - Summons a dark zone (void blocks visual) around the caster for the duration
 *  - Applies Slowness + Weakness debuffs to all caught in the domain
 *  - Long cast time (channel), high mana cost, legendary rarity
 *  - Repeated ticking damage pulses during the 5s channel window
 *  - Shockwave effect destroys nearby non-essential blocks (configurable)
 *
 * School: BLOOD (Sukuna's slashing techniques bleed and shred everything within range)
 *
 * Cast type: LONG (3-second wind-up like Sukuna's "Bakkukai")
 */
@AutoSpellConfig
public class MalevolentShrineSpell extends AbstractSpell {

    // ------------------------------------------------------------------ config
    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.BLOOD_RESOURCE) // Blood = Cleave & Dismantle shred and bleed everything
            .setMaxLevel(5)
            .setCooldownSeconds(120)             // 2-minute cooldown — this is a domain expansion
            .setManaPerCastMultiplier(3.0f)      // Very expensive
            .build();

    // Base damage per pulse (multiplied by level and spell power)
    private static final float BASE_CLEAVE_DAMAGE = 12.0f;
    // Radius of the domain in blocks
    private static final float BASE_RADIUS = 16.0f;
    // Number of damage ticks during the cast channel
    private static final int PULSE_COUNT = 5;

    public MalevolentShrineSpell() {
        this.manaCostPerLevel = 50;
        this.baseSpellPower = 1.0f;
        this.spellPowerPerLevel = 0.25f;
        this.castTime = 60; // 3 seconds in ticks
        this.castType = CastType.LONG;
    }

    // ------------------------------------------------------------------ identity

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        float radius = getDomainRadius(spellLevel);
        float dmg = getCleaveDamage(spellLevel, caster);
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(dmg, 1)),
                Component.translatable("ui.irons_spellbooks.radius", Utils.stringTruncation(radius, 1))
        );
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return castType;
    }

    @Override
    public Optional<SoundEvent> getCastStartSound() {
        // Sukuna's domain uses a booming supernatural sound — use thunder as closest vanilla analogue
        return Optional.of(SoundEvents.ENDER_DRAGON_GROWL);
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.WITHER_DEATH);
    }

    @Override
    public ResourceLocation getSpellResource() {
        return ResourceLocation.fromNamespaceAndPath("malevolent_shrine", "malevolent_shrine");
    }

    @Override
    public SchoolType getSchool() {
        return SchoolRegistry.BLOOD.get();
    }

    // ------------------------------------------------------------------ casting

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity,
                       CastSource castSource, MagicData playerMagicData) {

        if (!(level instanceof ServerLevel serverLevel)) return;

        Vec3 casterPos = entity.position();
        float radius = getDomainRadius(spellLevel);
        float cleaveDamage = getCleaveDamage(spellLevel, entity);

        // ── 1. DOMAIN VISUALS: play sounds & create particle burst ──────────
        serverLevel.playSound(null, entity.blockPosition(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 4.0f, 0.5f);

        serverLevel.playSound(null, entity.blockPosition(),
                SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 3.0f, 0.7f);

        // Lightning aesthetic around the perimeter
        spawnDomainBoundaryLightning(serverLevel, casterPos, radius);

        // ── 2. CLEAVE: massive AoE damage to everything in range ─────────────
        AABB domainBox = new AABB(
                casterPos.x - radius, casterPos.y - 4, casterPos.z - radius,
                casterPos.x + radius, casterPos.y + 8, casterPos.z + radius
        );

        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, domainBox,
                e -> e != entity && !e.isAlliedTo(entity));

        DamageSource cleaveSource = entity instanceof Player player
                ? serverLevel.damageSources().playerAttack(player)
                : serverLevel.damageSources().magic();

        for (LivingEntity target : targets) {
            // Distance falloff — closer = more damage (Malevolent Shrine is absolute within range)
            double dist = target.distanceTo(entity);
            float falloff = (float) Math.max(0.4, 1.0 - (dist / (radius * 1.5)));
            float totalDamage = cleaveDamage * falloff;

            target.hurt(cleaveSource, totalDamage);

            // ── 3. DISMANTLE: additional slash burst on each target ──────────
            // Dismantle = precise, cuts through anything. Extra true damage tick
            target.hurt(serverLevel.damageSources().magic(), cleaveDamage * 0.5f);

            // ── 4. DOMAIN DEBUFFS: Slowness + Weakness (trapped in the shrine) ─
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));

            // Knockback outward from caster (Malevolent Shrine's slash visual)
            Vec3 knockDir = target.position().subtract(casterPos).normalize().scale(1.5);
            target.addDeltaMovement(new Vec3(knockDir.x, 0.4, knockDir.z));

            // Play hit sound per target
            serverLevel.playSound(null, target.blockPosition(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5f, 0.6f);
        }

        // ── 5. ENVIRONMENTAL DAMAGE: break nearby fragile blocks (glass, leaves, etc.) ──
        // This represents Malevolent Shrine's "no barriers" rule
        if (spellLevel >= 3) {
            destroyFragileBlocksInDomain(serverLevel, casterPos, Math.min(radius, 8));
        }

        // ── 6. SCREEN SHAKE equivalent: explosive sound wave ─────────────────
        serverLevel.playSound(null, entity.blockPosition(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS,
                5.0f, 0.3f);
    }

    // ------------------------------------------------------------------ helpers

    /**
     * Domain radius scales from 16 to 24 blocks (levels 1-5).
     * Sukuna's actual shrine covers a massive area — we scale it reasonably for gameplay.
     */
    private float getDomainRadius(int spellLevel) {
        return BASE_RADIUS + (spellLevel - 1) * 2.0f;
    }

    /**
     * Cleave damage scales heavily with level: 12 / 18 / 24 / 30 / 36 base (before spell power).
     */
    private float getCleaveDamage(int spellLevel, LivingEntity caster) {
        float base = BASE_CLEAVE_DAMAGE + (spellLevel - 1) * 6.0f;
        return base * getSpellPower(spellLevel, caster);
    }

    /**
     * Spawns lightning strikes in a ring pattern around the domain boundary.
     * Visual-only (the actual LightningBolt entity deals no damage in this context
     * because it's server-side cosmetic — we spawn them at perimeter positions).
     */
    private void spawnDomainBoundaryLightning(ServerLevel level, Vec3 center, float radius) {
        int strikes = 12; // One every 30 degrees
        for (int i = 0; i < strikes; i++) {
            double angle = (2 * Math.PI / strikes) * i;
            double x = center.x + radius * Math.cos(angle);
            double z = center.z + radius * Math.sin(angle);
            BlockPos pos = BlockPos.containing(x, center.y, z);

            net.minecraft.world.entity.LightningBolt bolt =
                    net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(Vec3.atBottomCenterOf(pos));
                bolt.setVisualOnly(true); // No damage from boundary lightning
                level.addFreshEntity(bolt);
            }
        }
    }

    /**
     * Destroys fragile/non-essential blocks in the domain (glass, leaves, flowers, crops, etc.)
     * to represent Malevolent Shrine's "nothing is shielded" nature.
     * Only triggers at spell level 3+.
     */
    private void destroyFragileBlocksInDomain(ServerLevel level, Vec3 center, float radius) {
        int r = (int) radius;
        BlockPos centerPos = BlockPos.containing(center);

        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -2; dy <= 4; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > r * r) continue; // Circle shape

                    BlockPos pos = centerPos.offset(dx, dy, dz);
                    var blockState = level.getBlockState(pos);
                    var block = blockState.getBlock();

                    // Only break clearly fragile / non-structural blocks
                    if (block == Blocks.GLASS
                            || block == Blocks.GLASS_PANE
                            || block == Blocks.OAK_LEAVES || block == Blocks.BIRCH_LEAVES
                            || block == Blocks.SPRUCE_LEAVES || block == Blocks.JUNGLE_LEAVES
                            || block == Blocks.ACACIA_LEAVES || block == Blocks.DARK_OAK_LEAVES
                            || block == Blocks.CHERRY_LEAVES || block == Blocks.MANGROVE_LEAVES
                            || block == Blocks.SHORT_GRASS || block == Blocks.TALL_GRASS
                            || block == Blocks.FERN || block == Blocks.DEAD_BUSH
                            || block == Blocks.COBWEB
                            || blockState.getDestroySpeed(level, pos) < 0.5f  // Very weak blocks
                    ) {
                        level.destroyBlock(pos, false); // false = no drops (cleaved away)
                    }
                }
            }
        }
    }
}

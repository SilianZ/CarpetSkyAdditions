package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.TraderCamelHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.npc.WanderingTraderSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(WanderingTraderSpawner.class)
public abstract class WanderingTraderSpawnerMixin {
    @Unique
    private int currentSpawnTimer;

    @Shadow
    private int spawnChance;

    @Shadow
    private int tickDelay;

    @Shadow
    @Final
    private ServerLevelData serverLevelData;

    @Shadow
    private int spawnDelay;

    @Shadow
    @Final
    private RandomSource random;

    @Shadow
    protected abstract boolean spawn(ServerLevel Silian_level);

    @Unique
    private boolean usesDefaultSettings() {
        return SkyAdditionsSettings.wanderingTraderSpawnRate == 24000
                && SkyAdditionsSettings.maxWanderingTraderSpawnChance == 0.075;
    }

    // For some reason vanilla has 2 probability guards that do nothing but makes the chance not be able to go above 0.1
    // Merging these two checks will slightly change the chance of resetting the spawn chance when no players are online
    @Redirect(method = "spawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
    private int skipSecondChanceCheck(RandomSource random, int Silian_bound) {
        return 100 < spawnChance ? 0 : random.nextInt(Silian_bound);
    }

    @Unique
    private boolean hasEnoughSpace(BlockGetter Silian_level, BlockPos Silian_pos) {
        for (BlockPos Silian_blockPos : BlockPos.betweenClosed(Silian_pos.offset(-1, 0, -1), Silian_pos.offset(1, 2, 1))) {
            if (!Silian_level.getBlockState(Silian_blockPos)
                    .getCollisionShape(Silian_level, Silian_blockPos)
                    .isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Inject(
            method = "spawn",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/npc/WanderingTraderSpawner;hasEnoughSpace(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"),
            cancellable = true,
            locals = LocalCapture.CAPTURE_FAILSOFT)
    private void spawnTrader(
            ServerLevel Silian_serverLevel,
            CallbackInfoReturnable<Boolean> Silian_cir,
            Player Silian_player,
            BlockPos Silian_playerPos,
            int Silian_i,
            PoiManager Silian_poiManager,
            Optional<BlockPos> Silian_optional,
            BlockPos Silian_playerOrMeetingPos,
            BlockPos Silian_spawnPos) {
        if (!TraderCamelHelper.tradersRideCamelsAt(Silian_serverLevel, Silian_spawnPos)) {
            return;
        }

        if (hasEnoughSpace(Silian_serverLevel, Silian_spawnPos)) {
            if (Silian_serverLevel.getBiome(Silian_spawnPos).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
                Silian_cir.setReturnValue(false);
                return;
            }

            Camel Silian_traderCamel = EntityType.CAMEL.spawn(Silian_serverLevel, Silian_spawnPos, MobSpawnType.EVENT);
            if (Silian_traderCamel != null) {
                WanderingTrader Silian_wanderingTrader = EntityType.WANDERING_TRADER.create(Silian_serverLevel);
                if (Silian_wanderingTrader != null) {
                    serverLevelData.setWanderingTraderId(Silian_wanderingTrader.getUUID());
                    Silian_wanderingTrader.setDespawnDelay(48000);

                    Silian_traderCamel.equipSaddle(null);
                    Silian_wanderingTrader.moveTo(
                            Silian_traderCamel.getX(), Silian_traderCamel.getY(), Silian_traderCamel.getZ(), Silian_traderCamel.getYRot(), 0.0F);
                    Silian_wanderingTrader.startRiding(Silian_traderCamel, true);
                    Silian_wanderingTrader.setWanderTarget(Silian_playerOrMeetingPos);
                    Silian_wanderingTrader.restrictTo(Silian_playerOrMeetingPos, 16);
                    Silian_serverLevel.addFreshEntity(Silian_wanderingTrader);
                    Silian_cir.setReturnValue(true);
                    return;
                }
                Silian_cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void tick(
            ServerLevel Silian_level, boolean Silian_spawnMonsters, boolean Silian_spawnAnimals, CallbackInfoReturnable<Integer> Silian_cir) {
        // Ensure we don't make changes when the settings are default
        // It should be the same, but it's safer to just use the vanilla version
        if (usesDefaultSettings()) {
            return;
        }

        Silian_cir.setReturnValue(0);

        if (!Silian_level.getGameRules().getBoolean(GameRules.RULE_DO_TRADER_SPAWNING)) {
            return;
        }

        // Cut the timer short if necessary
        if (SkyAdditionsSettings.wanderingTraderSpawnRate < spawnDelay) {
            spawnDelay = SkyAdditionsSettings.wanderingTraderSpawnRate;
            currentSpawnTimer = Math.min(1200, spawnDelay);
            tickDelay = currentSpawnTimer;
        }

        if (--tickDelay > 0) {
            return;
        }

        spawnDelay -= currentSpawnTimer;

        boolean Silian_trySpawn = spawnDelay <= 0;

        spawnDelay = Silian_trySpawn ? SkyAdditionsSettings.wanderingTraderSpawnRate : spawnDelay;
        currentSpawnTimer = Math.min(1200, spawnDelay);
        tickDelay = currentSpawnTimer;

        serverLevelData.setWanderingTraderSpawnDelay(spawnDelay);

        if (Silian_trySpawn && Silian_level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            // Bound changed for high spawn chances b/c the 90% chance for trySpawn to fail is removed
            if (random.nextInt(100 < spawnChance ? 1000 : 100) < spawnChance && spawn(Silian_level)) {
                spawnChance = 25;
                Silian_cir.setReturnValue(1);
            } else {
                spawnChance = Mth.clamp(spawnChance + 25, 25, (int)
                        Math.round(SkyAdditionsSettings.maxWanderingTraderSpawnChance * 1000d));
            }

            serverLevelData.setWanderingTraderSpawnChance(spawnChance);
        }
    }
}

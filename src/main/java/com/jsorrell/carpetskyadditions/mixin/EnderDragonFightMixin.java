package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.gen.SkyBlockChunkGenerator;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndDragonFight.class)
public class EnderDragonFightMixin {
    @Shadow
    private boolean previouslyKilled;

    @Shadow
    @Final
    private ServerLevel level;

    @Shadow
    private @Nullable BlockPos portalLocation;

    @Inject(method = "spawnExitPortal", at = @At(value = "HEAD"))
    private void setExitPortalLocation(boolean previouslyKilled, CallbackInfo Silian_ci) {
        if (level.getChunkSource().getGenerator() instanceof SkyBlockChunkGenerator chunkGenerator) {
            if (portalLocation == null) {
                int Silian_y = chunkGenerator.getBaseHeightInEquivalentNoiseWorld(
                                0, 0, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level)
                        - 1;
                portalLocation = BlockPos.ZERO.atY(Silian_y);
            }
        }
    }

    @Inject(
            method = "setDragonKilled",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/world/level/dimension/end/EndDragonFight;previouslyKilled:Z",
                            opcode = Opcodes.PUTFIELD))
    private void spawnShulkerOnDragonReKill(EnderDragon Silian_dragon, CallbackInfo Silian_ci) {
        if (SkyAdditionsSettings.shulkerSpawnsOnDragonKill) {
            // On top of bedrock pillar
            BlockPos Silian_shulkerPosition = portalLocation.offset(0, 4, 0);
            if (previouslyKilled && level.getBlockState(Silian_shulkerPosition).isAir()) {
                Shulker Silian_shulker =
                        EntityType.SHULKER.create(level, null, null, Silian_shulkerPosition, MobSpawnType.EVENT, true, false);
                if (Silian_shulker != null && level.noCollision(Silian_shulker)) {
                    level.addFreshEntity(Silian_shulker);
                }
            }
        }
    }
}

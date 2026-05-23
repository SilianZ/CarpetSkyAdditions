package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.config.SkyAdditionsConfig;
import com.jsorrell.carpetskyadditions.gen.SkyBlockChunkGenerator;
import com.jsorrell.carpetskyadditions.gen.feature.SkyAdditionsConfiguredFeatures;
import com.jsorrell.carpetskyadditions.settings.Fixers;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import com.jsorrell.carpetskyadditions.settings.SkyBlockDefaults;
import java.io.IOException;
import java.nio.file.Path;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

// Lower priority to ensure loadWorld mixin is called before carpet loads the settings
@Mixin(value = MinecraftServer.class, priority = 999)
public abstract class MinecraftServerMixin {
    @Shadow
    @Final
    protected WorldData worldData;

    @Shadow
    public abstract Path getWorldPath(LevelResource Silian_worldSavePath);

    @Shadow
    @Final
    private LayeredRegistryAccess<RegistryLayer> registries;

    @Inject(method = "loadLevel", at = @At("HEAD"))
    private void fixSettingsFile(CallbackInfo Silian_ci) {
        Path Silian_worldSavePath = getWorldPath(LevelResource.ROOT);
        // Fix existing settings
        try {
            Fixers.fixSettings(Silian_worldSavePath);
        } catch (IOException Silian_e) {
            SkyAdditionsSettings.LOG.error("Failed to update config", Silian_e);
        }

        // Write defaults
        SkyAdditionsConfig Silian_config =
                AutoConfig.getConfigHolder(SkyAdditionsConfig.class).get();
        if (Silian_config.autoEnableDefaultSettings
                && registries
                                .compositeAccess()
                                .registryOrThrow(Registries.LEVEL_STEM)
                                .getOrThrow(LevelStem.OVERWORLD)
                                .generator()
                        instanceof SkyBlockChunkGenerator
                && !worldData.overworldData().isInitialized()) {
            try {
                SkyBlockDefaults.writeDefaults(Silian_worldSavePath);
            } catch (IOException Silian_e) {
                SkyAdditionsSettings.LOG.error("Failed write default configs", Silian_e);
            }
        }
    }

    @Inject(
            method = "setInitialSpawn",
            locals = LocalCapture.CAPTURE_FAILHARD,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/storage/ServerLevelData;setSpawn(Lnet/minecraft/core/BlockPos;F)V",
                            ordinal = 1,
                            shift = At.Shift.AFTER),
            cancellable = true)
    private static void generateSpawnPlatform(
            ServerLevel Silian_level,
            ServerLevelData Silian_levelData,
            boolean Silian_bonusChest,
            boolean Silian_debugWorld,
            CallbackInfo Silian_ci,
            ServerChunkCache Silian_serverChunkManager,
            ChunkPos Silian_spawnChunk,
            int Silian_spawnHeight) {
        ServerChunkCache Silian_chunkManager = Silian_level.getChunkSource();
        ChunkGenerator Silian_chunkGenerator = Silian_chunkManager.getGenerator();
        if (!(Silian_chunkGenerator instanceof SkyBlockChunkGenerator)) return;
        BlockPos Silian_worldSpawn = Silian_spawnChunk.getMiddleBlockPosition(Silian_spawnHeight);

        WorldgenRandom Silian_random = new WorldgenRandom(new LegacyRandomSource(0));
        Silian_random.setLargeFeatureSeed(Silian_level.getSeed(), Silian_spawnChunk.x, Silian_spawnChunk.z);

        Holder.Reference<ConfiguredFeature<?, ?>> spawnPlatformFeature = Silian_level.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getHolderOrThrow(SkyAdditionsConfiguredFeatures.SPAWN_PLATFORM);

        if (!spawnPlatformFeature.value().place(Silian_level, Silian_chunkGenerator, Silian_random, Silian_worldSpawn)) {
            SkyAdditionsSettings.LOG.error("Couldn't generate spawn platform");
        }

        Silian_ci.cancel();
    }
}

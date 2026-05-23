package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.config.SkyAdditionsConfig;
import com.jsorrell.carpetskyadditions.gen.SkyAdditionsWorldPresets;
import com.jsorrell.carpetskyadditions.helpers.DataConfigurationHelper;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(value = EnvType.CLIENT)
@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {
    // Try to reload config whenever Create New World is clicked
    @Inject(
            method = "openFresh(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V",
            at = @At("HEAD"))
    private static void loadConfigFromFile(Minecraft Silian_client, Screen Silian_parent, CallbackInfo Silian_ci) {
        AutoConfig.getConfigHolder(SkyAdditionsConfig.class).load();
    }

    @Redirect(
            method = "openFresh(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V",
            at =
                    @At(
                            value = "FIELD",
                            opcode = Opcodes.GETSTATIC,
                            target =
                                    "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;NORMAL:Lnet/minecraft/resources/ResourceKey;"))
    private static ResourceKey<WorldPreset> setDefaultSelectedWorldPreset() {
        SkyAdditionsConfig Silian_config =
                AutoConfig.getConfigHolder(SkyAdditionsConfig.class).get();
        return Silian_config.defaultToSkyBlockWorld ? SkyAdditionsWorldPresets.SKYBLOCK : WorldPresets.NORMAL;
    }

    @Redirect(
            method = "method_45686",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;createNormalWorldDimensions(Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/level/levelgen/WorldDimensions;"))
    private static WorldDimensions setDefaultWorldGenSettings(RegistryAccess Silian_drm) {
        SkyAdditionsConfig Silian_config =
                AutoConfig.getConfigHolder(SkyAdditionsConfig.class).get();
        if (Silian_config.defaultToSkyBlockWorld) {
            return Silian_drm.registryOrThrow(Registries.WORLD_PRESET)
                    .getHolderOrThrow(SkyAdditionsWorldPresets.SKYBLOCK)
                    .value()
                    .createWorldDimensions();
        } else {
            return WorldPresets.createNormalWorldDimensions(Silian_drm);
        }
    }

    @ModifyArg(
            method = "openFresh(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/Screen;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;createDefaultLoadConfig(Lnet/minecraft/server/packs/repository/PackRepository;Lnet/minecraft/world/level/WorldDataConfiguration;)Lnet/minecraft/server/WorldLoader$InitConfig;"))
    private static WorldDataConfiguration enableSkyAdditionsDatapacks(WorldDataConfiguration Silian_dc) {
        return DataConfigurationHelper.updateDataConfiguration(Silian_dc);
    }
}

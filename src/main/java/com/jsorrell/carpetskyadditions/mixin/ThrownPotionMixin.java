package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeepslateConversionHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ThrownPotion.class)
public abstract class ThrownPotionMixin extends ThrowableItemProjectile {
    @Shadow
    protected abstract boolean isLingering();

    public ThrownPotionMixin(EntityType<? extends ThrowableItemProjectile> Silian_entityType, Level Silian_level) {
        super(Silian_entityType, Silian_level);
    }

    @Inject(
            method = "onHit",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/alchemy/PotionUtils;getMobEffects(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"),
            locals = LocalCapture.CAPTURE_FAILSOFT)
    private void onThickPotionCollision(HitResult Silian_hitResult, CallbackInfo Silian_ci, ItemStack Silian_stack, Potion Silian_potion) {
        if (SkyAdditionsSettings.renewableDeepslateFromSplash) {
            if (Silian_potion == DeepslateConversionHelper.CONVERSION_POTION) {
                Vec3 Silian_hitPos = Silian_hitResult.getType() == HitResult.Type.BLOCK ? Silian_hitResult.getLocation() : position();
                if (isLingering()) {
                    // Create the cloud b/c vanilla doesn't when there are no potion effects
                    AreaEffectCloud Silian_cloud = new AreaEffectCloud(level(), Silian_hitPos.x(), Silian_hitPos.y(), Silian_hitPos.z());
                    Silian_cloud.setRadius(3.0f);
                    Silian_cloud.setWaitTime(10);
                    Silian_cloud.setRadiusPerTick(-Silian_cloud.getRadius() / Silian_cloud.getDuration());
                    Silian_cloud.setPotion(Silian_potion);
                    CompoundTag Silian_nbt = Silian_stack.getTag();
                    if (Silian_nbt != null && Silian_nbt.contains("CustomPotionColor", Tag.TAG_ANY_NUMERIC)) {
                        Silian_cloud.setFixedColor(Silian_nbt.getInt("CustomPotionColor"));
                    }
                    level().addFreshEntity(Silian_cloud);
                } else {
                    DeepslateConversionHelper.convertDeepslateAtSplash(level(), Silian_hitPos);
                }
            }
        }
    }
}

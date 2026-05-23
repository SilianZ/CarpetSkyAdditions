package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeepslateConversionHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net/minecraft/core/dispenser/DispenseItemBehavior$27")
public class DispensePotionBehaviorMixin {
    @Inject(method = "execute", at = @At(value = "HEAD"), cancellable = true)
    private void addDeepslateConversionBehavior(
            BlockSource Silian_pointer, ItemStack Silian_stack, CallbackInfoReturnable<ItemStack> Silian_cir) {
        if (SkyAdditionsSettings.doRenewableDeepslate) {
            if (PotionUtils.getPotion(Silian_stack) == DeepslateConversionHelper.CONVERSION_POTION) {
                ServerLevel Silian_level = Silian_pointer.getLevel();
                BlockPos Silian_dispenserPos = Silian_pointer.getPos();
                Direction Silian_dispenserFacing = Silian_pointer.getBlockState().getValue(DispenserBlock.FACING);
                BlockPos Silian_targetPos = Silian_dispenserPos.relative(Silian_dispenserFacing);
                if (DeepslateConversionHelper.convertDeepslateWithBottle(Silian_level, Silian_targetPos, Silian_dispenserPos)) {
                    Silian_cir.setReturnValue(new ItemStack(Items.GLASS_BOTTLE));
                }
            }
        }
    }
}

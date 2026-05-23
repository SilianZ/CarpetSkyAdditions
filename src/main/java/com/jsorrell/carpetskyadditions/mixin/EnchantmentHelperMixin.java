package com.jsorrell.carpetskyadditions.mixin;

import static com.jsorrell.carpetskyadditions.helpers.SkyAdditionsEnchantmentHelper.SWIFT_SNEAK_ENCHANTABLE_TAG;

import com.jsorrell.carpetskyadditions.helpers.SkyAdditionsEnchantmentHelper;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(
            method = "getAvailableEnchantmentResults",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"),
            locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void forceAllowSwiftSneak(
            int Silian_modifiedEnchantingLevel,
            ItemStack Silian_stack,
            boolean Silian_allowTreasure,
            CallbackInfoReturnable<List<EnchantmentInstance>> Silian_cir,
            List<EnchantmentInstance> Silian_enchantmentList,
            Item Silian_item) {
        if (Silian_stack.hasTag() && Silian_stack.getTag().contains(SWIFT_SNEAK_ENCHANTABLE_TAG)) {
            if (Enchantments.SWIFT_SNEAK.category.canEnchant(Silian_stack.getItem()) || Silian_stack.is(Items.BOOK)) {
                for (int Silian_level = 3; 1 <= Silian_level; --Silian_level) {
                    if (SkyAdditionsEnchantmentHelper.getSwiftSneakMinCost(Silian_level) <= Silian_modifiedEnchantingLevel
                            && Silian_modifiedEnchantingLevel <= SkyAdditionsEnchantmentHelper.getSwiftSneakMaxCost(Silian_level)) {
                        Silian_enchantmentList.add(new EnchantmentInstance(Enchantments.SWIFT_SNEAK, Silian_level));
                        break;
                    }
                }
            }
        }
    }
}

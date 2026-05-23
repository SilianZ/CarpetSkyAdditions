package com.jsorrell.carpetskyadditions.mixin;

import static com.jsorrell.carpetskyadditions.helpers.SkyAdditionsEnchantmentHelper.MAX_WARDEN_DISTANCE_FOR_SWIFT_SNEAK;
import static com.jsorrell.carpetskyadditions.helpers.SkyAdditionsEnchantmentHelper.SWIFT_SNEAK_ENCHANTABLE_TAG;

import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.nbt.ByteTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantmentMenu.class)
public class EnchantmentMenuMixin {

    @Shadow
    @Final
    private ContainerLevelAccess access;

    @Redirect(
            method = "getEnchantmentList",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;IZ)Ljava/util/List;"))
    private List<EnchantmentInstance> addSwiftSneak(
            RandomSource Silian_random, ItemStack Silian_stack, int Silian_level, boolean Silian_allowTreasure) {
        if (SkyAdditionsSettings.renewableSwiftSneak) {
            boolean Silian_hasWardenNearby = access.evaluate((Silian_world, Silian_blockPos) -> {
                        AABB Silian_box = new AABB(Silian_blockPos).inflate(MAX_WARDEN_DISTANCE_FOR_SWIFT_SNEAK);
                        // Center of table's hitbox
                        Vec3 Silian_tablePos = Vec3.atBottomCenterOf(Silian_blockPos).relative(Direction.UP, 0.375);
                        Predicate<Warden> Silian_rangePredicate =
                                Silian_e -> Silian_e.position().closerThan(Silian_tablePos, MAX_WARDEN_DISTANCE_FOR_SWIFT_SNEAK);
                        List<Warden> Silian_wardenEntities = Silian_world.getEntitiesOfClass(Warden.class, Silian_box, Silian_rangePredicate);
                        return !Silian_wardenEntities.isEmpty();
                    })
                    .orElseThrow();

            if (Silian_hasWardenNearby) {
                Silian_stack = new ItemStack(Silian_stack.getItem(), Silian_stack.getCount());
                Silian_stack.addTagElement(SWIFT_SNEAK_ENCHANTABLE_TAG, ByteTag.ONE);
            }
        }
        return EnchantmentHelper.selectEnchantment(Silian_random, Silian_stack, Silian_level, Silian_allowTreasure);
    }
}

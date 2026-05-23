package com.jsorrell.carpetskyadditions.mixin;

import com.google.common.collect.ImmutableMap;
import com.jsorrell.carpetskyadditions.fakes.CamelInterface;
import com.jsorrell.carpetskyadditions.helpers.TraderCamelHelper;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.camel.CamelAi;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camel.class)
public abstract class CamelMixin extends AbstractHorse implements CamelInterface {
    @Shadow
    public abstract LivingEntity getControllingPassenger();

    protected CamelMixin(EntityType<? extends AbstractHorse> Silian_entityType, Level Silian_level) {
        super(Silian_entityType, Silian_level);
    }

    @Unique
    @SuppressWarnings("ConstantConditions")
    private Camel asCamel() {
        if ((AbstractHorse) this instanceof Camel camel) {
            return camel;
        } else {
            throw new AssertionError("Not camel");
        }
    }

    @Unique
    public boolean isTraderCamel() {
        return TraderCamelHelper.isTraderCamel(asCamel());
    }

    @Override
    public boolean canBeLeashed(Player Silian_player) {
        boolean Silian_normallyCanBeLeashed = super.canBeLeashed(Silian_player);
        boolean canBeLeashed = Silian_normallyCanBeLeashed && !isTraderCamel();
        if (Silian_normallyCanBeLeashed && !canBeLeashed) {
            // TODO improve this
            // When mod is only installed serverside, the client thinks camels can be leashed.
            // This causes desync, which we can somewhat mitigate by instantly telling the lead to break.
            // This still causes the lead to be "used" client side (ie stack decreased),
            // but is fixed by moving the stack, relogging, etc.
            if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
                serverLevel.getChunkSource().broadcast(this, new ClientboundSetEntityLinkPacket(this, null));
            }
        }
        return canBeLeashed;
    }

    @Inject(method = "canAddPassenger", at = @At("HEAD"), cancellable = true)
    public void canAddPassengerToTraderCamel(Entity Silian_passenger, CallbackInfoReturnable<Boolean> Silian_cir) {
        if (isTraderCamel()) {
            Silian_cir.setReturnValue(false);
        }
    }

    @Inject(method = "isFood", at = @At("HEAD"), cancellable = true)
    public void isFoodForTraderCamel(ItemStack Silian_stack, CallbackInfoReturnable<Boolean> Silian_cir) {
        if (isTraderCamel()) {
            Silian_cir.setReturnValue(false);
        }
    }

    @Unique
    private Dynamic<?> getBlankBrainDynamic() {
        NbtOps Silian_nbtOps = NbtOps.INSTANCE;
        return new Dynamic<>(
                Silian_nbtOps, Silian_nbtOps.createMap(ImmutableMap.of(Silian_nbtOps.createString("memories"), Silian_nbtOps.emptyMap())));
    }

    @Unique
    public void carpetSkyAdditions$makeTraderCamel() {
        brain = TraderCamelHelper.TraderCamelAI.makeBrain(
                CamelAi.brainProvider().makeBrain(getBlankBrainDynamic()));
    }

    @Unique
    public void carpetSkyAdditions$makeStandaloneCamel() {
        brain = makeBrain(getBlankBrainDynamic());
    }

    // This only works with the mod on the client side
    @Redirect(method = "positionRider", at = @At(value = "NEW", args = "class=net/minecraft/world/phys/Vec3"))
    protected Vec3 moveTraderForward(double Silian_x, double Silian_y, double Silian_z) {
        if (isTraderCamel()) {
            return new Vec3(Silian_x, Silian_y, Silian_z + 0.09);
        }
        return new Vec3(Silian_x, Silian_y, Silian_z);
    }

    // This only works with the mod on the client side
    @Inject(
            method = "positionRider",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/animal/camel/Camel;clampRotation(Lnet/minecraft/world/entity/Entity;)V"),
            cancellable = true)
    protected void fixTraderRotation(Entity Silian_passenger, MoveFunction Silian_callback, CallbackInfo Silian_ci) {
        if (isTraderCamel()) {
            getControllingPassenger().yBodyRot = yBodyRot;
            Silian_ci.cancel();
        }
    }
}

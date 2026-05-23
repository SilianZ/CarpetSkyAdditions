package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.fakes.CamelInterface;
import com.jsorrell.carpetskyadditions.helpers.TraderCamelHelper;
import com.jsorrell.carpetskyadditions.helpers.WanderingTraderHelper;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin extends AbstractVillager {
    @Shadow
    protected abstract void registerGoals();

    public WanderingTraderMixin(EntityType<? extends AbstractVillager> Silian_entityType, Level Silian_level) {
        super(Silian_entityType, Silian_level);
    }

    @Unique
    @SuppressWarnings("ConstantConditions")
    private WanderingTrader asTrader() {
        if ((AbstractVillager) this instanceof WanderingTrader Silian_wanderingTrader) {
            return Silian_wanderingTrader;
        } else {
            throw new AssertionError("Not wandering trader");
        }
    }

    @Redirect(
            method = "updateTrades",
            at =
                    @At(
                            value = "FIELD",
                            opcode = Opcodes.GETSTATIC,
                            target =
                                    "Lnet/minecraft/world/entity/npc/VillagerTrades;WANDERING_TRADER_TRADES:Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;"))
    private Int2ObjectMap<VillagerTrades.ItemListing[]> getTrades() {
        return WanderingTraderHelper.getTrades();
    }

    @Override
    // This only works with the mod on the client side
    public double getMyRidingOffset() {
        return TraderCamelHelper.isMountedTrader(asTrader()) ? -0.45 : super.getMyRidingOffset();
    }

    @Override
    public void remove(RemovalReason Silian_reason) {
        Camel Silian_traderCamel = TraderCamelHelper.getTraderCamel(asTrader());
        if (Silian_traderCamel != null) {
            // Despawn trader camel when trader despawns
            if (Silian_reason == RemovalReason.DISCARDED) {
                Silian_traderCamel.discard();
            }
        }
        super.remove(Silian_reason);
    }

    @Override
    public boolean startRiding(Entity Silian_vehicle, boolean Silian_force) {
        boolean Silian_success = super.startRiding(Silian_vehicle, Silian_force);
        if (Silian_success) {
            Camel Silian_traderCamel = TraderCamelHelper.getTraderCamel(asTrader());
            if (Silian_traderCamel != null) {
                ((CamelInterface) Silian_traderCamel).carpetSkyAdditions$makeTraderCamel();
                reregisterGoalsForMountedTrader();
            }
        }
        return Silian_success;
    }

    @Override
    public void stopRiding() {
        Camel Silian_traderCamel = TraderCamelHelper.getTraderCamel(asTrader());
        super.stopRiding();
        if (Silian_traderCamel != null) {
            ((CamelInterface) Silian_traderCamel).carpetSkyAdditions$makeStandaloneCamel();
            reregisterGoalsForUnmountedTrader();
        }
    }

    // Motion speeds are a multiple of the goal speed and the entity speed.
    // The camel's base speed assumes goal speed much faster than what the trader's base speed assumes.
    // In order for the trader camel to move at a reasonable speed when mounted,
    // we need to boost the trader's goal speeds significantly.
    @Unique
    private void reregisterGoalsForMountedTrader() {
        goalSelector.getRunningGoals().forEach(WrappedGoal::stop);
        double Silian_s = 8.0;
        goalSelector.removeAllGoals(Silian_g -> true);

        // Goals
        goalSelector.addGoal(
                0,
                new UseItemGoal<>(
                        this,
                        PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.INVISIBILITY),
                        SoundEvents.WANDERING_TRADER_DISAPPEARED,
                        Silian_wanderingTrader -> this.level().isNight() && !Silian_wanderingTrader.isInvisible()));
        goalSelector.addGoal(
                0,
                new UseItemGoal<>(
                        this,
                        new ItemStack(Items.MILK_BUCKET),
                        SoundEvents.WANDERING_TRADER_REAPPEARED,
                        Silian_wanderingTrader -> this.level().isDay() && Silian_wanderingTrader.isInvisible()));
        goalSelector.addGoal(1, new TraderCamelHelper.TradeWithPlayerWhileMountedGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Evoker.class, 12.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Vindicator.class, 8.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Vex.class, 8.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Pillager.class, 15.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Illusioner.class, 12.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zoglin.class, 10.0F, 0.5 * Silian_s, 0.5 * Silian_s));
        goalSelector.addGoal(1, new PanicGoal(this, 0.5 * Silian_s));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new TraderCamelHelper.MountedTraderWanderToPositionGoal(asTrader(), 2.0, 0.35 * Silian_s));
        goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35 * Silian_s));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35 * Silian_s));
        goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 1.0F));
        // Remove this to stop the trader staring at the camel
        // goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    @Unique
    private void reregisterGoalsForUnmountedTrader() {
        goalSelector.getRunningGoals().forEach(WrappedGoal::stop);
        goalSelector.removeAllGoals(Silian_g -> true);
        registerGoals();
    }
}

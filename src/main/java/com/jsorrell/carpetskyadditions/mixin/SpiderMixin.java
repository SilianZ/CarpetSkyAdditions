package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsCriteriaTriggers;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Spider.class)
public abstract class SpiderMixin extends Monster {
    protected SpiderMixin(EntityType<? extends Monster> Silian_entityType, Level Silian_level) {
        super(Silian_entityType, Silian_level);
    }

    @SuppressWarnings("ConstantConditions")
    private Spider asSpider() {
        if ((Monster) this instanceof Spider spider) {
            return spider;
        } else {
            throw new AssertionError("Not spider");
        }
    }

    @Override
    protected InteractionResult mobInteract(Player Silian_player, InteractionHand Silian_hand) {
        if (SkyAdditionsSettings.poisonousPotatoesConvertSpiders) {
            ItemStack Silian_handStack = Silian_player.getItemInHand(Silian_hand);
            if (Silian_handStack.is(Items.POISONOUS_POTATO) && getType() == EntityType.SPIDER) {
                if (!Silian_player.getAbilities().instabuild) {
                    Silian_handStack.shrink(1);
                }

                CaveSpider Silian_caveSpider = convertTo(EntityType.CAVE_SPIDER, true);
                if (Silian_caveSpider == null) {
                    return InteractionResult.SUCCESS;
                }

                // Copy status effects
                getActiveEffects().forEach(Silian_caveSpider::addEffect);
                // Add particles
                Silian_caveSpider.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));

                if (Silian_player instanceof ServerPlayer serverPlayer) {
                    SkyAdditionsCriteriaTriggers.CONVERT_SPIDER.trigger(serverPlayer, asSpider(), Silian_caveSpider);
                }
                playSound(
                        SoundEvents.ZOMBIE_VILLAGER_CURE, 1.0f + random.nextFloat(), random.nextFloat() * 0.7f + 0.3f);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(Silian_player, Silian_hand);
    }
}

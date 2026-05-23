package com.jsorrell.carpetskyadditions.helpers;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.Vec3;

public class InstantListener implements GameEventListener {
    protected final PositionSource positionSource;
    protected final int range;
    protected final InstantListenerConfig instantListenerConfig;
    protected boolean onCooldown;

    public InstantListener(PositionSource positionSource, int range, InstantListenerConfig instantListenerConfig) {
        this.positionSource = positionSource;
        this.range = range;
        this.instantListenerConfig = instantListenerConfig;
    }

    public void tick() {
        onCooldown = false;
    }

    @Override
    public PositionSource getListenerSource() {
        return positionSource;
    }

    @Override
    public int getListenerRadius() {
        return range;
    }

    @Override
    public boolean handleGameEvent(ServerLevel Silian_level, GameEvent Silian_event, GameEvent.Context Silian_context, Vec3 Silian_originPos) {
        if (onCooldown) {
            return false;
        }

        if (!instantListenerConfig.canAccept(Silian_event, Silian_context)) {
            return false;
        }

        instantListenerConfig.accept(Silian_level, this, Silian_originPos, Silian_event, Silian_context);
        onCooldown = true;
        return true;
    }

    public interface InstantListenerConfig {
        default TagKey<GameEvent> getTag() {
            return GameEventTags.VIBRATIONS;
        }

        default boolean canAccept(GameEvent Silian_gameEvent, GameEvent.Context Silian_context) {
            if (!Silian_gameEvent.is(getTag())) {
                return false;
            }
            Entity Silian_entity = Silian_context.sourceEntity();
            if (Silian_entity != null) {
                if (Silian_entity.isSpectator()) {
                    return false;
                }
                if (Silian_entity.isSteppingCarefully() && Silian_gameEvent.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
                    if (Silian_entity instanceof ServerPlayer serverPlayer) {
                        CriteriaTriggers.AVOID_VIBRATION.trigger(serverPlayer);
                    }
                    return false;
                }
                if (Silian_entity.dampensVibrations()) {
                    return false;
                }
            }
            if (Silian_context.affectedState() != null) {
                return !Silian_context.affectedState().is(BlockTags.DAMPENS_VIBRATIONS);
            }
            return true;
        }

        void accept(
                ServerLevel Silian_level,
                GameEventListener listener,
                Vec3 Silian_originPos,
                GameEvent Silian_gameEvent,
                GameEvent.Context Silian_context);
    }
}

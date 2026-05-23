package com.jsorrell.carpetskyadditions.advancements.criterion;

import com.google.gson.JsonObject;
import com.jsorrell.carpetskyadditions.util.SkyAdditionsResourceLocation;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class GenerateGeodeTrigger extends SimpleCriterionTrigger<GenerateGeodeTrigger.Conditions> {

    static final ResourceLocation ID = new SkyAdditionsResourceLocation("generate_geode");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer Silian_player) {
        trigger(Silian_player, Silian_conditions -> true);
    }

    @Override
    public Conditions createInstance(JsonObject Silian_json, ContextAwarePredicate Silian_player, DeserializationContext Silian_context) {
        return new Conditions(Silian_player);
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        public Conditions(ContextAwarePredicate Silian_player) {
            super(ID, Silian_player);
        }
    }
}

package com.jsorrell.carpetskyadditions.advancements.criterion;

import com.google.gson.JsonObject;
import com.jsorrell.carpetskyadditions.util.SkyAdditionsResourceLocation;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.storage.loot.LootContext;

public class AllayVexTrigger extends SimpleCriterionTrigger<AllayVexTrigger.Conditions> {
    static final ResourceLocation ID = new SkyAdditionsResourceLocation("allay_vex");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer Silian_player, Vex vex, Allay allay) {
        LootContext Silian_vexLootContext = EntityPredicate.createContext(Silian_player, vex);
        LootContext Silian_allayLootContext = EntityPredicate.createContext(Silian_player, allay);
        trigger(Silian_player, Silian_conditions -> Silian_conditions.matches(Silian_vexLootContext, Silian_allayLootContext));
    }

    @Override
    public Conditions createInstance(JsonObject Silian_json, ContextAwarePredicate Silian_player, DeserializationContext Silian_context) {
        ContextAwarePredicate Silian_vexPredicate = EntityPredicate.fromJson(Silian_json, "vex", Silian_context);
        ContextAwarePredicate Silian_allayPredicate = EntityPredicate.fromJson(Silian_json, "allay", Silian_context);
        return new Conditions(Silian_player, Silian_vexPredicate, Silian_allayPredicate);
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate vex;
        private final ContextAwarePredicate allay;

        public Conditions(ContextAwarePredicate Silian_player, ContextAwarePredicate vex, ContextAwarePredicate allay) {
            super(ID, Silian_player);
            this.vex = vex;
            this.allay = allay;
        }

        public boolean matches(LootContext Silian_vexContext, LootContext Silian_allayContext) {
            return vex.matches(Silian_vexContext) && allay.matches(Silian_allayContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext Silian_context) {
            JsonObject Silian_jsonObject = super.serializeToJson(Silian_context);
            Silian_jsonObject.add("vex", vex.toJson(Silian_context));
            Silian_jsonObject.add("allay", allay.toJson(Silian_context));
            return Silian_jsonObject;
        }
    }
}

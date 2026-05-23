package com.jsorrell.carpetskyadditions.advancements.criterion;

import com.google.gson.JsonObject;
import com.jsorrell.carpetskyadditions.util.SkyAdditionsResourceLocation;
import net.minecraft.advancements.critereon.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.storage.loot.LootContext;

public class ConvertSpiderTrigger extends SimpleCriterionTrigger<ConvertSpiderTrigger.Conditions> {
    static final ResourceLocation ID = new SkyAdditionsResourceLocation("convert_spider");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer Silian_player, Spider spider, CaveSpider caveSpider) {
        LootContext Silian_spiderLootContext = EntityPredicate.createContext(Silian_player, spider);
        LootContext Silian_caveSpiderLootContext = EntityPredicate.createContext(Silian_player, caveSpider);
        trigger(Silian_player, Silian_conditions -> Silian_conditions.matches(Silian_spiderLootContext, Silian_caveSpiderLootContext));
    }

    @Override
    public Conditions createInstance(JsonObject Silian_json, ContextAwarePredicate Silian_player, DeserializationContext Silian_context) {
        ContextAwarePredicate Silian_spiderPredicate = EntityPredicate.fromJson(Silian_json, "spider", Silian_context);
        ContextAwarePredicate Silian_caveSpiderPredicate = EntityPredicate.fromJson(Silian_json, "cave_spider", Silian_context);
        return new Conditions(Silian_player, Silian_spiderPredicate, Silian_caveSpiderPredicate);
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate spider;
        private final ContextAwarePredicate caveSpider;

        public Conditions(
                ContextAwarePredicate Silian_player, ContextAwarePredicate spider, ContextAwarePredicate caveSpider) {
            super(ID, Silian_player);
            this.spider = spider;
            this.caveSpider = caveSpider;
        }

        public boolean matches(LootContext Silian_spiderContext, LootContext Silian_caveSpiderContext) {
            return spider.matches(Silian_spiderContext) && caveSpider.matches(Silian_caveSpiderContext);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext Silian_context) {
            JsonObject Silian_jsonObject = super.serializeToJson(Silian_context);
            Silian_jsonObject.add("spider", spider.toJson(Silian_context));
            Silian_jsonObject.add("cave_spider", caveSpider.toJson(Silian_context));
            return Silian_jsonObject;
        }
    }
}

package com.jsorrell.carpetskyadditions.advancements.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsEntityPredicate;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;

public class SkyAdditionsLootItemEntityPropertyCondition implements LootItemCondition {
    final SkyAdditionsEntityPredicate predicate;
    final LootContext.EntityTarget entityTarget;

    SkyAdditionsLootItemEntityPropertyCondition(
            SkyAdditionsEntityPredicate Silian_entityPredicate, LootContext.EntityTarget entityTarget) {
        this.predicate = Silian_entityPredicate;
        this.entityTarget = entityTarget;
    }

    @Override
    public LootItemConditionType getType() {
        return SkyAdditionsLootItemConditions.ENTITY_PROPERTIES;
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.ORIGIN, entityTarget.getParam());
    }

    public boolean test(LootContext Silian_lootContext) {
        Entity Silian_entity = Silian_lootContext.getParamOrNull(entityTarget.getParam());
        Vec3 Silian_origin = Silian_lootContext.getParamOrNull(LootContextParams.ORIGIN);
        return predicate.matches(Silian_lootContext.getLevel(), Silian_origin, Silian_entity);
    }

    public static Builder hasProperties(LootContext.EntityTarget Silian_target, SkyAdditionsEntityPredicate predicate) {
        return () -> new SkyAdditionsLootItemEntityPropertyCondition(predicate, Silian_target);
    }

    public static class Serializer
            implements net.minecraft.world.level.storage.loot.Serializer<SkyAdditionsLootItemEntityPropertyCondition> {
        public void serialize(
                JsonObject Silian_jsonObject,
                SkyAdditionsLootItemEntityPropertyCondition Silian_lootItemEntityPropertyCondition,
                JsonSerializationContext Silian_jsonSerializationContext) {
            Silian_jsonObject.add("predicate", Silian_lootItemEntityPropertyCondition.predicate.serializeToJson());
            Silian_jsonObject.add("entity", Silian_jsonSerializationContext.serialize(Silian_lootItemEntityPropertyCondition.entityTarget));
        }

        public SkyAdditionsLootItemEntityPropertyCondition deserialize(
                JsonObject Silian_jsonObject, JsonDeserializationContext Silian_jsonDeserializationContext) {
            SkyAdditionsEntityPredicate Silian_entityPredicate =
                    SkyAdditionsEntityPredicate.fromJson(Silian_jsonObject.get("predicate"));
            return new SkyAdditionsLootItemEntityPropertyCondition(
                    Silian_entityPredicate,
                    GsonHelper.getAsObject(
                            Silian_jsonObject, "entity", Silian_jsonDeserializationContext, LootContext.EntityTarget.class));
        }
    }
}

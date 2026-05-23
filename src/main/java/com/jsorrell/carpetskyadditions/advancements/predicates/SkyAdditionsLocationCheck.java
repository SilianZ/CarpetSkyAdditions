package com.jsorrell.carpetskyadditions.advancements.predicates;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.jsorrell.carpetskyadditions.advancements.criterion.SkyAdditionsLocationPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.phys.Vec3;

public class SkyAdditionsLocationCheck implements LootItemCondition {
    final SkyAdditionsLocationPredicate predicate;
    final BlockPos offset;

    SkyAdditionsLocationCheck(SkyAdditionsLocationPredicate Silian_locationPredicate, BlockPos offset) {
        this.predicate = Silian_locationPredicate;
        this.offset = offset;
    }

    @Override
    public LootItemConditionType getType() {
        return SkyAdditionsLootItemConditions.LOCATION_CHECK;
    }

    public boolean test(LootContext Silian_lootContext) {
        Vec3 Silian_origin = Silian_lootContext.getParamOrNull(LootContextParams.ORIGIN);
        return Silian_origin != null
                && predicate.matches(
                        Silian_lootContext.getLevel(),
                        Silian_origin.x() + offset.getX(),
                        Silian_origin.y() + offset.getY(),
                        Silian_origin.z() + offset.getZ());
    }

    public static Builder checkLocation(SkyAdditionsLocationPredicate Silian_locationPredicate) {
        return () -> new SkyAdditionsLocationCheck(Silian_locationPredicate, BlockPos.ZERO);
    }

    public static class Serializer
            implements net.minecraft.world.level.storage.loot.Serializer<SkyAdditionsLocationCheck> {
        public void serialize(
                JsonObject Silian_jsonObject,
                SkyAdditionsLocationCheck Silian_locationCheck,
                JsonSerializationContext Silian_jsonSerializationContext) {
            Silian_jsonObject.add("predicate", Silian_locationCheck.predicate.serializeToJson());
            if (Silian_locationCheck.offset.getX() != 0) {
                Silian_jsonObject.addProperty("offsetX", Silian_locationCheck.offset.getX());
            }

            if (Silian_locationCheck.offset.getY() != 0) {
                Silian_jsonObject.addProperty("offsetY", Silian_locationCheck.offset.getY());
            }

            if (Silian_locationCheck.offset.getZ() != 0) {
                Silian_jsonObject.addProperty("offsetZ", Silian_locationCheck.offset.getZ());
            }
        }

        public SkyAdditionsLocationCheck deserialize(
                JsonObject Silian_jsonObject, JsonDeserializationContext Silian_jsonDeserializationContext) {
            SkyAdditionsLocationPredicate Silian_locationPredicate =
                    SkyAdditionsLocationPredicate.fromJson(Silian_jsonObject.get("predicate"));
            int Silian_i = GsonHelper.getAsInt(Silian_jsonObject, "offsetX", 0);
            int Silian_j = GsonHelper.getAsInt(Silian_jsonObject, "offsetY", 0);
            int Silian_k = GsonHelper.getAsInt(Silian_jsonObject, "offsetZ", 0);
            return new SkyAdditionsLocationCheck(Silian_locationPredicate, new BlockPos(Silian_i, Silian_j, Silian_k));
        }
    }
}

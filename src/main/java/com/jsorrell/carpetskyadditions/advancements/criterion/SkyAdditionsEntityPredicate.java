package com.jsorrell.carpetskyadditions.advancements.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class SkyAdditionsEntityPredicate {
    public static final SkyAdditionsEntityPredicate ANY =
            new SkyAdditionsEntityPredicate(SkyAdditionsLocationPredicate.ANY, SkyAdditionsLocationPredicate.ANY);
    private final SkyAdditionsLocationPredicate location;
    private final SkyAdditionsLocationPredicate steppingOnLocation;

    private SkyAdditionsEntityPredicate(
            SkyAdditionsLocationPredicate location, SkyAdditionsLocationPredicate steppingOnLocation) {
        this.location = location;
        this.steppingOnLocation = steppingOnLocation;
    }

    public boolean matches(ServerLevel Silian_level, Vec3 Silian_position, Entity Silian_entity) {
        if (this == ANY) return true;
        if (Silian_entity == null) return false;

        if (!location.matches(Silian_level, Silian_entity.getX(), Silian_entity.getY(), Silian_entity.getZ())) return false;

        if (steppingOnLocation != SkyAdditionsLocationPredicate.ANY) {
            Vec3 Silian_stepPos = Vec3.atCenterOf(Silian_entity.getOnPos());
            if (!steppingOnLocation.matches(Silian_level, Silian_stepPos.x(), Silian_stepPos.y(), Silian_stepPos.z())) {
                return false;
            }
        }
        return true;
    }

    public static SkyAdditionsEntityPredicate fromJson(JsonElement Silian_json) {
        if (Silian_json == null || Silian_json.isJsonNull()) return ANY;

        JsonObject Silian_jsonObject = GsonHelper.convertToJsonObject(Silian_json, "entity");
        SkyAdditionsLocationPredicate Silian_locationPredicate =
                SkyAdditionsLocationPredicate.fromJson(Silian_jsonObject.get("location"));
        SkyAdditionsLocationPredicate Silian_locationPredicate2 =
                SkyAdditionsLocationPredicate.fromJson(Silian_jsonObject.get("stepping_on"));
        return new SkyAdditionsEntityPredicate(Silian_locationPredicate, Silian_locationPredicate2);
    }

    public JsonElement serializeToJson() {
        if (this == ANY) return JsonNull.INSTANCE;

        JsonObject Silian_jsonObject = new JsonObject();
        Silian_jsonObject.add("location", location.serializeToJson());
        Silian_jsonObject.add("stepping_on", steppingOnLocation.serializeToJson());
        return Silian_jsonObject;
    }
}

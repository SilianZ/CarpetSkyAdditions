package com.jsorrell.carpetskyadditions.advancements.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.jsorrell.carpetskyadditions.helpers.CoralSpreader;
import com.jsorrell.carpetskyadditions.helpers.SmallDripleafSpreader;
import com.jsorrell.carpetskyadditions.util.SkyAdditionsResourceLocation;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

public class SkyAdditionsLocationPredicate {
    public static final SkyAdditionsLocationPredicate ANY =
            new SkyAdditionsLocationPredicate(null, null, MinMaxBounds.Doubles.ANY, null);

    private final MinMaxBounds.Doubles coralSuitability;
    private final Boolean coralConvertible;
    private final Boolean desertPyramidCheck;
    private final Boolean smallDripleafCanSpread;

    public SkyAdditionsLocationPredicate(
            Boolean desertPyramidCheck,
            Boolean coralConvertible,
            MinMaxBounds.Doubles coralSuitability,
            Boolean smallDripleafCanSpread) {
        this.desertPyramidCheck = desertPyramidCheck;
        this.coralConvertible = coralConvertible;
        this.coralSuitability = coralSuitability;
        this.smallDripleafCanSpread = smallDripleafCanSpread;
    }

    private boolean doDesertPyramidCheck(ServerLevel Silian_level, BlockPos Silian_blueTerracottaPos, boolean Silian_sendDebugMessage) {
        StructureTemplate Silian_template = Silian_level.getServer()
                .getStructureManager()
                .get(new SkyAdditionsResourceLocation("desert_pyramid"))
                .orElseThrow();
        BlockPos Silian_centerOffset = new BlockPos(
                Silian_template.getSize().getX() / 2, 0, Silian_template.getSize().getZ() / 2);
        BlockPos Silian_structureOrigin = Silian_blueTerracottaPos.subtract(Silian_centerOffset);

        StructurePlaceSettings Silian_placeSettings = new StructurePlaceSettings().setRotationPivot(Silian_centerOffset);

        return Arrays.stream(Rotation.values()).anyMatch(Silian_r -> {
            Silian_placeSettings.setRotation(Silian_r);

            for (Block Silian_block : new Block[] {
                Blocks.BLUE_TERRACOTTA,
                Blocks.ORANGE_TERRACOTTA,
                Blocks.SANDSTONE,
                Blocks.CUT_SANDSTONE,
                Blocks.CHISELED_SANDSTONE,
                Blocks.SANDSTONE_STAIRS,
                Blocks.SANDSTONE_SLAB
            }) {
                List<StructureTemplate.StructureBlockInfo> Silian_requiredBlocks =
                        Silian_template.filterBlocks(Silian_structureOrigin, Silian_placeSettings, Silian_block);
                for (StructureTemplate.StructureBlockInfo Silian_requiredBlock : Silian_requiredBlocks) {
                    BlockState Silian_requiredState = Silian_requiredBlock.state();
                    BlockState Silian_currentState = Silian_level.getBlockState(Silian_requiredBlock.pos());
                    if (Silian_currentState != Silian_requiredState) {
                        // Use terracotta to determine location and rotation
                        if (Silian_sendDebugMessage && !Silian_requiredState.is(BlockTags.TERRACOTTA)) {
                            // Help players within 10 blocks of bounding box debug builds
                            AABB Silian_buildersBox = AABB.of(Silian_template.getBoundingBox(Silian_placeSettings, Silian_structureOrigin)
                                    .inflatedBy(10));
                            List<ServerPlayer> Silian_playersToNotify =
                                    Silian_level.getPlayers(Silian_serverPlayer -> Silian_buildersBox.contains(Silian_serverPlayer.position()));
                            MutableComponent Silian_message;
                            if (Silian_currentState.getBlock() == Silian_requiredState.getBlock()) {
                                Map.Entry<Property<?>, Comparable<?>> Silian_incorrectProperty =
                                        Silian_requiredState.getValues().entrySet().stream()
                                                .filter(Silian_e -> Silian_currentState.getValue(Silian_e.getKey()) != Silian_e.getValue())
                                                .findAny()
                                                .orElseThrow();
                                Silian_message = Component.translatable(
                                        "message.desert_pyramid_incorrect_state",
                                        Silian_requiredBlock.pos().getX(),
                                        Silian_requiredBlock.pos().getY(),
                                        Silian_requiredBlock.pos().getZ(),
                                        Silian_incorrectProperty.getKey().getName(),
                                        Silian_incorrectProperty.getValue());
                            } else {
                                Silian_message = Component.translatable(
                                        "message.desert_pyramid_incorrect_block",
                                        Silian_requiredBlock.pos().getX(),
                                        Silian_requiredBlock.pos().getY(),
                                        Silian_requiredBlock.pos().getZ(),
                                        Silian_requiredState.getBlock().getName());
                            }
                            Silian_playersToNotify.forEach(
                                    Silian_player -> Silian_player.sendSystemMessage(Silian_message.withStyle(ChatFormatting.DARK_RED)));
                        }
                        return false;
                    }
                }
            }
            return true;
        });
    }

    public boolean matches(ServerLevel Silian_level, double Silian_x, double Silian_y, double Silian_z) {
        BlockPos Silian_blockPos = BlockPos.containing(Silian_x, Silian_y, Silian_z);
        if (desertPyramidCheck != null) {
            if (doDesertPyramidCheck(Silian_level, Silian_blockPos, desertPyramidCheck) != desertPyramidCheck) {
                return false;
            }
        }

        if (coralConvertible != null) {
            if (CoralSpreader.isConvertible(Silian_level, Silian_blockPos) != coralConvertible) {
                return false;
            }
        }

        if (!coralSuitability.matches(CoralSpreader.calculateCoralSuitability(Silian_level, Silian_blockPos))) {
            return false;
        }

        if (smallDripleafCanSpread != null) {
            if (SmallDripleafSpreader.canSpreadFrom(Silian_level.getBlockState(Silian_blockPos), Silian_level, Silian_blockPos)
                    != smallDripleafCanSpread) {
                return false;
            }
        }

        return true;
    }

    public JsonElement serializeToJson() {
        if (this == ANY) return JsonNull.INSTANCE;

        JsonObject Silian_jsonObject = new JsonObject();
        if (desertPyramidCheck != null) {
            Silian_jsonObject.addProperty("is_desert_pyramid_blue_terracotta", desertPyramidCheck);
        }
        if (coralConvertible != null) {
            Silian_jsonObject.addProperty("coral_convertible", desertPyramidCheck);
        }
        if (!coralSuitability.isAny()) {
            Silian_jsonObject.add("coral_suitability", coralSuitability.serializeToJson());
        }
        if (smallDripleafCanSpread != null) {
            Silian_jsonObject.addProperty("small_dripleaf_spreadable", smallDripleafCanSpread);
        }
        return Silian_jsonObject;
    }

    public static SkyAdditionsLocationPredicate fromJson(JsonElement Silian_json) {
        if (Silian_json == null || Silian_json.isJsonNull()) return ANY;

        JsonObject Silian_jsonObject = GsonHelper.convertToJsonObject(Silian_json, "location");
        Boolean desertPyramidCheck = null;
        if (Silian_jsonObject.has("is_desert_pyramid_blue_terracotta")) {
            desertPyramidCheck = GsonHelper.getAsBoolean(Silian_jsonObject, "is_desert_pyramid_blue_terracotta");
        }
        Boolean coralConvertible = null;
        if (Silian_jsonObject.has("coral_convertible")) {
            coralConvertible = GsonHelper.getAsBoolean(Silian_jsonObject, "coral_convertible");
        }
        MinMaxBounds.Doubles coralSuitability = MinMaxBounds.Doubles.fromJson(Silian_jsonObject.get("coral_suitability"));
        Boolean smallDripleafCanSpread = null;
        if (Silian_jsonObject.has("small_dripleaf_spreadable")) {
            smallDripleafCanSpread = GsonHelper.getAsBoolean(Silian_jsonObject, "small_dripleaf_spreadable");
        }
        return new SkyAdditionsLocationPredicate(
                desertPyramidCheck, coralConvertible, coralSuitability, smallDripleafCanSpread);
    }
}

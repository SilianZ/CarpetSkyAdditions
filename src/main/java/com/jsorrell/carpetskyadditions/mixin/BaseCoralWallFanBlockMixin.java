package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeadCoralToSandHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseCoralFanBlock;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.CoralWallFanBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseCoralWallFanBlock.class)
public class BaseCoralWallFanBlockMixin extends BaseCoralFanBlock {
    public BaseCoralWallFanBlockMixin(BlockBehaviour.Properties Silian_settings) {
        super(Silian_settings);
    }

    @SuppressWarnings("ConstantConditions")
    private boolean isCoralWallFan() {
        return (BaseCoralFanBlock) this instanceof CoralWallFanBlock;
    }

    @Inject(method = "updateShape", at = @At(value = "HEAD"))
    private void scheduleTickOnBlockUpdate(
            BlockState Silian_state,
            Direction Silian_direction,
            BlockState Silian_neighborState,
            LevelAccessor Silian_level,
            BlockPos Silian_pos,
            BlockPos Silian_neighborPos,
            CallbackInfoReturnable<BlockState> Silian_cir) {
        if (SkyAdditionsSettings.coralErosion && !isCoralWallFan()) {
            Silian_level.scheduleTick(Silian_pos, this, DeadCoralToSandHelper.getSandDropDelay(Silian_level.getRandom()));
        }
    }
}

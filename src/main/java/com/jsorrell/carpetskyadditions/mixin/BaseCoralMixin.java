package com.jsorrell.carpetskyadditions.mixin;

import com.jsorrell.carpetskyadditions.helpers.DeadCoralToSandHelper;
import com.jsorrell.carpetskyadditions.settings.SkyAdditionsSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseCoralFanBlock;
import net.minecraft.world.level.block.BaseCoralPlantBlock;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.CoralFanBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({BaseCoralPlantBlock.class, BaseCoralFanBlock.class})
public abstract class BaseCoralMixin extends BaseCoralPlantTypeBlock {
    public BaseCoralMixin(BlockBehaviour.Properties Silian_settings) {
        super(Silian_settings);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onPlace(BlockState Silian_state, Level Silian_level, BlockPos Silian_pos, BlockState Silian_oldState, boolean Silian_notify) {
        if (SkyAdditionsSettings.coralErosion) {
            Silian_level.scheduleTick(Silian_pos, this, DeadCoralToSandHelper.getSandDropDelay(Silian_level.getRandom()));
        }
        super.onPlace(Silian_state, Silian_level, Silian_pos, Silian_oldState, Silian_notify);
    }

    @SuppressWarnings("ConstantConditions")
    private boolean isCoralFan() {
        return (BaseCoralPlantTypeBlock) this instanceof CoralFanBlock;
    }

    @Override
    public BlockState updateShape(
            BlockState Silian_state,
            Direction Silian_direction,
            BlockState Silian_neighborState,
            LevelAccessor Silian_level,
            BlockPos Silian_pos,
            BlockPos Silian_neighborPos) {
        if (SkyAdditionsSettings.coralErosion && !isCoralFan()) {
            Silian_level.scheduleTick(Silian_pos, this, DeadCoralToSandHelper.getSandDropDelay(Silian_level.getRandom()));
        }
        return super.updateShape(Silian_state, Silian_direction, Silian_neighborState, Silian_level, Silian_pos, Silian_neighborPos);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(BlockState Silian_state, ServerLevel Silian_level, BlockPos Silian_pos, RandomSource Silian_random) {
        if (SkyAdditionsSettings.coralErosion) {
            if (DeadCoralToSandHelper.tryDropSand(Silian_state, Silian_level, Silian_pos, Silian_random)) {
                Silian_level.scheduleTick(Silian_pos, this, DeadCoralToSandHelper.getSandDropDelay(Silian_random));
            }
        }
    }
}

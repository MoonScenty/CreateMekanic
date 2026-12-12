package me.moonscenty.createmekanic.content.crusher;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Flywheel이 꺼져 있을 때 안쪽 톱니바퀴를 돌린다. Create Millstone 렌더러와 같다. */
public class MechanicalCrusherRenderer extends KineticBlockEntityRenderer<MechanicalCrusherBlockEntity> {

    public MechanicalCrusherRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(MechanicalCrusherBlockEntity be, BlockState state) {
        return CachedBuffers.partial(CMPartialModels.MECHANICAL_CRUSHER_COG, state);
    }
}

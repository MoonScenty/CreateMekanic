package me.moonscenty.createmekanic.content.reaction;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/** 몸체를 가로지르는 축. 몸체는 블록스테이트 모델이 그린다. */
public class MechanicalReactionChamberRenderer extends KineticBlockEntityRenderer<MechanicalReactionChamberBlockEntity> {

    public MechanicalReactionChamberRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MechanicalReactionChamberBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState state = be.getBlockState();
        Axis axis = state.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);

        // 돌리고 나서 방향을 잡는다: 정점에는 마지막 호출이 먼저 적용되므로, 축이 최종 축을 중심으로
        // 돌려면 방향 회전이 나중 호출이어야 한다.
        SuperByteBuffer shaft = CachedBuffers.partial(CMPartialModels.MECHANICAL_REACTION_CHAMBER_SHAFT, state);
        kineticRotationTransform(shaft, be, axis, getAngleForBe(be, be.getBlockPos(), axis), light);
        // 모델은 X축 기준으로 그려졌다. Z축 방향이면 90도 돌린다.
        if (axis == Axis.Z)
            shaft.rotateCentered((float) (Math.PI / 2), Direction.UP);
        shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    /** 고정된 몸체는 블록스테이트가 그리므로 키네틱 기본 렌더로 그릴 것이 없다. */
    @Override
    protected BlockState getRenderedBlockState(MechanicalReactionChamberBlockEntity be) {
        return be.getBlockState();
    }
}

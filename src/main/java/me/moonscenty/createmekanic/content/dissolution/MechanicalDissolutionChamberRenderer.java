package me.moonscenty.createmekanic.content.dissolution;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 가로지르는 축, 기울어지는 테이블, 끼운 Basin.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다. 그러지 않으면 축·테이블·Basin이
 * 모두 사라진다.</p>
 */
public class MechanicalDissolutionChamberRenderer
        extends KineticBlockEntityRenderer<MechanicalDissolutionChamberBlockEntity> {

    /** 테이블 아랫면, 피스톤과 만나는 곳. 테이블과 Basin이 이 점을 중심으로 함께 기운다. */
    private static final float PIVOT_Y = 12 / 16f;

    public MechanicalDissolutionChamberRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalDissolutionChamberBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalDissolutionChamberBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        Axis axis = blockState.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);

        // solid 타입인 축은 아래 cutout 버퍼를 꺼내기 전에 그려야 한다. MultiBufferSource는 다른 타입을
        // 요청하는 순간 이전 타입의 배치를 끝내므로, 먼저 꺼낸 VertexConsumer를 타입 전환 뒤에 다시 쓰면
        // "Not building!"으로 터진다.
        standardKineticRotationTransform(CachedBuffers.block(KINETIC_BLOCK, shaft(axis)), be, light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        float angle = be.getRockAngle(AnimationTickHolder.getRenderTime(be.getLevel()));

        rock(CachedBuffers.partial(CMPartialModels.MECHANICAL_DISSOLUTION_CHAMBER_HEAD, blockState), axis, angle)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        if (!be.hasBasin())
            return;

        rock(CachedBuffers.partial(CMPartialModels.CLOSED_BASIN, blockState), axis, angle)
                .translate(0, 1, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    /** 축이 놓인 방향을 중심으로, 테이블의 회전점에서 기울인다. */
    private static SuperByteBuffer rock(SuperByteBuffer buffer, Axis axis, float angle) {
        buffer.translate(0.5, PIVOT_Y, 0.5);
        if (axis == Axis.X)
            buffer.rotateXDegrees(angle);
        else
            buffer.rotateZDegrees(angle);
        return buffer.translate(-0.5, -PIVOT_Y, -0.5);
    }
}

package me.moonscenty.createmekanic.content.centrifuge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 하우징을 가로지르는 축, 그 위에서 수직축으로 흔들리는 테이블과 끼운 Basin.
 *
 * <p>Dissolution Chamber 렌더러의 기울기를 수직축 회전으로 바꿨다. 수직축으로 돌므로 회전 중심은 블록 중심이면
 * 되고, Basin이 미끄러지지 않게 회전점을 맞출 필요도 없다. Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도
 * 직접 그린다.</p>
 */
public class MechanicalIsotopicCentrifugeRenderer
        extends KineticBlockEntityRenderer<MechanicalIsotopicCentrifugeBlockEntity> {

    public MechanicalIsotopicCentrifugeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalIsotopicCentrifugeBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalIsotopicCentrifugeBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        Axis axis = blockState.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);

        // solid 타입인 축은 cutout 버퍼를 꺼내기 전에 그린다 - Dissolution Chamber 렌더러 참고.
        standardKineticRotationTransform(CachedBuffers.block(KINETIC_BLOCK, shaft(axis)), be, light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        float angle = be.getSwingAngle(AnimationTickHolder.getRenderTime(be.getLevel())) * Mth.DEG_TO_RAD;

        CachedBuffers.partial(CMPartialModels.MECHANICAL_ISOTOPIC_CENTRIFUGE_HEAD, blockState)
                .rotateCentered(angle, Direction.UP)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        if (!be.hasBasin())
            return;

        CachedBuffers.partial(CMPartialModels.CLOSED_BASIN, blockState)
                .rotateCentered(angle, Direction.UP)
                .translate(0, 1, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}

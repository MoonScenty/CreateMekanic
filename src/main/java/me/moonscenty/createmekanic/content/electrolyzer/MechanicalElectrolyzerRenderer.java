package me.moonscenty.createmekanic.content.electrolyzer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 몸체를 가로지르는 축, 오르내리는 막대와 헤드.
 *
 * <p>헤드는 돌지 않는다 - 이 기계는 젓는 것이 아니라 가르는 것이고, 돌고 있다는 것은 축이 보여 준다. Flywheel
 * 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다.</p>
 */
public class MechanicalElectrolyzerRenderer extends KineticBlockEntityRenderer<MechanicalElectrolyzerBlockEntity> {

    public MechanicalElectrolyzerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalElectrolyzerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalElectrolyzerBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        // 부분 모델은 한 방향으로 구워져 있어 축 방향을 따르지 않으므로, 축은 블록 상태로 그린다.
        standardKineticRotationTransform(getRotatedModel(be, shaft(getRotationAxisOf(be))), be, light)
                .renderInto(ms, vb);

        float headOffset = be.getRenderedHeadOffset(partialTicks);

        CachedBuffers.partial(CMPartialModels.MECHANICAL_ELECTROLYZER_POLE, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, vb);

        CachedBuffers.partial(CMPartialModels.MECHANICAL_ELECTROLYZER_HEAD, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}

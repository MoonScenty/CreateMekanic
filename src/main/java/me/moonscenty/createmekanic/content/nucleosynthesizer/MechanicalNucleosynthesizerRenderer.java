package me.moonscenty.createmekanic.content.nucleosynthesizer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.foundation.client.ChemicalBoxRenderer;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import mekanism.api.chemical.ChemicalStack;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 톱니바퀴, 내려찍는 헤드, 탱크 안의 화학 물질.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다. 화살표는 헤드가 아니라 몸체에
 * 붙어 있다 - 플런저가 아니라 기체가 들어가는 자리를 가리킨다.</p>
 */
public class MechanicalNucleosynthesizerRenderer extends KineticBlockEntityRenderer<MechanicalNucleosynthesizerBlockEntity> {

    public MechanicalNucleosynthesizerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalNucleosynthesizerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalNucleosynthesizerBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.cutoutMipped());

        standardKineticRotationTransform(
                CachedBuffers.partial(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_COG, blockState), be, light)
                .renderInto(ms, vb);

        float headOffset = be.getRenderedHeadOffset(partialTicks);

        CachedBuffers.partial(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_HEAD, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, vb);

        // 모델에는 위를 향해 구워진 화살표를 X축으로 180도 뒤집어, 좌우 반전 없이 아래를 향하게 한다.
        CachedBuffers.partial(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_ARROWS, blockState)
                .rotateXCenteredDegrees(180)
                .light(light)
                .renderInto(ms, vb);

        renderChemical(be, partialTicks, ms, buffer, light);
    }

    /** 하우징 탱크 안의 화학 물질. 탱크는 플런저가 아니라 몸체에 있으므로 움직이지 않는다. */
    private void renderChemical(MechanicalNucleosynthesizerBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light) {

        ChemicalStack chemical = be.getStoredChemical();
        float fill = be.fillLevel.getValue(partialTicks);
        if (chemical.isEmpty() || fill == 0)
            return;

        fill = Math.max(fill, 0.175f);
        float min = 2.5f / 16f;
        float max = min + (11 / 16f);
        float yOffset = (11 / 16f) * fill;

        ms.pushPose();
        ms.translate(0, yOffset, 0);
        ChemicalBoxRenderer.renderChemicalBox(chemical, min, min - yOffset, min, max, min, max, buffer,
                ms, light, false);
        ms.popPose();
    }
}

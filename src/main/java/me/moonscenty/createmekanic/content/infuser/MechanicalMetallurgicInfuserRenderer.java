package me.moonscenty.createmekanic.content.infuser;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

import me.moonscenty.createmekanic.foundation.client.ChemicalBoxRenderer;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import mekanism.api.chemical.ChemicalStack;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 톱니바퀴, 탱크 안의 주입 물질, 늘어나는 노즐, 떨어지는 물줄기.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다. 타이밍은 Create Spout의 것이다.</p>
 */
public class MechanicalMetallurgicInfuserRenderer extends KineticBlockEntityRenderer<MechanicalMetallurgicInfuserBlockEntity> {

    private static final PartialModel[] SEGMENTS = { CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_TOP,
            CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_MIDDLE, CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_BOTTOM };

    public MechanicalMetallurgicInfuserRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    /** 노즐이 자기 블록 아래로 내려온다. */
    @Override
    public boolean shouldRenderOffScreen(MechanicalMetallurgicInfuserBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalMetallurgicInfuserBlockEntity be, float partialTicks, PoseStack ms,
        MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        SuperByteBuffer cog = CachedBuffers.partial(CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_COGWHEEL,
            blockState);
        standardKineticRotationTransform(cog, be, light).renderInto(ms, vb);

        ChemicalStack chemical = be.getStoredChemical();
        float fill = be.fillLevel.getValue(partialTicks);

        if (!chemical.isEmpty() && fill != 0) {
            fill = Math.max(fill, 0.175f);
            float min = 2.5f / 16f;
            float max = min + (11 / 16f);
            float yOffset = (11 / 16f) * fill;

            ms.pushPose();
            ms.translate(0, yOffset, 0);
            ChemicalBoxRenderer.renderChemicalBox(chemical, min, min - yOffset, min, max, min, max,
                buffer, ms, light, false);
            ms.popPose();
        }

        // 주입하는 동안 노즐이 내려오고 물줄기가 떨어진다. Create Spout처럼 마지막 10틱 동안 물줄기가
        // 굵어졌다 가늘어지고, 노즐 마디도 함께 벌어진다.
        int processingTicks = be.processingTicks;
        float processingPT = processingTicks - partialTicks;
        float processingProgress = Mth.clamp(1 - (processingPT - 5) / 10, 0, 1);
        float radius = 0;

        if (!chemical.isEmpty() && processingTicks != -1) {
            radius = (float) (Math.pow(2 * processingProgress - 1, 2) - 1);
            AABB bb = new AABB(0.5, 0.0, 0.5, 0.5, -1.2, 0.5).inflate(radius / 32f);
            ChemicalBoxRenderer.renderChemicalBox(chemical, (float) bb.minX, (float) bb.minY,
                (float) bb.minZ, (float) bb.maxX, (float) bb.maxY, (float) bb.maxZ, buffer, ms, light,
                true);
        }

        float squeeze = radius;
        if (processingPT < 0)
            squeeze = 0;
        else if (processingPT < 2)
            squeeze = Mth.lerp(processingPT / 2f, 0, -1);
        else if (processingPT < 10)
            squeeze = -1;

        ms.pushPose();
        for (PartialModel segment : SEGMENTS) {
            CachedBuffers.partial(segment, blockState)
                .light(light)
                .renderInto(ms, vb);
            ms.translate(0, -3 * squeeze / 32f, 0);
        }
        ms.popPose();
    }
}

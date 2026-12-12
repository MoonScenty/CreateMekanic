package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.foundation.client.ChemicalBoxRenderer;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import mekanism.api.chemical.ChemicalStack;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.gui.UIRenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;

/**
 * JEI 화면의 Depot 위 Mechanical Metallurgic Infuser. Create의 {@code AnimatedSpout}처럼 노즐 마디가
 * 벌어지며 주입 물질을 떨어뜨린다. 탱크와 물줄기는 레시피의 화학 물질 색으로 그린다.
 */
public class AnimatedMetallurgicInfuser extends AnimatedKinetics {

    private ChemicalStack chemical = ChemicalStack.EMPTY;

    /** 이 화면의 레시피가 쓰는 주입 물질. 기계가 맞는 색을 담고 그려지도록. */
    public AnimatedMetallurgicInfuser withChemical(ChemicalStack chemical) {
        this.chemical = chemical;
        return this;
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 100);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 20;

        blockElement(CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_COGWHEEL).rotateBlock(0, getCurrentAngle() * 2, 0)
            .scale(scale)
            .render(graphics);

        blockElement(CMBlocks.MECHANICAL_METALLURGIC_INFUSER.getDefaultState()).scale(scale)
            .render(graphics);

        float cycle = (AnimationTickHolder.getRenderTime() - offset * 8) % 30;
        float squeeze = cycle < 20 ? Mth.sin((float) (cycle / 20f * Math.PI)) : 0;
        squeeze *= 20;

        ms.pushPose();
        blockElement(CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_TOP).scale(scale)
            .render(graphics);
        ms.translate(0, -3 * squeeze / 32f, 0);
        blockElement(CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_MIDDLE).scale(scale)
            .render(graphics);
        ms.translate(0, -3 * squeeze / 32f, 0);
        blockElement(CMPartialModels.MECHANICAL_METALLURGIC_INFUSER_BOTTOM).scale(scale)
            .render(graphics);
        ms.translate(0, -3 * squeeze / 32f, 0);
        ms.popPose();

        blockElement(AllBlocks.DEPOT.getDefaultState()).atLocal(0, 2, 0)
            .scale(scale)
            .render(graphics);

        AnimatedKinetics.DEFAULT_LIGHTING.applyLighting();

        // 탱크 안의 주입 물질
        ms.pushPose();
        UIRenderHelper.flipForGuiRender(ms);
        ms.scale(16, 16, 16);
        float from = 3f / 16f;
        float to = 17f / 16f;
        ChemicalBoxRenderer.renderChemicalBox(chemical, from, from, from, to, to, to,
            graphics.bufferSource(), ms, LightTexture.FULL_BRIGHT, false);
        ms.popPose();

        // 그리고 Depot으로 떨어지는 물줄기
        float width = 1 / 128f * squeeze;
        ms.translate(scale / 2f, scale * 1.5f, scale / 2f);
        UIRenderHelper.flipForGuiRender(ms);
        ms.scale(16, 16, 16);
        ms.translate(-0.5f, 0, -0.5f);
        from = -width / 2 + 0.5f;
        to = width / 2 + 0.5f;
        ChemicalBoxRenderer.renderChemicalBox(chemical, from, 0, from, to, 2, to,
            graphics.bufferSource(), ms, LightTexture.FULL_BRIGHT, false);
        graphics.flush();
        Lighting.setupFor3DItems();

        ms.popPose();
    }
}

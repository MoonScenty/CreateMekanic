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

/** JEI 화면에서 Basin 위에 놓인 Mechanical Nucleosynthesizer. 탱크는 레시피의 화학 물질 색으로 그린다. */
public class AnimatedMechanicalNucleosynthesizer extends AnimatedKinetics {

    private ChemicalStack chemical = ChemicalStack.EMPTY;

    /** 이 화면의 레시피가 쓰는 화학 물질. 기계가 맞는 색을 담고 그려지도록. */
    public AnimatedMechanicalNucleosynthesizer withChemical(ChemicalStack chemical) {
        this.chemical = chemical;
        return this;
    }

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_COG).rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_NUCLEOSYNTHESIZER.getDefaultState()).scale(scale)
                .render(graphics);

        // 실제 기계의 범위(쉬는 위치 7/16에 최대 10/16 더)를 레시피 시간 대신 연속 반복으로.
        float plunge = 7 / 16f + (Mth.sin(AnimationTickHolder.getRenderTime() / 32f) + 1) / 2f * (10 / 16f);

        blockElement(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_HEAD).atLocal(0, plunge, 0)
                .scale(scale)
                .render(graphics);

        // 실제 렌더러와 같이 X축으로 180도 뒤집어 화살표가 아래를 향하게 한다.
        blockElement(CMPartialModels.MECHANICAL_NUCLEOSYNTHESIZER_ARROWS).rotateBlock(180, 0, 0)
                .scale(scale)
                .render(graphics);

        blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0, 1.65 + 5.5f / 16f, 0)
                .scale(scale)
                .render(graphics);

        AnimatedKinetics.DEFAULT_LIGHTING.applyLighting();

        // 하우징 탱크 안의 화학 물질. 움직이지 않는다.
        ms.pushPose();
        UIRenderHelper.flipForGuiRender(ms);
        ms.scale(16, 16, 16);
        float from = 3f / 16f;
        float to = 17f / 16f;
        ChemicalBoxRenderer.renderChemicalBox(chemical, from, from, from, to, to, to,
                graphics.bufferSource(), ms, LightTexture.FULL_BRIGHT, false);
        ms.popPose();
        graphics.flush();
        Lighting.setupFor3DItems();

        ms.popPose();
    }
}

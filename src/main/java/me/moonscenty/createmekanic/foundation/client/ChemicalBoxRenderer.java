package me.moonscenty.createmekanic.foundation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import mekanism.api.chemical.ChemicalStack;
import mekanism.client.render.MekanismRenderer;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.FluidRenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/**
 * Mekanism 화학 물질을 상자 모양으로 그린다. Create의 {@code FluidRenderer.renderFluidBox}와 같은 일을
 * 하지만, 그쪽은 {@code FluidStack}만 받으므로 텍스처와 색을 Mekanism에서 가져와 직접 그린다.
 */
public class ChemicalBoxRenderer {

    /**
     * @param renderBottom 아랫면을 그릴지. 하우징 안에 들어 있어 아랫면이 보이지 않을 때는 false.
     */
    public static void renderChemicalBox(ChemicalStack stack, float xMin, float yMin, float zMin,
            float xMax, float yMax, float zMax, MultiBufferSource buffer, PoseStack ms, int light,
            boolean renderBottom) {
        if (stack.isEmpty())
            return;

        TextureAtlasSprite sprite = MekanismRenderer.getChemicalTexture(stack);
        // 텍스처는 회색조이고 그릴 때 색을 입힌다. Mekanism 탱크와 같은 방식이다. getTint에는 알파가
        // 없으므로 불투명으로 채운다.
        int color = 0xFF000000 | stack.getChemical().getTint();
        VertexConsumer builder = FluidRenderHelper.getFluidBuilder(buffer);

        for (Direction side : Iterate.directions) {
            if (side == Direction.DOWN && !renderBottom)
                continue;

            boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            if (side.getAxis().isHorizontal()) {
                if (side.getAxis() == Direction.Axis.X)
                    FluidRenderHelper.renderStillTiledFace(side, zMin, yMin, zMax, yMax,
                            positive ? xMax : xMin, builder, ms, light, color, sprite);
                else
                    FluidRenderHelper.renderStillTiledFace(side, xMin, yMin, xMax, yMax,
                            positive ? zMax : zMin, builder, ms, light, color, sprite);
            } else {
                FluidRenderHelper.renderStillTiledFace(side, xMin, zMin, xMax, zMax,
                        positive ? yMax : yMin, builder, ms, light, color, sprite);
            }
        }
    }
}

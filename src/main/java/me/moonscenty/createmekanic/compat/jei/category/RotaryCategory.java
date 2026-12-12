package me.moonscenty.createmekanic.compat.jei.category;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.compat.jei.category.animations.AnimatedBlazeBurner;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalCondensentrator;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.RotaryRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Mechanical Condensentrator가 돌리는 Mekanism {@code mekanism:rotary} 레시피. 어느 쪽이 돌지는 레시피가 아니라
 * Basin 아래 블록이 정하므로 방향마다 카테고리가 하나씩이다: Packed Ice 위의 응축(기체 → 액체), 가열 이상 위의
 * 기화(액체 → 기체). 양방향 레시피는 둘 다에 나온다.
 *
 * <p>위에서 아래로 기계, Basin, 열원 - Create의 Mixing 화면과 같은 모양이라 배치도 그것을 따른다. 입력은 왼쪽,
 * 출력은 오른쪽, 조건은 Create의 열 막대에. Basin이 기계 바로 한 칸 아래에 있으므로 기계는 열원 기준점보다
 * 블록 1/3쯤(8px) 위에 그린다.</p>
 */
public class RotaryCategory extends CreateRecipeCategory<RotaryRecipe> {

    private static final int HEATER_ANCHOR = 55;
    private static final int MACHINE_ANCHOR = HEATER_ANCHOR - 8;

    /** 열 막대에 적는 Packed Ice의 색. 얼음빛. */
    private static final int ICE_COLOR = 0x9FD8FF;

    private final boolean condensentrating;
    private final AnimatedMechanicalCondensentrator machine = new AnimatedMechanicalCondensentrator();
    private final AnimatedBlazeBurner burner = new AnimatedBlazeBurner();
    private final AnimatedPackedIce ice = new AnimatedPackedIce();

    private RotaryCategory(Info<RotaryRecipe> info, boolean condensentrating) {
        super(info);
        this.condensentrating = condensentrating;
    }

    /** 기체 → 액체, Packed Ice 위에서. */
    public static RotaryCategory condensentrating(Info<RotaryRecipe> info) {
        return new RotaryCategory(info, true);
    }

    /** 액체 → 기체, Blaze Burner 위에서. */
    public static RotaryCategory decondensentrating(Info<RotaryRecipe> info) {
        return new RotaryCategory(info, false);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, RotaryRecipe recipe, IFocusGroup focuses) {
        // 양쪽에 한 칸씩, Basin 배치가 한 칸짜리 줄을 가운데 놓는 자리에.
        int inX = 36;
        int outX = 142;
        int y = 51;

        if (condensentrating) {
            builder.addSlot(RecipeIngredientRole.INPUT, inX, y)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(recipe.getChemicalInput().amount(), 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, recipe.getChemicalInput().getRepresentations());
            for (FluidStack output : recipe.getFluidOutputDefinition())
                builder.addSlot(RecipeIngredientRole.OUTPUT, outX, y)
                        .setBackground(getRenderedSlot(), -1, -1)
                        .addIngredient(NeoForgeTypes.FLUID_STACK, output)
                        .setFluidRenderer(output.getAmount(), false, 16, 16);
        } else {
            var fluids = recipe.getFluidInput().getRepresentations();
            builder.addSlot(RecipeIngredientRole.INPUT, inX, y)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addIngredients(NeoForgeTypes.FLUID_STACK, fluids)
                    .setFluidRenderer(fluids.isEmpty() ? 1 : fluids.getFirst().getAmount(), false, 16, 16);
            for (ChemicalStack output : recipe.getChemicalOutputDefinition())
                builder.addSlot(RecipeIngredientRole.OUTPUT, outX, y)
                        .setBackground(getRenderedSlot(), -1, -1)
                        .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                                new ChemicalStackRenderer(output.getAmount(), 16, 16))
                        .addIngredient(MekanismJEI.TYPE_CHEMICAL, output);
        }
    }

    @Override
    protected void draw(RotaryRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics graphics, double mouseX,
            double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);

        // 버너는 빛나고, 얼음은 그림자만 드리운다.
        (condensentrating ? AllGuiTextures.JEI_SHADOW : AllGuiTextures.JEI_LIGHT).render(graphics, 81, 88);

        AllGuiTextures.JEI_HEAT_BAR.render(graphics, 4, 80);
        Component label;
        int color;
        if (condensentrating) {
            label = Blocks.PACKED_ICE.getName();
            color = ICE_COLOR;
        } else {
            label = CreateLang.translateDirect(HeatCondition.HEATED.getTranslationKey());
            color = HeatCondition.HEATED.getColor();
        }
        graphics.drawString(Minecraft.getInstance().font, label, 9, 86, color, false);

        int centerX = getBackground().getWidth() / 2 + 3;
        if (condensentrating)
            ice.draw(graphics, centerX, HEATER_ANCHOR);
        else
            burner.withHeat(HeatCondition.HEATED.visualizeAsBlazeBurner())
                    .draw(graphics, centerX, HEATER_ANCHOR);
        machine.draw(graphics, centerX, MACHINE_ANCHOR);
    }

    /** Blaze Burner 자리에 놓는 Packed Ice. {@link AnimatedBlazeBurner}와 같은 자리와 각도. */
    private static class AnimatedPackedIce extends AnimatedKinetics {

        @Override
        public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
            PoseStack ms = graphics.pose();
            ms.pushPose();
            ms.translate(xOffset, yOffset, 200);
            ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
            ms.mulPose(Axis.YP.rotationDegrees(22.5f));
            blockElement(Blocks.PACKED_ICE.defaultBlockState()).atLocal(0, 1.65, 0)
                    .scale(23)
                    .render(graphics);
            ms.popPose();
        }
    }
}

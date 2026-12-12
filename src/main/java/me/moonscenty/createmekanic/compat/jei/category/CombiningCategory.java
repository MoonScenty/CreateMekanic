package me.moonscenty.createmekanic.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalCombiner;

import mekanism.api.recipes.CombinerRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Combiner가 돌리는 Mekanism {@code mekanism:combining} 레시피. Create의 Deploying처럼 배치했다.
 *
 * <p>두 기계가 묻는 것이 같다 - 아래에 무엇을 두고, 기계가 무엇을 드는가. 그래서 답도 같은 자리에 둔다:
 * Basin에 넣는 주 입력은 왼쪽, 기계가 드는 보조 입력은 기계 위, 결과는 오른쪽.</p>
 */
public class CombiningCategory extends CreateRecipeCategory<CombinerRecipe> {

    private final AnimatedMechanicalCombiner combiner = new AnimatedMechanicalCombiner();

    public CombiningCategory(Info<CombinerRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, CombinerRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 27, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getMainInput().getRepresentations());

        // Deployer가 드는 아이템이 놓이는 자리. 소모되므로 INPUT.
        builder.addSlot(RecipeIngredientRole.INPUT, 51, 5)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getExtraInput().getRepresentations());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 132, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(CombinerRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX,
            double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 126, 29);
        combiner.draw(graphics, getBackground().getWidth() / 2 - 13, 22);
    }
}

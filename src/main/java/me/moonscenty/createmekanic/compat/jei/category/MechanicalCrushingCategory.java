package me.moonscenty.createmekanic.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalCrusher;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Crusher가 돌리는 Mekanism {@code mekanism:crushing} 레시피. Create의 Milling 화면과 같은 배치다.
 * 입력 칸은 레시피가 한 번에 먹는 개수까지 보여 준다. Mekanism 레시피는 결과물이 하나이고 확률이 없다.
 */
public class MechanicalCrushingCategory extends CreateRecipeCategory<ItemStackToItemStackRecipe> {

    private final AnimatedMechanicalCrusher crusher = new AnimatedMechanicalCrusher();

    public MechanicalCrushingCategory(Info<ItemStackToItemStackRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackToItemStackRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 15, 9)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInput().getRepresentations());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 139, 27)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(ItemStackToItemStackRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 85, 32);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 43, 4);
        crusher.draw(graphics, 48, 27);
    }
}

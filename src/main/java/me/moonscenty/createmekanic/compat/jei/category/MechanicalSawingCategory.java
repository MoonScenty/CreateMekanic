package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalSawmill;

import mekanism.api.recipes.SawmillRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Mechanical Sawmill이 돌리는 Mekanism {@code mekanism:sawing} 레시피. Create Sawing 화면과 같은 배치다: 위에서
 * 들어간 아이템이 톱을 지나 오른쪽 아래로 나온다. 확률로 나오는 부산물 칸은 Create처럼 확률 표시가 붙는다.
 */
public class MechanicalSawingCategory extends CreateRecipeCategory<SawmillRecipe> {

    private final AnimatedMechanicalSawmill sawmill = new AnimatedMechanicalSawmill();

    public MechanicalSawingCategory(Info<SawmillRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, SawmillRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 44, 5)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInput().getRepresentations());

        int x = 118;
        List<ItemStack> main = recipe.getMainOutputDefinition();
        if (!main.isEmpty() && !main.getFirst().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 48)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addItemStacks(main);
            x += 19;
        }

        List<ItemStack> secondary = recipe.getSecondaryOutputDefinition();
        if (!secondary.isEmpty() && !secondary.getFirst().isEmpty()) {
            ProcessingOutput chance = new ProcessingOutput(secondary.getFirst(), (float) recipe.getSecondaryChance());
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 48)
                    .setBackground(getRenderedSlot(chance), -1, -1)
                    .addItemStacks(secondary)
                    .addRichTooltipCallback(addStochasticTooltip(chance));
        }
    }

    @Override
    protected void draw(SawmillRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX,
            double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 70, 6);
        AllGuiTextures.JEI_SHADOW.render(graphics, 72 - 17, 42 + 13);
        sawmill.draw(graphics, 72, 42);
    }
}

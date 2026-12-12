package me.moonscenty.createmekanic.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedEnricher;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Enricher가 돌리는 Mekanism {@code mekanism:enriching} 레시피.
 *
 * <p>Enricher는 프레스이므로 Create의 Pressing 화면처럼 배치했다. 아이템은 아래 Depot에 놓이고
 * 헤드가 내려와 가공한다. 입력 슬롯은 Mekanism 레시피가 요구하는 개수까지 보여준다.</p>
 */
public class EnrichingCategory extends CreateRecipeCategory<ItemStackToItemStackRecipe> {

    private final AnimatedEnricher enricher = new AnimatedEnricher();

    public EnrichingCategory(Info<ItemStackToItemStackRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackToItemStackRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 27, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInput().getRepresentations());

        builder.addSlot(RecipeIngredientRole.OUTPUT, 131, 50)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(ItemStackToItemStackRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 61, 41);
        AllGuiTextures.JEI_LONG_ARROW.render(graphics, 52, 54);
        enricher.draw(graphics, getBackground().getWidth() / 2 - 17, 22);
    }
}

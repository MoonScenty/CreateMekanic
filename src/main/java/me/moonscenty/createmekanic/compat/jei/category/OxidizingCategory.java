package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalOxidizer;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackToChemicalRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Oxidizer가 돌리는 Mekanism {@code mekanism:oxidizing} 레시피.
 *
 * <p>Crystallizing 화면을 거꾸로 한 배치다: Basin에 넣는 아이템은 왼쪽 아래 가운데, 기계 탱크에 쌓이는
 * 기체는 오른쪽 아래.</p>
 */
public class OxidizingCategory extends CreateRecipeCategory<ItemStackToChemicalRecipe> {

    private final AnimatedMechanicalOxidizer oxidizer = new AnimatedMechanicalOxidizer();

    public OxidizingCategory(Info<ItemStackToChemicalRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackToChemicalRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 36, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInput().getRepresentations());

        List<ChemicalStack> outputs = recipe.getOutputDefinition();
        if (!outputs.isEmpty())
            // Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
            builder.addSlot(RecipeIngredientRole.OUTPUT, 142, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(outputs.getFirst().getAmount(), 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, outputs);
    }

    @Override
    protected void draw(ItemStackToChemicalRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        List<ChemicalStack> outputs = recipe.getOutputDefinition();
        oxidizer.withChemical(outputs.isEmpty() ? ChemicalStack.EMPTY : outputs.getFirst())
                .draw(graphics, getBackground().getWidth() / 2 + 3, 34);
    }
}

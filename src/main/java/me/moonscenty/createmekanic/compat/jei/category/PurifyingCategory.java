package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedPurificationVibrator;
import me.moonscenty.createmekanic.foundation.MekanismRecipes;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Purification Vibrator가 돌리는 Mekanism {@code mekanism:purifying} 레시피.
 *
 * <p>Create의 Mixing 화면처럼 배치했다: 입력(아이템과 기체)은 왼쪽 아래 한 줄, 결과는 오른쪽 아래,
 * 기계는 가운데에 Basin을 얹은 채로.</p>
 */
public class PurifyingCategory extends CreateRecipeCategory<ItemStackChemicalToItemStackRecipe> {

    /** 입력 두 칸을 Create Mixing의 세 칸 줄 가운데에 맞춘다. */
    private static final int INPUT_X = 17 + 19 / 2, INPUT_Y = 51;
    private static final int OUTPUT_X = 142, OUTPUT_Y = 51;

    private final AnimatedPurificationVibrator vibrator = new AnimatedPurificationVibrator();

    public PurifyingCategory(Info<ItemStackChemicalToItemStackRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackChemicalToItemStackRecipe recipe,
            IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getItemInput().getRepresentations());

        List<ChemicalStack> chemicals = recipe.getChemicalInput().getRepresentations();
        if (!chemicals.isEmpty()) {
            long total = MekanismRecipes.totalChemicalCost(recipe, chemicals.get(0));
            // Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
            builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X + 19, INPUT_Y)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(total, 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, chemicals.stream()
                            .map(stack -> stack.copyWithAmount(total))
                            .toList());
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(ItemStackChemicalToItemStackRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        vibrator.draw(graphics, getBackground().getWidth() / 2 + 3, 69);
    }
}

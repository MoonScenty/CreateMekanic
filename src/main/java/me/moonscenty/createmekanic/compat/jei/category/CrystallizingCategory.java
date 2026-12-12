package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalCrystallizer;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ChemicalCrystallizerRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Crystallizer가 돌리는 Mekanism {@code mekanism:crystallizing} 레시피.
 *
 * <p>Create Basin 화면 배치를 따른다: 입력(기계 탱크의 화학 물질)은 왼쪽 아래 가운데, Basin으로 나오는
 * 결정은 오른쪽 아래.</p>
 */
public class CrystallizingCategory extends CreateRecipeCategory<ChemicalCrystallizerRecipe> {

    private final AnimatedMechanicalCrystallizer crystallizer = new AnimatedMechanicalCrystallizer();

    public CrystallizingCategory(Info<ChemicalCrystallizerRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemicalCrystallizerRecipe recipe, IFocusGroup focuses) {
        List<ChemicalStack> chemicals = recipe.getInput().getRepresentations();
        if (!chemicals.isEmpty()) {
            long amount = chemicals.getFirst().getAmount();
            // Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
            builder.addSlot(RecipeIngredientRole.INPUT, 36, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(amount, 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, chemicals);
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 142, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(ChemicalCrystallizerRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        List<ChemicalStack> shown = recipe.getInput().getRepresentations();
        crystallizer.withChemical(shown.isEmpty() ? ChemicalStack.EMPTY : shown.getFirst())
                .draw(graphics, getBackground().getWidth() / 2 + 3, 34);
    }
}

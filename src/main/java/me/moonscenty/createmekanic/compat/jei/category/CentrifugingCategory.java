package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalIsotopicCentrifuge;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Isotopic Centrifuge가 돌리는 Mekanism {@code mekanism:centrifuging} 레시피.
 *
 * <p>Dissolving 화면과 같은 배치다: 입력 기체는 왼쪽 아래, 결과 기체는 오른쪽 아래, 기계는 가운데에 Basin을
 * 얹은 채로. 아이템도 유체도 없이 양쪽에 기체 한 칸씩이다.</p>
 */
public class CentrifugingCategory extends CreateRecipeCategory<ChemicalToChemicalRecipe> {

    private final AnimatedMechanicalIsotopicCentrifuge centrifuge = new AnimatedMechanicalIsotopicCentrifuge();

    public CentrifugingCategory(Info<ChemicalToChemicalRecipe> info) {
        super(info);
    }

    /** 두 칸 모두 양을 보이도록 렌더러를 직접 지정한다. Mekanism이 전역으로 등록한 것은 양을 표시하지 않는다. */
    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemicalToChemicalRecipe recipe, IFocusGroup focuses) {
        List<ChemicalStack> inputs = recipe.getInput().getRepresentations();
        if (!inputs.isEmpty())
            builder.addSlot(RecipeIngredientRole.INPUT, 36, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(inputs.getFirst().getAmount(), 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, inputs);

        List<ChemicalStack> outputs = recipe.getOutputDefinition();
        if (!outputs.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 142, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(outputs.getFirst().getAmount(), 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, outputs);
    }

    @Override
    protected void draw(ChemicalToChemicalRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        centrifuge.draw(graphics, getBackground().getWidth() / 2 + 3, 69);
    }
}

package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedSolarNeutronCollector;
import me.moonscenty.createmekanic.foundation.gui.CMGuiTextures;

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
 * Solar Neutron Collector가 돌리는 Mekanism {@code mekanism:activating} 레시피: 기체 하나 넣고 기체 하나 나온다.
 *
 * <p>Basin 화면이 아니다. 두 기체 모두 기계의 탱크에 있으므로, 화면은 기체 칸 두 개와 그 사이의 기계뿐이다.</p>
 */
public class ActivatingCategory extends CreateRecipeCategory<ChemicalToChemicalRecipe> {

    private final AnimatedSolarNeutronCollector collector = new AnimatedSolarNeutronCollector();

    public ActivatingCategory(Info<ChemicalToChemicalRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemicalToChemicalRecipe recipe, IFocusGroup focuses) {
        chemicalSlot(builder, RecipeIngredientRole.INPUT, 27, recipe.getInput().getRepresentations());
        chemicalSlot(builder, RecipeIngredientRole.OUTPUT, 132, recipe.getOutputDefinition());
    }

    /** Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다. */
    private void chemicalSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x,
            List<ChemicalStack> stacks) {
        if (stacks.isEmpty())
            return;
        builder.addSlot(role, x, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                        new ChemicalStackRenderer(stacks.getFirst().getAmount(), 16, 16))
                .addIngredients(MekanismJEI.TYPE_CHEMICAL, stacks);
    }

    @Override
    protected void draw(ChemicalToChemicalRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
        // Create의 화살표는 둘 다 기계 밑까지 닿을 만큼 길어서 짧은 것을 쓴다.
        CMGuiTextures.SHORT_RIGHT_ARROW.render(graphics, 106, 55);
        collector.draw(graphics, getBackground().getWidth() / 2 - 15, 56);
    }
}

package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMetallurgicInfuser;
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
 * Mechanical Metallurgic Infuser가 돌리는 Mekanism {@code mekanism:metallurgic_infusing} 레시피.
 *
 * <p>대상 아이템은 왼쪽(Depot 위), 주입 물질은 기계 옆(탱크 높이), 결과는 오른쪽이다. 주입 물질을
 * 아이템 위가 아니라 탱크 옆에 두는 것은, 그것이 벨트가 아니라 탱크로 들어간다는 뜻이다.</p>
 */
public class InfusingCategory extends CreateRecipeCategory<ItemStackChemicalToItemStackRecipe> {

    private final AnimatedMetallurgicInfuser infuser = new AnimatedMetallurgicInfuser();

    public InfusingCategory(Info<ItemStackChemicalToItemStackRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackChemicalToItemStackRecipe recipe,
            IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 27, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getItemInput().getRepresentations());

        List<ChemicalStack> chemicals = recipe.getChemicalInput().getRepresentations();
        if (!chemicals.isEmpty()) {
            long total = MekanismRecipes.totalChemicalCost(recipe, chemicals.get(0));
            // Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
            builder.addSlot(RecipeIngredientRole.INPUT, 47, 18)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(total, 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, chemicals.stream()
                            .map(stack -> stack.copyWithAmount(total))
                            .toList());
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, 132, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getOutputDefinition());
    }

    @Override
    protected void draw(ItemStackChemicalToItemStackRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 126, 29);
        // 비어 있는 태그 재료라도 기계는 그린다.
        List<ChemicalStack> shown = recipe.getChemicalInput().getRepresentations();
        infuser.withChemical(shown.isEmpty() ? ChemicalStack.EMPTY : shown.getFirst())
                .draw(graphics, getBackground().getWidth() / 2 - 13, 22);
    }
}

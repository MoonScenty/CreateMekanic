package me.moonscenty.createmekanic.compat.jei.category;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalReactionChamber;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.PressurizedReactionRecipe;
import mekanism.api.recipes.PressurizedReactionRecipe.PressurizedReactionRecipeOutput;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * Mechanical Reaction Chamber가 돌리는 Mekanism {@code mekanism:reaction} 레시피.
 *
 * <p>Create Basin 화면 배치를 따른다: Basin에 넣는 아이템과 유체는 왼쪽 아래, 기계 탱크의 기체는 위,
 * Basin으로 나오는 아이템은 오른쪽 아래, 출력 탱크로 가는 기체는 오른쪽 위.</p>
 */
public class ReactingCategory extends CreateRecipeCategory<PressurizedReactionRecipe> {

    private final AnimatedMechanicalReactionChamber chamber = new AnimatedMechanicalReactionChamber();

    public ReactingCategory(Info<PressurizedReactionRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, PressurizedReactionRecipe recipe, IFocusGroup focuses) {
        // Basin 쪽 두 입력. Create Mixing 화면처럼 두 칸이 가운데 정렬된 위치.
        builder.addSlot(RecipeIngredientRole.INPUT, 26, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInputSolid().getRepresentations());
        addFluidSlot(builder, 45, 51, recipe.getInputFluid().ingredient());

        // 기계 탱크의 기체. Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
        var chemicals = recipe.getInputChemical().getRepresentations();
        if (!chemicals.isEmpty()) {
            long amount = chemicals.getFirst().getAmount();
            builder.addSlot(RecipeIngredientRole.INPUT, 67, 5)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(amount, 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, chemicals);
        }

        // 결과는 레시피 정의의 첫 번째만 보여 준다. Mekanism 기본 레시피는 모두 하나뿐이다.
        if (recipe.getOutputDefinition().isEmpty())
            return;
        PressurizedReactionRecipeOutput output = recipe.getOutputDefinition().getFirst();
        ItemStack madeItem = output.item();
        if (!madeItem.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 142, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addItemStack(madeItem);
        ChemicalStack madeChemical = output.chemical();
        if (!madeChemical.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 132, 5)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(madeChemical.getAmount(), 16, 16))
                    .addIngredient(MekanismJEI.TYPE_CHEMICAL, madeChemical);
    }

    @Override
    protected void draw(PressurizedReactionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 58);
        chamber.draw(graphics, getBackground().getWidth() / 2 + 3, 37);
    }
}

package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalChemistryInfuser;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserBlockEntity;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ChemicalChemicalToChemicalRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Chemistry Infuser가 돌리는 Mekanism {@code mekanism:chemical_infusing} 레시피.
 *
 * <p>기계 모양대로 배치했다: 왼쪽 기체는 화면 왼쪽 끝, 오른쪽 기체는 오른쪽 끝(각각 채우는 옆 탱크 바깥),
 * 결과는 그것이 나오는 가운데 블록 위. 아이템은 어디에도 없어 화학 물질 칸 셋뿐이다.</p>
 *
 * <p>양은 Mekanism의 한 번분이 아니라 이 기계가 한 주기에 쓰고 만드는 양({@link
 * MechanicalChemistryInfuserBlockEntity#OPERATIONS_PER_CYCLE}번분)이다.</p>
 */
public class ChemicalInfusingCategory extends CreateRecipeCategory<ChemicalChemicalToChemicalRecipe> {

    private static final int OPS = MechanicalChemistryInfuserBlockEntity.OPERATIONS_PER_CYCLE;

    private final AnimatedMechanicalChemistryInfuser infuser = new AnimatedMechanicalChemistryInfuser();

    public ChemicalInfusingCategory(Info<ChemicalChemicalToChemicalRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemicalChemicalToChemicalRecipe recipe,
            IFocusGroup focuses) {
        inputSlot(builder, 4, 40, recipe.getLeftInput());
        inputSlot(builder, 157, 40, recipe.getRightInput());

        List<ChemicalStack> outputs = recipe.getOutputDefinition().stream()
                .map(stack -> stack.copyWithAmount(stack.getAmount() * OPS))
                .toList();
        if (!outputs.isEmpty())
            chemicalSlot(builder, RecipeIngredientRole.OUTPUT, 80, 4, outputs, outputs.getFirst().getAmount());
    }

    private void inputSlot(IRecipeLayoutBuilder builder, int x, int y, ChemicalStackIngredient ingredient) {
        List<ChemicalStack> stacks = ingredient.getRepresentations().stream()
                .map(stack -> stack.copyWithAmount(stack.getAmount() * OPS))
                .toList();
        if (!stacks.isEmpty())
            chemicalSlot(builder, RecipeIngredientRole.INPUT, x, y, stacks, stacks.getFirst().getAmount());
    }

    /** Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다. */
    private void chemicalSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y,
            List<ChemicalStack> stacks, long amount) {
        builder.addSlot(role, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(amount, 16, 16))
                .addIngredients(MekanismJEI.TYPE_CHEMICAL, stacks);
    }

    @Override
    protected void draw(ChemicalChemicalToChemicalRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 62, 57);
        // Basin 위에 매달린 기계들보다 낮게: 이 기계는 혼자 서 있으니 그림자 위에 앉는다.
        infuser.draw(graphics, getBackground().getWidth() / 2 - 13, 58);
    }
}

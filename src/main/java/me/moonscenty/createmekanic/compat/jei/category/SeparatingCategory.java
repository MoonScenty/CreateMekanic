package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;
import java.util.function.Function;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalElectrolyzer;
import me.moonscenty.createmekanic.content.electrolyzer.MechanicalElectrolyzerBlockEntity;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ElectrolysisRecipe;
import mekanism.api.recipes.ElectrolysisRecipe.ElectrolysisRecipeOutput;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Mechanical Electrolyzer가 돌리는 Mekanism {@code mekanism:separating} 레시피.
 *
 * <p>Basin에 넣는 유체는 왼쪽 아래, 두 결과 기체는 오른쪽 아래에 나란히: 앞의 것이 레시피의 왼쪽 결과, 뒤의
 * 것이 오른쪽 결과다. 양은 기계가 한 번에 처리하는 양({@value MechanicalElectrolyzerBlockEntity#OPERATIONS_PER_PROCESS}회
 * 분량)으로 적는다.</p>
 */
public class SeparatingCategory extends CreateRecipeCategory<ElectrolysisRecipe> {

    private static final int OPERATIONS = MechanicalElectrolyzerBlockEntity.OPERATIONS_PER_PROCESS;

    private final AnimatedMechanicalElectrolyzer electrolyzer = new AnimatedMechanicalElectrolyzer();

    public SeparatingCategory(Info<ElectrolysisRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ElectrolysisRecipe recipe, IFocusGroup focuses) {
        List<FluidStack> fluids = recipe.getInput().getRepresentations().stream()
                .map(fluid -> fluid.copyWithAmount(fluid.getAmount() * OPERATIONS))
                .toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 36, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(NeoForgeTypes.FLUID_STACK, fluids)
                .setFluidRenderer(fluids.isEmpty() ? 1 : fluids.getFirst().getAmount(), false, 16, 16);

        List<ElectrolysisRecipeOutput> outputs = recipe.getOutputDefinition();
        addChemicalSlot(builder, 132, outputs, ElectrolysisRecipeOutput::left);
        addChemicalSlot(builder, 151, outputs, ElectrolysisRecipeOutput::right);
    }

    /** Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다. */
    private static void addChemicalSlot(IRecipeLayoutBuilder builder, int x, List<ElectrolysisRecipeOutput> outputs,
            Function<ElectrolysisRecipeOutput, ChemicalStack> side) {
        List<ChemicalStack> chemicals = outputs.stream()
                .map(side)
                .filter(chemical -> !chemical.isEmpty())
                .map(chemical -> chemical.copyWithAmount(chemical.getAmount() * OPERATIONS))
                .toList();
        if (chemicals.isEmpty())
            return;
        builder.addSlot(RecipeIngredientRole.OUTPUT, x, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                        new ChemicalStackRenderer(chemicals.getFirst().getAmount(), 16, 16))
                .addIngredients(MekanismJEI.TYPE_CHEMICAL, chemicals);
    }

    @Override
    protected void draw(ElectrolysisRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        electrolyzer.draw(graphics, getBackground().getWidth() / 2 + 3, 34);
    }
}

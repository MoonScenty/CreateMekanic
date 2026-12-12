package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalWasher;
import me.moonscenty.createmekanic.content.washer.MechanicalWasherBlockEntity;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.FluidChemicalToChemicalRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Mechanical Washer가 돌리는 Mekanism {@code mekanism:washing} 레시피.
 *
 * <p>Create Basin 화면 배치를 따른다: 물과 더러운 슬러리는 왼쪽 아래 한 줄, 깨끗한 슬러리는 오른쪽 아래.
 * 다만 그 아래 그리는 기계는 Basin 없이 혼자 서 있다.</p>
 *
 * <p>양은 Mekanism의 한 번분이 아니라 이 기계가 한 주기에 쓰고 만드는 양({@link
 * MechanicalWasherBlockEntity#OPERATIONS_PER_CYCLE}번분)이다.</p>
 */
public class WashingCategory extends CreateRecipeCategory<FluidChemicalToChemicalRecipe> {

    private static final int OPS = MechanicalWasherBlockEntity.OPERATIONS_PER_CYCLE;

    private final AnimatedMechanicalWasher washer = new AnimatedMechanicalWasher();

    public WashingCategory(Info<FluidChemicalToChemicalRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, FluidChemicalToChemicalRecipe recipe,
            IFocusGroup focuses) {
        List<FluidStack> fluids = recipe.getFluidInput().getRepresentations().stream()
                .map(stack -> stack.copyWithAmount(stack.getAmount() * OPS))
                .toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 26, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredients(mezz.jei.api.neoforge.NeoForgeTypes.FLUID_STACK, fluids)
                .setFluidRenderer(fluids.isEmpty() ? 1 : fluids.getFirst().getAmount(), false, 16, 16);

        List<ChemicalStack> dirty = recipe.getChemicalInput().getRepresentations().stream()
                .map(stack -> stack.copyWithAmount(stack.getAmount() * OPS))
                .toList();
        if (!dirty.isEmpty())
            chemicalSlot(builder, RecipeIngredientRole.INPUT, 45, 51, dirty);

        List<ChemicalStack> clean = recipe.getOutputDefinition().stream()
                .map(stack -> stack.copyWithAmount(stack.getAmount() * OPS))
                .toList();
        if (!clean.isEmpty())
            chemicalSlot(builder, RecipeIngredientRole.OUTPUT, 142, 51, clean);
    }

    /** Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다. */
    private void chemicalSlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y,
            List<ChemicalStack> stacks) {
        builder.addSlot(role, x, y)
                .setBackground(getRenderedSlot(), -1, -1)
                .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                        new ChemicalStackRenderer(stacks.getFirst().getAmount(), 16, 16))
                .addIngredients(MekanismJEI.TYPE_CHEMICAL, stacks);
    }

    @Override
    protected void draw(FluidChemicalToChemicalRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        washer.draw(graphics, getBackground().getWidth() / 2 + 3, 50);
    }
}

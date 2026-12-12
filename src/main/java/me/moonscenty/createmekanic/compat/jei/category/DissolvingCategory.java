package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalDissolutionChamber;
import me.moonscenty.createmekanic.foundation.MekanismRecipes;

import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.ChemicalDissolutionRecipe;
import mekanism.client.recipe_viewer.jei.ChemicalStackRenderer;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mekanism.common.tile.machine.TileEntityChemicalDissolutionChamber;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Mechanical Dissolution Chamber가 돌리는 Mekanism {@code mekanism:dissolution} 레시피.
 *
 * <p>Purifying 화면과 같은 배치다: 입력(아이템과 산)은 왼쪽 아래 한 줄, 결과 슬러리는 오른쪽 아래,
 * 기계는 가운데에 Basin을 얹은 채로.</p>
 */
public class DissolvingCategory extends CreateRecipeCategory<ChemicalDissolutionRecipe> {

    /** 입력 두 칸을 Create Mixing의 세 칸 줄 가운데에 맞춘다. */
    private static final int INPUT_X = 17 + 19 / 2, INPUT_Y = 51;
    private static final int OUTPUT_X = 142, OUTPUT_Y = 51;

    private final AnimatedMechanicalDissolutionChamber chamber = new AnimatedMechanicalDissolutionChamber();

    public DissolvingCategory(Info<ChemicalDissolutionRecipe> info) {
        super(info);
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ChemicalDissolutionRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getItemInput().getRepresentations());

        // 두 화학 물질 칸 모두 양을 보이도록 렌더러를 직접 지정한다. Mekanism이 전역으로 등록한 것은 양을
        // 표시하지 않는다.
        List<ChemicalStack> acids = recipe.getChemicalInput().getRepresentations();
        if (!acids.isEmpty()) {
            long total = MekanismRecipes.totalChemicalCost(recipe, acids.getFirst(),
                    TileEntityChemicalDissolutionChamber.BASE_TICKS_REQUIRED);
            builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X + 19, INPUT_Y)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL, new ChemicalStackRenderer(total, 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, acids.stream()
                            .map(stack -> stack.copyWithAmount(total))
                            .toList());
        }

        List<ChemicalStack> slurries = recipe.getOutputDefinition();
        if (!slurries.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .setCustomRenderer(MekanismJEI.TYPE_CHEMICAL,
                            new ChemicalStackRenderer(slurries.getFirst().getAmount(), 16, 16))
                    .addIngredients(MekanismJEI.TYPE_CHEMICAL, slurries);
    }

    @Override
    protected void draw(ChemicalDissolutionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        chamber.draw(graphics, getBackground().getWidth() / 2 + 3, 69);
    }
}

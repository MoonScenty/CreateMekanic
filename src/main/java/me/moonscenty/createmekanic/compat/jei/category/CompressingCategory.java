package me.moonscenty.createmekanic.compat.jei.category;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedMechanicalCompressor;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorBlockEntity;
import me.moonscenty.createmekanic.foundation.gui.CMGuiTextures;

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
 * Mechanical Compressor가 돌리는 Mekanism {@code mekanism:compressing} 레시피.
 *
 * <p>입력 슬롯이 둘이다. 왼쪽은 회전 헤드에 놓이는 대상 아이템, 위쪽은 함께 눌리는 화학 물질이다.
 * 화학 슬롯에는 한 번 누를 때 실제로 소모하는 총량을 표시한다(틱당 소모 레시피는 기본 가공 시간을 곱한 값).</p>
 */
public class CompressingCategory extends CreateRecipeCategory<ItemStackChemicalToItemStackRecipe> {

    private final AnimatedMechanicalCompressor compressor = new AnimatedMechanicalCompressor();

    public CompressingCategory(Info<ItemStackChemicalToItemStackRecipe> info) {
        super(info);
    }

    /** 대상은 왼쪽, 화학 물질은 위에서, 결과는 오른쪽으로 나간다. */
    private static final int TARGET_X = 6, TARGET_Y = 36;
    private static final int CHEMICAL_X = 62, CHEMICAL_Y = 4;
    private static final int OUTPUT_X = 152, OUTPUT_Y = 36;

    // 화살표도 같은 순서. 직선 둘은 이 모드의 짧은 화살표(Create 것은 42px로 간격보다 길다), 위에서
    // 꺾여 내려오는 것은 Create의 것이다.
    private static final int IN_ARROW_X = 32, IN_ARROW_Y = 40;
    private static final int DOWN_ARROW_X = 83, DOWN_ARROW_Y = 12;
    private static final int OUT_ARROW_X = 118, OUT_ARROW_Y = 40;

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackChemicalToItemStackRecipe recipe,
            IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, TARGET_X, TARGET_Y)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getItemInput().getRepresentations());

        List<ChemicalStack> chemicals = recipe.getChemicalInput().getRepresentations();
        if (!chemicals.isEmpty()) {
            long total = MechanicalCompressorBlockEntity.totalChemicalCost(recipe, chemicals.get(0));
            // Mekanism이 전역으로 등록한 렌더러는 양을 표시하지 않으므로 직접 지정한다.
            builder.addSlot(RecipeIngredientRole.INPUT, CHEMICAL_X, CHEMICAL_Y)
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
        AllGuiTextures.JEI_SHADOW.render(graphics, 61, 55);

        CMGuiTextures.SHORT_RIGHT_ARROW.render(graphics, IN_ARROW_X, IN_ARROW_Y);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, DOWN_ARROW_X, DOWN_ARROW_Y);
        CMGuiTextures.SHORT_RIGHT_ARROW.render(graphics, OUT_ARROW_X, OUT_ARROW_Y);
        // 기준점은 시각적 중심이 아니라 그림이 오른쪽 위로 치우쳐 그려지므로, 측정해서 맞춘 값이다.
        compressor.draw(graphics, getBackground().getWidth() / 2 - 8, 59);
    }
}

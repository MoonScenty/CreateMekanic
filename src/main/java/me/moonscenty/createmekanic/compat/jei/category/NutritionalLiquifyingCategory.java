package me.moonscenty.createmekanic.compat.jei.category;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.compat.jei.category.animation.AnimatedNutritionalLiquidMixer;

import mekanism.api.recipes.ItemStackToFluidOptionalItemRecipe;
import mekanism.api.recipes.ItemStackToFluidOptionalItemRecipe.FluidOptionalItemOutput;
import mekanism.client.recipe_viewer.RecipeViewerUtils;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Nutritional Liquid Mixer가 음식마다 만드는 레시피.
 *
 * <p>레시피 파일이 없으므로 목록은 Mekanism이 자기 JEI 화면에 쓰는 것을 그대로 받는다 - 아이템 레지스트리의 모든
 * 음식마다 하나. 음식은 왼쪽 아래, 페이스트와 남는 그릇은 오른쪽 아래.</p>
 */
public class NutritionalLiquifyingCategory extends CreateRecipeCategory<ItemStackToFluidOptionalItemRecipe> {

    private final AnimatedNutritionalLiquidMixer mixer = new AnimatedNutritionalLiquidMixer();

    public NutritionalLiquifyingCategory(Info<ItemStackToFluidOptionalItemRecipe> info) {
        super(info);
    }

    /** Mekanism이 음식마다 만든 레시피 목록, 이름순. */
    public static List<RecipeHolder<ItemStackToFluidOptionalItemRecipe>> recipes() {
        return RecipeViewerUtils.getLiquificationRecipes().entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(Object::toString)))
                .map(entry -> new RecipeHolder<ItemStackToFluidOptionalItemRecipe>(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, ItemStackToFluidOptionalItemRecipe recipe,
            IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 36, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(recipe.getInput().getRepresentations());

        List<FluidOptionalItemOutput> outputs = recipe.getOutputDefinition();
        if (outputs.isEmpty())
            return;
        FluidStack paste = outputs.getFirst().fluid();
        ItemStack leftover = outputs.getFirst().optionalItem();

        int pasteX = leftover.isEmpty() ? 142 : 132;
        builder.addSlot(RecipeIngredientRole.OUTPUT, pasteX, 51)
                .setBackground(getRenderedSlot(), -1, -1)
                .addIngredient(NeoForgeTypes.FLUID_STACK, paste)
                .setFluidRenderer(paste.getAmount(), false, 16, 16);
        if (!leftover.isEmpty())
            builder.addSlot(RecipeIngredientRole.OUTPUT, 151, 51)
                    .setBackground(getRenderedSlot(), -1, -1)
                    .addItemStack(leftover);
    }

    @Override
    protected void draw(ItemStackToFluidOptionalItemRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
            double mouseX, double mouseY) {
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 136, 32);
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        mixer.draw(graphics, getBackground().getWidth() / 2 + 3, 34);
    }
}
